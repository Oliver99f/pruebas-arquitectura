package ec.edu.arq.transactions;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "payment_transactions")
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate occurredOn;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    protected Transaction() {
    }

    public Transaction(LocalDate occurredOn, BigDecimal amount) {
        this.occurredOn = occurredOn;
        this.amount = amount;
    }

    public LocalDate getOccurredOn() {
        return occurredOn;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
