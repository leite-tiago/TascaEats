package pt.ul.fc.css.tascaeats.web;

import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pt.ul.fc.css.tascaeats.domain.UserRole;
import pt.ul.fc.css.tascaeats.service.ProductService;
import pt.ul.fc.css.tascaeats.services.BusinessException;
import pt.ul.fc.css.tascaeats.web_dto.CreateProductRequest;
import pt.ul.fc.css.tascaeats.web_dto.ProductResponse;
import pt.ul.fc.css.tascaeats.web_dto.UpdateProductRequest;

@RestController
@RequestMapping("/api/products")
public class ProductController {

  private final ProductService productService;

  public ProductController(ProductService productService) {
    this.productService = productService;
  }

  @PostMapping("/restaurant/{restaurantId}")
  @ResponseStatus(HttpStatus.CREATED)
  public ProductResponse addProduct(
      @PathVariable Long restaurantId, @RequestBody CreateProductRequest request) {
    return productService.addToRestaurant(restaurantId, request);
  }

  @GetMapping("/restaurant/{restaurantId}")
  public List<ProductResponse> listByRestaurant(@PathVariable Long restaurantId) {
    return productService.listByRestaurant(restaurantId);
  }

  @GetMapping("/menu/{menuId}")
  public List<ProductResponse> listByMenu(@PathVariable Long menuId) {
    return productService.listByMenu(menuId);
  }

  @GetMapping("/search")
  public List<ProductResponse> search(
      @org.springframework.web.bind.annotation.RequestParam(required = false) String name,
      @org.springframework.web.bind.annotation.RequestParam(required = false)
          java.math.BigDecimal minPrice,
      @org.springframework.web.bind.annotation.RequestParam(required = false)
          java.math.BigDecimal maxPrice,
      @org.springframework.web.bind.annotation.RequestParam(required = false)
          pt.ul.fc.css.tascaeats.domain.ProductCategory category,
      @org.springframework.web.bind.annotation.RequestParam(required = false) Boolean available,
      @org.springframework.web.bind.annotation.RequestParam(required = false) Integer minOrders,
      @org.springframework.web.bind.annotation.RequestParam(required = false)
          @org.springframework.format.annotation.DateTimeFormat(
              iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME)
          java.time.LocalDateTime from,
      @org.springframework.web.bind.annotation.RequestParam(required = false)
          @org.springframework.format.annotation.DateTimeFormat(
              iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME)
          java.time.LocalDateTime to,
      @org.springframework.web.bind.annotation.RequestParam(required = false) Long restaurantId,
      HttpSession session) {

    if (available != null) {
      UserRole sessionRole = (UserRole) session.getAttribute("USER_ROLE");
      if (sessionRole != UserRole.RESTAURANT_ADMIN && sessionRole != UserRole.COURIER) {
        throw new BusinessException(
            "Apenas administradores e entregadores podem filtrar pela disponibilidade dos"
                + " produtos.");
      }
    }

    return productService.search(
        name, minPrice, maxPrice, category, available, minOrders, from, to, restaurantId);
  }

  @PutMapping("/{id}")
  public ProductResponse update(@PathVariable Long id, @RequestBody UpdateProductRequest request) {
    return productService.update(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    productService.softDelete(id);
  }
}
