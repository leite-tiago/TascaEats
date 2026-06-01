package pt.ul.fc.css.tascaeats.delivery.service;

import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.tascaeats.delivery.domain.Courier;
import pt.ul.fc.css.tascaeats.delivery.dto.CourierResponse;
import pt.ul.fc.css.tascaeats.delivery.dto.CreateCourierRequest;
import pt.ul.fc.css.tascaeats.delivery.dto.UpdateCourierRequest;
import pt.ul.fc.css.tascaeats.delivery.dto.CourierEvent;
import pt.ul.fc.css.tascaeats.delivery.exception.BusinessException;
import pt.ul.fc.css.tascaeats.delivery.exception.NotFoundException;
import pt.ul.fc.css.tascaeats.delivery.repository.CourierRepository;

/**
 * Serviço para gestão de entregadores no microserviço.
 *
 * <p>Funcionalidades:
 *
 * <ul>
 *   <li>Registo de entregadores (sincronizado via Kafka ou REST).
 *   <li>Atualização e gestão do perfil de entregadores.
 *   <li>Filtros e buscas relativos a entregadores.
 * </ul>
 */
@Service
@Transactional
public class CourierService {

  private final CourierRepository courierRepository;

  public CourierService(CourierRepository courierRepository) {
    this.courierRepository = courierRepository;
  }

  /**
   * Regista um novo entregador.
   *
   * @param req dados do novo entregador
   * @return resposta com os dados criados
   * @throws BusinessException se já existir um courier com o mesmo externalId
   */
  public CourierResponse create(CreateCourierRequest req) {
    if (courierRepository.existsByExternalId(req.externalId())) {
      throw new BusinessException("Já existe um entregador com o externalId: " + req.externalId());
    }

    Courier courier =
        new Courier(req.externalId(), req.name(), req.email(), req.address(), req.city());
    courier = courierRepository.save(courier);

    return toResponse(courier);
  }

  /** Obtém um entregador pelo seu ID local. */
  @Transactional(readOnly = true)
  public CourierResponse findById(Long id) {
    return toResponse(loadCourier(id));
  }

  /** Obtém um entregador pelo seu ID externo (referência ao monólito). */
  @Transactional(readOnly = true)
  public CourierResponse findByExternalId(Long externalId) {
    Courier courier =
        courierRepository
            .findByExternalId(externalId)
            .orElseThrow(
                () ->
                    new NotFoundException(
                        "Entregador não encontrado com externalId: " + externalId));
    return toResponse(courier);
  }

  /** Lista todos os entregadores. */
  @Transactional(readOnly = true)
  public List<CourierResponse> findAll() {
    return courierRepository.findAll().stream().map(this::toResponse).toList();
  }

  /**
   * Pesquisa entregadores com filtros opcionais.
   *
   * @param name filtro parcial por nome (case-insensitive)
   * @param available filtro por disponibilidade
   * @return lista de entregadores que satisfazem os critérios
   */
  @Transactional(readOnly = true)
  public List<CourierResponse> search(String name, String city, Boolean available) {
    Specification<Courier> spec =
        Specification.where(nameContains(name)).and(cityContains(city)).and(isAvailable(available));

    return courierRepository.findAll(spec).stream().map(this::toResponse).toList();
  }

  /** Atualiza os dados de um entregador existente. */
  public CourierResponse update(Long id, UpdateCourierRequest req) {
    Courier courier = loadCourier(id);

    courier.setName(req.name());
    courier.setEmail(req.email());
    courier.setAddress(req.address());
    courier.setCity(req.city());
    courier.setAvailable(req.available());
    courier.setActive(req.active());

    courier = courierRepository.save(courier);
    return toResponse(courier);
  }

  /** Desativa um entregador (soft-delete). */
  public void delete(Long id) {
    Courier courier = loadCourier(id);
    courier.setActive(false);
    courier.setAvailable(false);
    courierRepository.save(courier);
  }

  /** Sincroniza os dados do entregador a partir de eventos do monólito. */
  public void syncCourier(CourierEvent event) {
    Courier courier = courierRepository.findByExternalId(event.externalId()).orElse(null);
    if ("DELETE".equalsIgnoreCase(event.action())) {
      if (courier != null) {
        courier.setActive(false);
        courier.setAvailable(false);
        courierRepository.save(courier);
      }
    } else {
      if (courier == null) {
        courier = new Courier(event.externalId(), event.name(), event.email(), event.address(), event.city());
      } else {
        courier.setName(event.name());
        courier.setEmail(event.email());
        courier.setAddress(event.address());
        courier.setCity(event.city());
      }
      courier.setAvailable(event.available());
      courier.setActive(event.active());
      courierRepository.save(courier);
    }
  }

  /** Carrega um entregador pelo ID ou lança NotFoundException. */
  protected Courier loadCourier(Long id) {
    return courierRepository
        .findById(id)
        .orElseThrow(() -> new NotFoundException("Entregador não encontrado com id: " + id));
  }

  private CourierResponse toResponse(Courier c) {
    return new CourierResponse(
        c.getId(),
        c.getExternalId(),
        c.getName(),
        c.getEmail(),
        c.getAddress(),
        c.getCity(),
        c.isAvailable(),
        c.isActive());
  }

  // ── JPA Specifications ─────────────────────────────────

  private static Specification<Courier> nameContains(String name) {
    return (root, query, cb) -> {
      if (name == null || name.isBlank()) {
        return cb.conjunction();
      }
      return cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    };
  }

  private static Specification<Courier> cityContains(String city) {
    return (root, query, cb) -> {
      if (city == null || city.isBlank()) {
        return cb.conjunction();
      }
      return cb.like(cb.lower(root.get("city")), "%" + city.toLowerCase() + "%");
    };
  }

  private static Specification<Courier> isAvailable(Boolean available) {
    return (root, query, cb) -> {
      if (available == null) {
        return cb.conjunction();
      }
      return cb.equal(root.get("available"), available);
    };
  }
}
