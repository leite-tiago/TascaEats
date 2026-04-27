package pt.ul.fc.css.tascaeats.repository.specification;

import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import pt.ul.fc.css.tascaeats.domain.AppUser;
import pt.ul.fc.css.tascaeats.domain.Delivery;
import pt.ul.fc.css.tascaeats.domain.Order;
import pt.ul.fc.css.tascaeats.domain.UserRole;

public class UserSpecification {

    // Filtrar utilizadores que tenham um certo texto no nome
    public static Specification<AppUser> nameContains(String name) {
        return (root, query, criteriaBuilder) -> {
            if (name == null || name.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), "%" + name.toLowerCase() + "%");
        };
    }

    // Filtrar utilizadores pelo tipo (CUSTOMER, RESTAURANT_ADMIN, COURIER)
    public static Specification<AppUser> hasRole(UserRole role) {
        return (root, query, criteriaBuilder) -> {
            if (role == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("role"), role);
        };
    }

    // Filtrar clientes pelo número mínimo de pedidos realizados
    // (só faz sentido para utilizadores com role CUSTOMER)
    public static Specification<AppUser> hasMinOrders(Integer minOrders) {
        return (root, query, criteriaBuilder) -> {
            if (minOrders == null) {
                return criteriaBuilder.conjunction();
            }
            // SubQuery: conta quantos Orders têm este utilizador como customer
            Subquery<Long> subquery = query.subquery(Long.class);
            Root<Order> orderRoot = subquery.from(Order.class);
            subquery.select(criteriaBuilder.count(orderRoot))
                    .where(criteriaBuilder.equal(orderRoot.get("customer"), root));

            return criteriaBuilder.greaterThanOrEqualTo(subquery, (long) minOrders);
        };
    }

    // Filtrar entregadores pelo número mínimo de entregas realizadas
    // (só faz sentido para utilizadores com role COURIER)
    public static Specification<AppUser> hasMinDeliveries(Integer minDeliveries) {
        return (root, query, criteriaBuilder) -> {
            if (minDeliveries == null) {
                return criteriaBuilder.conjunction();
            }
            // SubQuery: conta quantas Deliveries têm este utilizador como courier
            Subquery<Long> subquery = query.subquery(Long.class);
            Root<Delivery> deliveryRoot = subquery.from(Delivery.class);
            subquery.select(criteriaBuilder.count(deliveryRoot))
                    .where(criteriaBuilder.equal(deliveryRoot.get("courier"), root));

            return criteriaBuilder.greaterThanOrEqualTo(subquery, (long) minDeliveries);
        };
    }
}
