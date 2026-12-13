package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.CharBuffer;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class MapConversions_toFloat_Test {

    // the real Converter used for the tests
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Converter now has a no‑arg constructor (or a suitable default constructor).
        // Using the default constructor avoids the need to instantiate the abstract
        // ConverterOptions class.
//         converter = new Converter();
    }

//     private static Converter newConverter() {
//         // Fresh instance with default configuration.
//         return new Converter();
//     }

    private static Stream<Arguments> nullHandlingProvider() {
        return Stream.of(Arguments.of(null, null, null, null, "Both arguments null → null result"), Arguments.of(null, newConverter(), null, null, "Null source with valid converter → null result"));
    }

    private static Stream<Arguments> directNumberProvider() {
        return Stream.of(Arguments.of(Float.valueOf(12.34f), newConverter(), 12.34f, null, "Float instance returned unchanged"), Arguments.of(Double.valueOf(56.78), newConverter(), 56.78f, null, "Double narrowed to Float"), Arguments.of(Integer.valueOf(42), newConverter(), 42.0f, null, "Integer converted to Float"), Arguments.of(Long.valueOf(123456789L), newConverter(), 123456789.0f, null, "Long converted to Float (precision loss acceptable)"), Arguments.of(Short.valueOf((short) 7), newConverter(), 7.0f, null, "Short converted to Float"), Arguments.of(Byte.valueOf((byte) 3), newConverter(), 3.0f, null, "Byte converted to Float"));
    }

    private static Stream<Arguments> stringParsingProvider() {
        return Stream.of(Arguments.of("9.87", newConverter(), 9.87f, null, "Numeric string parsed to Float"), Arguments.of("   15.0  ", newConverter(), 15.0f, null, "String with whitespace trimmed and parsed"), Arguments.of("-3.14", newConverter(), -3.14f, null, "Negative numeric string parsed"), Arguments.of("NaN", newConverter(), Float.NaN, null, "\"NaN\" → Float.NaN"), Arguments.of("Infinity", newConverter(), Float.POSITIVE_INFINITY, null, "\"Infinity\" → Float.POSITIVE_INFINITY"), Arguments.of("not-a-number", newConverter(), null, NumberFormatException.class, "Non‑numeric string throws NFE"));
    }

    private static Stream<Arguments> mapValueExtractionProvider() {
        return Stream.of(Arguments.of(Map.of("value", 22.5f), newConverter(), 22.5f, null, "\"value\" key with Float"), Arguments.of(Map.of("_v", "33.3"), newConverter(), 33.3f, null, "\"_v\" key with numeric String"), Arguments.of(new LinkedHashMap<String, Object>() {

            {
                put("value", "44");
                put("_v", 55f);
            }
        }, newConverter(), 44.0f, null, "Both keys present → prefers \"value\""), Arguments.of(Map.of("other", 66.6f), newConverter(), null, null, "Map without recognized keys → null"), Arguments.of(Map.of("value", null), newConverter(), null, null, "Recognized key maps to null → null"));
    }

    private static Stream<Arguments> invalidTypesProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, newConverter(), null, ClassCastException.class, "Boolean cannot be converted → CCE"), Arguments.of(new Object(), newConverter(), null, ClassCastException.class, "Arbitrary Object → CCE"), Arguments.of(new StringBuilder("123.4"), newConverter(), 123.4f, null, "StringBuilder parsed to Float"));
    }

    private static Stream<Arguments> bigNumberProvider() {
        return Stream.of(Arguments.of(new BigDecimal("123.456"), newConverter(), 123.456f, null, "BigDecimal → Float"), Arguments.of(new BigInteger("987654321"), newConverter(), 987654321.0f, null, "BigInteger → Float"));
    }

    private static Stream<Arguments> mapValueAsNumberProvider() {
        return Stream.of(Arguments.of(Map.of("value", Integer.valueOf(7)), newConverter(), 7.0f, null, "\"value\" with Integer"), Arguments.of(Map.of("_v", new BigDecimal("45.6")), newConverter(), 45.6f, null, "\"_v\" with BigDecimal"));
    }

    private static Stream<Arguments> mapFallbackKeyProvider() {
        return Stream.of(Arguments.of(new LinkedHashMap<String, Object>() {

            {
                put("value", null);
                put("_v", "33.3");
            }
        }, newConverter(), 33.3f, null, "\"value\" null → fallback to \"_v\""), Arguments.of(new LinkedHashMap<String, Object>() {

            {
                put("value", null);
                put("_v", null);
            }
        }, newConverter(), null, null, "Both keys null → null"));
    }

    private static Stream<Arguments> mapInvalidValueProvider() {
        return Stream.of(Arguments.of(Map.of("value", "not-a-number"), newConverter(), null, NumberFormatException.class, "Non‑numeric String under \"value\" → NFE"), Arguments.of(Map.of("_v", "NaN"), newConverter(), Float.NaN, null, "\"NaN\" under \"_v\" → Float.NaN"), Arguments.of(Map.of("value", List.of(1, 2, 3)), newConverter(), null, ClassCastException.class, "List under recognized key → CCE"));
    }

    private static Stream<Arguments> specialFloatProvider() {
        return Stream.of(Arguments.of(Float.NaN, newConverter(), Float.NaN, null, "Float.NaN unchanged"), Arguments.of(Float.POSITIVE_INFINITY, newConverter(), Float.POSITIVE_INFINITY, null, "Float.POSITIVE_INFINITY unchanged"), Arguments.of(Double.NaN, newConverter(), Float.NaN, null, "Double.NaN → Float.NaN"), Arguments.of(Double.POSITIVE_INFINITY, newConverter(), Float.POSITIVE_INFINITY, null, "Double.POSITIVE_INFINITY → Float.POSITIVE_INFINITY"));
    }

    private static Stream<Arguments> numericEdgeCasesProvider() {
        return Stream.of(Arguments.of(Double.MAX_VALUE, newConverter(), Float.POSITIVE_INFINITY, null, "Double.MAX_VALUE → Float.POSITIVE_INFINITY"), Arguments.of(Double.MIN_VALUE, newConverter(), 0.0f, null, "Double.MIN_VALUE → 0.0f (underflow)"), Arguments.of("1e3", newConverter(), 1000.0f, null, "Scientific notation string parsed"), Arguments.of("+5.5", newConverter(), 5.5f, null, "Explicit plus sign parsed"), Arguments.of("00012.30", newConverter(), 12.3f, null, "Leading zeros parsed correctly"));
    }

    private static Stream<Arguments> charSequenceProvider() {
        return Stream.of(Arguments.of(new StringBuffer("22.2"), newConverter(), 22.2f, null, "StringBuffer parsed to Float"), Arguments.of(CharBuffer.wrap("-0.0"), newConverter(), -0.0f, null, "CharBuffer with -0.0 parsed"), Arguments.of(new StringBuilder("   "), newConverter(), null, NumberFormatException.class, "Whitespace‑only CharSequence → NFE"));
    }

    private static Stream<Arguments> emptyStringProvider() {
        return Stream.of(Arguments.of("", newConverter(), null, NumberFormatException.class, "Empty string → NFE"), Arguments.of("   ", newConverter(), null, NumberFormatException.class, "Spaces only → NFE"), Arguments.of("nan", newConverter(), null, NumberFormatException.class, "Lower‑case \"nan\" not recognized → NFE"));
    }

    private static Stream<Arguments> unsupportedTemporalProvider() {
        return Stream.of(Arguments.of(LocalDate.now(), newConverter(), null, ClassCastException.class, "LocalDate → CCE"), Arguments.of(LocalDateTime.now(), newConverter(), null, ClassCastException.class, "LocalDateTime → CCE"), Arguments.of(ZonedDateTime.now(), newConverter(), null, ClassCastException.class, "ZonedDateTime → CCE"), Arguments.of(Duration.ofHours(5), newConverter(), null, ClassCastException.class, "Duration → CCE"));
    }

    private static Stream<Arguments> unsupportedArrayProvider() {
        return Stream.of(Arguments.of(new int[] { 1, 2, 3 }, newConverter(), null, ClassCastException.class, "int[] → CCE"), Arguments.of(new byte[] { 10, 20 }, newConverter(), null, ClassCastException.class, "byte[] → CCE"));
    }

    /**
     * Centralised execution logic used by the parameterised tests.
     *
     * @param from       source object passed to {@code toFloat}
     * @param conv       Converter instance (may be {@code null})
     * @param expected   expected Float result (or {@code null})
     * @param exception  expected exception type (or {@code null} if no exception)
     */
    private void executeTest(Object from, Converter conv, Object expected, Class<? extends Throwable> exception) {
        if (exception != null) {
            assertThrows(exception, () -> MapConversions.toFloat(from, conv));
        } else {
            Float result = MapConversions.toFloat(from, conv);
            if (expected == null) {
                assertNull(result);
            } else if (expected instanceof Float) {
                Float exp = (Float) expected;
                if (Float.isNaN(exp)) {
                    assertTrue(Float.isNaN(result), "Result should be NaN");
                } else if (exp.equals(Float.POSITIVE_INFINITY) || exp.equals(Float.NEGATIVE_INFINITY)) {
                    assertEquals(exp, result);
                } else {
                    // Use a small delta for floating‑point comparison
                    assertEquals(exp, result, 0.000001f);
                }
            } else {
                fail("Unexpected expected value type: " + expected);
            }
        }
    }

    @Test
    void toFloat_usesValueKey_StringNumber() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "12.34");
        Float result = MapConversions.toFloat(map, converter);
        assertEquals(12.34f, result);
    }

    @Test
    void toFloat_usesVKey_NumericObject() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", 56.78d);
        Float result = MapConversions.toFloat(map, converter);
        assertEquals(56.78f, result);
    }

    @Test
    void toFloat_directConversion_String() {
        String source = "9.87";
        Float result = MapConversions.toFloat(source, converter);
        assertEquals(9.87f, result);
    }

    @Test
    void toFloat_directConversion_Number() {
        Double source = 3.1415;
        Float result = MapConversions.toFloat(source, converter);
        assertEquals(3.1415f, result);
    }

    @Test
    void toFloat_nullSource_returnsNull() {
        assertNull(MapConversions.toFloat(null, converter));
    }

    @Test
    void toFloat_invalidString_throwsNumberFormatException() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "not-a-number");
        assertThrows(NumberFormatException.class, () -> MapConversions.toFloat(map, converter));
    }

    @Test
    void toFloat_invalidType_throwsClassCastException() {
        Boolean source = Boolean.TRUE;
        assertThrows(ClassCastException.class, () -> MapConversions.toFloat(source, converter));
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("nullHandlingProvider")
    void testNullHandling(Object from, Converter conv, Object expected, Class<? extends Throwable> exception, String description) {
        executeTest(from, conv, expected, exception);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("directNumberProvider")
    void testDirectNumberConversion(Object from, Converter conv, Float expected, Class<? extends Throwable> exception, String description) {
        executeTest(from, conv, expected, exception);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("stringParsingProvider")
    void testStringParsing(Object from, Converter conv, Object expected, Class<? extends Throwable> exception, String description) {
        executeTest(from, conv, expected, exception);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("mapValueExtractionProvider")
    void testMapValueExtraction(Object from, Converter conv, Object expected, Class<? extends Throwable> exception, String description) {
        executeTest(from, conv, expected, exception);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("invalidTypesProvider")
    void testInvalidOrUnsupportedTypes(Object from, Converter conv, Object expected, Class<? extends Throwable> exception, String description) {
        executeTest(from, conv, expected, exception);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("bigNumberProvider")
    void testBigNumberConversion(Object from, Converter conv, Float expected, Class<? extends Throwable> exception, String description) {
        executeTest(from, conv, expected, exception);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("mapValueAsNumberProvider")
    void testMapValueAsNumber(Object from, Converter conv, Float expected, Class<? extends Throwable> exception, String description) {
        executeTest(from, conv, expected, exception);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("mapFallbackKeyProvider")
    void testMapFallbackKeyHandling(Object from, Converter conv, Object expected, Class<? extends Throwable> exception, String description) {
        executeTest(from, conv, expected, exception);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("mapInvalidValueProvider")
    void testMapInvalidValueHandling(Object from, Converter conv, Object expected, Class<? extends Throwable> exception, String description) {
        executeTest(from, conv, expected, exception);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("specialFloatProvider")
    void testSpecialFloatValues(Object from, Converter conv, Object expected, Class<? extends Throwable> exception, String description) {
        executeTest(from, conv, expected, exception);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("numericEdgeCasesProvider")
    void testNumericEdgeCases(Object from, Converter conv, Object expected, Class<? extends Throwable> exception, String description) {
        executeTest(from, conv, expected, exception);
    }

    @Test
    void testNullConverterThrowsNPE() {
        Integer source = Integer.valueOf(10);
        assertThrows(NullPointerException.class, () -> MapConversions.toFloat(source, null));
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("charSequenceProvider")
    void testCharSequenceVariations(Object from, Converter conv, Object expected, Class<? extends Throwable> exception, String description) {
        executeTest(from, conv, expected, exception);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("emptyStringProvider")
    void testEmptyOrWhitespaceStrings(Object from, Converter conv, Object expected, Class<? extends Throwable> exception, String description) {
        executeTest(from, conv, expected, exception);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("unsupportedTemporalProvider")
    void testUnsupportedTemporalTypes(Object from, Converter conv, Object expected, Class<? extends Throwable> exception, String description) {
        executeTest(from, conv, expected, exception);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("unsupportedArrayProvider")
    void testUnsupportedArrayTypes(Object from, Converter conv, Object expected, Class<? extends Throwable> exception, String description) {
        executeTest(from, conv, expected, exception);
    }

    @Test
    void testMapFirstKeyInvalidNumeric() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("value", "not-a-number");
        map.put("_v", "33.3");
        assertThrows(NumberFormatException.class, () -> MapConversions.toFloat(map, newConverter()));
    }

    @Test
    void testMapFallbackInvalidNumeric() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("value", null);
        map.put("_v", "bad-number");
        assertThrows(NumberFormatException.class, () -> MapConversions.toFloat(map, newConverter()));
    }

    @Test
    void testMapKeyBlankCharSequence() {
        Map<String, Object> map = Map.of("value", new StringBuilder("   "));
        assertThrows(NumberFormatException.class, () -> MapConversions.toFloat(map, newConverter()));
    }

    @Test
    void testCharSequenceWithComma() {
        assertThrows(NumberFormatException.class, () -> MapConversions.toFloat("1,234", newConverter()));
    }
}