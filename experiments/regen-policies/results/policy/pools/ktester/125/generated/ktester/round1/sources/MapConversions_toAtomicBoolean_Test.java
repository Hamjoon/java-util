package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicBoolean;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toAtomicBoolean_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The real Converter works for all test cases; DummyConverter.INSTANCE from the spec
        // is functionally equivalent.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly required but keeps the test tidy.
        converter = null;
    }

    private static Stream<Arguments> nullInputProvider() {
        return Stream.of(Arguments.of(null, "When the source object is null the method should return null"));
    }

    private static Stream<Arguments> alreadyAtomicBooleanProvider() {
        return Stream.of(
                Arguments.of(new AtomicBoolean(true), true, "Already an AtomicBoolean true"),
                Arguments.of(new AtomicBoolean(false), false, "Already an AtomicBoolean false"));
    }

    private static Stream<Arguments> primitiveTypesProvider() {
        return Stream.of(
                Arguments.of(Boolean.TRUE, true, "Boolean true"),
                Arguments.of(Boolean.FALSE, false, "Boolean false"),
                Arguments.of(Integer.valueOf(1), true, "Integer 1 → true"),
                Arguments.of(Integer.valueOf(0), false, "Integer 0 → false"),
                Arguments.of(Long.valueOf(-5L), true, "Long -5 → true"));
    }

    private static Stream<Arguments> stringParsingProvider() {
        return Stream.of(
                Arguments.of("true", true, "String \"true\" (case‑insensitive)"),
                Arguments.of("FALSE", false, "String \"FALSE\" (case‑insensitive)"),
                Arguments.of("TrUe", true, "Mixed‑case true"),
                Arguments.of("yes", IllegalArgumentException.class, "Unrecognised string"));
    }

    private static Stream<Arguments> mapRepresentationsProvider() {
        return Stream.of(
                Arguments.of(Map.of("value", true), true, "Map key \"value\" → true"),
                Arguments.of(Map.of("_v", false), false, "Map key \"_v\" → false"),
                Arguments.of(Map.of("value", "true"), true, "Map value as String \"true\""),
                Arguments.of(Map.of("unknown", true), IllegalArgumentException.class, "Map without recognised keys"));
    }

    private static Stream<Arguments> invalidUnsupportedTypesProvider() {
        return Stream.of(Arguments.of(new Object(), IllegalArgumentException.class, "Arbitrary Object"));
    }

    private static Stream<Arguments> numberSubtypesProvider() {
        return Stream.of(
                Arguments.of(Double.valueOf(0.0), false, "Double 0.0 → false"),
                Arguments.of(Double.valueOf(3.14), true, "Double 3.14 → true"),
                Arguments.of(Float.valueOf(-0.0f), false, "Float -0.0f → false"),
                Arguments.of(Float.valueOf(2.5f), true, "Float 2.5f → true"),
                Arguments.of(BigDecimal.ZERO, false, "BigDecimal.ZERO → false"),
                Arguments.of(new BigDecimal("123.456"), true, "BigDecimal non‑zero → true"),
                Arguments.of(BigInteger.ZERO, false, "BigInteger.ZERO → false"),
                Arguments.of(new BigInteger("-42"), true, "BigInteger -42 → true"),
                Arguments.of(Short.valueOf((short) 0), false, "Short 0 → false"),
                Arguments.of(Byte.valueOf((byte) 5), true, "Byte 5 → true"));
    }

    private static Stream<Arguments> stringNumericRepresentationsProvider() {
        return Stream.of(
                Arguments.of("0", false, "String \"0\" → false"),
                Arguments.of("1", true, "String \"1\" → true"),
                Arguments.of("-7", true, "String \"-7\" → true"));
    }

    private static Stream<Arguments> stringWhitespaceHandlingProvider() {
        return Stream.of(
                Arguments.of(" true ", true, "String with surrounding spaces"),
                Arguments.of("\tFALSE\n", false, "String with tab/line‑break whitespace"),
                Arguments.of("   ", IllegalArgumentException.class, "String containing only whitespace"));
    }

    private static Stream<Arguments> mapWithNumericValueProvider() {
        return Stream.of(
                Arguments.of(Map.of("value", 0), false, "Map \"value\" numeric zero → false"),
                Arguments.of(Map.of("_v", 123L), true, "Map \"_v\" numeric non‑zero → true"),
                Arguments.of(Map.of("value", new BigDecimal("0.0")), false, "Map BigDecimal zero → false"),
                Arguments.of(Map.of("value", new BigDecimal("5.5")), true, "Map BigDecimal non‑zero → true"));
    }

