package pt.ul.fc.css.tascaeats.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.tascaeats.domain.Product;
import pt.ul.fc.css.tascaeats.domain.ProductCategory;
import pt.ul.fc.css.tascaeats.domain.Restaurant;
import pt.ul.fc.css.tascaeats.repository.MenuRepository;
import pt.ul.fc.css.tascaeats.repository.ProductRepository;
import pt.ul.fc.css.tascaeats.services.NotFoundException;
import pt.ul.fc.css.tascaeats.web_dto.CreateProductRequest;
import pt.ul.fc.css.tascaeats.web_dto.ProductResponse;
import pt.ul.fc.css.tascaeats.web_dto.UpdateProductRequest;

/**
 * Serviço para gestão de produtos (cardápio).
 *
 * <p>Casos de uso: - F: Adicionar, remover e atualizar produtos no cardápio de um restaurante. - G:
 * Buscar produtos de um restaurante.
 *
 * <p>Regra de negócio: "Um produto associado a um pedido antigo não pode ser completamente removido
 * do cardápio (soft-delete)."
 */
@Service
@Transactional
public class ProductService {

  private final ProductRepository productRepository;
  private final RestaurantService restaurantService;
  private final MenuRepository menuRepo;

  public ProductService(
      ProductRepository productRepository,
      RestaurantService restaurantService,
      MenuRepository menuRepo) {
    this.productRepository = productRepository;
    this.restaurantService = restaurantService;
    this.menuRepo = menuRepo;
  }

  /**
   * Adiciona um produto ao cardápio de um restaurante.
   *
   * @param restaurantId ID do restaurante
   * @param req dados do novo produto
   * @return resposta com os dados criados
   */
  public ProductResponse addToRestaurant(Long restaurantId, CreateProductRequest req) {
    Restaurant restaurant = restaurantService.loadRestaurant(restaurantId);

    ProductCategory cat = ProductCategory.OTHER;
    if (req.category() != null) {
      try { cat = ProductCategory.valueOf(req.category()); } catch (Exception e) {}
    }

    Product product = new Product(req.name(), req.description(), req.price(), restaurant, cat);
    product.setAvailable(req.available());

    product = productRepository.save(product);
    return toResponse(product);
  }

  /** Lista todos os produtos. */
  @Transactional(readOnly = true)
  public List<ProductResponse> findAll() {
    return productRepository.findAll().stream().map(this::toResponse).toList();
  }

  /**
   * Lista os produtos visíveis de um restaurante.
   *
   * @param restaurantId ID do restaurante
   * @return lista de produtos
   */
  @Transactional(readOnly = true)
  public List<ProductResponse> listByRestaurant(Long restaurantId) {
    Restaurant restaurant = restaurantService.loadRestaurant(restaurantId);

    List<Product> products = productRepository.findVisibleByRestaurant(restaurantId);

    // Adiciona produtos do menu atual, se existir
    if (restaurant.getCurrentMenu() != null) {
      for (Product p : restaurant.getCurrentMenu().getProducts()) {
        if (!p.isDeleted() && !products.contains(p)) {
          products.add(p);
        }
      }
    }

    return products.stream().map(this::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public List<ProductResponse> listByMenu(Long menuId) {
    return menuRepo.findById(menuId)
        .orElseThrow(() -> new NotFoundException("Menu não encontrado"))
        .getProducts().stream()
        .filter(p -> !p.isDeleted())
        .map(this::toResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public ProductResponse findById(Long id) {
    return toResponse(loadProduct(id));
  }

  /** Pesquisa avançada de produtos de um restaurante (ou global) com filtros. */
  @Transactional(readOnly = true)
  public List<ProductResponse> search(
      String name,
      java.math.BigDecimal minPrice,
      java.math.BigDecimal maxPrice,
      pt.ul.fc.css.tascaeats.domain.ProductCategory category,
      Boolean available,
      Integer minOrders,
      java.time.LocalDateTime from,
      java.time.LocalDateTime to,
      Long restaurantId) {
 
    org.springframework.data.jpa.domain.Specification<Product> spec =
        org.springframework.data.jpa.domain.Specification.where(
                pt.ul.fc.css.tascaeats.repository.specification.ProductSpecification.nameContains(
                    name))
            .and(
                pt.ul.fc.css.tascaeats.repository.specification.ProductSpecification.priceBetween(
                    minPrice, maxPrice))
            .and(
                pt.ul.fc.css.tascaeats.repository.specification.ProductSpecification.hasCategory(
                    category))
            .and(
                pt.ul.fc.css.tascaeats.repository.specification.ProductSpecification.isAvailable(
                    available))
            .and(
                pt.ul.fc.css.tascaeats.repository.specification.ProductSpecification
                    .hasMinOrdersInPeriod(minOrders, from, to))
            .and(
                pt.ul.fc.css.tascaeats.repository.specification.ProductSpecification.belongsToRestaurant(
                    restaurantId));

    return productRepository.findAll(spec).stream().map(this::toResponse).toList();
  }

  /**
   * Atualiza os dados de um produto existente.
   *
   * @param id ID do produto
   * @param req novos dados
   * @return resposta atualizada
   */
  public ProductResponse update(Long id, UpdateProductRequest req) {
    Product product = loadProduct(id);

    product.setName(req.name());
    product.setDescription(req.description());
    product.setPrice(req.price());
    product.setAvailable(req.available());
    if (req.category() != null) {
      try { product.setCategory(ProductCategory.valueOf(req.category())); } catch (Exception e) {}
    }

    product = productRepository.save(product);
    return toResponse(product);
  }

  /**
   * Soft-delete de um produto. O produto deixa de aparecer no cardápio mas mantém-se na BD para
   * histórico de pedidos antigos.
   *
   * @param id ID do produto
   */
  public void softDelete(Long id) {
    Product product = loadProduct(id);
    product.setDeleted(true);
    product.setAvailable(false);
    productRepository.save(product);
  }

  /** Carrega um produto ativo pelo ID ou lança NotFoundException. */
  protected Product loadProduct(Long id) {
    return productRepository
        .findActiveById(id)
        .orElseThrow(() -> new NotFoundException("Produto não encontrado com id: " + id));
  }

  private ProductResponse toResponse(Product p) {
    return new ProductResponse(
        p.getId(),
        p.getName(),
        p.getDescription(),
        p.getPrice(),
        p.isAvailable(),
        p.getCategory() != null ? p.getCategory().name() : null,
        p.getRestaurant().getId(),
        p.getRestaurant().getName(),
        p.getRestaurant().getStatus());
  }
}
