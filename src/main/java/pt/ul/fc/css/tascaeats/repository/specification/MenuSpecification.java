package pt.ul.fc.css.tascaeats.repository.specification;

import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

import pt.ul.fc.css.tascaeats.domain.Menu;
import pt.ul.fc.css.tascaeats.domain.Product;

public class MenuSpecification {

    // Filtrar o menu pelo Nome
    public static Specification<Menu> nameContains(String name) {
        return (root, query, criteriaBuilder) -> {
            if (name == null || name.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), "%" + name.toLowerCase() + "%");
        };
    }

    // Filtrar pelo número mínimo de produtos associados ao Menu
    public static Specification<Menu> hasMinProducts(Integer minProducts) {
        return (root, query, criteriaBuilder) -> {
            if (minProducts == null) {
                return criteriaBuilder.conjunction();
            }
            // criteriaBuilder.size conta o nº de elementos da lista "products" do menu
            // atual
            return criteriaBuilder.greaterThanOrEqualTo(criteriaBuilder.size(root.get("products")), minProducts);
        };
    }

    // Filtrar por preço médio (máximo) dos produtos associados
    public static Specification<Menu> hasMaxAveragePrice(Double maxAvgPrice) {
        return (root, query, criteriaBuilder) -> {
            if (maxAvgPrice == null) {
                return criteriaBuilder.conjunction();
            }

            // Como estamos num filtro JPA que gera SQL dinâmico (e possivelmente queries de
            // Count()),
            // agrupar e fazer médias diretamente quebra. A solução é fazer uma SubQuery!
            // SubQuery: "SELECT AVG(price) FROM products WHERE product.menu_id =
            // this.menu_id"
            Subquery<Double> subquery = query.subquery(Double.class);
            Root<Menu> subRoot = subquery.correlate(root);
            Join<Menu, Product> productsJoin = subRoot.join("products");

            subquery.select(criteriaBuilder.avg(productsJoin.get("price")));

            return criteriaBuilder.lessThanOrEqualTo(subquery, maxAvgPrice);
        };
    }
}
