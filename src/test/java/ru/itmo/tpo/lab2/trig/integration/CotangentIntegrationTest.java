package ru.itmo.tpo.lab2.trig.integration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.itmo.tpo.lab2.trig.Cosine;
import ru.itmo.tpo.lab2.trig.Cotangent;
import ru.itmo.tpo.lab2.trig.Sine;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CotangentIntegrationTest {
    private static final BigDecimal PRECISION = new BigDecimal("0.0000001");

    @Mock
    private Sine mockSine;

    @Mock
    private Cosine mockCos;

    @Spy
    private Sine spySine = new Sine();

    @Spy
    private Cosine spyCos = new Cosine(new Sine());

    @Test
    void shouldCallSineAndCosine() {
        Cotangent cotangent = new Cotangent(spySine, spyCos);
        cotangent.calculate(new BigDecimal("-2.5"), PRECISION);
        verify(spySine, atLeastOnce()).calculate(any(BigDecimal.class), any(BigDecimal.class));
        verify(spyCos, atLeastOnce()).calculate(any(BigDecimal.class), any(BigDecimal.class));
    }

    @Test
    void shouldCalculateWithMocks() {
        BigDecimal x = new BigDecimal("-2.5");
        BigDecimal y = new BigDecimal("1.3386481");
        when(mockSine.calculate(eq(x), any(BigDecimal.class))).thenReturn(new BigDecimal("-0.5984721441039565"));
        when(mockCos.calculate(eq(x), any(BigDecimal.class))).thenReturn(new BigDecimal("-0.8011436155469337"));
        Cotangent cotangent = new Cotangent(mockSine, mockCos);
        assertEquals(y, cotangent.calculate(x, PRECISION));
    }

    @ParameterizedTest(name = "should throw when {0} throws")
    @MethodSource("throwingDependencies")
    void shouldThrowWhenDependencyThrows(String dependencyName) {
        if ("sine".equals(dependencyName)) {
            when(mockSine.calculate(any(BigDecimal.class), any(BigDecimal.class)))
                    .thenThrow(new ArithmeticException("mock failure"));
        } else if ("cosine".equals(dependencyName)) {
            when(mockCos.calculate(any(BigDecimal.class), any(BigDecimal.class)))
                    .thenThrow(new ArithmeticException("mock failure"));
        }

        Cotangent cotangent = new Cotangent(mockSine, mockCos);

        assertThrows(ArithmeticException.class, () -> cotangent.calculate(new BigDecimal("-2.5"), PRECISION));
    }

    private static Stream<Arguments> throwingDependencies() {
        return Stream.of(
                arguments("sine"),
                arguments("cosine")
        );
    }
}
