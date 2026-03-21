package pt.ul.fc.css.tascaeats.domain;

import java.time.LocalDateTime;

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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/**
 * Entrega de um pedido por um entregador.
 *
 * "Quando um pedido está pronto, é alocado a um entregador disponível.
 * O sistema deve manter o registo das entregas, associando o entregador,
 * o pedido e os horários de retirada e entrega no cliente final."
 *
 * Regras de negócio:
 * - "Não devem associar uma entrega a um entregador que não está disponível."
 * - "Um entregador não pode fazer duas entregas ao mesmo tempo."
 */
@Entity
@Table(name = "deliveries")
public class Delivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    /** Entregador responsável pela entrega. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "courier_id", nullable = false)
    private AppUser courier;

    /** Pedido associado a esta entrega (relação 1-1). */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;

    /** Estado atual da entrega. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryStatus status = DeliveryStatus.ASSIGNED;

    /** Hora em que o entregador retirou o pedido do restaurante. */
    @Column
    private LocalDateTime pickupTime;

    /** Hora em que o pedido foi entregue ao cliente. */
    @Column
    private LocalDateTime deliveryTime;

    protected Delivery() {
        // Construtor sem argumentos exigido pelo JPA
    }

    public Delivery(AppUser courier, Order order) {
        this.courier = courier;
        this.order = order;
        this.status = DeliveryStatus.ASSIGNED;
    }

    // ── Getters & Setters ──────────────────────────────────

    public Long getId() {
        return id;
    }

    public Long getVersion() {
        return version;
    }

    public AppUser getCourier() {
        return courier;
    }

    public void setCourier(AppUser courier) {
        this.courier = courier;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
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
