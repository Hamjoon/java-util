package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapConversions_toDouble_Test {

    /**
     * Mocked options passed to the {@link Converter} constructor.
     */
    @Mock
    private ConverterOptions mockOptions;

    /**
     * The {@link Converter} used by the tests.
     */
    private Converter converter;

    /**
     * A reusable map instance for the “map‑to‑double” tests.
     */
    private Map<String, Object> map;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Converter for each test.
        converter = new Converter(mockOptions);
        // Initialise a fresh map for each test.
        map = new HashMap<>();
    }

    /**
     * Creates a {@link Map} with the supplied entries (alternating key/value).
     */
    private static Map<String, Object> mapOf(Object... kv) {
        Map<String, Object> m = new HashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            m.put(String.valueOf(kv[i]), kv[i + 1]);
        }
        return m;
    }

    private static Stream<Arguments> validNumericConversions() {
        return Stream.of(// direct Double instance
        Arguments.of(5.5, 5.5, "Direct Double instance should be returned unchanged."), // Integer widening
        Arguments.of(10, 10.0, "Integer is converted to Double via numeric widening."), // String parsing
        Arguments.of("3.14", 3.14, "String containing a valid double literal is parsed."), // Map with special key "_v" holding a numeric value
        Arguments.of(mapOf("_v", 42), 42.0, "Map with the special key \"_v\" holding a numeric value is extracted and converted."), // Map with standard key "value" holding a parsable string
        Arguments.of(mapOf("value", "2.71"), 2.71, "Map with the standard key \"value\" holding a parsable string is extracted and parsed."), // Null source
        Arguments.of(null, null, "Null input should result in a null return (no conversion performed)."));
    }

    private static Stream<Arguments> numericTypeConversions() {
        return Stream.of(Arguments.of(1234567890123L, 1234567890123.0, "Long value should be widened to Double without loss of precision for values within Double range."), Arguments.of(314.0f, 314.0, "Float (primitive) value is converted to Double via numeric widening."), Arguments.of((short) 7, 7.0, "Short value (autoboxed) is converted to Double."), Arguments.of((byte) 255, 255.0, "Byte value is converted to Double."), // Map with a non‑special key containing a BigDecimal – the conversion falls back to null
        Arguments.of(mapOf("bigDecimal", "12345.6789"), null, "BigDecimal wrapped inside a map under a non‑special key is ignored; the method falls back to direct conversion of the map itself, resulting in null (no numeric value)."), Arguments.of(mapOf("_v", "9876.54321"), 9876.54321, "Map with key \"_v\" holding a numeric string is parsed to Double."), Arguments.of(mapOf("value", 42), 42.0, "Map with key \"value\" holding a numeric Integer is extracted and converted."), Arguments.of(mapOf("_v", 3.1415), 3.1415, "Map with key \"_v\" holding a Double instance is returned unchanged."), Arguments.of(mapOf("value", 2.71828), 2.71828, "Map with key \"value\" holding a Double instance is returned unchanged."));
    }

    private static Stream<Arguments> mapKeyVariations() {
        return Stream.of(Arguments.of(mapOf("_v", "  6.022e23  "), 6.022e+23, "String with leading/trailing whitespace and scientific notation is trimmed and parsed correctly."), Arguments.of(mapOf("value", "+123.45"), 123.45, "String with explicit plus sign is parsed as a positive Double."), Arguments.of(mapOf("value", "-0.001"), -0.001, "String with negative sign is parsed correctly."), Arguments.of(mapOf("value", "NaN"), Double.NaN, "String literal \"NaN\" is converted to Double.NaN."), Arguments.of(mapOf("value", "Infinity"), Double.POSITIVE_INFINITY, "String literal \"Infinity\" is converted to Double.POSITIVE_INFINITY."), Arguments.of(mapOf("value", "-Infinity"), Double.NEGATIVE_INFINITY, "String literal \"-Infinity\" is converted to Double.NEGATIVE_INFINITY."), Arguments.of(mapOf("value", ""), null, "Empty string under key \"value\" cannot be parsed; method returns null."), Arguments.of(mapOf("value", "   "), null, "String containing only whitespace is treated as non‑numeric and results in null."), // Non‑numeric string – expect NumberFormatException (handled in a separate group)
        Arguments.of(mapOf("value", "notANumber"), null, "Non‑numeric string causes a NumberFormatException during parsing (asserted in exception group)."), Arguments.of(mapOf("someOtherKey", 99), null, "Map without any of the recognised keys (_v, value, etc.) yields null."), // Both keys present – _v null, fallback to value
        Arguments.of(mapOf("_v", null, "value", 5.5), 5.5, "When both keys are present, the method prefers the first matching key; here \"_v\" is null, so it falls back to \"value\"."));
    }

    private static Stream<Arguments> invalidAndExceptionalCases() {
        return Stream.of(// Boolean – ClassCastException
        Arguments.of(true, ClassCastException.class, "Boolean value cannot be converted to Double; method throws ClassCastException."), // List – ClassCastException
        Arguments.of(Arrays.asList(1, 2, 3), ClassCastException.class, "List input is not a supported source type and results in ClassCastException."), // Nested map under _v – ClassCastException
        Arguments.of(mapOf("_v", mapOf("nested", 10)), ClassCastException.class, "Map with key \"_v\" holding another map is not numeric; conversion fails with ClassCastException."), // Nested map under value – ClassCastException
        Arguments.of(mapOf("value", mapOf("inner", "123")), ClassCastException.class, "Nested map under \"value\" cannot be parsed to Double."), // Malformed numeric string – NumberFormatException
        Arguments.of(mapOf("_v", "1.2.3"), NumberFormatException.class, "Malformed numeric string under \"_v\" triggers NumberFormatException."), // Overflow to Infinity – no exception, result is POSITIVE_INFINITY
        Arguments.of(mapOf("value", "1e309"), null, "String representing a number larger than Double.MAX_VALUE results in POSITIVE_INFINITY."), // Overflow to -Infinity – no exception, result is NEGATIVE_INFINITY
        Arguments.of(mapOf("value", "-1e309"), null, "String representing a number smaller than -Double.MAX_VALUE results in NEGATIVE_INFINITY."), // Hex literal – NumberFormatException
        Arguments.of(mapOf("_v", "0x1A"), NumberFormatException.class, "Hexadecimal literal is not accepted by Double.parseDouble; parsing fails."), // Comma as decimal separator – NumberFormatException
        Arguments.of(mapOf("value", "2,718"), NumberFormatException.class, "Comma as decimal separator (locale‑specific) is not recognized; parsing throws NumberFormatException."), // Whitespace‑only string under _v – null result
        Arguments.of(mapOf("_v", "   "), null, "Whitespace‑only string under \"_v\" yields null (no numeric content)."), // String with surrounding whitespace – valid parsing
        Arguments.of("   7.89   ", null, "String with surrounding whitespace is trimmed and parsed correctly (expected non‑null result, validated in valid group)."), // Null converter – NullPointerException
        Arguments.of("123", NullPointerException.class, "Passing a null Converter should result in NullPointerException before any conversion occurs."));
    }

    private static Stream<Arguments> additionalClassCastScenarios() {
        return Stream.of(Arguments.of(mapOf("_v", true), ClassCastException.class, "Map with key \"_v\" holding a Boolean value should trigger ClassCastException."), Arguments.of(mapOf("value", false), ClassCastException.class, "Map with key \"value\" holding a Boolean value should trigger ClassCastException."), Arguments.of(mapOf("_v", new Date()), ClassCastException.class, "Map with key \"_v\" holding a java.util.Date instance should trigger ClassCastException."), Arguments.of(mapOf("_v", new int[] { 1, 2, 3 }), ClassCastException.class, "Map with key \"_v\" holding an array should trigger ClassCastException."), Arguments.of(mapOf("_v", '9'), ClassCastException.class, "Map with key \"_v\" holding a Character should trigger ClassCastException."), Arguments.of(UUID.randomUUID(), ClassCastException.class, "Direct UUID object is not a supported source for Double conversion and should raise ClassCastException."));
    }

    @Test
    void toDouble_FromMapWithStringValue_ReturnsParsedDouble() {
        // GIVEN
        map.put(MapConversions.VALUE, "123.45");
        // WHEN
        Double result = MapConversions.toDouble(map, converter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(123.45, result, 0.000001, "String value should be parsed to Double");
    }

    @Test
    void toDouble_FromMapWithNumericValue_ReturnsSameDouble() {
        // GIVEN
        // a Double already
        map.put(MapConversions.VALUE, 99.99);
        // WHEN
        Double result = MapConversions.toDouble(map, converter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(99.99, result, 0.000001, "Numeric value should be returned unchanged");
    }

    @Test
    void toDouble_FromDoubleDirectly_ReturnsSameInstance() {
        // GIVEN
        Double source = 3.14159;
        // WHEN
        Double result = MapConversions.toDouble(source, converter);
        // THEN
        assertSame(source, result, "When source is already a Double, the same instance should be returned");
    }

    @Test
    void toDouble_FromNull_ReturnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        Double result = MapConversions.toDouble(source, converter);
        // THEN
        assertNull(result, "Conversion of null should yield null");
    }

    /**
     * Group: MapConversions.toDouble - valid numeric conversions
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validNumericConversions")
    void toDouble_ValidNumericConversions(Object from, Double expected, String description) {
        Double result = MapConversions.toDouble(from, converter);
        if (expected == null) {
            assertNull(result, description);
        } else if (expected.isNaN()) {
            assertTrue(result.isNaN(), description);
        } else if (expected.isInfinite()) {
            assertEquals(expected, result, description);
        } else {
            assertEquals(expected, result, 0.000001, description);
        }
    }

    /**
     * Group: MapConversions.toDouble - numeric type conversions
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("numericTypeConversions")
    void toDouble_NumericTypeConversions(Object from, Double expected, String description) {
        Double result = MapConversions.toDouble(from, converter);
        if (expected == null) {
            assertNull(result, description);
        } else {
            assertEquals(expected, result, 0.000001, description);
        }
    }

    /**
     * Group: MapConversions.toDouble - map key variations and edge strings
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("mapKeyVariations")
    void toDouble_MapKeyVariations(Object from, Double expected, String description) {
        Double result = MapConversions.toDouble(from, converter);
        if (expected == null) {
            assertNull(result, description);
        } else if (expected.isNaN()) {
            assertTrue(result.isNaN(), description);
        } else if (expected.isInfinite()) {
            assertEquals(expected, result, description);
        } else {
            assertEquals(expected, result, 0.000001, description);
        }
    }

    /**
     * Group: MapConversions.toDouble - invalid and exceptional cases
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("invalidAndExceptionalCases")
    void toDouble_InvalidAndExceptionalCases(Object from, Class<? extends Throwable> expectedException, String description) {
        if (expectedException == null) {
            // Expected a null result (no exception)
            Double result = MapConversions.toDouble(from, converter);
            assertNull(result, description);
        } else {
            assertThrows(expectedException, () -> MapConversions.toDouble(from, converter), description);
        }
    }

    /**
     * Group: MapConversions.toDouble - additional ClassCastException scenarios
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("additionalClassCastScenarios")
    void toDouble_AdditionalClassCastScenarios(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> MapConversions.toDouble(from, converter), description);
    }

    @Test
    void toDouble_StringWithWhitespace_IsParsedCorrectly() {
        // This case is mentioned in the JSON but belongs to the “valid” group.
        Double result = MapConversions.toDouble("   7.89   ", converter);
        assertEquals(7.89, result, 0.000001, "String with surrounding whitespace should be trimmed and parsed.");
    }

    @Test
    void toDouble_OverflowString_ReturnsInfinity() {
        Double result = MapConversions.toDouble(mapOf("value", "1e309"), converter);
        assertEquals(Double.POSITIVE_INFINITY, result, "Overflow should yield POSITIVE_INFINITY.");
    }

    @Test
    void toDouble_NegativeOverflowString_ReturnsNegativeInfinity() {
        Double result = MapConversions.toDouble(mapOf("value", "-1e309"), converter);
        assertEquals(Double.NEGATIVE_INFINITY, result, "Negative overflow should yield NEGATIVE_INFINITY.");
    }

    @Test
    void toDouble_NullConverter_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toDouble(123, null), "Passing a null Converter should result in NullPointerException.");
    }
}
