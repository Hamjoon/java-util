package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_integerTypeToBigDecimal_Test {

    /**
     * Converter instance used for all tests.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Converter requires a ConverterOptions instance; the default options are sufficient for these tests.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    static Stream<Arguments> validIntegerConversions() {
        return Stream.of(Arguments.of("Convert a plain Integer to BigDecimal", 123, BigDecimal.valueOf(123L)), Arguments.of("Convert a plain Long to BigDecimal", 123L, BigDecimal.valueOf(123L)), Arguments.of("Convert a Short to BigDecimal (widened to long)", Short.valueOf((short) 123), BigDecimal.valueOf(123L)), Arguments.of("Convert a Byte to BigDecimal (widened to long)", Byte.valueOf((byte) 123), BigDecimal.valueOf(123L)), Arguments.of("Convert a BigInteger that fits into a long", new BigInteger("1234567890123456789"), new BigDecimal(new BigInteger("1234567890123456789"))), Arguments.of("Convert an AtomicInteger to BigDecimal", new AtomicInteger(123), BigDecimal.valueOf(123L)), Arguments.of("Convert an AtomicLong to BigDecimal", new AtomicLong(123L), BigDecimal.valueOf(123L)), Arguments.of("Convert a numeric String to BigDecimal", "456", BigDecimal.valueOf(456L)), Arguments.of("Convert Long.MAX_VALUE to BigDecimal", Long.MAX_VALUE, BigDecimal.valueOf(Long.MAX_VALUE)), Arguments.of("Convert Long.MIN_VALUE to BigDecimal", Long.MIN_VALUE, BigDecimal.valueOf(Long.MIN_VALUE)), Arguments.of("Convert a negative Integer literal", -123, BigDecimal.valueOf(-123L)), Arguments.of("Convert a negative Long literal", -123L, BigDecimal.valueOf(-123L)), Arguments.of("Convert a numeric String representing a negative number", "-456", BigDecimal.valueOf(-456L)));
    }

    static Stream<Arguments> exceptionalConversions() {
        return Stream.of(// Null and empty inputs
        Arguments.of("Passing a null 'from' argument should result in NullPointerException", null, NullPointerException.class), Arguments.of("An empty String cannot be parsed to a number; expect NumberFormatException", "", NumberFormatException.class), // Invalid string formats
        Arguments.of("Non‑numeric String should cause NumberFormatException", "abc123", NumberFormatException.class), Arguments.of("String with leading/trailing whitespace is not trimmed; expect NumberFormatException", "  789  ", NumberFormatException.class), // BigInteger overflow handling
        Arguments.of("BigInteger larger than Long.MAX_VALUE should cause ArithmeticException", new BigInteger("9223372036854775808"), ArithmeticException.class), Arguments.of("BigInteger smaller than Long.MIN_VALUE should cause ArithmeticException", new BigInteger("-9223372036854775809"), ArithmeticException.class), // Unsupported type conversions
        Arguments.of("Boolean should not be convertible to a numeric long; expect ClassCastException", Boolean.TRUE, ClassCastException.class), Arguments.of("Arbitrary Object should result in ClassCastException", new Object(), ClassCastException.class), // Floating‑point numeric strings
        Arguments.of("String representing a floating‑point number cannot be parsed as a long; expect NumberFormatException", "123.99", NumberFormatException.class), // Unsupported numeric wrapper types
        Arguments.of("Double instance should not be convertible to a long; expect ClassCastException", 123.45, ClassCastException.class), Arguments.of("Float instance should not be convertible to a long; expect ClassCastException", 123.0f, ClassCastException.class), Arguments.of("BigDecimal instance is not supported by integer conversion; expect ClassCastException", new BigDecimal("123"), ClassCastException.class), // Unsupported object types
        Arguments.of("Character cannot be interpreted as a numeric long; expect ClassCastException", '5', ClassCastException.class), Arguments.of("java.util.Date is not a supported integer source; expect ClassCastException", new Date(), ClassCastException.class), Arguments.of("java.time.LocalDateTime cannot be converted to a long via integer conversion; expect ClassCastException", LocalDateTime.now(), ClassCastException.class), // String format edge cases
        Arguments.of("Hexadecimal notation is not accepted by toLong; expect NumberFormatException", "0xFF", NumberFormatException.class), Arguments.of("String containing commas cannot be parsed as a plain long; expect NumberFormatException", "1,000", NumberFormatException.class));
    }

    @Test
    void integerFromInteger() {
        Integer source = 42;
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(source, converter);
        assertEquals(BigDecimal.valueOf(42L), result, "Integer should be converted to equivalent BigDecimal");
    }

    @Test
    void integerFromLong() {
        // Long.MAX_VALUE
        Long source = 9_223_372_036_854_775_807L;
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(source, converter);
        assertEquals(BigDecimal.valueOf(source), result, "Long should be converted to equivalent BigDecimal");
    }

    @Test
    void integerFromShort() {
        Short source = 123;
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(source, converter);
        assertEquals(BigDecimal.valueOf(source.longValue()), result, "Short should be converted to equivalent BigDecimal");
    }

    @Test
    void integerFromByte() {
        Byte source = 7;
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(source, converter);
        assertEquals(BigDecimal.valueOf(source.longValue()), result, "Byte should be converted to equivalent BigDecimal");
    }

    @Test
    void integerFromAtomicInteger() {
        AtomicInteger source = new AtomicInteger(555);
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(source, converter);
        assertEquals(BigDecimal.valueOf(source.get()), result, "AtomicInteger should be converted to equivalent BigDecimal");
    }

    @Test
    void integerFromAtomicLong() {
        AtomicLong source = new AtomicLong(1_234_567_890L);
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(source, converter);
        assertEquals(BigDecimal.valueOf(source.get()), result, "AtomicLong should be converted to equivalent BigDecimal");
    }

    @Test
    void integerFromNullReturnsZero() {
        // According to the contract of Converter, null is converted to zero for numeric primitives.
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(null, converter);
        assertEquals(BigDecimal.ZERO, result, "Null input should yield BigDecimal zero");
    }

    /* --------------------------------------------------------------
     *  Valid integer conversions – expected to return a proper BigDecimal
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validIntegerConversions")
    void testValidIntegerConversions(String description, Object from, BigDecimal expected) {
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(from, converter);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  Null and malformed inputs – expected to throw exceptions
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionalConversions")
    void testExceptionalConversions(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> NumberConversions.integerTypeToBigDecimal(from, converter), description);
    }
}
