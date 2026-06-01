package pt.ul.fc.css.tascaeats.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import pt.ul.fc.css.tascaeats.domain.AppUser;
import pt.ul.fc.css.tascaeats.domain.RestaurantStatus;
import pt.ul.fc.css.tascaeats.domain.UserRole;
import pt.ul.fc.css.tascaeats.repository.AppUserRepository;
import pt.ul.fc.css.tascaeats.services.BusinessException;
import pt.ul.fc.css.tascaeats.services.NotFoundException;
import pt.ul.fc.css.tascaeats.web_dto.CreateRestaurantRequest;
import pt.ul.fc.css.tascaeats.web_dto.RestaurantResponse;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class RestaurantServiceTest {

  @Autowired private RestaurantService restaurantService;

  @Autowired private AppUserRepository appUserRepository;

  private AppUser admin;
  private AppUser customer;

  @BeforeEach
  void setUp() {
    admin =
        appUserRepository.save(
            new AppUser("Admin", "admin@test.com", "Rua A", "Lisboa", UserRole.RESTAURANT_ADMIN));
    customer =
        appUserRepository.save(
            new AppUser("Cliente", "cli@test.com", "Rua B", "Porto", UserRole.CUSTOMER));
  }

  // ── E. Criação de restaurantes ─────────────────────────

  @Test
  void create_withAdmin_succeeds() {
    CreateRestaurantRequest req =
        new CreateRestaurantRequest("Tasca do Zé", "123456789", "Rua C", "Lisboa", admin.getId());

    RestaurantResponse resp = restaurantService.create(req);

    assertNotNull(resp.id());
    assertEquals("Tasca do Zé", resp.name());
    assertEquals("123456789", resp.nif());
    assertEquals(RestaurantStatus.CLOSED, resp.status());
    assertEquals(admin.getId(), resp.adminId());
  }

  @Test
  void create_withNonAdmin_throwsBusinessException() {
    CreateRestaurantRequest req =
        new CreateRestaurantRequest("Fail", "999", "Rua D", "Porto", customer.getId());

    assertThrows(BusinessException.class, () -> restaurantService.create(req));
  }

  @Test
  void create_withNonExistentAdmin_throwsNotFoundException() {
    CreateRestaurantRequest req =
        new CreateRestaurantRequest("Fail", "999", "Rua D", "Porto", 99999L);

    assertThrows(NotFoundException.class, () -> restaurantService.create(req));
  }

  // ── E. Gestão de estado (abrir/fechar) ──────────────────

  @Test
  void updateStatus_openAndClose() {
    RestaurantResponse created =
        restaurantService.create(
            new CreateRestaurantRequest("R1", "111", "Rua E", "Faro", admin.getId()));

    assertEquals(RestaurantStatus.CLOSED, created.status());

    RestaurantResponse opened = restaurantService.updateStatus(created.id(), RestaurantStatus.OPEN);
    assertEquals(RestaurantStatus.OPEN, opened.status());

    RestaurantResponse closed =
        restaurantService.updateStatus(created.id(), RestaurantStatus.CLOSED);
    assertEquals(RestaurantStatus.CLOSED, closed.status());
  }

  @Test
  void updateStatus_nonExistent_throwsNotFoundException() {
    assertThrows(
        NotFoundException.class,
        () -> restaurantService.updateStatus(99999L, RestaurantStatus.OPEN));
  }

  // ── D. Buscar por restaurantes ──────────────────────────

  @Test
  void search_byName_findsRestaurant() {
    restaurantService.create(
        new CreateRestaurantRequest("Xpto Grill", "11", "R1", "Viana", admin.getId()));
    restaurantService.create(
        new CreateRestaurantRequest("Abcde Bar", "22", "R2", "Aveiro", admin.getId()));

    List<RestaurantResponse> results =
        restaurantService.search("Xpto", null, null, null, null, null, null);

    assertEquals(1, results.size());
    assertEquals("Xpto Grill", results.get(0).name());
  }

  @Test
  void search_byAddress_findsRestaurants() {
    restaurantService.create(
        new CreateRestaurantRequest("R1", "33", "Rua de Braganca", "City", admin.getId()));
    restaurantService.create(
        new CreateRestaurantRequest("R2", "44", "Avenida de Braganca", "City", admin.getId()));
    restaurantService.create(
        new CreateRestaurantRequest("R3", "55", "R3", "Guarda", admin.getId()));

    List<RestaurantResponse> results =
        restaurantService.search(null, "Braganca", null, null, null, null, null);

    assertEquals(2, results.size());
  }

  @Test
  void search_byNameAndAddress() {
    restaurantService.create(
        new CreateRestaurantRequest("Zzzfood A", "66", "Rua de Viseu", "City", admin.getId()));
    restaurantService.create(
        new CreateRestaurantRequest("Zzzfood B", "77", "R2", "Leiria", admin.getId()));
    restaurantService.create(
        new CreateRestaurantRequest("Outro", "88", "Rua de Viseu", "City", admin.getId()));

    List<RestaurantResponse> results =
        restaurantService.search("Zzzfood", "Viseu", null, null, null, null, null);

    assertEquals(1, results.size());
    assertEquals("Zzzfood A", results.get(0).name());
  }

  @Test
  void search_noFilters_returnsAll() {
    restaurantService.create(new CreateRestaurantRequest("X", "a1", "R", "C", admin.getId()));
    restaurantService.create(new CreateRestaurantRequest("Y", "a2", "R", "C", admin.getId()));

    List<RestaurantResponse> results =
        restaurantService.search(null, null, null, null, null, null, null);

    assertTrue(results.size() >= 2);
  }
}
