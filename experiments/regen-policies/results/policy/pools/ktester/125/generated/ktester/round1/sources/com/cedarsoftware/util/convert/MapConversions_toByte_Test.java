package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapConversions_toByte_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the test tidy
        converter = null;
    }

    private static Stream<Arguments> directByteProvider() {
        return Stream.of(// primitive byte (autoboxed) – the method receives an Object, so we pass a Byte
        Arguments.of(Byte.valueOf((byte) 5), Byte.valueOf((byte) 5)), Arguments.of(Byte.valueOf((byte) 7), Byte.valueOf((byte) 7)));
    }

    private static Stream<Arguments> numberConversionProvider() {
        return Stream.of(// 100 fits
        Arguments.of(Integer.valueOf(100), Byte.valueOf((byte) 100)), // 200 -> -56 (200 - 256)
        Arguments.of(Integer.valueOf(200), Byte.valueOf((byte) -56)), Arguments.of(Long.valueOf(123L), Byte.valueOf((byte) 123)), Arguments.of(Short.valueOf((short) -100), Byte.valueOf((byte) -100)), // 12.9 → 12 (truncation)
        Arguments.of(Double.valueOf(12.9), Byte.valueOf((byte) 12)), // 200.0 → -56 (narrowing)
        Arguments.of(Double.valueOf(200.0), Byte.valueOf((byte) -56)), // BigDecimal truncates fractional part
        Arguments.of(new BigDecimal("123.45"), Byte.valueOf((byte) 123)), // 256 → 0 (256 mod 256)
        Arguments.of(new BigInteger("256"), Byte.valueOf((byte) 0)));
    }

    private static Stream<Arguments> stringNumericProvider() {
        return Stream.of(Arguments.of("42", Byte.valueOf((byte) 42)), Arguments.of("-128", Byte.valueOf((byte) -128)), // leading/trailing spaces
        Arguments.of("  7 ", Byte.valueOf((byte) 7)), // explicit plus sign
        Arguments.of("+8", Byte.valueOf((byte) 8)));
    }

    private static Stream<Arguments> stringNonNumericProvider() {
        return Stream.of(Arguments.of("abc", NumberFormatException.class), // out‑of‑range for string parsing
        Arguments.of("200", NumberFormatException.class), Arguments.of("", NumberFormatException.class), Arguments.of("   ", NumberFormatException.class), Arguments.of("12a", NumberFormatException.class));
    }

    private static Stream<Arguments> stringBuilderProvider() {
        return Stream.of(Arguments.of(new StringBuilder("9"), Byte.valueOf((byte) 9)), Arguments.of(new StringBuffer("10"), Byte.valueOf((byte) 10)));
    }

    private static Stream<Arguments> stringBuilderNonNumericProvider() {
        return Stream.of(Arguments.of(new StringBuilder("abc"), NumberFormatException.class), Arguments.of(new StringBuffer("9x"), NumberFormatException.class));
    }

    private static Stream<Arguments> mapStandardKeyProvider() {
        return Stream.of(Arguments.of(Collections.singletonMap("value", 7), Byte.valueOf((byte) 7)), Arguments.of(Collections.singletonMap("value", "15"), Byte.valueOf((byte) 15)), // both keys present – “value” wins
        Arguments.of(new HashMap<String, Object>() {

            {
                put("value", 20);
                put("_v", 30);
            }
        }, Byte.valueOf((byte) 20)), // numeric overflow handling (300 → 44)
        Arguments.of(Collections.singletonMap("value", 300), Byte.valueOf((byte) 44)), // null value should produce null
        Arguments.of(Collections.singletonMap("value", null), null));
    }

    private static Stream<Arguments> mapShortKeyProvider() {
        return Stream.of(Arguments.of(Collections.singletonMap("_v", 9), Byte.valueOf((byte) 9)), Arguments.of(Collections.singletonMap("_v", "9"), Byte.valueOf((byte) 9)));
    }

    private static Stream<Arguments> unsupportedSourceProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE), // Character
        Arguments.of('A'), Arguments.of(new Date()), Arguments.of(new int[] { 1, 2, 3 }));
    }

    private static Stream<Arguments> specialNumericProvider() {
        return Stream.of(Arguments.of(Double.NaN), Arguments.of(Double.POSITIVE_INFINITY), Arguments.of(Double.NEGATIVE_INFINITY));
    }

    /**
     * Verify that a map containing a string representation of a number under the
     * {@code "_v"} key is correctly converted to a {@link Byte}.
     */
    @Test
    void toByte_fromMapWithStringValue() {
        // GIVEN
        Map<String, Object> source = new HashMap<>();
        // "_v" key with a numeric string
        source.put(MapConversions.V, "123");
        // WHEN
        Byte result = MapConversions.toByte(source, converter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(Byte.valueOf((byte) 123), result);
    }

    /**
     * Verify that a map containing a numeric {@link Integer} under the {@code "_v"} key
     * is correctly converted to a {@link Byte}.
     */
    @Test
    void toByte_fromMapWithIntegerValue() {
        // GIVEN
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.V, Integer.valueOf(42));
        // WHEN
        Byte result = MapConversions.toByte(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(Byte.valueOf((byte) 42), result);
    }

    /**
     * Verify that a map containing a {@code null} value for the special key results
     * in a {@code null} return value (the Converter follows the “null returns null”
     * contract for object target types).
     */
    @Test
    void toByte_fromMapWithNullValue() {
        // GIVEN
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.V, null);
        // WHEN
        Byte result = MapConversions.toByte(source, converter);
        // THEN
        assertNull(result, "Result should be null when the map value is null");
    }

    /**
     * Verify that a map which does not contain the special key returns {@code null}.
     */
    @Test
    void toByte_fromMapMissingKey() {
        // GIVEN
        Map<String, Object> source = new HashMap<>();
        source.put("someOtherKey", "99");
        // WHEN
        Byte result = MapConversions.toByte(source, converter);
        // THEN
        assertNull(result, "Result should be null when the expected key is absent");
    }

    @ParameterizedTest(name = "[{index}] Direct Byte / primitive byte: {0}")
    @MethodSource("directByteProvider")
    void toByte_directByte(Object from, Byte expected) {
        Byte result = MapConversions.toByte(from, converter);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] Number conversion: {0} → {1}")
    @MethodSource("numberConversionProvider")
    void toByte_numberConversion(Number from, Byte expected) {
        Byte result = MapConversions.toByte(from, converter);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] String numeric conversion: \"{0}\" → {1}")
    @MethodSource("stringNumericProvider")
    void toByte_stringNumeric(String from, Byte expected) {
        Byte result = MapConversions.toByte(from, converter);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] String non‑numeric should throw {1}: \"{0}\"")
    @MethodSource("stringNonNumericProvider")
    void toByte_stringNonNumeric(String from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toByte(from, converter));
    }

    @ParameterizedTest(name = "[{index}] StringBuilder / StringBuffer numeric: {0} → {1}")
    @MethodSource("stringBuilderProvider")
    void toByte_stringBuilder(Object from, Byte expected) {
        Byte result = MapConversions.toByte(from, converter);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] StringBuilder / StringBuffer non‑numeric throws {1}")
    @MethodSource("stringBuilderNonNumericProvider")
    void toByte_stringBuilderNonNumeric(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toByte(from, converter));
    }

    @ParameterizedTest(name = "[{index}] Map with key \"value\": {0}")
    @MethodSource("mapStandardKeyProvider")
    void toByte_mapStandardKey(Map<String, Object> map, Byte expected) {
        Byte result = MapConversions.toByte(map, converter);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] Map with short key \"_v\": {0}")
    @MethodSource("mapShortKeyProvider")
    void toByte_mapShortKey(Map<String, Object> map, Byte expected) {
        Byte result = MapConversions.toByte(map, converter);
        assertEquals(expected, result);
    }

