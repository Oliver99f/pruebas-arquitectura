package ec.edu.arq.commission;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommissionServiceTest {
    @Mock CommissionRates rates;
    @InjectMocks CommissionService service;

    @ParameterizedTest
    @CsvSource({"0,0.00", "1.25,0.03", "1.24,0.02", "99.99,2.00"})
    void appliesBasicRateAndRoundsHalfUp(String amount, String expected) {
        when(rates.basic()).thenReturn(new BigDecimal("0.02"));

        assertEquals(new BigDecimal(expected), service.calculate(new BigDecimal(amount)));
        verify(rates).basic();
    }

    @ParameterizedTest
    @CsvSource({"100,5.00", "100.01,5.00", "499.99,25.00"})
    void appliesIntermediateRate(String amount, String expected) {
        when(rates.intermediate()).thenReturn(new BigDecimal("0.05"));

        assertEquals(new BigDecimal(expected), service.calculate(new BigDecimal(amount)));
        verify(rates).intermediate();
    }

    @ParameterizedTest
    @CsvSource({"500,40.00", "500.01,40.00"})
    void appliesAdvancedRate(String amount, String expected) {
        when(rates.advanced()).thenReturn(new BigDecimal("0.08"));

        assertEquals(new BigDecimal(expected), service.calculate(new BigDecimal(amount)));
        verify(rates).advanced();
    }

    @Test
    void rejectsNegativeAndNullAmounts() {
        assertThrows(IllegalArgumentException.class, () -> service.calculate(new BigDecimal("-0.01")));
        assertThrows(NullPointerException.class, () -> service.calculate(null));
        verifyNoInteractions(rates);
    }
}
