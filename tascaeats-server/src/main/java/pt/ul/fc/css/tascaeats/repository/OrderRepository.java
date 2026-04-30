package pt.ul.fc.css.tascaeats.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.tascaeats.domain.Order;
import pt.ul.fc.css.tascaeats.domain.OrderStatus;

/**
 * Repositório para a entidade {@link Order}.
 *
 * <p>Suporta operações CRUD e consultas de pedidos por cliente, restaurante e estado.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

  /** Lista os pedidos de um cliente. */
  List<Order> findByCustomerId(Long customerId);

  /** Lista os pedidos feitos a um restaurante. */
  @Query(
      "SELECT DISTINCT o FROM Order o JOIN o.items i WHERE i.product.restaurant.id = :restaurantId")
  List<Order> findByRestaurantId(@Param("restaurantId") Long restaurantId);

  /** Lista os pedidos com um determinado estado. */
  List<Order> findByStatus(OrderStatus status);

  /** Lista os pedidos de um restaurante filtrados por estado. */
  @Query(
      "SELECT DISTINCT o FROM Order o JOIN o.items i WHERE i.product.restaurant.id = :restaurantId"
          + " AND o.status = :status")
  List<Order> findByRestaurantAndStatus(@Param("restaurantId") Long restaurantId, @Param("status") OrderStatus status);

  /** Lista os pedidos de um cliente filtrados por estado. */
  @Query("SELECT o FROM Order o WHERE o.customer.id = :customerId AND o.status = :status")
  List<Order> findByCustomerAndStatus(@Param("customerId") Long customerId, @Param("status") OrderStatus status);
}
