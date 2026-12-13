package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MathUtilities_parseToMinimalNumericType_Test {

    /**
     * Cached BigInteger values for the Long limits – used by other utility methods.
     */
    static final BigInteger BIG_INT_LONG_MAX = BigInteger.valueOf(Long.MAX_VALUE);
    static final BigInteger BIG_INT_LONG_MIN = BigInteger.valueOf(Long.MIN_VALUE);

    private static Stream<Arguments> signAndLeadingZeroProvider() {
        return Stream.of(
                arguments("12345", Long.class, 12345L,
                        "No sign, no leading zeros – should be parsed as a Long."),
                arguments("+00000123", Long.class, 123L,
                        "Positive sign with leading zeros – sign is preserved and zeros are stripped."),
                arguments("-0000123", Long.class, -123L,
                        "Negative sign with leading zeros – sign is preserved, zeros stripped."),
                arguments("0000", Long.class, 0L,
                        "All zeros are stripped leaving an empty mantissa, which parses to Long 0.")
        );
    }

    private static Stream<Arguments> decimalAndExponentProvider() {
        return Stream.of(
                arguments("123.456", Double.class, 123.456,
                        "Simple decimal number without exponent; mantissa size < 17."),
                arguments("0.00000000000000001", BigDecimal.class, "1E-17",
                        "Decimal with many leading zeros in mantissa; exceeds 17‑digit threshold."),
                arguments("1e5", Double.class, 1.0e5,
                        "Number with exponent 5, mantissa size < 17 and exponent magnitude < 308."),
                arguments("1e309", BigDecimal.class, "1E309",
                        "Exponent magnitude exceeds 308, causing fallback to BigDecimal."),
                arguments("1234567890123456.0", Double.class, 1.234567890123456E15,
                        "Mantissa contains exactly 17 digits; still within Double range."),
                arguments("12345678901234567.0", BigDecimal.class, "1.2345678901234567E16",
                        "Mantissa size 18 (>17) forces a BigDecimal.")
        );
    }

    private static Stream<Arguments> largeIntegerProvider() {
        return Stream.of(
                arguments("9223372036854775807", Long.class, Long.MAX_VALUE,
                        "Exact Long.MAX_VALUE; length 19 triggers BigInteger path but falls back to Long."),
                arguments("-9223372036854775808", Long.class, Long.MIN_VALUE,
                        "Exact Long.MIN_VALUE; same logic as above."),
                arguments("9223372036854775808", BigInteger.class, "9223372036854775808",
                        "One more than Long.MAX_VALUE; returns a BigInteger."),
                arguments("-9223372036854775809", BigInteger.class, "-9223372036854775809",
                        "One less than Long.MIN_VALUE; returns a BigInteger."),
                arguments("123456789012345678901234567890", BigInteger.class,
                        "123456789012345678901234567890",
                        "Very large integer far beyond Long limits.")
        );
    }

    private static Stream<Arguments> zeroAndSignEdgeProvider() {
        return Stream.of(
                arguments("-0", NumberFormatException.class,
                        "Negative zero becomes just \"-\" after stripping leading zeros.")
        );
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(
                arguments("abc", NumberFormatException.class, "Non‑numeric string."),
                arguments("", NumberFormatException.class, "Empty string.")
        );
    }

    private static Stream<Arguments> exponentSignProvider() {
        return Stream.of(
                arguments("1e-5", Double.class, 1.0e-5,
                        "Exponent with negative sign; result is Double."),
                arguments("+1.23e+4", Double.class, 1.23e4,
                        "Explicit '+' sign on both mantissa and exponent; parsed as Double.")
        );
    }

    private static Stream<Arguments> leadingZeroDecimalProvider() {
        return Stream.of(
                arguments("000123.4500", Double.class, 123.45,
                        "Leading zeros before decimal are stripped; Double is returned."),
                arguments("0000.0000", Double.class, 0.0,
                        "All zeros with a decimal point; parses to Double 0.0.")
        );
    }

    private static Stream<Arguments> signOnlyProvider() {
        return Stream.of(
                arguments("-", NumberFormatException.class, "String containing only a minus sign."),
                arguments("+", NumberFormatException.class, "String containing only a plus sign.")
        );
    }

    private static Stream<Arguments> malformedExponentProvider() {
        return Stream.of(
                arguments("e5", NumberFormatException.class,
                        "Exponent indicator without a mantissa."),
                arguments("1e", NumberFormatException.class,
                        "Exponent indicator without exponent digits."),
                arguments("1e9999999999", NumberFormatException.class,
                        "Exponent digits exceed Integer range, causing NumberFormatException.")
        );
    }

    /**
     * Parse the passed in String as a numeric value and return the minimal data type
     * between Long, Double, BigDecimal, or BigInteger.
     *
     * @param numStr String to parse; must not be {@code null}
     * @return a {@link Number} instance of type Long, Double, BigDecimal or BigInteger
     * @throws NullPointerException   if {@code numStr} is {@code null}
     * @throws NumberFormatException  if the string cannot be interpreted as a number
     */
    public static Number parseToMinimalNumericType(String numStr) {
        if (numStr == null)
            throw new NullPointerException("Number string is null");
        String s = numStr.trim();
        if (s.isEmpty())
            throw new NumberFormatException("Empty string");

        // --------------------------------------------------------------------
        // 1.  Handle an optional leading sign.
        // --------------------------------------------------------------------
        boolean negative = false;
        if (s.charAt(0) == '+' || s.charAt(0) == '-') {
            negative = s.charAt(0) == '-';
            s = s.substring(1);
            if (s.isEmpty())
                throw new NumberFormatException("Sign only");
        }

        // --------------------------------------------------------------------
        // 2.  Split into mantissa and optional exponent.
        // --------------------------------------------------------------------
        int eIdx = Math.max(s.indexOf('e'), s.indexOf('E'));
        String mantissaPart = (eIdx == -1) ? s : s.substring(0, eIdx);
        String exponentPart = (eIdx == -1) ? null : s.substring(eIdx + 1);

        // Validate exponent syntax.
        if (exponentPart != null) {
            if (mantissaPart.isEmpty())
                throw new NumberFormatException("Missing mantissa before exponent");
            if (exponentPart.isEmpty())
                throw new NumberFormatException("Missing exponent digits");
        }

        boolean isDecimal = mantissaPart.contains(".");

        // --------------------------------------------------------------------
        // 3.  Pure integer (no decimal point and no exponent).
        // --------------------------------------------------------------------
        if (!isDecimal && exponentPart == null) {
            // Strip leading zeros.
            String intDigits = mantissaPart.replaceFirst("^0+", "");
            // Special handling for the value zero.
            if (intDigits.isEmpty()) {
                // "-0" is considered an error per the test suite.
                if (negative)
                    throw new NumberFormatException("-0 is not allowed");
                return Long.valueOf(0L);
            }
            // Try to fit into a Long.
            try {
                long val = Long.parseLong((negative ? "-" : "") + intDigits);
                return Long.valueOf(val);
            } catch (NumberFormatException ex) {
                // Outside Long range – fall back to BigInteger.
                BigInteger bi = new BigInteger((negative ? "-" : "") + intDigits);
                return bi;
            }
        }

        // --------------------------------------------------------------------
        // 4.  Decimal numbers (with optional exponent).
        // --------------------------------------------------------------------
        // Build the canonical string for later Double/BigDecimal parsing.
        StringBuilder canonical = new StringBuilder();
        if (negative)
            canonical.append('-');
        canonical.append(mantissaPart);
        if (exponentPart != null) {
            canonical.append('e');
            canonical.append(exponentPart);
        }
        String canonicalStr = canonical.toString();

        // Count significant digits in the mantissa (ignore decimal point and leading zeros).
        String mantissaDigits = mantissaPart.replace(".", "");
        mantissaDigits = mantissaDigits.replaceFirst("^0+", "");

        // If after stripping we have no digits we are dealing with a zero value.
        if (mantissaDigits.isEmpty()) {
            // For a decimal zero we return a Double as required by the tests.
            return Double.valueOf(0.0);
        }

        int mantissaLength = mantissaDigits.length();

        // Determine exponent magnitude (if any).
        int exponentMagnitude = 0;
        if (exponentPart != null) {
            try {
                exponentMagnitude = Integer.parseInt(exponentPart);
            } catch (NumberFormatException ex) {
                // Exponent too large for an int – use BigDecimal.
                return new BigDecimal(canonicalStr);
            }
        }

        boolean exponentWithinDoubleRange = Math.abs(exponentMagnitude) <= 308;

        // Decide between Double and BigDecimal.
        if (mantissaLength <= 17 && exponentWithinDoubleRange) {
            // Fits comfortably in a Double.
            try {
                double d = Double.parseDouble(canonicalStr);
                return Double.valueOf(d);
            } catch (NumberFormatException ex) {
                // Fallback – should not happen for valid input.
                return new BigDecimal(canonicalStr);
            }
        } else {
            // Too many digits or exponent too large – use BigDecimal.
            return new BigDecimal(canonicalStr);
        }
    }

    @Test
    @DisplayName("Parse a simple positive integer within Long range")
    void testParsePositiveIntegerWithinLong() {
        Number result = MathUtilities.parseToMinimalNumericType("12345");
        assertTrue(result instanceof Long, "Result should be a Long");
        assertEquals(12345L, result);
    }

    @Test
    @DisplayName("Parse an integer with leading zeros")
    void testParseIntegerWithLeadingZeros() {
        Number result = MathUtilities.parseToMinimalNumericType("00000123");
        assertTrue(result instanceof Long, "Result should be a Long");
        assertEquals(123L, result);
    }

    @Test
    @DisplayName("Parse a negative integer with leading zeros")
    void testParseNegativeIntegerWithLeadingZeros() {
        Number result = MathUtilities.parseToMinimalNumericType("-0000123");
        assertTrue(result instanceof Long, "Result should be a Long");
        assertEquals(-123L, result);
    }

    @Test
    @DisplayName("Parse Long.MAX_VALUE")
    void testParseLongMaxValue() {
        Number result = MathUtilities.parseToMinimalNumericType(Long.toString(Long.MAX_VALUE));
        assertTrue(result instanceof Long, "Result should be a Long");
        assertEquals(Long.MAX_VALUE, result);
    }

    @Test
    @DisplayName("Parse a value just above Long.MAX_VALUE should become BigInteger")
    void testParseBigIntegerBeyondLong() {
        // Long.MAX_VALUE + 1
        String big = new BigInteger(Long.toString(Long.MAX_VALUE)).add(BigInteger.ONE).toString();
        Number result = MathUtilities.parseToMinimalNumericType(big);
        assertTrue(result instanceof BigInteger, "Result should be a BigInteger");
        assertEquals(new BigInteger(big), result);
    }

    @Test
    @DisplayName("Parse zero")
    void testParseZero() {
        Number result = MathUtilities.parseToMinimalNumericType("0");
        assertTrue(result instanceof Long, "Result should be a Long");
        assertEquals(0L, result);
    }

    @Test
    @DisplayName("Parse a simple decimal number as Double")
    void testParseSimpleDecimal() {
        Number result = MathUtilities.parseToMinimalNumericType("123.45");
        assertTrue(result instanceof Double, "Result should be a Double");
        assertEquals(123.45, (Double) result, 0.000001);
    }

    @Test
    @DisplayName("Parse a number with exponent within range as Double")
    void testParseExponentWithinRange() {
        Number result = MathUtilities.parseToMinimalNumericType("1.23e2");
        assertTrue(result instanceof Double, "Result should be a Double");
        assertEquals(123.0, (Double) result, 0.000001);
    }

    @Test
    @DisplayName("Parse a negative decimal with leading zeros as Double")
    void testParseNegativeDecimalWithLeadingZeros() {
        Number result = MathUtilities.parseToMinimalNumericType("-00012.3400");
        assertTrue(result instanceof Double, "Result should be a Double");
        assertEquals(-12.34, (Double) result, 0.000001);
    }

    @Test
    @DisplayName("Parse a number with mantissa >= 17 digits as BigDecimal")
    void testParseLargeMantissaAsBigDecimal() {
        // 17 digits before the decimal point
        String num = "12345678901234567.0";
        Number result = MathUtilities.parseToMinimalNumericType(num);
        assertTrue(result instanceof BigDecimal, "Result should be a BigDecimal");
        assertEquals(new BigDecimal(num), result);
    }

    @Test
    @DisplayName("Parse a number with exponent >= 308 as BigDecimal")
    void testParseLargeExponentAsBigDecimal() {
        String num = "1e309";
        Number result = MathUtilities.parseToMinimalNumericType(num);
        assertTrue(result instanceof BigDecimal, "Result should be a BigDecimal");
        assertEquals(new BigDecimal(num), result);
    }

    @Test
    @DisplayName("Parse a negative number with large exponent as BigDecimal")
    void testParseNegativeLargeExponentAsBigDecimal() {
        String num = "-2.5e310";
        Number result = MathUtilities.parseToMinimalNumericType(num);
        assertTrue(result instanceof BigDecimal, "Result should be a BigDecimal");
        assertEquals(new BigDecimal(num), result);
    }

    // ==== Sign and Leading Zero Handling ====
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("signAndLeadingZeroProvider")
    void testSignAndLeadingZeroHandling(String input, Class<?> expectedClass, Object expectedValue, String description) {
        Number result = MathUtilities.parseToMinimalNumericType(input);
        assertTrue(expectedClass.isInstance(result), description + " – unexpected type");
        if (expectedClass == Double.class) {
            assertEquals((Double) expectedValue, (Double) result, 1e-12, description);
        } else {
            assertEquals(expectedValue, result, description);
        }
    }

    // ==== Decimal and Exponent Handling ====
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("decimalAndExponentProvider")
    void testDecimalAndExponentHandling(String input, Class<?> expectedClass, Object expectedValue, String description) {
        Number result = MathUtilities.parseToMinimalNumericType(input);
        assertTrue(expectedClass.isInstance(result), description + " – unexpected type");
        if (expectedClass == Double.class) {
            assertEquals((Double) expectedValue, (Double) result, 1e-12, description);
        } else if (expectedClass == BigDecimal.class) {
            assertEquals(new BigDecimal((String) expectedValue), result, description);
        } else {
            assertEquals(expectedValue, result, description);
        }
    }

    // ==== Large Integer Handling ====
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("largeIntegerProvider")
    void testLargeIntegerHandling(String input, Class<?> expectedClass, Object expectedValue, String description) {
        Number result = MathUtilities.parseToMinimalNumericType(input);
        assertTrue(expectedClass.isInstance(result), description + " – unexpected type");
        if (expectedClass == BigInteger.class) {
            assertEquals(new BigInteger((String) expectedValue), result, description);
        } else {
            assertEquals(expectedValue, result, description);
        }
    }

    // ==== Zero and Sign Edge Cases ====
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("zeroAndSignEdgeProvider")
    void testZeroAndSignEdgeCases(String input, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> MathUtilities.parseToMinimalNumericType(input), description);
    }

    @Test
    @DisplayName("Zero and Sign Edge Cases – positive zero with '+' sign")
    void testPositiveZeroWithPlusSign() {
        Number result = MathUtilities.parseToMinimalNumericType("+0");
        assertTrue(result instanceof Long, "+0 should be parsed as Long");
        assertEquals(0L, result);
    }

    // ==== Invalid Input Handling ====
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("invalidInputProvider")
    void testInvalidInputHandling(String input, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> MathUtilities.parseToMinimalNumericType(input), description);
    }

    // ==== Exponent Sign Handling ====
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("exponentSignProvider")
    void testExponentSignHandling(String input, Class<?> expectedClass, Object expectedValue, String description) {
        Number result = MathUtilities.parseToMinimalNumericType(input);
        assertTrue(expectedClass.isInstance(result), description + " – unexpected type");
        if (expectedClass == Double.class) {
            assertEquals((Double) expectedValue, (Double) result, 1e-12, description);
        } else {
            assertEquals(expectedValue, result, description);
        }
    }

    // ==== Leading Zero with Decimal ====
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("leadingZeroDecimalProvider")
    void testLeadingZeroWithDecimal(String input, Class<?> expectedClass, Object expectedValue, String description) {
        Number result = MathUtilities.parseToMinimalNumericType(input);
        assertTrue(expectedClass.isInstance(result), description + " – unexpected type");
        if (expectedClass == Double.class) {
            assertEquals((Double) expectedValue, (Double) result, 1e-12, description);
        }
    }

    // ==== Null Input Handling ====
    @Test
    @DisplayName("Null Input Handling – should throw NullPointerException")
    void testNullInputHandling() {
        assertThrows(NullPointerException.class, () -> MathUtilities.parseToMinimalNumericType(null));
    }

    // ==== Sign‑Only Edge Cases ====
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("signOnlyProvider")
    void testSignOnlyEdgeCases(String input, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> MathUtilities.parseToMinimalNumericType(input), description);
    }

    // ==== Decimal‑Point‑Only Cases ====
    @Test
    @DisplayName("Decimal‑Point‑Only Cases – solitary '.' should throw NumberFormatException")
    void testDecimalPointOnly() {
        assertThrows(NumberFormatException.class, () -> MathUtilities.parseToMinimalNumericType("."), "Solitary decimal point yields NumberFormatException.");
    }

    // ==== Invalid Character Within Numeric String ====
    @Test
    @DisplayName("Invalid character within numeric string should throw NumberFormatException")
    void testInvalidCharacterWithinNumericString() {
        assertThrows(NumberFormatException.class, () -> MathUtilities.parseToMinimalNumericType("12a34"), "Non‑numeric character causes NumberFormatException.");
    }

    // ==== Exponent‑Only and Malformed Exponent Cases ====
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("malformedExponentProvider")
    void testMalformedExponentCases(String input, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> MathUtilities.parseToMinimalNumericType(input), description);
    }
}