package pt.ul.fc.css.tascaeats.delivery.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.tascaeats.delivery.domain.Courier;

/**
 * Repositório para a entidade {@link Courier} no microserviço de entregas.
 *
 * <p>Suporta operações CRUD, pesquisa por Specifications, e consultas por ID externo.
 */
@Repository
public interface CourierRepository
    extends JpaRepository<Courier, Long>, JpaSpecificationExecutor<Courier> {

  /** Procura um courier pelo ID externo (referência ao monólito). */
  Optional<Courier> findByExternalId(Long externalId);

  /** Verifica se já existe um courier com o ID externo indicado. */
  boolean existsByExternalId(Long externalId);

  /** Lista todos os couriers disponíveis e ativos. */
  List<Courier> findByAvailableTrueAndActiveTrue();
}
