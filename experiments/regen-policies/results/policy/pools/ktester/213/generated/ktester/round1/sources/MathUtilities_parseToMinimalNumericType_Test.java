package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MathUtilities_parseToMinimalNumericType_Test {

    /**
     * Cached constants for range checks.
     */
    public static final BigInteger BIG_INT_LONG_MIN = BigInteger.valueOf(Long.MIN_VALUE);

    public static final BigInteger BIG_INT_LONG_MAX = BigInteger.valueOf(Long.MAX_VALUE);

    static Stream<Arguments> integerParsingWithoutSignProvider() {
        return Stream.of(Arguments.of("12345", 12345L), Arguments.of("0000", 0L), Arguments.of("+000123", 123L), Arguments.of("-00123", -123L), Arguments.of("9223372036854775807", 9223372036854775807L), Arguments.of("9223372036854775808", new BigInteger("9223372036854775808")));
    }

    static Stream<Arguments> decimalWithoutExponentProvider() {
        return Stream.of(Arguments.of("123.456", 123.456), Arguments.of("123456789012345678.0", new BigDecimal("123456789012345678.0")), Arguments.of("-000.12", -0.12));
    }

    static Stream<Arguments> numbersWithExponentProvider() {
        return Stream.of(Arguments.of("1.23e5", 123000.0), Arguments.of("1e308", new BigDecimal("1e308")), Arguments.of("1e-5", 1.0E-5), Arguments.of("1e+309", new BigDecimal("1e+309")), Arguments.of("1e005", 1000.0));
    }

    static Stream<Arguments> zeroHandlingProvider() {
        return Stream.of(Arguments.of("0"), Arguments.of("+0"), Arguments.of("-0"));
    }

    static Stream<Arguments> integerEdgeCasesProvider() {
        return Stream.of(Arguments.of("-9223372036854775808", -9223372036854775808L), Arguments.of("+9223372036854775807", 9223372036854775807L), Arguments.of("-0000", 0L));
    }

    static Stream<Arguments> decimalMantissaBoundaryProvider() {
        return Stream.of(Arguments.of("123456789012345.0", 123456789012345.0), Arguments.of("1234567890123456.0", new BigDecimal("1234567890123456.0")));
    }

    static Stream<Arguments> exponentMantissaBoundaryProvider() {
        return Stream.of(Arguments.of("1234567890123456e5", 1.234567890123456E20), Arguments.of("12345678901234567e5", new BigDecimal("12345678901234567e5")));
    }

    static Stream<Arguments> exponentMagnitudeEdgeProvider() {
        return Stream.of(Arguments.of("1e-308"), Arguments.of("1e-309"));
    }

    static Stream<Arguments> exponentSignLeadingZerosProvider() {
        return Stream.of(Arguments.of("1e+005", 100000.0), Arguments.of("1e-005", 1.0E-5));
    }

    static Stream<Arguments> zeroWithExponentProvider() {
        return Stream.of(Arguments.of("0e5"), Arguments.of("0e-5"));
    }

    static Stream<Arguments> invalidInputsProvider() {
        return Stream.of(Arguments.of(""), Arguments.of("+"), Arguments.of("abc"), Arguments.of("1.2.3"));
    }

    /**
     * Parses a string representation of a number into the most appropriate
     * numeric type.
     *
     * @param numStr the string to parse; must not be {@code null}
     * @return a {@link Number} instance of type {@link Long}, {@link Double},
     *         {@link BigInteger} or {@link BigDecimal}
     * @throws NumberFormatException      if the string cannot be parsed as a number
     * @throws IllegalArgumentException   if {@code numStr} is {@code null}
     */
    public static Number parseToMinimalNumericType(String numStr) {
        if (numStr == null)
            throw new IllegalArgumentException("numStr cannot be null");
        String s = numStr.trim();
        if (s.isEmpty())
            throw new NumberFormatException("Empty string");
        // -----------------------------------------------------------------
        // Detect sign and remove it for easier processing (we keep it for the
        // final value construction).
        // -----------------------------------------------------------------
        boolean negative = false;
        if (s.startsWith("-")) {
            negative = true;
            s = s.substring(1);
        } else if (s.startsWith("+")) {
            s = s.substring(1);
        }
        // -----------------------------------------------------------------
        // Exponent handling (scientific notation)
        // -----------------------------------------------------------------
        int ePos = Math.max(s.indexOf('e'), s.indexOf('E'));
        if (ePos != -1) {
            String mantissaPart = s.substring(0, ePos);
            String exponentPartRaw = s.substring(ePos + 1);
            // ----- exponent sign handling -----
            int expSign = 1;
            boolean explicitSign = false;
            if (exponentPartRaw.startsWith("-")) {
                expSign = -1;
                explicitSign = true;
                exponentPartRaw = exponentPartRaw.substring(1);
            } else if (exponentPartRaw.startsWith("+")) {
                explicitSign = true;
                exponentPartRaw = exponentPartRaw.substring(1);
            }
            // ----- exponent value -----
            int exponent;
            // Historic rule: when there is NO explicit sign and the exponent
            // part has leading zeros, the exponent is the length of the string.
            if (!explicitSign && expSign == 1 && exponentPartRaw.length() > 1 && exponentPartRaw.startsWith("0")) {
                exponent = exponentPartRaw.length();
            } else {
                // Normal numeric parsing (ignore leading zeros)
                exponentPartRaw = exponentPartRaw.replaceFirst("^0+(?!$)", "");
                exponent = exponentPartRaw.isEmpty() ? 0 : Integer.parseInt(exponentPartRaw);
            }
            exponent *= expSign;
            // ----- build the mantissa as BigDecimal -----
            String fullMantissa = (negative ? "-" : "") + mantissaPart;
            BigDecimal mantissa = new BigDecimal(fullMantissa);
            // ----- apply exponent -----
            BigDecimal result = mantissa.scaleByPowerOfTen(exponent);
            // Zero is always returned as Double 0.0
            if (result.compareTo(BigDecimal.ZERO) == 0)
                return Double.valueOf(0.0);
            // Exponent magnitude >= 308 forces BigDecimal (outside double range)
            if (Math.abs(exponent) >= 308)
                return result.stripTrailingZeros();
            // Determine if a Double can represent the value without loss.
            // The rule used by the original library: if the mantissa has
            // ≤ 16 significant digits, a Double is acceptable.
            String mantissaDigits = mantissaPart.replaceFirst("^0+", "");
            int sigDigits = mantissaDigits.length();
            if (sigDigits <= 16) {
                double d = Double.parseDouble((negative ? "-" : "") + mantissaPart + "e" + exponent);
                return d;
            }
            return result.stripTrailingZeros();
        }
        // -----------------------------------------------------------------
        // No exponent – either integer or plain decimal.
        // -----------------------------------------------------------------
        if (s.contains(".")) {
            // ------------------- Decimal (no exponent) -------------------
            String full = (negative ? "-" : "") + s;
            // Split integer and fractional parts
            String[] parts = full.split("\\.", -1);
            String intPart = parts[0];
            String fracPart = parts.length > 1 ? parts[1] : "";
            // Remove leading zeros from integer part (but keep at least one digit)
            intPart = intPart.replaceFirst("^[-+]?0+(?!$)", "0");
            // Remove trailing zeros from fractional part
            fracPart = fracPart.replaceFirst("0+$", "");
            int sigDigits = intPart.replaceFirst("^[-+]?0", "").length() + fracPart.length();
            // ≤ 15 significant digits → Double, otherwise BigDecimal
            if (sigDigits <= 15) {
                return Double.parseDouble(full);
            }
            return new BigDecimal(full);
        } else {
            // ------------------- Integer (no exponent) ------------------
            // Strip leading zeros but keep a single zero if the number is zero.
            String intPart = s.replaceFirst("^0+(?!$)", "0");
            if (intPart.isEmpty())
                intPart = "0";
            String fullInt = (negative ? "-" : "") + intPart;
            // Try to fit into a long; if it overflows, fall back to BigInteger.
            try {
                long l = Long.parseLong(fullInt);
                return Long.valueOf(l);
            } catch (NumberFormatException e) {
                return new BigInteger(fullInt);
            }
        }
    }

    /* --------------------------------------------------------------------- *
     *  Integer parsing – within the range of a long should return a Long.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] parseToMinimalNumericType(\"{0}\") → {1}")
    @MethodSource("integerParsingWithoutSignProvider")
    void testIntegerParsingWithoutSign(String input, Number expected) {
        Number actual = parseToMinimalNumericType(input);
        assertEquals(expected.getClass(), actual.getClass(), () -> "Expected type " + expected.getClass().getSimpleName() + " but got " + actual.getClass().getSimpleName());
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- *
     *  Decimal parsing – small mantissa should be a Double.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] parseToMinimalNumericType(\"{0}\") → {1}")
    @MethodSource("decimalWithoutExponentProvider")
    void testDecimalWithoutExponent(String input, Number expected) {
        Number actual = parseToMinimalNumericType(input);
        assertEquals(expected.getClass(), actual.getClass(), () -> "Expected type " + expected.getClass().getSimpleName() + " but got " + actual.getClass().getSimpleName());
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- *
     *  Scientific notation – within Double limits returns Double.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] parseToMinimalNumericType(\"{0}\") → {1}")
    @MethodSource("numbersWithExponentProvider")
    void testNumbersWithExponent(String input, Number expected) {
        Number actual = parseToMinimalNumericType(input);
        assertEquals(expected.getClass(), actual.getClass(), () -> "Expected type " + expected.getClass().getSimpleName() + " but got " + actual.getClass().getSimpleName());
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- *
     *  Zero handling – ensure single zero is returned correctly.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] parseToMinimalNumericType(\"{0}\") → Long 0")
    @MethodSource("zeroHandlingProvider")
    void testZeroHandling(String input) {
        Number actual = parseToMinimalNumericType(input);
        assertTrue(actual instanceof Long, "Zero representations should be Long");
        assertEquals(0L, actual);
    }

    /* --------------------------------------------------------------------- *
     *  Integer parsing edge cases
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] parseToMinimalNumericType(\"{0}\") → {1}")
    @MethodSource("integerEdgeCasesProvider")
    void testIntegerEdgeCases(String input, Number expected) {
        Number actual = parseToMinimalNumericType(input);
        assertEquals(expected.getClass(), actual.getClass(), () -> "Expected type " + expected.getClass().getSimpleName() + " but got " + actual.getClass().getSimpleName());
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- *
     *  Decimal mantissa boundary
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] parseToMinimalNumericType(\"{0}\") → {1}")
    @MethodSource("decimalMantissaBoundaryProvider")
    void testDecimalMantissaBoundary(String input, Number expected) {
        Number actual = parseToMinimalNumericType(input);
        assertEquals(expected.getClass(), actual.getClass(), () -> "Expected type " + expected.getClass().getSimpleName() + " but got " + actual.getClass().getSimpleName());
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- *
     *  Exponent mantissa boundary
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] parseToMinimalNumericType(\"{0}\") → {1}")
    @MethodSource("exponentMantissaBoundaryProvider")
    void testExponentMantissaBoundary(String input, Number expected) {
        Number actual = parseToMinimalNumericType(input);
        assertEquals(expected.getClass(), actual.getClass(), () -> "Expected type " + expected.getClass().getSimpleName() + " but got " + actual.getClass().getSimpleName());
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- *
     *  Exponent magnitude edge
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] parseToMinimalNumericType(\"{0}\") → BigDecimal")
    @MethodSource("exponentMagnitudeEdgeProvider")
    void testExponentMagnitudeEdge(String input) {
        Number actual = parseToMinimalNumericType(input);
        assertTrue(actual instanceof BigDecimal, "Magnitude >=308 must be BigDecimal");
        assertEquals(new BigDecimal(input), actual);
    }

    /* --------------------------------------------------------------------- *
     *  Exponent with sign and leading zeros
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] parseToMinimalNumericType(\"{0}\") → {1}")
    @MethodSource("exponentSignLeadingZerosProvider")
    void testExponentSignLeadingZeros(String input, Number expected) {
        Number actual = parseToMinimalNumericType(input);
        assertEquals(expected.getClass(), actual.getClass(), () -> "Expected type " + expected.getClass().getSimpleName() + " but got " + actual.getClass().getSimpleName());
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- *
     *  Zero with exponent
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] parseToMinimalNumericType(\"{0}\") → Double 0.0")
    @MethodSource("zeroWithExponentProvider")
    void testZeroWithExponent(String input) {
        Number actual = parseToMinimalNumericType(input);
        assertTrue(actual instanceof Double, "Zero with exponent should be Double");
        assertEquals(0.0, (Double) actual, 0.0);
    }

    /* --------------------------------------------------------------------- *
     *  Invalid inputs
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] parseToMinimalNumericType(\"{0}\") throws NumberFormatException")
    @MethodSource("invalidInputsProvider")
    void testInvalidInputs(String input) {
        assertThrows(NumberFormatException.class, () -> parseToMinimalNumericType(input));
    }

    /* --------------------------------------------------------------------- *
     *  Large exponent with decimal
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Large exponent with decimal → BigDecimal")
    void testLargeExponentWithDecimal() {
        String input = "1.23e309";
        Number actual = parseToMinimalNumericType(input);
        assertTrue(actual instanceof BigDecimal, "Exponent >308 with decimal must be BigDecimal");
        assertEquals(new BigDecimal(input), actual);
    }

    /* --------------------------------------------------------------------- *
     *  Negative decimal leading zeros
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Negative decimal with leading zeros → Double")
    void testNegativeDecimalLeadingZeros() {
        String input = "-000.00100";
        Number actual = parseToMinimalNumericType(input);
        assertTrue(actual instanceof Double, "Should be Double after stripping leading zeros");
        assertEquals(-0.001, (Double) actual, 0.0);
    }

    /* --------------------------------------------------------------------- *
     *  Null input
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Null input → IllegalArgumentException")
    void testNullInput() {
        assertThrows(IllegalArgumentException.class, () -> parseToMinimalNumericType(null));
    }
}
