package ec.edu.arq.commission;

import java.math.BigDecimal;

public interface CommissionRates {
    BigDecimal basic();
    BigDecimal intermediate();
    BigDecimal advanced();
}
