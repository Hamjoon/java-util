package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class Converter_convert2short_Test {

    /* ---------------------------------------------------------------------- */
    private void assertConversion(Object input, Object expected) {
        if (expected instanceof Class) {
            // Expected an exception.
            assertThrows((Class<? extends Throwable>) expected, () -> Converter.convert2short(input), () -> "Expected exception " + ((Class<?>) expected).getSimpleName() + " for input: " + input);
        } else {
            // Expected a numeric result.
            short actual = Converter.convert2short(input);
            short expectedShort = ((Number) expected).shortValue();
            assertEquals(expectedShort, actual, () -> "Conversion of " + input + " should yield " + expectedShort);
        }
    }

    static Stream<Arguments> nullInputProvider() {
        return Stream.of(Arguments.of(null, (short) 0));
    }

    static Stream<Arguments> numericConversionsProvider() {
        return Stream.of(// within range
        Arguments.of(123, (short) 123), Arguments.of(2000.75, (short) 2000), Arguments.of(32767, (short) 32767), Arguments.of(-32768, (short) -32768), // overflow – should raise IllegalArgumentException
        Arguments.of(32768, IllegalArgumentException.class), Arguments.of(40000, IllegalArgumentException.class), Arguments.of(-40000, IllegalArgumentException.class));
    }

    static Stream<Arguments> stringConversionsProvider() {
        return Stream.of(Arguments.of("42", (short) 42), Arguments.of(" -12 ", (short) -12), Arguments.of("32767", (short) 32767), Arguments.of("32768", NumberFormatException.class), Arguments.of("abc", NumberFormatException.class), // edge cases
        Arguments.of("", NumberFormatException.class), Arguments.of("   ", NumberFormatException.class), Arguments.of("+15", (short) 15), Arguments.of("0007", (short) 7), Arguments.of("12.34", NumberFormatException.class), Arguments.of("true", NumberFormatException.class), Arguments.of("false", NumberFormatException.class), // non‑breaking space + number
        Arguments.of("\u00A0 123", (short) 123), // mixed whitespace
        Arguments.of("\t\n\r 42 \u00A0", (short) 42), // narrow non‑breaking space
        Arguments.of("\u202F123", (short) 123));
    }

    static Stream<Arguments> otherTypeConversionsProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, (short) 1), Arguments.of(Boolean.FALSE, (short) 0), Arguments.of('A', (short) 65), Arguments.of('¢', (short) 162), Arguments.of((byte) 12, (short) 12), Arguments.of((byte) -128, (short) -128));
    }

    static Stream<Arguments> additionalNumericProvider() {
        return Stream.of(// Byte values
        Arguments.of((byte) 100, (short) 100), Arguments.of((byte) -128, (short) -128), // Short instances
        Arguments.of((short) 32767, (short) 32767), Arguments.of((short) -32768, (short) -32768), // Long values
        Arguments.of(12345L, (short) 12345), Arguments.of(32768L, IllegalArgumentException.class), Arguments.of(-32769L, IllegalArgumentException.class), // Double values – various scaling / truncation scenarios
        Arguments.of(123.9, (short) 123), Arguments.of(-123.9, (short) -123), Arguments.of(12.0, (short) 12), Arguments.of(1200.0, (short) 1200), Arguments.of(1250.0, (short) 1250), Arguments.of(1200000.0, IllegalArgumentException.class), Arguments.of(0.12, (short) 0), Arguments.of(0.00012, (short) 0), Arguments.of(1.2e-9, (short) 0), Arguments.of(1.2e-19, (short) 0), Arguments.of(1.2e+21, IllegalArgumentException.class));
    }

    static Stream<Arguments> objectConversionsProvider() {
        return Stream.of(// Float values
        Arguments.of(12.0f, (short) 12), Arguments.of(12.9f, (short) 12), Arguments.of(32767.0f, (short) 32767), Arguments.of(32768.0f, IllegalArgumentException.class), // Boolean duplicates (consistency)
        Arguments.of(Boolean.TRUE, (short) 1), Arguments.of(Boolean.FALSE, (short) 0), // Large Long
        Arguments.of(1234567890123456789L, IllegalArgumentException.class), // Integer within range
        Arguments.of(12345, (short) 12345), Arguments.of(-12345, (short) -12345), // Double with fractional part
        Arguments.of(12345.67, (short) 12345), Arguments.of(32767.9, (short) 32767), Arguments.of(-32768.9, (short) -32768), Arguments.of(32768.1, IllegalArgumentException.class), Arguments.of(-32769.1, IllegalArgumentException.class));
    }

    static Stream<Arguments> unsupportedTypesProvider() {
        return Stream.of(Arguments.of("not-a-number", NumberFormatException.class), Arguments.of(Collections.emptyMap(), IllegalArgumentException.class), Arguments.of(Collections.emptyList(), IllegalArgumentException.class), Arguments.of(Arrays.asList(1, 2, 3), IllegalArgumentException.class), // null again for consistency
        Arguments.of(null, (short) 0), Arguments.of("12345ABC", NumberFormatException.class), Arguments.of("0x1A", NumberFormatException.class), Arguments.of("0b1010", NumberFormatException.class), Arguments.of("1e3", NumberFormatException.class), Arguments.of("123.0", NumberFormatException.class), Arguments.of("   123   ", (short) 123), Arguments.of("\t\n\r 42 \u00A0", (short) 42));
    }

    static Stream<Arguments> specialConversionsProvider() {
        return Stream.of(// Single‑character strings
        Arguments.of("Z", (short) 90), Arguments.of("¢", (short) 162), Arguments.of("A", (short) 65), // Emoji – code point 128512 → overflow
        Arguments.of("😀", IllegalArgumentException.class), // Integer sanity checks
        Arguments.of(0, (short) 0), Arguments.of(1, (short) 1), Arguments.of(127, (short) 127), Arguments.of(-128, (short) -128), // CharBuffer with more than one character – overflow
        Arguments.of(CharBuffer.wrap("AB"), IllegalArgumentException.class), // ByteBuffer with only one byte – insufficient for a short
        Arguments.of(ByteBuffer.allocate(1).put((byte) 0x01).flip(), IllegalArgumentException.class), // Atomic types overflow
        Arguments.of(new AtomicInteger(40000), IllegalArgumentException.class), Arguments.of(new AtomicLong(40000L), IllegalArgumentException.class));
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

    @Test
    void convertNullReturnsZero() {
        short result = Converter.convert2short(null);
        assertEquals((short) 0, result, "Null input should be converted to 0");
    }

    @Test
    void convertFromShortReturnsSameValue() {
        short original = 123;
        short result = Converter.convert2short(original);
        assertEquals(original, result);
    }

    @Test
    void convertFromInteger() {
        Integer source = 321;
        // truncates to low 16 bits
        short expected = source.shortValue();
        short result = Converter.convert2short(source);
        assertEquals(expected, result);
    }

    @Test
    void convertFromLong() {
        Long source = 400L;
        short expected = source.shortValue();
        short result = Converter.convert2short(source);
        assertEquals(expected, result);
    }

    @Test
    void convertFromStringNumeric() {
        String source = "257";
        short expected = Short.parseShort(source);
        short result = Converter.convert2short(source);
        assertEquals(expected, result);
    }

    @Test
    void convertFromStringBooleanTrue() {
        String source = "true";
        short result = Converter.convert2short(source);
        assertEquals((short) 1, result, "String \"true\" should convert to 1");
    }

    @Test
    void convertFromStringBooleanFalse() {
        String source = "false";
        short result = Converter.convert2short(source);
        assertEquals((short) 0, result, "String \"false\" should convert to 0");
    }

    @Test
    void convertFromBooleanTrue() {
        Boolean source = Boolean.TRUE;
        short result = Converter.convert2short(source);
        assertEquals((short) 1, result);
    }

    @Test
    void convertFromBooleanFalse() {
        Boolean source = Boolean.FALSE;
        short result = Converter.convert2short(source);
        assertEquals((short) 0, result);
    }

    @Test
    void convertFromByte() {
        Byte source = (byte) 12;
        short result = Converter.convert2short(source);
        assertEquals((short) 12, result);
    }

    @Test
    void convertFromChar() {
        // Unicode 65
        Character source = 'A';
        short result = Converter.convert2short(source);
        assertEquals((short) 65, result);
    }

    @Test
    void convertFromBigDecimal() {
        java.math.BigDecimal source = new java.math.BigDecimal("12345");
        short expected = source.shortValue();
        short result = Converter.convert2short(source);
        assertEquals(expected, result);
    }

    @Test
    void convertFromBigInteger() {
        java.math.BigInteger source = new java.math.BigInteger("32767");
        short expected = source.shortValue();
        short result = Converter.convert2short(source);
        assertEquals(expected, result);
    }

    @Test
    void convertFromUnsupportedTypeReturnsZeroOrThrows() {
        // The Converter is very permissive; for an unknown type it typically returns 0.
        // We assert that the result is the primitive default (0) rather than an exception.
        Object source = new Object();
        short result = Converter.convert2short(source);
        assertEquals((short) 0, result);
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] null → {1}")
    @MethodSource("nullInputProvider")
    void testNullInput(Object input, Object expected) {
        assertConversion(input, expected);
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} → {1}")
    @MethodSource("numericConversionsProvider")
    void testNumericConversions(Object input, Object expected) {
        assertConversion(input, expected);
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] \"{0}\" → {1}")
    @MethodSource("stringConversionsProvider")
    void testStringConversions(Object input, Object expected) {
        assertConversion(input, expected);
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} ({1}) → {2}")
    @MethodSource("otherTypeConversionsProvider")
    void testOtherTypeConversions(Object input, Object expected) {
        assertConversion(input, expected);
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} ({1}) → {2}")
    @MethodSource("additionalNumericProvider")
    void testAdditionalNumericTypes(Object input, Object expected) {
        assertConversion(input, expected);
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} ({1}) → {2}")
    @MethodSource("objectConversionsProvider")
    void testObjectConversions(Object input, Object expected) {
        assertConversion(input, expected);
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} ({1}) → {2}")
    @MethodSource("unsupportedTypesProvider")
    void testUnsupportedTypes(Object input, Object expected) {
        assertConversion(input, expected);
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} → {2}")
    @MethodSource("specialConversionsProvider")
    void testSpecialConversions(Object input, Object expected) {
        assertConversion(input, expected);
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} → {2}")
    @MethodSource("temporalTypesProvider")
    void testTemporalTypes(Object input, Object expected) {
        assertConversion(input, expected);
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} → {2}")
    @MethodSource("bigNumberTypesProvider")
    void testBigNumberTypes(Object input, Object expected) {
        assertConversion(input, expected);
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] \"{0}\" → {2}")
    @MethodSource("overflowStringFormatsProvider")
    void testOverflowStringFormats(Object input, Object expected) {
        assertConversion(input, expected);
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} → {2}")
    @MethodSource("unsupportedObjectTypesProvider")
    void testUnsupportedObjectTypes(Object input, Object expected) {
        assertConversion(input, expected);
    }
}
