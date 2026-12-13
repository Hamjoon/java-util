package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.of;

@ExtendWith(MockitoExtension.class)
class MapConversions_toAtomicLong_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    private static Stream<Arguments> provideSuccessfulConversions() {
        return Stream.of(// Already‑AtomicLong
        of(new AtomicLong(123L), 123L), // Simple numeric types
        of(456L, 456L), of(789, 789L), // Numeric strings
        of("321", 321L), // Maps with the recognised keys
        of(mapOf("value", 654), 654L), of(mapOf("_v", 987L), 987L), of(mapOf("value", 111, "_v", 222), 111L), // Additional numeric wrappers
        of(new AtomicInteger(10), 10L), of((short) 5, 5L), of((byte) 7, 7L), of(9.0d, 9L), of(10.5f, 10L), // BigInteger / BigDecimal
        of(new BigInteger("999"), 999L), of(new BigDecimal("12345"), 12345L), // Strings with explicit sign
        of("+77", 77L), of("-88", -88L));
    }

    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(// Non‑numeric, non‑map, non‑AtomicLong source
        of(true, IllegalArgumentException.class), // Unparsable numeric string
        of("not-a-number", NumberFormatException.class), // Map without recognised keys
        of(mapOf("other", 123), IllegalArgumentException.class), // Map with null value for recognised key
        of(mapOf("value", null), IllegalArgumentException.class), // Map with non‑numeric string value
        of(mapOf("value", "abc"), NumberFormatException.class), // Empty string
        of("", NumberFormatException.class), // Floating‑point numeric string (cannot be parsed as long)
        of("12.34", NumberFormatException.class), // String with surrounding whitespace (Long.parseLong rejects it)
        of(" 123 ", NumberFormatException.class), // Unsupported primitive wrapper
        of('5', IllegalArgumentException.class), // Array type
        of(new int[] { 1, 2, 3 }, IllegalArgumentException.class), // Nested map as the "value"
        of(mapOf("value", mapOf("inner", 42)), IllegalArgumentException.class), // Unsupported object type
        of(new StringBuilder("456"), IllegalArgumentException.class));
    }

    /**
     * Convenience method to build a {@link Map} from an even number of arguments:
     * {@code key1, value1, key2, value2, ...}.
     */
    private static Map<String, Object> mapOf(Object... keyValues) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(String.valueOf(keyValues[i]), keyValues[i + 1]);
        }
        return map;
    }

    @Test
    void toAtomicLong_fromMapWithValueKey_stringNumber() {
        Map<String, Object> map = new HashMap<>();
        // value as String
        map.put("value", "12345");
        AtomicLong result = MapConversions.toAtomicLong(map, converter);
        assertNotNull(result);
        assertEquals(12345L, result.get());
    }

    @Test
    void toAtomicLong_fromMapWithUnderscoreVKey_number() {
        Map<String, Object> map = new HashMap<>();
        // value as Long
        map.put("_v", 6789L);
        AtomicLong result = MapConversions.toAtomicLong(map, converter);
        assertNotNull(result);
        assertEquals(6789L, result.get());
    }

    @Test
    void toAtomicLong_fromString() {
        String source = "5555";
        AtomicLong result = MapConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(5555L, result.get());
    }

    @Test
    void toAtomicLong_fromNumber() {
        Long source = 42L;
        AtomicLong result = MapConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(42L, result.get());
    }

    @Test
    void toAtomicLong_fromAtomicLong_returnsSameInstance() {
        AtomicLong source = new AtomicLong(999L);
        AtomicLong result = MapConversions.toAtomicLong(source, converter);
        assertSame(source, result);
    }

    @Test
    void toAtomicLong_fromNull_returnsNull() {
        AtomicLong result = MapConversions.toAtomicLong(null, converter);
        assertNull(result);
    }

    @ParameterizedTest(name = "{index}: toAtomicLong({0}) → {1}")
    @MethodSource("provideSuccessfulConversions")
    void toAtomicLong_successful(Object source, long expected) {
        AtomicLong result = MapConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    @ParameterizedTest(name = "{index}: toAtomicLong({0}) throws {1}")
    @MethodSource("provideExceptionCases")
    void toAtomicLong_exceptions(Object source, Class<? extends Throwable> exceptionClass) {
        assertThrows(exceptionClass, () -> MapConversions.toAtomicLong(source, converter));
    }

    @Test
    void toAtomicLong_nullSource_returnsNull() {
        assertNull(MapConversions.toAtomicLong(null, converter));
    }

    @Test
    void toAtomicLong_nullConverter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> MapConversions.toAtomicLong(123, null));
    }

    @Test
    void toAtomicLong_doubleNaN_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toAtomicLong(Double.NaN, converter));
    }

    @Test
    void toAtomicLong_doubleInfinity_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toAtomicLong(Double.POSITIVE_INFINITY, converter));
    }

    @Test
    void toAtomicLong_bigDecimalFraction_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toAtomicLong(new BigDecimal("12.34"), converter));
    }

    @Test
    void toAtomicLong_bigIntegerOverflow_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toAtomicLong(new BigInteger("9223372036854775808"), converter));
    }
}