package ru.itmo.tpo.lab2.log.module;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.itmo.tpo.lab2.log.NaturalLogarithm;

import java.math.BigDecimal;

import static ru.itmo.tpo.lab2.TestSupport.PRECISION;
import static ru.itmo.tpo.lab2.TestSupport.assertClose;
import static ru.itmo.tpo.lab2.TestSupport.expected;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NaturalLogarithmTest {
    private NaturalLogarithm logarithm;

    @BeforeEach
    void init() {
        logarithm = new NaturalLogarithm();
    }

    @Test
    void shouldRejectNullArgument() {
        assertThrows(NullPointerException.class, () -> logarithm.calculate(null, PRECISION));
        assertThrows(NullPointerException.class, () -> logarithm.calculate(BigDecimal.ONE, null));
    }

    @Test
    void shouldRejectInvalidPrecisionValue() {
        assertThrows(ArithmeticException.class, () -> logarithm.calculate(BigDecimal.ONE, BigDecimal.ZERO));
        assertThrows(ArithmeticException.class, () -> logarithm.calculate(BigDecimal.ONE, BigDecimal.valueOf(-0.1)));
        assertThrows(ArithmeticException.class, () -> logarithm.calculate(BigDecimal.ONE, BigDecimal.ONE));
    }

    @ParameterizedTest(name = "ln({0}) = {1}")
    @DisplayName("Проверка значений ln(x)")
    @CsvSource({
            "-1.0000000000, NaN",
            "0.0000000000, NaN",
            "0.5000000000, -0.6931471806",
            "1.0000000000, 0.0000000000",
            "2.0000000000, 0.6931471806"
    })
    void shouldCalculateTableValues(BigDecimal x, String y) {
        if ("NaN".equals(y)) {
            assertThrows(ArithmeticException.class, () -> logarithm.calculate(x, PRECISION));
            return;
        }

        assertClose(expected(y), logarithm.calculate(x, PRECISION));
    }
}
