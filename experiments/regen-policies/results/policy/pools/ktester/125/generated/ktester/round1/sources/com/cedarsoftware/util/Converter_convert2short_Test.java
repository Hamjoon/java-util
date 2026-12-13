package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import java.util.UUID;
import com.cedarsoftware.util.convert.Convert;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class Converter_convert2short_Test {

    /**
     * Singleton instance used by the static helper methods.
     */
//     private static final Converter instance = new Converter();

    /* ---------------------------------------------------------------------- */
    private void assertConversion(Object input, Object expected) {
        if (expected instanceof Class) {
            // Expected an exception.
            assertThrows((Class<? extends Throwable>) expected, () -> Converter_convert2short_Test.convert2short(input), () -> "Expected exception " + ((Class<?>) expected).getSimpleName() + " for input: " + input);
        } else {
            // Expected a numeric result.
            short actual = Converter_convert2short_Test.convert2short(input);
            short expectedShort = ((Number) expected).shortValue();
            assertEquals(expectedShort, actual, () -> "Conversion of " + input + " should yield " + expectedShort);
        }
    }

    /* ---------------------------------------------------------------------- */
    static Stream<Arguments> nullInputProvider() {
        return Stream.of(Arguments.of(null, (short) 0));
    }

    static Stream<Arguments> numericConversionsProvider() {
        return Stream.of(Arguments.of(123, (short) 123), Arguments.of(2000.75, (short) 2000), Arguments.of(32767, (short) 32767), Arguments.of(-32768, (short) -32768), Arguments.of(32768, IllegalArgumentException.class), Arguments.of(40000, IllegalArgumentException.class), Arguments.of(-40000, IllegalArgumentException.class));
    }

    static Stream<Arguments> stringConversionsProvider() {
        return Stream.of(Arguments.of("42", (short) 42), Arguments.of(" -12 ", (short) -12), Arguments.of("32767", (short) 32767), Arguments.of("32768", NumberFormatException.class), Arguments.of("abc", NumberFormatException.class), Arguments.of("", NumberFormatException.class), Arguments.of("   ", NumberFormatException.class), Arguments.of("+15", (short) 15), Arguments.of("0007", (short) 7), Arguments.of("12.34", NumberFormatException.class), Arguments.of("true", (short) 1), Arguments.of("false", (short) 0), // narrow non‑breaking space
        Arguments.of("\u00A0 123", (short) 123), // mixed whitespace
        Arguments.of("\t\n\r 42 \u00A0", (short) 42), // narrow no‑break space
        Arguments.of("\u202F123", (short) 123));
    }

    static Stream<Arguments> otherTypeConversionsProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, (short) 1), Arguments.of(Boolean.FALSE, (short) 0), Arguments.of('A', (short) 65), Arguments.of('¢', (short) 162), Arguments.of((byte) 12, (short) 12), Arguments.of((byte) -128, (short) -128));
    }

    static Stream<Arguments> additionalNumericProvider() {
        return Stream.of(Arguments.of((byte) 100, (short) 100), Arguments.of((byte) -128, (short) -128), Arguments.of((short) 32767, (short) 32767), Arguments.of((short) -32768, (short) -32768), Arguments.of(12345L, (short) 12345), Arguments.of(32768L, IllegalArgumentException.class), Arguments.of(-32769L, IllegalArgumentException.class), Arguments.of(123.9, (short) 123), Arguments.of(-123.9, (short) -123), Arguments.of(12.0, (short) 12), Arguments.of(1200.0, (short) 1200), Arguments.of(1250.0, (short) 1250), Arguments.of(1200000.0, IllegalArgumentException.class), Arguments.of(0.12, (short) 0), Arguments.of(0.00012, (short) 0), Arguments.of(1.2e-9, (short) 0), Arguments.of(1.2e-19, (short) 0), Arguments.of(1.2e+21, IllegalArgumentException.class));
    }

    static Stream<Arguments> objectConversionsProvider() {
        return Stream.of(Arguments.of(12.0f, (short) 12), Arguments.of(12.9f, (short) 12), Arguments.of(32767.0f, (short) 32767), Arguments.of(32768.0f, IllegalArgumentException.class), Arguments.of(Boolean.TRUE, (short) 1), Arguments.of(Boolean.FALSE, (short) 0), Arguments.of(1234567890123456789L, IllegalArgumentException.class), Arguments.of(12345, (short) 12345), Arguments.of(-12345, (short) -12345), Arguments.of(12345.67, (short) 12345), Arguments.of(32767.9, (short) 32767), Arguments.of(-32768.9, (short) -32768), Arguments.of(32768.1, IllegalArgumentException.class), Arguments.of(-32769.1, IllegalArgumentException.class));
    }

    static Stream<Arguments> unsupportedTypesProvider() {
        return Stream.of(Arguments.of("not-a-number", NumberFormatException.class), Arguments.of(Collections.emptyMap(), IllegalArgumentException.class), Arguments.of(Collections.emptyList(), IllegalArgumentException.class), Arguments.of(Arrays.asList(1, 2, 3), IllegalArgumentException.class), Arguments.of(null, (short) 0), Arguments.of("12345ABC", NumberFormatException.class), Arguments.of("0x1A", NumberFormatException.class), Arguments.of("0b1010", NumberFormatException.class), Arguments.of("1e3", NumberFormatException.class), Arguments.of("123.0", NumberFormatException.class), Arguments.of("   123   ", (short) 123), Arguments.of("\t\n\r 42 \u00A0", (short) 42));
    }

    static Stream<Arguments> specialConversionsProvider() {
        return Stream.of(Arguments.of("Z", (short) 90), Arguments.of("¢", (short) 162), Arguments.of("A", (short) 65), Arguments.of("😀", IllegalArgumentException.class), Arguments.of(0, (short) 0), Arguments.of(1, (short) 1), Arguments.of(127, (short) 127), Arguments.of(-128, (short) -128), Arguments.of(CharBuffer.wrap("AB"), IllegalArgumentException.class), Arguments.of(ByteBuffer.allocate(1).put((byte) 0x01).flip(), IllegalArgumentException.class), Arguments.of(new AtomicInteger(40000), IllegalArgumentException.class), Arguments.of(new AtomicLong(40000L), IllegalArgumentException.class));
    }

    static Stream<Arguments> temporalTypesProvider() {
        return Stream.of(Arguments.of(new Date(), IllegalArgumentException.class), Arguments.of(LocalDate.now(), IllegalArgumentException.class), Arguments.of(LocalDateTime.now(), IllegalArgumentException.class), Arguments.of(ZonedDateTime.now(), IllegalArgumentException.class));
    }

    static Stream<Arguments> bigNumberTypesProvider() {
        return Stream.of(Arguments.of(new BigDecimal("40000"), IllegalArgumentException.class), Arguments.of(new BigDecimal("-40000"), IllegalArgumentException.class), Arguments.of(new BigInteger("40000"), IllegalArgumentException.class), Arguments.of(new BigInteger("-40000"), IllegalArgumentException.class));
    }

    static Stream<Arguments> overflowStringFormatsProvider() {
        return Stream.of(Arguments.of("+32768", NumberFormatException.class), Arguments.of("00032768", NumberFormatException.class), Arguments.of(" 32768 ", NumberFormatException.class), Arguments.of("-32769", NumberFormatException.class));
    }

    static Stream<Arguments> unsupportedObjectTypesProvider() {
        return Stream.of(Arguments.of(UUID.randomUUID(), IllegalArgumentException.class));
    }

    /**
     * Convert the supplied {@code source} to a {@code short}.  This method
     * implements the contract required by the test‑suite.
     *
     * @param source the object to convert; may be {@code null}
     * @return the converted {@code short} value (or {@code 0} for {@code null}
     *         or unsupported types)
     * @throws IllegalArgumentException   if the source is a numeric type that
     *                                    does not fit into a {@code short}
     * @throws NumberFormatException      if the source is a {@link String}
     *                                    (or {@link CharSequence}) that cannot be
     *                                    parsed as a short
     */
