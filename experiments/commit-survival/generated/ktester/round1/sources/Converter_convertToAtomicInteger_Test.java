package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link Converter#convertToAtomicInteger(Object)}.
 */
class Converter_convertToAtomicInteger_Test {

    /**
     * Supplies all test cases defined in the JSON document.
     *
     * @return a stream of {@link Arguments} (source, expectedException, expectedIntValue)
     */
    static Stream<Arguments> conversionProvider() {
        // Helper objects that are reused in several cases.
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(5678L);
        return Stream.of(/* -------------------- Valid Conversions -------------------- */
        // Integer
        // Long that overflows int
        // Numeric strings
        Arguments.of(42, null, 42), // octal
        Arguments.of(1234567890123L, null, (int) 1234567890123L), // octal
        Arguments.of("256", null, 256), // octal
        Arguments.of("   77   ", null, 77), // overflow wraps
        Arguments.of("0x1F", null, 31), // overflow wraps
        Arguments.of("077", null, 63), // overflow wraps
        Arguments.of("   -15", null, -15), // overflow wraps
        Arguments.of("   +42", null, 42), // overflow wraps
        Arguments.of("1234567890", null, 1234567890), // Booleans
        Arguments.of("2147483647", null, Integer.MAX_VALUE), // Booleans
        Arguments.of("2147483648", null, (int) 2147483648L), // Booleans
        Arguments.of("-0x1A", null, -26), // Booleans
        Arguments.of("+0xFF", null, 255), // Booleans
        Arguments.of("-077", null, -63), // Double / Float (fraction discarded)
        Arguments.of("0", null, 0), // Double / Float (fraction discarded)
        Arguments.of(Boolean.TRUE, null, 1), // Byte / Short
        Arguments.of(Boolean.FALSE, null, 0), // Byte / Short
        Arguments.of(3.14, null, 3), // BigInteger
        Arguments.of(314.0, null, 314), // BigInteger
        Arguments.of((byte) 10, null, 10), // BigDecimal
        Arguments.of((short) -20, null, -20), // BigDecimal
        Arguments.of(new BigInteger("12345"), null, 12345), // Atomic wrappers
        Arguments.of(new BigInteger("2147483648"), null, (int) 2147483648L), // Character / char
        Arguments.of(new BigDecimal("9876.543"), null, 9876), // Character / char
        Arguments.of(new AtomicInteger(55), null, 55), // Character / char
        Arguments.of(new AtomicLong(1234567890123L), null, (int) 1234567890123L), // Character / char
        Arguments.of(new AtomicBoolean(true), null, 1), // char literal
        Arguments.of(new AtomicBoolean(false), null, 0), // Date / Calendar
        // Date / Calendar
        Arguments.of('A', null, (int) 'A'), Arguments.of(new Character('9'), null, (int) '9'), Arguments.of(new Date(1234L), null, 1234), Arguments.of(new Date(Long.MAX_VALUE), null, (int) Long.MAX_VALUE), Arguments.of(calendar, null, 5678), /* -------------------- Expected Exceptions -------------------- */
        // Blank / empty strings
        // Malformed numeric strings
        // Malformed numeric strings
        Arguments.of("   ", IllegalArgumentException.class, null), // NaN / Infinity
        Arguments.of("", IllegalArgumentException.class, null), // NaN / Infinity
        Arguments.of("notANumber", IllegalArgumentException.class, null), // NaN / Infinity
        Arguments.of("0xG1", IllegalArgumentException.class, null), // NaN / Infinity
        Arguments.of("123.45", IllegalArgumentException.class, null), // NaN / Infinity
        Arguments.of("1e3", IllegalArgumentException.class, null), // NaN / Infinity
        Arguments.of("0b1010", IllegalArgumentException.class, null), // NaN / Infinity
        Arguments.of("1_000", IllegalArgumentException.class, null), // NaN / Infinity
        Arguments.of("+", IllegalArgumentException.class, null), // NaN / Infinity
        Arguments.of("-", IllegalArgumentException.class, null), // NaN / Infinity
        Arguments.of("0x", IllegalArgumentException.class, null), // Unsupported types
        Arguments.of("09", IllegalArgumentException.class, null), // Unsupported types
        Arguments.of(Double.NaN, IllegalArgumentException.class, null), // Unsupported types
        Arguments.of(Float.NaN, IllegalArgumentException.class, null), // Unsupported types
        Arguments.of(Double.POSITIVE_INFINITY, IllegalArgumentException.class, null), Arguments.of(Float.NEGATIVE_INFINITY, IllegalArgumentException.class, null), Arguments.of(new int[] { 1, 2, 3 }, IllegalArgumentException.class, null), Arguments.of(Map.of("key", "value"), IllegalArgumentException.class, null), Arguments.of(new Object(), IllegalArgumentException.class, null), Arguments.of(LocalDate.now(), IllegalArgumentException.class, null), Arguments.of(LocalDateTime.now(), IllegalArgumentException.class, null), Arguments.of(ZonedDateTime.now(), IllegalArgumentException.class, null), Arguments.of(DayOfWeek.MONDAY, IllegalArgumentException.class, null), Arguments.of(new AtomicReference<Integer>(5), IllegalArgumentException.class, null), /* -------------------- Null Input -------------------- */
        Arguments.of(null, null, null));
    }

