package pt.ul.fc.css.tascaeats.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.tascaeats.domain.AppUser;
import pt.ul.fc.css.tascaeats.domain.Order;
import pt.ul.fc.css.tascaeats.domain.OrderItem;
import pt.ul.fc.css.tascaeats.domain.OrderStatus;
import pt.ul.fc.css.tascaeats.domain.Restaurant;
import pt.ul.fc.css.tascaeats.domain.Review;
import pt.ul.fc.css.tascaeats.repository.ReviewRepository;
import pt.ul.fc.css.tascaeats.services.BusinessException;
import pt.ul.fc.css.tascaeats.services.NotFoundException;
import pt.ul.fc.css.tascaeats.web_dto.ReviewRequest;
import pt.ul.fc.css.tascaeats.web_dto.ReviewResponse;

@Service
@Transactional
public class ReviewService {

  private final ReviewRepository reviewRepository;
  private final UserService userService;
  private final RestaurantService restaurantService;
  private final OrderService orderService;

  public ReviewService(
      ReviewRepository reviewRepository,
      UserService userService,
      RestaurantService restaurantService,
      OrderService orderService) {
    this.reviewRepository = reviewRepository;
    this.userService = userService;
    this.restaurantService = restaurantService;
    this.orderService = orderService;
  }

  public ReviewResponse createReview(ReviewRequest req) {
    AppUser customer = userService.loadUser(req.customerId());
    Restaurant restaurant = restaurantService.loadRestaurant(req.restaurantId());
    Order order = orderService.loadOrder(req.orderId());

    if (!order.getCustomer().getId().equals(customer.getId())) {
      throw new BusinessException("O pedido não pertence a este cliente.");
    }

    if (order.getStatus() != OrderStatus.DELIVERED) {
      throw new BusinessException("Apenas pedidos entregues podem ser avaliados.");
    }

    boolean hasProductFromRestaurant = false;
    for (OrderItem item : order.getItems()) {
      if (item.getProduct().getRestaurant().getId().equals(restaurant.getId())) {
        hasProductFromRestaurant = true;
        break;
      }
    }

    if (!hasProductFromRestaurant) {
      throw new BusinessException("O pedido não contém produtos deste restaurante.");
    }

    if (reviewRepository.findByOrderIdAndRestaurantId(req.orderId(), req.restaurantId()).isPresent()) {
      throw new BusinessException("Este restaurante já foi avaliado nesta encomenda.");
    }

    Review review = new Review(req.rating(), req.comment(), customer, restaurant, order);
    review = reviewRepository.save(review);

    return toResponse(review);
  }

  @Transactional(readOnly = true)
  public ReviewResponse getReviewById(Long id) {
    Review review =
        reviewRepository
            .findById(id)
            .orElseThrow(() -> new NotFoundException("Avaliação não encontrada com id: " + id));
    return toResponse(review);
  }

  @Transactional(readOnly = true)
  public java.util.List<ReviewResponse> getReviewsByRestaurant(Long restaurantId) {
    return reviewRepository.findByRestaurantId(restaurantId).stream()
        .map(this::toResponse)
        .toList();
  }

  private ReviewResponse toResponse(Review review) {
    return new ReviewResponse(
        review.getId(),
        review.getRating(),
        review.getComment(),
        review.getCreatedAt(),
        review.getCustomer().getId(),
        review.getCustomer().getName(),
        review.getRestaurant().getId(),
        review.getOrder().getId());
  }
}
