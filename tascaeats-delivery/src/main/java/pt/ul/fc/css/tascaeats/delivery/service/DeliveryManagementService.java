package pt.ul.fc.css.tascaeats.delivery.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.tascaeats.delivery.domain.Courier;
import pt.ul.fc.css.tascaeats.delivery.domain.Delivery;
import pt.ul.fc.css.tascaeats.delivery.domain.DeliveryStatus;
import pt.ul.fc.css.tascaeats.delivery.dto.DeliveryResponse;
import pt.ul.fc.css.tascaeats.delivery.dto.DeliveryStatusEvent;
import pt.ul.fc.css.tascaeats.delivery.exception.BusinessException;
import pt.ul.fc.css.tascaeats.delivery.exception.NotFoundException;
import pt.ul.fc.css.tascaeats.delivery.repository.CourierRepository;
import pt.ul.fc.css.tascaeats.delivery.repository.DeliveryRepository;

/**
 * Serviço para gestão de entregas no microserviço.
 *
 * <p>Funcionalidades migradas do {@code DeliveryService} do monólito:
 *
 * <ul>
 *   <li>Atribuição manual ou automática de entregador a um pedido.
 *   <li>Atualização do estado da entrega (ciclo de vida).
 *   <li>Consulta de entregas por pedido ou por entregador.
 * </ul>
 *
 * <p>Regras de negócio:
 *
 * <ul>
 *   <li>Não é possível associar entregador indisponível.
 *   <li>Um entregador não pode ter mais de uma entrega ativa.
 *   <li>Não é possível concluir a entrega sem registar a recolha.
 * </ul>
 */
@Service
@Transactional
public class DeliveryManagementService {

  private final DeliveryRepository deliveryRepository;
  private final CourierRepository courierRepository;
  private final KafkaTemplate<String, String> kafkaTemplate;
  private final ObjectMapper objectMapper;

  public DeliveryManagementService(
      DeliveryRepository deliveryRepository,
      CourierRepository courierRepository,
      KafkaTemplate<String, String> kafkaTemplate,
      ObjectMapper objectMapper) {
    this.deliveryRepository = deliveryRepository;
    this.courierRepository = courierRepository;
    this.kafkaTemplate = kafkaTemplate;
    this.objectMapper = objectMapper;
  }

  /**
   * Atribui manualmente um entregador a um pedido.
   *
   * @param orderId ID do pedido no monólito
   * @param courierId ID local do courier no microserviço
   * @param deliveryAddress morada de entrega
   * @return resposta com os dados da entrega criada
   */
  public DeliveryResponse assignCourier(Long orderId, Long courierId, String deliveryAddress) {
    Courier courier = loadCourier(courierId);

    Delivery existingDelivery = deliveryRepository.findByOrderId(orderId).orElse(null);
    if (existingDelivery != null) {
      return reassignCourier(existingDelivery, courier, deliveryAddress);
    }

    validateCourierAvailable(courier);
    validateCourierHasNoActiveDelivery(courier.getId());

    Delivery delivery = new Delivery(courier, orderId, deliveryAddress);
    delivery = deliveryRepository.save(delivery);

    courier.setAvailable(false);
    courierRepository.save(courier);

    emitDeliveryStatusEvent(delivery);

    return toResponse(delivery);
  }

