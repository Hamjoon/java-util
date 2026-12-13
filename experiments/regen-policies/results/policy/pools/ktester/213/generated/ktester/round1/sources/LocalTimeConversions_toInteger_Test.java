package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalTime;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toInteger_Test {

    /**
     * Shared Converter instance – the implementation does not depend on its state.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
        // Using a default‑constructed ConverterOptions provides the standard behaviour.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources to release.
        converter = null;
    }

    /**
     * Provides valid conversion scenarios.
     * Each argument consists of:
     *   - the LocalTime instance to convert,
     *   - the expected integer result,
     *   - a description for readability.
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(Arguments.of(LocalTime.of(0, 0, 0, 0), 0, "Midnight should convert to 0 milliseconds."), Arguments.of(LocalTime.of(0, 0, 0, 1_000_000), 1, "One millisecond after midnight (1,000,000 ns) should convert to 1."), Arguments.of(LocalTime.of(12, 34, 56, 789_000_000), 45_296_789, "Typical time 12:34:56.789 should convert to 45,296,789 milliseconds."), Arguments.of(LocalTime.of(23, 59, 59, 999_000_000), 86_399_999, "Last millisecond of the day should convert to 86,399,999 milliseconds."));
    }

    /**
     * Provides invalid input scenarios where an exception is expected.
     * Each argument consists of:
     *   - the object to pass as the 'from' parameter,
     *   - the Converter instance to use (null in these cases to reflect the JSON spec),
     *   - the expected exception class,
     *   - a description.
     */
    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(Arguments.of(null, null, NullPointerException.class, "Passing null as 'from' should throw NullPointerException."), Arguments.of("not a LocalTime", null, ClassCastException.class, "Passing a String instead of a LocalTime should cause ClassCastException."), Arguments.of(java.time.LocalDate.now(), null, ClassCastException.class, "Passing a LocalDate should cause ClassCastException when casting to LocalTime."));
    }

    @Test
    void toInteger_midnight_isZero() {
        // given
        LocalTime midnight = LocalTime.MIDNIGHT;
        // when
        int result = LocalTimeConversions.toInteger(midnight, converter);
        // then
        assertEquals(0, result, "Midnight should convert to 0 milliseconds");
    }

    @Test
    void toInteger_someTime_correctMilliseconds() {
        // given
        // 13:45:30.123456789  -> 13h 45m 30s 123ms (nanoseconds part beyond ms is truncated)
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789);
        // when
        int result = LocalTimeConversions.toInteger(time, converter);
        // then
        // Expected milliseconds: ((13*3600)+(45*60)+30) * 1000 + 123 = 49_530_123
        int expected = ((13 * 3600) + (45 * 60) + 30) * 1000 + 123;
        assertEquals(expected, result);
    }

    @Test
    void toInteger_maxTime_isOneDayMinusOneMillisecond() {
        // given
        // 23:59:59.999999999
        LocalTime max = LocalTime.MAX;
        // when
        int result = LocalTimeConversions.toInteger(max, converter);
        // then
        // 24h = 86_400_000 ms, so max should be 86_400_000 - 1 = 86_399_999 ms
        assertEquals(86_399_999, result);
    }

    @Test
    void toInteger_nullSource_throwsNullPointerException() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toInteger(nullObj, converter));
    }

    @Test
    void toInteger_wrongType_throwsClassCastException() {
        // given
        Object notALocalTime = "10:15:30";
        // when / then
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toInteger(notALocalTime, converter));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionProvider")
    void toInteger_validConversions(LocalTime from, int expected, String description) {
        int actual = LocalTimeConversions.toInteger(from, converter);
        assertEquals(expected, actual, () -> "Conversion mismatch: " + description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("invalidInputProvider")
    void toInteger_invalidInputs(Object from, Converter conv, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> LocalTimeConversions.toInteger(from, conv), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }
}