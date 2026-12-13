package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toDate_Test {

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    /**
     * Minimal stub of {@link Converter} that throws on any method call.
     * The real {@code Converter} class may define conversion methods; we
     * override them to throw {@link UnsupportedOperationException}.
     */
//     private static class ThrowingConverter extends Converter {

        @Override
        public <T> T convert(Object from, Class<T> to) {
            throw new UnsupportedOperationException("Converter not supported");
        }

        @Override
        public String toString() {
            // toString is not part of the Converter API but may be called by debug tools.
            return "ThrowingConverter";
        }
    }

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// 0.0 → 0
        Arguments.of(0.0, 0L), // 1.5 → 1500
        Arguments.of(1.5, 1500L), // -2.3 → -2300
        Arguments.of(-2.3, -2300L), // 123456789.987 → 123456789987 (truncation after multiplication)
        Arguments.of(123456789.987, 123456789987L), // value larger than Long.MAX_VALUE – casting clamps to Long.MAX_VALUE
        Arguments.of(9.22e15, Long.MAX_VALUE));
    }

    private static Stream<Arguments> invalidInputsProvider() {
        return Stream.of(// null 'from' leads to NullPointerException when unboxing to Double
        Arguments.of(null, NullPointerException.class), // Integer instead of Double → ClassCastException
        Arguments.of(42, ClassCastException.class), // String that cannot be cast to Double → ClassCastException
        Arguments.of("not a number", ClassCastException.class));
    }

    private static Stream<Arguments> boundaryValuesProvider() {
        return Stream.of(Arguments.of(1.9999, 1999L), Arguments.of(-1.9999, -1999L), // picosecond → 0 ms
        Arguments.of(0.0, 0L), // negative picosecond → 0 ms
        Arguments.of(-0.0, 0L), Arguments.of(1e-12, 0L), Arguments.of(-1e-12, 0L));
    }

    private static Stream<Arguments> specialFloatingValuesProvider() {
        return Stream.of(// NaN → (long)NaN == 0
        Arguments.of(Double.NaN, 0L), // POSITIVE_INFINITY → Long.MAX_VALUE
        Arguments.of(Double.POSITIVE_INFINITY, Long.MAX_VALUE), // NEGATIVE_INFINITY → Long.MIN_VALUE
        Arguments.of(Double.NEGATIVE_INFINITY, Long.MIN_VALUE), // Double.MAX_VALUE * 1000 overflows → Long.MAX_VALUE
        Arguments.of(Double.MAX_VALUE, Long.MAX_VALUE), // Double.MIN_VALUE (smallest positive sub‑normal) → 0
        Arguments.of(Double.MIN_VALUE, 0L), // -Double.MIN_VALUE → 0
        Arguments.of(-Double.MIN_VALUE, 0L));
    }

    @Test
    void toDate_positiveWholeNumber() {
        // corresponds to 2021‑06‑01T12:00:00Z in epoch seconds
        double input = 1622548800.0;
        Date result = DoubleConversions.toDate(input, mockConverter);
        assertNotNull(result);
        assertEquals((long) (input * 1000), result.getTime(), "Date milliseconds should equal input seconds multiplied by 1000");
    }

    @Test
    void toDate_zero() {
        double input = 0.0;
        Date result = DoubleConversions.toDate(input, mockConverter);
        assertNotNull(result);
        assertEquals(0L, result.getTime(), "Zero seconds should produce a Date with epoch time 0");
    }

    @Test
    void toDate_negativeValue() {
        double input = -12345.678;
        Date result = DoubleConversions.toDate(input, mockConverter);
        assertNotNull(result);
        assertEquals((long) (input * 1000), result.getTime(), "Negative seconds should be correctly converted to a Date");
    }

    @Test
    void toDate_fractionalSeconds() {
        // 1.2345 seconds -> 1234 ms (fraction truncated by cast to long)
        double input = 1.2345;
        Date result = DoubleConversions.toDate(input, mockConverter);
        assertNotNull(result);
        assertEquals((long) (input * 1000), result.getTime(), "Fractional seconds should be converted, with millisecond precision");
    }

    @Test
    void toDate_nonDoubleThrowsClassCastException() {
        Object notADouble = "123.45";
        assertThrows(ClassCastException.class, () -> DoubleConversions.toDate(notADouble, mockConverter), "Passing a non‑Double object should result in ClassCastException");
    }

    /* ------------------------------------------------------------
     *  Valid conversions – typical values
     * ------------------------------------------------------------ */
    @ParameterizedTest(name = "[{index}] from={0} → epochMillis={1}")
    @MethodSource("validConversionsProvider")
    void toDate_validConversions(Object from, long expectedEpochMillis) {
        Date result = DoubleConversions.toDate(from, mockConverter);
        assertNotNull(result, "Resulting Date must not be null");
        assertEquals(expectedEpochMillis, result.getTime(), "Date milliseconds should match expected value");
    }

    /* ------------------------------------------------------------
     *  Invalid inputs – error handling
     * ------------------------------------------------------------ */
    @ParameterizedTest(name = "[{index}] from={0} expects {1}")
    @MethodSource("invalidInputsProvider")
    void toDate_invalidInputs(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> DoubleConversions.toDate(from, mockConverter), "Expected exception for input: " + from);
    }

    /* ------------------------------------------------------------
     *  Converter argument handling (unused)
     * ------------------------------------------------------------ */
    @Test
    void toDate_converterIsIgnored() {
        double input = 2.0;
        // Use the mock (already injected) – we only verify that no interaction occurs
        Date result = DoubleConversions.toDate(input, mockConverter);
        assertNotNull(result);
        assertEquals(2000L, result.getTime());
        // No explicit verification needed because the method does not call any Converter API.
    }

    /* ------------------------------------------------------------
     *  Boundary values – extreme doubles
     * ------------------------------------------------------------ */
    @ParameterizedTest(name = "[{index}] from={0} → epochMillis={1}")
    @MethodSource("boundaryValuesProvider")
    void toDate_boundaryValues(Object from, long expectedEpochMillis) {
        Date result = DoubleConversions.toDate(from, mockConverter);
        assertNotNull(result);
        assertEquals(expectedEpochMillis, result.getTime(), "Boundary conversion should truncate toward zero");
    }

    /* ------------------------------------------------------------
     *  Special floating values
     * ------------------------------------------------------------ */
    @ParameterizedTest(name = "[{index}] from={0} → epochMillis={1}")
    @MethodSource("specialFloatingValuesProvider")
    void toDate_specialFloatingValues(Object from, long expectedEpochMillis) {
        Date result = DoubleConversions.toDate(from, mockConverter);
        assertNotNull(result);
        assertEquals(expectedEpochMillis, result.getTime(), "Special floating‑point conversion should follow Java casting rules");
    }

    /* ------------------------------------------------------------
     *  Converter argument – unused but must not be invoked
     * ------------------------------------------------------------ */
    @Test
    void toDate_converterThrowsIfUsed() {
        double input = 3.1415;
        // Create a mock Converter that throws on any method call.
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new UnsupportedOperationException("Converter not supported");
        });
        // The method should ignore the converter, therefore no exception is thrown.
        Date result = DoubleConversions.toDate(input, throwingConverter);
        assertNotNull(result);
        assertEquals((long) (input * 1000), result.getTime(), "Result should be correct even when a throwing Converter is supplied");
    }
}