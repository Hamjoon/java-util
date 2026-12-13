package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Year;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toYear_Test {

    @Mock
    Converter // Not used by the method but required by signature
    converter;

    /**
     * Simple user‑defined {@link Number} that returns a fixed value from {@code shortValue()}.
     */
    private static final class CustomNumber extends Number {

        private final int value;

        CustomNumber(int value) {
            this.value = value;
        }

        @Override
        public int intValue() {
            return value;
        }

        @Override
        public long longValue() {
            return value;
        }

        @Override
        public float floatValue() {
            return value;
        }

        @Override
        public double doubleValue() {
            return value;
        }

        @Override
        public short shortValue() {
            return (short) value;
        }

        @Override
        public byte byteValue() {
            return (byte) value;
        }
    }

    /**
     * {@link Number} whose {@code shortValue()} throws an {@link IllegalArgumentException}.
     */
    private static final class ThrowingNumber extends Number {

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
        public short shortValue() {
            throw new IllegalArgumentException("shortValue() not supported");
        }

        @Override
        public byte byteValue() {
            return 0;
        }
    }

    private static Stream<Arguments> validNumberInputsProvider() {
        return Stream.of(Arguments.of((short) 2020, Year.of(2020), "Converts a Short (autoboxed from primitive short) to a Year instance."), Arguments.of(Integer.valueOf(1999), Year.of(1999), "Converts an Integer to a Year; shortValue() yields the same numeric value."), Arguments.of(Long.valueOf(3000L), Year.of(3000), "Converts a Long to a Year; shortValue() truncates correctly for values within short range."), Arguments.of(new BigDecimal("1234"), Year.of(1234), "Converts a BigDecimal (represented as string \"1234\" for JSON) to a Year."), Arguments.of(new AtomicInteger(2021), Year.of(2021), "Converts an AtomicInteger (which extends Number) to a Year."), Arguments.of(new CustomNumber(2022), Year.of(2022), "Converts a user‑defined Number subclass that returns 2022 from shortValue()."), Arguments.of(Short.MIN_VALUE, Year.of(Short.MIN_VALUE), "Converts Short.MIN_VALUE, the lowest short value, to a Year."), Arguments.of(Short.MAX_VALUE, Year.of(Short.MAX_VALUE), "Converts Short.MAX_VALUE, the highest short value, to a Year."));
    }

    private static Stream<Arguments> floatingPointInputsProvider() {
        return Stream.of(Arguments.of(Double.valueOf(2020.75), Year.of(2020), "Double with fractional part; shortValue() truncates toward zero, yielding 2020."), Arguments.of(Float.valueOf(-1999.3f), Year.of(-1999), "Float with negative fractional part; shortValue() truncates toward zero, yielding -1999."), Arguments.of(new BigDecimal("12345.67"), Year.of(12345), "BigDecimal (provided as string) with decimal part; shortValue() returns 12345."));
    }

    private static Stream<Arguments> overflowInputsProvider() {
        return Stream.of(Arguments.of(Integer.valueOf(40_000), Year.of((short) 40_000), "Integer value exceeding Short.MAX_VALUE; shortValue() wraps to -25536."), Arguments.of(Integer.valueOf(-40_000), Year.of((short) -40_000), "Integer value below Short.MIN_VALUE; shortValue() wraps to 25536."), Arguments.of(new BigInteger("40000"), Year.of((short) 40_000), "BigInteger larger than short range; shortValue() wraps to -25536."), Arguments.of(Long.valueOf(50_000L), Year.of((short) 50_000L), "Long value causing overflow; shortValue() yields -15536."), Arguments.of(new AtomicLong(50_000L), Year.of((short) 50_000L), "AtomicLong with overflow; shortValue() produces -15536."));
    }

    private static Stream<Arguments> zeroAndMinimalInputsProvider() {
        return Stream.of(Arguments.of(Byte.valueOf((byte) 0), Year.of(0), "Byte zero converts to Year[0]."), Arguments.of(Short.valueOf((short) 0), Year.of(0), "Short zero converts to Year[0]."));
    }

    private static Stream<Arguments> exceptionInputsProvider() {
        return Stream.of(Arguments.of(null, NullPointerException.class, "Passing a null 'from' argument should result in a NullPointerException when casting to Number."), Arguments.of("2020", ClassCastException.class, "Passing a non‑Number object (String) should cause a ClassCastException during the cast."), Arguments.of(new ThrowingNumber(), IllegalArgumentException.class, "A Number implementation whose shortValue() method throws IllegalArgumentException; the exception should propagate out of toYear."));
    }

    @Test
    void toYear_withInteger_returnsCorrectYear() {
        Integer input = 2023;
        Year result = NumberConversions.toYear(input, converter);
        assertEquals(Year.of(2023), result);
    }

    @Test
    void toYear_withShort_negativeYear() {
        Short input = -5;
        Year result = NumberConversions.toYear(input, converter);
        assertEquals(Year.of(-5), result);
    }

    @Test
    void toYear_withDouble_truncatesDecimalPart() {
        Double input = 2023.9;
        Year result = NumberConversions.toYear(input, converter);
        // shortValue() truncates toward zero
        assertEquals(Year.of(2023), result);
    }

    @Test
    void toYear_withValueExceedingShortRange_wrapsAccordingToShortCast() {
        // exceeds Short.MAX_VALUE (32767)
        Integer input = 40_000;
        // (short)40000 == -25536
        Year expected = Year.of((short) 40_000);
        Year result = NumberConversions.toYear(input, converter);
        assertEquals(expected, result);
    }

    @Test
    void toYear_withNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toYear(null, converter));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validNumberInputsProvider")
    void toYear_validNumberInputs(Object from, Year expected, String description) {
        Year result = NumberConversions.toYear(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("floatingPointInputsProvider")
    void toYear_floatingPointInputs(Object from, Year expected, String description) {
        Year result = NumberConversions.toYear(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("overflowInputsProvider")
    void toYear_overflowInputs(Object from, Year expected, String description) {
        Year result = NumberConversions.toYear(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("zeroAndMinimalInputsProvider")
    void toYear_zeroAndMinimalInputs(Object from, Year expected, String description) {
        Year result = NumberConversions.toYear(from, converter);
        assertEquals(expected, result, description);
    }

    @Test
    void toYear_withNonNullConverter_ignoresConverter() {
        // The mock 'converter' is non‑null; the method does not use it.
        Integer input = 2022;
        Year result = NumberConversions.toYear(input, converter);
        assertEquals(Year.of(2022), result, "Method should ignore the Converter argument; conversion proceeds correctly.");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionInputsProvider")
    void toYear_invalidInputs_throwsExpectedException(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> NumberConversions.toYear(from, converter), description);
    }
}
