package pt.ul.fc.css.tascaeats.delivery.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.LocalDateTime;

/**
 * Entrega de um pedido por um entregador no microserviço.
 *
 * <p>Esta entidade é desacoplada do monólito: em vez de referências JPA a {@code Order}, utiliza
 * apenas o {@code orderId} como referência lógica. A {@code deliveryAddress} é uma cópia da morada
 * de entrega recebida via evento Kafka.
 *
 * <p>Regras de negócio:
 *
 * <ul>
 *   <li>Não devem associar uma entrega a um entregador que não está disponível.
 *   <li>Um entregador não pode fazer duas entregas ao mesmo tempo.
 * </ul>
 */
@Entity
@Table(name = "deliveries")
public class Delivery {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Version private Long version;

  /** Entregador responsável pela entrega. */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "courier_id", nullable = false)
  private Courier courier;

  /** ID do pedido no monólito (referência lógica, sem FK). */
  @Column(nullable = false, unique = true)
  private Long orderId;

  /** Cópia da morada de entrega recebida do monólito. */
  @Column(nullable = false)
  private String deliveryAddress;

  /** Estado atual da entrega. */
  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private DeliveryStatus status = DeliveryStatus.ASSIGNED;

  /** Hora em que o entregador retirou o pedido do restaurante. */
  @Column private LocalDateTime pickupTime;

  /** Hora em que o pedido foi entregue ao cliente. */
  @Column private LocalDateTime deliveryTime;

  protected Delivery() {
    // Construtor sem argumentos exigido pelo JPA
  }

  public Delivery(Courier courier, Long orderId, String deliveryAddress) {
    this.courier = courier;
    this.orderId = orderId;
    this.deliveryAddress = deliveryAddress;
    this.status = DeliveryStatus.ASSIGNED;
  }

  // ── Getters & Setters ──────────────────────────────────

  public Long getId() {
    return id;
  }

  public Long getVersion() {
    return version;
  }

  public Courier getCourier() {
    return courier;
  }

  public void setCourier(Courier courier) {
    this.courier = courier;
  }

  public Long getOrderId() {
    return orderId;
  }

  public void setOrderId(Long orderId) {
    this.orderId = orderId;
  }

  public String getDeliveryAddress() {
    return deliveryAddress;
  }

  public void setDeliveryAddress(String deliveryAddress) {
    this.deliveryAddress = deliveryAddress;
  }

  public DeliveryStatus getStatus() {
    return status;
  }

  public void setStatus(DeliveryStatus status) {
    this.status = status;
  }

  public LocalDateTime getPickupTime() {
    return pickupTime;
  }

  public void setPickupTime(LocalDateTime pickupTime) {
    this.pickupTime = pickupTime;
  }

  public LocalDateTime getDeliveryTime() {
    return deliveryTime;
  }

  public void setDeliveryTime(LocalDateTime deliveryTime) {
    this.deliveryTime = deliveryTime;
  }
}
