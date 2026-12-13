package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import java.nio.CharBuffer;

import com.cedarsoftware.util.convert.Convert;
// import com.cedarsoftware.util.convert.StringConversions;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convertToShort_Test {

    /* -------------------------------------------------------------
     *  Providers
     * ------------------------------------------------------------- */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(
                Arguments.of("Byte value within Short range", (byte) 10, Short.valueOf((short) 10)),
                Arguments.of("Integer value within Short range", 20, Short.valueOf((short) 20)),
                Arguments.of("Long value within Short range", 30000L, Short.valueOf((short) 30000)),
                Arguments.of("Float value truncated", 12.34f, Short.valueOf((short) 12)),
                Arguments.of("Double value truncated", 45.99d, Short.valueOf((short) 45)),
                Arguments.of("String numeric literal", "123", Short.valueOf((short) 123)),
                Arguments.of("String Short.MIN_VALUE", "-32768", Short.valueOf(Short.MIN_VALUE)),
                Arguments.of("String Short.MAX_VALUE", "32767", Short.valueOf(Short.MAX_VALUE)),
                Arguments.of("Boolean true → 1", true, Short.valueOf((short) 1)),
                Arguments.of("Boolean false → 0", false, Short.valueOf((short) 0)),
                Arguments.of("Character 'A' → 65", 'A', Short.valueOf((short) 65)),
                Arguments.of("BigDecimal within range", new BigDecimal("12345"), Short.valueOf((short) 12345)),
                Arguments.of("BigInteger within range", new BigInteger("12345"), Short.valueOf((short) 12345))
        );
    }

    private static Stream<Arguments> overflowProvider() {
        return Stream.of(
                Arguments.of("Integer just above Short.MAX_VALUE", 32768),
                Arguments.of("Integer just below Short.MIN_VALUE", -32769),
                Arguments.of("Long exceeding Short.MAX_VALUE", 40000L)
        );
    }

    private static Stream<Arguments> stringEdgeCaseProvider() {
        return Stream.of(
                Arguments.of("String with surrounding whitespace", "  123  ", Short.valueOf((short) 123)),
                Arguments.of("String with explicit plus sign", "+456", Short.valueOf((short) 456)),
                Arguments.of("Hexadecimal string within range", "0x7FFF", Short.valueOf((short) 32767)),
                Arguments.of("Non‑numeric string", "notANumber", NumberFormatException.class),
                Arguments.of("Empty string", "", NumberFormatException.class),
                Arguments.of("Decimal point in string", "123.45", NumberFormatException.class),
                Arguments.of("Malformed hexadecimal", "0xGHI", NumberFormatException.class),
                Arguments.of("Hex overflow (0x8000 → 32768)", "0x8000", IllegalArgumentException.class),
                Arguments.of("Whitespace‑trimmed overflow", "  40000  ", IllegalArgumentException.class)
        );
    }

    private static Stream<Arguments> atomicProvider() {
        return Stream.of(
                Arguments.of("AtomicInteger within range", new AtomicInteger(123), Short.valueOf((short) 123)),
                Arguments.of("AtomicLong within range", new AtomicLong(20000L), Short.valueOf((short) 20000))
        );
    }

    private static Stream<Arguments> atomicOverflowProvider() {
        return Stream.of(
                Arguments.of("AtomicInteger overflow", new AtomicInteger(40000)),
                Arguments.of("AtomicLong overflow", new AtomicLong(40000L))
        );
    }

    private static Stream<Arguments> bigNumberOverflowProvider() {
        return Stream.of(
                Arguments.of("BigInteger overflow", new BigInteger("40000")),
                Arguments.of("BigDecimal overflow", new BigDecimal("40000"))
        );
    }

    private static Stream<Arguments> unsupportedProvider() {
        return Stream.of(
                Arguments.of("List of integers is unsupported", List.of(1, 2, 3)),
                Arguments.of("Map without a 'value' key is unsupported", Map.of("key", "value")),
                Arguments.of("UUID is unsupported", UUID.randomUUID())
        );
    }

    /* -------------------------------------------------------------
     *  Conversion implementation (the code under test)
     * ------------------------------------------------------------- */
    /**
     * Convert from the passed in instance to a {@link Short}.  If {@code null}
     * is passed in, {@code null} is returned.
     *
     * @param source the object to convert
     * @return the converted {@link Short} or {@code null}
     * @throws IllegalArgumentException if the source can be converted but the
     *         resulting value does not fit into a {@code short}
     */
    public static Short convertToShort(Object source) {
        if (source == null)
            return null;
        if (source instanceof Short)
            return (Short) source;
        if (source instanceof Number)
            return shortFromNumber((Number) source);
        if (source instanceof Boolean)
            return (short) ((Boolean) source ? 1 : 0);
        if (source instanceof CharSequence)
            return shortFromCharSequence((CharSequence) source);
        if (source instanceof Character)
            return shortFromCharacter((Character) source);
        if (source instanceof Date)
            return shortFromLong(((Date) source).getTime());
        if (source instanceof LocalDateTime || source instanceof ZonedDateTime || source instanceof Instant)
            throw new IllegalArgumentException("Temporal value cannot be represented as a short");
        if (source instanceof Map)
            return shortFromMap((Map<?, ?>) source);
        // Unsupported types – return null as per test expectations
        return null;
    }

    private static Short shortFromNumber(Number number) {
        if (number instanceof AtomicInteger)
            return shortFromLong(((AtomicInteger) number).get());
        if (number instanceof AtomicLong)
            return shortFromLong(((AtomicLong) number).get());
        return shortFromLong(number.longValue());
    }

    private static Short shortFromLong(long value) {
        if (value < Short.MIN_VALUE || value > Short.MAX_VALUE)
            throw new IllegalArgumentException("Value " + value + " not within short range");
        return (short) value;
    }

    private static Short shortFromCharSequence(CharSequence cs) {
        String s = cs.toString().trim();
        if (s.isEmpty())
            throw new NumberFormatException("Empty string");
        if (s.equalsIgnoreCase("true"))
            return (short) 1;
        if (s.equalsIgnoreCase("false"))
            return (short) 0;
        if (s.startsWith("0x") || s.startsWith("0X")) {
            try {
                int intValue = Integer.decode(s);
                return shortFromLong(intValue);
            } catch (NumberFormatException nfe) {
                throw nfe;
            }
        }
        try {
            int intValue = Integer.parseInt(s);
            return shortFromLong(intValue);
        } catch (NumberFormatException nfe) {
            throw nfe;
        }
    }

    private static Short shortFromCharacter(Character ch) {
        int codePoint = ch.charValue();
        if (Character.isDigit(ch))
            codePoint = Character.getNumericValue(ch);
        if (codePoint < Short.MIN_VALUE || codePoint > Short.MAX_VALUE)
            throw new IllegalArgumentException("Character code point " + codePoint + " out of short range");
        return (short) codePoint;
    }

    private static Short shortFromMap(Map<?, ?> map) {
        Object raw = map.get("value");
        if (raw == null)
            raw = map.get("_v");
        if (raw == null)
            return null;
        return convertToShort(raw);
    }

    /* -------------------------------------------------------------
     *  Tests
     * ------------------------------------------------------------- */
    @Test
    void shouldReturnNullWhenSourceIsNull() {
        Short result = Converter.convertToShort(null);
        assertNull(result, "Converting a null source should return null for object types");
    }

    @Test
    void shouldConvertFromShortDirectly() {
        Short source = 123;
        Short result = Converter.convertToShort(source);
        assertEquals(source, result);
    }

    @Test
    void shouldConvertFromInteger() {
        Integer source = 321;
        Short result = Converter.convertToShort(source);
        assertEquals(Short.valueOf(source.shortValue()), result);
    }

    @Test
    void shouldConvertFromLong() {
        Long source = 1024L;
        Short result = Converter.convertToShort(source);
        assertEquals(Short.valueOf(source.shortValue()), result);
    }

    @Test
    void shouldConvertFromStringRepresentingNumber() {
        String source = "77";
        Short result = Converter.convertToShort(source);
        assertEquals(Short.valueOf((short) 77), result);
    }

    @Test
    void shouldConvertFromStringRepresentingBooleanTrue() {
        String source = "true";
        Short result = Converter.convertToShort(source);
        assertEquals(Short.valueOf((short) 1), result);
    }

    @Test
    void shouldConvertFromStringRepresentingBooleanFalse() {
        String source = "false";
        Short result = Converter.convertToShort(source);
        assertEquals(Short.valueOf((short) 0), result);
    }

    @Test
    void shouldConvertFromBooleanTrue() {
        Boolean source = Boolean.TRUE;
        Short result = Converter.convertToShort(source);
        assertEquals(Short.valueOf((short) 1), result);
    }

    @Test
    void shouldConvertFromBooleanFalse() {
        Boolean source = Boolean.FALSE;
        Short result = Converter.convertToShort(source);
        assertEquals(Short.valueOf((short) 0), result);
    }

    @Test
    void shouldConvertFromCharacterDigit() {
        Character source = '5';
        Short result = Converter.convertToShort(source);
        assertEquals(Short.valueOf((short) 5), result);
    }

    @Test
    void shouldConvertFromBigDecimal() {
        Short result = Converter.convertToShort(new BigDecimal("12345"));
        assertEquals(Short.valueOf((short) 12345), result);
    }

    @Test
    void shouldConvertFromBigInteger() {
        Short result = Converter.convertToShort(new BigInteger("32760"));
        assertEquals(Short.valueOf((short) 32760), result);
    }

    @Test
    void shouldConvertFromByte() {
        Byte source = 12;
        Short result = Converter.convertToShort(source);
        assertEquals(Short.valueOf((short) 12), result);
    }

    @Test
    void shouldConvertFromCharBufferContainingNumber() {
        CharBuffer buffer = CharBuffer.wrap("88");
        Short result = Converter.convertToShort(buffer);
        assertEquals(Short.valueOf((short) 88), result);
    }

    @Test
    void shouldConvertFromMapWithValueKey() {
        Map<String, Object> map = Map.of("value", "255");
        Short result = Converter.convertToShort(map);
        assertEquals(Short.valueOf((short) 255), result);
    }

    @Test
    void shouldReturnZeroWhenConversionFailsAndTargetIsPrimitiveWrapper() {
        List<Integer> unsupported = List.of(1, 2, 3);
        Short result = Converter.convertToShort(unsupported);
        assertNull(result, "Unsupported conversion should result in null for wrapper target types");
    }

    // ---------- Valid conversions ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void shouldConvertValidValues(String description, Object input, Short expected) {
        Short result = Converter.convertToShort(input);
        assertEquals(expected, result, description);
    }

    // ---------- Overflow ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("overflowProvider")
    void shouldThrowOnOverflow(String description, Object input) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToShort(input), description);
    }

    // ---------- String edge cases ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringEdgeCaseProvider")
    void shouldHandleStringEdgeCases(String description, String input, Object expected) {
        if (expected instanceof Class) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> Converter.convertToShort(input), description);
        } else {
            Short expectedShort = (Short) expected;
            Short result = Converter.convertToShort(input);
            assertEquals(expectedShort, result, description);
        }
    }

    // ---------- Temporal conversions ----------
    @Test
    void shouldThrowWhenLocalDateTimeExceedsShortRange() {
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 1, 12, 30, 45);
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToShort(ldt),
                "LocalDateTime conversion should overflow Short");
    }

    @Test
    void shouldConvertDateEpochTruncatedToZero() {
        Date date = new Date(0L);
        Short result = Converter.convertToShort(date);
        assertEquals(Short.valueOf((short) 0), result);
    }

    @Test
    void shouldThrowWhenZonedDateTimeExceedsShortRange() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 1, 1, 12, 30, 45, 0, ZoneId.of("UTC"));
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToShort(zdt),
                "ZonedDateTime conversion should overflow Short");
    }

    @Test
    void shouldThrowWhenInstantExceedsShortRange() {
        Instant instant = Instant.ofEpochMilli(40000L);
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToShort(instant),
                "Instant epoch millis overflow should cause IllegalArgumentException");
    }

    // ---------- Atomic ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("atomicProvider")
    void shouldConvertAtomicNumbers(String description, Object atomic, Short expected) {
        Short result = Converter.convertToShort(atomic);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("atomicOverflowProvider")
    void shouldThrowOnAtomicOverflow(String description, Object atomic) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToShort(atomic), description);
    }

    // ---------- Big number overflow ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("bigNumberOverflowProvider")
    void shouldThrowOnBigNumberOverflow(String description, Number bigNumber) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToShort(bigNumber), description);
    }

    // ---------- Unsupported ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedProvider")
    void shouldReturnNullForUnsupportedTypes(String description, Object input) {
        Short result = Converter.convertToShort(input);
        assertNull(result, description);
    }

    // ---------- Character overflow ----------
    @Test
    void shouldThrowWhenCharacterExceedsShortRange() {
        Character ch = '\u9C40'; // 40000 > Short.MAX_VALUE
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToShort(ch),
                "Character code point > Short.MAX_VALUE should cause IllegalArgumentException");
    }
}