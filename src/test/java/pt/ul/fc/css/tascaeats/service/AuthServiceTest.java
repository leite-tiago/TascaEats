package pt.ul.fc.css.tascaeats.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import pt.ul.fc.css.tascaeats.domain.AppUser;
import pt.ul.fc.css.tascaeats.domain.UserRole;
import pt.ul.fc.css.tascaeats.repository.AppUserRepository;
import pt.ul.fc.css.tascaeats.services.BusinessException;
import pt.ul.fc.css.tascaeats.services.NotFoundException;
import pt.ul.fc.css.tascaeats.web_dto.LoginResponse;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private AppUserRepository appUserRepository;

    private AppUser activeUser;

    @BeforeEach
    void setUp() {
        activeUser = appUserRepository.save(
                new AppUser("João", "joao@test.com", "Rua A", "Lisboa", UserRole.CUSTOMER));
    }

    @Test
    void loginMock_validUser_returnsLoginResponse() {
        LoginResponse response = authService.loginMock("joao@test.com", "qualquerPassword");

        assertNotNull(response);
        assertEquals(activeUser.getId(), response.userId());
        assertEquals("João", response.name());
        assertEquals(UserRole.CUSTOMER, response.role());
    }

    @Test
    void loginMock_caseInsensitiveEmail_returnsLoginResponse() {
        LoginResponse response = authService.loginMock("JOAO@TEST.COM", "password");

        assertNotNull(response);
        assertEquals(activeUser.getId(), response.userId());
    }

    @Test
    void loginMock_nonExistentEmail_throwsNotFoundException() {
        assertThrows(NotFoundException.class, () -> authService.loginMock("naoexiste@test.com", "password"));
    }

    @Test
    void loginMock_inactiveUser_throwsBusinessException() {
        activeUser.setActive(false);
        appUserRepository.save(activeUser);

        assertThrows(BusinessException.class, () -> authService.loginMock("joao@test.com", "password"));
    }
}
