package pt.ul.fc.css.tascaeats.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador que serve as vistas Thymeleaf da interface web.
 *
 * <p>A interface web comunica-se com o backend através de endpoints REST
 * (chamadas JavaScript fetch), mas as páginas HTML são renderizadas
 * pelo servidor via Thymeleaf.
 */
@Controller
public class WebUiController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping({"/", "/home"})
    public String homepage() {
        return "homepage";
    }

    @GetMapping("/search")
    public String search() {
        return "search";
    }

    @GetMapping("/cart")
    public String cart() {
        return "cart";
    }

    @GetMapping("/profile")
    public String profile() {
        return "profile";
    }
}
