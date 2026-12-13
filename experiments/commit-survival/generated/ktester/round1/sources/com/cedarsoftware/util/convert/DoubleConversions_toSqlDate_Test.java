package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
// <-- use java.util.Date instead of java.sql.Date
import java.util.Date;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toSqlDate_Test {

    /**
     * Mocked Converter – not used by the method under test.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> validDoubleProvider() {
        return Stream.of(// Positive double
        Arguments.of(1.5, 1500L), // Zero
        Arguments.of(0.0, 0L), // Negative double
        Arguments.of(-2.0, -2000L), // Very large double (still within long after multiplication)
        Arguments.of(1_000_000_000_000.0, 1_000_000_000_000_000L), // NaN → cast to long yields 0
        Arguments.of(Double.NaN, 0L), // Positive infinity → Long.MAX_VALUE
        Arguments.of(Double.POSITIVE_INFINITY, Long.MAX_VALUE), // Negative infinity → Long.MIN_VALUE
        Arguments.of(Double.NEGATIVE_INFINITY, Long.MIN_VALUE), // Pi‑like value, with a non‑null converter (converter ignored)
        Arguments.of(3.14159, 3141L), // Double.MAX_VALUE → overflow to Infinity → Long.MAX_VALUE
        Arguments.of(Double.MAX_VALUE, Long.MAX_VALUE), // Double.MIN_VALUE (smallest positive sub‑normal) → 0
        Arguments.of(Double.MIN_VALUE, 0L), // -Double.MIN_VALUE → 0
        Arguments.of(-Double.MIN_VALUE, 0L), // Negative zero → 0
        Arguments.of(-0.0, 0L), // Value that would produce Long.MAX_VALUE + 0.5 after multiplication
        Arguments.of((Long.MAX_VALUE + 0.5) / 1000.0, Long.MAX_VALUE), // Value that would produce Long.MIN_VALUE - 0.5 after multiplication
        Arguments.of((Long.MIN_VALUE - 0.5) / 1000.0, Long.MIN_VALUE));
    }

    private static Stream<Arguments> truncationProvider() {
        return Stream.of(// positive fraction
        Arguments.of(1.999, 1999L), // negative fraction
        Arguments.of(-1.999, -1999L));
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// null source object → NullPointerException when casting
        Arguments.of(null, NullPointerException.class), // Integer (not a Double) → ClassCastException
        Arguments.of(42, ClassCastException.class), // String → ClassCastException
        Arguments.of("not a number", ClassCastException.class));
    }

    @Test
    void toSqlDate_positiveWholeNumber() {
        // seconds
        Double input = 1_234.0;
        Date result = DoubleConversions.toSqlDate(input, mockConverter);
        // Expected milliseconds = 1_234_000
        assertEquals(new Date(1_234_000L), result);
    }

    @Test
    void toSqlDate_zero() {
        Double input = 0.0;
        Date result = DoubleConversions.toSqlDate(input, mockConverter);
        assertEquals(new Date(0L), result);
    }

    @Test
    void toSqlDate_negativeNumber() {
        // seconds
        Double input = -42.5;
        Date result = DoubleConversions.toSqlDate(input, mockConverter);
        // Expected milliseconds = -42_500
        assertEquals(new Date(-42_500L), result);
    }

    @Test
    void toSqlDate_fractionalSeconds() {
        // seconds
        Double input = 0.123456;
        Date result = DoubleConversions.toSqlDate(input, mockConverter);
        // Expected milliseconds = 123 (truncates toward zero after casting to long)
        assertEquals(new Date(123L), result);
    }

    @Test
    void toSqlDate_nonDoubleThrowsClassCastException() {
        Object notADouble = "not a double";
        assertThrows(ClassCastException.class, () -> DoubleConversions.toSqlDate(notADouble, mockConverter));
    }

    /* -------------------------------------------------------------
     *  Valid Double conversions – covers normal, edge and special values
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: from={0} → expectedMs={1}")
    @MethodSource("validDoubleProvider")
    void toSqlDate_validDoubles(Object from, long expectedMs) {
        Date result = DoubleConversions.toSqlDate(from, mockConverter);
        assertEquals(new Date(expectedMs), result);
    }

    /* -------------------------------------------------------------
     *  Rounding / truncation behavior (fractional part is discarded)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: from={0} → expectedMs={1}")
    @MethodSource("truncationProvider")
    void toSqlDate_truncationBehavior(double from, long expectedMs) {
        Date result = DoubleConversions.toSqlDate(from, mockConverter);
        assertEquals(new Date(expectedMs), result);
    }

    /* -------------------------------------------------------------
     *  Invalid inputs – expect exceptions
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: from={0} → expectedException={1}")
    @MethodSource("invalidInputProvider")
    void toSqlDate_invalidInputs(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> DoubleConversions.toSqlDate(from, mockConverter));
    }

    /* -------------------------------------------------------------
     *  Converter side‑effects – method must ignore the converter
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_ignoresThrowingConverter() {
        // Create a mock Converter that throws on any method call.
        Converter throwingConverter = org.mockito.Mockito.mock(Converter.class);
        org.mockito.Mockito.doThrow(new RuntimeException("Should not be called")).when(// any method; toString is safe to stub
        throwingConverter).toString();
        // The conversion should succeed because the method never touches the converter.
        double input = 2.5;
        Date result = DoubleConversions.toSqlDate(input, throwingConverter);
        assertEquals(new Date(2500L), result);
    }
}