  /**
   * Reatribui manualmente um courier a uma entrega já existente quando o pedido já tinha sido
   * processado pelo fluxo automático de pagamento.
   *
   * <p>Esta via é usada pelo caso de uso de atribuição manual para permitir correção antes de o
   * pedido iniciar o transporte. Se a entrega já tiver pickup ou delivery registados, a
   * reatribuição é bloqueada.
   *
   * @param delivery entrega existente associada ao pedido
   * @param newCourier courier selecionado para a nova atribuição
   * @param deliveryAddress morada de entrega associada ao pedido
   * @return dados atualizados da entrega
   */
  private DeliveryResponse reassignCourier(
      Delivery delivery, Courier newCourier, String deliveryAddress) {
    Courier currentCourier = delivery.getCourier();

    if (currentCourier.getId().equals(newCourier.getId())) {
      delivery.setDeliveryAddress(deliveryAddress);
      delivery = deliveryRepository.save(delivery);
      emitDeliveryStatusEvent(delivery);
      return toResponse(delivery);
    }

    if (delivery.getPickupTime() != null || delivery.getDeliveryTime() != null) {
      throw new BusinessException(
          "Não é possível reatribuir uma entrega já iniciada para o pedido #"
              + delivery.getOrderId()
              + ".");
    }

    validateCourierAvailable(newCourier);
    validateCourierHasNoActiveDelivery(newCourier.getId());

    currentCourier.setAvailable(true);
    courierRepository.save(currentCourier);

    delivery.setCourier(newCourier);
    delivery.setDeliveryAddress(deliveryAddress);
    delivery = deliveryRepository.save(delivery);

    newCourier.setAvailable(false);
    courierRepository.save(newCourier);

    emitDeliveryStatusEvent(delivery);
    return toResponse(delivery);
  }

  /**
   * Atribui automaticamente um entregador disponível a um pedido.
   *
   * <p>Procura o primeiro entregador ativo e disponível e atribui-o ao pedido.
   *
   * @param orderId ID do pedido no monólito
   * @param deliveryAddress morada de entrega
   * @return resposta com os dados da entrega criada
   * @throws BusinessException se não houver entregadores disponíveis
   */
  public DeliveryResponse autoAssignCourier(Long orderId, String deliveryAddress) {
    if (deliveryRepository.findByOrderId(orderId).isPresent()) {
      throw new BusinessException("O pedido #" + orderId + " já tem uma entrega associada.");
    }

    List<Courier> availableCouriers = courierRepository.findByAvailableTrueAndActiveTrue();

    for (Courier courier : availableCouriers) {
      if (!deliveryRepository.hasActiveDelivery(courier.getId(), DeliveryStatus.DELIVERED)) {
        Delivery delivery = new Delivery(courier, orderId, deliveryAddress);
        delivery = deliveryRepository.save(delivery);

        courier.setAvailable(false);
        courierRepository.save(courier);

        emitDeliveryStatusEvent(delivery);

        return toResponse(delivery);
      }
    }

    throw new BusinessException("Não há entregadores disponíveis para o pedido #" + orderId + ".");
  }

  /** Obtém a entrega associada a um pedido. */
  @Transactional(readOnly = true)
  public DeliveryResponse getDeliveryByOrderId(Long orderId) {
    Delivery delivery =
        deliveryRepository
            .findByOrderId(orderId)
            .orElseThrow(
                () -> new NotFoundException("Entrega não encontrada para o pedido #" + orderId));
    return toResponse(delivery);
  }

  /** Lista todas as entregas de um entregador. */
  @Transactional(readOnly = true)
  public List<DeliveryResponse> getDeliveriesByCourier(Long courierId) {
    return deliveryRepository.findByCourierId(courierId).stream().map(this::toResponse).toList();
  }

  /** Regista a hora de recolha e transita para PICKED_UP. */
  public DeliveryResponse updatePickupTime(Long deliveryId, LocalDateTime pickupTime) {
    Delivery delivery = loadDelivery(deliveryId);

    if (delivery.getStatus() != DeliveryStatus.ASSIGNED) {
      throw new BusinessException("Só é possível registar recolha em entregas ASSIGNED.");
    }

    delivery.setPickupTime(pickupTime);
    delivery.setStatus(DeliveryStatus.PICKED_UP);

    delivery = deliveryRepository.save(delivery);
    emitDeliveryStatusEvent(delivery);
    return toResponse(delivery);
  }

