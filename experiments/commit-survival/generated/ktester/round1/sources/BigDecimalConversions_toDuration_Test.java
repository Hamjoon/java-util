package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toDuration_Test {

    /**
     * Mocked {@link Converter} – not used by the method but required by the signature.
     */
    @Mock
    private Converter mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Mockito creates the mock for us via the @Mock annotation.
        // Ensure the mock is reset before each test (good practice).
        reset(mockConverter);
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(Arguments.of("Null 'from' argument leads to NPE", null, null, NullPointerException.class), Arguments.of("Wrong type (String) leads to ClassCastException", "10", null, ClassCastException.class));
    }

    private static Stream<Arguments> overflowProvider() {
        return Stream.of(// Long.MIN_VALUE seconds + (-0.5) sec → underflow
        Arguments.of("Overflow: seconds part = Long.MIN_VALUE, nanos negative", new BigDecimal("-9223372036854775808.5"), null), // Exact Long.MIN_VALUE seconds with -1 ns → underflow
        Arguments.of("Overflow: Long.MIN_VALUE seconds with -1 ns", new BigDecimal("-9223372036854775808.000000001"), null));
    }

    /**
     * Provides a wide range of valid conversions.  The expected ISO‑8601 strings are
     * parsed with {@link Duration#parse(CharSequence)}.
     */
//     private static Stream<Arguments> validConversionProvider() {
//         // non‑null instance for the last case – use the no‑arg constructor.
//         Converter realConverter = new Converter();
//         return Stream.of(// Group: Valid conversions
//         Arguments.of("Whole number of seconds; fractional part is zero", new BigDecimal("10"), null, "PT10S"), Arguments.of("Fractional seconds less than one; 0.5 sec", new BigDecimal("0.5"), null, "PT0.5S"), Arguments.of("Mixed whole and fractional part with nine decimal places", new BigDecimal("123.456789123"), null, "PT123.456789123S"), Arguments.of("Negative value with fractional part", new BigDecimal("-2.75"), null, "PT-2.75S"), Arguments.of("Zero seconds", BigDecimal.ZERO, null, "PT0S"), Arguments.of("Maximum representable seconds (Long.MAX_VALUE) with max nanos", new BigDecimal("9223372036.854775807"), null, "PT9223372036.854775807S"), // Group: Additional valid conversions
//         Arguments.of("Fractional part >9 digits – truncation to 9 digits", new BigDecimal("1.1234567899"), null, "PT1.123456789S"), Arguments.of("Negative value >9 fractional digits – truncation", new BigDecimal("-1.9876543215"), null, "PT-1.987654321S"), Arguments.of("Exactly one nanosecond", new BigDecimal("0.000000001"), null, "PT0.000000001S"), Arguments.of("Sub‑nanosecond value – rounds to zero", new BigDecimal("0.0000000005"), null, "PT0S"), Arguments.of("Scientific notation input (1000 seconds)", new BigDecimal("1e3"), null, "PT1000S"), Arguments.of("Negative zero treated as zero", new BigDecimal("-0.0"), null, "PT0S"), Arguments.of("Non‑null Converter instance is ignored", new BigDecimal("42"), realConverter, "PT42S"));
//     }

    @Test
    void toDuration_wholeSeconds() {
        // GIVEN
        // 42 seconds, no fractional part
        BigDecimal input = BigDecimal.valueOf(42);
        // WHEN
        Duration result = BigDecimalConversions.toDuration(input, mockConverter);
        // THEN
        Duration expected = Duration.ofSeconds(42);
        assertEquals(expected, result, "Duration for whole seconds should match");
    }

    @Test
    void toDuration_fractionalSeconds() {
        // GIVEN
        // 3.141592653 seconds → 3 seconds + 141 592 653 nanoseconds
        BigDecimal input = new BigDecimal("3.141592653");
        // WHEN
        Duration result = BigDecimalConversions.toDuration(input, mockConverter);
        // THEN
        Duration expected = Duration.ofSeconds(3, 141_592_653);
        assertEquals(expected, result, "Duration with fractional seconds should be calculated correctly");
    }

    @Test
    void toDuration_negativeFractionalSeconds() {
        // GIVEN
        // -2.75 seconds → -2 seconds and -750 000 000 nanoseconds.
        // Duration normalises this to -3 seconds + 250 000 000 nanoseconds.
        BigDecimal input = new BigDecimal("-2.75");
        // WHEN
        Duration result = BigDecimalConversions.toDuration(input, mockConverter);
        // THEN
        Duration expected = Duration.ofSeconds(-2, -750_000_000);
        assertEquals(expected, result, "Negative fractional seconds must be handled correctly");
    }

    @Test
    void toDuration_zero() {
        // GIVEN
        BigDecimal input = BigDecimal.ZERO;
        // WHEN
        Duration result = BigDecimalConversions.toDuration(input, mockConverter);
        // THEN
        assertEquals(Duration.ZERO, result, "Zero should map to Duration.ZERO");
    }

    /**
     * Parameterized test that verifies correct {@link Duration} results for a wide range of
     * valid {@link BigDecimal} inputs.  The expected ISO‑8601 strings are parsed with
     * {@link Duration#parse(CharSequence)}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toDuration_validConversions(String description, Object from, Converter converter, String expectedIso) {
        // WHEN
        Duration result = BigDecimalConversions.toDuration(from, converter);
        // THEN
        Duration expected = Duration.parse(expectedIso);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidInputProvider")
    void toDuration_invalidInputs(String description, Object from, Converter converter, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> BigDecimalConversions.toDuration(from, converter), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("overflowProvider")
    void toDuration_overflowScenarios(String description, Object from, Converter converter) {
        // WHEN / THEN
        assertThrows(ArithmeticException.class, () -> BigDecimalConversions.toDuration(from, converter), description);
    }
}