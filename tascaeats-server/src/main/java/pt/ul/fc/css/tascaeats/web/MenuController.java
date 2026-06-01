package pt.ul.fc.css.tascaeats.web;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pt.ul.fc.css.tascaeats.service.MenuService;
import pt.ul.fc.css.tascaeats.web_dto.MenuRequest;
import pt.ul.fc.css.tascaeats.web_dto.MenuResponse;

@RestController
@RequestMapping("/api/menus")
public class MenuController {

  private final MenuService menuService;

  public MenuController(MenuService menuService) {
    this.menuService = menuService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public MenuResponse createMenu(@RequestBody MenuRequest request) {
    return menuService.createMenu(request);
  }

  @GetMapping("/{id}")
  public MenuResponse getMenuById(@PathVariable Long id) {
    return menuService.getMenuById(id);
  }

  @GetMapping("/search")
  public List<MenuResponse> search(
      @RequestParam(required = false) String name,
      @RequestParam(required = false) Integer minProducts,
      @RequestParam(required = false) Double maxAvgPrice) {
    return menuService.search(name, minProducts, maxAvgPrice);
  }

  @PostMapping("/{menuId}/products/{productId}")
  public MenuResponse addProductToMenu(@PathVariable Long menuId, @PathVariable Long productId) {
    return menuService.addProductToMenu(menuId, productId);
  }

  @DeleteMapping("/{menuId}/products/{productId}")
  public MenuResponse removeProductFromMenu(
      @PathVariable Long menuId, @PathVariable Long productId) {
    return menuService.removeProductFromMenu(menuId, productId);
  }

  @PatchMapping("/{menuId}/restaurant/{restaurantId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void attachMenuToRestaurant(@PathVariable Long menuId, @PathVariable Long restaurantId) {
    menuService.attachMenuToRestaurant(menuId, restaurantId);
  }
}
