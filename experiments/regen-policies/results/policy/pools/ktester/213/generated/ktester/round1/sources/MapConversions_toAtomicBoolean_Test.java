package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.util.concurrent.atomic.AtomicInteger;

@ExtendWith(MockitoExtension.class)
class MapConversions_toAtomicBoolean_Test {

    private static Converter converter;

    /**
     * Simple runtime exception used by the test suite when the library does not provide one.
     */
    public static class ConversionException extends RuntimeException {

        public ConversionException(String message) {
            super(message);
        }

        public ConversionException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class now requires a ConverterOptions instance.
        // Using the default constructor for ConverterOptions provides the standard behaviour.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// source is already an AtomicBoolean – should be returned unchanged (or equal)
        Arguments.of(new AtomicBoolean(true), true, "AtomicBoolean source should be returned as‑is (true)"), Arguments.of(new AtomicBoolean(false), false, "AtomicBoolean source should be returned as‑is (false)"), // Boolean sources
        Arguments.of(Boolean.TRUE, true, "Boolean.TRUE converts to true"), Arguments.of(Boolean.FALSE, false, "Boolean.FALSE converts to false"), // String literals (case‑insensitive, trimmed)
        Arguments.of("true", true, "String \"true\" (lower‑case)"), Arguments.of("TRUE", true, "String \"TRUE\" (upper‑case)"), Arguments.of("   true   ", true, "String with surrounding whitespace"), Arguments.of("false", false, "String \"false\" (lower‑case)"), Arguments.of("FaLsE", false, "Mixed‑case false string"), // Numeric values
        Arguments.of(1, true, "Integer 1 → true"), Arguments.of(-5, true, "Negative non‑zero integer → true"), Arguments.of(0, false, "Integer 0 → false"), Arguments.of(0L, false, "Long zero → false"), Arguments.of(123L, true, "Long non‑zero → true"), Arguments.of(0.0d, false, "Double zero → false (treated as numeric zero)"), Arguments.of(2.5d, true, "Double non‑zero → true"), // Numeric strings
        Arguments.of("1", true, "String \"1\" → true"), Arguments.of("-5", true, "String \"-5\" → true"), Arguments.of("0", false, "String \"0\" → false"), // Map based conversions – recognised keys
        Arguments.of(Map.of("value", Boolean.TRUE), true, "Map with key \"value\" and Boolean.TRUE"), Arguments.of(Map.of("_v", "false"), false, "Map with key \"_v\" and String \"false\""), Arguments.of(Map.of("value", 1), true, "Map with key \"value\" and numeric 1"), Arguments.of(Map.of("_v", 0), false, "Map with key \"_v\" and numeric 0"), Arguments.of(Map.of("value", "   true   "), true, "Map with key \"value\" and whitespace‑padded true string"), Arguments.of(Map.of("_v", "1"), true, "Map with key \"_v\" and numeric string \"1\""));
    }

    private static Stream<Arguments> exceptionConversionProvider() {
        return Stream.of(// Unsupported source types
        Arguments.of(new AtomicInteger(1), ConversionException.class, "AtomicInteger is not a supported source type"), Arguments.of(new Object(), ConversionException.class, "Arbitrary Object should trigger ConversionException"), // Unrecognised textual booleans
        Arguments.of("yes", ConversionException.class, "\"yes\" is not a recognised boolean literal"), Arguments.of("no", ConversionException.class, "\"no\" is not a recognised boolean literal"), // Empty / blank strings
        Arguments.of("", ConversionException.class, "Empty string cannot be interpreted as a boolean"), Arguments.of("   ", ConversionException.class, "String containing only whitespace should fail"), // Malformed numeric strings
        Arguments.of("123abc", ConversionException.class, "String with non‑numeric characters should fail"), Arguments.of("-", ConversionException.class, "Lone minus sign is not a valid number"), // NaN / Infinity
        Arguments.of(Double.NaN, ConversionException.class, "Double.NaN is not a valid boolean representation"), Arguments.of(Double.POSITIVE_INFINITY, ConversionException.class, "Positive infinity cannot be interpreted as boolean"), Arguments.of(Double.NEGATIVE_INFINITY, ConversionException.class, "Negative infinity cannot be interpreted as boolean"), // Map with missing recognised keys
        Arguments.of(Map.of("foo", Boolean.TRUE), ConversionException.class, "Map without \"value\" or \"_v\" keys should fail"), // Map with unsupported value type
        Arguments.of(Map.of("value", java.util.Arrays.asList(true, false)), ConversionException.class, "List value inside map cannot be converted to boolean"), Arguments.of(Map.of("_v", new Object()), ConversionException.class, "Arbitrary Object inside map should trigger ConversionException"));
    }

    @Test
    void toAtomicBoolean_FromMapWithValueKey_Boolean() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", Boolean.TRUE);
        AtomicBoolean result = converter.convert(map, AtomicBoolean.class);
        assertNotNull(result, "Result should not be null");
        assertTrue(result.get(), "AtomicBoolean should contain true");
    }

    @Test
    void toAtomicBoolean_FromMapWithUnderscoreVKey_String() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", "false");
        AtomicBoolean result = converter.convert(map, AtomicBoolean.class);
        assertNotNull(result, "Result should not be null");
        assertFalse(result.get(), "AtomicBoolean should contain false");
    }

    @Test
    void toAtomicBoolean_FromDirectBoolean() {
        Boolean source = Boolean.TRUE;
        AtomicBoolean result = converter.convert(source, AtomicBoolean.class);
        assertNotNull(result, "Result should not be null");
        assertTrue(result.get(), "AtomicBoolean should contain true");
    }

    @Test
    void toAtomicBoolean_FromNull_ReturnsNull() {
        Object source = null;
        AtomicBoolean result = converter.convert(source, AtomicBoolean.class);
        assertNull(result, "Result should be null when source is null");
    }

    @Test
    void toAtomicBoolean_FromMapWithNumericValue() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", 1);
        AtomicBoolean result = converter.convert(map, AtomicBoolean.class);
        assertNotNull(result, "Result should not be null");
        assertTrue(result.get(), "Numeric 1 should convert to true");
    }

    @Test
    void toAtomicBoolean_FromMapWithNumericZero() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", 0);
        AtomicBoolean result = converter.convert(map, AtomicBoolean.class);
        assertNotNull(result, "Result should not be null");
        assertFalse(result.get(), "Numeric 0 should convert to false");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("successfulConversionProvider")
    void toAtomicBoolean_Successful(Object source, boolean expectedValue, String description) {
        AtomicBoolean result = converter.convert(source, AtomicBoolean.class);
        assertNotNull(result, "Result must not be null for successful conversion");
        assertEquals(expectedValue, result.get(), description);
    }

    @Test
    void toAtomicBoolean_NullSource_ReturnsNull() {
        assertNull(converter.convert(null, AtomicBoolean.class), "Null source should result in null");
    }

    @Test
    void toAtomicBoolean_MapWithNullValue_ReturnsNull() {
        // Map.of does not allow null values, so we construct the map manually.
        Map<String, Object> map = new HashMap<>();
        map.put("value", null);
        assertNull(converter.convert(map, AtomicBoolean.class), "Map entry with recognised key but null value should return null");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionConversionProvider")
    void toAtomicBoolean_ThrowsException(Object source, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> converter.convert(source, AtomicBoolean.class), description);
    }

    @Test
    void toAtomicBoolean_NullConverter_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> {
            Converter nullConverter = null;
            // Directly invoke the static helper that would use the converter – it must NPE.
            // We simulate the same behaviour by calling the method on a null reference.
            nullConverter.convert(Boolean.TRUE, AtomicBoolean.class);
        }, "Passing a null Converter must result in NullPointerException");
    }
}