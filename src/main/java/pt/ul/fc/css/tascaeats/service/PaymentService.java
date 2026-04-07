package pt.ul.fc.css.tascaeats.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pt.ul.fc.css.tascaeats.domain.Order;
import pt.ul.fc.css.tascaeats.domain.OrderStatus;
import pt.ul.fc.css.tascaeats.domain.Payment;
import pt.ul.fc.css.tascaeats.repository.PaymentRepository;
import pt.ul.fc.css.tascaeats.services.BusinessException;
import pt.ul.fc.css.tascaeats.services.NotFoundException;
import pt.ul.fc.css.tascaeats.web_dto.CreatePaymentRequest;
import pt.ul.fc.css.tascaeats.web_dto.PaymentResponse;

/**
 * Serviço para gestão de pagamentos.
 *
 * Caso de uso:
 * - I: Registo e processamento do pagamento associado a um pedido.
 *
 * Regras de negócio:
 * - Um pedido só pode ser pago se estiver no estado CREATED.
 * - Um pedido só pode ter um pagamento associado.
 * - O valor pago deve corresponder ao total do pedido.
 */
@Service
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderService orderService;

    public PaymentService(PaymentRepository paymentRepository, OrderService orderService) {
        this.paymentRepository = paymentRepository;
        this.orderService = orderService;
    }

    /**
     * Processa o pagamento de um pedido.
     *
     * @param orderId ID do pedido
     * @param req     dados do pagamento
     * @return resposta com os dados do pagamento
     */
    public PaymentResponse processPayment(Long orderId, CreatePaymentRequest req) {
        Order order = orderService.loadOrder(orderId);

        if (order.getStatus() != OrderStatus.CREATED) {
            throw new BusinessException("O pedido #" + orderId
                    + " não pode ser pago (estado atual: " + order.getStatus() + ").");
        }

        if (paymentRepository.findByOrderId(orderId).isPresent()) {
            throw new BusinessException("O pedido #" + orderId + " já tem um pagamento associado.");
        }

        if (req.amount().compareTo(order.getTotalPrice()) != 0) {
            throw new BusinessException("O valor pago (" + req.amount()
                    + ") não corresponde ao total do pedido (" + order.getTotalPrice() + ").");
        }

        Payment payment = new Payment(req.amount(), req.type(), order);
        payment = paymentRepository.save(payment);

        order.setStatus(OrderStatus.PAID);
        order.setPayment(payment);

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
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new NotFoundException("Pagamento não encontrado para o pedido #" + orderId));
        return toResponse(payment);
    }

    private PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(p.getId(), p.getAmount(), p.getType(), p.getPaidAt(), p.getOrder().getId());
    }
}
