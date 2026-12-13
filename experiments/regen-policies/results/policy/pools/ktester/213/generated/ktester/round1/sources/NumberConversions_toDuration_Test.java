package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toDuration_Test {

    /**
     * A real {@link Converter} instance – the method under test does not use it, but a non‑null value is required.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Converter requires a ConverterOptions instance; use an anonymous subclass of the abstract class.
        converter = new Converter(new ConverterOptions() {
        });
    }

    static Stream<Arguments> wholeNumberSuccessProvider() {
        return Stream.of(Arguments.of(0L, "PT0S", "Zero Long interpreted as 0 milliseconds"), Arguments.of(12345, "PT12.345S", "Positive Integer interpreted as 12.345 seconds (12345 ms)"), Arguments.of(-9876L, "PT-9.876S", "Negative Long interpreted as -9.876 seconds (-9876 ms)"), Arguments.of(BigInteger.valueOf(5000), "PT5S", "BigInteger of 5000 interpreted as 5 seconds (5000 ms)"), Arguments.of(new AtomicLong(2500L), "PT2.5S", "AtomicLong with value 2500 interpreted as 2.5 seconds (2500 ms)"), Arguments.of(new AtomicInteger(750), "PT0.75S", "AtomicInteger with value 750 interpreted as 0.75 seconds (750 ms)"));
    }

    static Stream<Arguments> bigDecimalSuccessProvider() {
        return Stream.of(Arguments.of(new BigDecimal("2"), "PT2S", "BigDecimal representing whole seconds yields PT2S"), Arguments.of(new BigDecimal("3.141592653"), "PT3.141592653S", "BigDecimal with fractional part correctly converted to nanos (truncated to nanosecond precision)"), Arguments.of(new BigDecimal("-0.75"), "PT-0.75S", "Negative BigDecimal fractional seconds yields negative duration"), Arguments.of(new BigDecimal("0.000000001"), "PT0.000000001S", "BigDecimal representing exactly one nanosecond"), Arguments.of(new BigDecimal("123456789.987654321"), "PT123456789.987654321S", "Large BigDecimal with many fractional digits, verifying correct nanos truncation"));
    }

    static Stream<Arguments> floatingPointSuccessProvider() {
        return Stream.of(Arguments.of(1.5d, "PT1.5S", "Double 1.5 converted via BigDecimal.valueOf(double) to PT1.5S"), Arguments.of(-2.75d, "PT-2.75S", "Negative double with fractional part yields negative duration"), Arguments.of(1e-09d, "PT0.000000001S", "Double representing one nanosecond (precision limited by double) converted to duration"), Arguments.of(3.141592653589793d, "PT3.141592653S", "Double with many fractional digits; conversion truncates to nanosecond precision"), Arguments.of(1000000000.0d, "PT1000000000S", "Large double representing one billion seconds"), Arguments.of(2e-09d, "PT0.000000002S", "Double smaller than a nanosecond rounds to zero nanoseconds (result is 0 seconds + 2 ns after truncation)"), Arguments.of(1.2e-10d, "PT0S", "Double far below nanosecond precision yields zero duration"));
    }

    static Stream<Arguments> floatingPointExceptionProvider() {
        return Stream.of(Arguments.of(Double.NaN, NumberFormatException.class, "NaN double causes BigDecimal.valueOf to throw NumberFormatException"), Arguments.of(Double.POSITIVE_INFINITY, NumberFormatException.class, "Infinite double causes NumberFormatException"));
    }

    static Stream<Arguments> fallbackSuccessProvider() {
        return Stream.of(Arguments.of((short) 7, "PT7S", "Byte (or short) value falls back to seconds conversion"), Arguments.of((short) -3, "PT-3S", "Negative short value falls back to seconds"), Arguments.of(Short.valueOf((short) 4), "PT4S", "Explicit Short instance uses fallback path"), Arguments.of(Byte.valueOf((byte) 9), "PT9S", "Explicit Byte instance uses fallback path"));
    }

    static Stream<Arguments> fallbackExceptionProvider() {
        return Stream.of(Arguments.of(new AtomicBoolean(true), ClassCastException.class, "Non‑Number type causes ClassCastException at the initial cast"));
    }

    static Stream<Arguments> invalidInputProvider() {
        return Stream.of(Arguments.of(null, NullPointerException.class, "Null input leads to NullPointerException when casting to Number"), Arguments.of("not a number", ClassCastException.class, "String that is not a Number causes ClassCastException"));
    }

    static Stream<Arguments> fallbackNumberFormatExceptionProvider() {
        Number notNumeric = new Number() {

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
            public String toString() {
                return "not-a-number";
            }
        };
        Number partiallyNumeric = new Number() {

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
            public String toString() {
                return "123abc";
            }
        };
        return Stream.of(Arguments.of(notNumeric, NumberFormatException.class, "Custom Number subclass falls back to string parsing; toString returns non‑numeric text causing NumberFormatException"), Arguments.of(partiallyNumeric, NumberFormatException.class, "Custom Number subclass with partially numeric toString; parsing fails and throws NumberFormatException"));
    }

    @Test
    void toDuration_fromLong_isMillis() {
        Long value = 1_234L;
        Duration expected = Duration.ofMillis(value);
        Duration actual = NumberConversions.toDuration(value, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toDuration_fromInteger_isMillis() {
        Integer value = 567;
        Duration expected = Duration.ofMillis(value);
        Duration actual = NumberConversions.toDuration(value, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toDuration_fromBigInteger_isMillis() {
        BigInteger value = new BigInteger("9876543210");
        Duration expected = Duration.ofMillis(value.longValue());
        Duration actual = NumberConversions.toDuration(value, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toDuration_fromAtomicLong_isMillis() {
        AtomicLong value = new AtomicLong(321);
        Duration expected = Duration.ofMillis(value.longValue());
        Duration actual = NumberConversions.toDuration(value, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toDuration_fromAtomicInteger_isMillis() {
        AtomicInteger value = new AtomicInteger(654);
        Duration expected = Duration.ofMillis(value.longValue());
        Duration actual = NumberConversions.toDuration(value, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toDuration_fromBigDecimal_secondsAndNanos() {
        // 2 seconds + 0.5 second
        BigDecimal value = new BigDecimal("2.5");
        long wholeSecs = 2L;
        long nanos = 500_000_000L;
        Duration expected = Duration.ofSeconds(wholeSecs, nanos);
        Duration actual = NumberConversions.toDuration(value, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toDuration_fromBigDecimal_negativeFraction() {
        // -1 second - 750ms
        BigDecimal value = new BigDecimal("-1.75");
        long wholeSecs = -1L;
        // Duration.ofSeconds handles negative nanos correctly
        long nanos = -750_000_000L;
        Duration expected = Duration.ofSeconds(wholeSecs, nanos);
        Duration actual = NumberConversions.toDuration(value, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toDuration_fromDouble_secondsAndNanos() {
        // 3 seconds + 750ms
        Double value = 3.75;
        long wholeSecs = 3L;
        long nanos = 750_000_000L;
        Duration expected = Duration.ofSeconds(wholeSecs, nanos);
        Duration actual = NumberConversions.toDuration(value, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toDuration_fromFloat_secondsAndNanos() {
        // 1 second + 200ms
        Float value = 1.2f;
        long wholeSecs = 1L;
        long nanos = 200_000_000L;
        Duration expected = Duration.ofSeconds(wholeSecs, nanos);
        Duration actual = NumberConversions.toDuration(value, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toDuration_fromShort_fallbackStringParsing() {
        Short value = 5;
        // Fallback treats the string "5" as seconds.
        Duration expected = Duration.ofSeconds(5);
        Duration actual = NumberConversions.toDuration(value, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toDuration_fromByte_fallbackStringParsing() {
        Byte value = 9;
        Duration expected = Duration.ofSeconds(9);
        Duration actual = NumberConversions.toDuration(value, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toDuration_fromCustomNumber_fallbackStringParsing() {
        Number value = new Number() {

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
            public String toString() {
                return "12.34";
            }
        };
        // "12.34" → 12 seconds + 340_000_000 nanos
        Duration expected = Duration.ofSeconds(12, 340_000_000L);
        Duration actual = NumberConversions.toDuration(value, converter);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("wholeNumberSuccessProvider")
    void wholeNumberTypes_success(Object from, String expectedIso, String description) {
        Duration expected = Duration.parse(expectedIso);
        Duration actual = NumberConversions.toDuration(from, converter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("bigDecimalSuccessProvider")
    void bigDecimalConversions_success(BigDecimal from, String expectedIso, String description) {
        Duration expected = Duration.parse(expectedIso);
        Duration actual = NumberConversions.toDuration(from, converter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("floatingPointSuccessProvider")
    void floatingPointConversions_success(Number from, String expectedIso, String description) {
        Duration expected = Duration.parse(expectedIso);
        Duration actual = NumberConversions.toDuration(from, converter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("floatingPointExceptionProvider")
    void floatingPointConversions_exceptions(Number from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> NumberConversions.toDuration(from, converter), description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("fallbackSuccessProvider")
    void fallbackNumberConversions_success(Number from, String expectedIso, String description) {
        Duration expected = Duration.parse(expectedIso);
        Duration actual = NumberConversions.toDuration(from, converter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("fallbackExceptionProvider")
    void fallbackNumberConversions_exceptions(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> NumberConversions.toDuration(from, converter), description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("invalidInputProvider")
    void invalidInputs_exceptions(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> NumberConversions.toDuration(from, converter), description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("fallbackNumberFormatExceptionProvider")
    void fallbackNumberFormatException_exceptions(Number from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> NumberConversions.toDuration(from, converter), description);
    }
}
