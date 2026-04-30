package pt.ul.fc.css.tascaeats.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import pt.ul.fc.css.tascaeats.domain.UserRole;
import pt.ul.fc.css.tascaeats.service.UserService;
import pt.ul.fc.css.tascaeats.services.BusinessException;
import pt.ul.fc.css.tascaeats.web_dto.CreateUserRequest;
import pt.ul.fc.css.tascaeats.web_dto.UpdateUserRequest;
import pt.ul.fc.css.tascaeats.web_dto.UserResponse;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@RequestBody CreateUserRequest request) {
        return userService.create(request);
    }

    @GetMapping
    public List<UserResponse> findAll(HttpSession session) {
        UserRole sessionRole = (UserRole) session.getAttribute("USER_ROLE");
        if (sessionRole != UserRole.RESTAURANT_ADMIN) {
            throw new BusinessException("Apenas administradores podem aceder à lista de clientes/utilizadores.");
        }
        return userService.findAll();
    }

    @GetMapping("/search")
    public List<UserResponse> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) UserRole role,
            @RequestParam(required = false) Integer minOrders,
            @RequestParam(required = false) Integer minDeliveries,
            HttpSession session) {

        UserRole sessionRole = (UserRole) session.getAttribute("USER_ROLE");
        if (role == UserRole.CUSTOMER && sessionRole != UserRole.RESTAURANT_ADMIN) {
            throw new BusinessException("Apenas administradores podem pesquisar clientes.");
        }
        
        // Proteção extra: se não specify role mas procurar, bloquear se não for admin
        if (role == null && sessionRole != UserRole.RESTAURANT_ADMIN) {
            throw new BusinessException("Apenas administradores podem pesquisar utilizadores em geral.");
        }

        return userService.search(name, role, minOrders, minDeliveries);
    }

    @GetMapping("/{id}")
    public UserResponse findById(@PathVariable Long id) {
        return userService.findById(id);
    }

    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @RequestBody UpdateUserRequest request) {
        return userService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        userService.delete(id);
    }
}
