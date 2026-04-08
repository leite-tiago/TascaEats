package pt.ul.fc.css.tascaeats.service;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import pt.ul.fc.css.tascaeats.domain.AppUser;
import pt.ul.fc.css.tascaeats.domain.DeliveryStatus;
import pt.ul.fc.css.tascaeats.domain.Order;
import pt.ul.fc.css.tascaeats.domain.OrderStatus;
import pt.ul.fc.css.tascaeats.domain.Payment;
import pt.ul.fc.css.tascaeats.domain.PaymentType;
import pt.ul.fc.css.tascaeats.domain.Product;
import pt.ul.fc.css.tascaeats.domain.Restaurant;
import pt.ul.fc.css.tascaeats.domain.RestaurantStatus;
import pt.ul.fc.css.tascaeats.domain.UserRole;
import pt.ul.fc.css.tascaeats.repository.AppUserRepository;
import pt.ul.fc.css.tascaeats.repository.OrderRepository;
import pt.ul.fc.css.tascaeats.repository.PaymentRepository;
import pt.ul.fc.css.tascaeats.repository.ProductRepository;
import pt.ul.fc.css.tascaeats.repository.RestaurantRepository;
import pt.ul.fc.css.tascaeats.services.BusinessException;
import pt.ul.fc.css.tascaeats.services.NotFoundException;
import pt.ul.fc.css.tascaeats.web_dto.DeliveryResponse;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class DeliveryServiceTest {

    @Autowired
    private DeliveryService deliveryService;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    private AppUser customer;
    private AppUser courier;
    private Restaurant restaurant;
    private Product product;

    @BeforeEach
    void setUp() {
        AppUser admin = appUserRepository.save( new AppUser("Admin", "admin@test.com", "Rua A", "Lisboa", UserRole.RESTAURANT_ADMIN));
        customer = appUserRepository.save( new AppUser("Cliente", "cli@test.com", "Rua B", "Porto", UserRole.CUSTOMER));
        courier = appUserRepository.save( new AppUser("Courier", "courier@test.com", "Rua C", "Faro", UserRole.COURIER));

        restaurant = new Restaurant("Tasca", "123", "Rua D", "Lisboa", admin);
        restaurant.setStatus(RestaurantStatus.OPEN);
        restaurant = restaurantRepository.save(restaurant);

        product = productRepository.save( new Product("Francesinha", "Prato", new BigDecimal("12.50"), restaurant));
    }

    // ── K. Atribuição de entregador ─────────────────────────

    @Test
    void assignCourier_succeeds() {
        Long orderId = createReadyOrder();

        DeliveryResponse resp = deliveryService.assignCourier(orderId, courier.getId());

        assertNotNull(resp.id());
        assertEquals(courier.getId(), resp.courierId());
        assertEquals(orderId, resp.orderId());
        assertEquals(DeliveryStatus.ASSIGNED, resp.status());
    }

    @Test
    void assignCourier_orderNotReady_throwsBusinessException() {
        Long orderId = createCreatedOrder();

        assertThrows(BusinessException.class, () -> deliveryService.assignCourier(orderId, courier.getId()));
    }

    @Test
    void assignCourier_nonCourierUser_throwsBusinessException() {
        Long orderId = createReadyOrder();

        assertThrows(BusinessException.class, () -> deliveryService.assignCourier(orderId, customer.getId()));
    }

    @Test
    void assignCourier_unavailableCourier_throwsBusinessException() {
        courier.setCourierAvailable(false);
        appUserRepository.save(courier);

        Long orderId = createReadyOrder();

        assertThrows(BusinessException.class, () -> deliveryService.assignCourier(orderId, courier.getId()));
    }

    @Test
    void assignCourier_courierWithActiveDelivery_throwsBusinessException() {
        Long orderId1 = createReadyOrder();
        deliveryService.assignCourier(orderId1, courier.getId());

        // Courier now has an active delivery
        Long orderId2 = createReadyOrder();

        assertThrows(BusinessException.class, () -> deliveryService.assignCourier(orderId2, courier.getId()));
    }

    @Test
    void assignCourier_inactiveCourier_throwsBusinessException() {
        courier.setActive(false);
        appUserRepository.save(courier);

        Long orderId = createReadyOrder();

        assertThrows(BusinessException.class, () -> deliveryService.assignCourier(orderId, courier.getId()));
    }

    @Test
    void assignCourier_orderAlreadyHasDelivery_throwsBusinessException() {
        Long orderId = createReadyOrder();
        deliveryService.assignCourier(orderId, courier.getId());

        // Create another courier
        AppUser courier2 = appUserRepository.save( new AppUser("C2", "c2@test.com", "R", "C", UserRole.COURIER));

        assertThrows(BusinessException.class, () -> deliveryService.assignCourier(orderId, courier2.getId()));
    }

    // ── Ciclo de vida da entrega ────────────────────────────

    @Test
    void updatePickupTime_succeeds() {
        Long orderId = createReadyOrder();
        DeliveryResponse assigned = deliveryService.assignCourier(orderId, courier.getId());

        LocalDateTime pickupTime = LocalDateTime.now();
        DeliveryResponse pickedUp = deliveryService.updatePickupTime(assigned.id(), pickupTime);

        assertEquals(DeliveryStatus.PICKED_UP, pickedUp.status());
        assertNotNull(pickedUp.pickupTime());
    }

    @Test
    void updatePickupTime_notAssigned_throwsBusinessException() {
        Long orderId = createReadyOrder();
        DeliveryResponse assigned = deliveryService.assignCourier(orderId, courier.getId());

        // First pickup
        deliveryService.updatePickupTime(assigned.id(), LocalDateTime.now());

        // Try pickup again (now status is PICKED_UP, not ASSIGNED)
        assertThrows(BusinessException.class, () -> deliveryService.updatePickupTime(assigned.id(), LocalDateTime.now()));
    }

    @Test
    void updateDeliveryTime_succeeds() {
        Long orderId = createReadyOrder();
        DeliveryResponse assigned = deliveryService.assignCourier(orderId, courier.getId());

        deliveryService.updatePickupTime(assigned.id(), LocalDateTime.now());

        LocalDateTime deliveryTime = LocalDateTime.now().plusMinutes(30);
        DeliveryResponse delivered = deliveryService.updateDeliveryTime(assigned.id(), deliveryTime);

        assertEquals(DeliveryStatus.DELIVERED, delivered.status());
        assertNotNull(delivered.deliveryTime());
    }

    @Test
    void updateDeliveryTime_withoutPickup_throwsBusinessException() {
        Long orderId = createReadyOrder();
        DeliveryResponse assigned = deliveryService.assignCourier(orderId, courier.getId());

        assertThrows(BusinessException.class, () -> deliveryService.updateDeliveryTime(assigned.id(), LocalDateTime.now()));
    }

    @Test
    void updateDeliveryTime_alreadyDelivered_throwsBusinessException() {
        Long orderId = createReadyOrder();
        DeliveryResponse assigned = deliveryService.assignCourier(orderId, courier.getId());

        deliveryService.updatePickupTime(assigned.id(), LocalDateTime.now());
        deliveryService.updateDeliveryTime(assigned.id(), LocalDateTime.now().plusMinutes(30));

        assertThrows(BusinessException.class, () -> deliveryService.updateDeliveryTime(assigned.id(), LocalDateTime.now().plusHours(1)));
    }

    @Test
    void fullDeliveryFlow_courierBecomesAvailableAfterDelivery() {
        Long orderId = createReadyOrder();
        deliveryService.assignCourier(orderId, courier.getId());

        // Courier should be unavailable after assignment
        AppUser updatedCourier = appUserRepository.findById(courier.getId()).orElseThrow();
        assertFalse(updatedCourier.isCourierAvailable());

        // Complete the delivery cycle
        DeliveryResponse assigned = deliveryService.getDeliveryByOrderId(orderId);
        deliveryService.updatePickupTime(assigned.id(), LocalDateTime.now());
        deliveryService.updateDeliveryTime(assigned.id(), LocalDateTime.now().plusMinutes(30));

        // Courier should be available again
        updatedCourier = appUserRepository.findById(courier.getId()).orElseThrow();
        assertTrue(updatedCourier.isCourierAvailable());

        // Order should be DELIVERED
        Order order = orderRepository.findById(orderId).orElseThrow();
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }

    // ── Consultar entregas ──────────────────────────────────

    @Test
    void getDeliveryByOrderId_succeeds() {
        Long orderId = createReadyOrder();
        deliveryService.assignCourier(orderId, courier.getId());

        DeliveryResponse found = deliveryService.getDeliveryByOrderId(orderId);
        assertNotNull(found);
        assertEquals(orderId, found.orderId());
    }

    @Test
    void getDeliveryByOrderId_noDelivery_throwsNotFoundException() {
        Long orderId = createReadyOrder();
        assertThrows(NotFoundException.class, () -> deliveryService.getDeliveryByOrderId(orderId));
    }

    @Test
    void getDeliveriesByCourier_returnsList() {
        Long orderId = createReadyOrder();
        deliveryService.assignCourier(orderId, courier.getId());

        List<DeliveryResponse> deliveries = deliveryService.getDeliveriesByCourier(courier.getId());
        assertEquals(1, deliveries.size());
    }

    // ── Helpers ─────────────────────────────────────────────

    private Long createCreatedOrder() {
        Order order = new Order(customer, restaurant, "Rua Entrega");
        order.addItem(new pt.ul.fc.css.tascaeats.domain.OrderItem(product, 1));
        order.calculateTotal();
        order = orderRepository.save(order);
        return order.getId();
    }

    private Long createReadyOrder() {
        Order order = new Order(customer, restaurant, "Rua Entrega");
        order.addItem(new pt.ul.fc.css.tascaeats.domain.OrderItem(product, 1));
        order.calculateTotal();
        order = orderRepository.save(order);

        // Add payment
        Payment payment = new Payment(order.getTotalPrice(), PaymentType.MBWAY, order);
        paymentRepository.save(payment);
        order.setPayment(payment);
        order.setStatus(OrderStatus.READY);
        order = orderRepository.save(order);

        return order.getId();
    }
}
