package pt.ul.fc.css.tascaeats.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pt.ul.fc.css.tascaeats.domain.Order;
import pt.ul.fc.css.tascaeats.domain.OrderStatus;

/**
 * Repositório para a entidade {@link Order}.
 *
 * Suporta operações CRUD e consultas de pedidos
 * por cliente, restaurante e estado.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /** Lista os pedidos de um cliente. */
    List<Order> findByCustomerId(Long customerId);

    /** Lista os pedidos feitos a um restaurante. */
    List<Order> findByRestaurantId(Long restaurantId);

    /** Lista os pedidos com um determinado estado. */
    List<Order> findByStatus(OrderStatus status);

    /** Lista os pedidos de um restaurante com um determinado estado. */
    List<Order> findByRestaurantIdAndStatus(Long restaurantId, OrderStatus status);

    /** Lista os pedidos de um cliente com um determinado estado. */
    List<Order> findByCustomerIdAndStatus(Long customerId, OrderStatus status);
}
