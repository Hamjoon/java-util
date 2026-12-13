package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Objects;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toLong_Test {

    @Mock
    private Converter // not used by the method under test, but required by the signature
    converter;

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
        return Stream.of(// -----------------------------------------------------------------
        // Empty or null input returns zero
        // -----------------------------------------------------------------
        args("Empty string should be treated as empty", "", 0L, null), args("Null input should be treated as empty", null, 0L, null), // -----------------------------------------------------------------
        // Valid integer strings
        // -----------------------------------------------------------------
        args("Simple positive integer", "123", 123L, null), args("Simple negative integer", "-456", -456L, null), args("Explicit plus sign", "+789", 789L, null), args("Leading zeros are ignored", "00042", 42L, null), // -----------------------------------------------------------------
        // Boundary values
        // -----------------------------------------------------------------
        args("Long.MAX_VALUE string", Long.toString(Long.MAX_VALUE), Long.MAX_VALUE, null), args("Long.MIN_VALUE string", Long.toString(Long.MIN_VALUE), Long.MIN_VALUE, null), // -----------------------------------------------------------------
        // Strings requiring fallback parsing
        // -----------------------------------------------------------------
        args("Whitespace‑wrapped number", "  123  ", 123L, null), args("Decimal representation with .0 should fail", "123.0", null, IllegalArgumentException.class), args("Scientific notation should fail", "1e3", null, IllegalArgumentException.class), // -----------------------------------------------------------------
        // Out of range values
        // -----------------------------------------------------------------
        args("Value exceeds Long.MAX_VALUE", new BigInteger(Long.toString(Long.MAX_VALUE)).add(BigInteger.ONE).toString(), null, IllegalArgumentException.class), args("Value less than Long.MIN_VALUE", new BigInteger(Long.toString(Long.MIN_VALUE)).subtract(BigInteger.ONE).toString(), null, IllegalArgumentException.class), // -----------------------------------------------------------------
        // Invalid numeric formats
        // -----------------------------------------------------------------
        args("Non‑numeric alphabetic string", "abc", null, IllegalArgumentException.class), args("Mixed alphanumeric string", "12a34", null, IllegalArgumentException.class), args("String containing only a space", " ", null, IllegalArgumentException.class), // -----------------------------------------------------------------
        // Non‑string input handling
        // -----------------------------------------------------------------
        args("Object that is not a String", new Object(), null, ClassCastException.class), args("Integer object (not a String)", Integer.valueOf(123), null, ClassCastException.class), // -----------------------------------------------------------------
        // Unsupported numeric formats
        // -----------------------------------------------------------------
        args("Hexadecimal notation", "0x10", null, IllegalArgumentException.class), args("Literal string \"null\"", "null", null, IllegalArgumentException.class), args("Underscore separator", "1_000", null, IllegalArgumentException.class), args("Multiple sign characters", "--123", null, IllegalArgumentException.class), args("Alphanumeric suffix", "123abc", null, IllegalArgumentException.class), args("Unicode non‑breaking space before digits", "\u00A0123", null, IllegalArgumentException.class), args("Trailing newline character", "123\n", null, IllegalArgumentException.class));
    }

    /**
     * Helper to create {@link Arguments} objects with proper null handling.
     */
    private static Arguments args(String description, Object from, Long expectedValue, Class<? extends Throwable> expectedException) {
        // Ensure the description is never null for JUnit's display name
        return Arguments.of(Objects.requireNonNull(description), from, expectedValue, expectedException);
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
        // Create a value that is one greater than Long.MAX_VALUE
        String tooBig = new BigInteger(Long.toString(Long.MAX_VALUE)).add(BigInteger.ONE).toString();
        Object input = tooBig;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toLong(input, converter));
        assertTrue(ex.getMessage().contains("not parseable as a long value"), "Exception message should indicate the value is not parseable as a long");
    }

    @Test
    void nonNumericStringThrows() {
        Object input = "not-a-number";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toLong(input, converter));
        assertTrue(ex.getMessage().contains("not parseable as a long value"));
    }

    @Test
    void decimalStringIsConvertedViaBigDecimal() {
        // The private toLong(String, BigDecimal, BigDecimal) falls back to BigDecimal parsing.
        // For a decimal string the fractional part is dropped (BigDecimal.longValue()).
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
            // Optional: verify that the exception message mentions the original value
            if (thrown.getMessage() != null && from != null) {
                assertTrue(thrown.getMessage().contains(String.valueOf(from)), "Exception message should contain the offending input");
            }
        } else {
            Long actual = StringConversions.toLong(from, converter);
            assertEquals(expectedValue, actual, () -> "Incorrect conversion result for case: " + description);
        }
    }
}
