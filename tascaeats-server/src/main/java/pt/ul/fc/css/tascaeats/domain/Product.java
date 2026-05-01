package pt.ul.fc.css.tascaeats.domain;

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
import java.math.BigDecimal;

/**
 * Produto do cardápio de um restaurante.
 *
 * <p>"O restaurante possui um cardápio composto por vários produtos, cada um com nome, descrição,
 * preço e estado de disponibilidade."
 *
 * <p>Regra de negócio: "Um produto associado a um pedido antigo não pode ser completamente removido
 * do cardápio (soft-delete)."
 */
@Entity
@Table(name = "products")
public class Product {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Version private Long version;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false, length = 1000)
  private String description;

  @Column(nullable = false, precision = 10, scale = 2)
  private BigDecimal price;

  @Column(nullable = false)
  private boolean available = true;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ProductCategory category = ProductCategory.OTHER;

  /** Filtro por popularidade: número de vezes pedido. */
  @Column(nullable = false)
  private int popularity = 0;

  /** Soft-delete: produto não visível no cardápio mas mantido para histórico de pedidos. */
  @Column(nullable = false)
  private boolean deleted = false;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "restaurant_id", nullable = false)
  private Restaurant restaurant;

  protected Product() {
    // Construtor sem argumentos exigido pelo JPA
  }

  public Product(String name, String description, BigDecimal price, Restaurant restaurant) {
    this(name, description, price, restaurant, ProductCategory.OTHER);
  }

  public Product(String name, String description, BigDecimal price, Restaurant restaurant, ProductCategory category) {
    this.name = name;
    this.description = description;
    this.price = price;
    this.restaurant = restaurant;
    this.category = category;
    this.available = true;
    this.deleted = false;
  }

  // ── Getters & Setters ──────────────────────────────────

  public Long getId() {
    return id;
  }

  public Long getVersion() {
    return version;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public BigDecimal getPrice() {
    return price;
  }

  public void setPrice(BigDecimal price) {
    this.price = price;
  }

  public boolean isAvailable() {
    return available;
  }

  public void setAvailable(boolean available) {
    this.available = available;
  }

  public boolean isDeleted() {
    return deleted;
  }

  public void setDeleted(boolean deleted) {
    this.deleted = deleted;
  }

  public Restaurant getRestaurant() {
    return restaurant;
  }

  public void setRestaurant(Restaurant restaurant) {
    this.restaurant = restaurant;
  }

  public ProductCategory getCategory() {
    return category;
  }

  public void setCategory(ProductCategory category) {
    this.category = category;
  }

  public int getPopularity() {
    return popularity;
  }

  // ── Métodos de negócio ─────────────────────────────────

  public void incrementPopularity() {
    this.popularity++;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    Product product = (Product) o;
    return id != null && id.equals(product.id);
  }

  @Override
  public int hashCode() {
    return id != null ? id.hashCode() : 0;
  }
}