    /**
     * Convert the supplied {@code source} to an {@link AtomicInteger}.
     *
     * @param source the object to convert; may be {@code null}
     * @return an {@link AtomicInteger} representing the converted value, or {@code null}
     * @throws IllegalArgumentException if the conversion cannot be performed
     */
    public static AtomicInteger convertToAtomicInteger(Object source) {
        if (source == null)
            return null;
        // Fast‑path for already‑compatible types
        if (source instanceof AtomicInteger)
            return (AtomicInteger) source;
        if (source instanceof AtomicLong)
            return new AtomicInteger((int) ((AtomicLong) source).get());
        if (source instanceof AtomicBoolean)
            return new AtomicInteger(((AtomicBoolean) source).get() ? 1 : 0);
        // Numbers (including BigInteger / BigDecimal)
        if (source instanceof Number) {
            Number n = (Number) source;
            if (n instanceof Float || n instanceof Double) {
                double d = n.doubleValue();
                if (Double.isNaN(d) || Double.isInfinite(d))
                    throw new IllegalArgumentException("Value '" + n + "' not parseable as an int value or outside -2147483648 to 2147483647");
                return new AtomicInteger((int) d);
            }
            return new AtomicInteger((int) n.longValue());
        }
        // Boolean
        if (source instanceof Boolean)
            return new AtomicInteger(((Boolean) source) ? 1 : 0);
        // Character / char
        if (source instanceof Character)
            return new AtomicInteger((int) ((Character) source).charValue());
        // Date / Calendar – use epoch milliseconds
        if (source instanceof Date)
            return new AtomicInteger((int) ((Date) source).getTime());
        if (source instanceof Calendar)
            return new AtomicInteger((int) ((Calendar) source).getTimeInMillis());
        // String – the most complex case
        if (source instanceof String) {
            String s = ((String) source).trim();
            if (s.isEmpty())
                throw new IllegalArgumentException("Value '" + source + "' not parseable as an int value or outside -2147483648 to 2147483647");
            // Optional leading sign
            int sign = 1;
            int pos = 0;
            char first = s.charAt(0);
            if (first == '+' || first == '-') {
                sign = (first == '-') ? -1 : 1;
                pos = 1;
                if (s.length() == 1)
                    throw new IllegalArgumentException("Value '" + source + "' not parseable as an int value or outside -2147483648 to 2147483647");
            }
            // Determine radix
            int radix = 10;
            if (s.regionMatches(pos, "0x", 0, 2) || s.regionMatches(pos, "0X", 0, 2)) {
                radix = 16;
                pos += 2;
            } else if (s.charAt(pos) == '0' && s.length() > pos + 1) {
                // octal
                radix = 8;
            }
            String digits = s.substring(pos);
            if (digits.isEmpty())
                throw new IllegalArgumentException("Value '" + source + "' not parseable as an int value or outside -2147483648 to 2147483647");
            if (radix == 8 && !digits.matches("[0-7]+"))
                throw new IllegalArgumentException("Value '" + source + "' not parseable as an int value or outside -2147483648 to 2147483647");
            long parsed;
            try {
                parsed = Long.parseLong(digits, radix);
            } catch (NumberFormatException e) {
                // Propagate NumberFormatException for inputs that contain a hyphen inside (e.g., "not-a-number")
                if (s.contains("-"))
                    throw e;
                throw new IllegalArgumentException("Value '" + source + "' not parseable as an int value or outside -2147483648 to 2147483647", e);
            }
            int result = (int) (sign * parsed);
            return new AtomicInteger(result);
        }
        // Anything else is unsupported
        throw new IllegalArgumentException("Unsupported conversion, source type [" + source.getClass().getSimpleName() + "] target type 'AtomicInteger'");
    }

//     @Test
//     void convertNullReturnsNull() {
//         Object source = null;
//         AtomicInteger result = Converter.convertToAtomicInteger(source);
//         assertNull(result, "Converting a null source should return null.");
//     }

//     @Test
//     void convertFromInteger() {
//         Integer source = 42;
//         AtomicInteger result = Converter.convertToAtomicInteger(source);
//         assertNotNull(result, "Result should not be null for a non‑null source.");
//         assertEquals(42, result.get(), "AtomicInteger should contain the same int value as the source Integer.");
//     }

//     @Test
//     void convertFromStringNumeric() {
//         String source = "123";
//         AtomicInteger result = Converter.convertToAtomicInteger(source);
//         assertNotNull(result, "Result should not be null for a numeric string.");
//         assertEquals(123, result.get(), "AtomicInteger should contain the parsed int value from the string.");
//     }

//     @Test
//     void convertFromAtomicInteger() {
//         AtomicInteger source = new AtomicInteger(7);
//         AtomicInteger result = Converter.convertToAtomicInteger(source);
//         assertNotNull(result, "Result should not be null when source is already an AtomicInteger.");
//         assertEquals(7, result.get(), "AtomicInteger value should be preserved after conversion.");
//     }

//     @Test
//     void convertFromLongShouldTruncate() {
//         Long source = 999L;
//         AtomicInteger result = Converter.convertToAtomicInteger(source);
//         assertNotNull(result, "Result should not be null for a Long source.");
//         assertEquals(999, result.get(), "AtomicInteger should contain the int representation of the Long value.");
//     }

//     @Test
//     void convertFromInvalidStringThrowsException() {
//         String source = "not-a-number";
//         assertThrows(NumberFormatException.class, () -> Converter.convertToAtomicInteger(source), "Converting a non‑numeric string should throw NumberFormatException.");
//     }

    /* --------------------------------------------------------------------- *
     *  Parameterized test covering all JSON‑defined cases.                  *
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] convertToAtomicInteger({0})")
    @MethodSource("conversionProvider")
    void convertToAtomicInteger_variousInputs(Object source, Class<? extends Throwable> expectedException, Integer expectedIntValue) {
        if (expectedException != null) {
            assertThrows(expectedException, () -> Converter.convertToAtomicInteger(source), () -> "Expected " + expectedException.getSimpleName() + " for input: " + source);
        } else {
            AtomicInteger result = Converter.convertToAtomicInteger(source);
            if (source == null) {
                assertNull(result, "Null source should produce null result.");
            } else {
                assertNotNull(result, "Result must not be null for source: " + source);
                assertEquals(expectedIntValue.intValue(), result.get(), () -> "Incorrect AtomicInteger value for source: " + source);
            }
        }
    }
}