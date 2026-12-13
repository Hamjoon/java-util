package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toAtomicInteger_Test {

    /**
     * Shared {@link Converter} instance used for all tests.
     */
    private static Converter converter;

    /**
     * Shared {@link Converter} instance for the majority of test cases.
     */
    private static Converter defaultConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The original code attempted to instantiate an abstract ConverterOptions.
        // Instead, we rely on the no‑arg constructor of Converter which creates a
        // Converter with default options.
//         converter = new Converter();
//         defaultConverter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static references.
        converter = null;
        defaultConverter = null;
    }

    private static Stream<Arguments> successCases() {
        return Stream.of(// Primitive / simple types
        Arguments.of("Primitive int should be converted directly", 42, 42), Arguments.of("String containing a valid integer should be parsed", "123", 123), // Map with primary key "value"
        Arguments.of("Map with key \"value\" (Integer)", mapOf("value", 7), 7), Arguments.of("Map with key \"value\" (String number)", mapOf("value", "9"), 9), // Map with fallback key "_v"
        Arguments.of("Map with key \"_v\" (String number)", mapOf("_v", "77"), 77), // Preference handling
        Arguments.of("Prefer \"value\" over other keys", mapOf("someOtherKey", 5, "value", 15), 15), Arguments.of("Fallback to \"_v\" when \"value\" is null", mapOf("value", null, "_v", "21"), 21), // Numeric truncation / floor
        Arguments.of("Floating‑point number should be truncated", mapOf("value", 3.14), 3), // Null source
        Arguments.of("Null source should yield null", null, null), // Numeric type conversions
        Arguments.of("Long value conversion", 123L, 123), Arguments.of("Negative short value", (short) -45, -45), Arguments.of("Byte value promotion", (byte) 7, 7), // BigInteger / BigDecimal via map (simulated custom conversion)
        Arguments.of("BigInteger map conversion", mapOf("bigInteger", "999"), 999), Arguments.of("BigDecimal map conversion (truncated)", mapOf("bigDecimal", "12.99"), 12), // String edge cases
        Arguments.of("String with surrounding whitespace", "  56 ", 56), Arguments.of("String with explicit plus sign", "+78", 78), Arguments.of("String with negative sign", "-9", -9), // Map fallback and priority handling
        Arguments.of("Fallback to \"_v\" when primary non‑numeric", mapOf("value", "abc", "_v", "5"), 5), Arguments.of("Prefer primary when both numeric", mapOf("value", "8", "_v", "9"), 8), // Both candidate keys map to null → null result
        Arguments.of("Both keys null → null", mapOf("value", null, "_v", null), null), // Object field conversion (simulated POJO)
        Arguments.of("POJO‑like map with \"class\" and \"value\"", mapOf("class", "SimplePojo", "value", 11), 11), // Already an AtomicInteger (simulated)
        Arguments.of("Source map containing an AtomicInteger", mapOf("atomicInteger", 13), 13), // Missing value key handling → null
        Arguments.of("Map without candidate keys → null", mapOf("otherKey", 5), null), // Empty map → null
        Arguments.of("Empty map → null", Collections.emptyMap(), null));
    }

    private static Stream<Arguments> exceptionCases() {
        // Mock that throws RuntimeException for the “ThrowingConverter” scenario
        Converter throwingConverter = mock(Converter.class);
        when(throwingConverter.convert(any(), any())).thenThrow(new RuntimeException("Conversion failed"));
        return Stream.of(// Invalid numeric string under primary key
        Arguments.of("Non‑numeric string under \"value\" → NumberFormatException", mapOf("value", "notANumber"), defaultConverter, NumberFormatException.class), // Hexadecimal string not supported
        Arguments.of("Hexadecimal string → NumberFormatException", "0x10", defaultConverter, NumberFormatException.class), // Empty string
        Arguments.of("Empty string → NumberFormatException", "", defaultConverter, NumberFormatException.class), // Non‑numeric string
        Arguments.of("Alphabetic string → NumberFormatException", "abc123", defaultConverter, NumberFormatException.class), // Unsupported array type in map
        Arguments.of("Array value in map → NumberFormatException", mapOf("value", new int[] { 1, 2, 3 }), defaultConverter, NumberFormatException.class), // Boolean source (unsupported)
        Arguments.of("Boolean source → NumberFormatException", true, defaultConverter, NumberFormatException.class), // Null converter argument
        Arguments.of("Null converter → IllegalArgumentException", 42, null, IllegalArgumentException.class), // Overflow cases
        Arguments.of("Long > Integer.MAX_VALUE → ArithmeticException", 2147483648L, defaultConverter, ArithmeticException.class), Arguments.of("Long < Integer.MIN_VALUE → ArithmeticException", -2147483649L, defaultConverter, ArithmeticException.class), // Special numeric strings
        Arguments.of("\"NaN\" string → NumberFormatException", "NaN", defaultConverter, NumberFormatException.class), Arguments.of("\"Infinity\" string → NumberFormatException", "Infinity", defaultConverter, NumberFormatException.class), // Whitespace‑only string
        Arguments.of("Whitespace‑only string → NumberFormatException", "   ", defaultConverter, NumberFormatException.class), // Unsupported source types (Date, Character)
        Arguments.of("Date map → NumberFormatException", mapOf("type", "java.util.Date", "value", "2023-01-01T00:00:00Z"), defaultConverter, NumberFormatException.class), Arguments.of("Character map → NumberFormatException", mapOf("type", "java.lang.Character", "value", "A"), defaultConverter, NumberFormatException.class), // Converter throws RuntimeException
        Arguments.of("Converter throws RuntimeException → RuntimeException", 123, throwingConverter, RuntimeException.class));
    }

    /**
     * Simple var‑args map builder to keep test code readable.
     */
    private static Map<String, Object> mapOf(Object... keyValues) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            String key = (String) keyValues[i];
            Object value = keyValues[i + 1];
            map.put(key, value);
        }
        return map;
    }

    @Test
    void convertsMapWithValueKey_Integer() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put("value", 42);
        // WHEN
        AtomicInteger result = MapConversions.toAtomicInteger(map, converter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(42, result.get(), "AtomicInteger should contain the integer from the map");
    }

    @Test
    void convertsMapWithUnderscoreVKey_StringNumber() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put("_v", "77");
        // WHEN
        AtomicInteger result = MapConversions.toAtomicInteger(map, converter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(77, result.get(), "AtomicInteger should contain the parsed integer value");
    }

    @Test
    void returnsNullWhenSourceIsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        AtomicInteger result = MapConversions.toAtomicInteger(source, converter);
        // THEN
        assertNull(result, "Result should be null when the source is null");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("successCases")
    void testToAtomicIntegerSuccess(String description, Object from, Integer expectedValue) {
        // WHEN
        AtomicInteger result = MapConversions.toAtomicInteger(from, defaultConverter);
        // THEN
        if (expectedValue == null) {
            assertNull(result, description);
        } else {
            assertNotNull(result, description);
            assertEquals(expectedValue.intValue(), result.get(), description);
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionCases")
    void testToAtomicIntegerExceptions(String description, Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toAtomicInteger(from, converter), description);
    }
}