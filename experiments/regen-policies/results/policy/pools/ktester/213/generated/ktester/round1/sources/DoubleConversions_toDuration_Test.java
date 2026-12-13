package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toDuration_Test {

    @Mock
    Converter // Converter is not used by toDuration, but provided for signature
    mockConverter;

    /**
     * Supplies the test data for {@link #toDuration_variousInputs(Object, Object)}.
     *
     * <p>Values that are represented as strings in the JSON (e.g. {@code "NaN"},
     * {@code "Infinity"}) are converted to the corresponding {@link Double}
     * constants.  Expected exception specifications are provided as the exception
     * class itself.</p>
     */
    private static Stream<Arguments> provideToDurationCases() {
        return Stream.of(// Positive double with fractional part
        Arguments.of(123.456, "PT123.456S"), // Negative double with fractional part
        Arguments.of(-10.75, "-PT10.75S"), // Zero
        Arguments.of(0.0, "PT0S"), // Just over a whole second – one nanosecond should be kept
        Arguments.of(1.000000001, "PT1.000000001S"), // Very large double within Long range (note: due to double precision the
        // seconds part may be one less than the literal value)
        Arguments.of(9223372036854776.0, "PT9223372036854775S"), // NaN – casting to long yields 0 for both seconds and nanos
        Arguments.of(Double.NaN, "PT0S"), // Positive infinity – overflow leads to ArithmeticException
        Arguments.of(Double.POSITIVE_INFINITY, ArithmeticException.class), // Negative infinity – overflow leads to ArithmeticException
        Arguments.of(Double.NEGATIVE_INFINITY, ArithmeticException.class), // Positive whole number
        Arguments.of(5.0, "PT5S"), // Negative whole number
        Arguments.of(-3.0, "-PT3S"), // Very small positive double (Double.MIN_VALUE)
        Arguments.of(5e-324, "PT0S"), // Very small negative double (negative Double.MIN_VALUE)
        Arguments.of(-5e-324, "PT0S"), // Positive double less than one nanosecond
        Arguments.of(1e-10, "PT0S"), // Negative double less than one nanosecond
        Arguments.of(-1e-10, "PT0S"), // Double.MAX_VALUE – overflow causes ArithmeticException
        Arguments.of(Double.MAX_VALUE, ArithmeticException.class), // Null input – NullPointerException from the cast
        Arguments.of(null, NullPointerException.class), // Non‑Double object (String)
        Arguments.of("123", ClassCastException.class), // Non‑Double numeric object (Integer)
        Arguments.of(42, ClassCastException.class), // Non‑Double numeric object (Float)
        Arguments.of(3.14f, ClassCastException.class));
    }

    @Test
    void toDuration_wholeSeconds() {
        Double input = 5.0;
        Duration expected = Duration.ofSeconds(5, 0);
        Duration actual = DoubleConversions.toDuration(input, mockConverter);
        assertEquals(expected, actual, "Duration for whole seconds should match");
    }

    @Test
    void toDuration_fractionalSeconds() {
        // 5 seconds + 750,000,000 nanoseconds
        Double input = 5.75;
        Duration expected = Duration.ofSeconds(5, 750_000_000L);
        Duration actual = DoubleConversions.toDuration(input, mockConverter);
        assertEquals(expected, actual, "Duration for fractional seconds should be calculated correctly");
    }

    @Test
    void toDuration_negativeFractionalSeconds() {
        // -2 seconds - 300,000,000 nanoseconds
        Double input = -2.3;
        // -2
        // fixed: use longValue() instead of casting Double to long
        long seconds = input.longValue();
        // -300_000_000
        long nanos = (long) ((input - seconds) * 1_000_000_000L);
        Duration expected = Duration.ofSeconds(seconds, nanos);
        Duration actual = DoubleConversions.toDuration(input, mockConverter);
        assertEquals(expected, actual, "Duration for negative fractional seconds should be calculated correctly");
    }

    @Test
    void toDuration_zero() {
        Double input = 0.0;
        Duration expected = Duration.ZERO;
        Duration actual = DoubleConversions.toDuration(input, mockConverter);
        assertEquals(expected, actual, "Zero duration should be returned for input 0.0");
    }

    @Test
    void toDuration_invalidType_throwsClassCastException() {
        String invalidInput = "not a double";
        assertThrows(ClassCastException.class, () -> DoubleConversions.toDuration(invalidInput, mockConverter), "Passing a non‑Double should result in ClassCastException");
    }

    /**
     * Parameterized test that covers all scenarios described in the JSON test
     * cases.  The first argument is the {@code from} value passed to the method.
     * The second argument is either a {@link String} representing the ISO‑8601
     * duration (e.g. {@code "PT5S"}) or a {@link Class} of the expected
     * {@link Throwable}.
     */
    @ParameterizedTest(name = "[{index}] from={0} → expected={1}")
    @MethodSource("provideToDurationCases")
    void toDuration_variousInputs(Object from, Object expected) {
        if (expected instanceof Class) {
            // Expected an exception – verify that the exact type is thrown.
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> DoubleConversions.toDuration(from, mockConverter), () -> "Expected " + exClass.getSimpleName() + " for input: " + from);
        } else {
            // Expected a concrete Duration – parse the ISO‑8601 string and compare.
            String iso = (String) expected;
            Duration expectedDuration = Duration.parse(iso);
            Duration actual = DoubleConversions.toDuration(from, mockConverter);
            assertEquals(expectedDuration, actual, () -> "Duration mismatch for input: " + from);
        }
    }
}
