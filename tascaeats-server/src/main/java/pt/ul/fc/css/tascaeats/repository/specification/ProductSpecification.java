package pt.ul.fc.css.tascaeats.repository.specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.data.jpa.domain.Specification;
import pt.ul.fc.css.tascaeats.domain.Order;
import pt.ul.fc.css.tascaeats.domain.OrderItem;
import pt.ul.fc.css.tascaeats.domain.Product;
import pt.ul.fc.css.tascaeats.domain.ProductCategory;

public class ProductSpecification {

  // Filtrar produtos pelo nome
  public static Specification<Product> nameContains(String name) {
    return (root, query, criteriaBuilder) -> {
      if (name == null || name.isBlank()) {
        return criteriaBuilder.conjunction();
      }
      return criteriaBuilder.like(
          criteriaBuilder.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    };
  }

  // Filtrar produtos por intervalo de preço
  public static Specification<Product> priceBetween(BigDecimal minPrice, BigDecimal maxPrice) {
    return (root, query, criteriaBuilder) -> {
      if (minPrice == null && maxPrice == null) {
        return criteriaBuilder.conjunction();
      }
      if (minPrice == null) {
        return criteriaBuilder.lessThanOrEqualTo(root.get("price"), maxPrice);
      }
      if (maxPrice == null) {
        return criteriaBuilder.greaterThanOrEqualTo(root.get("price"), minPrice);
      }
      return criteriaBuilder.between(root.get("price"), minPrice, maxPrice);
    };
  }

  // Filtrar produtos por categoria (STARTER, MAIN_COURSE, DESSERT...)
  public static Specification<Product> hasCategory(ProductCategory category) {
    return (root, query, criteriaBuilder) -> {
      if (category == null) {
        return criteriaBuilder.conjunction();
      }
      return criteriaBuilder.equal(root.get("category"), category);
    };
  }

  // Filtrar por disponibilidade (disponível ou esgotado) para administradores e entregadores
  public static Specification<Product> isAvailable(Boolean available) {
    return (root, query, criteriaBuilder) -> {
      if (available == null) {
        return criteriaBuilder.conjunction();
      }
      return criteriaBuilder.equal(root.get("available"), available);
    };
  }

  // Filtrar por popularidade: produtos pedidos pelo menos X vezes
  // num intervalo de tempo definido (from -> to)
  public static Specification<Product> hasMinOrdersInPeriod(
      Integer minOrders, LocalDateTime from, LocalDateTime to) {
    return (root, query, criteriaBuilder) -> {
      if (minOrders == null) {
        return criteriaBuilder.conjunction();
      }

      // SubQuery: conta quantos OrderItems têm este produto
      // dentro do intervalo de tempo pedido
      Subquery<Long> subquery = query.subquery(Long.class);
      Root<OrderItem> itemRoot = subquery.from(OrderItem.class);
      Join<OrderItem, Order> orderJoin = itemRoot.join("order");

      jakarta.persistence.criteria.Predicate productMatch =
          criteriaBuilder.equal(itemRoot.get("product"), root);

      jakarta.persistence.criteria.Predicate timePredicate = criteriaBuilder.conjunction();

      if (from != null) {
        timePredicate =
            criteriaBuilder.and(
                timePredicate,
                criteriaBuilder.greaterThanOrEqualTo(orderJoin.get("createdAt"), from));
      }
      if (to != null) {
        timePredicate =
            criteriaBuilder.and(
                timePredicate, criteriaBuilder.lessThanOrEqualTo(orderJoin.get("createdAt"), to));
      }

      subquery
          .select(criteriaBuilder.count(itemRoot))
          .where(criteriaBuilder.and(productMatch, timePredicate));

      return criteriaBuilder.greaterThanOrEqualTo(subquery, (long) minOrders);
    };
  }

  // Filtrar produtos de um restaurante específico
  public static Specification<Product> belongsToRestaurant(Long restaurantId) {
    return (root, query, criteriaBuilder) -> {
      if (restaurantId == null) {
        return criteriaBuilder.conjunction();
      }
      return criteriaBuilder.equal(root.get("restaurant").get("id"), restaurantId);
    };
  }
}
