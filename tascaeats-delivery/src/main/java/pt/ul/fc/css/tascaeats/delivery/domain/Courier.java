package pt.ul.fc.css.tascaeats.delivery.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/**
 * Projeção local do entregador no microserviço de entregas.
 *
 * <p>Esta entidade é uma cópia desacoplada do {@code AppUser} com role COURIER do monólito. O campo
 * {@code externalId} mantém a referência lógica ao ID original no monólito, permitindo a
 * sincronização via eventos Kafka.
 *
 * <p>O microserviço de entregas não tem acesso direto à base de dados do monólito.
 */
@Entity
@Table(name = "couriers")
public class Courier {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Version private Long version;

  /** ID do AppUser original no monólito. */
  @Column(nullable = false, unique = true)
  private Long externalId;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false, unique = true)
  private String email;

  @Column(nullable = false)
  private String address;

  @Column(nullable = false)
  private String city;

  /** Indica se o entregador está disponível para novas entregas. */
  @Column(nullable = false)
  private boolean available = true;

  /** Indica se o entregador está ativo no sistema. */
  @Column(nullable = false)
  private boolean active = true;

  protected Courier() {
    // Construtor sem argumentos exigido pelo JPA
  }

  public Courier(Long externalId, String name, String email, String address, String city) {
    this.externalId = externalId;
    this.name = name;
    this.email = email;
    this.address = address;
    this.city = city;
    this.available = true;
    this.active = true;
  }

  // ── Getters & Setters ──────────────────────────────────

  public Long getId() {
    return id;
  }

  public Long getVersion() {
    return version;
  }

  public Long getExternalId() {
    return externalId;
  }

  public void setExternalId(Long externalId) {
    this.externalId = externalId;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getAddress() {
    return address;
  }

  public void setAddress(String address) {
    this.address = address;
  }

  public String getCity() {
    return city;
  }

  public void setCity(String city) {
    this.city = city;
  }

  public boolean isAvailable() {
    return available;
  }

  public void setAvailable(boolean available) {
    this.available = available;
  }

  public boolean isActive() {
    return active;
  }

  public void setActive(boolean active) {
    this.active = active;
  }
}
