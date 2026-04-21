package pt.ul.fc.css.tascaeats.domain;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Pagamento em Numerário (dinheiro físico).
 */
@Entity
@Table(name = "payment_cash")
public class CashPayment extends Payment {

    /** Troco planeado. */
    @Column(precision = 10, scale = 2)
    private BigDecimal changeAmount;

    protected CashPayment() {
        super();
    }

    public CashPayment(BigDecimal amount, Order order, BigDecimal changeAmount) {
        super(amount, order);
        this.changeAmount = changeAmount;
    }

    // ── Getters & Setters ──────────────────────────────────

    public BigDecimal getChangeAmount() {
        return changeAmount;
    }

    public void setChangeAmount(BigDecimal changeAmount) {
        this.changeAmount = changeAmount;
    }
}
