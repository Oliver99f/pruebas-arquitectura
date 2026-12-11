package ec.edu.arq.commission;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class CommissionService {
    private static final BigDecimal FIRST_LIMIT = new BigDecimal("100");
    private static final BigDecimal SECOND_LIMIT = new BigDecimal("500");
    private final CommissionRates rates;

    public CommissionService(CommissionRates rates) {
        this.rates = Objects.requireNonNull(rates);
    }

    public BigDecimal calculate(BigDecimal amount) {
        Objects.requireNonNull(amount);
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("El monto debe ser mayor o igual a cero");
        }

        BigDecimal rate;
        if (amount.compareTo(FIRST_LIMIT) < 0) {
            rate = rates.basic();
        } else if (amount.compareTo(SECOND_LIMIT) < 0) {
            rate = rates.intermediate();
        } else {
            rate = rates.advanced();
        }

        return amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }
}
