package pt.ul.fc.css.tascaeats.repository.specification;

import java.math.BigDecimal;

import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import pt.ul.fc.css.tascaeats.domain.OrderItem;
import pt.ul.fc.css.tascaeats.domain.Product;
import pt.ul.fc.css.tascaeats.domain.Restaurant;
import pt.ul.fc.css.tascaeats.domain.RestaurantStatus;
import pt.ul.fc.css.tascaeats.domain.Review;

public class RestaurantSpecification {

    // Filtrar restaurantes que tenham um certo texto no nome
    public static Specification<Restaurant> nameContains(String name) {
        return (root, query, criteriaBuilder) -> {
            if (name == null || name.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), "%" + name.toLowerCase() + "%");
        };
    }

    // Filtrar pela address ou city
    public static Specification<Restaurant> addressContains(String query) {
        return (root, queryObj, criteriaBuilder) -> {
            if (query == null || query.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            String pattern = "%" + query.toLowerCase() + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("address")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("city")), pattern));
        };
    }

    // Filtrar pelo tipo de cozinha
    public static Specification<Restaurant> hasCuisineType(String cuisineType) {
        return (root, query, criteriaBuilder) -> {
            if (cuisineType == null || cuisineType.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(
                    criteriaBuilder.lower(root.get("cuisineType")),
                    cuisineType.toLowerCase());
        };
    }

    // Filtrar pelo horário (aberto ou fechado)
    public static Specification<Restaurant> isOpen(Boolean open) {
        return (root, query, criteriaBuilder) -> {
            if (open == null) {
                return criteriaBuilder.conjunction();
            }
            RestaurantStatus targetStatus = open ? RestaurantStatus.OPEN : RestaurantStatus.CLOSED;
            return criteriaBuilder.equal(root.get("status"), targetStatus);
        };
    }

    // Filtrar pelo número mínimo de avaliações recebidas
    public static Specification<Restaurant> hasMinReviews(Integer minReviews) {
        return (root, query, criteriaBuilder) -> {
            if (minReviews == null) {
                return criteriaBuilder.conjunction();
            }
            // SubQuery: conta quantas Reviews têm este restaurante
            Subquery<Long> subquery = query.subquery(Long.class);
            Root<Review> reviewRoot = subquery.from(Review.class);
            subquery.select(criteriaBuilder.count(reviewRoot))
                    .where(criteriaBuilder.equal(reviewRoot.get("restaurant"), root));

            return criteriaBuilder.greaterThanOrEqualTo(subquery, (long) minReviews);
        };
    }

    // Filtrar pelo número mínimo de pedidos recebidos
    // (percurso: Order -> OrderItem -> Product -> Restaurant)
    public static Specification<Restaurant> hasMinOrders(Integer minOrders) {
        return (root, query, criteriaBuilder) -> {
            if (minOrders == null) {
                return criteriaBuilder.conjunction();
            }
            // SubQuery: conta quantos Orders distintos têm pelo menos 1 item
            // cujo product pertence a este restaurante
            Subquery<Long> subquery = query.subquery(Long.class);
            Root<OrderItem> itemRoot = subquery.from(OrderItem.class);
            Join<OrderItem, Product> productJoin = itemRoot.join("product");
            subquery.select(criteriaBuilder.countDistinct(itemRoot.get("order")))
                    .where(criteriaBuilder.equal(productJoin.get("restaurant"), root));

            return criteriaBuilder.greaterThanOrEqualTo(subquery, (long) minOrders);
        };
    }

    // Filtrar por preço médio máximo dos pratos do restaurante
    public static Specification<Restaurant> hasMaxAveragePrice(BigDecimal maxAvgPrice) {
        return (root, query, criteriaBuilder) -> {
            if (maxAvgPrice == null) {
                return criteriaBuilder.conjunction();
            }
            // SubQuery: calcula a média dos preços dos produtos deste restaurante
            Subquery<Double> subquery = query.subquery(Double.class);
            Root<Product> productRoot = subquery.from(Product.class);
            subquery.select(criteriaBuilder.avg(productRoot.get("price")))
                    .where(
                            criteriaBuilder.equal(productRoot.get("restaurant"), root),
                            criteriaBuilder.equal(productRoot.get("deleted"), false));

            return criteriaBuilder.lessThanOrEqualTo(subquery, maxAvgPrice.doubleValue());
        };
    }
}
