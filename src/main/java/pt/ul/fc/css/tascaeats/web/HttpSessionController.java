package pt.ul.fc.css.tascaeats.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import pt.ul.fc.css.tascaeats.service.AuthService;
import pt.ul.fc.css.tascaeats.web_dto.LoginRequest;
import pt.ul.fc.css.tascaeats.web_dto.LoginResponse;

@RestController
@RequestMapping("/api/auth")
public class HttpSessionController {

    private final AuthService authService;

    public HttpSessionController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request, HttpSession session) {
        LoginResponse response = authService.loginMock(request.email(), request.password());
        session.setAttribute("USER_ID", response.userId());
        session.setAttribute("USER_NAME", response.name());
        session.setAttribute("USER_ROLE", response.role());
        return response;
    }

    @PostMapping("/logout")
    public void logout(HttpSession session) {
        session.invalidate();
    }

    @GetMapping("/me")
    public Long getLoggedUserId(HttpSession session) {
        return (Long) session.getAttribute("USER_ID");
    }
}
