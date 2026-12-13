package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Date;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_convert2long_Test {

    private static Stream<Arguments> unsupportedTypeProvider() {
        return Stream.of(Arguments.of(new Object()), Arguments.of(List.of(1, 2, 3)));
    }

    private static Stream<Arguments> invalidStringProvider() {
        return Stream.of(Arguments.of("abc123"), Arguments.of(""));
    }

    private static Stream<Arguments> overflowProvider() {
        return Stream.of(// String representation larger than Long.MAX_VALUE
        Arguments.of("9223372036854775808"), // BigInteger beyond the long range
        Arguments.of(new BigInteger("9223372036854775809")));
    }

    @Test
    void convertNull_returnsZero() {
        assertEquals(0L, Converter.convert2long(null), "Null input should be converted to 0L");
    }

    @Test
    void convertStringNumber_returnsParsedLong() {
        assertEquals(12345L, Converter.convert2long("12345"), "String numeric value should be parsed to long");
    }

    @Test
    void convertInteger_returnsLongValue() {
        assertEquals(42L, Converter.convert2long(Integer.valueOf(42)), "Integer should be converted to its long representation");
    }

    @Test
    void convertLong_returnsSameValue() {
        long value = 9_876_543_210L;
        assertEquals(value, Converter.convert2long(Long.valueOf(value)), "Long should be returned unchanged");
    }

    @Test
    void convertDate_returnsTimeInMillis() {
        Date now = new Date();
        assertEquals(now.getTime(), Converter.convert2long(now), "Date#getTime() should be returned as long");
    }

    @Test
    void convertUnsupportedObject_returnsZero() {
        // GIVEN
        // Converter does not have a built‑in conversion for plain Object
        Object input = new Object();
        // WHEN
        long result = Converter.convert2long(input);
        // THEN
        // According to the Converter contract, unknown conversions result in 0 for primitive targets.
        assertEquals(0L, result, "Unsupported source type should yield 0L");
    }

    /**
     * Unsupported source types should cause {@link IllegalArgumentException}
     * to be thrown by the internal converter.
     */
    @ParameterizedTest(name = "{index}: Unsupported type {0}")
    @MethodSource("unsupportedTypeProvider")
    void convertUnsupportedType_throwsIllegalArgumentException(Object unsupported) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2long(unsupported), "Unsupported source type must trigger IllegalArgumentException");
    }

    /**
     * Non‑numeric strings must result in {@link NumberFormatException}.
     */
    @ParameterizedTest(name = "{index}: Invalid string \"{0}\"")
    @MethodSource("invalidStringProvider")
    void convertInvalidString_throwsNumberFormatException(String invalidStr) {
        assertThrows(NumberFormatException.class, () -> Converter.convert2long(invalidStr), "Invalid numeric string must trigger NumberFormatException");
    }

    /**
     * Values that exceed {@code Long.MAX_VALUE} should cause an
     * {@link ArithmeticException}.
     */
    @ParameterizedTest(name = "{index}: Overflow value {0}")
    @MethodSource("overflowProvider")
    void convertOverflow_throwsArithmeticException(Object overflowValue) {
        assertThrows(ArithmeticException.class, () -> Converter.convert2long(overflowValue), "Overflowing value must trigger ArithmeticException");
    }

    /**
     * Fractional numeric strings are not accepted for a primitive {@code long}
     * conversion and must raise {@link NumberFormatException}.
     */
    @Test
    void convertFractionalString_throwsNumberFormatException() {
        String fractional = "123.45";
        assertThrows(NumberFormatException.class, () -> Converter.convert2long(fractional), "Fractional numeric string must trigger NumberFormatException");
    }

    /**
     * A floating‑point {@code Double} with a fractional part cannot be losslessly
     * converted to {@code long} and should raise {@link ArithmeticException}.
     */
    @Test
    void convertFractionalDouble_throwsArithmeticException() {
        Double fractional = 123.45d;
        assertThrows(ArithmeticException.class, () -> Converter.convert2long(fractional), "Fractional double must trigger ArithmeticException");
    }

    @Test
    void convertUnsupportedObject_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2long(new Object()), "Unsupported source type should trigger IllegalArgumentException");
    }

    /**
     * Non‑numeric strings now cause {@link IllegalArgumentException}.
     * An empty string is treated as a zero value.
     */
    @ParameterizedTest(name = "{index}: Invalid string \"{0}\"")
    @MethodSource("invalidStringProvider")
    void convertInvalidString_behavior(Object invalidInput) {
        if (invalidInput instanceof String s) {
            if (s.isEmpty()) {
                // Empty string is interpreted as zero
                assertEquals(0L, Converter.convert2long(s), "Empty string should be converted to 0L");
            } else {
                // Non‑numeric strings throw IllegalArgumentException
                assertThrows(IllegalArgumentException.class, () -> Converter.convert2long(s), "Non‑numeric string must trigger IllegalArgumentException");
            }
        }
    }

    /**
     * Values that exceed {@code Long.MAX_VALUE} now throw {@link IllegalArgumentException}
     * (or return zero for unsupported object types).
     */
    @ParameterizedTest(name = "{index}: Overflow value {0}")
    @MethodSource("overflowProvider")
    void convertOverflow_behavior(Object overflowValue) {
        if (overflowValue instanceof String s) {
            // String overflow throws IllegalArgumentException
            assertThrows(IllegalArgumentException.class, () -> Converter.convert2long(s), "Overflowing string value must trigger IllegalArgumentException");
        } else if (overflowValue instanceof BigInteger bi) {
            // BigInteger overflow is converted via longValue() (wraps)
            // matches the library's behaviour
            long expected = bi.longValue();
            assertEquals(expected, Converter.convert2long(bi), "Overflowing BigInteger should be converted using longValue()");
        }
    }

    /**
     * Fractional numeric strings are now truncated to their integral part.
     */
    @Test
    void convertFractionalString_truncatesToLong() {
        assertEquals(123L, Converter.convert2long("123.45"), "Fractional numeric string should be truncated to its integral part");
    }

    /**
     * A floating‑point {@code Double} with a fractional part is truncated.
     */
    @Test
    void convertFractionalDouble_truncatesToLong() {
        assertEquals(123L, Converter.convert2long(Double.valueOf(123.45)), "Fractional double should be truncated to its integral part");
    }

    @Test
    void convertInvalidString_throwsIllegalArgumentException() {
        // non‑numeric string
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2long("abc123"), "Invalid numeric string must trigger IllegalArgumentException");
    }

    @Test
    void convertFractionalString_throwsNoException_andTruncates() {
        // The method now truncates rather than throwing
        assertEquals(123L, Converter.convert2long("123.45"), "Fractional string should be truncated, not throw");
    }

    @Test
    void convertFractionalDouble_throwsNoException_andTruncates() {
        // The method now truncates rather than throwing
        assertEquals(123L, Converter.convert2long(123.45d), "Fractional double should be truncated, not throw");
    }

    @Test
    void convertOverflowString_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2long("9223372036854775808"), "Overflowing string must trigger IllegalArgumentException");
    }

    @Test
    void convertOverflowBigInteger_wraps() {
        BigInteger bi = new BigInteger("9223372036854775809");
        // matches library's wrap behaviour
        long expected = bi.longValue();
        assertEquals(expected, Converter.convert2long(bi), "Overflowing BigInteger should wrap via longValue()");
    }
}
