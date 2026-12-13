package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.jupiter.api.*;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class MapConversions_toByte_Test {

    /**
     * Converter used by all test cases.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is abstract; create an anonymous concrete instance.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    /**
     * Helper that builds a map with the key expected by {@code MapConversions.fromMap}.
     */
    private static Map<String, Object> mapWithValue(Object v) {
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.VALUE, v);
        return map;
    }

    private static Stream<Arguments> successfulConversionProvider() {
        // Use a regular Converter as the “default” converter for the tests.
        Converter defaultConv = new Converter(new ConverterOptions() {
        });
        return Stream.of(// Valid conversions – direct values
        Arguments.of(Byte.valueOf((byte) 5), defaultConv, Byte.valueOf((byte) 5), "Direct Byte instance should be returned unchanged."), Arguments.of(Short.valueOf((short) 12), defaultConv, Byte.valueOf((byte) 12), "Numeric types that fit in a byte range are converted via the Converter."), Arguments.of(Integer.valueOf(127), defaultConv, Byte.valueOf((byte) 127), "Maximum positive byte value from an Integer should be converted correctly."), Arguments.of("-42", defaultConv, Byte.valueOf((byte) -42), "String containing a parsable signed byte value should be converted."), // Map based cases
        Arguments.of(Collections.singletonMap("value", (byte) 9), defaultConv, Byte.valueOf((byte) 9), "Map with key \"value\" holding a Byte should be extracted and returned."), Arguments.of(Collections.singletonMap("_v", (byte) 3), defaultConv, Byte.valueOf((byte) 3), "Map with key \"_v\" (alternative key) holding a Byte should be extracted."), // Floating‑point truncation
        Arguments.of(Double.valueOf(12.34), defaultConv, Byte.valueOf((byte) 12), "Floating‑point number is converted by truncating the fractional part (12.34 → 12)."), // BigDecimal within range
        Arguments.of(new BigDecimal("123"), defaultConv, Byte.valueOf((byte) 123), "BigDecimal within byte range is converted to the corresponding byte value."), // BigInteger equal to Byte.MAX_VALUE
        Arguments.of(new BigInteger("127"), defaultConv, Byte.valueOf((byte) 127), "BigInteger equal to Byte.MAX_VALUE is converted correctly."));
    }

    private static Stream<Arguments> exceptionConversionProvider() {
        Converter defaultConv = new Converter(new ConverterOptions() {
        });
        return Stream.of(// Boundary checks – out‑of‑range numbers
        Arguments.of(Integer.valueOf(128), defaultConv, IllegalArgumentException.class, "Integer value exceeds the signed byte range (128) – conversion should fail."), Arguments.of(Long.valueOf(-129L), defaultConv, IllegalArgumentException.class, "Long value below the signed byte minimum (-129) – conversion should fail."), // Null source
        Arguments.of(null, defaultConv, NullPointerException.class, "Passing a null source object should result in a NullPointerException."), // Null converter
        Arguments.of(Byte.valueOf((byte) 10), null, NullPointerException.class, "Passing a null Converter should cause a NullPointerException."), // Invalid map structures
        Arguments.of(Collections.emptyMap(), defaultConv, IllegalArgumentException.class, "An empty map provides no recognizable key (\"value\" or \"_v\"); conversion should fail."), Arguments.of(Collections.singletonMap("unknown", (byte) 5), defaultConv, IllegalArgumentException.class, "Map contains an unrecognized key; conversion should raise IllegalArgumentException."), Arguments.of(Collections.singletonMap("value", null), defaultConv, NullPointerException.class, "Map key \"value\" exists but holds null; extraction leads to NullPointerException."), // Non‑numeric strings
        Arguments.of("notANumber", defaultConv, NumberFormatException.class, "A string that cannot be parsed as a byte should trigger NumberFormatException."), Arguments.of("   ", defaultConv, NumberFormatException.class, "A whitespace‑only string cannot be parsed to a byte and should cause NumberFormatException."), Arguments.of("128", defaultConv, IllegalArgumentException.class, "String representing a numeric value outside the byte range should result in IllegalArgumentException."), // Non‑numeric values inside map
        Arguments.of(Collections.singletonMap("value", "abc"), defaultConv, NumberFormatException.class, "Map contains a String that is not parsable as a byte; conversion should throw NumberFormatException."), Arguments.of(Collections.singletonMap("_v", Boolean.TRUE), defaultConv, IllegalArgumentException.class, "Map value is a Boolean, which cannot be converted to a byte; should raise IllegalArgumentException."), Arguments.of(Collections.singletonMap("value", new Object()), defaultConv, IllegalArgumentException.class, "Map value is an arbitrary Object; conversion is unsupported and should throw IllegalArgumentException."), // Unsupported source types
        Arguments.of(new java.util.Date(), defaultConv, IllegalArgumentException.class, "A Date instance is not directly convertible to a byte; should result in IllegalArgumentException."), Arguments.of(java.util.UUID.randomUUID(), defaultConv, IllegalArgumentException.class, "A UUID object cannot be converted to a byte; expect IllegalArgumentException."), Arguments.of(Collections.singletonList(Byte.valueOf((byte) 1)), defaultConv, IllegalArgumentException.class, "A List containing a Byte is not a supported source type; conversion should fail."));
    }

    @Test
    void toByte_fromMapContainingByte_returnsSameByte() {
        Map<String, Object> src = mapWithValue((byte) 7);
        Byte result = MapConversions.toByte(src, converter);
        assertEquals(Byte.valueOf((byte) 7), result);
    }

    @Test
    void toByte_fromMapContainingInteger_isConvertedToByte() {
        Map<String, Object> src = mapWithValue(123);
        Byte result = MapConversions.toByte(src, converter);
        // 123 fits into a byte (signed) -> 123 after narrowing conversion.
        assertEquals(Byte.valueOf((byte) 123), result);
    }

    @Test
    void toByte_fromMapContainingString_isConvertedToByte() {
        Map<String, Object> src = mapWithValue("45");
        Byte result = MapConversions.toByte(src, converter);
        assertEquals(Byte.valueOf((byte) 45), result);
    }

    @Test
    void toByte_fromMapWithNullValue_returnsNull() {
        Map<String, Object> src = mapWithValue(null);
        Byte result = MapConversions.toByte(src, converter);
        assertNull(result);
    }

    @Test
    void toByte_whenSourceIsAlreadyByte_returnsSameInstance() {
        Byte src = 9;
        Byte result = MapConversions.toByte(src, converter);
        assertEquals(src, result);
    }

    @Test
    void toByte_whenSourceIsNull_returnsNull() {
        Byte result = MapConversions.toByte(null, converter);
        assertNull(result);
    }

    /**
     * Successful conversion cases – the expected value is a {@link Byte}.
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("successfulConversionProvider")
    void toByte_successfulConversions(Object from, Converter conv, Byte expected, String description) {
        Byte actual = MapConversions.toByte(from, conv);
        assertEquals(expected, actual, description);
    }

    /**
     * Cases that must throw an exception – the expected exception class is supplied.
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("exceptionConversionProvider")
    void toByte_exceptionConversions(Object from, Converter conv, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> MapConversions.toByte(from, conv), description);
    }
}
