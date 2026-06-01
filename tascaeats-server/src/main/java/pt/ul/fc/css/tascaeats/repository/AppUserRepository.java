package pt.ul.fc.css.tascaeats.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.tascaeats.domain.AppUser;
import pt.ul.fc.css.tascaeats.domain.UserRole;

/**
 * Repositório para a entidade {@link AppUser}.
 *
 * <p>Utilizado para operações CRUD e consultas personalizadas sobre utilizadores (clientes,
 * administradores e entregadores).
 */
@Repository
public interface AppUserRepository
    extends JpaRepository<AppUser, Long>, JpaSpecificationExecutor<AppUser> {

  /** Verifica se já existe um utilizador com o e-mail indicado (case-insensitive). */
  @Query("SELECT COUNT(u) > 0 FROM AppUser u WHERE LOWER(u.email) = LOWER(:email)")
  boolean emailExists(@Param("email") String email);

  /** Procura um utilizador pelo e-mail (case-insensitive). */
  @Query("SELECT u FROM AppUser u WHERE LOWER(u.email) = LOWER(:email)")
  Optional<AppUser> findByEmail(@Param("email") String email);

  /** Lista utilizadores por papel (CUSTOMER, RESTAURANT_ADMIN, COURIER). */
  List<AppUser> findByRole(UserRole role);
}