//     @Test
//     void toByte_mapMissingKeysShouldThrowConversionException() {
//         Map<String, Object> empty = new HashMap<>();
//         assertThrows(ConversionException.class, () -> MapConversions.toByte(empty, converter));
//     }

//     @Test
//     void toByte_mapValueNonConvertibleShouldThrowConversionException() {
//         Map<String, Object> map = Collections.singletonMap("value", List.of(1, 2, 3));
//         assertThrows(ConversionException.class, () -> MapConversions.toByte(map, converter));
//     }

//     @Test
//     void toByte_mapNestedMapShouldThrowConversionException() {
//         Map<String, Object> inner = Collections.singletonMap("inner", 5);
//         Map<String, Object> map = Collections.singletonMap("value", inner);
//         assertThrows(ConversionException.class, () -> MapConversions.toByte(map, converter));
//     }

    @Test
    void toByte_mapNonNumericStringShouldThrowNumberFormatException() {
        Map<String, Object> map = Collections.singletonMap("value", "xyz");
        assertThrows(NumberFormatException.class, () -> MapConversions.toByte(map, converter));
    }

    @Test
    void toByte_nullSourceReturnsNull() {
        assertNull(MapConversions.toByte(null, converter));
    }

    @Test
    void toByte_nullConverterThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toByte("5", null));
    }

//     @ParameterizedTest(name = "[{index}] Unsupported source {0} should throw ConversionException")
//     @MethodSource("unsupportedSourceProvider")
//     void toByte_unsupportedSources(Object from) {
//         assertThrows(ConversionException.class, () -> MapConversions.toByte(from, converter));
//     }

//     @ParameterizedTest(name = "[{index}] Special numeric values ({0}) should throw ConversionException")
//     @MethodSource("specialNumericProvider")
//     void toByte_specialNumericValues(Object from) {
//         assertThrows(ConversionException.class, () -> MapConversions.toByte(from, converter));
//     }
}