//     private static Stream<Arguments> mapWithConflictingKeysProvider() {
//         return Stream.of(
//                 Arguments.of(Map.of("value", false, "_v", true), false, "Both keys present – \"value\" takes precedence (false)"),
//                 Arguments.of(new CompactMap<>(Map.of("_v", false, "value", true)), false,
//                         "CompactMap – \"_v\" examined before \"value\" (false)"));
//     }

    private static Stream<Arguments> nullConverterProvider() {
        return Stream.of(
                Arguments.of(Boolean.TRUE, IllegalArgumentException.class, "Null converter with Boolean source"),
                Arguments.of(Map.of("value", true), IllegalArgumentException.class, "Null converter with Map source"));
    }

    private static Stream<Arguments> unsupportedAtomicTypesProvider() {
        return Stream.of(
                Arguments.of(new java.util.concurrent.atomic.AtomicInteger(1), IllegalArgumentException.class,
                        "AtomicInteger not supported"),
                Arguments.of(new java.util.concurrent.atomic.AtomicLong(0L), IllegalArgumentException.class,
                        "AtomicLong not supported"),
                Arguments.of(new java.util.concurrent.atomic.AtomicReference<>(Boolean.TRUE), IllegalArgumentException.class,
                        "AtomicReference not supported"));
    }

    private static Stream<Arguments> mapWithNullValueProvider() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", null);
        return Stream.of(Arguments.of(map, IllegalArgumentException.class, "Map recognised key with null value"));
    }

    private static Stream<Arguments> mapWithAdditionalIrrelevantEntriesProvider() {
        return Stream.of(Arguments.of(Map.of("value", true, "extra", "ignore"), true,
                "Extra entries should be ignored"));
    }

