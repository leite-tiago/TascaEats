package pt.ul.fc.css.tascaeats.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/**
 * Morada associada a um utilizador ou pedido.
 * 
 * "Um cliente pode ter várias moradas associadas, e pode escolher uma delas no
 * momento de fazer um pedido ou utilizar uma morada nova."
 */
@Entity
@Table(name = "addresses")
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private String city;

    /** Utilizador ao qual esta morada pertence. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Column(nullable = false)
    private boolean isDefault = false;

    protected Address() {
        // Construtor sem argumentos exigido pelo JPA
    }

    public Address(String address, String city, AppUser user) {
        this.address = address;
        this.city = city;
        this.user = user;
    }

    // ── Getters & Setters ──────────────────────────────────

    public Long getId() {
        return id;
    }

    public Long getVersion() {
        return version;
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

    public AppUser getUser() {
        return user;
    }

    public void setUser(AppUser user) {
        this.user = user;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public void setDefault(boolean isDefault) {
        this.isDefault = isDefault;
    }
}
