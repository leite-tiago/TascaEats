package pt.ul.fc.css.tascaeats.config;

import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pt.ul.fc.css.tascaeats.domain.AppUser;
import pt.ul.fc.css.tascaeats.domain.Product;
import pt.ul.fc.css.tascaeats.domain.Restaurant;
import pt.ul.fc.css.tascaeats.domain.RestaurantStatus;
import pt.ul.fc.css.tascaeats.domain.UserRole;
import pt.ul.fc.css.tascaeats.repository.AppUserRepository;
import pt.ul.fc.css.tascaeats.repository.ProductRepository;
import pt.ul.fc.css.tascaeats.repository.RestaurantRepository;

/**
 * Popula a base de dados com dados iniciais ao arrancar a aplicação. Recomendado pelo professor
 * para facilitar a demonstração dos casos de uso sem inserir dados manualmente durante o vídeo.
 */
@Configuration
public class DataLoader {

  @Bean
  CommandLineRunner loadData(
      AppUserRepository userRepo,
      RestaurantRepository restaurantRepo,
      ProductRepository productRepo) {

    return args -> {
      // ── Utilizadores ──────────────────────────────────────
      // Cliente
      AppUser cliente1 =
          userRepo.save(
              new AppUser(
                  "João Silva",
                  "joao@email.com",
                  "Rua das Flores 10",
                  "Lisboa",
                  UserRole.CUSTOMER));
      AppUser cliente2 =
          userRepo.save(
              new AppUser(
                  "Maria Santos",
                  "maria@email.com",
                  "Av. da Liberdade 25",
                  "Porto",
                  UserRole.CUSTOMER));

      // Administradores de restaurante
      AppUser admin1 =
          userRepo.save(
              new AppUser(
                  "António Costa",
                  "antonio@email.com",
                  "Rua do Comércio 5",
                  "Lisboa",
                  UserRole.RESTAURANT_ADMIN));
      AppUser admin2 =
          userRepo.save(
              new AppUser(
                  "Ana Ferreira",
                  "ana@email.com",
                  "Rua de Santa Catarina 100",
                  "Porto",
                  UserRole.RESTAURANT_ADMIN));

      // Entregadores
      AppUser courier1 =
          userRepo.save(
              new AppUser(
                  "Carlos Mendes",
                  "carlos@email.com",
                  "Rua Augusta 50",
                  "Lisboa",
                  UserRole.COURIER));
      AppUser courier2 =
          userRepo.save(
              new AppUser(
                  "Pedro Rodrigues",
                  "pedro@email.com",
                  "Rua do Almada 30",
                  "Porto",
                  UserRole.COURIER));

      // ── Restaurantes ──────────────────────────────────────
      Restaurant rest1 =
          new Restaurant("Tasca do Zé", "501234567", "Rua da Prata 15", "Lisboa", admin1);
      rest1.setStatus(RestaurantStatus.OPEN);
      rest1 = restaurantRepo.save(rest1);

      Restaurant rest2 =
          new Restaurant("Cantina do Porto", "502345678", "Rua das Oliveiras 8", "Porto", admin2);
      rest2.setStatus(RestaurantStatus.OPEN);
      rest2 = restaurantRepo.save(rest2);

      Restaurant rest3 =
          new Restaurant("Restaurante Fechado", "503456789", "Rua Escura 1", "Lisboa", admin1);
      // Este restaurante fica CLOSED para testar validações
      rest3 = restaurantRepo.save(rest3);

      // ── Produtos (Tasca do Zé) ────────────────────────────
      productRepo.save(
          new Product(
              "Francesinha",
              "Francesinha tradicional com molho especial",
              new BigDecimal("12.50"),
              rest1));
      productRepo.save(
          new Product(
              "Bacalhau à Brás",
              "Bacalhau desfiado com batata palha e ovos",
              new BigDecimal("15.00"),
              rest1));
      productRepo.save(
          new Product("Bifana", "Bifana no pão com mostarda", new BigDecimal("4.50"), rest1));
      Product esgotado =
          new Product(
              "Polvo à Lagareiro",
              "Polvo grelhado com batatas a murro",
              new BigDecimal("22.00"),
              rest1);
      esgotado.setAvailable(false); // produto esgotado para testar validação
      productRepo.save(esgotado);

      // ── Produtos (Cantina do Porto) ───────────────────────
      productRepo.save(
          new Product(
              "Tripas à Moda do Porto",
              "Tripas com feijão branco",
              new BigDecimal("11.00"),
              rest2));
      productRepo.save(
          new Product(
              "Cachorrinho", "Cachorro quente à moda do Porto", new BigDecimal("5.50"), rest2));
      productRepo.save(
          new Product("Pastel de Nata", "Pastel de nata artesanal", new BigDecimal("1.50"), rest2));
    };
  }
}
