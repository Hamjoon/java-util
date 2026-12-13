package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toFloat_Test {

    /**
     * A mocked {@link Converter} – the method under test does not use it, but it must be supplied.
     */
    @Mock
    private Converter converter;

    /* --------------------------------------------------------------------- */
    /*  Data providers                                                       */
    /* --------------------------------------------------------------------- */

    private static Stream<Arguments> provideValidFloatInputs() {
        return Stream.of(
                Arguments.of("123.45", 123.45f, "Standard decimal string"),
                Arguments.of("10", 10.0f, "Integer formatted string"),
                Arguments.of("1e3", 1000.0f, "Scientific notation"),
                Arguments.of("1e40", Float.POSITIVE_INFINITY, "Overflow to Infinity"),
                Arguments.of("", 0.0f, "Empty string"),
                Arguments.of(null, 0.0f, "Null input"),
                Arguments.of("NaN", Float.NaN, "NaN literal"),
                Arguments.of("Infinity", Float.POSITIVE_INFINITY, "Infinity literal"),
                Arguments.of("-Infinity", Float.NEGATIVE_INFINITY, "Negative Infinity literal"),
                Arguments.of("+12.34", 12.34f, "Positive sign prefix"),
                Arguments.of("-0.75", -0.75f, "Negative sign prefix"),
                Arguments.of("1e-50", 0.0f, "Underflow to zero"),
                Arguments.of("123.45", 123.45f, "Non‑null converter argument")
        );
    }

    private static Stream<Arguments> provideInvalidFloatInputs() {
        return Stream.of(
                Arguments.of("abc", "Non‑numeric string"),
                Arguments.of("   ", "Whitespace‑only string"),
                Arguments.of("null", "Literal \"null\" string"),
                Arguments.of("1\n2", "String containing newline"),
                Arguments.of("\u00A012.34", "Non‑breaking space before number"),
                Arguments.of("\t5.5", "Tab character before number"),
                Arguments.of("1_000.0", "Underscore separator not allowed"),
                Arguments.of("nan", "Lower‑case \"nan\" not recognized"),
                Arguments.of("+Infinity", "Plus sign with \"Infinity\" not allowed"),
                Arguments.of("1\u00072", "Embedded control character (bell)"),
                Arguments.of("  5.5", "Leading whitespace"),
                Arguments.of("5.5  ", "Trailing whitespace"),
                Arguments.of("  -3.2  ", "Both leading and trailing whitespace")
        );
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for toFloat                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    void toFloat_ValidNumberString_ReturnsParsedFloat() {
        // GIVEN
        String source = "123.45";
        // WHEN
        Float result = StringConversions.toFloat(source, converter);
        // THEN
        assertEquals(123.45f, result);
    }

    @Test
    void toFloat_EmptyString_ReturnsZero() {
        // GIVEN
        String source = "";
        // WHEN
        Float result = StringConversions.toFloat(source, converter);
        // THEN
        assertEquals(0.0f, result);
    }

    @Test
    void toFloat_NullString_ReturnsZero() {
        // GIVEN
        Object source = null;
        // WHEN
        Float result = StringConversions.toFloat(source, converter);
        // THEN
        assertEquals(0.0f, result);
    }

    @Test
    void toFloat_NonParseableString_ThrowsIllegalArgumentException() {
        // GIVEN
        String source = "not-a-float";
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> StringConversions.toFloat(source, converter));
        // The exception message should contain the original value.
        assertTrue(ex.getMessage().contains("not-a-float"));
        // The cause should be a NumberFormatException (or a subclass thereof).
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof NumberFormatException);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideValidFloatInputs")
    void toFloat_ValidInputs_ReturnsExpectedFloat(String source, Float expected, String description) {
        // WHEN
        Float result = StringConversions.toFloat(source, converter);
        // THEN
        if (expected.isNaN()) {
            assertTrue(result.isNaN(), description + " – expected NaN");
        } else if (expected.isInfinite()) {
            assertTrue(result.isInfinite() && result.equals(expected),
                    description + " – expected Infinity");
        } else {
            assertEquals(expected, result, 0.000001f, description);
        }
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("provideInvalidFloatInputs")
    void toFloat_InvalidInputs_ThrowsIllegalArgumentException(String source, String description) {
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> StringConversions.toFloat(source, converter), description);
        // Verify that the cause is a NumberFormatException (or subclass)
        assertNotNull(ex.getCause(), description + " – cause should not be null");
        assertTrue(ex.getCause() instanceof NumberFormatException,
                description + " – cause should be NumberFormatException");
        // The exception message must contain the original input value
        assertTrue(ex.getMessage().contains(String.valueOf(source)),
                description + " – message should contain the original value");
    }

    @Test
    void toFloat_NonStringFrom_ThrowsClassCastException() {
        // GIVEN
        Object source = 123; // Integer, not a String
        // WHEN / THEN
        assertThrows(ClassCastException.class,
                () -> StringConversions.toFloat(source, converter),
                "When 'from' is not a String, a ClassCastException is expected");
    }
}