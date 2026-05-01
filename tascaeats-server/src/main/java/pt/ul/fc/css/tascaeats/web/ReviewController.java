package pt.ul.fc.css.tascaeats.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pt.ul.fc.css.tascaeats.service.ReviewService;
import pt.ul.fc.css.tascaeats.web_dto.ReviewRequest;
import pt.ul.fc.css.tascaeats.web_dto.ReviewResponse;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

  private final ReviewService reviewService;

  public ReviewController(ReviewService reviewService) {
    this.reviewService = reviewService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public ReviewResponse createReview(@RequestBody ReviewRequest request) {
    return reviewService.createReview(request);
  }

  @GetMapping("/{id}")
  public ReviewResponse getReviewById(@PathVariable Long id) {
    return reviewService.getReviewById(id);
  }

  @GetMapping("/restaurant/{restaurantId}")
  public java.util.List<ReviewResponse> getReviewsByRestaurant(@PathVariable Long restaurantId) {
    return reviewService.getReviewsByRestaurant(restaurantId);
  }
}
