package pt.ul.fc.css.tascaeats.web;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pt.ul.fc.css.tascaeats.service.RestaurantService;
import pt.ul.fc.css.tascaeats.web_dto.CreateRestaurantRequest;
import pt.ul.fc.css.tascaeats.web_dto.RestaurantResponse;
import pt.ul.fc.css.tascaeats.web_dto.UpdateRestaurantStatusRequest;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

  private final RestaurantService restaurantService;

  public RestaurantController(RestaurantService restaurantService) {
    this.restaurantService = restaurantService;
  }

  @PostMapping
  public RestaurantResponse create(@RequestBody CreateRestaurantRequest request) {
    return restaurantService.create(request);
  }

  @GetMapping("/search")
  public List<RestaurantResponse> search(
      @RequestParam(required = false) String name,
      @RequestParam(required = false) String address,
      @RequestParam(required = false) String cuisineType,
      @RequestParam(required = false) Boolean open,
      @RequestParam(required = false) Integer minReviews,
      @RequestParam(required = false) Integer minOrders,
      @RequestParam(required = false) java.math.BigDecimal maxAvgPrice) {
    return restaurantService.search(
        name, address, cuisineType, open, minReviews, minOrders, maxAvgPrice);
  }

  @PatchMapping("/{id}/status")
  public RestaurantResponse updateStatus(
      @PathVariable Long id, @RequestBody UpdateRestaurantStatusRequest request) {
    return restaurantService.updateStatus(id, request.status());
  }

  @GetMapping("/{id}")
  public RestaurantResponse getById(@PathVariable Long id) {
    return restaurantService.findById(id);
  }
}
