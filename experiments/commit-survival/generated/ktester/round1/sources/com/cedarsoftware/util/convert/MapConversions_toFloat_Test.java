package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapConversions_toFloat_Test {

    /**
     * The {@link Converter} used for all test cases.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter now requires a ConverterOptions instance.
        // Using a default options object provides the standard behaviour.
//         converter = new Converter(new ConverterOptions());
    }

    static Stream<Arguments> validDirectNumericProvider() {
        return Stream.of(Arguments.of(1.23f, 1.23f, "When `from` is a Float instance the method should return the same Float value."), Arguments.of(2.5d, 2.5f, "When `from` is a Double the value should be converted to Float (lossless for this magnitude)."), Arguments.of(3, 3.0f, "When `from` is an Integer the method should return a Float representation of the integer."), Arguments.of(1234567890123456789L, 1.2345679e+18f, "When `from` is a Long the method should convert it to Float (possible precision loss is acceptable)."));
    }

    static Stream<Arguments> validStringParsingProvider() {
        return Stream.of(Arguments.of("4.56", 4.56f, "A numeric String should be parsed and returned as a Float."), Arguments.of("   7.89   ", 7.89f, "String with surrounding whitespace should be trimmed and parsed to Float."));
    }

    static Stream<Arguments> validMapExtractionProvider() {
        Map<String, Object> map1 = new HashMap<>();
        map1.put("value", 5.55);
        Map<String, Object> map2 = new HashMap<>();
        map2.put("_v", "6.66");
        Map<String, Object> inner = new HashMap<>();
        inner.put("value", 8.88);
        Map<String, Object> map3 = new HashMap<>();
        map3.put("outer", inner);
        return Stream.of(Arguments.of(map1, 5.55f, "Map containing key \"value\" with a numeric value should be extracted and returned as Float."), Arguments.of(map2, 6.66f, "Map containing the shortcut key \"_v\" with a String value should be parsed to Float."), Arguments.of(map3, 8.88f, "Nested map where the inner map holds the key \"value\" – the conversion logic should walk the key‑sets until it finds a convertible entry."));
    }

    static Stream<Arguments> nullAndEmptyProvider() {
        return Stream.of(Arguments.of(null, null, "When `from` is null the method should return null rather than throwing an exception."), Arguments.of(Collections.emptyMap(), null, "An empty map does not contain any recognizable keys; conversion should result in null."));
    }

    static Stream<Arguments> invalidStringAndBooleanProvider() {
        return Stream.of(Arguments.of("not-a-number", NumberFormatException.class, "A non‑numeric String cannot be parsed to Float and should cause NumberFormatException."), Arguments.of(true, ClassCastException.class, "A Boolean value is not convertible to Float; the method is expected to throw a ClassCastException (or a similar conversion exception)."), Arguments.of(Collections.singletonMap("value", "still-not-a-number"), NumberFormatException.class, "Map contains a key \"value\" but the associated value is a non‑numeric String; conversion should fail with NumberFormatException."));
    }

    static Stream<Arguments> validAdditionalNumericProvider() {
        Byte byteVal = (byte) 127;
        Short shortVal = (short) 32000;
        Map<String, Object> bigDecimalMap = new HashMap<>();
        bigDecimalMap.put("bigDecimal", "12345.6789");
        Map<String, Object> wrapperBD = new HashMap<>();
        wrapperBD.put("value", bigDecimalMap);
        Map<String, Object> bigIntegerMap = new HashMap<>();
        bigIntegerMap.put("bigInteger", "9876543210");
        Map<String, Object> wrapperBI = new HashMap<>();
        wrapperBI.put("value", bigIntegerMap);
        Map<String, Object> atomicIntMap = new HashMap<>();
        atomicIntMap.put("atomicInteger", 42);
        Map<String, Object> wrapperAI = new HashMap<>();
        wrapperAI.put("value", atomicIntMap);
        Map<String, Object> atomicLongMap = new HashMap<>();
        atomicLongMap.put("atomicLong", 1234567890123L);
        Map<String, Object> wrapperAL = new HashMap<>();
        wrapperAL.put("value", atomicLongMap);
        return Stream.of(Arguments.of(byteVal, 127.0f, "Byte value (autoboxed) should be converted to Float without loss."), Arguments.of(shortVal, 32000.0f, "Short value (autoboxed) should be converted to Float."), Arguments.of(wrapperBD, 12345.6789f, "Map containing a BigDecimal (as a String) under the key \"value\" should be parsed to Float."), Arguments.of(wrapperBI, 9876543210.0f, "Map containing a BigInteger (as a String) under the key \"value\" should be converted to Float (possible precision loss)."), Arguments.of(wrapperAI, 42.0f, "Map containing an AtomicInteger under the key \"value\" should be converted to Float."), Arguments.of(wrapperAL, 1.2355679e+12f, "Map containing an AtomicLong under the key \"value\" should be converted to Float (precision loss acceptable)."));
    }

    static Stream<Arguments> validEpochExtractionProvider() {
        Map<String, Object> map1 = new HashMap<>();
        map1.put("epochMillis", 1609459200000L);
        Map<String, Object> innerDate = new HashMap<>();
        innerDate.put("epochMillis", 123456789L);
        Map<String, Object> map2 = new HashMap<>();
        map2.put("date", innerDate);
        Map<String, Object> innerTime = new HashMap<>();
        innerTime.put("epochMillis", 987654321L);
        Map<String, Object> map3 = new HashMap<>();
        map3.put("time", innerTime);
        return Stream.of(Arguments.of(map1, 1609459200000.0f, "Map with key \"epochMillis\" should be interpreted as milliseconds since epoch and returned as Float."), Arguments.of(map2, 123456789.0f, "Nested map where inner map holds \"epochMillis\" should be extracted and converted to Float."), Arguments.of(map3, 987654321.0f, "Map with key \"time\" containing an \"epochMillis\" entry should be converted to Float."));
    }

    static Stream<Arguments> validSpecialFloatStringsProvider() {
        return Stream.of(Arguments.of("NaN", "NaN", "String \"NaN\" should be parsed to Float.NaN."), Arguments.of("+Infinity", "Infinity", "String \"+Infinity\" should be parsed to Float.POSITIVE_INFINITY."), Arguments.of("-Infinity", "-Infinity", "String \"-Infinity\" should be parsed to Float.NEGATIVE_INFINITY."), // scientific notation – expected value is a Float, not a String marker
        Arguments.of("1.23e4", 12300.0f, "Scientific notation string should be parsed correctly to Float."));
    }

    static Stream<Arguments> mapKeyPrecedenceProvider() {
        Map<String, Object> map1 = new HashMap<>();
        map1.put("value", 9.99);
        map1.put("_v", 1.11);
        Map<String, Object> map2 = new HashMap<>();
        map2.put("_v", "2.22");
        map2.put("value", null);
        return Stream.of(Arguments.of(map1, 9.99f, "When both \"value\" and \"_v\" are present, \"value\" takes priority."), Arguments.of(map2, 2.22f, "\"value\" is null, so converter falls back to \"_v\"."));
    }

    static Stream<Arguments> nullOrEmptyInsideMapProvider() {
        Map<String, Object> mapWithNull = new HashMap<>();
        mapWithNull.put("value", null);
        Map<String, Object> mapWithEmptyString = new HashMap<>();
        mapWithEmptyString.put("_v", "");
        return Stream.of(Arguments.of(mapWithNull, null, "Map key \"value\" exists but its value is null – method should return null."), Arguments.of(mapWithEmptyString, NumberFormatException.class, "Empty string under \"_v\" cannot be parsed and should raise NumberFormatException."));
    }

    static Stream<Arguments> invalidUnsupportedSourceProvider() {
        Map<String, Object> mapBool = new HashMap<>();
        mapBool.put("value", true);
        Map<String, Object> mapNested = new HashMap<>();
        mapNested.put("value", new HashMap<>());
        return Stream.of(Arguments.of(new int[] { 1, 2, 3 }, ClassCastException.class, "Array input is not convertible to Float and should trigger a ClassCastException."), Arguments.of(mapBool, ClassCastException.class, "Map contains a Boolean under \"value\" – conversion to Float is not defined and should throw ClassCastException."), Arguments.of(mapNested, ClassCastException.class, "Map contains a nested map under \"value\" – not a numeric representation, should raise ClassCastException."));
    }

    /**
     * Executes the conversion and asserts the result when an actual value is expected.
     */
    private void executeConversionAndAssert(Object from, Object expected, String description) {
        Float result;
        if (from instanceof Map) {
            result = MapConversions.toFloat(from, converter);
        } else {
            // For non‑Map sources we rely on the generic Converter.
            result = converter.convert(from, Float.class);
        }
        if (expected == null) {
            assertNull(result, description);
        } else {
            assertNotNull(result, description);
            float expectedFloat = ((Number) expected).floatValue();
            assertEquals(expectedFloat, result, 0.00001f, description);
        }
    }

    /**
     * Executes the conversion and asserts that the expected exception is thrown.
     */
    private void executeConversionAndAssertException(Object from, Class<? extends Throwable> exceptionClass, String description) {
        if (from instanceof Map) {
            assertThrows(exceptionClass, () -> MapConversions.toFloat(from, converter), description);
        } else {
            assertThrows(exceptionClass, () -> converter.convert(from, Float.class), description);
        }
    }

    @Test
    void toFloat_givenFloat_returnsSameInstance() {
        Float source = 12.34f;
        Float result = MapConversions.toFloat(source, converter);
        assertSame(source, result, "When the source is already a Float it should be returned unchanged");
    }

    @Test
    void toFloat_givenInteger_isConvertedToFloat() {
        Integer source = 42;
        Float result = MapConversions.toFloat(source, converter);
        assertNotNull(result);
        assertEquals(42.0f, result);
    }

    @Test
    void toFloat_givenString_isParsedAsFloat() {
        String source = "3.1415";
        Float result = MapConversions.toFloat(source, converter);
        assertNotNull(result);
        assertEquals(3.1415f, result);
    }

    @Test
    void toFloat_givenMapWithValueNumber_isConverted() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", 7);
        Float result = MapConversions.toFloat(map, converter);
        assertNotNull(result);
        assertEquals(7.0f, result);
    }

    @Test
    void toFloat_givenMapWithValueString_isParsed() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "9.81");
        Float result = MapConversions.toFloat(map, converter);
        assertNotNull(result);
        assertEquals(9.81f, result);
    }

    @Test
    void toFloat_givenNull_returnsNull() {
        Float result = MapConversions.toFloat(null, converter);
        assertNull(result, "Conversion of null should yield null for reference types");
    }

    @Test
    void toFloat_givenUnsupportedType_throwsException() {
        Object unsupported = new Object();
        assertThrows(RuntimeException.class, () -> MapConversions.toFloat(unsupported, converter));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{2}")
    @MethodSource("validDirectNumericProvider")
    void toFloat_validDirectNumeric(Object from, Object expected, String description) {
        executeConversionAndAssert(from, expected, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{2}")
    @MethodSource("validStringParsingProvider")
    void toFloat_validStringParsing(Object from, Object expected, String description) {
        executeConversionAndAssert(from, expected, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{2}")
    @MethodSource("validMapExtractionProvider")
    void toFloat_validMapExtraction(Object from, Object expected, String description) {
        executeConversionAndAssert(from, expected, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{2}")
    @MethodSource("nullAndEmptyProvider")
    void toFloat_nullAndEmpty(Object from, Object expected, String description) {
        executeConversionAndAssert(from, expected, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{2}")
    @MethodSource("invalidStringAndBooleanProvider")
    void toFloat_invalidStringAndBoolean(Object from, Class<? extends Throwable> expectedException, String description) {
        executeConversionAndAssertException(from, expectedException, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{2}")
    @MethodSource("validAdditionalNumericProvider")
    void toFloat_validAdditionalNumeric(Object from, Object expected, String description) {
        executeConversionAndAssert(from, expected, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{2}")
    @MethodSource("validEpochExtractionProvider")
    void toFloat_validEpochExtraction(Object from, Object expected, String description) {
        executeConversionAndAssert(from, expected, description);
    }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{2}")
//     @MethodSource("validSpecialFloatStringsProvider")
//     void toFloat_validSpecialFloatStrings(Object from, String expectedSpecial, String description) {
//         Float result = MapConversions.toFloat(from, converter);
//         assertNotNull(result, "Result should not be null for special Float strings.");
//         if (expectedSpecial instanceof String) {
//             switch((String) expectedSpecial) {
//                 case "NaN":
//                     assertTrue(Float.isNaN(result), "Expected Float.NaN");
//                     break;
//                 case "Infinity":
//                     assertEquals(Float.POSITIVE_INFINITY, result, "Expected Float.POSITIVE_INFINITY");
//                     break;
//                 case "-Infinity":
//                     assertEquals(Float.NEGATIVE_INFINITY, result, "Expected Float.NEGATIVE_INFINITY");
//                     break;
//                 default:
//                     fail("Unexpected special expected value: " + expectedSpecial);
//             }
//         } else {
//             // expectedSpecial is a Float (scientific notation case)
//             float expected = ((Number) expectedSpecial).floatValue();
//             assertEquals(expected, result, 0.00001f, description);
//         }
//     }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{2}")
    @MethodSource("mapKeyPrecedenceProvider")
    void toFloat_mapKeyPrecedence(Object from, Object expected, String description) {
        executeConversionAndAssert(from, expected, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{2}")
    @MethodSource("nullOrEmptyInsideMapProvider")
    void toFloat_nullOrEmptyInsideMap(Object from, Object expected, String description) {
        if (expected instanceof Class) {
            //noinspection unchecked
            executeConversionAndAssertException(from, (Class<? extends Throwable>) expected, description);
        } else {
            executeConversionAndAssert(from, expected, description);
        }
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{2}")
    @MethodSource("invalidUnsupportedSourceProvider")
    void toFloat_invalidUnsupportedSource(Object from, Class<? extends Throwable> expectedException, String description) {
        executeConversionAndAssertException(from, expectedException, description);
    }

    // -----------------------------------------------------------------
    @Test
    void toFloat_nullConverter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> MapConversions.toFloat(3.14, null));
    }
}