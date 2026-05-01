package pt.ul.fc.css.tascaeats.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.tascaeats.domain.Address;
import pt.ul.fc.css.tascaeats.domain.AppUser;
import pt.ul.fc.css.tascaeats.domain.Order;
import pt.ul.fc.css.tascaeats.domain.OrderItem;
import pt.ul.fc.css.tascaeats.domain.OrderStatus;
import pt.ul.fc.css.tascaeats.domain.Product;
import pt.ul.fc.css.tascaeats.domain.UserRole;
import pt.ul.fc.css.tascaeats.repository.AddressRepository;
import pt.ul.fc.css.tascaeats.repository.AppUserRepository;
import pt.ul.fc.css.tascaeats.repository.OrderRepository;
import pt.ul.fc.css.tascaeats.services.BusinessException;
import pt.ul.fc.css.tascaeats.services.NotFoundException;
import pt.ul.fc.css.tascaeats.web_dto.AddressDto;
import pt.ul.fc.css.tascaeats.web_dto.CreateOrderRequest;
import pt.ul.fc.css.tascaeats.web_dto.OrderItemRequest;
import pt.ul.fc.css.tascaeats.web_dto.OrderItemResponse;
import pt.ul.fc.css.tascaeats.web_dto.OrderResponse;

/**
 * Serviço para gestão de pedidos.
 *
 * <p>Casos de uso: - H: Criação de pedido. - J: Atualização de estado do pedido. - L: Cancelamento
 * de pedido.
 *
 * <p>Regras de negócio: - Um mesmo pedido pode conter produtos de diferentes restaurantes. - Não é
 * possível adicionar produtos indisponíveis ao pedido. - Um pedido não avança para preparação sem
 * estar pago. - Um pedido não pode ser cancelado se já estiver em preparo. - O sistema deve
 * associar, automaticamente, um entregador a um pedido.
 */
@Service
@Transactional
public class OrderService {

  private final OrderRepository orderRepository;
  private final UserService userService;
  private final ProductService productService;
  private final AddressRepository addressRepository;
  private final AppUserRepository appUserRepository;
  private final DeliveryService deliveryService;
  private final pt.ul.fc.css.tascaeats.repository.ReviewRepository reviewRepository;

  public OrderService(
      OrderRepository orderRepository,
      UserService userService,
      ProductService productService,
      AddressRepository addressRepository,
      AppUserRepository appUserRepository,
      DeliveryService deliveryService,
      pt.ul.fc.css.tascaeats.repository.ReviewRepository reviewRepository) {
    this.orderRepository = orderRepository;
    this.userService = userService;
    this.productService = productService;
    this.addressRepository = addressRepository;
    this.appUserRepository = appUserRepository;
    this.deliveryService = deliveryService;
    this.reviewRepository = reviewRepository;
  }

  public OrderResponse createOrder(CreateOrderRequest req) {
    AppUser customer = userService.loadUser(req.customerId());

    if (customer.getRole() != UserRole.CUSTOMER) {
      throw new BusinessException("O utilizador #" + customer.getId() + " não é cliente.");
    }

    if (!customer.isActive()) {
      throw new BusinessException("O cliente #" + customer.getId() + " está inativo.");
    }

    Address deliveryAddress = addressRepository
        .findById(req.deliveryAddressId())
        .orElseThrow(() -> new NotFoundException("Morada não encontrada."));

    if (!deliveryAddress.getUser().getId().equals(customer.getId())) {
      throw new BusinessException("A morada não pertence a este cliente.");
    }

    if (req.items() == null || req.items().isEmpty()) {
      throw new BusinessException("O pedido deve conter pelo menos um item.");
    }

    Order order = new Order(customer, deliveryAddress);

    for (OrderItemRequest itemReq : req.items()) {
      if (itemReq.quantity() <= 0) {
        throw new BusinessException(
            "A quantidade do produto #" + itemReq.productId() + " deve ser maior que zero.");
      }

      Product product = productService.loadProduct(itemReq.productId());
      validateProductAvailable(product);

      if (product.getRestaurant().getStatus() != pt.ul.fc.css.tascaeats.domain.RestaurantStatus.OPEN) {
        throw new BusinessException(
            "O restaurante " + product.getRestaurant().getName() + " está fechado.");
      }

      order.addItem(new OrderItem(product, itemReq.quantity()));
    }

    order.calculateTotal();
    order = orderRepository.save(order);

    return toResponse(order);
  }

