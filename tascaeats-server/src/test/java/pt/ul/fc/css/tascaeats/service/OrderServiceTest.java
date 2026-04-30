package pt.ul.fc.css.tascaeats.service;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import pt.ul.fc.css.tascaeats.domain.Address;
import pt.ul.fc.css.tascaeats.domain.AppUser;
import pt.ul.fc.css.tascaeats.domain.Order;
import pt.ul.fc.css.tascaeats.domain.OrderStatus;
import pt.ul.fc.css.tascaeats.domain.Product;
import pt.ul.fc.css.tascaeats.domain.Restaurant;
import pt.ul.fc.css.tascaeats.domain.RestaurantStatus;
import pt.ul.fc.css.tascaeats.domain.UserRole;
import pt.ul.fc.css.tascaeats.repository.AddressRepository;
import pt.ul.fc.css.tascaeats.repository.AppUserRepository;
import pt.ul.fc.css.tascaeats.repository.OrderRepository;
import pt.ul.fc.css.tascaeats.repository.ProductRepository;
import pt.ul.fc.css.tascaeats.repository.RestaurantRepository;
import pt.ul.fc.css.tascaeats.services.BusinessException;
import pt.ul.fc.css.tascaeats.services.NotFoundException;
import pt.ul.fc.css.tascaeats.web_dto.CreateOrderRequest;
import pt.ul.fc.css.tascaeats.web_dto.OrderItemRequest;
import pt.ul.fc.css.tascaeats.web_dto.OrderResponse;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class OrderServiceTest {

  @Autowired private OrderService orderService;

  @Autowired private AppUserRepository appUserRepository;

  @Autowired private RestaurantRepository restaurantRepository;

  @Autowired private ProductRepository productRepository;

  @Autowired private OrderRepository orderRepository;

  @Autowired private AddressRepository addressRepository;

  private AppUser customer;
  private AppUser courier;
  private Restaurant restaurant;
  private Product product1;
  private Product product2;
  private Address deliveryAddress;

  @BeforeEach
  void setUp() {
    AppUser admin =
        appUserRepository.save(
            new AppUser("Admin", "admin@test.com", "Rua A", "Lisboa", UserRole.RESTAURANT_ADMIN));
    customer =
        appUserRepository.save(
            new AppUser("Cliente", "cli@test.com", "Rua B", "Porto", UserRole.CUSTOMER));
    courier =
        appUserRepository.save(
            new AppUser("Courier", "courier@test.com", "Rua C", "Faro", UserRole.COURIER));

    restaurant = new Restaurant("Tasca", "123", "Rua D", "Lisboa", admin);
    restaurant.setStatus(RestaurantStatus.OPEN);
    restaurant = restaurantRepository.save(restaurant);

    product1 =
        productRepository.save(
            new Product("Francesinha", "Prato típico", new BigDecimal("12.50"), restaurant));
    product2 =
        productRepository.save(
            new Product("Bacalhau", "À Brás", new BigDecimal("15.00"), restaurant));
    deliveryAddress = addressRepository.save(new Address("Rua Entrega", "Lisboa", customer));
  }

  // ── H. Criação de um pedido ─────────────────────────────

  @Test
  void createOrder_succeeds() {
    List<OrderItemRequest> items =
        List.of(
            new OrderItemRequest(product1.getId(), 2), new OrderItemRequest(product2.getId(), 1));

    CreateOrderRequest req =
        new CreateOrderRequest(customer.getId(), deliveryAddress.getId(), items);

    OrderResponse resp = orderService.createOrder(req);

    assertNotNull(resp.id());
    assertEquals(OrderStatus.CREATED, resp.status());
    assertEquals(customer.getId(), resp.customerId());
    assertEquals(2, resp.items().size());

    // Total: 12.50*2 + 15.00*1 = 40.00
    assertEquals(0, new BigDecimal("40.00").compareTo(resp.totalPrice()));
  }

  @Test
  void createOrder_closedRestaurant_throwsBusinessException() {
    restaurant.setStatus(RestaurantStatus.CLOSED);
    restaurantRepository.save(restaurant);

    List<OrderItemRequest> items = List.of(new OrderItemRequest(product1.getId(), 1));
    CreateOrderRequest req =
        new CreateOrderRequest(customer.getId(), deliveryAddress.getId(), items);

    assertThrows(BusinessException.class, () -> orderService.createOrder(req));
  }

  @Test
  void createOrder_nonCustomerUser_throwsBusinessException() {
    List<OrderItemRequest> items = List.of(new OrderItemRequest(product1.getId(), 1));
    CreateOrderRequest req =
        new CreateOrderRequest(courier.getId(), deliveryAddress.getId(), items);

    assertThrows(BusinessException.class, () -> orderService.createOrder(req));
  }

  @Test
  void createOrder_unavailableProduct_throwsBusinessException() {
    product1.setAvailable(false);
    productRepository.save(product1);

    List<OrderItemRequest> items = List.of(new OrderItemRequest(product1.getId(), 1));
    CreateOrderRequest req =
        new CreateOrderRequest(customer.getId(), deliveryAddress.getId(), items);

    assertThrows(BusinessException.class, () -> orderService.createOrder(req));
  }

  @Test
  void createOrder_deletedProduct_throwsNotFoundException() {
    product1.setDeleted(true);
    productRepository.save(product1);

    List<OrderItemRequest> items = List.of(new OrderItemRequest(product1.getId(), 1));
    CreateOrderRequest req =
        new CreateOrderRequest(customer.getId(), deliveryAddress.getId(), items);

    assertThrows(NotFoundException.class, () -> orderService.createOrder(req));
  }

  @Test
  void createOrder_emptyItems_throwsBusinessException() {
    CreateOrderRequest req =
        new CreateOrderRequest(customer.getId(), deliveryAddress.getId(), List.of());

    assertThrows(BusinessException.class, () -> orderService.createOrder(req));
  }

  @Test
  void createOrder_zeroQuantity_throwsBusinessException() {
    List<OrderItemRequest> items = List.of(new OrderItemRequest(product1.getId(), 0));
    CreateOrderRequest req =
        new CreateOrderRequest(customer.getId(), deliveryAddress.getId(), items);

    assertThrows(BusinessException.class, () -> orderService.createOrder(req));
  }

  @Test
  void createOrder_productFromDifferentRestaurant_succeeds() {
    AppUser admin2 =
        appUserRepository.save(
            new AppUser("Admin2", "admin2@test.com", "Rua Z", "Faro", UserRole.RESTAURANT_ADMIN));
    Restaurant otherRestaurant = new Restaurant("Other", "999", "Rua Z", "Faro", admin2);
    otherRestaurant.setStatus(RestaurantStatus.OPEN);
    otherRestaurant = restaurantRepository.save(otherRestaurant);

    Product otherProduct =
        productRepository.save(
            new Product("Pizza", "Italiana", new BigDecimal("10.00"), otherRestaurant));

    List<OrderItemRequest> items =
        List.of(
            new OrderItemRequest(product1.getId(), 1),
            new OrderItemRequest(otherProduct.getId(), 1));
    CreateOrderRequest req =
        new CreateOrderRequest(customer.getId(), deliveryAddress.getId(), items);

    OrderResponse resp = orderService.createOrder(req);

    assertNotNull(resp.id());
    assertEquals(2, resp.items().size());
  }

  // ── Consultar pedidos ───────────────────────────────────

  @Test
  void getOrderById_succeeds() {
    OrderResponse created = createValidOrder();

    OrderResponse found = orderService.getOrderById(created.id());
    assertEquals(created.id(), found.id());
  }

  @Test
  void getOrderById_nonExistent_throwsNotFoundException() {
    assertThrows(NotFoundException.class, () -> orderService.getOrderById(99999L));
  }

  @Test
  void getOrdersByCustomer_returnsList() {
    createValidOrder();
    createValidOrder();

    List<OrderResponse> orders = orderService.getOrdersByCustomer(customer.getId());
    assertEquals(2, orders.size());
  }

  // ── J. Atualização de estado do pedido ──────────────────

  @Test
  void updateStatus_fromCreatedToPaid_requiresPayment_throwsBusinessException() {
    OrderResponse created = createValidOrder();

    // Cannot mark as PAID without payment
    assertThrows(
        BusinessException.class, () -> orderService.updateStatus(created.id(), OrderStatus.PAID));
  }

  @Test
  void updateStatus_toPreparing_requiresPaid_throwsBusinessException() {
    OrderResponse created = createValidOrder();

    // Cannot go to PREPARING without being PAID first
    assertThrows(
        BusinessException.class,
        () -> orderService.updateStatus(created.id(), OrderStatus.PREPARING));
  }

  @Test
  void updateStatus_alreadyDelivered_throwsBusinessException() {
    OrderResponse created = createValidOrder();

    // Simulate delivered status by force
    Order order = orderRepository.findById(created.id()).orElseThrow();
    order.setStatus(OrderStatus.DELIVERED);
    orderRepository.save(order);

    assertThrows(
        BusinessException.class, () -> orderService.updateStatus(created.id(), OrderStatus.READY));
  }

  // ── L. Cancelamento de pedido ───────────────────────────

  @Test
  void cancelOrder_created_succeeds() {
    OrderResponse created = createValidOrder();

    OrderResponse cancelled = orderService.cancelOrder(created.id());
    assertEquals(OrderStatus.CANCELLED, cancelled.status());
  }

  @Test
  void cancelOrder_preparing_throwsBusinessException() {
    OrderResponse created = createValidOrder();

    // Force to PREPARING state
    Order order = orderRepository.findById(created.id()).orElseThrow();
    order.setStatus(OrderStatus.PREPARING);
    orderRepository.save(order);

    assertThrows(BusinessException.class, () -> orderService.cancelOrder(created.id()));
  }

  @Test
  void cancelOrder_inDelivery_throwsBusinessException() {
    OrderResponse created = createValidOrder();

    Order order = orderRepository.findById(created.id()).orElseThrow();
    order.setStatus(OrderStatus.IN_DELIVERY);
    orderRepository.save(order);

    assertThrows(BusinessException.class, () -> orderService.cancelOrder(created.id()));
  }

  @Test
  void cancelOrder_nonExistent_throwsNotFoundException() {
    assertThrows(NotFoundException.class, () -> orderService.cancelOrder(99999L));
  }

  // ── Helpers ─────────────────────────────────────────────

  private OrderResponse createValidOrder() {
    Address deliveryAddress =
        addressRepository.save(new Address("Rua Entrega", "Lisboa", customer));
    List<OrderItemRequest> items = List.of(new OrderItemRequest(product1.getId(), 1));
    CreateOrderRequest req =
        new CreateOrderRequest(customer.getId(), deliveryAddress.getId(), items);
    return orderService.createOrder(req);
  }
}
