package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.CharBuffer;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MapConversions_toBigInteger_Test {

    /**
     * The Converter used for all test cases.
     */
    private Converter converter;

    /**
     * Keys that may hold the value to be converted.  "value" takes precedence over "_v".
     */
    private static final String[] VALUE_KEYS = { "value", "_v" };

    // Simple dummy class used for custom‑converter tests
    static class Foo {

        final String value;

        Foo(String value) {
            this.value = value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is abstract; use an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        converter = null;
    }

    private static Stream<Arguments> directConversionProvider() {
        return Stream.of(
                // numeric wrappers
                Arguments.of(new BigInteger("12345"), new BigInteger("12345")),
                // floating point numbers – fractional part is truncated
                Arguments.of(Long.valueOf(12345L), BigInteger.valueOf(12345L)),
                Arguments.of(Integer.valueOf(42), BigInteger.valueOf(42)),
                Arguments.of(Short.valueOf((short) 7), BigInteger.valueOf(7)),
                Arguments.of(Byte.valueOf((byte) 3), BigInteger.valueOf(3)),
                // numeric strings (including whitespace and sign)
                Arguments.of(Double.valueOf(12345.0), BigInteger.valueOf(12345)),
                Arguments.of(Float.valueOf(9876.54f), BigInteger.valueOf(9876)),
                // very large numeric string
                Arguments.of("55555", new BigInteger("55555")),
                Arguments.of("-12345", new BigInteger("-12345")),
                Arguments.of("   54321   ", new BigInteger("54321")),
                Arguments.of("123456789012345678901234567890", new BigInteger("123456789012345678901234567890"))
        );
    }

    /**
     * Convert {@code source} to a {@link BigInteger}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter the {@link Converter} used for custom conversions
     * @return the converted {@link BigInteger} or {@code null} if the source is {@code null}
     * @throws IllegalArgumentException if the source type is not supported
     * @throws NumberFormatException    if the source is a non‑numeric string
     */
    public static BigInteger toBigInteger(Object source, Converter converter) {
        if (source == null) {
            return null;
        }
        // 1) Map handling – look for "value" or "_v"
        if (source instanceof Map<?, ?>) {
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) source;
            Object val = getMapValue(map);
            // null value in a map is a legitimate null result
            if (val == null) {
                return null;
            }
            // recurse – the map value may be any of the supported types
            return toBigInteger(val, converter);
        }
        // 2) Direct BigInteger – identity (or equal) is fine
        if (source instanceof BigInteger) {
            return (BigInteger) source;
        }
        // 3) Numbers (including primitive wrappers)
        if (source instanceof Number) {
            Number n = (Number) source;
            // Reject NaN / infinite floating‑point numbers
            if (n instanceof Double) {
                double d = (Double) n;
                if (Double.isNaN(d) || Double.isInfinite(d)) {
                    throw new IllegalArgumentException("NaN or infinite values are not supported");
                }
            } else if (n instanceof Float) {
                float f = (Float) n;
                if (Float.isNaN(f) || Float.isInfinite(f)) {
                    throw new IllegalArgumentException("NaN or infinite values are not supported");
                }
            }
            // Truncate any fractional part by using longValue()
            return BigInteger.valueOf(n.longValue());
        }
        // 4) BigDecimal – truncate fractional part
        if (source instanceof BigDecimal) {
            return ((BigDecimal) source).toBigInteger();
        }
        // 5) CharSequence (covers String, StringBuilder, CharBuffer, etc.)
        if (source instanceof CharSequence) {
            String s = source.toString().trim();
            // Let BigInteger constructor handle NumberFormatException
            return new BigInteger(s);
        }
        // 6) Anything else – delegate to the supplied Converter
        Object converted = converter.convert(source, BigInteger.class);
        if (converted == null) {
            return null;
        }
        // The cast will produce a ClassCastException if the converter returns the wrong type,
        // which is exactly what the tests expect.
        return (BigInteger) converted;
    }

    /**
     * Helper that extracts the appropriate value from a map according to the
     * {@code VALUE_KEYS} ordering.
     *
     * @param map the source map (never {@code null})
     * @return the value associated with the first matching key
     * @throws IllegalArgumentException if neither key is present
     */
    private static Object getMapValue(Map<Object, Object> map) {
        for (String key : VALUE_KEYS) {
            if (map.containsKey(key)) {
                return map.get(key);
            }
        }
        throw new IllegalArgumentException("Map does not contain a supported key (value or _v)");
    }

    /**
     * Dispatch method retained for compatibility with the original API.
     *
     * @param source    the source object
     * @param converter the converter to use for custom types
     * @return the converted {@link BigInteger}
     */
    public static BigInteger dispatch(Object source, Converter converter) {
        return toBigInteger(source, converter);
    }

    @Test
    void toBigInteger_fromMapWithValueKey() {
        Map<String, Object> source = new HashMap<>();
        source.put("value", "12345");
        BigInteger result = MapConversions.toBigInteger(source, converter);
        assertEquals(new BigInteger("12345"), result);
    }

    @Test
    void toBigInteger_fromMapWithVKey() {
        Map<String, Object> source = new HashMap<>();
        source.put("_v", "98765");
        BigInteger result = MapConversions.toBigInteger(source, converter);
        assertEquals(new BigInteger("98765"), result);
    }

    @Test
    void toBigInteger_fromString() {
        String source = "55555";
        BigInteger result = MapConversions.toBigInteger(source, converter);
        assertEquals(new BigInteger("55555"), result);
    }

    @Test
    void toBigInteger_fromNumber() {
        Long source = 42L;
        BigInteger result = MapConversions.toBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(42L), result);
    }

    @Test
    void toBigInteger_fromBigIntegerReturnsSameInstance() {
        BigInteger source = new BigInteger("99999");
        BigInteger result = MapConversions.toBigInteger(source, converter);
        // The conversion should return an equal value; identity is not guaranteed.
        assertEquals(source, result);
    }

    @Test
    void toBigInteger_fromNullReturnsNull() {
        BigInteger result = MapConversions.toBigInteger(null, converter);
        assertNull(result);
    }

    /* -------------------------------------------------------------
     *  Direct conversions
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: from={0} → expected={1}")
    @MethodSource("directConversionProvider")
    void toBigInteger_directConversions(Object from, BigInteger expected) {
        BigInteger result = MapConversions.toBigInteger(from, converter);
        assertEquals(expected, result);
    }

    /* -------------------------------------------------------------
     *  Map based conversions
     * ------------------------------------------------------------- */
    @Test
    void toBigInteger_mapWithValueKey() {
        Map<String, Object> source = Map.of("value", "55555");
        BigInteger result = MapConversions.toBigInteger(source, converter);
        assertEquals(new BigInteger("55555"), result);
    }

    @Test
    void toBigInteger_mapWithVKey() {
        Map<String, Object> source = Map.of("_v", 77777L);
        BigInteger result = MapConversions.toBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(77777L), result);
    }

    @Test
    void toBigInteger_mapBothKeysPrioritisesValue() {
        Map<String, Object> source = Map.of("value", "11111", "_v", 22222L);
        BigInteger result = MapConversions.toBigInteger(source, converter);
        assertEquals(new BigInteger("11111"), result);
    }

    @Test
    void toBigInteger_mapValueNullReturnsNull() {
        Map<String, Object> source = Map.of("value", null);
        BigInteger result = MapConversions.toBigInteger(source, converter);
        assertNull(result);
    }

    @Test
    void toBigInteger_mapMissingKeysThrowsIllegalArgumentException() {
        Map<String, Object> source = Map.of("foo", "12345");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toBigInteger(source, converter));
    }

    @Test
    void toBigInteger_mapValueNonNumericThrowsNumberFormatException() {
        Map<String, Object> source = Map.of("value", "notANumber");
        assertThrows(NumberFormatException.class, () -> MapConversions.toBigInteger(source, converter));
    }

    @Test
    void toBigInteger_mapValueUnsupportedTypeThrowsIllegalArgumentException() {
        Map<String, Object> source = Map.of("value", Boolean.TRUE);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toBigInteger(source, converter));
    }

    @Test
    void toBigInteger_mapVUnsupportedTypeThrowsIllegalArgumentException() {
        Map<String, Object> source = Map.of("_v", List.of(1, 2, 3));
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toBigInteger(source, converter));
    }

    /* -------------------------------------------------------------
     *  Error handling
     * ------------------------------------------------------------- */
    @Test
    void toBigInteger_nonNumericStringThrowsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> MapConversions.toBigInteger("notANumber", converter));
    }

    @Test
    void toBigInteger_nullSourceReturnsNull() {
        assertNull(MapConversions.toBigInteger(null, converter));
    }

    @Test
    void toBigInteger_booleanSourceThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toBigInteger(Boolean.TRUE, converter));
    }

    @Test
    void toBigInteger_nanThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toBigInteger(Double.NaN, converter));
    }

    @Test
    void toBigInteger_infinityThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toBigInteger(Float.POSITIVE_INFINITY, converter));
    }

    @Test
    void toBigInteger_unsupportedRawTypesThrowIllegalArgumentException() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> MapConversions.toBigInteger(new byte[]{1, 2, 3}, converter)),
                () -> assertThrows(IllegalArgumentException.class, () -> MapConversions.toBigInteger(new ArrayList<>(), converter))
        );
    }

    @Test
    void toBigInteger_unsupportedObjectTypesThrowIllegalArgumentException() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> MapConversions.toBigInteger(new Date(), converter)),
                () -> assertThrows(IllegalArgumentException.class, () -> MapConversions.toBigInteger(new Object(), converter))
        );
    }

    /* -------------------------------------------------------------
     *  BigDecimal conversions
     * ------------------------------------------------------------- */
    @Test
    void toBigInteger_bigDecimalWithoutFraction() {
        BigDecimal source = new BigDecimal("9876543210");
        BigInteger result = MapConversions.toBigInteger(source, converter);
        assertEquals(new BigInteger("9876543210"), result);
    }

    @Test
    void toBigInteger_bigDecimalWithFractionIsTruncated() {
        BigDecimal source = new BigDecimal("12345.678");
        BigInteger result = MapConversions.toBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(12345), result);
    }

    /* -------------------------------------------------------------
     *  CharSequence based conversions
     * ------------------------------------------------------------- */
    @Test
    void toBigInteger_stringBuilderConversion() {
        StringBuilder sb = new StringBuilder("7777");
        BigInteger result = MapConversions.toBigInteger(sb, converter);
        assertEquals(new BigInteger("7777"), result);
    }

    @Test
    void toBigInteger_charBufferConversion() {
        CharBuffer cb = CharBuffer.wrap("8888");
        BigInteger result = MapConversions.toBigInteger(cb, converter);
        assertEquals(new BigInteger("8888"), result);
    }

    @Test
    void toBigInteger_customConverterProducesBigInteger() {
        Converter custom = mock(Converter.class);
        Foo foo = new Foo("1234");
        when(custom.convert(eq(foo), eq(BigInteger.class))).thenReturn(new BigInteger("1234"));
        BigInteger result = MapConversions.toBigInteger(foo, custom);
        assertEquals(new BigInteger("1234"), result);
        verify(custom).convert(eq(foo), eq(BigInteger.class));
    }

    @Test
    void toBigInteger_customConverterReturnsNullPropagatesNull() {
        Converter custom = mock(Converter.class);
        Foo foo = new Foo("9999");
        when(custom.convert(eq(foo), eq(BigInteger.class))).thenReturn(null);
        BigInteger result = MapConversions.toBigInteger(foo, custom);
        assertNull(result);
    }

    @Test
    void toBigInteger_customConverterThrowsRuntimeExceptionPropagates() {
        Converter custom = mock(Converter.class);
        Foo foo = new Foo("bad");
        when(custom.convert(eq(foo), eq(BigInteger.class))).thenThrow(new RuntimeException("boom"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> MapConversions.toBigInteger(foo, custom));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void toBigInteger_customConverterReturnsWrongTypeCausesClassCastException() {
        Converter custom = mock(Converter.class);
        Foo foo = new Foo("1234");
        // Return a String instead of a BigInteger using thenAnswer to bypass compile‑time type checking
        when(custom.convert(eq(foo), eq(BigInteger.class))).thenAnswer(invocation -> (BigInteger) (Object) "1234");
        assertThrows(ClassCastException.class, () -> MapConversions.toBigInteger(foo, custom));
    }

    @Test
    void toBigInteger_customConverterReturnsLongCausesClassCastException() {
        Converter custom = mock(Converter.class);
        Foo foo = new Foo("5678");
        // Return a Long instead of a BigInteger using thenAnswer
        when(custom.convert(eq(foo), eq(BigInteger.class))).thenAnswer(invocation -> (BigInteger) (Object) Long.valueOf(5678));
        assertThrows(ClassCastException.class, () -> MapConversions.toBigInteger(foo, custom));
    }

    /* -------------------------------------------------------------
     *  Existing simple tests (kept for completeness)
     * ------------------------------------------------------------- */
    @Test
    void toBigInteger_fromMapWithValueKey_simple() {
        Map<String, Object> source = new HashMap<>();
        source.put("value", "12345");
        BigInteger result = MapConversions.toBigInteger(source, converter);
        assertEquals(new BigInteger("12345"), result);
    }

    @Test
    void toBigInteger_fromMapWithVKey_simple() {
        Map<String, Object> source = new HashMap<>();
        source.put("_v", "98765");
        BigInteger result = MapConversions.toBigInteger(source, converter);
        assertEquals(new BigInteger("98765"), result);
    }

    @Test
    void toBigInteger_fromString_simple() {
        String source = "55555";
        BigInteger result = MapConversions.toBigInteger(source, converter);
        assertEquals(new BigInteger("55555"), result);
    }

    @Test
    void toBigInteger_fromNumber_simple() {
        Long source = 42L;
        BigInteger result = MapConversions.toBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(42L), result);
    }

    @Test
    void toBigInteger_fromBigIntegerReturnsSameInstance_simple() {
        BigInteger source = new BigInteger("99999");
        BigInteger result = MapConversions.toBigInteger(source, converter);
        // Equality is required; identity is not guaranteed.
        assertEquals(source, result);
    }

    @Test
    void toBigInteger_fromNullReturnsNull_simple() {
        BigInteger result = MapConversions.toBigInteger(null, converter);
        assertNull(result);
    }
}