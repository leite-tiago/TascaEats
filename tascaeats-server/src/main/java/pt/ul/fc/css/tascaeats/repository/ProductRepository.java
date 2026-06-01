package pt.ul.fc.css.tascaeats.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.tascaeats.domain.Product;

/**
 * Repositório para a entidade {@link Product}.
 *
 * <p>Suporta operações CRUD e consultas de produtos por restaurante, respeitando o mecanismo de
 * soft-delete e disponibilidade.
 */
@Repository
public interface ProductRepository
    extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

  /** Lista os produtos visíveis (não apagados) de um restaurante. */
  @Query("SELECT p FROM Product p WHERE p.restaurant.id = :restaurantId AND p.deleted = false")
  List<Product> findVisibleByRestaurant(@Param("restaurantId") Long restaurantId);

  /** Procura um produto pelo id, apenas se não estiver soft-deleted. */
  @Query("SELECT p FROM Product p WHERE p.id = :id AND p.deleted = false")
  Optional<Product> findActiveById(@Param("id") Long id);

  /** Lista os produtos disponíveis e não apagados de um restaurante. */
  @Query(
      "SELECT p FROM Product p WHERE p.restaurant.id = :restaurantId "
          + "AND p.deleted = false AND p.available = true")
  List<Product> findAvailableByRestaurant(@Param("restaurantId") Long restaurantId);
}
