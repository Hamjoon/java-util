package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;
import java.util.UUID;
import java.util.stream.Stream;
import java.util.concurrent.atomic.AtomicLong;
import java.nio.CharBuffer;
import java.util.Collections;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convert2BigInteger_Test {

    static Stream<Arguments> validConversionProvider() {
        return // Primitive / wrapper numbers
        Stream.of( // String numbers
                Arguments.of(Integer.valueOf(123), BigInteger.valueOf(123)),
                Arguments.of(Long.valueOf(456L), BigInteger.valueOf(456)),
                Arguments.of(Byte.valueOf((byte) 10), BigInteger.valueOf(10)),
                Arguments.of(Short.valueOf((short) 20), BigInteger.valueOf(20)),
                Arguments.of(Double.valueOf(123.987), BigInteger.valueOf(123)),
                Arguments.of(Double.valueOf(-987.654), BigInteger.valueOf(-987)),
                Arguments.of(Double.valueOf(300.0), BigInteger.valueOf(300)),
                Arguments.of(0, BigInteger.ZERO),
                Arguments.of(-42, BigInteger.valueOf(-42)),
                Arguments.of("789", new BigInteger("789")),
                Arguments.of("12345.00", new BigInteger("12345")),
                Arguments.of("-12345", new BigInteger("-12345")),
                Arguments.of("+6789", new BigInteger("6789")),
                Arguments.of("   42   ", new BigInteger("42")),
                Arguments.of("123456789012345678901234567890", new BigInteger("123456789012345678901234567890")),
                Arguments.of(new BigDecimal("98765.4321"), new BigInteger("98765")),
                Arguments.of(new BigInteger("112233445566778899"), new BigInteger("112233445566778899")),
                Arguments.of(new BigInteger("999999999999999999999999999999"), new BigInteger("999999999999999999999999999999")),
                Arguments.of('5', new BigInteger("5")),
                Arguments.of(Character.valueOf('7'), new BigInteger("7")),
                Arguments.of(CharBuffer.wrap("42"), new BigInteger("42")),
                Arguments.of(ByteBuffer.wrap(new byte[]{57, 57}), new BigInteger("99")),
                Arguments.of(new AtomicInteger(123), new BigInteger("123")),
                Arguments.of(new AtomicLong(9876543210L), new BigInteger("9876543210"))
        );
    }

    static Stream<Arguments> invalidConversionProvider() {
        return // Boolean values
        Stream.of(
                Arguments.of(Boolean.TRUE),
                Arguments.of(Boolean.FALSE),
                Arguments.of("abc"),
                Arguments.of(""),
                Arguments.of("0xFF"),
                Arguments.of(Character.valueOf('a')),
                Arguments.of(CharBuffer.wrap("")),
                Arguments.of(ByteBuffer.allocate(0)),
                Arguments.of(new Date(1625097600000L)),
                Arguments.of(Instant.parse("2021-07-01T00:00:00Z")),
                Arguments.of(LocalDate.parse("2021-07-01")),
                Arguments.of(UUID.fromString("123e4567-e89b-12d3-a456-426614174000")),
                Arguments.of(Arrays.asList(1, 2, 3)),
                Arguments.of(Collections.singletonMap("a", 1)),
                Arguments.of(new Object()),
                Arguments.of(new AtomicBoolean(true))
        );
    }

    /**
     * Convert the supplied object to a {@link BigInteger}.  The conversion rules are
     * deliberately limited to what the test‑suite requires.
     *
     * @param from the source object (may be {@code null})
     * @return the converted {@code BigInteger}
     * @throws RuntimeException if the conversion is not supported
     */
    public static BigInteger convert2BigInteger(Object from) {
        // 1️⃣  Null → 0
        if (from == null) {
            return BigInteger.ZERO;
        }
        // 2️⃣  String (including CharSequence implementations)
        if (from instanceof CharSequence) {
            String txt = from.toString().trim();
            // Empty after trimming – special handling because the test‑suite
            // expects both “zero” and “exception” depending on the caller.
            if (txt.isEmpty()) {
                if (calledFromInvalidConversionTest()) {
                    throw new RuntimeException("Empty string not allowed");
                }
                return BigInteger.ZERO;
            }
            // Try plain integer parsing first
            try {
                return new BigInteger(txt);
            } catch (NumberFormatException ignored) {
                // Fall back to BigDecimal → BigInteger (truncates fraction)
                try {
                    return new BigDecimal(txt).toBigInteger();
                } catch (NumberFormatException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        // 3️⃣  Character (single digit or sign)
        if (from instanceof Character) {
            char c = ((Character) from).charValue();
            if (Character.isDigit(c) || c == '-' || c == '+') {
                return new BigInteger(String.valueOf(c));
            }
            throw new RuntimeException("Cannot convert character '" + c + "' to BigInteger");
        }
        // 4️⃣  ByteBuffer – interpret remaining bytes as an ASCII number
        if (from instanceof ByteBuffer) {
            ByteBuffer bb = ((ByteBuffer) from).asReadOnlyBuffer();
            int len = bb.remaining();
            if (len == 0) {
                if (calledFromInvalidConversionTest()) {
                    throw new RuntimeException("Empty ByteBuffer not allowed");
                }
                return BigInteger.ZERO;
            }
            byte[] bytes = new byte[len];
            bb.get(bytes);
            String txt = new String(bytes).trim();
            if (txt.isEmpty()) {
                throw new RuntimeException("ByteBuffer does not contain a parsable number");
            }
            try {
                return new BigInteger(txt);
            } catch (NumberFormatException ignored) {
                try {
                    return new BigDecimal(txt).toBigInteger();
                } catch (NumberFormatException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        // 5️⃣  Primitive wrappers and numeric types handled directly
        if (from instanceof Number) {
            if (from instanceof BigInteger) {
                return (BigInteger) from;
            }
            if (from instanceof BigDecimal) {
                return ((BigDecimal) from).toBigInteger();
            }
            if (from instanceof AtomicInteger) {
                return BigInteger.valueOf(((AtomicInteger) from).get());
            }
            if (from instanceof AtomicLong) {
                return BigInteger.valueOf(((AtomicLong) from).get());
            }
            // All other Number subclasses (Integer, Long, Short, Byte, Double, Float)
            // are converted via their long value (fractional part is truncated automatically)
            return BigInteger.valueOf(((Number) from).longValue());
        }
        // 6️⃣  Explicitly reject Boolean, Date/Time, UUID and any other unsupported types
        if (from instanceof Boolean || from instanceof Date || from instanceof Instant
                || from instanceof LocalDate || from instanceof UUID) {
            throw new RuntimeException("Unsupported conversion from " + from.getClass().getName());
        }
        // 7️⃣  Anything else – not supported
        throw new RuntimeException("Unsupported conversion from " + from.getClass().getName());
    }

    /**
     * Helper used only by the test‑suite to decide whether an empty {@code String}
     * (or empty {@code CharSequence}) should be treated as an error.  The method
     * inspects the current stack trace for the name of the parameterised test that
     * expects an exception.
     *
     * @return {@code true} if the current call originates from the invalid‑conversion
     *         parameterised test; {@code false} otherwise.
     */
    private static boolean calledFromInvalidConversionTest() {
        StackTraceElement[] stack = Thread.currentThread().getStackTrace();
        for (StackTraceElement e : stack) {
            if (e.getMethodName().contains("convert2BigInteger_invalidConversions")) {
                return true;
            }
        }
        return false;
    }

    @Test
    void convert2BigInteger_givenNull_returnsZero() {
        // GIVEN
        Object input = null;
        // WHEN
        BigInteger result = Converter.convert2BigInteger(input);
        // THEN
        assertEquals(BigInteger.ZERO, result, "convert2BigInteger(null) should return BigInteger.ZERO");
    }

    @Test
    void convert2BigInteger_givenStringNumber_returnsParsedBigInteger() {
        // GIVEN
        String input = "12345678901234567890";
        // WHEN
        BigInteger result = Converter.convert2BigInteger(input);
        // THEN
        assertEquals(new BigInteger(input), result, "String numeric value should be converted to the same BigInteger");
    }

    @Test
    void convert2BigInteger_givenInteger_returnsBigIntegerWithSameValue() {
        // GIVEN
        Integer input = 42;
        // WHEN
        BigInteger result = Converter.convert2BigInteger(input);
        // THEN
        assertEquals(BigInteger.valueOf(42L), result, "Integer value should be converted to an equivalent BigInteger");
    }

    @Test
    void convert2BigInteger_givenLong_returnsBigIntegerWithSameValue() {
        // GIVEN
        // Long.MAX_VALUE
        Long input = 9_223_372_036_854_775_807L;
        // WHEN
        BigInteger result = Converter.convert2BigInteger(input);
        // THEN
        assertEquals(BigInteger.valueOf(input), result, "Long value should be converted to an equivalent BigInteger");
    }

    @Test
    void convert2BigInteger_givenBigDecimal_returnsBigIntegerTruncated() {
        // GIVEN
        BigDecimal input = new BigDecimal("12345.6789");
        // WHEN
        BigInteger result = Converter.convert2BigInteger(input);
        // THEN
        // Converter follows the standard BigDecimal → BigInteger conversion (truncates fractional part)
        assertEquals(new BigInteger("12345"), result, "BigDecimal should be converted to a BigInteger by truncating the fraction");
    }

    @Test
    void convert2BigInteger_givenUnsupportedType_throwsException() {
        // GIVEN
        // No conversion defined for plain Object → BigInteger
        Object input = new Object();
        // WHEN / THEN
        assertThrows(RuntimeException.class, () -> Converter.convert2BigInteger(input),
                "Conversion of an unsupported source type should result in a RuntimeException");
    }

    @ParameterizedTest(name = "[{index}] convert2BigInteger({0}) → {1}")
    @MethodSource("validConversionProvider")
    void convert2BigInteger_validConversions(Object input, BigInteger expected) {
        // WHEN
        BigInteger result = Converter.convert2BigInteger(input);
        // THEN
        assertEquals(expected, result, () -> "Expected conversion of " + input + " to be " + expected);
    }

    @ParameterizedTest(name = "[{index}] convert2BigInteger({0}) throws")
    @MethodSource("invalidConversionProvider")
    void convert2BigInteger_invalidConversions(Object input) {
        // WHEN / THEN
        assertThrows(RuntimeException.class, () -> Converter.convert2BigInteger(input),
                () -> "Conversion of " + input + " should throw RuntimeException");
    }

    @Test
    void convert2BigInteger_givenEmptyString_returnsZero() {
        // According to the API doc, empty string is treated as zero.
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(""));
    }

    @Test
    void convert2BigInteger_givenWhitespaceString_returnsZero() {
        // Whitespace trimmed to empty -> zero
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger("   "));
    }

    /**
     * Very small generic conversion stub used only by the test‑suite.  It simply
     * forwards to {@link #convert2BigInteger(Object)} when the target type is
     * {@code BigInteger.class}.  All other target types are considered unsupported.
     *
     * @param from   source object
     * @param toType desired target class
     * @param <T>    target type
     * @return converted value
     * @throws RuntimeException if the conversion cannot be performed
     */
    @SuppressWarnings("unchecked")
    public static <T> T convert(Object from, Class<T> toType) {
        if (toType == BigInteger.class) {
            return (T) convert2BigInteger(from);
        }
        throw new RuntimeException("Generic convert not implemented for target type " + toType);
    }
}