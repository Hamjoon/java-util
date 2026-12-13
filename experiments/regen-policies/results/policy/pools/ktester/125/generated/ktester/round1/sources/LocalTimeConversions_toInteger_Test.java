package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toInteger_Test {

    /**
     * A mocked {@link Converter}. The conversion logic inside {@code toInteger} does not use it,
     *  but the method signature requires it.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> provideSuccessfulConversions() {
        // NOTE: the Converter argument is ignored by the implementation.
        // for the one test that supplies a real instance
        // Use an anonymous subclass of the abstract ConverterOptions to allow instantiation.
        Converter realConverter = new Converter(new ConverterOptions() {
        });
        return Stream.of(// Midnight – 0 ms
        Arguments.of(LocalTime.of(0, 0, 0, 0), null, 0), // Typical time 12:34:56.789 – exact millisecond count
        Arguments.of(LocalTime.of(12, 34, 56, 789_000_000), null, 45_296_789), // Last millisecond of the day 23:59:59.999
        Arguments.of(LocalTime.of(23, 59, 59, 999_000_000), null, 86_399_999), // Sub‑millisecond nanoseconds are truncated (1:02:03.000456789)
        Arguments.of(LocalTime.of(1, 2, 3, 456_789), null, 3_723_000), // Nanoseconds beyond the millisecond are ignored (same as above)
        Arguments.of(LocalTime.of(12, 34, 56, 789_123_456), null, 45_296_789), // Maximum nanosecond value of the day – still the last whole ms
        Arguments.of(LocalTime.of(23, 59, 59, 999_999_999), null, 86_399_999), // Nanoseconds less than one millisecond – result is 0
        Arguments.of(LocalTime.of(0, 0, 0, 999_999), null, 0), // Non‑null Converter instance is supplied but ignored
        Arguments.of(LocalTime.of(8, 15, 30, 250_000_000), realConverter, 29_730_000));
    }

    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(// Null source – the cast to LocalTime triggers NPE when dereferenced
        Arguments.of(null, null, NullPointerException.class), // Incompatible type – casting a String to LocalTime triggers ClassCastException
        Arguments.of("not-a-localtime", null, ClassCastException.class));
    }

    @Test
    void toInteger_zeroTime_returnsZero() {
        // given
        LocalTime lt = LocalTime.of(0, 0, 0, 0);
        // when
        int result = LocalTimeConversions.toInteger(lt, mockConverter);
        // then
        assertEquals(0, result, "Midnight should convert to 0 milliseconds");
    }

    @Test
    void toInteger_nonZeroTime_returnsCorrectMilliseconds() {
        // given
        // 01:02:03.456789012  =>  (1h*3600 + 2m*60 + 3s) = 3723 seconds
        // total nanoseconds = 3723_000_000_000 + 456_789_012 = 3_723_456_789_012
        // milliseconds = 3_723_456 (since integer division truncates)
        LocalTime lt = LocalTime.of(1, 2, 3, 456_789_012);
        // when
        int result = LocalTimeConversions.toInteger(lt, mockConverter);
        // then
        int expectedMillis = (int) (lt.toNanoOfDay() / 1_000_000L);
        assertEquals(expectedMillis, result, "Conversion should yield the number of whole milliseconds since start of day");
    }

    @Test
    void toInteger_nullSource_throwsNullPointerException() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toInteger(nullObj, mockConverter), "Passing null should result in NPE because the method casts to LocalTime");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideSuccessfulConversions")
    void toInteger_returnsExpectedMilliseconds(Object from, Converter converter, int expected) {
        // when
        int result = LocalTimeConversions.toInteger(from, converter);
        // then
        assertEquals(expected, result, () -> "Conversion of " + from + " should yield " + expected + " ms");
    }

    @ParameterizedTest(name = "[{index}] expects {2}")
    @MethodSource("provideExceptionCases")
    void toInteger_throwsExpectedException(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> LocalTimeConversions.toInteger(from, converter), () -> "Calling toInteger with " + from + " should throw " + expectedException.getSimpleName());
    }
}
