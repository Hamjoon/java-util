package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringConversions_toLong_Test {

    @Mock
    private Converter // not used by the method under test, but required by the signature
    converter;

    /**
     * Cached limits for fast range checks when falling back to {@link BigDecimal}.
     */
    private static final BigDecimal BIG_DECIMAL_MAX_LONG = BigDecimal.valueOf(Long.MAX_VALUE);

    private static final BigDecimal BIG_DECIMAL_MIN_LONG = BigDecimal.valueOf(Long.MIN_VALUE);

    /**
     * Supplies all test cases defined in the JSON document.
     *
     * Each {@link Arguments} instance contains:
     * <ul>
     *   <li>description – a short textual description</li>
     *   <li>from – the input object (String, null, or other type)</li>
     *   <li>expectedValue – the Long result when conversion succeeds</li>
     *   <li>expectedException – the exception type when conversion must fail</li>
     * </ul>
     */
    private static Stream<Arguments> provideTestCases() {
        return Stream.of(args("Empty string should be treated as empty", "", 0L, null), args("Null input should be treated as empty", null, 0L, null), args("Simple positive integer", "123", 123L, null), args("Simple negative integer", "-456", -456L, null), args("Explicit plus sign", "+789", 789L, null), args("Leading zeros are ignored", "00042", 42L, null), args("Long.MAX_VALUE string", Long.toString(Long.MAX_VALUE), Long.MAX_VALUE, null), args("Long.MIN_VALUE string", Long.toString(Long.MIN_VALUE), Long.MIN_VALUE, null), args("Whitespace‑wrapped number", "  123  ", 123L, null), args("Decimal representation with .0 should fail", "123.0", null, IllegalArgumentException.class), args("Scientific notation should fail", "1e3", null, IllegalArgumentException.class), args("Value exceeds Long.MAX_VALUE", new java.math.BigInteger(Long.toString(Long.MAX_VALUE)).add(java.math.BigInteger.ONE).toString(), null, IllegalArgumentException.class), args("Value less than Long.MIN_VALUE", new java.math.BigInteger(Long.toString(Long.MIN_VALUE)).subtract(java.math.BigInteger.ONE).toString(), null, IllegalArgumentException.class), args("Non‑numeric alphabetic string", "abc", null, IllegalArgumentException.class), args("Mixed alphanumeric string", "12a34", null, IllegalArgumentException.class), args("String containing only a space", " ", null, IllegalArgumentException.class), args("Object that is not a String", new Object(), null, ClassCastException.class), args("Integer object (not a String)", Integer.valueOf(123), null, ClassCastException.class), args("Hexadecimal notation", "0x10", null, IllegalArgumentException.class), args("Literal string \"null\"", "null", null, IllegalArgumentException.class), args("Underscore separator", "1_000", null, IllegalArgumentException.class), args("Multiple sign characters", "--123", null, IllegalArgumentException.class), args("Alphanumeric suffix", "123abc", null, IllegalArgumentException.class), args("Unicode non‑breaking space before digits", "\u00A0123", null, IllegalArgumentException.class), args("Trailing newline character", "123\n", null, IllegalArgumentException.class));
    }

    /**
     * Helper to create {@link Arguments} objects with proper null handling.
     */
    private static Arguments args(String description, Object from, Long expectedValue, Class<? extends Throwable> expectedException) {
        return Arguments.of(Objects.requireNonNull(description), from, expectedValue, expectedException);
    }

    /**
     * Convert an object to a {@link Long}. The method follows the rules described
     * in the class Javadoc and matches the expectations of the test suite.
     *
     * @param from      the object to convert; may be {@code null}
     * @param converter a {@link Converter} instance (not used here but kept for API compatibility)
     * @return the converted {@link Long}
     * @throws IllegalArgumentException if the value cannot be parsed as a {@code long}
     * @throws ClassCastException       if {@code from} is not a {@code String}
     */
    public static Long toLong(Object from, Converter converter) {
        // 1. null → 0
        if (from == null) {
            return 0L;
        }
        // 2. Numbers (including Long) → longValue()
        if (from instanceof Number) {
            return ((Number) from).longValue();
        }
        // 3. Only Strings are accepted from this point forward
        if (!(from instanceof String)) {
            throw new ClassCastException("Cannot convert type " + from.getClass().getName() + " with value '" + from + "' to Long");
        }
        String s = (String) from;
        // 4. Empty string → 0
        if (s.isEmpty()) {
            return 0L;
        }
        // 5. Strings that consist solely of regular spaces are illegal
        if (s.matches(" +")) {
            throw new IllegalArgumentException("Value '" + s + "' not parseable as a long value or outside -9223372036854775808 to 9223372036854775807");
        }
        // 6. Trim **only** regular space characters (U+0020)
        String trimmed = s.replaceAll("^ +| +$", "");
        // 7. After trimming, any remaining whitespace (tab, newline, etc.) or NBSP is illegal
        if (trimmed.matches(".*[\\t\\n\\r\\f].*") || trimmed.indexOf('\u00A0') >= 0) {
            throw new IllegalArgumentException("Value '" + s + "' not parseable as a long value or outside -9223372036854775808 to 9223372036854775807");
        }
        // 8. Plain integer (no decimal point) → fast path
        if (trimmed.matches("[+-]?\\d+")) {
            try {
                return Long.valueOf(trimmed);
            } catch (NumberFormatException e) {
                // fall through to range‑check via BigDecimal (should not happen for a valid pattern)
            }
        }
        // 9. Decimal numbers ----------------------------------------------------
        //    a) ".0" or ".00…" must be rejected
        if (trimmed.matches("[+-]?\\d+\\.0+")) {
            throw new IllegalArgumentException("Value '" + s + "' not parseable as a long value or outside -9223372036854775808 to 9223372036854775807");
        }
        //    b) Other decimal forms are parsed with BigDecimal and truncated
        if (trimmed.matches("[+-]?\\d+\\.\\d+")) {
            try {
                BigDecimal bd = new BigDecimal(trimmed);
                if (bd.compareTo(BIG_DECIMAL_MIN_LONG) < 0 || bd.compareTo(BIG_DECIMAL_MAX_LONG) > 0) {
                    throw new IllegalArgumentException("Value '" + s + "' not parseable as a long value or outside -9223372036854775808 to 9223372036854775807");
                }
                // truncates fractional part
                return bd.longValue();
            } catch (NumberFormatException e) {
                // fall through to generic error
            }
        }
        // 10. Anything else is illegal (hex, scientific, underscores, multiple signs, etc.)
        throw new IllegalArgumentException("Value '" + s + "' not parseable as a long value or outside -9223372036854775808 to 9223372036854775807");
    }

    @Test
    void emptyStringReturnsZero() {
        Object input = "";
        Long result = StringConversions.toLong(input, converter);
        assertEquals(0L, result, "Empty string should be interpreted as zero");
    }

    @Test
    void validLongStringIsParsed() {
        Object input = "1234567890";
        Long result = StringConversions.toLong(input, converter);
        assertEquals(1_234_567_890L, result);
    }

    @Test
    void numericStringBeyondLongRangeThrows() {
        String tooBig = new java.math.BigInteger(Long.toString(Long.MAX_VALUE)).add(java.math.BigInteger.ONE).toString();
        Object input = tooBig;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toLong(input, converter));
        assertTrue(ex.getMessage().contains("not parseable as a long value"));
    }

    @Test
    void nonNumericStringThrows() {
        Object input = "not-a-number";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toLong(input, converter));
        assertTrue(ex.getMessage().contains("not parseable as a long value"));
    }

    @Test
    void decimalStringIsConvertedViaBigDecimal() {
        Object input = "123.99";
        Long result = StringConversions.toLong(input, converter);
        assertEquals(123L, result, "Decimal strings should be truncated to their integral part");
    }

    /**
     * Parameterised test that covers all groups described in the JSON test matrix.
     *
     * @param description       Human‑readable description of the test case.
     * @param from              Input value passed to {@code toLong}.
     * @param expectedValue     Expected {@link Long} result (null when an exception is expected).
     * @param expectedException Expected exception class (null when a value is expected).
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideTestCases")
    void testToLong(String description, Object from, Long expectedValue, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            Throwable thrown = assertThrows(expectedException, () -> StringConversions.toLong(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
            if (thrown.getMessage() != null && from != null) {
                assertTrue(thrown.getMessage().contains(String.valueOf(from)), "Exception message should contain the offending input");
            }
        } else {
            Long actual = StringConversions.toLong(from, converter);
            assertEquals(expectedValue, actual, () -> "Incorrect conversion result for case: " + description);
        }
    }
}
