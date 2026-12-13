package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toDouble_Test {

    /**
     * The mock Converter is not used by the current implementation of {@code toDouble},
     *  but it is required by the method signature.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> provideSuccessfulParsingCases() {
        return Stream.of(// Empty / null handling (treated as empty)
        Arguments.of(null, 0.0, "Null input should be considered empty and return 0.0"), Arguments.of("", 0.0, "Empty string should be treated as empty and return 0.0"), Arguments.of("   ", 0.0, "String containing only whitespace is empty -> 0.0"), // Simple numeric strings
        Arguments.of("123.45", 123.45, "Standard decimal string"), Arguments.of("-0.001", -0.001, "Negative decimal string"), Arguments.of("1.23e4", 12300.0, "Scientific notation"), Arguments.of("+42.5", 42.5, "Leading plus sign"), Arguments.of("+1e3", 1000.0, "Scientific notation with explicit plus sign"), // Edge numeric values
        Arguments.of("1e309", Double.POSITIVE_INFINITY, "Overflow beyond Double.MAX_VALUE => +Infinity"), Arguments.of("0x1.8p1", 3.0, "Hexadecimal floating‑point literal"), Arguments.of("1.7976931348623157E308", Double.MAX_VALUE, "Exact Double.MAX_VALUE"), Arguments.of("4.9E-324", Double.MIN_VALUE, "Exact Double.MIN_VALUE (smallest positive subnormal)"), // Special double literals
        Arguments.of("NaN", Double.NaN, "\"NaN\" literal"), Arguments.of("Infinity", Double.POSITIVE_INFINITY, "\"Infinity\" literal"), Arguments.of("-Infinity", Double.NEGATIVE_INFINITY, "\"-Infinity\" literal"));
    }

    private static Stream<Arguments> provideIllegalArgumentExceptionCases() {
        return Stream.of(Arguments.of("   42", "Leading whitespace is not accepted by Double.valueOf"), Arguments.of("42 ", "Trailing whitespace is not accepted by Double.valueOf"), Arguments.of("--1", "Multiple sign characters are invalid"), Arguments.of("1_000", "Underscores are not allowed in Double literals"));
    }

    private static Stream<Arguments> provideClassCastExceptionCases() {
        return Stream.of(Arguments.of(123, "Passing an Integer should cause ClassCastException"), Arguments.of(new Object(), "Passing a generic Object should cause ClassCastException"));
    }

    @Test
    void toDouble_WithNullString_ReturnsZero() {
        // given
        Object from = null;
        // when
        Double result = StringConversions.toDouble(from, mockConverter);
        // then
        assertEquals(0.0, result);
    }

    @Test
    void toDouble_WithEmptyString_ReturnsZero() {
        // given
        Object from = "";
        // when
        Double result = StringConversions.toDouble(from, mockConverter);
        // then
        assertEquals(0.0, result);
    }

    @Test
    void toDouble_WithValidNumericString_ReturnsParsedValue() {
        // given
        Object from = "123.456";
        // when
        Double result = StringConversions.toDouble(from, mockConverter);
        // then
        assertEquals(123.456, result);
    }

    @Test
    void toDouble_WithInvalidString_ThrowsIllegalArgumentException() {
        // given
        Object from = "not-a-number";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toDouble(from, mockConverter));
        assertTrue(ex.getMessage().contains("not-a-number"));
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof NumberFormatException);
    }

    /**
     * Successful parsing scenarios. The expected value is a {@link Double}
     * (including special values such as {@code NaN} and infinities).
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideSuccessfulParsingCases")
    void toDouble_ParsesSuccessfully(Object from, Double expected, String description) {
        Double result = StringConversions.toDouble(from, mockConverter);
        if (Double.isNaN(expected)) {
            assertTrue(Double.isNaN(result), description);
        } else {
            assertEquals(expected, result, description);
        }
    }

    /**
     * Scenarios that must result in an {@link IllegalArgumentException}.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideIllegalArgumentExceptionCases")
    void toDouble_ThrowsIllegalArgumentException(Object from, String description) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toDouble(from, mockConverter), description);
        // The cause should be a NumberFormatException coming from Double.valueOf
        assertNotNull(ex.getCause(), "Cause must be present");
        assertTrue(ex.getCause() instanceof NumberFormatException, "Cause should be NumberFormatException");
    }

    /**
     * Scenarios that must result in a {@link ClassCastException} because the
     * supplied {@code from} argument is not a {@link String}.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideClassCastExceptionCases")
    void toDouble_ThrowsClassCastException(Object from, String description) {
        assertThrows(ClassCastException.class, () -> StringConversions.toDouble(from, mockConverter), description);
    }
}
