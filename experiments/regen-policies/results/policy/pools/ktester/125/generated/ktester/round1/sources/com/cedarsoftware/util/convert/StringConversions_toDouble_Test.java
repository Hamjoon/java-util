package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.function.Predicate;

@ExtendWith(MockitoExtension.class)
class StringConversions_toDouble_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter constructor requires a ConverterOptions instance.
        // Using a default (empty) options object is sufficient for these tests.
//         converter = new Converter(new ConverterOptions());
    }

    /**
     * Provides successful conversion cases.
     *
     * Each argument consists of:
     * <ul>
     *   <li>the {@code from} object (always a {@link String})</li>
     *   <li>the expected {@link Double} result (may be {@code null} for special literals)</li>
     *   <li>a {@link java.util.function.Predicate} to verify the result (used for NaN/Infinity checks)</li>
     * </ul>
     */
    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// empty string and whitespace‑only strings are treated as empty → 0.0
        Arguments.of("", 0.0, (Predicate<Double>) d -> d.equals(0.0)), Arguments.of("   ", 0.0, (Predicate<Double>) d -> d.equals(0.0)), // normal numbers
        Arguments.of("123.45", 123.45, (Predicate<Double>) d -> d.equals(123.45)), Arguments.of("-0.001", -0.001, (Predicate<Double>) d -> d.equals(-0.001)), Arguments.of("+5.0", 5.0, (Predicate<Double>) d -> d.equals(5.0)), Arguments.of("00012.34", 12.34, (Predicate<Double>) d -> d.equals(12.34)), // scientific notation
        Arguments.of("1e6", 1_000_000.0, (Predicate<Double>) d -> d.equals(1_000_000.0)), Arguments.of("+1e3", 1_000.0, (Predicate<Double>) d -> d.equals(1_000.0)), // max double and overflow
        Arguments.of("1.7976931348623157E308", Double.MAX_VALUE, (Predicate<Double>) d -> d.equals(Double.MAX_VALUE)), Arguments.of("1.7976931348623157E309", Double.POSITIVE_INFINITY, (Predicate<Double>) d -> Double.isInfinite(d)), // special literals
        Arguments.of("NaN", Double.NaN, (Predicate<Double>) d -> Double.isNaN(d)), Arguments.of("-Infinity", Double.NEGATIVE_INFINITY, (Predicate<Double>) d -> d.equals(Double.NEGATIVE_INFINITY)));
    }

    /**
     * Provides cases that must result in an {@link IllegalArgumentException}
     * (wrapping the original {@link NumberFormatException} from {@link Double#valueOf(String)}).
     */
    private static Stream<Arguments> illegalArgumentProvider() {
        return Stream.of(// whitespace around a valid number – Double.valueOf does not accept it
        Arguments.of("   42   "), // comma as decimal separator
        Arguments.of("1,234"), // underscores are not allowed
        Arguments.of("1_000.0"), // malformed number with multiple decimal points
        Arguments.of("1..2"), // plus sign without digits
        Arguments.of(" + "), // any other non‑numeric garbage
        Arguments.of("notANumber"));
    }

    /**
     * Provides inputs that are not {@link String} instances, which should cause a
     * {@link ClassCastException} at the cast site.
     */
    private static Stream<Arguments> classCastProvider() {
        return Stream.of(// Integer
        Arguments.of(123), // StringBuilder
        Arguments.of(new StringBuilder("123.45")), // Boolean
        Arguments.of(true));
    }

    @Test
    void toDouble_nullInput_returnsZero() {
        // given
        Object input = null;
        // when
        Double result = StringConversions.toDouble(input, converter);
        // then
        assertEquals(0.0, result);
    }

    @Test
    void toDouble_emptyString_returnsZero() {
        // given
        Object input = "";
        // when
        Double result = StringConversions.toDouble(input, converter);
        // then
        assertEquals(0.0, result);
    }

    @Test
    void toDouble_validNumericString_returnsParsedDouble() {
        // given
        Object input = "123.456";
        // when
        Double result = StringConversions.toDouble(input, converter);
        // then
        assertEquals(123.456, result);
    }

    @Test
    void toDouble_invalidNumericString_throwsIllegalArgumentException() {
        // given
        Object input = "not-a-number";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toDouble(input, converter));
        assertTrue(ex.getMessage().contains("Value 'not-a-number' not parseable as a double value"));
        assertNotNull(ex.getCause());
    }

    @ParameterizedTest(name = "[{index}] toDouble(''{0}'') → {1}")
    @MethodSource("successfulConversionProvider")
    void toDouble_successfulConversions(Object from, Double expectedValue, java.util.function.Predicate<Double> verifier) {
        // when
        Double result = StringConversions.toDouble(from, converter);
        // then
        assertNotNull(result, "Result should never be null");
        assertTrue(verifier.test(result), () -> "Result " + result + " does not satisfy expected condition for input '" + from + "'");
    }

    @ParameterizedTest(name = "[{index}] toDouble(''{0}'') throws IllegalArgumentException")
    @MethodSource("illegalArgumentProvider")
    void toDouble_illegalArgumentExceptions(String from) {
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toDouble(from, converter));
        // Verify the message contains the original input for easier debugging
        assertTrue(ex.getMessage().contains("Value '" + from + "' not parseable as a double value"));
        assertNotNull(ex.getCause(), "Cause should be the original NumberFormatException");
    }

    @ParameterizedTest(name = "[{index}] toDouble(non‑String {0}) throws ClassCastException")
    @MethodSource("classCastProvider")
    void toDouble_nonStringInputsThrowClassCastException(Object from) {
        // when / then
        assertThrows(ClassCastException.class, () -> StringConversions.toDouble(from, converter));
    }
}