package pt.ul.fc.css.tascaeats.service;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import pt.ul.fc.css.tascaeats.domain.AppUser;
import pt.ul.fc.css.tascaeats.domain.Restaurant;
import pt.ul.fc.css.tascaeats.domain.RestaurantStatus;
import pt.ul.fc.css.tascaeats.domain.UserRole;
import pt.ul.fc.css.tascaeats.repository.AppUserRepository;
import pt.ul.fc.css.tascaeats.repository.RestaurantRepository;
import pt.ul.fc.css.tascaeats.services.NotFoundException;
import pt.ul.fc.css.tascaeats.web_dto.CreateProductRequest;
import pt.ul.fc.css.tascaeats.web_dto.ProductResponse;
import pt.ul.fc.css.tascaeats.web_dto.UpdateProductRequest;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ProductServiceTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        AppUser admin = appUserRepository.save( new AppUser("Admin", "admin@test.com", "Rua A", "Lisboa", UserRole.RESTAURANT_ADMIN));
        restaurant = restaurantRepository.save( new Restaurant("Tasca", "123", "Rua B", "Lisboa", admin));
        restaurant.setStatus(RestaurantStatus.OPEN);
        restaurant = restaurantRepository.save(restaurant);
    }

    // ── F. Adicionar produtos ──────────────────────────────

    @Test
    void addToRestaurant_succeeds() {
        CreateProductRequest req = new CreateProductRequest("Francesinha", "Prato típico", new BigDecimal("12.50"), true);

        ProductResponse resp = productService.addToRestaurant(restaurant.getId(), req);

        assertNotNull(resp.id());
        assertEquals("Francesinha", resp.name());
        assertEquals(new BigDecimal("12.50"), resp.price());
        assertTrue(resp.available());
        assertEquals(restaurant.getId(), resp.restaurantId());
    }

    @Test
    void addToRestaurant_nonExistentRestaurant_throwsNotFoundException() {
        CreateProductRequest req = new CreateProductRequest("X", "Y", BigDecimal.TEN, true);
        assertThrows(NotFoundException.class, () -> productService.addToRestaurant(99999L, req));
    }

    // ── G. Buscar produtos de um restaurante ────────────────

    @Test
    void listByRestaurant_returnsOnlyVisibleProducts() {
        productService.addToRestaurant(restaurant.getId(), new CreateProductRequest("A", "Desc A", BigDecimal.ONE, true));

        ProductResponse deletable = productService.addToRestaurant(restaurant.getId(), new CreateProductRequest("B", "Desc B", BigDecimal.TEN, true));

        // Soft-delete product B
        productService.softDelete(deletable.id());

        List<ProductResponse> products = productService.listByRestaurant(restaurant.getId());
        assertEquals(1, products.size());
        assertEquals("A", products.get(0).name());
    }

    @Test
    void listByRestaurant_nonExistent_throwsNotFoundException() {
        assertThrows(NotFoundException.class, () -> productService.listByRestaurant(99999L));
    }

    // ── F. Atualizar produto ────────────────────────────────

    @Test
    void update_changesProductData() {
        ProductResponse created = productService.addToRestaurant(restaurant.getId(), new CreateProductRequest("Old", "Old desc", new BigDecimal("5.00"), true));

        UpdateProductRequest upd = new UpdateProductRequest("New", "New desc", new BigDecimal("7.50"), false);

        ProductResponse updated = productService.update(created.id(), upd);

        assertEquals("New", updated.name());
        assertEquals("New desc", updated.description());
        assertEquals(new BigDecimal("7.50"), updated.price());
        assertFalse(updated.available());
    }

    @Test
    void update_nonExistent_throwsNotFoundException() {
        UpdateProductRequest upd = new UpdateProductRequest("X", "Y", BigDecimal.ONE, true);
        assertThrows(NotFoundException.class, () -> productService.update(99999L, upd));
    }

    // ── F. Remover (soft-delete) ────────────────────────────

    @Test
    void softDelete_setsDeletedAndUnavailable() {
        ProductResponse created = productService.addToRestaurant(restaurant.getId(), new CreateProductRequest("ToRemove", "Desc", BigDecimal.TEN, true));

        productService.softDelete(created.id());

        // Product no longer appears in the restaurant's visible list
        List<ProductResponse> products = productService.listByRestaurant(restaurant.getId());
        assertTrue(products.stream().noneMatch(p -> p.id().equals(created.id())));
    }

    @Test
    void softDelete_cannotUpdateDeletedProduct() {
        ProductResponse created = productService.addToRestaurant(restaurant.getId(), new CreateProductRequest("Del", "D", BigDecimal.ONE, true));

        productService.softDelete(created.id());

        // loadProduct looks for non-deleted products
        UpdateProductRequest upd = new UpdateProductRequest("X", "Y", BigDecimal.ONE, true);
        assertThrows(NotFoundException.class, () -> productService.update(created.id(), upd));
    }
}
