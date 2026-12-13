package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;

class MapConversions_toBigInteger_Test {

    /**
     * The Converter used for all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

//     static Stream<Arguments> validDirectTypesProvider() {
//         return Stream.of(// Already a BigInteger – should be returned unchanged.
//         Arguments.of(new BigInteger("12345678901234567890"), new BigInteger("12345678901234567890")), // Long → BigInteger
//         Arguments.of(Long.valueOf(9876543210L), BigInteger.valueOf(9876543210L)), // Numeric string with minus sign
//         Arguments.of("-112233445566778899", new BigInteger("-112233445566778899")));
//     }

//     static Stream<Arguments> validMapBasedProvider() {
//         return Stream.of(// Map with key "value" and a numeric Long
//         Arguments.of(Map.of(MapConversions.VALUE, 55555L), BigInteger.valueOf(55555L)), // Map with key "value" and a numeric String
//         Arguments.of(Map.of(MapConversions.VALUE, "777777777777777777777"), new BigInteger("777777777777777777777")), // Map with mostSigBits / leastSigBits (UUID style)
//         Arguments.of(Map.of(MapConversions.MOST_SIG_BITS, 0x12345678L, MapConversions.LEAST_SIG_BITS, 0x9ABCDEFL), new BigInteger("123456789ABCDEF", 16)), // Map with epochMillis
//         Arguments.of(Map.of(MapConversions.EPOCH_MILLIS, 1609459200000L), BigInteger.valueOf(1609459200000L)), // Map with nanos
//         Arguments.of(Map.of(MapConversions.NANOS, 123456789L), BigInteger.valueOf(123456789L)), // Map where "value" holds an AtomicInteger
//         Arguments.of(Map.of(MapConversions.VALUE, new AtomicInteger(42)), BigInteger.valueOf(42L)));
//     }

//     static Stream<Arguments> validOtherNumericProvider() {
//         return Stream.of(Arguments.of(new AtomicLong(12345L), BigInteger.valueOf(12345L)), Arguments.of(new BigDecimal("12345678901234567890.0"), new BigInteger("12345678901234567890")), Arguments.of(Double.valueOf(12345.0), BigInteger.valueOf(12345L)), Arguments.of(Float.valueOf(-9876.0f), BigInteger.valueOf(-9876L)));
//     }

//     static Stream<Arguments> boundaryValuesProvider() {
//         return Stream.of(Arguments.of(Long.MAX_VALUE, BigInteger.valueOf(Long.MAX_VALUE)), Arguments.of(Long.MIN_VALUE, BigInteger.valueOf(Long.MIN_VALUE)), Arguments.of(new BigInteger("0"), BigInteger.ZERO));
//     }

//     static Stream<Arguments> illegalArgumentProvider() {
//         // Map.of does not allow null values, so we build the maps manually.
//         Map<String, Object> emptyMap = Collections.emptyMap();
//         Map<String, Object> unknownKeyMap = Map.of("unknownKey", 123);
//         Map<String, Object> nullValueMap = new HashMap<>();
//         nullValueMap.put(MapConversions.VALUE, null);
//         Map<String, Object> malformedMostSigBitsMap = new HashMap<>();
//         malformedMostSigBitsMap.put(MapConversions.MOST_SIG_BITS, "0xGHIJKL");
//         malformedMostSigBitsMap.put(MapConversions.LEAST_SIG_BITS, 0L);
//         Map<String, Object> nullLeastSigBitsMap = new HashMap<>();
//         nullLeastSigBitsMap.put(MapConversions.MOST_SIG_BITS, 0x12345678L);
//         nullLeastSigBitsMap.put(MapConversions.LEAST_SIG_BITS, null);
//         Map<String, Object> epochMillisNonNumericMap = Map.of(MapConversions.EPOCH_MILLIS, "notANumber");
//         Map<String, Object> nanosNonNumericMap = Map.of(MapConversions.NANOS, "abc123");
//         Map<String, Object> booleanValueMap = Map.of(MapConversions.VALUE, Boolean.FALSE);
//         return Stream.of(Arguments.of(emptyMap), Arguments.of(unknownKeyMap), Arguments.of(nullValueMap), Arguments.of(malformedMostSigBitsMap), Arguments.of(nullLeastSigBitsMap), Arguments.of(epochMillisNonNumericMap), Arguments.of(nanosNonNumericMap), Arguments.of(booleanValueMap), // Empty string (treated as invalid numeric input)
//         Arguments.of(""));
//     }

//     static Stream<Arguments> numberFormatProvider() {
//         return Stream.of(// Map with value non‑numeric string
//         Arguments.of(Map.of(MapConversions.VALUE, "notANumber")), // String with only whitespace
//         Arguments.of("   "), // Empty string
//         Arguments.of(""));
//     }

//     static Stream<Arguments> conversionExceptionProvider() {
//         return Stream.of(// Boolean source (unsupported)
//         Arguments.of(Boolean.TRUE), // int array (unsupported)
//         Arguments.of(new int[] { 1, 2, 3 }), // Empty list (unsupported)
//         Arguments.of(Collections.emptyList()), // Double.NaN (non‑integral)
//         Arguments.of(Double.NaN), // Double.POSITIVE_INFINITY (non‑integral)
//         Arguments.of(Double.POSITIVE_INFINITY), // BigDecimal with fractional part
//         Arguments.of(new BigDecimal("12345.678")));
//     }

    /**
     * Verify that a map containing the special key {@code "_v"} with a numeric string
     * is correctly converted to a {@link BigInteger}.
     */
    @Test
    void toBigInteger_FromMapWithUnderscoreV_ReturnsBigInteger() {
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.V, "12345678901234567890");
        BigInteger result = converter.convert(source, BigInteger.class);
        assertNotNull(result);
        assertEquals(new BigInteger("12345678901234567890"), result);
    }

    /**
     * Verify that a map containing the generic {@code "value"} key with a numeric
     * {@link Number} is correctly converted to a {@link BigInteger}.
     */
    @Test
    void toBigInteger_FromMapWithValueKey_ReturnsBigInteger() {
        Map<String, Object> source = new HashMap<>();
        source.put("value", 987654321L);
        BigInteger result = converter.convert(source, BigInteger.class);
        assertNotNull(result);
        assertEquals(BigInteger.valueOf(987654321L), result);
    }

    /**
     * When the source object is already a {@link BigInteger}, the conversion should
     * simply return the same instance (or an equal value).
     */
    @Test
    void toBigInteger_FromBigInteger_ReturnsSameValue() {
        BigInteger original = new BigInteger("112233445566778899");
        BigInteger result = converter.convert(original, BigInteger.class);
        assertNotNull(result);
        assertEquals(original, result);
    }

    /**
     * A {@code null} source should result in {@code null} for object return types.
     */
    @Test
    void toBigInteger_NullSource_ReturnsNull() {
        BigInteger result = converter.convert(null, BigInteger.class);
        assertNull(result);
    }

    /**
     * If the map contains a non‑numeric string the conversion should fail with a
     * {@link NumberFormatException}. This confirms that the underlying conversion
     * logic is exercised.
     */
    @Test
    void toBigInteger_FromMapWithInvalidString_ThrowsNumberFormatException() {
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.V, "not-a-number");
        assertThrows(NumberFormatException.class, () -> converter.convert(source, BigInteger.class));
    }

