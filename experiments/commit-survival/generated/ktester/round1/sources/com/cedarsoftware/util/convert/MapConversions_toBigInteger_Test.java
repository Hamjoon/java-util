package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Stream;

class MapConversions_toBigInteger_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class requires a ConverterOptions instance.
        // Use a default‑constructed options object.
//         converter = new Converter(new ConverterOptions());
    }

    private static Stream<Arguments> directTypesProvider() {
        return Stream.of(// already a BigInteger
        Arguments.of(BigInteger.valueOf(12345), BigInteger.valueOf(12345), "Already a BigInteger should be returned unchanged"), // Long
        Arguments.of(Long.valueOf(9876543210L), BigInteger.valueOf(9876543210L), "Long should be converted preserving the exact value"), // numeric String (positive)
        Arguments.of("456", BigInteger.valueOf(456), "String containing a positive number should be parsed"), // numeric String (negative)
        Arguments.of("-42", BigInteger.valueOf(-42), "String containing a negative number should be parsed"), // Integer
        Arguments.of(Integer.valueOf(42), BigInteger.valueOf(42), "Integer should be converted"), // Short (negative)
        Arguments.of(Short.valueOf((short) -7), BigInteger.valueOf(-7), "Short (negative) should be converted"), // Byte
        Arguments.of(Byte.valueOf((byte) 3), BigInteger.valueOf(3), "Byte should be converted"), // BigDecimal with fractional part (truncates)
        Arguments.of(new BigDecimal("12345.678"), new BigInteger("12345"), "BigDecimal with fraction should be truncated"), // Double (truncates)
        Arguments.of(Double.valueOf(1.23e3), BigInteger.valueOf(1230), "Double should be truncated toward zero"), // Float (negative, truncates)
        Arguments.of(Float.valueOf(-2.5f), BigInteger.valueOf(-2), "Float (negative) should be truncated toward zero"));
    }

    private static Stream<Arguments> mapBasedProvider() {
        // Helper to build the UUID‑style BigInteger
        java.util.function.BiFunction<Long, Long, BigInteger> uuidToBigInt = (msb, lsb) -> BigInteger.valueOf(msb).shiftLeft(64).add(BigInteger.valueOf(lsb));
        return Stream.of(// map with "value" as numeric string
        Arguments.of(Map.of("value", "12345678901234567890"), new BigInteger("12345678901234567890"), "Map with key \"value\" containing a numeric string"), // map with alternative key "_v" as Number
        Arguments.of(Map.of("_v", 5555L), BigInteger.valueOf(5555), "Map with alternative key \"_v\" containing a numeric value"), // nested map representing UUID bits inside "value"
        Arguments.of(Map.of("value", Map.of("mostSigBits", 1L, "leastSigBits", 2L)), uuidToBigInt.apply(1L, 2L), "Nested map with mostSigBits/leastSigBits should be combined"), // map with epochMillis
        Arguments.of(Map.of("epochMillis", 1609459200000L), BigInteger.valueOf(1609459200000L), "Map containing \"epochMillis\" should be interpreted as timestamp"), // map with top‑level mostSigBits / leastSigBits
        Arguments.of(Map.of("mostSigBits", 5L, "leastSigBits", 10L), uuidToBigInt.apply(5L, 10L), "Top‑level mostSigBits/leastSigBits map should be combined"));
    }

    private static Stream<Arguments> mapNumericValueProvider() {
        return Stream.of(Arguments.of(Map.of("value", 987654321), BigInteger.valueOf(987654321), "Map where \"value\" entry is a Number"), Arguments.of(Map.of("_v", "-5555"), BigInteger.valueOf(-5555), "Map where \"_v\" entry is a numeric string"));
    }

    private static Stream<Arguments> invalidMissingKeysProvider() {
        return Stream.of(Arguments.of(Map.of("unknown", "123"), IllegalArgumentException.class, "Map without recognised keys should throw IllegalArgumentException"), Arguments.of(Boolean.TRUE, ClassCastException.class, "Boolean cannot be converted to BigInteger"));
    }

    private static Stream<Arguments> invalidEmptyOrIncompleteMapProvider() {
        return Stream.of(Arguments.of(Collections.emptyMap(), IllegalArgumentException.class, "Empty map should cause IllegalArgumentException"), Arguments.of(Map.of("value", true), ClassCastException.class, "Map with Boolean \"value\" entry should cause ClassCastException"), Arguments.of(Map.of("value", null), IllegalArgumentException.class, "Map with null \"value\" entry should cause IllegalArgumentException"));
    }

    private static Stream<Arguments> invalidMalformedStringProvider() {
        return Stream.of(Arguments.of("12abc34", NumberFormatException.class, "Non‑numeric string should cause NumberFormatException"), Arguments.of("", NumberFormatException.class, "Empty string should cause NumberFormatException"));
    }

    private static Stream<Arguments> invalidNonNumericUuidBitsProvider() {
        return Stream.of(Arguments.of(Map.of("mostSigBits", "notANumber", "leastSigBits", 10L), ClassCastException.class, "String mostSigBits should cause ClassCastException"), Arguments.of(Map.of("mostSigBits", 5L, "leastSigBits", "bad"), ClassCastException.class, "String leastSigBits should cause ClassCastException"));
    }

    @Test
    void shouldConvertLongValueInMapToBigInteger() {
        // given
        Map<String, Object> source = new HashMap<>();
        source.put("value", 123L);
        // when
        BigInteger result = MapConversions.toBigInteger(source, converter);
        // then
        assertEquals(BigInteger.valueOf(123L), result);
    }

    @Test
    void shouldConvertStringValueInMapToBigInteger() {
        // given
        Map<String, Object> source = new HashMap<>();
        source.put("value", "456");
        // when
        BigInteger result = MapConversions.toBigInteger(source, converter);
        // then
        assertEquals(BigInteger.valueOf(456L), result);
    }

    @Test
    void shouldReturnSameBigIntegerWhenSourceIsAlreadyBigInteger() {
        // given
        BigInteger expected = new BigInteger("789");
        // when
        BigInteger result = MapConversions.toBigInteger(expected, converter);
        // then
        assertSame(expected, result);
    }

    @Test
    void shouldReturnNullWhenSourceIsNull() {
        // when
        BigInteger result = MapConversions.toBigInteger(null, converter);
        // then
        assertNull(result);
    }

    /* --------------------------------------------------------------
     *  Valid conversions – direct types
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("directTypesProvider")
    void shouldConvertDirectTypes(Object from, BigInteger expected, String description) {
        // when
        BigInteger result = MapConversions.toBigInteger(from, converter);
        // then
        if (from instanceof BigInteger) {
            assertSame(from, result, description);
        } else {
            assertEquals(expected, result, description);
        }
    }

    /* --------------------------------------------------------------
     *  Valid conversions – map based representations
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("mapBasedProvider")
    void shouldConvertMapBasedRepresentations(Object from, BigInteger expected, String description) {
        // when
        BigInteger result = MapConversions.toBigInteger(from, converter);
        // then
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  Valid conversions – map with numeric value entry
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("mapNumericValueProvider")
    void shouldConvertMapWithNumericValue(Object from, BigInteger expected, String description) {
        BigInteger result = MapConversions.toBigInteger(from, converter);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  Valid conversions – string with whitespace and plus sign
     * -------------------------------------------------------------- */
    @Test
    void shouldParseStringWithWhitespaceAndPlusSign() {
        String source = "   +12345  ";
        BigInteger result = MapConversions.toBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(12345), result, "String with leading/trailing whitespace and a plus sign should be parsed");
    }

    /* --------------------------------------------------------------
     *  Invalid inputs – missing keys or unsupported types
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("invalidMissingKeysProvider")
    void shouldThrowForMissingOrUnsupportedKeys(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> MapConversions.toBigInteger(from, converter), description);
    }

    /* --------------------------------------------------------------
     *  Invalid inputs – empty or incomplete map structures
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("invalidEmptyOrIncompleteMapProvider")
    void shouldThrowForEmptyOrIncompleteMaps(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> MapConversions.toBigInteger(from, converter), description);
    }

    /* --------------------------------------------------------------
     *  Invalid inputs – malformed numeric strings
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("invalidMalformedStringProvider")
    void shouldThrowForMalformedNumericStrings(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> MapConversions.toBigInteger(from, converter), description);
    }

    /* --------------------------------------------------------------
     *  Invalid inputs – null converter
     * -------------------------------------------------------------- */
    @Test
    void shouldThrowWhenConverterIsNull() {
        BigInteger src = BigInteger.valueOf(123);
        assertThrows(NullPointerException.class, () -> MapConversions.toBigInteger(src, null), "Passing a null Converter should cause NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Invalid inputs – incomplete UUID map (missing leastSigBits)
     * -------------------------------------------------------------- */
    @Test
    void shouldThrowWhenUuidMapMissingLeastSigBits() {
        Map<String, Object> src = Map.of("mostSigBits", 5L);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toBigInteger(src, converter), "Map with only mostSigBits should cause IllegalArgumentException");
    }

    /* --------------------------------------------------------------
     *  Invalid inputs – incomplete UUID map (missing mostSigBits)
     * -------------------------------------------------------------- */
    @Test
    void shouldThrowWhenUuidMapMissingMostSigBits() {
        Map<String, Object> src = Map.of("leastSigBits", 10L);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toBigInteger(src, converter), "Map with only leastSigBits should cause IllegalArgumentException");
    }

    /* --------------------------------------------------------------
     *  Invalid inputs – non‑numeric UUID bits
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("invalidNonNumericUuidBitsProvider")
    void shouldThrowForNonNumericUuidBits(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> MapConversions.toBigInteger(from, converter), description);
    }

    /* --------------------------------------------------------------
     *  Invalid inputs – non‑numeric epochMillis
     * -------------------------------------------------------------- */
    @Test
    void shouldThrowWhenEpochMillisIsNotNumeric() {
        Map<String, Object> src = Map.of("epochMillis", "1234567890");
        assertThrows(ClassCastException.class, () -> MapConversions.toBigInteger(src, converter), "\"epochMillis\" as a String should cause ClassCastException");
    }

    /* --------------------------------------------------------------
     *  Invalid inputs – value map missing UUID bits
     * -------------------------------------------------------------- */
    @Test
    void shouldThrowWhenNestedValueMapMissingUuidBits() {
        Map<String, Object> src = Map.of("value", Map.of("mostSigBits", 1L));
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toBigInteger(src, converter), "Nested \"value\" map missing leastSigBits should cause IllegalArgumentException");
    }

    /* --------------------------------------------------------------
     *  Invalid inputs – unsupported primitive type
     * -------------------------------------------------------------- */
    @Test
    void shouldThrowForUnsupportedPrimitiveType() {
        Character src = Character.valueOf('A');
        assertThrows(ClassCastException.class, () -> MapConversions.toBigInteger(src, converter), "Character is not a supported source type and should cause ClassCastException");
    }
}