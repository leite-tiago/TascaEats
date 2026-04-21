package pt.ul.fc.css.tascaeats.domain;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/**
 * Menu partilhado de produtos.
 * 
 * "Deve ser permitido a partilha de um mesmo menu entre diversos restaurantes 
 * (e.g., uma cadeia de restaurantes pode ter um menu comum). O sistema deve 
 * permitir a gestão de menus e a associação desses menus a restaurantes."
 */
@Entity
@Table(name = "menus")
public class Menu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(nullable = false)
    private String name;

    /** Produtos deste menu. */
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "menu_products",
        joinColumns = @JoinColumn(name = "menu_id"),
        inverseJoinColumns = @JoinColumn(name = "product_id")
    )
    private List<Product> products = new ArrayList<>();

    /** 
     * Restaurantes que adotam este menu. É mais prático gerir 
     * bidirecionalmente a partir do restaurante (owner), mas 
     * deixamos mapeado bidirecional.
     */
    @ManyToMany(mappedBy = "menus")
    private List<Restaurant> restaurants = new ArrayList<>();

    protected Menu() {
        // Construtor sem argumentos exigido pelo JPA
    }

    public Menu(String name) {
        this.name = name;
    }

    // ── Métodos de negócio ─────────────────────────────────

    public void addProduct(Product product) {
        this.products.add(product);
    }

    public void removeProduct(Product product) {
        this.products.remove(product);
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

    public List<Product> getProducts() {
        return products;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
    }

    public List<Restaurant> getRestaurants() {
        return restaurants;
    }

    public void setRestaurants(List<Restaurant> restaurants) {
        this.restaurants = restaurants;
    }
}
