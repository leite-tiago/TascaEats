package pt.ul.fc.css.tascaeats.service;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import pt.ul.fc.css.tascaeats.domain.AppUser;
import pt.ul.fc.css.tascaeats.domain.Order;
import pt.ul.fc.css.tascaeats.domain.OrderStatus;
import pt.ul.fc.css.tascaeats.domain.Product;
import pt.ul.fc.css.tascaeats.domain.Restaurant;
import pt.ul.fc.css.tascaeats.domain.RestaurantStatus;
import pt.ul.fc.css.tascaeats.domain.UserRole;
import pt.ul.fc.css.tascaeats.repository.AppUserRepository;
import pt.ul.fc.css.tascaeats.repository.OrderRepository;
import pt.ul.fc.css.tascaeats.repository.ProductRepository;
import pt.ul.fc.css.tascaeats.repository.RestaurantRepository;
import pt.ul.fc.css.tascaeats.services.BusinessException;
import pt.ul.fc.css.tascaeats.services.NotFoundException;
import pt.ul.fc.css.tascaeats.web_dto.CreateOrderRequest;
import pt.ul.fc.css.tascaeats.web_dto.CreatePaymentRequest;
import pt.ul.fc.css.tascaeats.web_dto.OrderItemRequest;
import pt.ul.fc.css.tascaeats.web_dto.PaymentResponse;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class PaymentServiceTest {

  @Autowired private PaymentService paymentService;

  @Autowired private OrderService orderService;

  @Autowired private AppUserRepository appUserRepository;

  @Autowired private RestaurantRepository restaurantRepository;

  @Autowired private ProductRepository productRepository;

  @Autowired private OrderRepository orderRepository;

  @Autowired private pt.ul.fc.css.tascaeats.repository.AddressRepository addressRepository;

  private AppUser customer;
  private Restaurant restaurant;
  private Product product;
  private pt.ul.fc.css.tascaeats.domain.Address deliveryAddress;

  @BeforeEach
  void setUp() {
    AppUser admin =
        appUserRepository.save(
            new AppUser("Admin", "admin@test.com", "Rua A", "Lisboa", UserRole.RESTAURANT_ADMIN));
    customer =
        appUserRepository.save(
            new AppUser("Cliente", "cli@test.com", "Rua B", "Porto", UserRole.CUSTOMER));

    restaurant = new Restaurant("Tasca", "123", "Rua D", "Lisboa", admin);
    restaurant.setStatus(RestaurantStatus.OPEN);
    restaurant = restaurantRepository.save(restaurant);

    product =
        productRepository.save(
            new Product("Francesinha", "Prato", new BigDecimal("12.50"), restaurant));
    deliveryAddress =
        addressRepository.save(
            new pt.ul.fc.css.tascaeats.domain.Address("Rua Entrega", "Lisboa", customer));
  }

  // ── I. Registo e processamento de pagamento ─────────────

  @Test
  void processPayment_succeeds() {
    Long orderId = createOrder();

    CreatePaymentRequest payReq =
        new CreatePaymentRequest("MBWAY", new BigDecimal("12.50"), null, "912345678", null);

    PaymentResponse resp = paymentService.processPayment(orderId, payReq);

    assertNotNull(resp.id());
    assertEquals("MBWAY", resp.paymentType());
    assertEquals(0, new BigDecimal("12.50").compareTo(resp.amount()));
    assertEquals(orderId, resp.orderId());
    assertNotNull(resp.paidAt());

    // Verify order status changed to PAID
    var order = orderService.getOrderById(orderId);
    assertEquals(OrderStatus.PAID, order.status());
  }

  @Test
  void processPayment_wrongAmount_throwsBusinessException() {
    Long orderId = createOrder();

    CreatePaymentRequest payReq =
        new CreatePaymentRequest(
            "CASH", new BigDecimal("99.99"), null, null, new BigDecimal("0.00"));

    assertThrows(BusinessException.class, () -> paymentService.processPayment(orderId, payReq));
  }

  @Test
  void processPayment_alreadyPaid_throwsBusinessException() {
    Long orderId = createOrder();
    paymentService.processPayment(
        orderId,
        new CreatePaymentRequest("MULTIBANCO", new BigDecimal("12.50"), "VISA", null, null));

    // Try to pay again
    assertThrows(
        BusinessException.class,
        () ->
            paymentService.processPayment(
                orderId,
                new CreatePaymentRequest(
                    "CASH", new BigDecimal("12.50"), null, null, new BigDecimal("0.00"))));
  }

  @Test
  void processPayment_orderNotCreated_throwsBusinessException() {
    Long orderId = createOrder();

    // Force order to CANCELLED status
    Order order = orderRepository.findById(orderId).orElseThrow();
    order.setStatus(OrderStatus.CANCELLED);
    orderRepository.save(order);

    CreatePaymentRequest payReq =
        new CreatePaymentRequest(
            "CASH", new BigDecimal("12.50"), null, null, new BigDecimal("0.00"));

    assertThrows(BusinessException.class, () -> paymentService.processPayment(orderId, payReq));
  }

  @Test
  void processPayment_nonExistentOrder_throwsNotFoundException() {
    CreatePaymentRequest payReq =
        new CreatePaymentRequest("CASH", BigDecimal.TEN, null, null, new BigDecimal("0.00"));

    assertThrows(NotFoundException.class, () -> paymentService.processPayment(99999L, payReq));
  }

  @Test
  void processPayment_multibanco_succeeds() {
    Long orderId = createOrder();
    PaymentResponse resp =
        paymentService.processPayment(
            orderId,
            new CreatePaymentRequest("MULTIBANCO", new BigDecimal("12.50"), "VISA", null, null));
    assertEquals("MULTIBANCO", resp.paymentType());
  }

  @Test
  void processPayment_cash_succeeds() {
    Long orderId = createOrder();
    PaymentResponse resp =
        paymentService.processPayment(
            orderId,
            new CreatePaymentRequest(
                "CASH", new BigDecimal("12.50"), null, null, new BigDecimal("0.00")));
    assertEquals("CASH", resp.paymentType());
  }

  // ── Consultar pagamento ─────────────────────────────────

  @Test
  void getPaymentByOrderId_succeeds() {
    Long orderId = createOrder();
    paymentService.processPayment(
        orderId,
        new CreatePaymentRequest("MBWAY", new BigDecimal("12.50"), null, "912345678", null));

    PaymentResponse found = paymentService.getPaymentByOrderId(orderId);
    assertNotNull(found);
    assertEquals(orderId, found.orderId());
  }

  @Test
  void getPaymentByOrderId_noPayment_throwsNotFoundException() {
    Long orderId = createOrder();
    assertThrows(NotFoundException.class, () -> paymentService.getPaymentByOrderId(orderId));
  }

  // ── Helpers ─────────────────────────────────────────────

  private Long createOrder() {
    List<OrderItemRequest> items = List.of(new OrderItemRequest(product.getId(), 1));
    CreateOrderRequest req =
        new CreateOrderRequest(customer.getId(), deliveryAddress.getId(), items);
    return orderService.createOrder(req).id();
  }
}