//     @ParameterizedTest(name = "[{index}] Direct type: {1}")
//     @MethodSource("validDirectTypesProvider")
//     void toBigInteger_ValidDirectTypes(Object from, BigInteger expected) {
//         BigInteger result = converter.convert(from, BigInteger.class);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] Map based: {1}")
//     @MethodSource("validMapBasedProvider")
//     void toBigInteger_ValidMapBasedRepresentations(Map<String, Object> map, BigInteger expected) {
//         BigInteger result = converter.convert(map, BigInteger.class);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] Other numeric types")
//     @MethodSource("validOtherNumericProvider")
//     void toBigInteger_ValidOtherNumericTypes(Object from, BigInteger expected) {
//         BigInteger result = converter.convert(from, BigInteger.class);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] Boundary values")
//     @MethodSource("boundaryValuesProvider")
//     void toBigInteger_BoundaryValues(Object from, BigInteger expected) {
//         BigInteger result = converter.convert(from, BigInteger.class);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] IllegalArgumentException cases")
//     @MethodSource("illegalArgumentProvider")
//     void toBigInteger_IllegalArgumentCases(Object from) {
//         assertThrows(IllegalArgumentException.class, () -> converter.convert(from, BigInteger.class));
//     }

//     @ParameterizedTest(name = "[{index}] NumberFormatException cases")
//     @MethodSource("numberFormatProvider")
//     void toBigInteger_NumberFormatCases(Object from) {
//         assertThrows(NumberFormatException.class, () -> converter.convert(from, BigInteger.class));
//     }
}