package pt.ul.fc.css.tascaeats.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pt.ul.fc.css.tascaeats.domain.Restaurant;

/**
 * Repositório para a entidade {@link Restaurant}.
 *
 * Suporta operações CRUD e consulta de pesquisa
 * por nome e cidade (caso de uso D).
 */
@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    /** Pesquisa restaurantes por nome e cidade (case-insensitive, correspondência parcial). */
    List<Restaurant> findByNameContainingIgnoreCaseAndCityContainingIgnoreCase(String name, String city);
}
