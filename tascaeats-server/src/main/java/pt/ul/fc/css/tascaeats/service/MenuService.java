package pt.ul.fc.css.tascaeats.service;

import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.tascaeats.domain.Menu;
import pt.ul.fc.css.tascaeats.domain.Product;
import pt.ul.fc.css.tascaeats.domain.Restaurant;
import pt.ul.fc.css.tascaeats.repository.MenuRepository;
import pt.ul.fc.css.tascaeats.repository.ProductRepository;
import pt.ul.fc.css.tascaeats.repository.RestaurantRepository;
import pt.ul.fc.css.tascaeats.repository.specification.MenuSpecification;
import pt.ul.fc.css.tascaeats.services.NotFoundException;
import pt.ul.fc.css.tascaeats.web_dto.MenuRequest;
import pt.ul.fc.css.tascaeats.web_dto.MenuResponse;
import pt.ul.fc.css.tascaeats.web_dto.ProductResponse;

@Service
@Transactional
public class MenuService {

  private final MenuRepository menuRepository;
  private final ProductRepository productRepository;
  private final RestaurantRepository restaurantRepository;

  public MenuService(
      MenuRepository menuRepository,
      ProductRepository productRepository,
      RestaurantRepository restaurantRepository) {
    this.menuRepository = menuRepository;
    this.productRepository = productRepository;
    this.restaurantRepository = restaurantRepository;
  }

  public MenuResponse createMenu(MenuRequest req) {
    Menu menu = new Menu(req.name());

    if (req.productIds() != null) {
      for (Long productId : req.productIds()) {
        Product product = loadProduct(productId);
        menu.addProduct(product);
      }
    }

    menu = menuRepository.save(menu);
    return toResponse(menu);
  }

  @Transactional(readOnly = true)
  public MenuResponse getMenuById(Long id) {
    return toResponse(loadMenu(id));
  }

  @Transactional(readOnly = true)
  public List<MenuResponse> findAll() {
    return menuRepository.findAll().stream().map(this::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public List<MenuResponse> search(String name, Integer minProducts, Double maxAvgPrice) {
    Specification<Menu> spec =
        Specification.where(MenuSpecification.nameContains(name))
            .and(MenuSpecification.hasMinProducts(minProducts))
            .and(MenuSpecification.hasMaxAveragePrice(maxAvgPrice));

    return menuRepository.findAll(spec).stream().map(this::toResponse).toList();
  }

  public MenuResponse addProductToMenu(Long menuId, Long productId) {
    Menu menu = loadMenu(menuId);
    Product product = loadProduct(productId);

    if (!menu.getProducts().contains(product)) {
      menu.addProduct(product);
      menu = menuRepository.save(menu);
    }

    return toResponse(menu);
  }

  public MenuResponse removeProductFromMenu(Long menuId, Long productId) {
    Menu menu = loadMenu(menuId);
    Product product = loadProduct(productId);

    menu.removeProduct(product);
    menu = menuRepository.save(menu);

    return toResponse(menu);
  }

  public void attachMenuToRestaurant(Long menuId, Long restaurantId) {
    Menu menu = loadMenu(menuId);
    Restaurant restaurant =
        restaurantRepository
            .findById(restaurantId)
            .orElseThrow(() -> new NotFoundException("Restaurante não encontrado."));

    restaurant.setCurrentMenu(menu);
    restaurantRepository.save(restaurant);
  }

  protected Menu loadMenu(Long id) {
    return menuRepository
        .findById(id)
        .orElseThrow(() -> new NotFoundException("Menu não encontrado com id: " + id));
  }

  protected Product loadProduct(Long id) {
    return productRepository
        .findActiveById(id)
        .orElseThrow(() -> new NotFoundException("Produto não encontrado com id: " + id));
  }

  private MenuResponse toResponse(Menu menu) {
    List<ProductResponse> productResponses =
        menu.getProducts().stream()
            .map(
                p ->
                    new ProductResponse(
                        p.getId(),
                        p.getName(),
                        p.getDescription(),
                        p.getPrice(),
                        p.isAvailable(),
                        p.getCategory() != null ? p.getCategory().name() : null,
                        p.getRestaurant().getId(),
                        p.getRestaurant().getName(),
                        p.getRestaurant().getStatus()))
            .toList();

    List<Long> restaurantIds =
        restaurantRepository.findByMenuId(menu.getId()).stream().map(Restaurant::getId).toList();

    return new MenuResponse(menu.getId(), menu.getName(), productResponses, restaurantIds);
  }
}
