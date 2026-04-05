package ru.itmo.tpo.lab2.function.integration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.itmo.tpo.lab2.EquationSystem;
import ru.itmo.tpo.lab2.log.BaseNLogarithm;
import ru.itmo.tpo.lab2.log.NaturalLogarithm;
import ru.itmo.tpo.lab2.trig.*;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class EquationSystemIntegrationTest {
    private static final BigDecimal PRECISION = new BigDecimal("0.0000001");

    @Spy
    private Sine spySine = new Sine();

    @Spy
    private Secant spySec = new Secant(new Cosine(new Sine()));

    @Spy
    private Cosecant spyCsc = new Cosecant(new Sine());

    @Spy
    private Cotangent spyCot = new Cotangent(new Sine(), new Cosine(new Sine()));

    @Spy
    private NaturalLogarithm spyLn = new NaturalLogarithm();

    @Spy
    private BaseNLogarithm spyLog2 = new BaseNLogarithm(2, new NaturalLogarithm());

    @Spy
    private BaseNLogarithm spyLog3 = new BaseNLogarithm(3, new NaturalLogarithm());

    @Mock
    private Sine mockSine;

    @Mock
    private Secant mockSec;

    @Mock
    private Cosecant mockCsc;

    @Mock
    private Cotangent mockCot;

    @Mock
    private NaturalLogarithm mockLn;

    @Mock
    private BaseNLogarithm mockLog2;

    @Mock
    private BaseNLogarithm mockLog3;

    @Test
    void shouldCallAllTrigFunctionsForNegativeBranch() {
        EquationSystem system = new EquationSystem(spySine, spySec, spyCsc, spyCot, spyLn, spyLog2, spyLog3);
        system.calculate(new BigDecimal("-2.5"), new BigDecimal("0.0001"));

        verify(spySine, atLeastOnce()).calculate(any(BigDecimal.class), any(BigDecimal.class));
        verify(spySec, atLeastOnce()).calculate(any(BigDecimal.class), any(BigDecimal.class));
        verify(spyCsc, atLeastOnce()).calculate(any(BigDecimal.class), any(BigDecimal.class));
        verify(spyCot, atLeastOnce()).calculate(any(BigDecimal.class), any(BigDecimal.class));
        verifyNoInteractions(spyLn);
        verifyNoInteractions(spyLog2);
        verifyNoInteractions(spyLog3);
    }

    @Test
    void shouldCallAllLogFunctionsForPositiveBranch() {
        EquationSystem system = new EquationSystem(spySine, spySec, spyCsc, spyCot, spyLn, spyLog2, spyLog3);
        system.calculate(new BigDecimal("4"), new BigDecimal("0.0001"));

        verify(spyLn, atLeastOnce()).calculate(any(BigDecimal.class), any(BigDecimal.class));
        verify(spyLog2, atLeastOnce()).calculate(any(BigDecimal.class), any(BigDecimal.class));
        verify(spyLog3, atLeastOnce()).calculate(any(BigDecimal.class), any(BigDecimal.class));
        verifyNoInteractions(spySine);
        verifyNoInteractions(spySec);
        verifyNoInteractions(spyCsc);
        verifyNoInteractions(spyCot);
    }

    @Test
    void shouldCalculateWithMockFunctionsForNegativeBranch() {
        BigDecimal x = new BigDecimal("-2.5");
        BigDecimal y = new BigDecimal("82.3263430");
        when(mockSine.calculate(eq(x), any(BigDecimal.class))).thenReturn(new BigDecimal("-0.5984721441039565"));
        when(mockSec.calculate(eq(x), any(BigDecimal.class))).thenReturn(new BigDecimal("-1.2482157"));
        when(mockCsc.calculate(eq(x), any(BigDecimal.class))).thenReturn(new BigDecimal("-1.6709215"));
        when(mockCot.calculate(eq(x), any(BigDecimal.class))).thenReturn(new BigDecimal("1.3386481"));

        EquationSystem system = new EquationSystem(mockSine, mockSec, mockCsc, mockCot, mockLn, mockLog2, mockLog3);
        BigDecimal actual = system.calculate(x, PRECISION);
        assertTrue(actual.subtract(y).abs().compareTo(new BigDecimal("0.0000010")) <= 0);
    }

    @Test
    void shouldCalculateWithMockFunctionsForPositiveBranch() {
        BigDecimal x = new BigDecimal("4");
        BigDecimal y = new BigDecimal("9.8360703");
        when(mockLn.calculate(eq(x), any(BigDecimal.class))).thenReturn(new BigDecimal("1.3862944"));
        when(mockLog2.calculate(eq(x), any(BigDecimal.class))).thenReturn(new BigDecimal("2.0000000"));
        when(mockLog3.calculate(eq(x), any(BigDecimal.class))).thenReturn(new BigDecimal("1.2618595"));

        EquationSystem system = new EquationSystem(mockSine, mockSec, mockCsc, mockCot, mockLn, mockLog2, mockLog3);
        BigDecimal actual = system.calculate(x, PRECISION);
        assertTrue(actual.subtract(y).abs().compareTo(new BigDecimal("0.0000010")) <= 0);
    }

    @ParameterizedTest(name = "negative branch should wrap exception from {0}")
    @MethodSource("negativeBranchThrowingDependencies")
    void shouldThrowWrappedExceptionForNegativeBranchWhenDependencyThrows(String dependencyName) {
        BigDecimal x = new BigDecimal("-2.5");
        mockNegativeBranchDependency(x, dependencyName);

        EquationSystem system = new EquationSystem(mockSine, mockSec, mockCsc, mockCot, mockLn, mockLog2, mockLog3);

        ArithmeticException exception = assertThrows(ArithmeticException.class, () -> system.calculate(x, PRECISION));
        assertEquals("У функции нет значения при x = -2.5", exception.getMessage());
    }

    @ParameterizedTest(name = "positive branch should wrap exception from {0}")
    @MethodSource("positiveBranchThrowingDependencies")
    void shouldThrowWrappedExceptionForPositiveBranchWhenDependencyThrows(String dependencyName) {
        BigDecimal x = new BigDecimal("4");
        mockPositiveBranchDependency(x, dependencyName);

        EquationSystem system = new EquationSystem(mockSine, mockSec, mockCsc, mockCot, mockLn, mockLog2, mockLog3);

        ArithmeticException exception = assertThrows(ArithmeticException.class, () -> system.calculate(x, PRECISION));
        assertEquals("У функции нет значения при x = 4", exception.getMessage());
    }

    private void mockNegativeBranchDependency(BigDecimal x, String dependencyName) {
        if ("sine".equals(dependencyName)) {
            when(mockSine.calculate(eq(x), any(BigDecimal.class)))
                    .thenThrow(new ArithmeticException("mock failure"));
            return;
        }
        if ("secant".equals(dependencyName)) {
            when(mockSec.calculate(eq(x), any(BigDecimal.class)))
                    .thenThrow(new ArithmeticException("mock failure"));
            return;
        }
        if ("cosecant".equals(dependencyName)) {
            when(mockCsc.calculate(eq(x), any(BigDecimal.class)))
                    .thenThrow(new ArithmeticException("mock failure"));
            return;
        }
        if ("cotangent".equals(dependencyName)) {
            when(mockCot.calculate(eq(x), any(BigDecimal.class)))
                    .thenThrow(new ArithmeticException("mock failure"));
        }
    }

    private void mockPositiveBranchDependency(BigDecimal x, String dependencyName) {
        if ("natural logarithm".equals(dependencyName)) {
            when(mockLn.calculate(eq(x), any(BigDecimal.class)))
                    .thenThrow(new ArithmeticException("mock failure"));
            return;
        }
        if ("log2".equals(dependencyName)) {
            when(mockLog2.calculate(eq(x), any(BigDecimal.class)))
                    .thenThrow(new ArithmeticException("mock failure"));
            return;
        }
        if ("log3".equals(dependencyName)) {
            when(mockLog3.calculate(eq(x), any(BigDecimal.class)))
                    .thenThrow(new ArithmeticException("mock failure"));
        }
    }

    private static Stream<Arguments> negativeBranchThrowingDependencies() {
        return Stream.of(
                arguments("sine"),
                arguments("secant"),
                arguments("cosecant"),
                arguments("cotangent")
        );
    }

    private static Stream<Arguments> positiveBranchThrowingDependencies() {
        return Stream.of(
                arguments("natural logarithm"),
                arguments("log2"),
                arguments("log3")
        );
    }
}
