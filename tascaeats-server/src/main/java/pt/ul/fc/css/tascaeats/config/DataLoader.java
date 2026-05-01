package pt.ul.fc.css.tascaeats.config;

import java.math.BigDecimal;
import java.util.Arrays;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pt.ul.fc.css.tascaeats.domain.AppUser;
import pt.ul.fc.css.tascaeats.domain.Menu;
import pt.ul.fc.css.tascaeats.domain.Product;
import pt.ul.fc.css.tascaeats.domain.Restaurant;
import pt.ul.fc.css.tascaeats.domain.ProductCategory;
import pt.ul.fc.css.tascaeats.domain.RestaurantStatus;
import pt.ul.fc.css.tascaeats.domain.UserRole;
import pt.ul.fc.css.tascaeats.repository.AppUserRepository;
import pt.ul.fc.css.tascaeats.repository.MenuRepository;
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
      ProductRepository productRepo,
      MenuRepository menuRepo) {

    return args -> {
      // ── Utilizadores ──────────────────────────────────────
      // Clientes
      AppUser cliente1 = userRepo.save(new AppUser("João Silva", "joao@email.com", "Rua das Flores 10", "Lisboa", UserRole.CUSTOMER));
      AppUser cliente2 = userRepo.save(new AppUser("Maria Santos", "maria@email.com", "Av. da Liberdade 25", "Porto", UserRole.CUSTOMER));
      AppUser cliente3 = userRepo.save(new AppUser("Tiago Silva", "tiago@email.com", "Rua de Cima 5", "Coimbra", UserRole.CUSTOMER));
      AppUser cliente4 = userRepo.save(new AppUser("Sofia Costa", "sofia@email.com", "Rua de Baixo 12", "Faro", UserRole.CUSTOMER));
      AppUser cliente5 = userRepo.save(new AppUser("Rui Santos", "rui@email.com", "Praça da República 1", "Lisboa", UserRole.CUSTOMER));

      // Administradores de restaurante
      AppUser admin1 = userRepo.save(new AppUser("RodrigoFrutuoso", "rodrigofrutuoso@email.com", "Rua do Comércio 5", "Lisboa", UserRole.RESTAURANT_ADMIN));
      AppUser admin2 = userRepo.save(new AppUser("TiagoLeite", "tiagoleite@email.com", "Rua de Santa Catarina 100", "Porto", UserRole.RESTAURANT_ADMIN));
      AppUser admin3 = userRepo.save(new AppUser("SimaoAlexandre", "simaoalexandre@email.com", "Avenida Central 10", "Braga", UserRole.RESTAURANT_ADMIN));

      // Entregadores
      AppUser courier1 = userRepo.save(new AppUser("Carlos Mendes", "carlos@email.com", "Rua Augusta 50", "Lisboa", UserRole.COURIER));
      AppUser courier2 = userRepo.save(new AppUser("Pedro Rodrigues", "pedro@email.com", "Rua do Almada 30", "Porto", UserRole.COURIER));
      AppUser courier3 = userRepo.save(new AppUser("Miguel Oliveira", "miguel@email.com", "Rua Direita 5", "Braga", UserRole.COURIER));
      AppUser courier4 = userRepo.save(new AppUser("Beatriz Lima", "beatriz@email.com", "Rua do Sol 20", "Lisboa", UserRole.COURIER));

      // ── Restaurantes ──────────────────────────────────────
      Restaurant rest1 = new Restaurant("Tasca do Zé", "501234567", "Rua da Prata 15", "Lisboa", admin1);
      rest1.setStatus(RestaurantStatus.OPEN);
      rest1.setCuisineType("Portuguesa");
      rest1 = restaurantRepo.save(rest1);

      Restaurant rest2 = new Restaurant("Cantina do Porto", "502345678", "Rua das Oliveiras 8", "Porto", admin2);
      rest2.setStatus(RestaurantStatus.OPEN);
      rest2.setCuisineType("Regional");
      rest2 = restaurantRepo.save(rest2);

      Restaurant rest3 = new Restaurant("Pizza Place", "503456789", "Rua dos Combatentes 50", "Braga", admin3);
      rest3.setStatus(RestaurantStatus.OPEN);
      rest3.setCuisineType("Italiana");
      rest3 = restaurantRepo.save(rest3);

      Restaurant rest4 = new Restaurant("Sushi House", "504567890", "Rua de Tanger 10", "Lisboa", admin1);
      rest4.setStatus(RestaurantStatus.OPEN);
      rest4.setCuisineType("Japonesa");
      rest4 = restaurantRepo.save(rest4);

      Restaurant rest5 = new Restaurant("Burger Joint", "505678901", "Avenida da Liberdade 200", "Porto", admin2);
      rest5.setStatus(RestaurantStatus.CLOSED);
      rest5.setCuisineType("Fast Food");
      rest5 = restaurantRepo.save(rest5);

      // ── Produtos ──────────────────────────────────────────
      // Tasca do Zé
      productRepo.save(new Product("Francesinha", "Francesinha tradicional", new BigDecimal("12.50"), rest1, ProductCategory.MAIN_COURSE));
      productRepo.save(new Product("Bacalhau à Brás", "Bacalhau desfiado", new BigDecimal("15.00"), rest1, ProductCategory.MAIN_COURSE));
      productRepo.save(new Product("Bifana", "Bifana no pão", new BigDecimal("4.50"), rest1, ProductCategory.SNACK));
      Product esgotado = new Product("Polvo à Lagareiro", "Polvo grelhado", new BigDecimal("22.00"), rest1, ProductCategory.MAIN_COURSE);
      esgotado.setAvailable(false);
      productRepo.save(esgotado);
 
      // Cantina do Porto
      productRepo.save(new Product("Tripas à Moda do Porto", "Tripas tradicionais", new BigDecimal("11.00"), rest2, ProductCategory.MAIN_COURSE));
      productRepo.save(new Product("Cachorrinho", "Cachorro quente à moda do Porto", new BigDecimal("5.50"), rest2, ProductCategory.SNACK));
      productRepo.save(new Product("Pastel de Nata", "Pastel de nata artesanal", new BigDecimal("1.50"), rest2, ProductCategory.DESSERT));
 
      // Pizza Place
      Product p1 = productRepo.save(new Product("Margherita", "Tomate, mozzarella e manjericão", new BigDecimal("10.00"), rest3, ProductCategory.MAIN_COURSE));
      Product p2 = productRepo.save(new Product("Pepperoni", "Tomate, mozzarella e pepperoni", new BigDecimal("12.00"), rest3, ProductCategory.MAIN_COURSE));
      Product p3 = productRepo.save(new Product("Coca-Cola", "Lata 33cl", new BigDecimal("1.80"), rest3, ProductCategory.DRINK));
 
      // Sushi House
      productRepo.save(new Product("Combinado 16 peças", "Mix de sushi e sashimi", new BigDecimal("18.00"), rest4, ProductCategory.MAIN_COURSE));
      productRepo.save(new Product("Gyoza de Porco", "5 peças", new BigDecimal("5.00"), rest4, ProductCategory.STARTER));
 
      // Burger Joint
      Product b1 = productRepo.save(new Product("Classic Burger", "Carne, queijo e alface", new BigDecimal("8.50"), rest5, ProductCategory.MAIN_COURSE));
      Product b2 = productRepo.save(new Product("Cheese Lover", "Double cheese burger", new BigDecimal("10.50"), rest5, ProductCategory.MAIN_COURSE));
      Product b3 = productRepo.save(new Product("Batatas Fritas", "Dose individual", new BigDecimal("2.50"), rest5, ProductCategory.SNACK));
 
      // ── Menus ─────────────────────────────────────────────
      Menu menuFastFood = new Menu("Menu Fast Food");
      menuFastFood.addProduct(p3); // Coca-Cola
      menuFastFood.addProduct(b1); // Classic Burger
      menuFastFood.addProduct(b3); // Batatas
      menuRepo.save(menuFastFood);

      rest5.setCurrentMenu(menuFastFood);
      restaurantRepo.save(rest5);
      
      Menu menuPizzaria = new Menu("Menu Pizzaria");
      menuPizzaria.addProduct(p1);
      menuPizzaria.addProduct(p2);
      menuPizzaria.addProduct(p3);
      menuRepo.save(menuPizzaria);
      
      rest3.setCurrentMenu(menuPizzaria);
      restaurantRepo.save(rest3);
    };
  }
}
