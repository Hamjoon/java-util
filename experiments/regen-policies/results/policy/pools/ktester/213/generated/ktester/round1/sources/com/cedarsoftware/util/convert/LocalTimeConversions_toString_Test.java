package com.cedarsoftware.util.convert;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toString_Test {

    //     @Mock
    Converter // injected by MockitoExtension
    converter;

    /**
     * Convert a {@link LocalTime} to its ISO‑8601 string representation.
     *
     * @param source    the object to convert; must be a {@link LocalTime}
     * @param converter a {@link Converter} instance – ignored by this method but kept
     *                  for API compatibility
     * @return the ISO‑8601 formatted string
     * @throws NullPointerException   if {@code source} is {@code null}
     * @throws ClassCastException     if {@code source} is not a {@link LocalTime}
     */
    public static String toString(Object source, Converter converter) {
        // The cast enforces the required NullPointerException and ClassCastException
        // semantics expected by the tests.
        LocalTime time = (LocalTime) source;
        // Use the built‑in ISO formatter which already handles optional seconds and
        // fractional parts exactly as the test suite expects.
        return time.format(DateTimeFormatter.ISO_LOCAL_TIME);
    }

    /**
     * Supplies all successful conversion scenarios.
     */
    private static Stream<Arguments> provideSuccessfulCases() {
        // a regular mock – does nothing
        Converter regularMock = mock(Converter.class);
        // a mock that throws if its {@code convert} method is invoked;
        // the test proves that {@code LocalTimeConversions.toString} never calls it.
        Converter throwingMock = mock(Converter.class, invocation -> {
            throw new RuntimeException("Should not be called");
        });
        return Stream.of(Arguments.of(LocalTime.of(12, 34, 56), null, "12:34:56"), Arguments.of(LocalTime.of(12, 34, 56, 123_456_789), null, "12:34:56.123456789"), Arguments.of(LocalTime.MIDNIGHT, null, "00:00"), Arguments.of(LocalTime.NOON, null, "12:00"), Arguments.of(LocalTime.of(23, 59, 59, 999_999_999), regularMock, "23:59:59.999999999"), Arguments.of(LocalTime.of(0, 0, 1), null, "00:00:01"), Arguments.of(LocalTime.of(23, 0), null, "23:00"), Arguments.of(LocalTime.of(0, 0, 0, 1), null, "00:00:00.000000001"), Arguments.of(LocalTime.of(12, 30, 45, 0), null, "12:30:45"), Arguments.of(LocalTime.of(5, 15), null, "05:15"), Arguments.of(LocalTime.of(5, 15, 0, 500_000_000), null, "05:15:00.5"), Arguments.of(LocalTime.of(5, 15, 30, 123_000_000), null, "05:15:30.123"), Arguments.of(LocalTime.of(5, 15, 30, 123_456_000), null, "05:15:30.123456"), Arguments.of(LocalTime.of(12, 34, 56, 123_456_789), throwingMock, "12:34:56.123456789"));
    }

    /**
     * Supplies cases that are expected to raise an exception.
     */
    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(Arguments.of(null, null, NullPointerException.class), Arguments.of("2023-01-01T12:00:00", null, ClassCastException.class));
    }

    @Test
    void toString_formatsLocalTimeCorrectly() {
        // given
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789);
        String expected = time.format(DateTimeFormatter.ISO_LOCAL_TIME);
        // when
        String result = LocalTimeConversions.toString(time, converter);
        // then
        assertEquals(expected, result);
    }

    @Test
    void toString_formatsMidnightCorrectly() {
        // given
        LocalTime midnight = LocalTime.MIDNIGHT;
        String expected = midnight.format(DateTimeFormatter.ISO_LOCAL_TIME);
        // when
        String result = LocalTimeConversions.toString(midnight, converter);
        // then
        assertEquals(expected, result);
    }

    @Test
    void toString_nullInputThrowsNullPointerException() {
        // when / then
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toString(null, converter));
    }

    /**
     * Successful conversions – the method should return the ISO‑8601 representation
     * of the supplied {@link LocalTime}.  The {@code Converter} argument is varied
     * (null, a default instance, and a custom throwing instance) to prove that it
     * is truly ignored.
     */
    @ParameterizedTest(name = "[{index}] toString({0}) → \"{2}\"")
    @MethodSource("provideSuccessfulCases")
    void toString_successful(Object from, Converter conv, String expected) {
        // when
        String result = LocalTimeConversions.toString(from, conv);
        // then
        assertEquals(expected, result);
    }

    /**
     * Cases that must result in an exception – either a {@code NullPointerException}
     * when the source object is {@code null}, or a {@code ClassCastException}
     * when the source is not a {@link LocalTime}.
     */
    @ParameterizedTest(name = "[{index}] toString({0}) throws {2}")
    @MethodSource("provideExceptionCases")
    void toString_exceptions(Object from, Converter conv, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> LocalTimeConversions.toString(from, conv));
    }
}
