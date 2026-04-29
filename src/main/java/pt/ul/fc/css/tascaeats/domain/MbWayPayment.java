package pt.ul.fc.css.tascaeats.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** Pagamento via MBWay. */
@Entity
@Table(name = "payment_mbway")
public class MbWayPayment extends Payment {

  /** Número de telemóvel associado ao MBWay. */
  @Column(nullable = false)
  private String phoneNumber;

  protected MbWayPayment() {
    super();
  }

  public MbWayPayment(BigDecimal amount, Order order, String phoneNumber) {
    super(amount, order);
    this.phoneNumber = phoneNumber;
  }

  // ── Getters & Setters ──────────────────────────────────

  public String getPhoneNumber() {
    return phoneNumber;
  }

  public void setPhoneNumber(String phoneNumber) {
    this.phoneNumber = phoneNumber;
  }

  @Override
  public String getType() {
    return "MBWAY";
  }
}
