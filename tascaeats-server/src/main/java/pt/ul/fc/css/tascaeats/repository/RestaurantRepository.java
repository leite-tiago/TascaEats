package pt.ul.fc.css.tascaeats.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.tascaeats.domain.Restaurant;

/**
 * Repositório para a entidade {@link Restaurant}.
 *
 * <p>Suporta operações CRUD e consulta de pesquisa por nome e cidade (caso de uso D).
 */
@Repository
public interface RestaurantRepository
    extends JpaRepository<Restaurant, Long>, JpaSpecificationExecutor<Restaurant> {

  /** Pesquisa restaurantes por nome e/ou cidade (case-insensitive, correspondência parcial). */
  @Query(
      "SELECT r FROM Restaurant r "
          + "WHERE LOWER(r.name) LIKE LOWER(CONCAT('%', :name, '%')) "
          + "AND LOWER(r.city) LIKE LOWER(CONCAT('%', :city, '%'))")
  List<Restaurant> search(@Param("name") String name, @Param("city") String city);

  @Query("SELECT r FROM Restaurant r WHERE r.currentMenu.id = :menuId")
  List<Restaurant> findByMenuId(@Param("menuId") Long menuId);
}
