package pt.ul.fc.css.tascaeats.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.tascaeats.domain.Review;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

  // Procura todas as reviews feitas por um cliente específico
  List<Review> findByCustomerId(Long customerId);

  // Procura todas as reviews feitas para um restaurante específico
  List<Review> findByRestaurantId(Long restaurantId);

  // Procura todas as reviews de uma dada encomenda (order)
  List<Review> findByOrderId(Long orderId);

  // Procura uma review específica para uma encomenda e restaurante
  java.util.Optional<Review> findByOrderIdAndRestaurantId(Long orderId, Long restaurantId);
}
