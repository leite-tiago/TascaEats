package pt.ul.fc.css.tascaeats.repository.specification;

import org.springframework.data.jpa.domain.Specification;

import pt.ul.fc.css.tascaeats.domain.AppUser;
import pt.ul.fc.css.tascaeats.domain.UserRole;

public class UserSpecification {

    // Filtrar utilizadores pelo seu cargo
    public static Specification<AppUser> hasRole(UserRole role) {
        return (root, query, criteriaBuilder) -> {

            if (role == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(root.get("role"), role);
        };
    }

    // Filtrar utilizadores que tenham um certo texto no e-mail
    public static Specification<AppUser> emailContains(String email) {
        return (root, query, criteriaBuilder) -> {

            if (email == null || email.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), "%" + email.toLowerCase() + "%");
        };
    }
}
