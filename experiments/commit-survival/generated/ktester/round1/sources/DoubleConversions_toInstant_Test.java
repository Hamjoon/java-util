package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.time.DateTimeException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toInstant_Test {

    /**
     * The Converter is not used by {@code DoubleConversions.toInstant}, but the method signature requires it.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Supplies all test cases defined in the JSON document.
     *
     * <p>Each {@link Arguments} consists of:
     * <ul>
     *   <li>a human‑readable description (used as the test name)</li>
     *   <li>the {@code from} argument (Object – may be Double, Integer, String, null, etc.)</li>
     *   <li>the expected result – either an ISO‑8601 instant string or the name of an exception</li>
     *   <li>a flag indicating whether the mock {@code Converter} should be passed (true) or null (false)</li>
     * </ul>
     * </p>
     */
    private static Stream<Arguments> provideTestCases() {
        return Stream.of(// ----- Normal conversions -------------------------------------------------
        Arguments.of("Whole‑number double should produce an Instant with zero nanoseconds.", 12345.0, "1970-01-01T03:25:45Z", false), Arguments.of("Positive double with fractional part should be converted to the correct nanosecond fraction.", 12345.6789, "1970-01-01T03:25:45.6789Z", false), // ----- Rounding edge cases -------------------------------------------------
        Arguments.of("Fractional part rounds up to 1 000 000 000 nanos, causing the second to overflow to the next epoch second.", 12345.9999999995, "1970-01-01T03:25:46Z", false), // ----- Negative values ----------------------------------------------------
        Arguments.of("Negative double with fraction should be normalized: seconds decrease by one and nanos become positive.", -12345.6789, "1969-12-31T20:34:14.3211Z", false), // ----- Special double values ---------------------------------------------
        Arguments.of("Zero should map to the epoch Instant.", 0.0, "1970-01-01T00:00:00Z", false), Arguments.of("NaN is cast to 0L for seconds and rounded nanoseconds become 0, yielding the epoch.", Double.NaN, "1970-01-01T00:00:00Z", false), Arguments.of("Positive infinity overflows the allowed range for Instant and should throw DateTimeException.", Double.POSITIVE_INFINITY, "DateTimeException", false), Arguments.of("Negative infinity also overflows the allowed range and should throw DateTimeException.", Double.NEGATIVE_INFINITY, "DateTimeException", false), // ----- Invalid inputs -----------------------------------------------------
        Arguments.of("Passing a non‑Double object should result in a ClassCastException.", // Integer, not Double
        5, "ClassCastException", false), Arguments.of("A null source object causes a NullPointerException when cast to Double.", null, "NullPointerException", false), // ----- Boundary seconds ----------------------------------------------------
        Arguments.of("Maximum finite double far exceeds Instant range and must cause DateTimeException.", Double.MAX_VALUE, "DateTimeException", false), Arguments.of("Minimum (most negative) finite double also exceeds Instant range, expecting DateTimeException.", -Double.MAX_VALUE, "DateTimeException", false), Arguments.of("Smallest positive sub‑normal double rounds to zero nanoseconds, yielding the epoch instant.", Double.MIN_VALUE, "1970-01-01T00:00:00Z", false), Arguments.of("Smallest negative sub‑normal double also rounds to zero nanoseconds, resulting in the epoch instant.", -Double.MIN_VALUE, "1970-01-01T00:00:00Z", false), // ----- Sub‑second rounding overflow ---------------------------------------
        Arguments.of("Fractional part rounds up to exactly 1 000 000 000 nanos, causing the second to overflow to the next epoch second.", 0.9999999995, "1970-01-01T00:00:01Z", false), Arguments.of("Negative fractional part rounds down to -1 000 000 000 nanos, resulting in an under‑flow to the previous epoch second.", -0.9999999995, "1969-12-31T23:59:59Z", false), // ----- Negative fraction with negative nanos --------------------------------
        Arguments.of("Negative double where the fractional part yields a negative nanosecond adjustment; Instant should normalize to previous second with positive nanos.", -12345.6, "1969-12-31T20:34:14.4Z", false), // ----- Converter side‑effects ------------------------------------------------
        Arguments.of("Pass a non‑null Converter (mock) to verify that the method ignores it and still produces the correct Instant.", 12345.6789, "1970-01-01T03:25:45.6789Z", true), // ----- Rounding overflow beyond Instant limits -----------------------------
        Arguments.of("Double value whose whole‑second part equals Instant.MAX epoch second and whose fractional part rounds up to 1 000 000 000 nanos, causing overflow beyond Instant.MAX.", 31556889864403199.9999999995, "DateTimeException", false), Arguments.of("Double value whose whole‑second part equals Instant.MIN epoch second and whose negative fractional part rounds down to -1 000 000 000 nanos, causing under‑flow beyond Instant.MIN.", -31557014167219200.9999999995, "DateTimeException", false));
    }

    @Test
    void convertsWholeNumberDoubleToInstant() {
        // given
        // exact epoch seconds (2021‑06‑01T12:00:00Z)
        Double source = 1_622_548_800.0;
        Instant expected = Instant.ofEpochSecond(1_622_548_800L, 0L);
        // when
        Instant actual = DoubleConversions.toInstant(source, mockConverter);
        // then
        assertEquals(expected, actual, "Instant for whole‑number double should have zero nanos");
    }

    @Test
    void convertsFractionalDoubleToInstantWithExactNanos() {
        // given
        // fractional part yields 123 456 789 nanos
        Double source = 1_622_548_800.123_456_789;
        Instant expected = Instant.ofEpochSecond(1_622_548_800L, 123_456_789L);
        // when
        Instant actual = DoubleConversions.toInstant(source, mockConverter);
        // then
        assertEquals(expected, actual, "Instant should contain the correctly rounded nanoseconds from the double fraction");
    }

    @Test
    void roundsFractionalPartUpWhenNecessary() {
        // given: fractional part .9999999995 → 999 999 999.5 nanos → rounds to 1 000 000 000
        Double source = 1.999_999_999_5;
        // Expected: seconds increase by 1, nanos become 0
        Instant expected = Instant.ofEpochSecond(2L, 0L);
        // when
        Instant actual = DoubleConversions.toInstant(source, mockConverter);
        // then
        assertEquals(expected, actual, "Rounding should carry over to the seconds field when nanos round up to 1_000_000_000");
    }

    @Test
    void handlesNegativeDoubleValuesCorrectly() {
        // given
        // seconds = -12, fraction = -0.345678901
        Double source = -12.345_678_901;
        // The fractional part is treated as (d - seconds) = (-12.345678901) - (-12) = -0.345678901
        // Multiplying by 1_000_000_000 gives -345_678_901 → rounding yields -345_678_901
        Instant expected = Instant.ofEpochSecond(-12L, -345_678_901L);
        // when
        Instant actual = DoubleConversions.toInstant(source, mockConverter);
        // then
        assertEquals(expected, actual, "Negative double values must preserve sign for both seconds and nanos");
    }

    @Test
    void throwsClassCastExceptionWhenInputIsNotDouble() {
        // given
        Object notADouble = "not a double";
        // when / then
        assertThrows(ClassCastException.class, () -> DoubleConversions.toInstant(notADouble, mockConverter), "A non‑Double input should result in a ClassCastException");
    }

    @Test
    void throwsNullPointerExceptionWhenInputIsNull() {
        // given
        Object nullInput = null;
        // when / then
        assertThrows(NullPointerException.class, () -> DoubleConversions.toInstant(nullInput, mockConverter), "Passing null as the source object should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideTestCases")
    void testToInstant(String description, Object from, String expected, boolean useMockConverter) {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        Converter converter = useMockConverter ? mockConverter : null;
        // -----------------------------------------------------------------
        // Act / Assert
        // -----------------------------------------------------------------
        if ("ClassCastException".equals(expected)) {
            assertThrows(ClassCastException.class, () -> DoubleConversions.toInstant(from, converter), description);
        } else if ("NullPointerException".equals(expected)) {
            assertThrows(NullPointerException.class, () -> DoubleConversions.toInstant(from, converter), description);
        } else if ("DateTimeException".equals(expected)) {
            assertThrows(DateTimeException.class, () -> DoubleConversions.toInstant(from, converter), description);
        } else {
            // Expected a normal Instant value
            Instant expectedInstant = Instant.parse(expected);
            Instant actual = DoubleConversions.toInstant(from, converter);
            assertEquals(expectedInstant, actual, description);
        }
    }
}
