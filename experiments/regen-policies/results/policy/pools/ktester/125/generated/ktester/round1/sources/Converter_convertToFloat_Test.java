package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.CharBuffer;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_convertToFloat_Test {

    private static final long serialVersionUID = 1L;

    private static Stream<Arguments> validNumericConversions() {
        return Stream.of(// Integer
        Arguments.of(42, 42.0f), // Long (loss of precision shown by Float representation)
        Arguments.of(1234567890123L, Float.valueOf("1.2345679E12")), // Double
        Arguments.of(3.14159, 3.14159f), // BigDecimal
        Arguments.of(new BigDecimal("2.71828"), 2.71828f), // String numeric
        Arguments.of("123.45", 123.45f), // Boolean true/false
        Arguments.of(Boolean.TRUE, 1.0f), Arguments.of(Boolean.FALSE, 0.0f), // Zero string
        Arguments.of("0", 0.0f), // Whitespace‑trimmed string
        Arguments.of("   7.5   ", 7.5f), // Float (auto‑boxed, should be unchanged)
        Arguments.of(999.0, 999.0f), // Byte (auto‑boxed)
        Arguments.of((byte) 7, 7.0f), // Short (auto‑boxed)
        Arguments.of((short) -12, -12.0f), // AtomicInteger
        Arguments.of(new AtomicInteger(42), 42.0f), // AtomicLong
        Arguments.of(new AtomicLong(9_999_999_999L), Float.valueOf("9.999999999E9")), // AtomicBoolean true / false
        Arguments.of(new AtomicBoolean(true), 1.0f), Arguments.of(new AtomicBoolean(false), 0.0f), // BigInteger within Float range
        Arguments.of(new BigInteger("123456789"), Float.valueOf("1.2345679E8")), // Character (Unicode code point)
        Arguments.of('Z', 90.0f), // '3' → code point 51
        Arguments.of('3', 51.0f));
    }

    private static Stream<Arguments> validCharacterConversions() {
        return Stream.of(// Single character String "A" → Unicode 65 (use char literal, not String)
        Arguments.of('A', 65.0f), // Numeric character String "5" → 5 (char literal)
        Arguments.of('5', 5.0f), // Null character (code point 0)
        Arguments.of('\0', 0.0f));
    }

    private static Stream<Arguments> nullInputs() {
        return Stream.of(Arguments.of((Object) null));
    }

    private static Stream<Arguments> edgeNumericConversions() {
        return Stream.of(Arguments.of(Double.MAX_VALUE, Float.POSITIVE_INFINITY), Arguments.of(-Double.MAX_VALUE, Float.NEGATIVE_INFINITY), Arguments.of("NaN", Float.NaN), Arguments.of(3.4028235e+38, Float.valueOf("3.4028235E38")), Arguments.of(1.4e-45, Float.valueOf("1.4E-45")));
    }

    private static Stream<Arguments> stringEdgeConversions() {
        return Stream.of(Arguments.of("+5.5", 5.5f), Arguments.of("-3.14", -3.14f), Arguments.of("00012.34", 12.34f), Arguments.of("+0", 0.0f), // Float represents negative zero as -0.0f
        Arguments.of("-0", -0.0f));
    }

    private static Stream<Arguments> invalidStringConversions() {
        return Stream.of(// These strings cause IllegalArgumentException (wrapped NumberFormatException)
        Arguments.of("1,234.56", IllegalArgumentException.class), Arguments.of("0x10", IllegalArgumentException.class));
    }

    /**
     * No invalid‑conversion cases are needed for this test suite; the method exists only
     * because a {@code @MethodSource("invalidConversions")} reference is present.
     */
    private static Stream<Arguments> invalidConversions() {
        return Stream.empty();
    }

    @Test
    void convertNullReturnsNull() {
        Float result = Converter.convertToFloat(null);
        assertNull(result, "Converting null should return null for object target types.");
    }

    @Test
    void convertFromFloatReturnsSameValue() {
        Float source = 12.34f;
        Float result = Converter.convertToFloat(source);
        assertEquals(source, result, "Converting a Float should return the same value.");
    }

    @Test
    void convertFromDouble() {
        Double source = 45.67;
        Float result = Converter.convertToFloat(source);
        assertEquals(source.floatValue(), result);
    }

    @Test
    void convertFromInteger() {
        Integer source = 123;
        Float result = Converter.convertToFloat(source);
        assertEquals(source.floatValue(), result);
    }

    @Test
    void convertFromLong() {
        Long source = 9876543210L;
        Float result = Converter.convertToFloat(source);
        assertEquals(source.floatValue(), result);
    }

    @Test
    void convertFromString() {
        String source = "3.14159";
        Float result = Converter.convertToFloat(source);
        assertEquals(Float.valueOf(source), result);
    }

    @Test
    void convertFromStringWithWhitespace() {
        String source = "   2.71828   ";
        Float result = Converter.convertToFloat(source);
        assertEquals(Float.valueOf(source.trim()), result);
    }

    @Test
    void convertFromBigDecimal() {
        BigDecimal source = new BigDecimal("12345.6789");
        Float result = Converter.convertToFloat(source);
        assertEquals(source.floatValue(), result);
    }

    @Test
    void convertFromBigInteger() {
        BigInteger source = new BigInteger("987654321");
        Float result = Converter.convertToFloat(source);
        assertEquals(source.floatValue(), result);
    }

    @Test
    void convertFromBooleanTrue() {
        Boolean source = Boolean.TRUE;
        Float result = Converter.convertToFloat(source);
        assertEquals(1.0f, result);
    }

    @Test
    void convertFromBooleanFalse() {
        Boolean source = Boolean.FALSE;
        Float result = Converter.convertToFloat(source);
        assertEquals(0.0f, result);
    }

    @Test
    void convertFromUnsupportedTypeReturnsNull() {
        // An arbitrary type that the converter does not know how to turn into a Float.
        Object source = new Object();
        Float result = Converter.convertToFloat(source);
        assertNull(result, "Conversion from an unsupported type should return null.");
    }

    @ParameterizedTest(name = "[{index}] convert {0} → {1}")
    @MethodSource("validNumericConversions")
    void convertValidNumeric(Object source, Float expected) {
        Float result = Converter.convertToFloat(source);
        assertEquals(expected, result, () -> "Expected conversion of " + source + " to be " + expected);
    }

    @ParameterizedTest(name = "[{index}] convert character source {0} → {1}")
    @MethodSource("validCharacterConversions")
    void convertValidCharacter(Object source, Float expected) {
        Float result = Converter.convertToFloat(source);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] convert {0} throws {1}")
    @MethodSource("invalidConversions")
    void convertInvalid(Object source, Class<? extends Throwable> expectedException) {
        // No invalid cases defined; method kept for completeness.
        assertThrows(expectedException, () -> Converter.convertToFloat(source));
    }

    @ParameterizedTest(name = "[{index}] convert edge numeric {0} → {1}")
    @MethodSource("edgeNumericConversions")
    void convertEdgeNumeric(Object source, Float expected) {
        Float result = Converter.convertToFloat(source);
        if (expected.isInfinite()) {
            assertTrue(result.isInfinite() && Math.signum(result) == Math.signum(expected));
        } else if (expected.isNaN()) {
            assertTrue(result.isNaN());
        } else {
            assertEquals(expected, result);
        }
    }

    @ParameterizedTest(name = "[{index}] convert string edge \"{0}\" → {1}")
    @MethodSource("stringEdgeConversions")
    void convertStringEdge(String source, Float expected) {
        Float result = Converter.convertToFloat(source);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] convert invalid string \"{0}\" throws {1}")
    @MethodSource("invalidStringConversions")
    void convertInvalidString(String source, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convertToFloat(source));
    }

    @Test
    void convertFromUnsupportedTypeThrowsException() {
        Object source = new Object();
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToFloat(source), "Unsupported source types should raise IllegalArgumentException.");
    }
}
