package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.LocalDate;
import java.util.Date;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toBigDecimal_Test {

    @Mock
    private Converter // not used by the method but fulfills the signature
    mockConverter;

    /**
     * Simple holder for a single valid conversion test case.
     */
    private static final class BigTimeTestCase {

        final LocalTime time;

        final BigDecimal expected;

        final String description;

        BigTimeTestCase(LocalTime time, BigDecimal expected, String description) {
            // Ensure the expected BigDecimal has a scale of 9 as required by the method contract
            this.time = time;
            this.expected = expected.setScale(9);
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Group: Valid LocalTime conversions
        Arguments.of(new BigTimeTestCase(LocalTime.MIDNIGHT, new BigDecimal("0.000000000"), "Convert LocalTime.MIDNIGHT (00:00:00) to BigDecimal; expect 0 seconds with 9 decimal places.")), Arguments.of(new BigTimeTestCase(LocalTime.NOON, new BigDecimal("43200.000000000"), "Convert LocalTime.NOON (12:00:00) to BigDecimal; expect 43200 seconds with 9 decimal places.")), Arguments.of(new BigTimeTestCase(LocalTime.of(12, 34, 56, 123_456_789), new BigDecimal("45296.123456789"), "Convert a LocalTime with nanosecond precision (12:34:56.123456789) to BigDecimal.")), Arguments.of(new BigTimeTestCase(LocalTime.of(23, 59, 59, 999_999_999), new BigDecimal("86399.999999999"), "Convert the last possible nanosecond of the day to BigDecimal.")), // Group: Edge nanosecond values
        Arguments.of(new BigTimeTestCase(LocalTime.of(0, 0, 0, 1), new BigDecimal("0.000000001"), "Convert the smallest possible non‑zero nanosecond (00:00:00.000000001) to BigDecimal.")), Arguments.of(new BigTimeTestCase(LocalTime.of(0, 0, 0, 500_000_000), new BigDecimal("0.500000000"), "Convert half‑second nanosecond value (00:00:00.500000000) to BigDecimal.")), Arguments.of(new BigTimeTestCase(LocalTime.of(0, 0, 1, 0), new BigDecimal("1.000000000"), "Convert exactly one second (00:00:01) to BigDecimal.")), Arguments.of(new BigTimeTestCase(LocalTime.of(23, 59, 58, 123_456_789), new BigDecimal("86398.123456789"), "Convert a time just two seconds before midnight with nanoseconds.")));
    }

    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(Arguments.of(null, NullPointerException.class, "Pass null as the 'from' argument; expect NullPointerException."), Arguments.of("not a time", ClassCastException.class, "Pass a String object; casting to LocalTime fails, causing ClassCastException."), Arguments.of(LocalDate.now(), ClassCastException.class, "Pass a LocalDate instance; cannot be cast to LocalTime, resulting in ClassCastException."), Arguments.of(new Date(), ClassCastException.class, "Pass a java.util.Date object; casting to LocalTime throws a ClassCastException."));
    }

    @Test
    void toBigDecimal_middayTime_returnsCorrectDecimal() {
        // given
        LocalTime time = LocalTime.of(12, 34, 56, 789_123_456);
        // expected value: 45296.789123456 (seconds with 9‑digit fraction)
        BigDecimal expected = new BigDecimal("45296.789123456");
        // when
        BigDecimal actual = LocalTimeConversions.toBigDecimal(time, mockConverter);
        // then
        assertEquals(expected, actual, "The conversion to BigDecimal did not match the expected value.");
    }

    @Test
    void toBigDecimal_midnight_returnsZeroWithScaleNine() {
        // given
        LocalTime midnight = LocalTime.MIDNIGHT;
        // 0.000000000
        BigDecimal expected = BigDecimal.ZERO.setScale(9);
        // when
        BigDecimal actual = LocalTimeConversions.toBigDecimal(midnight, mockConverter);
        // then
        assertEquals(expected, actual, "Midnight should convert to a zero BigDecimal with scale 9.");
    }

    @Test
    void toBigDecimal_invalidInput_throwsClassCastException() {
        // given
        Object notATime = "not a LocalTime";
        // when / then
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toBigDecimal(notATime, mockConverter), "Passing a non‑LocalTime object should result in a ClassCastException.");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validConversionProvider")
    void toBigDecimal_validLocalTime_returnsExpected(BigTimeTestCase testCase) {
        // given
        LocalTime time = testCase.time;
        // when
        BigDecimal actual = LocalTimeConversions.toBigDecimal(time, mockConverter);
        // then
        assertEquals(testCase.expected, actual, () -> "Conversion of " + time + " did not match expected value.");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("exceptionProvider")
    void toBigDecimal_invalidInput_throwsExpectedException(Object input, Class<? extends Throwable> expectedException, String description) {
        // when / then
        assertThrows(expectedException, () -> LocalTimeConversions.toBigDecimal(input, mockConverter), description);
    }
}