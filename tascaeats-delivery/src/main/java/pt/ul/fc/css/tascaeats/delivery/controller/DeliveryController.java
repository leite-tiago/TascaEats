package pt.ul.fc.css.tascaeats.delivery.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pt.ul.fc.css.tascaeats.delivery.dto.AssignCourierRequest;
import pt.ul.fc.css.tascaeats.delivery.dto.DeliveryResponse;
import pt.ul.fc.css.tascaeats.delivery.dto.UpdateDeliveryStatusRequest;
import pt.ul.fc.css.tascaeats.delivery.dto.UpdateDeliveryTimeRequest;
import pt.ul.fc.css.tascaeats.delivery.service.DeliveryManagementService;

/**
 * REST controller para gestão de entregas no microserviço.
 *
 * <p>Endpoints:
 *
 * <ul>
 *   <li>POST /api/deliveries/order/{orderId}/assign — atribuir courier manualmente
 *   <li>GET /api/deliveries/order/{orderId} — obter entrega por pedido
 *   <li>GET /api/deliveries/courier/{courierId} — listar entregas do courier
 *   <li>PATCH /api/deliveries/{deliveryId}/pickup-time — registar hora de recolha
 *   <li>PATCH /api/deliveries/{deliveryId}/delivery-time — registar hora de entrega
 *   <li>PATCH /api/deliveries/{deliveryId}/status — atualizar status
 * </ul>
 */
@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

  private final DeliveryManagementService deliveryManagementService;

  public DeliveryController(DeliveryManagementService deliveryManagementService) {
    this.deliveryManagementService = deliveryManagementService;
  }

  @PostMapping("/order/{orderId}/assign")
  @ResponseStatus(HttpStatus.CREATED)
  public DeliveryResponse assignCourier(
      @PathVariable Long orderId, @RequestBody AssignCourierRequest request) {
    return deliveryManagementService.assignCourier(
        orderId, request.courierId(), "Morada a definir via evento");
  }

  @GetMapping("/order/{orderId}")
  public DeliveryResponse getByOrderId(@PathVariable Long orderId) {
    return deliveryManagementService.getDeliveryByOrderId(orderId);
  }

  @GetMapping("/courier/{courierId}")
  public List<DeliveryResponse> getByCourierId(@PathVariable Long courierId) {
    return deliveryManagementService.getDeliveriesByCourier(courierId);
  }

  @PatchMapping("/{deliveryId}/pickup-time")
  public DeliveryResponse updatePickupTime(
      @PathVariable Long deliveryId, @RequestBody UpdateDeliveryTimeRequest request) {
    return deliveryManagementService.updatePickupTime(deliveryId, request.time());
  }

  @PatchMapping("/{deliveryId}/delivery-time")
  public DeliveryResponse updateDeliveryTime(
      @PathVariable Long deliveryId, @RequestBody UpdateDeliveryTimeRequest request) {
    return deliveryManagementService.updateDeliveryTime(deliveryId, request.time());
  }

  @PatchMapping("/{deliveryId}/status")
  public DeliveryResponse updateStatus(
      @PathVariable Long deliveryId, @RequestBody UpdateDeliveryStatusRequest request) {
    return deliveryManagementService.updateStatus(deliveryId, request.status());
  }
}
