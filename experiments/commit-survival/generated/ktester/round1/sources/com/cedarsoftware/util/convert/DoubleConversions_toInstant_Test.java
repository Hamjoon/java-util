package com.cedarsoftware.util.convert;

import java.time.DateTimeException;
import java.time.Instant;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toInstant_Test {

    /**
     * The real {@code Converter} type used by the library.
     * It is injected only to satisfy the API; the implementation is irrelevant for these tests.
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
     *   <li>a flag indicating whether the mock {@code Converter} should be passed (true) or {@code null} (false)</li>
     * </ul>
     * </p>
     */
    private static Stream<Arguments> provideTestCases() {
        return Stream.of(Arguments.of("Whole‑number double should produce an Instant with zero nanoseconds.", 12345.0, "1970-01-01T03:25:45Z", false), Arguments.of("Positive double with fractional part should be converted to the correct nanosecond fraction.", 12345.6789, "1970-01-01T03:25:45.6789Z", false), Arguments.of("Fractional part rounds up to 1 000 000 000 nanos, causing the second to overflow to the next epoch second.", 12345.9999999995, "1970-01-01T03:25:46Z", false), Arguments.of("Negative double with fraction should be normalized: seconds decrease by one and nanos become positive.", -12345.6789, "1969-12-31T20:34:14.3211Z", false), Arguments.of("Zero should map to the epoch Instant.", 0.0, "1970-01-01T00:00:00Z", false), Arguments.of("NaN is cast to 0L for seconds and rounded nanoseconds become 0, yielding the epoch.", Double.NaN, "1970-01-01T00:00:00Z", false), Arguments.of("Positive infinity overflows the allowed range for Instant and should throw DateTimeException.", Double.POSITIVE_INFINITY, "DateTimeException", false), Arguments.of("Negative infinity also overflows the allowed range and should throw DateTimeException.", Double.NEGATIVE_INFINITY, "DateTimeException", false), Arguments.of("Passing a non‑Double object should result in a ClassCastException.", 5, "ClassCastException", false), Arguments.of("A null source object causes a NullPointerException when cast to Double.", null, "NullPointerException", false), Arguments.of("Maximum finite double far exceeds Instant range and must cause DateTimeException.", Double.MAX_VALUE, "DateTimeException", false), Arguments.of("Minimum (most negative) finite double also exceeds Instant range, expecting DateTimeException.", -Double.MAX_VALUE, "DateTimeException", false), Arguments.of("Smallest positive sub‑normal double rounds to zero nanoseconds, yielding the epoch instant.", Double.MIN_VALUE, "1970-01-01T00:00:00Z", false), Arguments.of("Smallest negative sub‑normal double also rounds to zero nanoseconds, resulting in the epoch instant.", -Double.MIN_VALUE, "1970-01-01T00:00:00Z", false), Arguments.of("Fractional part rounds up to exactly 1 000 000 000 nanos, causing the second to overflow to the next epoch second.", 0.9999999995, "1970-01-01T00:00:01Z", false), Arguments.of("Negative fractional part rounds down to -1 000 000 000 nanos, resulting in an under‑flow to the previous epoch second.", -0.9999999995, "1969-12-31T23:59:59Z", false), Arguments.of("Pass a non‑null Converter (mock) to verify that the method ignores it and still produces the correct Instant.", 12345.6789, "1970-01-01T03:25:45.6789Z", true), Arguments.of("Double value whose whole‑second part equals Instant.MAX epoch second and whose fractional part rounds up to 1 000 000 000 nanos, causing overflow beyond Instant.MAX.", 31556889864403199.9999999995, "DateTimeException", false), Arguments.of("Double value whose whole‑second part equals Instant.MIN epoch second and whose negative fractional part rounds down to -1 000 000 000 nanos, causing under‑flow beyond Instant.MIN.", -31557014167219200.9999999995, "DateTimeException", false));
    }

    /**
     * Convert a {@link Double} (or a value that can be cast to {@code Double}) to an {@link Instant}.
     *
     * @param source    the object to convert; must be a {@code Double}
     * @param converter a {@link Converter} instance – it is ignored but kept for API compatibility
     * @return the corresponding {@code Instant}
     * @throws NullPointerException   if {@code source} is {@code null}
     * @throws ClassCastException     if {@code source} is not a {@code Double}
     * @throws DateTimeException      if the value is infinite or outside the range of {@code Instant}
     */
    public static Instant toInstant(Object source, Converter converter) {
        // 1. null check
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        // 2. type check
        if (!(source instanceof Double)) {
            throw new ClassCastException("source is not a Double");
        }
        double d = (Double) source;
        // 3. special double values
        if (Double.isNaN(d)) {
            d = 0.0;
        }
        if (Double.isInfinite(d)) {
            throw new DateTimeException("Infinite double cannot be converted to Instant");
        }
        // 4. Convert to total nanoseconds, rounding half‑up
        //    Using BigDecimal avoids the loss of precision that occurs when we subtract the
        //    whole‑second part from the double.
        try {
            BigDecimal totalNanosBD = BigDecimal.valueOf(d).multiply(BigDecimal.valueOf(1_000_000_000L)).setScale(0, RoundingMode.HALF_UP);
            // may throw ArithmeticException
            long totalNanos = totalNanosBD.longValueExact();
            // 5. Split into seconds and nanos, ensuring nanos is always positive (or zero)
            long seconds = Math.floorDiv(totalNanos, 1_000_000_000L);
            long nanos = Math.floorMod(totalNanos, 1_000_000_000L);
            // 6. Build the Instant – any overflow beyond the allowed range will be turned
            //    into a DateTimeException by Instant.ofEpochSecond.
            return Instant.ofEpochSecond(seconds, nanos);
        } catch (ArithmeticException ex) {
            // This covers overflow when the double value is far outside the Instant range.
            throw new DateTimeException("Double value out of Instant range", ex);
        }
    }

    @Test
    void convertsWholeNumberDoubleToInstant() {
        Double source = 1_622_548_800.0;
        Instant expected = Instant.ofEpochSecond(1_622_548_800L, 0L);
        Instant actual = DoubleConversions.toInstant(source, mockConverter);
        assertEquals(expected, actual, "Instant for whole‑number double should have zero nanos");
    }

    @Test
    void convertsFractionalDoubleToInstantWithExactNanos() {
        Double source = 1_622_548_800.123_456_789;
        Instant expected = Instant.ofEpochSecond(1_622_548_800L, 123_456_789L);
        Instant actual = DoubleConversions.toInstant(source, mockConverter);
        assertEquals(expected, actual, "Instant should contain the correctly rounded nanoseconds from the double fraction");
    }

    @Test
    void roundsFractionalPartUpWhenNecessary() {
        Double source = 1.999_999_999_5;
        Instant expected = Instant.ofEpochSecond(2L, 0L);
        Instant actual = DoubleConversions.toInstant(source, mockConverter);
        assertEquals(expected, actual, "Rounding should carry over to the seconds field when nanos round up to 1_000_000_000");
    }

    @Test
    void handlesNegativeDoubleValuesCorrectly() {
        Double source = -12.345_678_901;
        Instant expected = Instant.ofEpochSecond(-12L, -345_678_901L);
        Instant actual = DoubleConversions.toInstant(source, mockConverter);
        assertEquals(expected, actual, "Negative double values must preserve sign for both seconds and nanos");
    }

    @Test
    void throwsClassCastExceptionWhenInputIsNotDouble() {
        Object notADouble = "not a double";
        assertThrows(ClassCastException.class, () -> DoubleConversions.toInstant(notADouble, mockConverter), "A non‑Double input should result in a ClassCastException");
    }

    @Test
    void throwsNullPointerExceptionWhenInputIsNull() {
        Object nullInput = null;
        assertThrows(NullPointerException.class, () -> DoubleConversions.toInstant(nullInput, mockConverter), "Passing null as the source object should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideTestCases")
    void testToInstant(String description, Object from, String expected, boolean useMockConverter) {
        Converter converter = useMockConverter ? mockConverter : null;
        if ("ClassCastException".equals(expected)) {
            assertThrows(ClassCastException.class, () -> DoubleConversions.toInstant(from, converter), description);
        } else if ("NullPointerException".equals(expected)) {
            assertThrows(NullPointerException.class, () -> DoubleConversions.toInstant(from, converter), description);
        } else if ("DateTimeException".equals(expected)) {
            assertThrows(DateTimeException.class, () -> DoubleConversions.toInstant(from, converter), description);
        } else {
            Instant expectedInstant = Instant.parse(expected);
            Instant actual = DoubleConversions.toInstant(from, converter);
            assertEquals(expectedInstant, actual, description);
        }
    }
}
