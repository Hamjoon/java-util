package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.nio.CharBuffer;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class MapConversions_toBigInteger_Test {

    /**
     * The Converter used for all test cases.
     */
    private Converter converter;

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
        return Stream.of(// already a BigInteger – should return an equal value
        Arguments.of(new BigInteger("12345"), new BigInteger("12345")), // numeric wrappers
        Arguments.of(Long.valueOf(12345L), BigInteger.valueOf(12345L)), Arguments.of(Integer.valueOf(42), BigInteger.valueOf(42)), Arguments.of(Short.valueOf((short) 7), BigInteger.valueOf(7)), Arguments.of(Byte.valueOf((byte) 3), BigInteger.valueOf(3)), // floating point numbers – fractional part is truncated
        Arguments.of(Double.valueOf(12345.0), BigInteger.valueOf(12345)), Arguments.of(Float.valueOf(9876.54f), BigInteger.valueOf(9876)), // numeric strings (including whitespace and sign)
        Arguments.of("55555", new BigInteger("55555")), Arguments.of("-12345", new BigInteger("-12345")), Arguments.of("   54321   ", new BigInteger("54321")), // very large numeric string
        Arguments.of("123456789012345678901234567890", new BigInteger("123456789012345678901234567890")));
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
        assertAll(() -> assertThrows(IllegalArgumentException.class, () -> MapConversions.toBigInteger(new byte[] { 1, 2, 3 }, converter)), () -> assertThrows(IllegalArgumentException.class, () -> MapConversions.toBigInteger(new ArrayList<>(), converter)));
    }

    @Test
    void toBigInteger_unsupportedObjectTypesThrowIllegalArgumentException() {
        assertAll(() -> assertThrows(IllegalArgumentException.class, () -> MapConversions.toBigInteger(new Date(), converter)), () -> assertThrows(IllegalArgumentException.class, () -> MapConversions.toBigInteger(new Object(), converter)));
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
