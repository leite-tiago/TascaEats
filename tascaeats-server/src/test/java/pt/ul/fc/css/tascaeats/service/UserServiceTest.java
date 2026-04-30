package pt.ul.fc.css.tascaeats.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import pt.ul.fc.css.tascaeats.domain.UserRole;
import pt.ul.fc.css.tascaeats.services.BusinessException;
import pt.ul.fc.css.tascaeats.services.NotFoundException;
import pt.ul.fc.css.tascaeats.web_dto.CreateUserRequest;
import pt.ul.fc.css.tascaeats.web_dto.UpdateUserRequest;
import pt.ul.fc.css.tascaeats.web_dto.UserResponse;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class UserServiceTest {

  @Autowired private UserService userService;

  // ── B. Registo de utilizadores ──────────────────────────

  @Test
  void create_customer_succeeds() {
    CreateUserRequest req =
        new CreateUserRequest("Ana", "ana@test.com", "Rua X", "Lisboa", UserRole.CUSTOMER, false);

    UserResponse resp = userService.create(req);

    assertNotNull(resp.id());
    assertEquals("Ana", resp.name());
    assertEquals("ana@test.com", resp.email());
    assertEquals(UserRole.CUSTOMER, resp.role());
    assertTrue(resp.active());
  }

  @Test
  void create_courier_isAvailableByDefault() {
    CreateUserRequest req =
        new CreateUserRequest(
            "Carlos", "carlos@test.com", "Rua Y", "Porto", UserRole.COURIER, null);

    UserResponse resp = userService.create(req);

    assertEquals(UserRole.COURIER, resp.role());
    assertTrue(resp.courierAvailable());
  }

  @Test
  void create_adminRestaurant_succeeds() {
    CreateUserRequest req =
        new CreateUserRequest(
            "Admin", "admin@test.com", "Rua Z", "Coimbra", UserRole.RESTAURANT_ADMIN, false);

    UserResponse resp = userService.create(req);

    assertEquals(UserRole.RESTAURANT_ADMIN, resp.role());
  }

  @Test
  void create_duplicateEmail_throwsBusinessException() {
    CreateUserRequest req1 =
        new CreateUserRequest("User1", "dup@test.com", "Rua A", "Lisboa", UserRole.CUSTOMER, false);
    userService.create(req1);

    CreateUserRequest req2 =
        new CreateUserRequest("User2", "dup@test.com", "Rua B", "Porto", UserRole.CUSTOMER, false);

    assertThrows(BusinessException.class, () -> userService.create(req2));
  }

  @Test
  void create_duplicateEmailCaseInsensitive_throwsBusinessException() {
    CreateUserRequest req1 =
        new CreateUserRequest(
            "User1", "Test@Test.com", "Rua A", "Lisboa", UserRole.CUSTOMER, false);
    userService.create(req1);

    CreateUserRequest req2 =
        new CreateUserRequest("User2", "test@test.com", "Rua B", "Porto", UserRole.CUSTOMER, false);

    assertThrows(BusinessException.class, () -> userService.create(req2));
  }

  // ── C. Verificar, atualizar e remover utilizadores ─────

  @Test
  void findById_existingUser_returnsUser() {
    UserResponse created =
        userService.create(
            new CreateUserRequest(
                "Maria", "maria@test.com", "Rua M", "Lisboa", UserRole.CUSTOMER, false));

    UserResponse found = userService.findById(created.id());

    assertEquals(created.id(), found.id());
    assertEquals("Maria", found.name());
  }

  @Test
  void findById_nonExistent_throwsNotFoundException() {
    assertThrows(NotFoundException.class, () -> userService.findById(99999L));
  }

  @Test
  void findAll_returnsAllUsers() {
    userService.create(
        new CreateUserRequest("U1", "u1@test.com", "R1", "C1", UserRole.CUSTOMER, false));
    userService.create(
        new CreateUserRequest("U2", "u2@test.com", "R2", "C2", UserRole.COURIER, null));

    List<UserResponse> all = userService.findAll();
    assertTrue(all.size() >= 2);
  }

  @Test
  void update_changesFields() {
    UserResponse created =
        userService.create(
            new CreateUserRequest(
                "Old", "old@test.com", "Old St", "OldCity", UserRole.CUSTOMER, false));

    UpdateUserRequest upd =
        new UpdateUserRequest(
            "New", "new@test.com", "New St", "NewCity", UserRole.CUSTOMER, true, false);

    UserResponse updated = userService.update(created.id(), upd);

    assertEquals("New", updated.name());
    assertEquals("new@test.com", updated.email());
    assertEquals("New St", updated.address());
    assertEquals("NewCity", updated.city());
  }

  @Test
  void update_emailToExisting_throwsBusinessException() {
    userService.create(
        new CreateUserRequest("A", "a@test.com", "R", "C", UserRole.CUSTOMER, false));
    UserResponse b =
        userService.create(
            new CreateUserRequest("B", "b@test.com", "R", "C", UserRole.CUSTOMER, false));

    UpdateUserRequest upd =
        new UpdateUserRequest("B", "a@test.com", "R", "C", UserRole.CUSTOMER, true, false);

    assertThrows(BusinessException.class, () -> userService.update(b.id(), upd));
  }

  @Test
  void update_sameEmail_succeeds() {
    UserResponse created =
        userService.create(
            new CreateUserRequest("Same", "same@test.com", "R", "C", UserRole.CUSTOMER, false));

    UpdateUserRequest upd =
        new UpdateUserRequest(
            "SameUpdated", "same@test.com", "R", "C", UserRole.CUSTOMER, true, false);

    UserResponse updated = userService.update(created.id(), upd);
    assertEquals("SameUpdated", updated.name());
  }

  @Test
  void delete_deactivatesUser() {
    UserResponse created =
        userService.create(
            new CreateUserRequest("ToDelete", "del@test.com", "R", "C", UserRole.CUSTOMER, false));

    userService.delete(created.id());

    UserResponse found = userService.findById(created.id());
    assertFalse(found.active());
  }

  @Test
  void delete_nonExistent_throwsNotFoundException() {
    assertThrows(NotFoundException.class, () -> userService.delete(99999L));
  }
}
