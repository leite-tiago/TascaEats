package pt.ul.fc.css.tascaeats.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** Pagamento com Multibanco. */
@Entity
@Table(name = "payment_multibanco")
public class MultibancoPayment extends Payment {

  /** Bandeira do cartão (ex: VISA, MASTERCARD). */
  @Column(nullable = false)
  private String cardFlag;

  protected MultibancoPayment() {
    super();
  }

  public MultibancoPayment(BigDecimal amount, Order order, String cardFlag) {
    super(amount, order);
    this.cardFlag = cardFlag;
  }

  // ── Getters & Setters ──────────────────────────────────

  public String getCardFlag() {
    return cardFlag;
  }

  public void setCardFlag(String cardFlag) {
    this.cardFlag = cardFlag;
  }

  @Override
  public String getType() {
    return "MULTIBANCO";
  }
}
