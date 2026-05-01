package pt.ul.fc.css.tascaeats.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.tascaeats.domain.AppUser;
import pt.ul.fc.css.tascaeats.domain.Restaurant;
import pt.ul.fc.css.tascaeats.domain.RestaurantStatus;
import pt.ul.fc.css.tascaeats.domain.UserRole;
import pt.ul.fc.css.tascaeats.repository.RestaurantRepository;
import pt.ul.fc.css.tascaeats.services.BusinessException;
import pt.ul.fc.css.tascaeats.services.NotFoundException;
import pt.ul.fc.css.tascaeats.web_dto.CreateRestaurantRequest;
import pt.ul.fc.css.tascaeats.web_dto.RestaurantResponse;

/**
 * Serviço para gestão de restaurantes.
 *
 * <p>Casos de uso: - D: Buscar por restaurantes (por nome ou cidade). - E: Criação de restaurantes
 * e gestão do seu estado (aberto/fechado).
 */
@Service
@Transactional
public class RestaurantService {

  private final RestaurantRepository restaurantRepository;
  private final UserService userService;

  public RestaurantService(RestaurantRepository restaurantRepository, UserService userService) {
    this.restaurantRepository = restaurantRepository;
    this.userService = userService;
  }

  /**
   * Cria um novo restaurante associado a um administrador.
   *
   * @param req dados do novo restaurante
   * @return resposta com os dados criados
   * @throws BusinessException se o utilizador não for RESTAURANT_ADMIN
   */
  public RestaurantResponse create(CreateRestaurantRequest req) {
    AppUser admin = userService.loadUser(req.adminId());

    if (admin.getRole() != UserRole.RESTAURANT_ADMIN) {
      throw new BusinessException(
          "O utilizador com id " + req.adminId() + " não é um administrador de restaurante.");
    }

    Restaurant restaurant = new Restaurant(req.name(), req.nif(), req.address(), req.city(), admin);

    restaurant = restaurantRepository.save(restaurant);
    return toResponse(restaurant);
  }

  /** Lista todos os restaurantes. */
  @Transactional(readOnly = true)
  public List<RestaurantResponse> findAll() {
    return restaurantRepository.findAll().stream().map(this::toResponse).toList();
  }

  /**
   * Atualiza o estado do restaurante (aberto/fechado).
   *
   * @param id ID do restaurante
   * @param status novo estado
   * @return resposta atualizada
   */
  public RestaurantResponse updateStatus(Long id, RestaurantStatus status) {
    Restaurant restaurant = loadRestaurant(id);
    restaurant.setStatus(status);
    restaurant = restaurantRepository.save(restaurant);
    return toResponse(restaurant);
  }

  /** Pesquisa um restaurante pelo ID. */
  @Transactional(readOnly = true)
  public RestaurantResponse findById(Long id) {
    return toResponse(loadRestaurant(id));
  }

  /** Pesquisa restaurantes com múltiplos filtros avançados. */
  @Transactional(readOnly = true)
  public List<RestaurantResponse> search(
      String name,
      String address,
      String cuisineType,
      Boolean open,
      Integer minReviews,
      Integer minOrders,
      java.math.BigDecimal maxAvgPrice) {
    org.springframework.data.jpa.domain.Specification<Restaurant> spec =
        org.springframework.data.jpa.domain.Specification.where(
                pt.ul.fc.css.tascaeats.repository.specification.RestaurantSpecification
                    .nameContains(name))
            .and(
                pt.ul.fc.css.tascaeats.repository.specification.RestaurantSpecification
                    .addressContains(address))
            .and(
                pt.ul.fc.css.tascaeats.repository.specification.RestaurantSpecification
                    .hasCuisineType(cuisineType))
            .and(
                pt.ul.fc.css.tascaeats.repository.specification.RestaurantSpecification.isOpen(
                    open))
            .and(
                pt.ul.fc.css.tascaeats.repository.specification.RestaurantSpecification
                    .hasMinReviews(minReviews))
            .and(
                pt.ul.fc.css.tascaeats.repository.specification.RestaurantSpecification
                    .hasMinOrders(minOrders))
            .and(
                pt.ul.fc.css.tascaeats.repository.specification.RestaurantSpecification
                    .hasMaxAveragePrice(maxAvgPrice));

    return restaurantRepository.findAll(spec).stream().map(this::toResponse).toList();
  }

  /** Carrega um restaurante pelo ID ou lança NotFoundException. */
  protected Restaurant loadRestaurant(Long id) {
    return restaurantRepository
        .findById(id)
        .orElseThrow(() -> new NotFoundException("Restaurante não encontrado com id: " + id));
  }

  private RestaurantResponse toResponse(Restaurant r) {
    Long menuId = (r.getCurrentMenu() != null) ? r.getCurrentMenu().getId() : null;
    List<pt.ul.fc.css.tascaeats.domain.Review> reviews = r.getReviews();
    double avgRating = reviews.stream().mapToInt(pt.ul.fc.css.tascaeats.domain.Review::getRating).average().orElse(0.0);
    int reviewCount = reviews.size();

    return new RestaurantResponse(
        r.getId(),
        r.getName(),
        r.getNif(),
        r.getAddress(),
        r.getCity(),
        r.getStatus(),
        r.getCuisineType(),
        r.isOpen(),
        r.getAdmin().getId(),
        menuId,
        avgRating,
        reviewCount);
  }
}
