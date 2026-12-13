package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toLocalTime_Test {

    /**
     * The Converter is not used by the method under test, but we provide a mock to satisfy the signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * A simple dummy implementation of {@link Converter} used for the “non‑null converter” test case.
     */
//     private static class DummyConverter extends Converter {
        // No behaviour required for the tests.
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Zero and simple values
        Arguments.of(0.0, "00:00"), Arguments.of(1.5, "00:00:01.500000000"), Arguments.of(43200.0, "12:00"), Arguments.of(86_399.999_999_999, "23:59:59.999999999"), // Special double values
        Arguments.of(Double.NaN, "00:00"), // Tiny fractions
        Arguments.of(1e-9, "00:00:00.000000001"), Arguments.of(1e-12, "00:00"), // Negative zero (treated as zero)
        Arguments.of(-0.0, "00:00"), // Non‑null converter case (handled in a separate test)
        Arguments.of(3600.0, "01:00"), // Near‑maximum value with rounding
        Arguments.of(86399.999999998, "23:59:59.999999998"));
    }

    private static Stream<Arguments> invalidConversionProvider() {
        return Stream.of(// Out‑of‑range numeric values
        Arguments.of(-0.0001, IllegalArgumentException.class), Arguments.of(86_400.0, IllegalArgumentException.class), // Wrong input types
        Arguments.of("123.45", ClassCastException.class), Arguments.of(123, ClassCastException.class), Arguments.of(null, NullPointerException.class), // Infinity and overflow cases
        Arguments.of(Double.POSITIVE_INFINITY, IllegalArgumentException.class), Arguments.of(Double.NEGATIVE_INFINITY, IllegalArgumentException.class), // Non‑Double numeric wrappers
        Arguments.of(Float.valueOf(123.456f), ClassCastException.class), Arguments.of(Long.valueOf(123L), ClassCastException.class), // Very large finite doubles that overflow after multiplication
        Arguments.of(Double.MAX_VALUE, IllegalArgumentException.class), Arguments.of(-Double.MAX_VALUE, IllegalArgumentException.class));
    }

    @Test
    void toLocalTime_zeroSeconds_returnsMidnight() {
        // given
        Double from = 0.0;
        // when
        LocalTime result = DoubleConversions.toLocalTime(from, mockConverter);
        // then
        assertEquals(LocalTime.MIDNIGHT, result);
    }

    @Test
    void toLocalTime_fractionalSeconds_returnsCorrectTime() {
        // given: 1.5 seconds = 1 second + 500,000,000 nanoseconds
        Double from = 1.5;
        // when
        LocalTime result = DoubleConversions.toLocalTime(from, mockConverter);
        // then
        LocalTime expected = LocalTime.of(0, 0, 1, 500_000_000);
        assertEquals(expected, result);
    }

    @Test
    void toLocalTime_maximumValidValue_returnsLastNanosecondOfDay() {
        // given: the largest value that LocalTime.ofNanoOfDay accepts (just under 24h)
        // 86 399.999 999 999 seconds
        Double from = 86_399.999_999_999;
        // when
        LocalTime result = DoubleConversions.toLocalTime(from, mockConverter);
        // then
        // 24h = 86_400 seconds, so we subtract 1 nanosecond.
        LocalTime expected = LocalTime.ofNanoOfDay(86_400L * 1_000_000_000L - 1);
        assertEquals(expected, result);
    }

    @Test
    void toLocalTime_negativeValue_throwsIllegalArgumentException() {
        // given
        Double from = -0.1;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toLocalTime(from, mockConverter));
        assertTrue(ex.getMessage().contains("Input value [-0.1] for conversion to LocalTime"));
    }

    @Test
    void toLocalTime_valueExceedingDay_throwsIllegalArgumentException() {
        // given: exactly 86 400 seconds (24 hours) – outside the allowed range
        Double from = 86_400.0;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toLocalTime(from, mockConverter));
        assertTrue(ex.getMessage().contains("Input value [86400.0] for conversion to LocalTime"));
    }

    /**
     * Valid conversion cases – the method should return the expected {@link LocalTime}.
     */
    @ParameterizedTest(name = "[{index}] from={0} → expected={1}")
    @MethodSource("validConversionProvider")
    void toLocalTime_validConversions(Object from, String expectedTimeString) {
        // The converter is ignored; we can reuse the mock.
        LocalTime result = DoubleConversions.toLocalTime(from, mockConverter);
        LocalTime expected = LocalTime.parse(expectedTimeString);
        assertEquals(expected, result, () -> "Conversion of " + from + " did not produce the expected time.");
    }

    /**
     * Invalid conversion cases – the method should throw the expected exception type.
     */
    @ParameterizedTest(name = "[{index}] from={0} → throws {1}")
    @MethodSource("invalidConversionProvider")
    void toLocalTime_invalidConversions(Object from, Class<? extends Throwable> expectedException) {
        // When the converter is null we still need to pass something; null is acceptable for the signature.
        assertThrows(expectedException, () -> DoubleConversions.toLocalTime(from, mockConverter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }

    /**
     * The same conversion logic when a non‑null {@link Converter} instance is supplied.
     * The converter is ignored by the implementation, so the result must be identical.
     */
    @Test
    void toLocalTime_nonNullConverter_isIgnored() {
        // exactly one hour
        Double from = 3600.0;
        // Use the same mock instance; it is non‑null and satisfies the signature.
        Converter nonNullConverter = mockConverter;
        LocalTime result = DoubleConversions.toLocalTime(from, nonNullConverter);
        LocalTime expected = LocalTime.of(1, 0);
        assertEquals(expected, result);
    }
}