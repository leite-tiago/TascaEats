package pt.ul.fc.css.tascaeats.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pt.ul.fc.css.tascaeats.domain.Delivery;
import pt.ul.fc.css.tascaeats.domain.DeliveryStatus;

/**
 * Repositório para a entidade {@link Delivery}.
 *
 * Suporta operações CRUD e consultas para validação
 * de disponibilidade do entregador.
 *
 * Regra de negócio: "Um entregador não pode fazer duas entregas ao mesmo tempo."
 */
@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Long> {

    /** Lista todas as entregas de um entregador. */
    List<Delivery> findByCourierId(Long courierId);

    /** Procura a entrega associada a um pedido. */
    Optional<Delivery> findByOrderId(Long orderId);

    /** Lista as entregas de um entregador que ainda não foram concluídas (sem deliveryTime). */
    List<Delivery> findByCourierIdAndDeliveryTimeIsNull(Long courierId);

    /** Verifica se o entregador tem alguma entrega com estado diferente do indicado. */
    boolean existsByCourierIdAndStatusNot(Long courierId, DeliveryStatus status);
}
