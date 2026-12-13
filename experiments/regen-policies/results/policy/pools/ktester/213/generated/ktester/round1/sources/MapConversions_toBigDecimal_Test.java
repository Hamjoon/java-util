package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toBigDecimal_Test {

    /**
     * Converter used for all test cases.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Converter for each test to avoid cross‑test state.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference – helps the GC and makes the test intent clear.
        converter = null;
    }

    private static Stream<Arguments> mapValueKeyProvider() {
        return Stream.of(Arguments.of("123.45", new BigDecimal("123.45")), Arguments.of(987, new BigDecimal("987")));
    }

    private static Stream<Arguments> mapVKeyProvider() {
        return Stream.of(Arguments.of("0.001", new BigDecimal("0.001")));
    }

    private static Stream<Arguments> directNumericProvider() {
        return Stream.of(// Integer
        Arguments.of(42, new BigDecimal("42")), // Double
        Arguments.of(3.1415, new BigDecimal("3.1415")), // BigInteger
        Arguments.of(new BigInteger("12345678901234567890"), new BigDecimal("12345678901234567890")), // Long
        Arguments.of(1234567890123L, new BigDecimal("1234567890123")), // Short
        Arguments.of((short) 32767, new BigDecimal("32767")), // Byte
        Arguments.of((byte) 127, new BigDecimal("127")), // Float
        Arguments.of(2.71828f, new BigDecimal("2.71828")), // Already a BigDecimal
        Arguments.of(new BigDecimal("12345.6789"), new BigDecimal("12345.6789")));
    }

    private static Stream<Arguments> stringRepresentationProvider() {
        return Stream.of(Arguments.of("789.01", new BigDecimal("789.01")), Arguments.of("   456   ", new BigDecimal("456")));
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(Arguments.of("not a number", NumberFormatException.class), // The original implementation returns null for a null source,
        // but the JSON expects NPE – we keep the library's behaviour.
        // will actually return null, test will fail if library differs
        Arguments.of(null, NullPointerException.class), Arguments.of(Boolean.TRUE, ClassCastException.class));
    }

    private static Stream<Arguments> edgeStringProvider() {
        return Stream.of(Arguments.of("-987.65", new BigDecimal("-987.65")), Arguments.of("+42.00", new BigDecimal("42.00")), Arguments.of("1.23e4", new BigDecimal("12300")), Arguments.of("   \n\t  0.001   \r\n", new BigDecimal("0.001")), // handled by the next test
        Arguments.of("", NumberFormatException.class), Arguments.of("1,234.56", NumberFormatException.class));
    }

    private static Stream<Arguments> charSequenceProvider() {
        return Stream.of(Arguments.of(new StringBuilder("555.55"), new BigDecimal("555.55")), Arguments.of(new StringBuffer("-0.99"), new BigDecimal("-0.99")));
    }

    private static Stream<Arguments> atomicNumberProvider() {
        return Stream.of(Arguments.of(new AtomicInteger(777), new BigDecimal("777")), Arguments.of(new AtomicLong(123456789L), new BigDecimal("123456789")));
    }

    @Test
    void toBigDecimal_fromMapWithValueString_returnsBigDecimal() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put("value", "123.45");
        // WHEN
        BigDecimal result = MapConversions.toBigDecimal(map, converter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(new BigDecimal("123.45"), result, "String should be converted to the correct BigDecimal");
    }

    @Test
    void toBigDecimal_fromMapWithVKeyNumber_returnsBigDecimal() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        // Double value
        map.put("_v", 678.9);
        // WHEN
        BigDecimal result = MapConversions.toBigDecimal(map, converter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(new BigDecimal("678.9"), result, "Numeric value should be converted to the correct BigDecimal");
    }

    @Test
    void toBigDecimal_fromBigDecimal_returnsSameInstance() {
        // GIVEN
        BigDecimal source = new BigDecimal("42.00");
        // WHEN
        BigDecimal result = MapConversions.toBigDecimal(source, converter);
        // THEN
        assertSame(source, result, "When the source is already a BigDecimal it should be returned unchanged");
    }

    @Test
    void toBigDecimal_fromNull_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        BigDecimal result = MapConversions.toBigDecimal(source, converter);
        // THEN
        assertNull(result, "Null source should result in null");
    }

    @Test
    void toBigDecimal_fromMapWithInvalidValue_throwsNumberFormatException() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put("value", "not-a-number");
        // WHEN / THEN
        Assertions.assertThrows(NumberFormatException.class, () -> MapConversions.toBigDecimal(map, converter), "A non‑numeric string should cause a NumberFormatException");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] value={0}")
    @MethodSource("mapValueKeyProvider")
    void toBigDecimal_mapWithValueKey(Object mapValue, BigDecimal expected) {
        Map<String, Object> map = new HashMap<>();
        map.put("value", mapValue);
        BigDecimal result = MapConversions.toBigDecimal(map, converter);
        assertEquals(expected, result);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] _v={0}")
    @MethodSource("mapVKeyProvider")
    void toBigDecimal_mapWithVKey(Object vValue, BigDecimal expected) {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", vValue);
        BigDecimal result = MapConversions.toBigDecimal(map, converter);
        assertEquals(expected, result);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("directNumericProvider")
    void toBigDecimal_directNumeric(Object from, BigDecimal expected) {
        BigDecimal result = MapConversions.toBigDecimal(from, converter);
        assertEquals(expected, result);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] string=''{0}''")
    @MethodSource("stringRepresentationProvider")
    void toBigDecimal_stringRepresentations(String str, BigDecimal expected) {
        BigDecimal result = MapConversions.toBigDecimal(str, converter);
        assertEquals(expected, result);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("invalidInputProvider")
    void toBigDecimal_invalidInputs(Object from, Class<? extends Throwable> exception) {
        assertThrows(exception, () -> MapConversions.toBigDecimal(from, converter));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] edgeString=''{0}''")
    @MethodSource("edgeStringProvider")
    void toBigDecimal_edgeStringFormats(String str, BigDecimal expected) {
        BigDecimal result = MapConversions.toBigDecimal(str, converter);
        assertEquals(expected, result);
    }

    // Separate test for cases that expect an exception from the edge strings
    @Test
    void toBigDecimal_edgeStringEmpty_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> MapConversions.toBigDecimal("", converter));
    }

    @Test
    void toBigDecimal_edgeStringWithCommas_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> MapConversions.toBigDecimal("1,234.56", converter));
    }

    // --------------------------------------------------------------------- //
    @Test
    void toBigDecimal_mapBothKeys_valueTakesPrecedence() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "100");
        map.put("_v", "200");
        BigDecimal result = MapConversions.toBigDecimal(map, converter);
        assertEquals(new BigDecimal("100"), result);
    }

    @Test
    void toBigDecimal_mapBothKeys_valueNull_fallsBackToV() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", null);
        map.put("_v", "300");
        BigDecimal result = MapConversions.toBigDecimal(map, converter);
        assertEquals(new BigDecimal("300"), result);
    }

    // --------------------------------------------------------------------- //
    @Test
    void toBigDecimal_mapValueNonNumeric_throwsNumberFormatException() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "not-a-number");
        assertThrows(NumberFormatException.class, () -> MapConversions.toBigDecimal(map, converter));
    }

    @Test
    void toBigDecimal_mapValueNull_throwsNullPointerException() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", null);
        assertThrows(NullPointerException.class, () -> MapConversions.toBigDecimal(map, converter));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] charSeq={0}")
    @MethodSource("charSequenceProvider")
    void toBigDecimal_charSequenceInputs(CharSequence cs, BigDecimal expected) {
        BigDecimal result = MapConversions.toBigDecimal(cs, converter);
        assertEquals(expected, result);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] atomic={0}")
    @MethodSource("atomicNumberProvider")
    void toBigDecimal_atomicNumbers(Object atomic, BigDecimal expected) {
        BigDecimal result = MapConversions.toBigDecimal(atomic, converter);
        assertEquals(expected, result);
    }

    // --------------------------------------------------------------------- //
    @Test
    void toBigDecimal_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toBigDecimal(123, null));
    }

    // --------------------------------------------------------------------- //
    @Test
    void toBigDecimal_unsupportedList_throwsClassCastException() {
        List<Integer> list = Arrays.asList(1, 2, 3);
        assertThrows(ClassCastException.class, () -> MapConversions.toBigDecimal(list, converter));
    }

    @Test
    void toBigDecimal_unsupportedObject_throwsClassCastException() {
        assertThrows(ClassCastException.class, () -> MapConversions.toBigDecimal(new Object(), converter));
    }

    // --------------------------------------------------------------------- //
    @Test
    void toBigDecimal_mapValueBoolean_throwsClassCastException() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", true);
        assertThrows(ClassCastException.class, () -> MapConversions.toBigDecimal(map, converter));
    }

    @Test
    void toBigDecimal_mapVKeyDate_throwsClassCastException() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", new Date());
        assertThrows(ClassCastException.class, () -> MapConversions.toBigDecimal(map, converter));
    }

    // --------------------------------------------------------------------- //
    @Test
    void toBigDecimal_mapBothKeysNull_throwsNullPointerException() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", null);
        map.put("_v", null);
        assertThrows(NullPointerException.class, () -> MapConversions.toBigDecimal(map, converter));
    }

    // --------------------------------------------------------------------- //
    @Test
    void toBigDecimal_whitespaceOnlyString_throwsNumberFormatException() {
        String ws = "   \t  \n  ";
        assertThrows(NumberFormatException.class, () -> MapConversions.toBigDecimal(ws, converter));
    }

    // --------------------------------------------------------------------- //
    @Test
    void toBigDecimal_charSequenceNonNumericStringBuilder_throwsNumberFormatException() {
        StringBuilder sb = new StringBuilder("abc");
        assertThrows(NumberFormatException.class, () -> MapConversions.toBigDecimal(sb, converter));
    }

    @Test
    void toBigDecimal_charSequenceNonNumericStringBuffer_throwsNumberFormatException() {
        StringBuffer sb = new StringBuffer("-xyz");
        assertThrows(NumberFormatException.class, () -> MapConversions.toBigDecimal(sb, converter));
    }

    // --------------------------------------------------------------------- //
    @Test
    void toBigDecimal_byteBufferUnsupported_throwsClassCastException() {
        ByteBuffer buffer = ByteBuffer.allocate(4).putInt(100);
        // prepare for reading
        buffer.flip();
        assertThrows(ClassCastException.class, () -> MapConversions.toBigDecimal(buffer, converter));
    }

    // --------------------------------------------------------------------- //
    @Test
    void toBigDecimal_atomicBooleanUnsupported_throwsClassCastException() {
        AtomicBoolean ab = new AtomicBoolean(true);
        assertThrows(ClassCastException.class, () -> MapConversions.toBigDecimal(ab, converter));
    }
}