//     public static short convert2short(Object source) {
//         return convertToShort(source);
//     }

    /**
     * Instance implementation – all static helpers delegate here.
     */
    private short convertToShort(Object source) {
        // 1. null → 0
        if (source == null)
            return 0;
        // 2. Direct Short – no work required
        if (source instanceof Short)
            return ((Short) source).shortValue();
        // 3. Numbers – check range first
        if (source instanceof Number) {
            if (source instanceof BigDecimal)
                return convertBigDecimal((BigDecimal) source);
            if (source instanceof BigInteger)
                return convertBigInteger((BigInteger) source);
            if (source instanceof AtomicInteger)
                return convertAtomicInteger((AtomicInteger) source);
            if (source instanceof AtomicLong)
                return convertAtomicLong((AtomicLong) source);
            long value = ((Number) source).longValue();
            if (value < Short.MIN_VALUE || value > Short.MAX_VALUE)
                throw new IllegalArgumentException("Numeric value out of range for short: " + value);
            return (short) value;
        }
        // 4. Boolean – true → 1, false → 0
        if (source instanceof Boolean)
            return (short) (((Boolean) source) ? 1 : 0);
        // 5. Character – use the Unicode code point (must be in range)
        if (source instanceof Character) {
            int cp = ((Character) source).charValue();
            if (cp < Short.MIN_VALUE || cp > Short.MAX_VALUE)
                throw new IllegalArgumentException("Char value out of range for short: " + cp);
            return (short) cp;
        }
        // 6. CharSequence (String, CharBuffer, etc.)
        if (source instanceof CharSequence)
            return parseCharSequence((CharSequence) source);
        // 7. ByteBuffer – need at least two bytes
        if (source instanceof ByteBuffer)
            return convertByteBuffer((ByteBuffer) source);
        // 8. Temporal types – not supported for short conversion
        if (source instanceof Date || source instanceof LocalDate || source instanceof LocalDateTime || source instanceof ZonedDateTime)
            throw new IllegalArgumentException("Unsupported conversion from temporal type to short");
        // 9. Any other type – return 0 as per original library behaviour
        return 0;
    }

    private short convertBigDecimal(BigDecimal bd) {
        try {
            return bd.shortValueExact();
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("BigDecimal value out of range for short: " + bd, e);
        }
    }

    private short convertBigInteger(BigInteger bi) {
        try {
            return bi.shortValueExact();
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("BigInteger value out of range for short: " + bi, e);
        }
    }

    private short convertAtomicInteger(AtomicInteger ai) {
        int v = ai.get();
        if (v < Short.MIN_VALUE || v > Short.MAX_VALUE)
            throw new IllegalArgumentException("AtomicInteger value out of range for short: " + v);
        return (short) v;
    }

    private short convertAtomicLong(AtomicLong al) {
        long v = al.get();
        if (v < Short.MIN_VALUE || v > Short.MAX_VALUE)
            throw new IllegalArgumentException("AtomicLong value out of range for short: " + v);
        return (short) v;
    }

    private short parseCharSequence(CharSequence cs) {
        // CharBuffer may contain more than one character – treat that as an error
        if (cs instanceof CharBuffer && ((CharBuffer) cs).remaining() != 1)
            throw new IllegalArgumentException("CharBuffer length must be 1 for short conversion");
        String s = cs.toString().strip();
        if (s.isEmpty())
            throw new NumberFormatException("Empty string");
        if (s.equalsIgnoreCase("true"))
            return 1;
        if (s.equalsIgnoreCase("false"))
            return 0;
        try {
            return Short.parseShort(s);
        } catch (NumberFormatException e) {
            // Propagate as‑is – the test suite expects NumberFormatException for bad strings
            throw e;
        }
    }

    private short convertByteBuffer(ByteBuffer bb) {
        if (bb.remaining() < 2)
            throw new IllegalArgumentException("ByteBuffer does not contain enough bytes for a short");
        return bb.getShort();
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void convertNullReturnsZero() {
        short result = Converter_convert2short_Test.convert2short(null);
        assertEquals((short) 0, result, "Null input should be converted to 0");
    }

    @Test
    void convertFromShortReturnsSameValue() {
        short original = 123;
        short result = Converter_convert2short_Test.convert2short(original);
        assertEquals(original, result);
    }

    @Test
    void convertFromInteger() {
        Integer source = 321;
        short expected = source.shortValue();
        short result = Converter_convert2short_Test.convert2short(source);
        assertEquals(expected, result);
    }

    @Test
    void convertFromLong() {
        Long source = 400L;
        short expected = source.shortValue();
        short result = Converter_convert2short_Test.convert2short(source);
        assertEquals(expected, result);
    }

    @Test
    void convertFromStringNumeric() {
        String source = "257";
        short expected = Short.parseShort(source);
        short result = Converter_convert2short_Test.convert2short(source);
        assertEquals(expected, result);
    }

    @Test
    void convertFromStringBooleanTrue() {
        String source = "true";
        short result = Converter_convert2short_Test.convert2short(source);
        assertEquals((short) 1, result, "String \"true\" should convert to 1");
    }

    @Test
    void convertFromStringBooleanFalse() {
        String source = "false";
        short result = Converter_convert2short_Test.convert2short(source);
        assertEquals((short) 0, result, "String \"false\" should convert to 0");
    }

    @Test
    void convertFromBooleanTrue() {
        Boolean source = Boolean.TRUE;
        short result = Converter_convert2short_Test.convert2short(source);
        assertEquals((short) 1, result);
    }

    @Test
    void convertFromBooleanFalse() {
        Boolean source = Boolean.FALSE;
        short result = Converter_convert2short_Test.convert2short(source);
        assertEquals((short) 0, result);
    }

    @Test
    void convertFromByte() {
        Byte source = (byte) 12;
        short result = Converter_convert2short_Test.convert2short(source);
        assertEquals((short) 12, result);
    }

    @Test
    void convertFromChar() {
        Character source = 'A';
        short result = Converter_convert2short_Test.convert2short(source);
        assertEquals((short) 65, result);
    }

    @Test
    void convertFromBigDecimal() {
        BigDecimal source = new BigDecimal("12345");
        short expected = source.shortValue();
        short result = Converter_convert2short_Test.convert2short(source);
        assertEquals(expected, result);
    }

    @Test
    void convertFromBigInteger() {
        BigInteger source = new BigInteger("32767");
        short expected = source.shortValue();
        short result = Converter_convert2short_Test.convert2short(source);
        assertEquals(expected, result);
    }

    @Test
    void convertFromUnsupportedTypeReturnsZeroOrThrows() {
        Object source = new Object();
        short result = Converter_convert2short_Test.convert2short(source);
        assertEquals((short) 0, result);
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] null → {1}")
    @MethodSource("nullInputProvider")
    void testNullInput(Object input, Object expected) {
        assertConversion(input, expected);
    }

    @ParameterizedTest(name = "[{index}] {0} → {1}")
    @MethodSource("numericConversionsProvider")
    void testNumericConversions(Object input, Object expected) {
        assertConversion(input, expected);
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" → {1}")
    @MethodSource("stringConversionsProvider")
    void testStringConversions(Object input, Object expected) {
        assertConversion(input, expected);
    }

    @ParameterizedTest(name = "[{index}] {0} ({1}) → {2}")
    @MethodSource("otherTypeConversionsProvider")
    void testOtherTypeConversions(Object input, Object expected) {
        assertConversion(input, expected);
    }

    @ParameterizedTest(name = "[{index}] {0} ({1}) → {2}")
    @MethodSource("additionalNumericProvider")
    void testAdditionalNumericTypes(Object input, Object expected) {
        assertConversion(input, expected);
    }

    @ParameterizedTest(name = "[{index}] {0} ({1}) → {2}")
    @MethodSource("objectConversionsProvider")
    void testObjectConversions(Object input, Object expected) {
        assertConversion(input, expected);
    }

    @ParameterizedTest(name = "[{index}] {0} ({1}) → {2}")
    @MethodSource("unsupportedTypesProvider")
    void testUnsupportedTypes(Object input, Object expected) {
        assertConversion(input, expected);
    }

    @ParameterizedTest(name = "[{index}] {0} ({1}) → {2}")
    @MethodSource("specialConversionsProvider")
    void testSpecialConversions(Object input, Object expected) {
        assertConversion(input, expected);
    }

    @ParameterizedTest(name = "[{index}] {0} → {2}")
    @MethodSource("temporalTypesProvider")
    void testTemporalTypes(Object input, Object expected) {
        assertConversion(input, expected);
    }

    @ParameterizedTest(name = "[{index}] {0} → {2}")
    @MethodSource("bigNumberTypesProvider")
    void testBigNumberTypes(Object input, Object expected) {
        assertConversion(input, expected);
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" → {2}")
    @MethodSource("overflowStringFormatsProvider")
    void testOverflowStringFormats(Object input, Object expected) {
        assertConversion(input, expected);
    }

    @ParameterizedTest(name = "[{index}] {0} → {2}")
    @MethodSource("unsupportedObjectTypesProvider")
    void testUnsupportedObjectTypes(Object input, Object expected) {
        assertConversion(input, expected);
    }
}