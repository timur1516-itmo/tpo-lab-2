package ru.itmo.tpo.lab2.log.integration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.itmo.tpo.lab2.log.BaseNLogarithm;
import ru.itmo.tpo.lab2.log.NaturalLogarithm;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LogarithmIntegrationTest {
    private static final BigDecimal PRECISION = new BigDecimal("0.0000001");

    @Mock
    private NaturalLogarithm mockLn;

    @Spy
    private NaturalLogarithm spyLn;

    @Test
    void shouldCallLn() {
        BaseNLogarithm logarithm = new BaseNLogarithm(3, spyLn);
        logarithm.calculate(new BigDecimal("9"), PRECISION);
        verify(spyLn, atLeastOnce()).calculate(any(BigDecimal.class), any(BigDecimal.class));
    }

    @Test
    void shouldCalculateWithMockLn() {
        when(mockLn.calculate(eq(new BigDecimal("9")), any(BigDecimal.class))).thenReturn(new BigDecimal("2.1972246"));
        when(mockLn.calculate(eq(new BigDecimal("3")), any(BigDecimal.class))).thenReturn(new BigDecimal("1.0986123"));

        BaseNLogarithm logarithm = new BaseNLogarithm(3, mockLn);
        assertEquals(new BigDecimal("2.0000000"), logarithm.calculate(new BigDecimal("9"), PRECISION));
    }

    @Test
    void shouldThrowWhenLnThrows() {
        when(mockLn.calculate(any(BigDecimal.class), any(BigDecimal.class)))
                .thenThrow(new ArithmeticException("mock failure"));

        BaseNLogarithm logarithm = new BaseNLogarithm(3, mockLn);

        assertThrows(ArithmeticException.class, () -> logarithm.calculate(new BigDecimal("9"), PRECISION));
    }
}
