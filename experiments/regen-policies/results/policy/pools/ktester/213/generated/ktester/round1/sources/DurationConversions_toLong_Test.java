package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DurationConversions_toLong_Test {

    @Mock
    private Converter // not used by the method but required by the signature
    mockConverter;

    /**
     * Supplies all test cases defined in the JSON document.
     *
     * @return a stream of arguments for the parameterised test
     */
    static Stream<Arguments> toLongArguments() {
        // Helper values
        long oneDayMillis = 24L * 60 * 60 * 1000;
        // fits exactly into Long.MAX_VALUE ms
        long maxDays = Long.MAX_VALUE / oneDayMillis;
        return Stream.of(// 0) Zero duration
        Arguments.of(Duration.ofMillis(0), 0L, null, "Zero duration should be converted to 0 milliseconds."), // 1) Positive duration (5 seconds)
        Arguments.of(Duration.ofSeconds(5), 5_000L, null, "Positive duration (5 seconds) should be converted to 5000 milliseconds."), // 2) Negative duration with nanosecond part
        Arguments.of(Duration.ofSeconds(-3, -500_000_000), -3_500L, null, "Negative duration with nanosecond part should be correctly converted to negative milliseconds."), // 3) Duration just under an extra millisecond (1 day + 999,999,999 ns)
        Arguments.of(Duration.ofDays(1).plusNanos(999_999_999), 86_400_000L, null, "Duration just under an extra millisecond should truncate the nanosecond fraction, yielding exactly one day in milliseconds."), // 4) Very large duration that still fits into Long.MAX_VALUE milliseconds
        Arguments.of(Duration.ofDays(maxDays), Long.MAX_VALUE, null, "Very large duration that fits within Long.MAX_VALUE milliseconds should be returned unchanged."), // 5) Null 'from' argument – should throw NPE
        Arguments.of(null, null, NullPointerException.class, "Passing a null 'from' argument should cause a NullPointerException when casting to Duration."), // 6) Incompatible type – should throw ClassCastException
        Arguments.of("not a duration", null, ClassCastException.class, "Providing an object of an incompatible type should result in a ClassCastException."), // 7) Valid duration with a non‑null converter (converter is ignored)
        Arguments.of(Duration.ofHours(2), 7_200_000L, null, "The 'converter' argument is ignored; a valid Duration should still be converted correctly."), // 8) Duration whose milliseconds overflow Long.MAX_VALUE – should throw ArithmeticException
        Arguments.of(Duration.ofSeconds(Long.MAX_VALUE / 1000 + 1), null, ArithmeticException.class, "A Duration whose total milliseconds exceed Long.MAX_VALUE should trigger an ArithmeticException due to overflow when calling toMillis()."));
    }

    @Test
    void toLong_convertsDurationToMillis() {
        // given
        Duration duration = Duration.ofMinutes(1).plusSeconds(2).plusMillis(500);
        long expectedMillis = duration.toMillis();
        // when
        long actualMillis = DurationConversions.toLong(duration, mockConverter);
        // then
        assertEquals(expectedMillis, actualMillis, "Duration should be converted to its total milliseconds");
    }

    @Test
    void toLong_zeroDurationReturnsZero() {
        // given
        Duration zero = Duration.ZERO;
        long expected = 0L;
        // when
        long actual = DurationConversions.toLong(zero, mockConverter);
        // then
        assertEquals(expected, actual, "Zero duration must yield 0 milliseconds");
    }

    @Test
    void toLong_negativeDurationIsHandledCorrectly() {
        // given
        Duration negative = Duration.ofSeconds(-10).minusMillis(250);
        long expected = negative.toMillis();
        // when
        long actual = DurationConversions.toLong(negative, mockConverter);
        // then
        assertEquals(expected, actual, "Negative durations should be converted to their (negative) millisecond value");
    }

    @Test
    void toLong_nonDurationThrowsClassCastException() {
        // given
        Object notADuration = "I am not a Duration";
        // when / then
        assertThrows(ClassCastException.class, () -> DurationConversions.toLong(notADuration, mockConverter), "Passing a non‑Duration object must result in ClassCastException");
    }

    /**
     * Parameterised test that iterates over every JSON test case.
     *
     * @param from               the object passed as the {@code from} argument
     * @param expectedValue      the expected long result (null when an exception is expected)
     * @param expectedException  the expected exception class (null when a value is expected)
     * @param description        human‑readable description used as the test name
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("toLongArguments")
    void toLong_parameterised(Object from, Long expectedValue, Class<? extends Throwable> expectedException, String description) {
        if (expectedException != null) {
            // An exception is the expected outcome
            assertThrows(expectedException, () -> DurationConversions.toLong(from, mockConverter), description);
        } else {
            // Normal conversion – verify the returned milliseconds
            long actual = DurationConversions.toLong(from, mockConverter);
            assertEquals(expectedValue.longValue(), actual, description);
        }
    }
}
