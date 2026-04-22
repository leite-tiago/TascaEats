package pt.ul.fc.css.tascaeats.domain;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/**
 * Utilizador da plataforma TascaEats.
 *
 * "Um utilizador pode interagir com o sistema com diferentes perfis:
 * como Cliente, como Administrador do Restaurante ou como Entregador.
 * Todos partilham dados base de autenticação e identificação,
 * mas têm permissões e papéis distintos."
 */
@Entity
@Table(name = "app_users")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private String city;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    @Column(nullable = false)
    private boolean active = true;

    /** Apenas relevante para utilizadores com role COURIER. */
    @Column(nullable = false)
    private boolean courierAvailable = false;

    /** Moradas múltiplas do utilizador. */
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Address> addresses = new ArrayList<>();

    protected AppUser() {
        // Construtor sem argumentos exigido pelo JPA
    }

    public AppUser(String name, String email, String address, String city, UserRole role) {
        this.name = name;
        this.email = email;
        this.address = address;
        this.city = city;
        this.role = role;
        this.active = true;
        this.courierAvailable = (role == UserRole.COURIER);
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

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isCourierAvailable() {
        return courierAvailable;
    }

    public void setCourierAvailable(boolean courierAvailable) {
        this.courierAvailable = courierAvailable;
    }

    public List<Address> getAddresses() {
        return addresses;
    }

    public void addAddress(Address address) {
        this.addresses.add(address);
        address.setUser(this);
    }

    public void removeAddress(Address address) {
        this.addresses.remove(address);
        address.setUser(null);
    }
}
