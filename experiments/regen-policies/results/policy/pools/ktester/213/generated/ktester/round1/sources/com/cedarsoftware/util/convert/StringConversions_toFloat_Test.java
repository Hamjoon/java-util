package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Map;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toFloat_Test {

    /**
     * A mock {@link Converter} – the method does not interact with it.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> successfulFloatProvider() {
        return Stream.of(// Empty / null handling
        Arguments.of("", 0.0f), Arguments.of(null, 0.0f), // Regular numbers
        Arguments.of("123.45", 123.45f), Arguments.of("42", 42.0f), Arguments.of("-7.89e2", -789.0f), Arguments.of("+5.5", 5.5f), // Special literals
        Arguments.of("NaN", Float.NaN), Arguments.of("Infinity", Float.POSITIVE_INFINITY), Arguments.of("-Infinity", Float.NEGATIVE_INFINITY), // Overflow / underflow (Float.valueOf yields infinities)
        Arguments.of("1e39", Float.POSITIVE_INFINITY), Arguments.of("-1e39", Float.NEGATIVE_INFINITY), // Exact Float.MAX_VALUE
        Arguments.of("3.4028235e38", Float.MAX_VALUE));
    }

    private static Stream<Arguments> illegalArgumentProvider() {
        return Stream.of(// Non‑numeric strings
        Arguments.of("abc123"), Arguments.of("1.2.3"), // Whitespace edge cases (StringUtilities.isEmpty does NOT treat them as empty)
        Arguments.of("   "), Arguments.of(" 123.0 "));
    }

    private static Stream<Arguments> classCastProvider() {
        return Stream.of(Arguments.of(123, "Integer"), Arguments.of(Boolean.TRUE, "Boolean"), Arguments.of(Map.of("some", "object"), "Map"), Arguments.of(new StringBuilder("123.45"), "StringBuilder"));
    }

    @Test
    void toFloat_ValidNumberString_ReturnsParsedFloat() {
        // given
        String source = "123.45";
        // when
        Float result = StringConversions.toFloat(source, mockConverter);
        // then
        assertNotNull(result, "Result should not be null for a valid number string");
        assertEquals(123.45f, result, 0.00001f, "Parsed float value is incorrect");
    }

    @Test
    void toFloat_EmptyString_ReturnsZero() {
        // given
        String source = "";
        // when
        Float result = StringConversions.toFloat(source, mockConverter);
        // then
        assertEquals(0.0f, result, "Empty string should be interpreted as 0.0F");
    }

    @Test
    void toFloat_NullString_ReturnsZero() {
        // given
        String source = null;
        // when
        Float result = StringConversions.toFloat(source, mockConverter);
        // then
        assertEquals(0.0f, result, "Null input should be interpreted as 0.0F");
    }

    @Test
    void toFloat_NonParseableString_ThrowsIllegalArgumentException() {
        // given
        String source = "not-a-float";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toFloat(source, mockConverter), "Non‑numeric string should cause IllegalArgumentException");
        assertTrue(ex.getMessage().contains("not parseable as a float value"), "Exception message should indicate parsing failure");
        assertNotNull(ex.getCause(), "Cause of the exception should be the original parsing exception");
    }

    /* -------------------------------------------------------------
     *  Successful parsing scenarios (including empty / null handling)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from=''{0}'' → expected={1}")
    @MethodSource("successfulFloatProvider")
    void toFloat_SuccessfulParsing_ReturnsExpected(Object from, Float expected) {
        // When
        Float result = StringConversions.toFloat(from, mockConverter);
        // Then
        assertNotNull(result, "Result must never be null for successful parsing");
        if (expected.isNaN()) {
            assertTrue(result.isNaN(), "Result should be NaN");
        } else if (expected.isInfinite()) {
            assertEquals(expected, result, "Result should be the expected infinity");
        } else {
            // use a small delta for floating‑point comparison
            assertEquals(expected, result, 0.000001f, () -> "Parsed value does not match expected for input: " + from);
        }
    }

    /* -------------------------------------------------------------
     *  Invalid format / whitespace edge cases – expect IllegalArgumentException
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from=''{0}'' → IllegalArgumentException")
    @MethodSource("illegalArgumentProvider")
    void toFloat_InvalidFormat_ThrowsIllegalArgumentException(Object from) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toFloat(from, mockConverter), () -> "Expected IllegalArgumentException for input: " + from);
        assertTrue(ex.getMessage().contains("not parseable as a float value"), "Exception message should indicate parsing failure");
        assertNotNull(ex.getCause(), "Cause should be the original NumberFormatException");
    }

    /* -------------------------------------------------------------
     *  Non‑String inputs – expect ClassCastException because of explicit cast
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} (type={1}) → ClassCastException")
    @MethodSource("classCastProvider")
    void toFloat_NonStringInput_ThrowsClassCastException(Object from, String typeName) {
        assertThrows(ClassCastException.class, () -> StringConversions.toFloat(from, mockConverter), () -> "Expected ClassCastException for non‑String input of type " + typeName);
    }

    /* -------------------------------------------------------------
     *  Verify that the Converter argument is truly ignored
     * ------------------------------------------------------------- */
    @Test
    void toFloat_NonNullConverter_DoesNotAffectResult() {
        // given a non‑null converter (the mock is already non‑null)
        String source = "99.99";
        // when
        Float result = StringConversions.toFloat(source, mockConverter);
        // then
        assertEquals(99.99f, result, 0.00001f, "Result must be independent of the Converter argument");
    }
}
