package pt.ul.fc.css.tascaeats.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pt.ul.fc.css.tascaeats.domain.AppUser;
import pt.ul.fc.css.tascaeats.domain.Order;
import pt.ul.fc.css.tascaeats.domain.OrderItem;
import pt.ul.fc.css.tascaeats.domain.OrderStatus;
import pt.ul.fc.css.tascaeats.domain.Product;
import pt.ul.fc.css.tascaeats.domain.Restaurant;
import pt.ul.fc.css.tascaeats.domain.RestaurantStatus;
import pt.ul.fc.css.tascaeats.domain.UserRole;
import pt.ul.fc.css.tascaeats.repository.OrderRepository;
import pt.ul.fc.css.tascaeats.services.BusinessException;
import pt.ul.fc.css.tascaeats.services.NotFoundException;
import pt.ul.fc.css.tascaeats.web_dto.CreateOrderRequest;
import pt.ul.fc.css.tascaeats.web_dto.OrderItemRequest;
import pt.ul.fc.css.tascaeats.web_dto.OrderItemResponse;
import pt.ul.fc.css.tascaeats.web_dto.OrderResponse;

/**
 * Serviço para gestão de pedidos.
 *
 * Casos de uso:
 * - H: Criação de pedido.
 * - J: Atualização de estado do pedido.
 * - L: Cancelamento de pedido.
 *
 * Regras de negócio:
 * - Não é possível fazer pedido a restaurantes fechados.
 * - Não é possível adicionar produtos indisponíveis ao pedido.
 * - Um pedido não avança para preparação sem estar pago.
 * - Um pedido não pode ser cancelado se já estiver em preparo.
 */
@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserService userService;
    private final RestaurantService restaurantService;
    private final ProductService productService;

    public OrderService(OrderRepository orderRepository, UserService userService,
            RestaurantService restaurantService, ProductService productService) {
        this.orderRepository = orderRepository;
        this.userService = userService;
        this.restaurantService = restaurantService;
        this.productService = productService;
    }

    public OrderResponse createOrder(CreateOrderRequest req) {
        AppUser customer = userService.loadUser(req.customerId());
        Restaurant restaurant = restaurantService.loadRestaurant(req.restaurantId());

        if (customer.getRole() != UserRole.CUSTOMER) {
            throw new BusinessException("O utilizador #" + customer.getId() + " não é cliente.");
        }

        if (!customer.isActive()) {
            throw new BusinessException("O cliente #" + customer.getId() + " está inativo.");
        }

        validateRestaurantOpen(restaurant);

        if (req.items() == null || req.items().isEmpty()) {
            throw new BusinessException("O pedido deve conter pelo menos um item.");
        }

        Order order = new Order(customer, restaurant, req.deliveryAddress());

        for (OrderItemRequest itemReq : req.items()) {
            if (itemReq.quantity() <= 0) {
                throw new BusinessException("A quantidade do produto #" + itemReq.productId() + " deve ser maior que zero.");
            }

            Product product = productService.loadProduct(itemReq.productId());
            validateProductAvailable(product);

            if (!product.getRestaurant().getId().equals(restaurant.getId())) {
                throw new BusinessException("O produto #" + product.getId() + " não pertence ao restaurante selecionado.");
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
    public List<OrderResponse> getOrdersByCustomer(Long customerId) {
        userService.loadUser(customerId);
        return orderRepository.findByCustomerId(customerId).stream().map(this::toResponse).toList();
    }

    public OrderResponse updateStatus(Long orderId, OrderStatus status) {
        Order order = loadOrder(orderId);

        if (order.getStatus() == OrderStatus.DELIVERED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new BusinessException("O pedido #" + orderId + " já está finalizado com estado " + order.getStatus() + ".");
        }

        if (status == OrderStatus.PAID && order.getPayment() == null) {
            throw new BusinessException("Não é possível marcar o pedido como PAID sem pagamento associado.");
        }

        if (status == OrderStatus.PREPARING) {
            validatePaidBeforePreparing(order);
        }

        if (status == OrderStatus.CANCELLED) {
            validateCancellable(order);
        }

        order.setStatus(status);
        order = orderRepository.save(order);

        return toResponse(order);
    }

    public OrderResponse cancelOrder(Long orderId) {
        Order order = loadOrder(orderId);
        validateCancellable(order);

        order.setStatus(OrderStatus.CANCELLED);
        order = orderRepository.save(order);

        return toResponse(order);
    }

    protected Order loadOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Pedido não encontrado com id: " + id));
    }

    protected void validateRestaurantOpen(Restaurant restaurant) {
        if (restaurant.getStatus() != RestaurantStatus.OPEN) {
            throw new BusinessException("Não é possível criar pedido: restaurante #" + restaurant.getId() + " está fechado.");
        }
    }

    protected void validateProductAvailable(Product product) {
        if (product.isDeleted() || !product.isAvailable()) {
            throw new BusinessException("O produto #" + product.getId() + " está indisponível para pedido.");
        }
    }

    protected void validateCancellable(Order order) {
        if (!order.isCancellable()) {
            throw new BusinessException("O pedido #" + order.getId() + " não pode ser cancelado no estado "
                    + order.getStatus() + ".");
        }
    }

    protected void validatePaidBeforePreparing(Order order) {
        if (order.getStatus() != OrderStatus.PAID) {
            throw new BusinessException("O pedido #" + order.getId() + " só pode avançar para PREPARING após pagamento.");
        }

        if (order.getPayment() == null) {
            throw new BusinessException("O pedido #" + order.getId() + " não tem pagamento associado.");
        }
    }

    private OrderResponse toResponse(Order o) {
        List<OrderItemResponse> items = o.getItems().stream()
                .map(i -> new OrderItemResponse(
                        i.getProduct().getId(),
                        i.getProduct().getName(),
                        i.getQuantity(),
                        i.getUnitPrice(),
                        i.getSubtotal()))
                .toList();

        return new OrderResponse(
                o.getId(),
                o.getCreatedAt(),
                o.getTotalPrice(),
                o.getDeliveryAddress(),
                o.getStatus(),
                o.getCustomer().getId(),
                o.getRestaurant().getId(),
                items);
    }
}