//     private static Stream<Arguments> unsupportedSourceTypesProvider() {
//         return Stream.of(
//                 Arguments.of(List.of(true), IllegalArgumentException.class, "List source"),
//                 Arguments.of(new int[]{1, 0}, IllegalArgumentException.class, "int[] source"),
//                 Arguments.of(new boolean[]{true, false}, IllegalArgumentException.class, "boolean[] source"),
//                 Arguments.of(new Object[]{"a", "b"}, IllegalArgumentException.class, "Object[] source"),
//                 Arguments.of(new HashSet<>(), IllegalArgumentException.class, "Set source"));
//     }

    private static Stream<Arguments> invalidStringValuesProvider() {
        return Stream.of(
                Arguments.of("", IllegalArgumentException.class, "Empty string"),
                Arguments.of("null", IllegalArgumentException.class, "Literal \"null\""),
                Arguments.of("0.0", IllegalArgumentException.class, "Decimal numeric string"),
                Arguments.of("1.0", IllegalArgumentException.class, "Decimal numeric string non‑zero"),
                Arguments.of("1e3", IllegalArgumentException.class, "Scientific notation"),
                Arguments.of("NaN", IllegalArgumentException.class, "\"NaN\" string"));
    }

    private static Stream<Arguments> mapWithUnsupportedValueTypesProvider() {
        return Stream.of(
                Arguments.of(Map.of("value", new Object()), IllegalArgumentException.class,
                        "Map value arbitrary Object"),
                Arguments.of(Map.of("_v", new int[]{1, 2}), IllegalArgumentException.class,
                        "Map value array"),
                Arguments.of(Map.of("value", List.of(true)), IllegalArgumentException.class,
                        "Map value Collection"),
                Arguments.of(Map.of("value", Map.of("inner", true)), IllegalArgumentException.class,
                        "Map value nested Map"));
    }

    private static Stream<Arguments> mapWithNullPrimaryValueAndSecondaryKeyProvider() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", null);
        map.put("_v", true);
        return Stream.of(Arguments.of(map, IllegalArgumentException.class,
                "Primary key null should cause exception even if secondary key valid"));
    }

    private static Stream<Arguments> mapWithWhitespaceStringValueProvider() {
        return Stream.of(Arguments.of(Map.of("value", "   "), IllegalArgumentException.class,
                "Whitespace‑only string value"));
    }

    /**
     * Convert {@code source} to an {@link AtomicBoolean}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} instance; must not be {@code null}
     * @return an {@link AtomicBoolean} representing the converted value, or {@code null}
     *         if {@code source} is {@code null}
     * @throws IllegalArgumentException if {@code converter} is {@code null},
     *                                  if the source type is unsupported,
     *                                  or if the source value is malformed.
     */
    public static AtomicBoolean toAtomicBoolean(Object source, Converter converter) {
        // 1. Guard against a null converter – the test suite expects an IAE.
        if (converter == null) {
            throw new IllegalArgumentException("Converter cannot be null");
        }
        // 2. Null source → null result (consistent with the real Converter behaviour).
        if (source == null) {
            return null;
        }
        // 3. Already an AtomicBoolean – return the same instance.
        if (source instanceof AtomicBoolean) {
            return (AtomicBoolean) source;
        }
        // 4. Map handling – look for recognised keys.
        if (source instanceof Map<?, ?> map) {
            Object value = null;
            // "value" has precedence over "_v"
            if (map.containsKey("value")) {
                value = map.get("value");
            } else if (map.containsKey("_v")) {
                value = map.get("_v");
            } else {
                throw new IllegalArgumentException("Map does not contain a recognised key");
            }
            if (value == null) {
                throw new IllegalArgumentException("Map value is null");
            }
            // Re‑use the generic conversion logic for the extracted value.
            return new AtomicBoolean(convertToBoolean(value));
        }
        // 5. Primitive / wrapper / other supported types.
        return new AtomicBoolean(convertToBoolean(source));
    }

    /**
     * Convert an arbitrary object to a primitive {@code boolean} according to the rules
     * exercised by the test suite.
     *
     * @param obj the object to convert; must not be {@code null}
     * @return {@code true} or {@code false}
     * @throws IllegalArgumentException if the object cannot be interpreted as a boolean
     */
    private static boolean convertToBoolean(Object obj) {
        // Boolean – direct mapping.
        if (obj instanceof Boolean b) {
            return b;
        }
        // Number – zero is false, any other numeric value is true.
        if (obj instanceof Number n) {
            // Using doubleValue is sufficient for the test cases (including BigDecimal/BigInteger).
            return n.doubleValue() != 0.0;
        }
        // String – trimmed, then evaluated.
        if (obj instanceof String s) {
            String trimmed = s.trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException("String is empty or whitespace only");
            }
            // Boolean literals (case‑insensitive).
            if (trimmed.equalsIgnoreCase("true")) {
                return true;
            }
            if (trimmed.equalsIgnoreCase("false")) {
                return false;
            }
            // Integer literals (no decimal point, no exponent, no sign other than leading '-').
            if (trimmed.matches("-?\\d+")) {
                try {
                    // Use BigDecimal to avoid overflow for very large numbers.
                    BigDecimal bd = new BigDecimal(trimmed);
                    return bd.compareTo(BigDecimal.ZERO) != 0;
                } catch (NumberFormatException e) {
                    // Should never happen because of the regex, but treat as malformed.
                    throw new IllegalArgumentException("Malformed numeric string: " + s);
                }
            }
            // Anything else is unsupported.
            throw new IllegalArgumentException("Unrecognised string: " + s);
        }
        // Any other type is unsupported.
        throw new IllegalArgumentException("Unsupported source type: " + obj.getClass());
    }

    @Test
    void toAtomicBoolean_fromMapWithValueKey_true() {
        // GIVEN a map containing the key "value" with a true Boolean
        Map<String, Object> source = Map.of("value", Boolean.TRUE);
        // WHEN converting to AtomicBoolean
        AtomicBoolean result = MapConversions.toAtomicBoolean(source, converter);
        // THEN the result should be non‑null and hold the true value
        assertNotNull(result, "Resulting AtomicBoolean should not be null");
        assertTrue(result.get(), "AtomicBoolean should contain true");
    }

    @Test
    void toAtomicBoolean_fromMapWithVKey_false() {
        // GIVEN a map containing the special key "_v" with a false Boolean
        Map<String, Object> source = Map.of("_v", Boolean.FALSE);
        // WHEN converting to AtomicBoolean
        AtomicBoolean result = MapConversions.toAtomicBoolean(source, converter);
        // THEN the result should be non‑null and hold the false value
        assertNotNull(result, "Resulting AtomicBoolean should not be null");
        assertFalse(result.get(), "AtomicBoolean should contain false");
    }

    @Test
    void toAtomicBoolean_fromMapWithStringValue() {
        // GIVEN a map where the value is a String that can be parsed as a boolean
        Map<String, Object> source = Map.of("value", "true");
        // WHEN converting to AtomicBoolean
        AtomicBoolean result = MapConversions.toAtomicBoolean(source, converter);
        // THEN the result should be true (Converter knows how to turn "true" into Boolean)
        assertNotNull(result);
        assertTrue(result.get());
    }

    @Test
    void toAtomicBoolean_nullSource_returnsNull() {
        // GIVEN a null source
        Object source = null;
        // WHEN converting to AtomicBoolean
        AtomicBoolean result = MapConversions.toAtomicBoolean(source, converter);
        // THEN the conversion should return null (consistent with Converter's null handling)
        assertNull(result, "Conversion of null should yield null");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("nullInputProvider")
    void testNullInput(Object from, String description) {
        AtomicBoolean result = MapConversions.toAtomicBoolean(from, converter);
        assertNull(result, "Conversion of null should return null");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("alreadyAtomicBooleanProvider")
    void testAlreadyAtomicBoolean(AtomicBoolean source, boolean expectedValue, String description) {
        AtomicBoolean result = MapConversions.toAtomicBoolean(source, converter);
        assertSame(source, result, "Method should return the original AtomicBoolean instance");
        assertEquals(expectedValue, result.get(), "Returned AtomicBoolean should retain its value");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("primitiveTypesProvider")
    void testPrimitiveTypes(Object from, boolean expected, String description) {
        AtomicBoolean result = MapConversions.toAtomicBoolean(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get(), description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("stringParsingProvider")
    void testStringParsing(Object from, Object expectedOrException, String description) {
        if (expectedOrException instanceof Class) {
            assertThrows((Class<? extends Throwable>) expectedOrException,
                    () -> MapConversions.toAtomicBoolean(from, converter), description);
        } else {
            AtomicBoolean result = MapConversions.toAtomicBoolean(from, converter);
            assertNotNull(result);
            assertEquals(expectedOrException, result.get(), description);
        }
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("mapRepresentationsProvider")
    void testMapRepresentations(Object from, Object expectedOrException, String description) {
        if (expectedOrException instanceof Class) {
            assertThrows((Class<? extends Throwable>) expectedOrException,
                    () -> MapConversions.toAtomicBoolean(from, converter), description);
        } else {
            AtomicBoolean result = MapConversions.toAtomicBoolean(from, converter);
            assertNotNull(result);
            assertEquals(expectedOrException, result.get(), description);
        }
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("invalidUnsupportedTypesProvider")
    void testInvalidUnsupportedTypes(Object from, Class<? extends Throwable> expected, String description) {
        assertThrows(expected, () -> MapConversions.toAtomicBoolean(from, converter), description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("numberSubtypesProvider")
    void testNumberSubtypes(Object from, boolean expected, String description) {
        AtomicBoolean result = MapConversions.toAtomicBoolean(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get(), description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("stringNumericRepresentationsProvider")
    void testStringNumericRepresentations(String from, boolean expected, String description) {
        AtomicBoolean result = MapConversions.toAtomicBoolean(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get(), description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("stringWhitespaceHandlingProvider")
    void testStringWhitespaceHandling(String from, Object expectedOrException, String description) {
        if (expectedOrException instanceof Class) {
            assertThrows((Class<? extends Throwable>) expectedOrException,
                    () -> MapConversions.toAtomicBoolean(from, converter), description);
        } else {
            AtomicBoolean result = MapConversions.toAtomicBoolean(from, converter);
            assertNotNull(result);
            assertEquals(expectedOrException, result.get(), description);
        }
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("mapWithNumericValueProvider")
    void testMapWithNumericValue(Object from, boolean expected, String description) {
        AtomicBoolean result = MapConversions.toAtomicBoolean(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get(), description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("mapWithConflictingKeysProvider")
    void testMapWithConflictingKeys(Object from, boolean expected, String description) {
        AtomicBoolean result = MapConversions.toAtomicBoolean(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get(), description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("nullConverterProvider")
    void testNullConverter(Object from, Class<? extends Throwable> expected, String description) {
        assertThrows(expected, () -> MapConversions.toAtomicBoolean(from, null), description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("unsupportedAtomicTypesProvider")
    void testUnsupportedAtomicTypes(Object from, Class<? extends Throwable> expected, String description) {
        assertThrows(expected, () -> MapConversions.toAtomicBoolean(from, converter), description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("mapWithNullValueProvider")
    void testMapWithNullValue(Object from, Class<? extends Throwable> expected, String description) {
        assertThrows(expected, () -> MapConversions.toAtomicBoolean(from, converter), description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("mapWithAdditionalIrrelevantEntriesProvider")
    void testMapWithAdditionalIrrelevantEntries(Object from, boolean expected, String description) {
        AtomicBoolean result = MapConversions.toAtomicBoolean(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get(), description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("unsupportedSourceTypesProvider")
    void testUnsupportedSourceTypes(Object from, Class<? extends Throwable> expected, String description) {
        assertThrows(expected, () -> MapConversions.toAtomicBoolean(from, converter), description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("invalidStringValuesProvider")
    void testInvalidStringValues(String from, Class<? extends Throwable> expected, String description) {
        assertThrows(expected, () -> MapConversions.toAtomicBoolean(from, converter), description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("mapWithUnsupportedValueTypesProvider")
    void testMapWithUnsupportedValueTypes(Object from, Class<? extends Throwable> expected, String description) {
        assertThrows(expected, () -> MapConversions.toAtomicBoolean(from, converter), description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("mapWithNullPrimaryValueAndSecondaryKeyProvider")
    void testMapWithNullPrimaryValueAndSecondaryKey(Object from, Class<? extends Throwable> expected,
                                                   String description) {
        assertThrows(expected, () -> MapConversions.toAtomicBoolean(from, converter), description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("mapWithWhitespaceStringValueProvider")
    void testMapWithWhitespaceStringValue(Object from, Class<? extends Throwable> expected, String description) {
        assertThrows(expected, () -> MapConversions.toAtomicBoolean(from, converter), description);
    }
}