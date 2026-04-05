package ru.itmo.tpo.lab2.trig.integration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.itmo.tpo.lab2.trig.Cosine;
import ru.itmo.tpo.lab2.trig.Secant;
import ru.itmo.tpo.lab2.trig.Sine;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SecantIntegrationTest {
    private static final BigDecimal PRECISION = new BigDecimal("0.0000001");

    @Mock
    private Cosine mockCos;

    @Spy
    private Cosine spyCos = new Cosine(new Sine());

    @Test
    void shouldCallCosine() {
        Secant secant = new Secant(spyCos);
        secant.calculate(new BigDecimal("-2.5"), PRECISION);
        verify(spyCos, atLeastOnce()).calculate(any(BigDecimal.class), any(BigDecimal.class));
    }

    @Test
    void shouldCalculateWithMockCosine() {
        BigDecimal x = new BigDecimal("-2.5");
        BigDecimal y = new BigDecimal("-1.2482157");
        when(mockCos.calculate(eq(x), any(BigDecimal.class))).thenReturn(new BigDecimal("-0.8011436"));
        Secant secant = new Secant(mockCos);
        assertEquals(y, secant.calculate(x, PRECISION));
    }

    @Test
    void shouldThrowWhenCosineThrows() {
        when(mockCos.calculate(any(BigDecimal.class), any(BigDecimal.class)))
                .thenThrow(new ArithmeticException("mock failure"));

        Secant secant = new Secant(mockCos);

        assertThrows(ArithmeticException.class, () -> secant.calculate(new BigDecimal("-2.5"), PRECISION));
    }
}
