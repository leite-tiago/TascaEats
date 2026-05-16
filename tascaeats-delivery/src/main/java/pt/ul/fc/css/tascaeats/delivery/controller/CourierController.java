package pt.ul.fc.css.tascaeats.delivery.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pt.ul.fc.css.tascaeats.delivery.dto.CourierResponse;
import pt.ul.fc.css.tascaeats.delivery.dto.CreateCourierRequest;
import pt.ul.fc.css.tascaeats.delivery.dto.UpdateCourierRequest;
import pt.ul.fc.css.tascaeats.delivery.service.CourierService;

/**
 * REST controller para gestão de entregadores no microserviço.
 *
 * <p>Endpoints:
 *
 * <ul>
 *   <li>POST /api/couriers — criar entregador
 *   <li>GET /api/couriers — listar todos
 *   <li>GET /api/couriers/search — filtrar por nome, disponibilidade
 *   <li>GET /api/couriers/{id} — obter por ID
 *   <li>GET /api/couriers/external/{externalId} — obter por ID externo
 *   <li>PUT /api/couriers/{id} — atualizar
 *   <li>DELETE /api/couriers/{id} — desativar
 * </ul>
 */
@RestController
@RequestMapping("/api/couriers")
public class CourierController {

  private final CourierService courierService;

  public CourierController(CourierService courierService) {
    this.courierService = courierService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public CourierResponse create(@RequestBody CreateCourierRequest request) {
    return courierService.create(request);
  }

  @GetMapping
  public List<CourierResponse> findAll() {
    return courierService.findAll();
  }

  @GetMapping("/search")
  public List<CourierResponse> search(
      @RequestParam(required = false) String name,
      @RequestParam(required = false) String city,
      @RequestParam(required = false) Boolean available) {
    return courierService.search(name, city, available);
  }

  @GetMapping("/{id}")
  public CourierResponse findById(@PathVariable Long id) {
    return courierService.findById(id);
  }

  @GetMapping("/external/{externalId}")
  public CourierResponse findByExternalId(@PathVariable Long externalId) {
    return courierService.findByExternalId(externalId);
  }

  @PutMapping("/{id}")
  public CourierResponse update(@PathVariable Long id, @RequestBody UpdateCourierRequest request) {
    return courierService.update(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    courierService.delete(id);
  }
}
