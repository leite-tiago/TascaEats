package pt.ul.fc.css.tascaeats.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pt.ul.fc.css.tascaeats.domain.AppUser;
import pt.ul.fc.css.tascaeats.domain.UserRole;

/**
 * Repositório para a entidade {@link AppUser}.
 *
 * Utilizado para operações CRUD e consultas personalizadas
 * sobre utilizadores (clientes, administradores e entregadores).
 */
@Repository
public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    /** Verifica se já existe um utilizador com o e-mail indicado (case-insensitive). */
    boolean existsByEmailIgnoreCase(String email);

    /** Procura um utilizador pelo e-mail (case-insensitive). */
    Optional<AppUser> findByEmailIgnoreCase(String email);

    /** Lista utilizadores por papel (CUSTOMER, RESTAURANT_ADMIN, COURIER). */
    List<AppUser> findByRole(UserRole role);
}
