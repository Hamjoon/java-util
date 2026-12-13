package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class MapConversions_toDouble_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class now requires a ConverterOptions argument.
        // Using a freshly‑created default options instance via an anonymous subclass
        // because ConverterOptions is abstract.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
    }

    /* ---------- Helper for building expected Double values ---------- */
    private static Double expectedDouble(Object expected) {
        if (expected instanceof String) {
            String s = (String) expected;
            switch(s) {
                case "NaN":
                    return Double.NaN;
                case "Infinity":
                    return Double.POSITIVE_INFINITY;
                case "-Infinity":
                    return Double.NEGATIVE_INFINITY;
                default:
                    throw new IllegalArgumentException("Unexpected special string: " + s);
            }
        }
        return (Double) expected;
    }

    /* ---------- Group: Valid direct numeric conversions ---------- */
    private static Stream<Arguments> directNumericProvider() {
        return Stream.of(// Double already
        Arguments.of(12.34, 12.34, "Input is already a Double; method should return the same value."), // Integer
        Arguments.of(42, 42.0, "Input is an Integer; method should convert it to a Double."), // Float
        Arguments.of(750.0f, 750.0, "Input is a Float; method should convert it to a Double preserving the value."), // Numeric String
        Arguments.of("123.456", 123.456, "Input is a numeric String; method should parse it into a Double."), // String "NaN"
        Arguments.of("NaN", "NaN", "String representing Double.NaN should be parsed to Double.NaN."));
    }

    /* ---------- Group: Valid map based conversions ---------- */
    private static Stream<Arguments> mapBasedProvider() {
        return Stream.of(Arguments.of(mapOf("value", "67.89"), 67.89, "Map contains key 'value' with a numeric String; method should extract and convert it."), Arguments.of(mapOf("_v", 10), 10.0, "Map contains key '_v' with an Integer; method should extract and convert it."), Arguments.of(mapOf("value", 5, "_v", 99), 5.0, "Map contains both 'value' and '_v'; 'value' takes precedence and is converted."));
    }

    /* ---------- Group: Error handling and edge cases ---------- */
    private static Stream<Arguments> errorHandlingProvider() {
        return Stream.of(// Null source
        Arguments.of(null, null, "Null input should result in a null return (no conversion performed).", null), // Map without recognised keys
        Arguments.of(mapOf("unknownKey", "123"), IllegalArgumentException.class, "Map without 'value' or '_v' keys cannot be converted; method should throw IllegalArgumentException.", null), // Boolean source
        Arguments.of(Boolean.TRUE, ClassCastException.class, "Boolean cannot be converted to Double; method should raise a ClassCastException (or similar).", null), // Map with non‑numeric string
        Arguments.of(mapOf("value", "not-a-number"), NumberFormatException.class, "String that does not represent a number should cause NumberFormatException during parsing.", null), // Empty map
        Arguments.of(Collections.emptyMap(), IllegalArgumentException.class, "Empty map provides no convertible entry; method should throw IllegalArgumentException.", null));
    }

    /* ---------- Group: Valid direct numeric conversions - additional types ---------- */
    private static Stream<Arguments> additionalDirectTypesProvider() {
        return Stream.of(Arguments.of(new BigDecimal("12345.6789"), 12345.6789, "Input is a BigDecimal; method should convert it to a Double preserving the numeric value."), Arguments.of(new BigInteger("9876543210"), 9876543210.0, "Input is a BigInteger; method should convert it to a Double."), Arguments.of((short) 7, 7.0, "Input is a Short primitive; method should convert it to a Double."), Arguments.of((byte) -3, -3.0, "Input is a Byte primitive; method should convert it to a Double."), Arguments.of(Long.MAX_VALUE, 9.223372036854776E18, "Input is Long.MAX_VALUE; method should convert it to a Double (may lose precision)."), Arguments.of(Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, "Input is Double.POSITIVE_INFINITY; method should return the same infinite value."), Arguments.of(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, "Input is Double.NEGATIVE_INFINITY; method should return the same infinite value."), Arguments.of(Float.NaN, Double.NaN, "Input is Float.NaN; method should convert it to Double.NaN."));
    }

    /* ---------- Group: Valid string variations ---------- */
    private static Stream<Arguments> stringVariationsProvider() {
        return Stream.of(Arguments.of("  42.5  ", 42.5, "String with leading/trailing whitespace should be trimmed and parsed to Double."), Arguments.of("+15.0", 15.0, "String with explicit plus sign should be parsed correctly."), Arguments.of("-0.001", -0.001, "Negative decimal string should be parsed to a negative Double."), Arguments.of("1e3", 1000.0, "Scientific notation without explicit sign should be parsed correctly."), Arguments.of("2.5E-2", 0.025, "Scientific notation with negative exponent should be parsed correctly."), Arguments.of("Infinity", Double.POSITIVE_INFINITY, "String literal \"Infinity\" should be parsed to Double.POSITIVE_INFINITY."), Arguments.of("-Infinity", Double.NEGATIVE_INFINITY, "String literal \"-Infinity\" should be parsed to Double.NEGATIVE_INFINITY."));
    }

    /* ---------- Group: Valid map based conversions - alternative scenarios ---------- */
    private static Stream<Arguments> mapAlternativeProvider() {
        return Stream.of(Arguments.of(mapOf("value", 12.34), 12.34, "Map contains key 'value' with a Double object; method should extract and return it unchanged."), Arguments.of(mapOf("_v", "12345.6789"), 12345.6789, "Map contains key '_v' with a numeric String; method should extract and convert it."), Arguments.of(mapOf("value", null, "_v", 77), 77.0, "Map has both 'value' (null) and '_v' (Integer); null 'value' is ignored and '_v' is used."), Arguments.of(mapOf("value", "  3.1415  "), 3.1415, "Map's 'value' contains a numeric String with whitespace; method should trim and parse."), Arguments.of(mapOf("value", "6.022e23"), 6.022e23, "Map's 'value' contains a scientific notation string; method should parse correctly."));
    }

    /* ---------- Group: Error handling - additional scenarios ---------- */
    private static Stream<Arguments> errorAdditionalProvider() {
        return Stream.of(Arguments.of("not-a-number", NumberFormatException.class, "Direct String that cannot be parsed as a number should cause NumberFormatException."), Arguments.of(mapOf("value", true), ClassCastException.class, "Map's 'value' is a Boolean; conversion to Double is not possible, expecting ClassCastException."), Arguments.of(mapOf("_v", "abc123"), NumberFormatException.class, "Map's '_v' contains a non‑numeric string; parsing should fail with NumberFormatException."), Arguments.of(new String[] { "123.45" }, IllegalArgumentException.class, "Array input is not supported; method should throw IllegalArgumentException."), // special handling below (null converter)
        Arguments.of(42, NullPointerException.class, "Null converter argument should result in NullPointerException"));
    }

    /* ---------- Group: Null converter edge cases ---------- */
    private static Stream<Arguments> nullConverterProvider() {
        return Stream.of(Arguments.of(null, NullPointerException.class, "Both arguments are null; the method should throw NullPointerException before any conversion logic."), Arguments.of(123, NullPointerException.class, "Converter is null while a valid numeric source is supplied; the method should fail with NullPointerException."));
    }

    /* ---------- Group: Unsupported source types ---------- */
    private static Stream<Arguments> unsupportedSourceProvider() {
        return Stream.of(Arguments.of("customObject", IllegalArgumentException.class, "Source is an arbitrary object that cannot be interpreted as a number; conversion should raise IllegalArgumentException."), Arguments.of(java.time.Instant.now(), IllegalArgumentException.class, "Temporal objects like Instant are not supported for direct double conversion; expect IllegalArgumentException."));
    }

    /* ---------- Group: Map with missing or null numeric entries ---------- */
    private static Stream<Arguments> mapMissingOrNullProvider() {
        return Stream.of(Arguments.of(mapOf("value", null, "_v", null), IllegalArgumentException.class, "Map contains both recognised keys but both map to null; conversion cannot proceed and should throw IllegalArgumentException."), Arguments.of(mapOf("value", ""), NumberFormatException.class, "Map's 'value' is an empty string; parsing to double fails with NumberFormatException."), Arguments.of(mapOf("value", "   "), NumberFormatException.class, "Map's 'value' contains only whitespace; trimming yields empty string, causing NumberFormatException."), Arguments.of(mapOf("value", List.of(1, 2, 3)), ClassCastException.class, "Map's 'value' is a List, which cannot be cast to a Number or String for parsing; expect ClassCastException."), Arguments.of(mapOf("value", "2023-01-01"), NumberFormatException.class, "Map's 'value' is a date string that does not represent a numeric value; parsing should raise NumberFormatException."));
    }

    /* ---------- Group: Direct string parsing edge cases ---------- */
    private static Stream<Arguments> directStringEdgeProvider() {
        return Stream.of(Arguments.of("", NumberFormatException.class, "Empty string cannot be parsed to a double; method should throw NumberFormatException."), Arguments.of("   ", NumberFormatException.class, "String containing only whitespace is invalid for numeric parsing; expect NumberFormatException."), Arguments.of("1,234.56", NumberFormatException.class, "Locale‑specific comma separator is not accepted by standard Double parsing; conversion should fail with NumberFormatException."));
    }

    /* --------------------------------------------------------------------- */
    private static Map<String, Object> mapOf(Object... keyValues) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(String.valueOf(keyValues[i]), keyValues[i + 1]);
        }
        return map;
    }

    @Test
    void toDouble_fromMapWithStringValue_returnsDouble() {
        Map<String, Object> map = new HashMap<>();
        // the constant V in MapConversions is "_v"
        map.put("_v", "123.45");
        Double result = MapConversions.toDouble(map, converter);
        assertNotNull(result);
        assertEquals(123.45, result);
    }

    @Test
    void toDouble_fromMapWithNumericValue_returnsDouble() {
        Map<String, Object> map = new HashMap<>();
        // an Integer value
        map.put("_v", 99);
        Double result = MapConversions.toDouble(map, converter);
        assertNotNull(result);
        assertEquals(99.0, result);
    }

    @Test
    void toDouble_fromMapMissingKey_returnsNull() {
        Map<String, Object> map = new HashMap<>();
        // No "_v" entry
        Double result = MapConversions.toDouble(map, converter);
        assertNull(result);
    }

    @Test
    void toDouble_fromDirectDouble_returnsSameInstance() {
        Double source = 5.5;
        Double result = MapConversions.toDouble(source, converter);
        assertNotNull(result);
        assertEquals(source, result);
    }

    @Test
    void toDouble_fromNull_returnsNull() {
        Double result = MapConversions.toDouble(null, converter);
        assertNull(result);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("directNumericProvider")
    void toDouble_validDirectNumericConversions(Object from, Object expected, String description) {
        Double result = MapConversions.toDouble(from, converter);
        assertNotNull(result, description);
        if (expected instanceof String && "NaN".equals(expected)) {
            assertTrue(Double.isNaN(result), description);
        } else {
            assertEquals(expectedDouble(expected), result, description);
        }
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("mapBasedProvider")
    void toDouble_validMapBasedConversions(Map<String, Object> map, double expected, String description) {
        Double result = MapConversions.toDouble(map, converter);
        assertNotNull(result, description);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("errorHandlingProvider")
    void toDouble_errorHandling(Object from, Class<? extends Throwable> expectedException, String description, Void unused) {
        if (expectedException == null) {
            // Expected normal return (null)
            Double result = MapConversions.toDouble(from, converter);
            assertNull(result, description);
        } else {
            assertThrows(expectedException, () -> MapConversions.toDouble(from, converter), description);
        }
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("additionalDirectTypesProvider")
    void toDouble_validDirectAdditionalTypes(Object from, double expected, String description) {
        Double result = MapConversions.toDouble(from, converter);
        assertNotNull(result, description);
        if (Double.isNaN(expected)) {
            assertTrue(Double.isNaN(result), description);
        } else if (Double.isInfinite(expected)) {
            assertEquals(expected, result, description);
        } else {
            assertEquals(expected, result, 1e-12, description);
        }
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("stringVariationsProvider")
    void toDouble_validStringVariations(String from, double expected, String description) {
        Double result = MapConversions.toDouble(from, converter);
        assertNotNull(result, description);
        if (Double.isInfinite(expected)) {
            assertEquals(expected, result, description);
        } else {
            assertEquals(expected, result, 1e-12, description);
        }
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("mapAlternativeProvider")
    void toDouble_validMapAlternativeScenarios(Map<String, Object> map, double expected, String description) {
        Double result = MapConversions.toDouble(map, converter);
        assertNotNull(result, description);
        assertEquals(expected, result, 1e-12, description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("errorAdditionalProvider")
    void toDouble_errorAdditionalScenarios(Object from, Class<? extends Throwable> expectedException, String description) {
        // The last case in the provider passes a null converter; handle it specially.
        Converter conv = description.contains("Null converter") ? null : converter;
        if (expectedException == null) {
            Double result = MapConversions.toDouble(from, conv);
            assertNull(result, description);
        } else {
            assertThrows(expectedException, () -> MapConversions.toDouble(from, conv), description);
        }
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("nullConverterProvider")
    void toDouble_nullConverterCases(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> MapConversions.toDouble(from, null), description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("unsupportedSourceProvider")
    void toDouble_unsupportedSources(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> MapConversions.toDouble(from, converter), description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("mapMissingOrNullProvider")
    void toDouble_mapMissingOrNullEntries(Map<String, Object> map, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> MapConversions.toDouble(map, converter), description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("directStringEdgeProvider")
    void toDouble_directStringEdgeCases(String from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> MapConversions.toDouble(from, converter), description);
    }
}
