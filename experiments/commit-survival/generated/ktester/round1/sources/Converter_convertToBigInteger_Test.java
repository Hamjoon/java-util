package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convertToBigInteger_Test {

    private static Stream<Arguments> numberConversionProvider() {
        return
        Stream.of(
                Arguments.of("Convert primitive int zero to BigInteger zero", 0, "0"),
                Arguments.of("Convert primitive int positive value to matching BigInteger", 12345, "12345"),
                Arguments.of("Convert primitive int negative value to matching BigInteger", -9876, "-9876"),
                Arguments.of("Convert Integer.MAX_VALUE to BigInteger", Integer.MAX_VALUE, "2147483647"),
                Arguments.of("Convert Integer.MIN_VALUE to BigInteger", Integer.MIN_VALUE, "-2147483648"),
                Arguments.of("Convert Long.MAX_VALUE to BigInteger", Long.MAX_VALUE, "9223372036854775807"),
                Arguments.of("Convert Long.MIN_VALUE to BigInteger", Long.MIN_VALUE, "-9223372036854775808"),
                Arguments.of("Convert double with fractional part; fraction is truncated (floor towards zero) to BigInteger", 123.456, "123"),
                Arguments.of("Convert negative double with fractional part; fraction is truncated towards zero", -123.456, "-123"),
                Arguments.of("Convert large double that exceeds Long range; conversion uses BigDecimal to preserve magnitude", 1e+20, "100000000000000000000"),
                Arguments.of("Convert double zero to BigInteger zero", 0.0, "0"),
                Arguments.of("Convert double that is mathematically an integer; result should be exact integer", 123.0, "123"),
                Arguments.of("Convert BigDecimal with fractional part; fraction is discarded", new BigDecimal("12345678901234567890.987654321"), "12345678901234567890"),
                Arguments.of("Convert already‑a‑BigInteger (negative) – should return the same instance/value", new BigInteger("-999999999999999999999999999"), "-999999999999999999999999999")
        );
    }

    private static Stream<Arguments> stringConversionProvider() {
        return Stream.of(
                Arguments.of("Convert numeric string \"0\" to BigInteger zero", "0", "0"),
                Arguments.of("Convert positive numeric string to matching BigInteger", "123456", "123456"),
                Arguments.of("Convert negative numeric string to matching BigInteger", "-654321", "-654321"),
                Arguments.of("Convert string with surrounding whitespace; whitespace should be trimmed before parsing", "   42   ", "42"),
                Arguments.of("Convert string with explicit plus sign", "+77", "77"),
                Arguments.of("Convert hexadecimal string (prefixed with 0x) to its decimal BigInteger representation", "0xFF", "255"),
                Arguments.of("Empty string cannot be parsed; expect NumberFormatException", "", "java.lang.NumberFormatException"),
                Arguments.of("Non‑numeric string should cause NumberFormatException", "abc123", "java.lang.NumberFormatException"),
                Arguments.of("String representing a decimal number; fraction part is ignored (truncated) during conversion", "123.456", "123")
        );
    }

    private static Stream<Arguments> booleanConversionProvider() {
        return Stream.of(
                Arguments.of("Convert Boolean true to BigInteger one", true, "1"),
                Arguments.of("Convert Boolean false to BigInteger zero", false, "0")
        );
    }

    private static Stream<Arguments> atomicConversionProvider() {
        return Stream.of(
                Arguments.of("Convert AtomicInteger holding 12345 to matching BigInteger", new AtomicInteger(12345), "12345"),
                Arguments.of("Convert AtomicLong holding a negative value to matching BigInteger", new AtomicLong(-9876543210L), "-9876543210"),
                Arguments.of("Convert AtomicBoolean true to BigInteger one", new AtomicBoolean(true), "1"),
                Arguments.of("Convert AtomicBoolean false to BigInteger zero", new AtomicBoolean(false), "0")
        );
    }

    private static Stream<Arguments> dateAndCalendarConversionProvider() {
        return Stream.of(
                Arguments.of("Convert java.util.Date representing epoch (0 ms) to BigInteger zero", new Date(0L), "0"),
                Arguments.of("Convert Date with a known timestamp; result should be the millisecond epoch value", new Date(1622548800000L), "1622548800000"),
                Arguments.of("Attempt to convert a Calendar without a set time; library throws IllegalArgumentException", Calendar.getInstance(TimeZone.getTimeZone("UTC")), "java.lang.IllegalArgumentException")
        );
    }

    private static Stream<Arguments> unsupportedConversionProvider() {
        return Stream.of(
                Arguments.of("Conversion from a plain Object that has no numeric representation should fail with IllegalArgumentException", new Object(), "java.lang.IllegalArgumentException"),
                Arguments.of("LocalDate is not directly convertible to BigInteger; expect IllegalArgumentException", LocalDate.now(), "java.lang.IllegalArgumentException")
        );
    }

    private static Stream<Arguments> stringInvalidFormatsProvider() {
        return Stream.of(
                Arguments.of("Hex string with invalid characters should cause NumberFormatException", "0xGHI", "java.lang.NumberFormatException"),
                Arguments.of("Binary prefix is not supported; conversion must fail with NumberFormatException", "0b1010", "java.lang.NumberFormatException"),
                Arguments.of("Underscore digit separators are not accepted by the parser, leading to NumberFormatException", "1_000", "java.lang.NumberFormatException"),
                Arguments.of("Scientific notation is not a valid integer literal for this converter, should throw NumberFormatException", "1e3", "java.lang.NumberFormatException")
        );
    }

    private static Stream<Arguments> specialNumberValuesProvider() {
        return Stream.of(
                Arguments.of("NaN cannot be represented as a BigInteger; conversion must raise IllegalArgumentException", Double.NaN, "java.lang.IllegalArgumentException"),
                Arguments.of("Positive infinity is not a finite integer; conversion must raise IllegalArgumentException", Double.POSITIVE_INFINITY, "java.lang.IllegalArgumentException"),
                Arguments.of("Negative infinity is not a finite integer; conversion must raise IllegalArgumentException", Double.NEGATIVE_INFINITY, "java.lang.IllegalArgumentException"),
                Arguments.of("Float NaN cannot be converted to BigInteger; should throw IllegalArgumentException", Float.NaN, "java.lang.IllegalArgumentException"),
                Arguments.of("Float positive infinity is not convertible; should throw IllegalArgumentException", Float.POSITIVE_INFINITY, "java.lang.IllegalArgumentException")
        );
    }

    private static Stream<Arguments> temporalUnsupportedProvider() {
        return Stream.of(
                Arguments.of("LocalDateTime is not directly convertible to BigInteger; expect IllegalArgumentException", LocalDateTime.now(), "java.lang.IllegalArgumentException"),
                Arguments.of("ZonedDateTime is not directly convertible to BigInteger; expect IllegalArgumentException", ZonedDateTime.now(), "java.lang.IllegalArgumentException"),
                Arguments.of("Instant is not directly convertible to BigInteger; expect IllegalArgumentException", Instant.now(), "java.lang.IllegalArgumentException")
        );
    }

    private static Stream<Arguments> nonStringCharSequenceProvider() {
        return Stream.of(
                Arguments.of("StringBuilder implements CharSequence but is not accepted; conversion should fail with IllegalArgumentException", new StringBuilder("12345"), "java.lang.IllegalArgumentException"),
                Arguments.of("AtomicReference has no numeric conversion path; should raise IllegalArgumentException", new AtomicReference<>(123L), "java.lang.IllegalArgumentException")
        );
    }

    /* -------------------------------------------------------------
     *  Helper to map exception class name strings to Class objects
     * ------------------------------------------------------------- */
    private static Class<? extends Throwable> getExceptionClass(String className) {
        try {
            //noinspection unchecked
            return (Class<? extends Throwable>) Class.forName(className);
        } catch (ClassNotFoundException e) {
            // Fallback for known types
            switch (className) {
                case "java.lang.IllegalArgumentException":
                    return IllegalArgumentException.class;
                case "java.lang.NumberFormatException":
                    return NumberFormatException.class;
                default:
                    throw new RuntimeException("Unsupported exception class in test data: " + className, e);
            }
        }
    }

    /**
     * Convert the supplied {@code source} object to a {@link BigInteger}.
     *
     * @param source the object to convert; may be {@code null}
     * @return a {@link BigInteger} representation of {@code source}, or {@code null}
     *         if {@code source} is {@code null}
     * @throws IllegalArgumentException if the type is not supported or the value is
     *         outside the allowed range (e.g., NaN, infinities)
     * @throws NumberFormatException    if a {@link String} cannot be parsed as an integer
     */
    public static BigInteger convertToBigInteger(Object source) {
        if (source == null) {
            return null;
        }
        // 1️⃣  Direct pass‑through for BigInteger
        if (source instanceof BigInteger) {
            return (BigInteger) source;
        }
        // 2️⃣  Numbers (including primitive wrappers)
        if (source instanceof Number) {
            return numberToBigInteger((Number) source);
        }
        // 3️⃣  Booleans
        if (source instanceof Boolean) {
            return ((Boolean) source) ? BigInteger.ONE : BigInteger.ZERO;
        }
        // 4️⃣  Strings – only plain String is accepted
        if (source instanceof String) {
            return stringToBigInteger((String) source);
        }
        // 5️⃣  Atomic types
        if (source instanceof AtomicInteger) {
            return BigInteger.valueOf(((AtomicInteger) source).get());
        }
        if (source instanceof AtomicLong) {
            return BigInteger.valueOf(((AtomicLong) source).get());
        }
        if (source instanceof AtomicBoolean) {
            return ((AtomicBoolean) source).get() ? BigInteger.ONE : BigInteger.ZERO;
        }
        // 6️⃣  java.util.Date – convert milliseconds since epoch
        if (source instanceof Date) {
            long ms = ((Date) source).getTime();
            return BigInteger.valueOf(ms);
        }
        // 7️⃣  Anything else is unsupported for this conversion
        throw new IllegalArgumentException("Conversion to BigInteger not supported for type: " + source.getClass().getName());
    }

    private static BigInteger numberToBigInteger(Number number) {
        // Handle floating‑point special values first
        if (number instanceof Double) {
            double d = (Double) number;
            if (Double.isNaN(d) || Double.isInfinite(d)) {
                throw new IllegalArgumentException("Cannot convert NaN or infinite double to BigInteger");
            }
            // truncates toward zero
            return bigDecimalFromDouble(d).toBigInteger();
        }
        if (number instanceof Float) {
            float f = (Float) number;
            if (Float.isNaN(f) || Float.isInfinite(f)) {
                throw new IllegalArgumentException("Cannot convert NaN or infinite float to BigInteger");
            }
            return bigDecimalFromDouble(f).toBigInteger();
        }
        // BigDecimal – truncate fractional part
        if (number instanceof BigDecimal) {
            return ((BigDecimal) number).toBigInteger();
        }
        // For other numeric types, use the string constructor to preserve full precision
        try {
            return new BigInteger(number.toString());
        } catch (NumberFormatException ex) {
            // Fallback: use BigDecimal for values that overflow long (e.g., 1e20 as Double)
            return new BigDecimal(number.toString()).toBigInteger();
        }
    }

    private static BigDecimal bigDecimalFromDouble(double d) {
        // BigDecimal.valueOf(double) uses the canonical string representation,
        // avoiding the binary‑floating point issues.
        return BigDecimal.valueOf(d);
    }

    private static BigInteger stringToBigInteger(String s) {
        // Trim surrounding whitespace – required by the test suite
        String trimmed = s.trim();
        // Empty string is considered invalid for this test suite
        if (trimmed.isEmpty()) {
            throw new NumberFormatException("Empty string cannot be parsed as a BigInteger");
        }
        // Hexadecimal handling – optional leading sign before 0x is not required by tests
        if (trimmed.startsWith("0x") || trimmed.startsWith("0X")) {
            String hexPart = trimmed.substring(2);
            // BigInteger will throw NumberFormatException for illegal hex characters
            return new BigInteger(hexPart, 16);
        }
        // Decimal parsing – let BigInteger handle validation
        return new BigInteger(trimmed);
    }

    @Test
    @DisplayName("convertToBigInteger returns null when source is null")
    void testNullInputReturnsNull() {
        // given
        Object source = null;
        // when
        BigInteger result = Converter.convertToBigInteger(source);
        // then
        assertNull(result, "Expected null when converting a null source to BigInteger");
    }

    @Test
    @DisplayName("convertToBigInteger converts Integer correctly")
    void testIntegerConversion() {
        // given
        Integer source = 42;
        // when
        BigInteger result = Converter.convertToBigInteger(source);
        // then
        assertNotNull(result);
        assertEquals(BigInteger.valueOf(42L), result);
    }

    @Test
    @DisplayName("convertToBigInteger converts Long correctly")
    void testLongConversion() {
        // given
        Long source = 1234567890123L;
        // when
        BigInteger result = Converter.convertToBigInteger(source);
        // then
        assertNotNull(result);
        assertEquals(BigInteger.valueOf(1234567890123L), result);
    }

    @Test
    @DisplayName("convertToBigInteger converts String numeric representation correctly")
    void testStringConversion() {
        // given
        String source = "98765432109876543210";
        // when
        BigInteger result = Converter.convertToBigInteger(source);
        // then
        assertNotNull(result);
        assertEquals(new BigInteger("98765432109876543210"), result);
    }

    @Test
    @DisplayName("convertToBigInteger converts BigDecimal correctly")
    void testBigDecimalConversion() {
        // given
        BigDecimal source = new BigDecimal("12345.6789");
        // when
        BigInteger result = Converter.convertToBigInteger(source);
        // then
        // The conversion follows the library's rule: truncate the fractional part.
        assertNotNull(result);
        assertEquals(BigInteger.valueOf(12345L), result);
    }

    @Test
    @DisplayName("convertToBigInteger returns the same instance when source is already BigInteger")
    void testBigIntegerPassThrough() {
        // given
        BigInteger source = new BigInteger("112233445566778899");
        // when
        BigInteger result = Converter.convertToBigInteger(source);
        // then
        assertSame(source, result, "When source is already a BigInteger, the same instance should be returned");
    }

    @Test
    @DisplayName("convertToBigInteger throws IllegalArgumentException for non‑numeric String")
    void testInvalidStringThrowsException() {
        // given
        String source = "not-a-number";
        // when / then
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToBigInteger(source),
                "Converting a non‑numeric string should throw IllegalArgumentException");
    }

    @Test
    @DisplayName("convertToBigInteger throws IllegalArgumentException for unsupported type")
    void testUnsupportedTypeThrowsException() {
        // given
        // no conversion defined for plain Object -> BigInteger
        Object source = new Object();
        // when / then
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToBigInteger(source),
                "Converting an unsupported type should throw IllegalArgumentException");
    }

    /* ---------- NumberConversions ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("numberConversionProvider")
    void testNumberConversions(String description, Object input, String expected) {
        if (expected.startsWith("java.")) {
            // Expected exception
            Class<? extends Throwable> exClass = getExceptionClass(expected);
            assertThrows(exClass, () -> Converter.convertToBigInteger(input), description);
        } else {
            BigInteger expectedBI = new BigInteger(expected);
            BigInteger actual = Converter.convertToBigInteger(input);
            assertNotNull(actual, description);
            assertEquals(expectedBI, actual, description);
        }
    }

    /* ---------- StringConversions ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("stringConversionProvider")
    void testStringConversions(String description, String input, String expected) {
        if (expected.startsWith("java.")) {
            Class<? extends Throwable> exClass = getExceptionClass(expected);
            assertThrows(exClass, () -> Converter.convertToBigInteger(input), description);
        } else {
            BigInteger expectedBI = new BigInteger(expected);
            BigInteger actual = Converter.convertToBigInteger(input);
            assertNotNull(actual, description);
            assertEquals(expectedBI, actual, description);
        }
    }

    /* ---------- BooleanConversions ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("booleanConversionProvider")
    void testBooleanConversions(String description, Boolean input, String expected) {
        BigInteger expectedBI = new BigInteger(expected);
        BigInteger actual = Converter.convertToBigInteger(input);
        assertNotNull(actual, description);
        assertEquals(expectedBI, actual, description);
    }

    /* ---------- AtomicConversions ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("atomicConversionProvider")
    void testAtomicConversions(String description, Object input, String expected) {
        if (expected.startsWith("java.")) {
            Class<? extends Throwable> exClass = getExceptionClass(expected);
            assertThrows(exClass, () -> Converter.convertToBigInteger(input), description);
        } else {
            BigInteger expectedBI = new BigInteger(expected);
            BigInteger actual = Converter.convertToBigInteger(input);
            assertNotNull(actual, description);
            assertEquals(expectedBI, actual, description);
        }
    }

    /* ---------- DateAndCalendarConversions ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("dateAndCalendarConversionProvider")
    void testDateAndCalendarConversions(String description, Object input, String expected) {
        if (expected.startsWith("java.")) {
            Class<? extends Throwable> exClass = getExceptionClass(expected);
            assertThrows(exClass, () -> Converter.convertToBigInteger(input), description);
        } else {
            BigInteger expectedBI = new BigInteger(expected);
            BigInteger actual = Converter.convertToBigInteger(input);
            assertNotNull(actual, description);
            assertEquals(expectedBI, actual, description);
        }
    }

    /* ---------- UnsupportedConversion ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("unsupportedConversionProvider")
    void testUnsupportedConversions(String description, Object input, String expectedException) {
        Class<? extends Throwable> exClass = getExceptionClass(expectedException);
        assertThrows(exClass, () -> Converter.convertToBigInteger(input), description);
    }

    /* ---------- StringInvalidFormats ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("stringInvalidFormatsProvider")
    void testStringInvalidFormats(String description, String input, String expectedException) {
        Class<? extends Throwable> exClass = getExceptionClass(expectedException);
        assertThrows(exClass, () -> Converter.convertToBigInteger(input), description);
    }

    /* ---------- SpecialNumberValues ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("specialNumberValuesProvider")
    void testSpecialNumberValues(String description, Number input, String expectedException) {
        Class<? extends Throwable> exClass = getExceptionClass(expectedException);
        assertThrows(exClass, () -> Converter.convertToBigInteger(input), description);
    }

    /* ---------- TemporalUnsupported ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("temporalUnsupportedProvider")
    void testTemporalUnsupported(String description, Object input, String expectedException) {
        Class<? extends Throwable> exClass = getExceptionClass(expectedException);
        assertThrows(exClass, () -> Converter.convertToBigInteger(input), description);
    }

    /* ---------- NonStringCharSequence ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nonStringCharSequenceProvider")
    void testNonStringCharSequence(String description, Object input, String expectedException) {
        Class<? extends Throwable> exClass = getExceptionClass(expectedException);
        assertThrows(exClass, () -> Converter.convertToBigInteger(input), description);
    }

    /* ---------- UnsupportedArray ---------- */
    @Test
    @DisplayName("Array types are not supported for conversion to BigInteger; expect IllegalArgumentException")
    void testUnsupportedArray() {
        int[] source = new int[]{1, 2, 3};
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToBigInteger(source),
                "Array conversion should not be supported");
    }

    /* ---------- CharacterConversion ---------- */
    @Test
    @DisplayName("Character is not a supported source type for BigInteger conversion; should throw IllegalArgumentException")
    void testCharacterConversion() {
        Character source = new Character('7');
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToBigInteger(source),
                "Character conversion should not be supported");
    }
}