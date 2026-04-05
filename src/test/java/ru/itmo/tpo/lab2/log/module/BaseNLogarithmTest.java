package ru.itmo.tpo.lab2.log.module;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.itmo.tpo.lab2.log.BaseNLogarithm;
import ru.itmo.tpo.lab2.log.NaturalLogarithm;

import java.math.BigDecimal;

import static ru.itmo.tpo.lab2.TestSupport.PRECISION;
import static ru.itmo.tpo.lab2.TestSupport.assertClose;
import static ru.itmo.tpo.lab2.TestSupport.expected;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BaseNLogarithmTest {
    private BaseNLogarithm log2;
    private BaseNLogarithm log3;

    @BeforeEach
    void init() {
        NaturalLogarithm naturalLogarithm = new NaturalLogarithm();
        log2 = new BaseNLogarithm(2, naturalLogarithm);
        log3 = new BaseNLogarithm(3, naturalLogarithm);
    }

    @Test
    void shouldRejectNullArgument() {
        assertThrows(NullPointerException.class, () -> log2.calculate(null, PRECISION));
        assertThrows(NullPointerException.class, () -> log2.calculate(BigDecimal.ONE, null));
    }

    @Test
    void shouldRejectInvalidPrecisionValue() {
        assertThrows(ArithmeticException.class, () -> log2.calculate(BigDecimal.ONE, BigDecimal.ZERO));
        assertThrows(ArithmeticException.class, () -> log2.calculate(BigDecimal.ONE, BigDecimal.valueOf(-0.1)));
        assertThrows(ArithmeticException.class, () -> log2.calculate(BigDecimal.ONE, BigDecimal.ONE));

        assertThrows(ArithmeticException.class, () -> log3.calculate(BigDecimal.ONE, BigDecimal.ZERO));
        assertThrows(ArithmeticException.class, () -> log3.calculate(BigDecimal.ONE, BigDecimal.valueOf(-0.1)));
        assertThrows(ArithmeticException.class, () -> log3.calculate(BigDecimal.ONE, BigDecimal.ONE));
    }

    @ParameterizedTest(name = "log2({0}) = {1}")
    @DisplayName("Проверка значений log2(x)")
    @CsvSource({
            "-1.0000000000, NaN",
            "0.0000000000, NaN",
            "0.5000000000, -1.0000000000",
            "1.0000000000, 0.0000000000",
            "2.0000000000, 1.0000000000"
    })
    void shouldCalculateLog2(BigDecimal x, String y) {
        if ("NaN".equals(y)) {
            assertThrows(ArithmeticException.class, () -> log2.calculate(x, PRECISION));
            return;
        }

        assertClose(expected(y), log2.calculate(x, PRECISION));
    }

    @ParameterizedTest(name = "log3({0}) = {1}")
    @DisplayName("Проверка значений log3(x)")
    @CsvSource({
            "-1.0000000000, NaN",
            "0.0000000000, NaN",
            "0.5000000000, -0.6309297536",
            "1.0000000000, 0.0000000000",
            "2.0000000000, 0.6309297536"
    })
    void shouldCalculateLog3(BigDecimal x, String y) {
        if ("NaN".equals(y)) {
            assertThrows(ArithmeticException.class, () -> log3.calculate(x, PRECISION));
            return;
        }

        assertClose(expected(y), log3.calculate(x, PRECISION));
    }
}
