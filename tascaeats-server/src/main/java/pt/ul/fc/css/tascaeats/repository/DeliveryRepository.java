package pt.ul.fc.css.tascaeats.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.tascaeats.domain.Delivery;
import pt.ul.fc.css.tascaeats.domain.DeliveryStatus;

/**
 * Repositório para a entidade {@link Delivery}.
 *
 * <p>Suporta operações CRUD e consultas para validação de disponibilidade do entregador.
 *
 * <p>Regra de negócio: "Um entregador não pode fazer duas entregas ao mesmo tempo."
 */
@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Long> {

  /** Lista todas as entregas de um entregador. */
  List<Delivery> findByCourierId(Long courierId);

  /** Procura a entrega associada a um pedido. */
  Optional<Delivery> findByOrderId(Long orderId);

  /** Lista as entregas ativas de um entregador (ainda sem hora de entrega). */
  @Query("SELECT d FROM Delivery d WHERE d.courier.id = :courierId AND d.deliveryTime IS NULL")
  List<Delivery> findActiveByCourier(@Param("courierId") Long courierId);

  /** Verifica se o entregador tem alguma entrega ativa (estado diferente de DELIVERED). */
  @Query(
      "SELECT COUNT(d) > 0 FROM Delivery d WHERE d.courier.id = :courierId AND d.status <> :status")
  boolean hasActiveDelivery(@Param("courierId") Long courierId, @Param("status") DeliveryStatus status);
}