  /** Regista a hora de entrega e transita para DELIVERED. */
  public DeliveryResponse updateDeliveryTime(Long deliveryId, LocalDateTime deliveryTime) {
    Delivery delivery = loadDelivery(deliveryId);

    if (delivery.getStatus() == DeliveryStatus.DELIVERED) {
      throw new BusinessException("A entrega #" + deliveryId + " já foi concluída.");
    }

    if (delivery.getPickupTime() == null) {
      throw new BusinessException("Não é possível concluir a entrega sem registar a recolha.");
    }

    delivery.setDeliveryTime(deliveryTime);
    delivery.setStatus(DeliveryStatus.DELIVERED);

    // Liberta o courier para novas entregas
    Courier courier = delivery.getCourier();
    courier.setAvailable(true);
    courierRepository.save(courier);

    delivery = deliveryRepository.save(delivery);
    emitDeliveryStatusEvent(delivery);
    return toResponse(delivery);
  }

  /** Atualiza o estado de uma entrega. */
  public DeliveryResponse updateStatus(Long deliveryId, DeliveryStatus status) {
    Delivery delivery = loadDelivery(deliveryId);

    if (status == DeliveryStatus.PICKED_UP && delivery.getPickupTime() == null) {
      throw new BusinessException("Para estado PICKED_UP é necessário registar pickupTime.");
    }

    if (status == DeliveryStatus.DELIVERED && delivery.getDeliveryTime() == null) {
      throw new BusinessException("Para estado DELIVERED é necessário registar deliveryTime.");
    }

    delivery.setStatus(status);

    if (status == DeliveryStatus.DELIVERED) {
      Courier courier = delivery.getCourier();
      courier.setAvailable(true);
      courierRepository.save(courier);
    }

    delivery = deliveryRepository.save(delivery);
    emitDeliveryStatusEvent(delivery);
    return toResponse(delivery);
  }

  // ── Helpers privados ────────────────────────────────────

  protected void validateCourierAvailable(Courier courier) {
    if (!courier.isActive()) {
      throw new BusinessException("O entregador #" + courier.getId() + " está inativo.");
    }

    if (!courier.isAvailable()) {
      throw new BusinessException("O entregador #" + courier.getId() + " não está disponível.");
    }
  }

  protected void validateCourierHasNoActiveDelivery(Long courierId) {
    boolean hasActive = deliveryRepository.hasActiveDelivery(courierId, DeliveryStatus.DELIVERED);
    if (hasActive) {
      throw new BusinessException("O entregador #" + courierId + " já tem uma entrega ativa.");
    }
  }

  protected Delivery loadDelivery(Long id) {
    return deliveryRepository
        .findById(id)
        .orElseThrow(() -> new NotFoundException("Entrega não encontrada com id: " + id));
  }

  protected Courier loadCourier(Long id) {
    return courierRepository
        .findById(id)
        .orElseThrow(() -> new NotFoundException("Entregador não encontrado com id: " + id));
  }

  private DeliveryResponse toResponse(Delivery d) {
    return new DeliveryResponse(
        d.getId(),
        d.getCourier().getId(),
        d.getOrderId(),
        d.getStatus(),
        d.getPickupTime(),
        d.getDeliveryTime());
  }

  private void emitDeliveryStatusEvent(Delivery delivery) {
    try {
      DeliveryStatusEvent event =
          new DeliveryStatusEvent(
              delivery.getOrderId(),
              delivery.getId(),
              delivery.getCourier().getId(),
              delivery.getStatus().name(),
              delivery.getPickupTime(),
              delivery.getDeliveryTime());
      kafkaTemplate.send(
          "delivery-status-changed",
          String.valueOf(delivery.getOrderId()),
          objectMapper.writeValueAsString(event));
    } catch (Exception e) {
      // Log or handle exception properly, using System.err as fallback since there is no logger
      // available here yet
      System.err.println("Erro ao notificar monólito de mudança de status: " + e.getMessage());
    }
  }
}
