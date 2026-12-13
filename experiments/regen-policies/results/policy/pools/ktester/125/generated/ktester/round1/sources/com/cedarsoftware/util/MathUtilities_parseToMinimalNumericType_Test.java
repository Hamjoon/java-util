package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import static com.cedarsoftware.util.MathUtilities.parseToMinimalNumericType;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class MathUtilities_parseToMinimalNumericType_Test {

    private void assertExpected(String expected, Number actual) {
        int colon = expected.indexOf(':');
        String type = (colon == -1) ? expected : expected.substring(0, colon);
        String value = (colon == -1) ? "" : expected.substring(colon + 1);
        switch(type) {
            case "Long":
                assertTrue(actual instanceof Long, "Expected a Long");
                assertEquals(Long.parseLong(value), actual);
                break;
            case "BigInteger":
                assertTrue(actual instanceof BigInteger, "Expected a BigInteger");
                assertEquals(new BigInteger(value), actual);
                break;
            case "Double":
                assertTrue(actual instanceof Double, "Expected a Double");
                assertEquals(Double.parseDouble(value), (Double) actual, 0.0);
                break;
            case "BigDecimal":
                assertTrue(actual instanceof BigDecimal, "Expected a BigDecimal");
                assertEquals(0, new BigDecimal(value).compareTo((BigDecimal) actual), "BigDecimal values differ");
                break;
            default:
                fail("Unsupported expected type: " + type);
        }
    }

    private static Stream<Arguments> successfulParseProvider() {
        return Stream.of(Arguments.of("-00123", "Long:-123"), Arguments.of("+00045", "Long:45"), Arguments.of("00067", "Long:67"), Arguments.of("123.45", "Double:123.45"), Arguments.of("12345678901234567.0", "BigDecimal:12345678901234567.0"), Arguments.of("1.23e5", "Double:123000.0"), Arguments.of("1e309", "BigDecimal:1e309"), Arguments.of("12345678901234567e5", "BigDecimal:12345678901234567e5"), Arguments.of("1e-5", "Double:1.0E-5"), Arguments.of("123456789012345678", "Long:123456789012345678"), Arguments.of("9223372036854775807", "Long:9223372036854775807"), Arguments.of("9223372036854775808", "BigInteger:9223372036854775808"), Arguments.of("-9223372036854775808", "Long:-9223372036854775808"), Arguments.of("-9223372036854775809", "BigInteger:-9223372036854775809"), Arguments.of(".123", "Double:0.123"), Arguments.of(".1234567890123456", "Double:0.1234567890123456"), Arguments.of(".12345678901234567", "BigDecimal:0.12345678901234567"), Arguments.of("+1.23E5", "Double:123000.0"), Arguments.of("-1E-5", "Double:-1.0E-5"), Arguments.of("1e307", "Double:1.0E307"), Arguments.of("1e308", "BigDecimal:1e308"), Arguments.of("1e-308", "BigDecimal:1e-308"), Arguments.of("1e-307", "Double:1.0E-307"), Arguments.of("1e005", "Double:100000.0"), Arguments.of("1e+005", "Double:100000.0"), Arguments.of("1234567890123456.0", "Double:1234567890123456.0"), Arguments.of("12345678901234567.0", "BigDecimal:12345678901234567.0"), Arguments.of("1000000000000000000", "Long:1000000000000000000"), Arguments.of("-1000000000000000000", "Long:-1000000000000000000"));
    }

    private static Stream<Arguments> exceptionParseProvider() {
        return Stream.of(Arguments.of("0", "Exception:NumberFormatException"), Arguments.of("-0", "Exception:NumberFormatException"), Arguments.of("+0", "Exception:NumberFormatException"), Arguments.of("+000", "Exception:NumberFormatException"), Arguments.of("-000", "Exception:NumberFormatException"), Arguments.of(null, "Exception:NullPointerException"), Arguments.of("", "Exception:NumberFormatException"), Arguments.of("+", "Exception:NumberFormatException"), Arguments.of("-", "Exception:NumberFormatException"), Arguments.of("12a3", "Exception:NumberFormatException"), Arguments.of("1e5a", "Exception:NumberFormatException"), Arguments.of("abc", "Exception:NumberFormatException"), Arguments.of("--123", "Exception:NumberFormatException"), Arguments.of("1e", "Exception:NumberFormatException"), Arguments.of("1e+", "Exception:NumberFormatException"), Arguments.of("1e-", "Exception:NumberFormatException"), Arguments.of(".", "Exception:NumberFormatException"), Arguments.of(".e5", "Exception:NumberFormatException"));
    }

    @Test
    void testParseLongWithinRange() {
        Number n = parseToMinimalNumericType("12345");
        assertTrue(n instanceof Long, "Should be a Long for values fitting in long");
        assertEquals(12345L, n);
    }

    @Test
    void testParseLongNegativeWithLeadingZeros() {
        Number n = parseToMinimalNumericType("-00000123");
        assertTrue(n instanceof Long, "Negative numbers with leading zeros should still be Long");
        assertEquals(-123L, n);
    }

    @Test
    void testParseBigIntegerBeyondLong() {
        // Value just above Long.MAX_VALUE
        String big = Long.toString(Long.MAX_VALUE) + "0";
        Number n = parseToMinimalNumericType(big);
        assertTrue(n instanceof BigInteger, "Value exceeding Long.MAX_VALUE must be a BigInteger");
        assertEquals(new BigInteger(big), n);
    }

    @Test
    void testParseBigIntegerNegativeBeyondLong() {
        // Value just below Long.MIN_VALUE
        String bigNeg = Long.toString(Long.MIN_VALUE) + "0";
        Number n = parseToMinimalNumericType(bigNeg);
        assertTrue(n instanceof BigInteger, "Negative value exceeding Long.MIN_VALUE must be a BigInteger");
        assertEquals(new BigInteger(bigNeg), n);
    }

    @Test
    void testParseSimpleDouble() {
        Number n = parseToMinimalNumericType("3.14159");
        assertTrue(n instanceof Double, "Simple decimal should be parsed as Double");
        assertEquals(3.14159, (Double) n, 0.0);
    }

    @Test
    void testParseDoubleWithExponentWithinLimit() {
        // Exponent magnitude < 308, mantissa length < 17 → Double
        Number n = parseToMinimalNumericType("1.23e5");
        assertTrue(n instanceof Double, "Exponent within Double limits should stay Double");
        assertEquals(1.23e5, (Double) n, 0.0);
    }

    @Test
    void testParseDoubleSwitchToBigDecimalDueToLargeExponent() {
        // Exponent magnitude >= 308 forces BigDecimal
        String sci = "1.23e309";
        Number n = parseToMinimalNumericType(sci);
        assertTrue(n instanceof BigDecimal, "Exponent > 308 must be parsed as BigDecimal");
        assertEquals(new BigDecimal(sci), n);
    }

    @Test
    void testParseDoubleSwitchToBigDecimalDueToPrecision() {
        // 18 digits in mantissa forces BigDecimal
        String manyDigits = "123456789012345678.9";
        Number n = parseToMinimalNumericType(manyDigits);
        assertTrue(n instanceof BigDecimal, "Mantissa >= 17 digits should be BigDecimal");
        assertEquals(new BigDecimal(manyDigits), n);
    }

    @Test
    void testParseScientificNotationExceedingDouble() {
        // Exceeds Double.MAX_VALUE exponent
        String tooBig = "1e1024";
        Number n = parseToMinimalNumericType(tooBig);
        assertTrue(n instanceof BigDecimal, "Exponent far beyond Double range must be BigDecimal");
        assertEquals(new BigDecimal(tooBig), n);
    }

    @Test
    void testParseZeroPreservesSignAndLeadingZeros() {
        Number n1 = parseToMinimalNumericType("0000");
        assertTrue(n1 instanceof Long);
        assertEquals(0L, n1);
        Number n2 = parseToMinimalNumericType("-0000");
        assertTrue(n2 instanceof Long);
        // -0 parsed as 0 for integral types
        assertEquals(0L, n2);
        Number n3 = parseToMinimalNumericType("+0000.0");
        assertTrue(n3 instanceof Double);
        assertEquals(0.0, (Double) n3, 0.0);
    }

    @Test
    void testParseWithExplicitPositiveSign() {
        Number n = parseToMinimalNumericType("+42");
        assertTrue(n instanceof Long);
        assertEquals(42L, n);
    }

    @Test
    void testParseWithDecimalAndLeadingZerosInExponent() {
        String s = "1.45e+0000000000000000000000307";
        Number n = parseToMinimalNumericType(s);
        // Mantissa length < 17, exponent < 308 → Double
        assertTrue(n instanceof Double, "Large exponent with leading zeros still within Double limits");
    }

    @Test
    void testParseMaxDoubleScientificNotationAsBigDecimal() {
        // Double.MAX_VALUE expressed in scientific notation – should stay Double
        String maxDoubleSci = "1.7976931348623157e308";
        Number n = parseToMinimalNumericType(maxDoubleSci);
        assertTrue(n instanceof Double, "Exact Double.MAX_VALUE should be parsed as Double");
        assertEquals(Double.parseDouble(maxDoubleSci), (Double) n);
    }

    @Test
    void testParseJustAboveMaxDoubleScientificNotationAsBigDecimal() {
        // Slightly larger than Double.MAX_VALUE – must become BigDecimal
        String justAbove = "1.7976931348623158e308";
        Number n = parseToMinimalNumericType(justAbove);
        assertTrue(n instanceof BigDecimal, "Value just above Double.MAX_VALUE must be BigDecimal");
        assertEquals(new BigDecimal(justAbove), n);
    }

    @ParameterizedTest(name = "[{index}] {0} → {1}")
    @MethodSource("successfulParseProvider")
    void testSuccessfulParse(String numStr, String expected) {
        Number result = parseToMinimalNumericType(numStr);
        assertExpected(expected, result);
    }

    @ParameterizedTest(name = "[{index}] {0} throws {1}")
    @MethodSource("exceptionParseProvider")
    void testParseThrowsException(String numStr, String expectedException) {
        String exceptionName = expectedException.substring("Exception:".length());
        Class<? extends Throwable> exceptionClass;
        try {
            exceptionClass = (Class<? extends Throwable>) Class.forName("java.lang." + exceptionName);
        } catch (ClassNotFoundException e) {
            fail("Unsupported exception type in test data: " + exceptionName);
            return;
        }
        assertThrows(exceptionClass, () -> parseToMinimalNumericType(numStr));
    }
}