  @Transactional(readOnly = true)
  public OrderResponse getOrderById(Long id) {
    return toResponse(loadOrder(id));
  }

  @Transactional(readOnly = true)
  public List<OrderResponse> findAll() {
    return orderRepository.findAll().stream().map(this::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public List<OrderResponse> getOrdersByCustomer(Long customerId) {
    userService.loadUser(customerId);
    return orderRepository.findByCustomerId(customerId).stream().map(this::toResponse).toList();
  }

  public OrderResponse updateStatus(Long orderId, OrderStatus status) {
    Order order = loadOrder(orderId);

    if (order.getStatus() == OrderStatus.DELIVERED || order.getStatus() == OrderStatus.CANCELLED) {
      throw new BusinessException(
          "O pedido #" + orderId + " já está finalizado com estado " + order.getStatus() + ".");
    }

    if (status == OrderStatus.PAID && order.getPayment() == null) {
      throw new BusinessException(
          "Não é possível marcar o pedido como PAID sem pagamento associado.");
    }

    if (status == OrderStatus.PREPARING) {
      validatePaidBeforePreparing(order);
    }

    if (status == OrderStatus.CANCELLED) {
      validateCancellable(order);
    }

    order.setStatus(status);
    order = orderRepository.save(order);

    if (status == OrderStatus.READY) {
      assignCourierToOrder(order);
    }

    return toResponse(order);
  }

  public OrderResponse cancelOrder(Long orderId) {
    Order order = loadOrder(orderId);
    validateCancellable(order);

    order.setStatus(OrderStatus.CANCELLED);
    order = orderRepository.save(order);

    return toResponse(order);
  }

  public void assignCourierToOrder(Order order) {
    List<AppUser> couriers = appUserRepository.findByRole(UserRole.COURIER);
    for (AppUser courier : couriers) {
      if (courier.isActive() && courier.isCourierAvailable()) {
        try {
          deliveryService.assignCourier(order.getId(), courier.getId());
          return;
        } catch (Exception e) {
          // Ignora e tenta o próximo
        }
      }
    }
  }

  protected Order loadOrder(Long id) {
    return orderRepository
        .findById(id)
        .orElseThrow(() -> new NotFoundException("Pedido não encontrado com id: " + id));
  }

  protected void validateProductAvailable(Product product) {
    if (product.isDeleted() || !product.isAvailable()) {
      throw new BusinessException(
          "O produto #" + product.getId() + " está indisponível para pedido.");
    }
  }

  protected void validateCancellable(Order order) {
    if (!order.isCancellable()) {
      throw new BusinessException(
          "O pedido #"
              + order.getId()
              + " não pode ser cancelado no estado "
              + order.getStatus()
              + ".");
    }
  }

  protected void validatePaidBeforePreparing(Order order) {
    if (order.getStatus() != OrderStatus.PAID) {
      throw new BusinessException(
          "O pedido #" + order.getId() + " só pode avançar para PREPARING após pagamento.");
    }

    if (order.getPayment() == null) {
      throw new BusinessException("O pedido #" + order.getId() + " não tem pagamento associado.");
    }
  }

  private OrderResponse toResponse(Order o) {
    List<OrderItemResponse> items = o.getItems().stream()
        .map(
            i -> new OrderItemResponse(
                i.getProduct().getId(),
                i.getProduct().getName(),
                i.getQuantity(),
                i.getUnitPrice(),
                i.getSubtotal(),
                i.getProduct().getRestaurant().getName(),
                i.getProduct().getRestaurant().getId()))
        .toList();

    AddressDto addressDto = new AddressDto(
        o.getDeliveryAddress().getId(),
        o.getDeliveryAddress().getAddress(),
        o.getDeliveryAddress().getCity(),
        o.getDeliveryAddress().getUser().getId());

    return new OrderResponse(
        o.getId(),
        o.getCreatedAt(),
        o.getTotalPrice(),
        addressDto,
        o.getStatus(),
        o.getCustomer().getId(),
        items,
        reviewRepository.findByOrderId(o.getId()).stream()
            .map(r -> r.getRestaurant().getId())
            .toList());
  }
}
