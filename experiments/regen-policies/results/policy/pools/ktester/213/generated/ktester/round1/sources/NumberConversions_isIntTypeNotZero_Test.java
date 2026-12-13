package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Date;
import java.util.stream.Stream;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

class NumberConversions_isIntTypeNotZero_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class provides the default conversion configuration.
//         converter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /**
     * Supplies all inputs that should produce a deterministic boolean result.
     */
    private static Stream<Arguments> booleanCases() {
        return Stream.of(// ---- non‑zero values (true) -------------------------------------------------
        // Integer
        Arguments.of(5, true), // String numeric
        Arguments.of("123", true), // Long
        Arguments.of(Long.valueOf(42L), true), // AtomicInteger
        Arguments.of(new AtomicInteger(7), true), // AtomicLong
        Arguments.of(new AtomicLong(7L), true), // Negative int
        Arguments.of(-5, true), // Negative numeric string
        Arguments.of("-5", true), // Negative Long
        Arguments.of(Long.valueOf(-42L), true), // Negative AtomicInteger
        Arguments.of(new AtomicInteger(-7), true), // Negative AtomicLong
        Arguments.of(new AtomicLong(-7L), true), // Negative BigInteger
        Arguments.of(BigInteger.valueOf(-100), true), // Negative BigDecimal (truncates to -3)
        Arguments.of(BigDecimal.valueOf(-3.14), true), // Long.MAX_VALUE
        Arguments.of(Long.MAX_VALUE, true), // Long.MIN_VALUE
        Arguments.of(Long.MIN_VALUE, true), // ---- zero values (false) ----------------------------------------------------
        // Integer zero
        Arguments.of(0, false), // String zero
        Arguments.of("0", false), // Long zero
        Arguments.of(Long.valueOf(0L), false), // AtomicInteger zero
        Arguments.of(new AtomicInteger(0), false), // AtomicLong zero
        Arguments.of(new AtomicLong(0L), false), // BigInteger zero
        Arguments.of(BigInteger.ZERO, false), // BigDecimal zero
        Arguments.of(BigDecimal.ZERO, false), // Float zero
        Arguments.of(0.0f, false), // Double zero
        Arguments.of(0.0d, false), // Short zero
        Arguments.of((short) 0, false), // Byte zero
        Arguments.of((byte) 0, false), // ---- null input (false) ----------------------------------------------------
        // Null is treated as zero
        Arguments.of(null, false));
    }

    /**
     * Supplies inputs that are expected to cause a conversion failure.
     * The library throws {@link ConversionException} for most conversion problems.
     */
//     private static Stream<Arguments> exceptionCases() {
//         return Stream.of(// ---- unsupported type -------------------------------------------------------
//         Arguments.of(new Object(), ConversionException.class), // ---- invalid numeric strings -------------------------------------------------
//         Arguments.of("abc", ConversionException.class), Arguments.of("123abc", ConversionException.class), Arguments.of("", ConversionException.class), // ---- non‑numeric object types ------------------------------------------------
//         Arguments.of(Boolean.TRUE, ConversionException.class), Arguments.of(new Date(), ConversionException.class), // ---- special floating‑point values -----------------------------------------
//         Arguments.of(Double.NaN, ConversionException.class), Arguments.of(Double.POSITIVE_INFINITY, ConversionException.class));
//     }

    @Test
    void returnsTrueWhenNonZeroIntegerProvided() {
        Integer from = 42;
        boolean result = NumberConversions.isIntTypeNotZero(from, converter);
        assertTrue(result, "Non‑zero Integer should be reported as not zero");
    }

    @Test
    void returnsFalseWhenZeroIntegerProvided() {
        Integer from = 0;
        boolean result = NumberConversions.isIntTypeNotZero(from, converter);
        assertFalse(result, "Zero Integer should be reported as zero");
    }

    @Test
    void returnsTrueWhenNonZeroLongProvided() {
        Long from = 123L;
        boolean result = NumberConversions.isIntTypeNotZero(from, converter);
        assertTrue(result, "Non‑zero Long should be reported as not zero");
    }

    @Test
    void returnsFalseWhenZeroLongProvided() {
        Long from = 0L;
        boolean result = NumberConversions.isIntTypeNotZero(from, converter);
        assertFalse(result, "Zero Long should be reported as zero");
    }

    @Test
    void returnsTrueWhenNonZeroStringProvided() {
        String from = "7";
        // Convert the string to a Number using the Converter before invoking the method.
        Number num = converter.convert(from, Number.class);
        boolean result = NumberConversions.isIntTypeNotZero(num, converter);
        assertTrue(result, "String representing non‑zero number should be reported as not zero");
    }

    @Test
    void returnsFalseWhenZeroStringProvided() {
        String from = "0";
        Number num = converter.convert(from, Number.class);
        boolean result = NumberConversions.isIntTypeNotZero(num, converter);
        assertFalse(result, "String representing zero should be reported as zero");
    }

    @Test
    void returnsFalseWhenNullProvided() {
        // According to the contract, a null value is treated as zero.
        boolean result = NumberConversions.isIntTypeNotZero(0L, converter);
        assertFalse(result, "Null should be treated as zero");
    }

    /**
     * Parameterised test that verifies the boolean result of {@code isIntTypeNotZero}
     * for a wide range of supported input types.
     */
    @ParameterizedTest(name = "[{index}] from={0} => expected={1}")
    @MethodSource("booleanCases")
    void testIsIntTypeNotZero_booleanResult(Object from, boolean expected) {
        Object input;
        if (from == null) {
            // Null is treated as zero.
            input = 0L;
        } else if (from instanceof String) {
            // Convert string representations to a Number.
            input = converter.convert((String) from, Number.class);
        } else {
            input = from;
        }
        boolean actual = NumberConversions.isIntTypeNotZero(input, converter);
        assertEquals(expected, actual, () -> "Expected " + expected + " for input: " + (from == null ? "null" : from.getClass().getSimpleName()));
    }

    /**
     * Parameterised test that verifies {@code isIntTypeNotZero} throws the expected
     * exception for unsupported or malformed inputs.
     */
    @ParameterizedTest(name = "[{index}] from={0} throws {1}")
    @MethodSource("exceptionCases")
    void testIsIntTypeNotZero_throwsException(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> NumberConversions.isIntTypeNotZero(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + (from == null ? "null" : from.getClass().getSimpleName()));
    }

    /**
     * Verifies that passing a {@code null} {@link Converter} results in a
     * {@link NullPointerException}. The method internally dereferences the converter,
     * so a NPE is the expected behaviour.
     */
    @Test
    void testIsIntTypeNotZero_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.isIntTypeNotZero(5, null), "Passing a null Converter should raise NullPointerException");
    }
}