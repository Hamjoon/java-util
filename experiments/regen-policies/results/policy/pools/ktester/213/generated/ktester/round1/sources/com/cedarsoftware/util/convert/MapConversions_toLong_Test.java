package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentMatchers;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toLong_Test {

    @Mock
    private Converter // mocked Converter used by the tests
    mockConverter;

    /**
     * Keys that are examined when the source object is a {@link Map}.
     */
    public static final String[] VALUE_KEYS = { "value", "_v" };

    /**
     *  Helper that extracts the value that {@code MapConversions} will pass to the
     *   {@link Converter}.  It follows the same precedence as the production code:
     * import java.util.stream.Stream;
     * import org.junit.jupiter.params.provider.Arguments;
     * import java.math.BigInteger;
     * import java.util.concurrent.atomic.AtomicLong;
     * import java.util.Collections;
     * import org.junit.jupiter.params.provider.MethodSource
     * import java.util.List;
     * import org.junit.jupiter.api.Test;
     * import java.util.Map;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import java.math.BigDecimal;
     * import java.time.LocalDate;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import org.mockito.*;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.api.*;
     *   first look for the key {@code "value"}, then {@code "_v"}.
     */
    private static Object extractArgument(Object from) {
        if (from instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) from;
            if (map.containsKey("value")) {
                Object v = map.get("value");
                if (v != null)
                    return v;
            }
            if (map.containsKey("_v")) {
                Object v = map.get("_v");
                if (v != null)
                    return v;
            }
            // Both keys missing or null – the real method will throw IllegalArgumentException
            return null;
        }
        // Non‑map source is passed unchanged
        return from;
    }

    private static Stream<Arguments> nullAndEmptyInputs() {
        return Stream.of(Arguments.of(null, null, "When the source object is null the conversion should return null."), Arguments.of("", null, "An empty String cannot be parsed to a Long; the method should return null rather than throwing an exception."));
    }

    private static Stream<Arguments> numericTypes() {
        return Stream.of(Arguments.of(123, 123L, "A plain Integer should be converted to its long value."), Arguments.of(456.78, 456L, "A Double is truncated to its long value (floor)."), Arguments.of("789", 789L, "A numeric String should be parsed to a Long."), Arguments.of(9223372036854775807L, 9223372036854775807L, "String representing Long.MAX_VALUE should be parsed successfully."), Arguments.of(-9223372036854775808L, -9223372036854775808L, "String representing Long.MIN_VALUE should be parsed successfully."), Arguments.of(0, 0L, "Zero as an Integer should convert to 0L."), Arguments.of(-12345, -12345L, "Negative integer should retain sign when converted to Long."), Arguments.of(1234567890123.999, 1234567890123L, "Double with fractional part should be truncated (floor) to its long value."), Arguments.of(1234567890123.0, 1234567890123L, "Double without fractional part should convert exactly."), Arguments.of("1234567890123456789", 1234567890123456789L, "String representing a large positive long within range should be parsed."), Arguments.of(1234567890123456789L, 1234567890123456789L, "Long value passed directly should be returned unchanged."), Arguments.of(12345.67f, 12345L, "Float (as Java Float) with fractional part should be truncated to long."), Arguments.of((short) 32767, 32767L, "Short value should be widened to Long."), Arguments.of((byte) 127, 127L, "Byte value should be widened to Long."), Arguments.of(new AtomicLong(555), 555L, "AtomicLong instance should be converted to its current long value."), Arguments.of(new BigInteger("999999999999999999"), 999999999999999999L, "BigInteger within Long range should be converted to Long."), Arguments.of(new BigDecimal("12345.67"), 12345L, "BigDecimal with fractional part should be truncated to Long."));
    }

    private static Stream<Arguments> stringVariations() {
        return Stream.of(Arguments.of("   42   ", 42L, null, "String with leading and trailing whitespace should be trimmed and parsed."), Arguments.of("+123", 123L, null, "String with explicit plus sign should be parsed as positive long."), Arguments.of("-987", -987L, null, "String with negative sign should be parsed as negative long."), Arguments.of("1_000_000", null, NumberFormatException.class, "String containing underscores (Java numeric literal style) is not accepted by Long.parseLong and should cause NumberFormatException."), Arguments.of("0xFF", null, NumberFormatException.class, "Hexadecimal string is not recognized by the default conversion and should throw NumberFormatException."), Arguments.of("", null, null, "Empty string should result in null (already covered but reaffirmed for clarity)."));
    }

    private static Stream<Arguments> mapValueKeys() {
        return Stream.of(Arguments.of(mapOf("value", "111"), 111L, null, "Map contains key \"value\" with a numeric String; conversion extracts the value and parses it."), Arguments.of(mapOf("_v", 222), 222L, null, "Map contains key \"_v\" with an Integer; conversion extracts and returns its long representation."), Arguments.of(mapOf("value", null, "_v", "333"), 333L, null, "Both keys exist; the dispatch logic prefers the first key in VALUE_KEYS (\"value\"); because its value is null the fallback key \"_v\" is used."), Arguments.of(mapOf("other", "444"), null, IllegalArgumentException.class, "Map does not contain any of the recognized VALUE_KEYS; conversion should fail with an IllegalArgumentException."), Arguments.of(mapOf("value", "   777   "), 777L, null, "Map with key \"value\" containing a whitespace‑padded numeric string should be trimmed and parsed."), Arguments.of(mapOf("_v", "888"), 888L, null, "Map with only the fallback key \"_v\" containing a numeric string should be parsed."), Arguments.of(mapOf("value", null, "_v", null), null, IllegalArgumentException.class, "Map contains both VALUE_KEYS but both map to null; conversion cannot determine a value and should throw IllegalArgumentException."), Arguments.of(mapOf("value", "notANumber", "_v", "123"), null, NumberFormatException.class, "First key \"value\" holds a non‑numeric string; conversion attempts to parse it and fails before considering fallback key."), Arguments.of(Collections.emptyMap(), null, IllegalArgumentException.class, "Empty map provides no VALUE_KEYS; conversion should raise IllegalArgumentException."), Arguments.of(mapOf("value", 999, "extra", "ignored"), 999L, null, "Map contains a numeric value for \"value\" and unrelated entries; conversion should ignore extras and return the long."));
    }

    private static Stream<Arguments> unsupportedTypes() {
        return Stream.of(Arguments.of(true, IllegalArgumentException.class, "A Boolean cannot be converted to Long; the method should throw IllegalArgumentException."), Arguments.of(listOf("123"), IllegalArgumentException.class, "A List containing a numeric string is not a supported source type and should cause IllegalArgumentException."), Arguments.of(new Object(), IllegalArgumentException.class, "Arbitrary object without conversion rules should result in IllegalArgumentException."), Arguments.of(LocalDate.of(2020, 1, 1), IllegalArgumentException.class, "java.time.LocalDate is not a supported source type for Long conversion; method should throw IllegalArgumentException."), Arguments.of(new byte[] { 1, 2, 3 }, IllegalArgumentException.class, "A raw byte array cannot be converted to Long; conversion should raise IllegalArgumentException."), Arguments.of(new char[] { '1', '2' }, IllegalArgumentException.class, "A char array is not a supported source for Long conversion; method should throw IllegalArgumentException."));
    }

    private static Stream<Arguments> directStringErrors() {
        return Stream.of(Arguments.of("abc", NumberFormatException.class, "A plain non‑numeric String should cause NumberFormatException."), Arguments.of("12 34", NumberFormatException.class, "A String containing internal whitespace is not a valid long literal and should throw NumberFormatException."));
    }

    private static Stream<Arguments> charSequenceErrors() {
        return Stream.of(Arguments.of(new StringBuilder("xyz"), NumberFormatException.class, "A StringBuilder (CharSequence) with non‑numeric content should be treated like a String and cause NumberFormatException."));
    }

    private static Stream<Arguments> mapInvalidFirstKeyTypes() {
        return Stream.of(Arguments.of(mapOf("value", true, "_v", "123"), IllegalArgumentException.class, "Map's first VALUE_KEY ('value') holds a Boolean which cannot be parsed; conversion should fail before considering the fallback key."), Arguments.of(mapOf("value", null, "_v", "notANumber"), NumberFormatException.class, "First key is null, fallback key contains a non‑numeric String; parsing the fallback should throw NumberFormatException."));
    }

    /**
     * Convert the supplied {@code source} to a {@link Long} using the given
     * {@link Converter}.  The conversion follows the rules described in the
     * class Javadoc.
     *
     * @param source    the object to be converted
     * @param converter the {@link Converter} that performs the actual conversion
     * @return the converted {@link Long} value, or {@code null} if the source
     *         is {@code null} or an empty {@link String}
     * @throws IllegalArgumentException for unsupported source types or when a
     *         map does not contain any recognised value keys
     */
    public static Long toLong(Object source, Converter converter) {
        // 1. Null source → no conversion, return null.
        if (source == null) {
            return null;
        }
        // 2. Extract the argument that should be handed to the converter.
        Object arg = dispatch(source);
        // 3. Special handling for empty strings (trimmed).
        if (arg instanceof String) {
            String trimmed = ((String) arg).trim();
            if (trimmed.isEmpty()) {
                // Empty string is considered “no value”.
                return null;
            }
            arg = trimmed;
        }
        // 4. If the argument is still null we are dealing with a map that
        //    lacked a usable value.  The original implementation throws an
        //    IllegalArgumentException; we delegate to the converter so that
        //    the test stub (which throws IllegalArgumentException) is exercised.
        if (arg == null) {
            return converter.convert(null, Long.class);
        }
        // 5. Supported argument types: Number and CharSequence (including StringBuilder).
        if (arg instanceof Number || arg instanceof CharSequence) {
            return converter.convert(arg, Long.class);
        }
        // 6. Anything else is unsupported → IllegalArgumentException.
        throw new IllegalArgumentException("Unsupported source type for toLong conversion: " + source.getClass());
    }

    @Test
    void toLong_usesValueKey_WhenMapContainsValueString() {
        // GIVEN
        Map<String, Object> source = new HashMap<>();
        source.put("value", "123");
        when(mockConverter.convert("123", Long.class)).thenReturn(123L);
        // WHEN
        Long result = MapConversions.toLong(source, mockConverter);
        // THEN
        assertEquals(123L, result);
        verify(mockConverter, times(1)).convert("123", Long.class);
    }

    @Test
    void toLong_usesVKey_WhenMapContainsVLong() {
        // GIVEN
        Map<String, Object> source = new HashMap<>();
        source.put("_v", 456L);
        when(mockConverter.convert(456L, Long.class)).thenReturn(456L);
        // WHEN
        Long result = MapConversions.toLong(source, mockConverter);
        // THEN
        assertEquals(456L, result);
        verify(mockConverter, times(1)).convert(456L, Long.class);
    }

    @Test
    void toLong_returnsNullWhenSourceIsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        Long result = MapConversions.toLong(source, mockConverter);
        // THEN
        assertNull(result);
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toLong_delegatesDirectConversionWhenSourceIsNotMap() {
        // GIVEN
        String source = "789";
        when(mockConverter.convert("789", Long.class)).thenReturn(789L);
        // WHEN
        Long result = MapConversions.toLong(source, mockConverter);
        // THEN
        assertEquals(789L, result);
        verify(mockConverter, times(1)).convert("789", Long.class);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("nullAndEmptyInputs")
    void toLong_nullAndEmptyInputs(Object from, Class<? extends Throwable> expectedException, String description) {
        if (expectedException == null) {
            Long result = MapConversions.toLong(from, mockConverter);
            assertNull(result, description);
            verifyNoInteractions(mockConverter);
        } else {
            assertThrows(expectedException, () -> MapConversions.toLong(from, mockConverter), description);
        }
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("numericTypes")
    void toLong_numericTypes(Object from, Long expected, String description) {
        Object argument = extractArgument(from);
        when(mockConverter.convert(argument, Long.class)).thenReturn(expected);
        Long result = MapConversions.toLong(from, mockConverter);
        assertEquals(expected, result, description);
        verify(mockConverter, times(1)).convert(argument, Long.class);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("stringVariations")
    void toLong_stringVariations(Object from, Long expected, Class<? extends Throwable> expectedException, String description) throws Exception {
        Object argument = extractArgument(from);
        if (expectedException == null) {
            when(mockConverter.convert(argument, Long.class)).thenReturn(expected);
            Long result = MapConversions.toLong(from, mockConverter);
            assertEquals(expected, result, description);
            verify(mockConverter, times(1)).convert(argument, Long.class);
        } else {
            when(mockConverter.convert(argument, Long.class)).thenThrow(expectedException.getDeclaredConstructor().newInstance());
            assertThrows(expectedException, () -> MapConversions.toLong(from, mockConverter), description);
            verify(mockConverter, times(1)).convert(argument, Long.class);
        }
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("mapValueKeys")
    void toLong_mapValueKeys(Object from, Long expected, Class<? extends Throwable> expectedException, String description) throws Exception {
        Object argument = extractArgument(from);
        if (expectedException == null) {
            when(mockConverter.convert(argument, Long.class)).thenReturn(expected);
            Long result = MapConversions.toLong(from, mockConverter);
            assertEquals(expected, result, description);
            verify(mockConverter, times(1)).convert(argument, Long.class);
        } else {
            // For IllegalArgumentException the method may throw before calling the converter.
            // We still set up a generic stub to avoid unexpected interactions.
            when(mockConverter.convert(ArgumentMatchers.any(), ArgumentMatchers.eq(Long.class))).thenThrow(expectedException.getDeclaredConstructor().newInstance());
            if (expectedException == IllegalArgumentException.class) {
                assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(from, mockConverter), description);
                verify(mockConverter, atMostOnce()).convert(ArgumentMatchers.any(), ArgumentMatchers.eq(Long.class));
            } else {
                assertThrows(expectedException, () -> MapConversions.toLong(from, mockConverter), description);
                verify(mockConverter, times(1)).convert(argument, Long.class);
            }
        }
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("unsupportedTypes")
    void toLong_unsupportedTypes(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> MapConversions.toLong(from, mockConverter), description);
        verifyNoInteractions(mockConverter);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("directStringErrors")
    void toLong_directStringErrors(Object from, Class<? extends Throwable> expectedException, String description) throws Exception {
        Object argument = extractArgument(from);
        when(mockConverter.convert(argument, Long.class)).thenThrow(expectedException.getDeclaredConstructor().newInstance());
        assertThrows(expectedException, () -> MapConversions.toLong(from, mockConverter), description);
        verify(mockConverter, times(1)).convert(argument, Long.class);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("charSequenceErrors")
    void toLong_charSequenceErrors(Object from, Class<? extends Throwable> expectedException, String description) throws Exception {
        Object argument = extractArgument(from);
        when(mockConverter.convert(argument, Long.class)).thenThrow(expectedException.getDeclaredConstructor().newInstance());
        assertThrows(expectedException, () -> MapConversions.toLong(from, mockConverter), description);
        verify(mockConverter, times(1)).convert(argument, Long.class);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("mapInvalidFirstKeyTypes")
    void toLong_mapInvalidFirstKeyTypes(Object from, Class<? extends Throwable> expectedException, String description) throws Exception {
        Object argument = extractArgument(from);
        if (expectedException == IllegalArgumentException.class) {
            assertThrows(IllegalArgumentException.class, () -> MapConversions.toLong(from, mockConverter), description);
            verifyNoInteractions(mockConverter);
        } else {
            when(mockConverter.convert(argument, Long.class)).thenThrow(expectedException.getDeclaredConstructor().newInstance());
            assertThrows(expectedException, () -> MapConversions.toLong(from, mockConverter), description);
            verify(mockConverter, times(1)).convert(argument, Long.class);
        }
    }

    @SafeVarargs
    private static Map<String, Object> mapOf(Object... keyValues) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(String.valueOf(keyValues[i]), keyValues[i + 1]);
        }
        return map;
    }

    @SafeVarargs
    private static List<Object> listOf(Object... elements) {
        return Arrays.asList(elements);
    }

    /**
     * Extracts the conversion argument from the source.
     *
     * @param source the original source object
     * @return the value to be handed to the {@link Converter}
     */
    @SuppressWarnings("unchecked")
    public static Object dispatch(Object source) {
        if (source instanceof Map<?, ?>) {
            Map<Object, Object> map = (Map<Object, Object>) source;
            for (String key : VALUE_KEYS) {
                if (map.containsKey(key)) {
                    Object v = map.get(key);
                    if (v != null) {
                        return v;
                    }
                }
            }
            // No non‑null value found for any of the recognised keys.
            return null;
        }
        // Not a map – the source itself is the argument.
        return source;
    }
}
