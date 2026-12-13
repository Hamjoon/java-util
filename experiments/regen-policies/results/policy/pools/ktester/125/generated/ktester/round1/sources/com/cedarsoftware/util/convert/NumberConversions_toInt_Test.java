package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toInt_Test {

    // but we provide one for completeness and future‑proofing.
    private static Converter realConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a Converter with its default configuration.
        // Converter requires a ConverterOptions instance; the default constructor gives the standard settings.
//         realConverter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static Converter reference.
        realConverter = null;
    }

    private static Stream<Arguments> successCases() {
        // A mock converter used for the “non‑null converter usage” group.
        Converter mockConverter = Mockito.mock(Converter.class);
        return Stream.of(// ----- Valid Number conversions -----
        Arguments.of(42, realConverter, 42, "Convert a plain Integer to int; should return the same value."), Arguments.of(1234567890123L, realConverter, (int) 1234567890123L, "Convert a Long whose intValue() truncates the high‑order bits; verifies overflow handling."), Arguments.of(3.14, realConverter, 3, "Convert a Double; intValue() should truncate the fractional part."), Arguments.of(new BigDecimal("-7.9"), realConverter, -7, "Convert a BigDecimal; intValue() truncates toward zero."), Arguments.of(new BigInteger("12345678901234567890"), realConverter, new BigInteger("12345678901234567890").intValue(), "Convert a BigInteger that exceeds int range; intValue() returns low‑order 32 bits."), Arguments.of(new AtomicInteger(99), realConverter, 99, "Convert an AtomicInteger, which extends Number."), Arguments.of(new AtomicLong(1234567890123L), realConverter, (int) 1234567890123L, "Convert an AtomicLong; intValue() behaves like Long.intValue()."), // ----- Boundary values -----
        Arguments.of(0, realConverter, 0, "Zero value should remain zero."), Arguments.of(Integer.MIN_VALUE, realConverter, Integer.MIN_VALUE, "Minimum int value should be returned unchanged."), Arguments.of(Integer.MAX_VALUE, realConverter, Integer.MAX_VALUE, "Maximum int value should be returned unchanged."), // ----- Additional Number types -----
        Arguments.of(Byte.valueOf((byte) 127), realConverter, 127, "Convert a Byte instance; intValue() should return the same numeric value."), Arguments.of(Short.valueOf((short) -12345), realConverter, -12345, "Convert a Short instance; intValue() should preserve the sign and magnitude."), Arguments.of(Float.valueOf(2.99f), realConverter, 2, "Convert a positive Float; fractional part is truncated toward zero."), Arguments.of(Float.valueOf(-2.99f), realConverter, -2, "Convert a negative Float; fractional part is truncated toward zero."), // ----- Special floating values -----
        Arguments.of(Double.NaN, realConverter, 0, "Convert Double.NaN; casting to int yields 0."), Arguments.of(Double.POSITIVE_INFINITY, realConverter, Integer.MAX_VALUE, "Convert Double.POSITIVE_INFINITY; intValue() returns Integer.MAX_VALUE."), Arguments.of(Double.NEGATIVE_INFINITY, realConverter, Integer.MIN_VALUE, "Convert Double.NEGATIVE_INFINITY; intValue() returns Integer.MIN_VALUE."), // ----- Large magnitude numbers -----
        Arguments.of(new BigDecimal("2147483648"), realConverter, new BigDecimal("2147483648").intValue(), "BigDecimal just above Integer.MAX_VALUE; intValue() overflows to Integer.MIN_VALUE."), Arguments.of(new BigInteger("-12345678901234567890"), realConverter, new BigInteger("-12345678901234567890").intValue(), "Negative BigInteger exceeding int range; intValue() returns low‑order 32 bits (positive due to two's complement)."), // ----- Custom Number subclass -----
        Arguments.of(new Number() {

            @Override
            public int intValue() {
                return 42;
            }

            @Override
            public long longValue() {
                return 42L;
            }

            @Override
            public float floatValue() {
                return 42f;
            }

            @Override
            public double doubleValue() {
                return 42d;
            }
        }, realConverter, 42, "User‑defined Number subclass that overrides intValue() to return a constant."), // ----- Non‑null converter usage -----
        Arguments.of(55, mockConverter, 55, "Pass a non‑null Converter implementation; method should ignore it and still return the correct int value."), Arguments.of(new BigDecimal("-9999999999"), mockConverter, new BigDecimal("-9999999999").intValue(), "Non‑null Converter with a BigDecimal that overflows; confirms converter is not consulted."));
    }

    private static Stream<Arguments> exceptionCases() {
        return Stream.of(// ----- Null and non‑Number inputs -----
        Arguments.of(null, realConverter, NullPointerException.class, "Casting null to Number yields null; calling intValue() throws NPE."), Arguments.of("not a number", realConverter, ClassCastException.class, "A non‑Number object (String) cannot be cast to Number; should raise ClassCastException."), Arguments.of(new Object(), realConverter, ClassCastException.class, "An arbitrary Object is not a Number; casting fails."), // ----- Exception from intValue -----
        Arguments.of(new Number() {

            @Override
            public int intValue() {
                throw new IllegalArgumentException("intValue failure");
            }

            @Override
            public long longValue() {
                return 0L;
            }

            @Override
            public float floatValue() {
                return 0f;
            }

            @Override
            public double doubleValue() {
                return 0d;
            }
        }, realConverter, IllegalArgumentException.class, "Custom Number subclass whose intValue() method throws an unchecked exception; toInt should propagate the exception."));
    }

    @Test
    void toInt_withInteger_returnsSameValue() {
        Integer source = 42;
        int result = NumberConversions.toInt(source, realConverter);
        assertEquals(42, result);
    }

    @Test
    void toInt_withLong_truncatesToInt() {
        // Long.MAX_VALUE
        Long source = 9_223_372_036_854_775_807L;
        // lower 32 bits
        int expected = source.intValue();
        int result = NumberConversions.toInt(source, realConverter);
        assertEquals(expected, result);
    }

    @Test
    void toInt_withDouble_truncatesFraction() {
        Double source = 3.99;
        int result = NumberConversions.toInt(source, realConverter);
        assertEquals(3, result);
    }

    @Test
    void toInt_withBigDecimal_truncatesFraction() {
        BigDecimal source = new BigDecimal("123.456");
        int result = NumberConversions.toInt(source, realConverter);
        assertEquals(123, result);
    }

    @Test
    void toInt_withNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toInt(null, realConverter));
    }

    @Test
    void toInt_withNonNumber_throwsClassCastException() {
        String source = "not a number";
        assertThrows(ClassCastException.class, () -> NumberConversions.toInt(source, realConverter));
    }

    /**
     * Successful conversions – each argument supplies:
     *   1. the {@code from} object,
     *   2. the {@code Converter} to pass (may be {@code null} or a mock),
     *   3. the expected {@code int} result,
     *   4. a short description used as the test name.
     */
    @ParameterizedTest(name = "{3}")
    @MethodSource("successCases")
    void toInt_success(Object from, Converter converter, int expected, String description) {
        // Use the provided converter (may be null); the method ignores it.
        int result = NumberConversions.toInt(from, converter);
        assertEquals(expected, result, description);
    }

    /**
     * Expected exception cases – each argument supplies:
     *   1. the {@code from} object,
     *   2. the {@code Converter} to pass,
     *   3. the expected exception class,
     *   4. a description.
     */
    @ParameterizedTest(name = "{3}")
    @MethodSource("exceptionCases")
    void toInt_exceptions(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> NumberConversions.toInt(from, converter), description);
    }
}