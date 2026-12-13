package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Year;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
// <-- added import
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toYear_Test {

    private static Stream<Arguments> validNumericConversions() {
        return Stream.of(// Integer representing a typical positive year.
        Arguments.of(Integer.valueOf(2021), Year.of((short) 2021), "Convert an Integer representing a typical positive year."), // Long value to a Year.
        Arguments.of(Long.valueOf(1999L), Year.of((short) 1999), "Convert a Long value to a Year."), // Short with value zero; Year zero is valid.
        Arguments.of(Short.valueOf((short) 0), Year.of((short) 0), "Convert a Short with value zero; Year zero is valid."), // Byte (negative) to a Year.
        Arguments.of(Byte.valueOf((byte) -5), Year.of((short) -5), "Convert a Byte (negative) to a Year."), // BigDecimal (value 2022) to a Year; shortValue truncates correctly.
        Arguments.of(new BigDecimal("2022"), Year.of((short) 2022), "Convert a BigDecimal (value 2022) to a Year; shortValue truncates correctly."), // Double with fractional part; shortValue truncates toward zero.
        Arguments.of(Double.valueOf(2023.9), Year.of((short) 2023), "Convert a Double with fractional part; shortValue truncates toward zero."), // Short.MAX_VALUE; verifies upper bound of short range.
        Arguments.of(Short.valueOf(Short.MAX_VALUE), Year.of(Short.MAX_VALUE), "Convert Short.MAX_VALUE; verifies upper bound of short range."), // Short.MIN_VALUE; verifies lower bound of short range.
        Arguments.of(Short.valueOf(Short.MIN_VALUE), Year.of(Short.MIN_VALUE), "Convert Short.MIN_VALUE; verifies lower bound of short range."));
    }

    private static Stream<Arguments> overflowAndTruncation() {
        return Stream.of(// Integer value 40000 exceeds short range; wraps to -25536.
        Arguments.of(Integer.valueOf(40000), Year.of((short) -25536), "Integer value 40000 exceeds short range; shortValue wraps to -25536."), // Negative Integer -40000 wraps to positive short 25536.
        Arguments.of(Integer.valueOf(-40000), Year.of((short) 25536), "Negative Integer -40000 wraps to positive short 25536."), // Long value 50000 overflows short range, resulting in -15536.
        Arguments.of(Long.valueOf(50000L), Year.of((short) -15536), "Long value 50000 overflows short range, resulting in -15536."), // BigDecimal 70000 truncates to short 4464 (70000 - 65536).
        Arguments.of(new BigDecimal("70000"), Year.of((short) 4464), "BigDecimal 70000 truncates to short 4464 (70000 - 65536)."));
    }

    private static Stream<Arguments> exceptionalInputs() {
        return Stream.of(// Null source should raise NPE before conversion.
        Arguments.of(null, NullPointerException.class, "Passing null as the source object should raise NPE before conversion."), // Non‑Number (String) cannot be cast to Number, resulting in CCE.
        Arguments.of("2021", ClassCastException.class, "A non‑Number (String) cannot be cast to Number, resulting in CCE."), // Custom Number whose shortValue throws RuntimeException.
        Arguments.of(new Number() {

            @Override
            public int intValue() {
                return 0;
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

            @Override
            public byte byteValue() {
                return 0;
            }

            @Override
            public short shortValue() {
                throw new RuntimeException("shortValue failure");
            }
        }, RuntimeException.class, "Custom Number implementation whose shortValue throws RuntimeException."), // Custom Number whose shortValue throws IllegalArgumentException.
        Arguments.of(new Number() {

            @Override
            public int intValue() {
                return 0;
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

            @Override
            public byte byteValue() {
                return 0;
            }

            @Override
            public short shortValue() {
                throw new IllegalArgumentException("invalid short");
            }
        }, IllegalArgumentException.class, "Custom Number whose shortValue throws IllegalArgumentException."));
    }

    private static Stream<Arguments> atomicAndBigNumberConversions() {
        return Stream.of(// AtomicInteger implements Number; its shortValue yields 2025.
        Arguments.of(new AtomicInteger(2025), Year.of((short) 2025), "AtomicInteger implements Number; its shortValue yields 2025."), // AtomicLong is a Number; conversion works as expected.
        Arguments.of(new AtomicLong(2026L), Year.of((short) 2026), "AtomicLong is a Number; conversion works as expected."), // BigInteger is a Number; shortValue returns 2027.
        Arguments.of(new BigInteger("2027"), Year.of((short) 2027), "BigInteger is a Number; shortValue returns 2027."), // BigDecimal with fractional part is truncated toward zero by shortValue.
        Arguments.of(new BigDecimal("2028.9"), Year.of((short) 2028), "BigDecimal with fractional part is truncated toward zero by shortValue."));
    }

    private static Stream<Arguments> specialFloatingPointValues() {
        return Stream.of(// Casting NaN to short yields 0, producing Year[0].
        Arguments.of(Double.NaN, Year.of((short) 0), "Casting NaN to short yields 0, producing Year[0]."), // Positive infinity casts to int MAX_VALUE then to short -1.
        Arguments.of(Double.POSITIVE_INFINITY, Year.of((short) -1), "Positive infinity casts to int MAX_VALUE then to short -1."), // Negative infinity casts to int MIN_VALUE then to short 0.
        Arguments.of(Double.NEGATIVE_INFINITY, Year.of((short) 0), "Negative infinity casts to int MIN_VALUE then to short 0."));
    }

    /**
     * Verify that a {@link Byte} value is correctly converted to {@link Year}.
     */
    @Test
    void toYear_fromByte_returnsCorrectYear() {
        // shortValue() = 42
        Byte source = 42;
        Year result = NumberConversions.toYear(source, null);
        assertEquals(Year.of((short) 42), result);
    }

    /**
     * Verify that an {@link Integer} value is correctly converted to {@link Year}.
     */
    @Test
    void toYear_fromInteger_returnsCorrectYear() {
        Integer source = 1999;
        Year result = NumberConversions.toYear(source, null);
        assertEquals(Year.of((short) 1999), result);
    }

    /**
     * Verify that a {@link Long} value is correctly converted to {@link Year}.
     */
    @Test
    void toYear_fromLong_returnsCorrectYear() {
        Long source = 2023L;
        Year result = NumberConversions.toYear(source, null);
        assertEquals(Year.of((short) 2023), result);
    }

    /**
     * Verify that a {@link Float} value is correctly converted to {@link Year}.
     */
    @Test
    void toYear_fromFloat_returnsCorrectYear() {
        // shortValue() truncates to 1985
        Float source = 1985.7f;
        Year result = NumberConversions.toYear(source, null);
        assertEquals(Year.of((short) 1985), result);
    }

    /**
     * Verify that a {@link Double} value is correctly converted to {@link Year}.
     */
    @Test
    void toYear_fromDouble_returnsCorrectYear() {
        Double source = 2000.99;
        Year result = NumberConversions.toYear(source, null);
        assertEquals(Year.of((short) 2000), result);
    }

    /**
     * Verify that a {@link BigDecimal} value is correctly converted to {@link Year}.
     */
    @Test
    void toYear_fromBigDecimal_returnsCorrectYear() {
        BigDecimal source = new BigDecimal("2015");
        Year result = NumberConversions.toYear(source, null);
        assertEquals(Year.of((short) 2015), result);
    }

    /**
     * Verify that a {@link BigInteger} value is correctly converted to {@link Year}.
     */
    @Test
    void toYear_fromBigInteger_returnsCorrectYear() {
        BigInteger source = new BigInteger("1990");
        Year result = NumberConversions.toYear(source, null);
        assertEquals(Year.of((short) 1990), result);
    }

    /**
     * Verify that passing a non‑Number object results in a {@link ClassCastException}.
     */
    @Test
    void toYear_fromNonNumber_throwsClassCastException() {
        Object source = "not a number";
        assertThrows(ClassCastException.class, () -> NumberConversions.toYear(source, null));
    }

    /**
     * Verify that a {@link Converter} instance can be supplied (even though it is ignored).
     */
    @Test
    void toYear_withConverterArgument_ignoresConverter() {
        Integer source = 2021;
        // Use a mock Converter; its behavior is irrelevant for this test.
        Converter dummyConverter = mock(Converter.class);
        Year result = NumberConversions.toYear(source, dummyConverter);
        assertEquals(Year.of((short) 2021), result);
    }

    /**
     * Parameterised test that covers all numeric conversions that are expected
     * to succeed and produce a {@link Year}.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validNumericConversions")
    void toYear_validNumericConversions(Object from, Year expectedYear, String description) {
        Year actual = NumberConversions.toYear(from, null);
        assertEquals(expectedYear, actual, description);
    }

    /**
     * Parameterised test that covers overflow / truncation behaviour.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("overflowAndTruncation")
    void toYear_overflowAndTruncation(Object from, Year expectedYear, String description) {
        Year actual = NumberConversions.toYear(from, null);
        assertEquals(expectedYear, actual, description);
    }

    /**
     * Parameterised test for inputs that should result in an exception.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionalInputs")
    void toYear_exceptionalInputs(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> NumberConversions.toYear(from, null), description);
    }

    /**
     * Parameterised test for atomic and big number types.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("atomicAndBigNumberConversions")
    void toYear_atomicAndBigNumbers(Object from, Year expectedYear, String description) {
        Year actual = NumberConversions.toYear(from, null);
        assertEquals(expectedYear, actual, description);
    }

    /**
     * Parameterised test for special floating‑point values.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("specialFloatingPointValues")
    void toYear_specialFloatingPoints(Object from, Year expectedYear, String description) {
        Year actual = NumberConversions.toYear(from, null);
        assertEquals(expectedYear, actual, description);
    }
}
