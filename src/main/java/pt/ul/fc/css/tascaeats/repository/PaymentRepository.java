package pt.ul.fc.css.tascaeats.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pt.ul.fc.css.tascaeats.domain.Payment;

/**
 * Repositório para a entidade {@link Payment}.
 *
 * Suporta operações CRUD e consulta de pagamento por pedido.
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /** Procura o pagamento associado a um pedido. */
    Optional<Payment> findByOrderId(Long orderId);
}
