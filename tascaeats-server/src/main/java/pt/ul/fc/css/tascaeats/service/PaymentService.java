package pt.ul.fc.css.tascaeats.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.tascaeats.domain.CashPayment;
import pt.ul.fc.css.tascaeats.domain.MbWayPayment;
import pt.ul.fc.css.tascaeats.domain.MultibancoPayment;
import pt.ul.fc.css.tascaeats.domain.Order;
import pt.ul.fc.css.tascaeats.domain.OrderStatus;
import pt.ul.fc.css.tascaeats.domain.Payment;
import pt.ul.fc.css.tascaeats.repository.PaymentRepository;
import pt.ul.fc.css.tascaeats.services.BusinessException;
import pt.ul.fc.css.tascaeats.services.NotFoundException;
import pt.ul.fc.css.tascaeats.web_dto.CreatePaymentRequest;
import pt.ul.fc.css.tascaeats.web_dto.PaymentResponse;
import pt.ul.fc.css.tascaeats.kafka.OrderPaidEvent;
import org.springframework.kafka.core.KafkaTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Serviço para gestão de pagamentos.
 *
 * <p>Caso de uso: - I: Registo e processamento do pagamento associado a um pedido.
 *
 * <p>Regras de negócio: - Um pedido só pode ser pago se estiver no estado CREATED. - Um pedido só
 * pode ter um pagamento associado. - O valor pago deve corresponder ao total do pedido.
 */
@Service
@Transactional
public class PaymentService {

  private final PaymentRepository paymentRepository;
  private final OrderService orderService;
  private final KafkaTemplate<String, String> kafkaTemplate;
  private final ObjectMapper objectMapper;

  public PaymentService(PaymentRepository paymentRepository, OrderService orderService, 
                        KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
    this.paymentRepository = paymentRepository;
    this.orderService = orderService;
    this.kafkaTemplate = kafkaTemplate;
    this.objectMapper = objectMapper;
  }

  /**
   * Processa o pagamento de um pedido.
   *
   * @param orderId ID do pedido
   * @param req dados do pagamento
   * @return resposta com os dados do pagamento
   */
  public PaymentResponse processPayment(Long orderId, CreatePaymentRequest req) {
    Order order = orderService.loadOrder(orderId);

    if (order.getStatus() != OrderStatus.CREATED) {
      throw new BusinessException(
          "O pedido #" + orderId + " não pode ser pago (estado atual: " + order.getStatus() + ").");
    }

    if (paymentRepository.findByOrderId(orderId).isPresent()) {
      throw new BusinessException("O pedido #" + orderId + " já tem um pagamento associado.");
    }

    if (req.amount().compareTo(order.getTotalPrice()) != 0) {
      throw new BusinessException(
          "O valor pago ("
              + req.amount()
              + ") não corresponde ao total do pedido ("
              + order.getTotalPrice()
              + ").");
    }

    Payment payment;
    if ("MBWAY".equalsIgnoreCase(req.paymentType())) {
      payment = new MbWayPayment(req.amount(), order, req.phoneNumber());
    } else if ("MULTIBANCO".equalsIgnoreCase(req.paymentType())) {
      payment = new MultibancoPayment(req.amount(), order, req.cardFlag());
    } else if ("CASH".equalsIgnoreCase(req.paymentType())
        || "NUMERARIO".equalsIgnoreCase(req.paymentType())) {
      payment = new CashPayment(req.amount(), order, req.changeAmount());
    } else {
      throw new BusinessException("Tipo de pagamento inválido: " + req.paymentType());
    }

    payment = paymentRepository.save(payment);

    order.setStatus(OrderStatus.PAID);
    order.setPayment(payment);

    try {
      OrderPaidEvent event = new OrderPaidEvent(order.getId(), order.getDeliveryAddress().getAddress(), order.getCustomer().getName());
      kafkaTemplate.send("order-paid", String.valueOf(order.getId()), objectMapper.writeValueAsString(event));
    } catch (Exception e) {
      throw new BusinessException("Erro ao notificar microserviço de entregas: " + e.getMessage());
    }

    // A atribuição do entregador pode ser feita quando o estado passa para READY ou PAID.
    // O OrderService cuida disso em updateStatus se for explícito.
    // Mas a regra diz: O pedido não avança para preparação sem estar pago.

    return toResponse(payment);
  }

  /**
   * Obtém o pagamento associado a um pedido.
   *
   * @param orderId ID do pedido
   * @return resposta com os dados do pagamento
   */
  @Transactional(readOnly = true)
  public PaymentResponse getPaymentByOrderId(Long orderId) {
    Payment payment =
        paymentRepository
            .findByOrderId(orderId)
            .orElseThrow(
                () -> new NotFoundException("Pagamento não encontrado para o pedido #" + orderId));
    return toResponse(payment);
  }

  private PaymentResponse toResponse(Payment p) {
    String cardFlag = null;
    String phoneNumber = null;
    java.math.BigDecimal changeAmount = null;

    if (p instanceof pt.ul.fc.css.tascaeats.domain.MultibancoPayment) {
      cardFlag = ((pt.ul.fc.css.tascaeats.domain.MultibancoPayment) p).getCardFlag();
    } else if (p instanceof pt.ul.fc.css.tascaeats.domain.MbWayPayment) {
      phoneNumber = ((pt.ul.fc.css.tascaeats.domain.MbWayPayment) p).getPhoneNumber();
    } else if (p instanceof pt.ul.fc.css.tascaeats.domain.CashPayment) {
      changeAmount = ((pt.ul.fc.css.tascaeats.domain.CashPayment) p).getChangeAmount();
    }

    return new PaymentResponse(
        p.getId(),
        p.getAmount(),
        p.getType(),
        p.getPaidAt(),
        p.getOrder().getId(),
        cardFlag,
        phoneNumber,
        changeAmount);
  }
}
