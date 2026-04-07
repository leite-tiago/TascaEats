package pt.ul.fc.css.tascaeats.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pt.ul.fc.css.tascaeats.domain.AppUser;
import pt.ul.fc.css.tascaeats.domain.Delivery;
import pt.ul.fc.css.tascaeats.domain.DeliveryStatus;
import pt.ul.fc.css.tascaeats.domain.Order;
import pt.ul.fc.css.tascaeats.domain.OrderStatus;
import pt.ul.fc.css.tascaeats.domain.UserRole;
import pt.ul.fc.css.tascaeats.repository.DeliveryRepository;
import pt.ul.fc.css.tascaeats.repository.OrderRepository;
import pt.ul.fc.css.tascaeats.services.BusinessException;
import pt.ul.fc.css.tascaeats.services.NotFoundException;
import pt.ul.fc.css.tascaeats.web_dto.DeliveryResponse;

/**
 * Serviço para gestão de entregas.
 *
 * Caso de uso:
 * - K: Atribuição de entregador a pedido e atualização do ciclo de entrega.
 *
 * Regras de negócio:
 * - Um pedido só pode ser alocado quando está pronto (READY).
 * - Não é possível associar entregador indisponível.
 * - Um entregador não pode ter mais de uma entrega ativa.
 */
@Service
@Transactional
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final OrderRepository orderRepository;
    private final UserService userService;

    public DeliveryService(DeliveryRepository deliveryRepository, OrderRepository orderRepository, UserService userService) {
        this.deliveryRepository = deliveryRepository;
        this.orderRepository = orderRepository;
        this.userService = userService;
    }

    public DeliveryResponse assignCourier(Long orderId, Long courierId) {
        Order order = loadOrder(orderId);
        AppUser courier = userService.loadUser(courierId);

        if (order.getStatus() != OrderStatus.READY) {
            throw new BusinessException("O pedido #" + orderId
                    + " não está pronto para entrega (estado atual: " + order.getStatus() + ").");
        }

        if (deliveryRepository.findByOrderId(orderId).isPresent()) {
            throw new BusinessException("O pedido #" + orderId + " já tem uma entrega associada.");
        }

        validateCourierAvailable(courier);
        validateCourierHasNoActiveDelivery(courier.getId());

        Delivery delivery = new Delivery(courier, order);
        delivery = deliveryRepository.save(delivery);

        courier.setCourierAvailable(false);
        order.setStatus(OrderStatus.IN_DELIVERY);

        return toResponse(delivery);
    }

    @Transactional(readOnly = true)
    public DeliveryResponse getDeliveryByOrderId(Long orderId) {
        Delivery delivery = deliveryRepository.findByOrderId(orderId)
                .orElseThrow(() -> new NotFoundException("Entrega não encontrada para o pedido #" + orderId));
        return toResponse(delivery);
    }

    @Transactional(readOnly = true)
    public List<DeliveryResponse> getDeliveriesByCourier(Long courierId) {
        return deliveryRepository.findByCourierId(courierId).stream().map(this::toResponse).toList();
    }

    public DeliveryResponse updatePickupTime(Long deliveryId, LocalDateTime pickupTime) {
        Delivery delivery = loadDelivery(deliveryId);

        if (delivery.getStatus() != DeliveryStatus.ASSIGNED) {
            throw new BusinessException("Só é possível registar recolha em entregas ASSIGNED.");
        }

        delivery.setPickupTime(pickupTime);
        delivery.setStatus(DeliveryStatus.PICKED_UP);

        delivery = deliveryRepository.save(delivery);
        return toResponse(delivery);
    }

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

        Order order = delivery.getOrder();
        order.setStatus(OrderStatus.DELIVERED);

        AppUser courier = delivery.getCourier();
        courier.setCourierAvailable(true);

        delivery = deliveryRepository.save(delivery);
        return toResponse(delivery);
    }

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
            delivery.getOrder().setStatus(OrderStatus.DELIVERED);
            delivery.getCourier().setCourierAvailable(true);
        }

        delivery = deliveryRepository.save(delivery);
        return toResponse(delivery);
    }

    protected void validateCourierAvailable(AppUser courier) {
        if (!courier.isActive()) {
            throw new BusinessException("O utilizador #" + courier.getId() + " está inativo.");
        }

        if (courier.getRole() != UserRole.COURIER) {
            throw new BusinessException("O utilizador #" + courier.getId() + " não tem role COURIER.");
        }

        if (!courier.isCourierAvailable()) {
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
        return deliveryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Entrega não encontrada com id: " + id));
    }

    protected Order loadOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Pedido não encontrado com id: " + id));
    }

    private DeliveryResponse toResponse(Delivery d) {
        return new DeliveryResponse(
                d.getId(),
                d.getCourier().getId(),
                d.getOrder().getId(),
                d.getStatus(),
                d.getPickupTime(),
                d.getDeliveryTime());
    }
}
