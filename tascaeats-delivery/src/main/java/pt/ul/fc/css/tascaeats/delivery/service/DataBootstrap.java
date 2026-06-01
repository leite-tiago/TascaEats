package pt.ul.fc.css.tascaeats.delivery.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import pt.ul.fc.css.tascaeats.delivery.domain.Courier;
import pt.ul.fc.css.tascaeats.delivery.repository.CourierRepository;

/**
 * Componente para inicialização de dados no microserviço de entregas.
 *
 * <p>Cria alguns entregadores de teste se a base de dados estiver vazia.
 */
@Component
public class DataBootstrap implements CommandLineRunner {

  private static final Logger logger = LoggerFactory.getLogger(DataBootstrap.class);
  private final CourierRepository courierRepository;

  public DataBootstrap(CourierRepository courierRepository) {
    this.courierRepository = courierRepository;
  }

  @Override
  public void run(String... args) {
    if (courierRepository.count() == 0) {
      logger.info("A base de dados de entregadores está vazia. A criar dados de teste...");

      courierRepository.save(
          new Courier(100L, "João Silva", "joao@example.com", "Rua das Flores 1", "Lisboa"));
      courierRepository.save(
          new Courier(101L, "Maria Santos", "maria@example.com", "Av. da Liberdade 10", "Lisboa"));
      courierRepository.save(
          new Courier(102L, "Pedro Costa", "pedro@example.com", "Praça do Giraldo", "Évora"));
      courierRepository.save(
          new Courier(103L, "Ana Oliveira", "ana@example.com", "Rua de Santa Catarina", "Porto"));

      logger.info("Dados de teste criados com sucesso.");
    } else {
      logger.info("Base de dados de entregadores já contém dados. A ignorar bootstrap.");
    }
  }
}
