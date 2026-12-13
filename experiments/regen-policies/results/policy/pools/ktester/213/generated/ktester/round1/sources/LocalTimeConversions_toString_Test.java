package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toString_Test {

    /**
     * The Converter instance is not used by the method under test, but it must be supplied.
     */
    @Mock
    Converter // injected by MockitoExtension
    converter;

    /**
     * Supplies all successful conversion scenarios.
     */
    private static Stream<Arguments> provideSuccessfulCases() {
        // a regular mock – does nothing
        Converter regularMock = Mockito.mock(Converter.class);
        // a mock that throws if its {@code convert} method is invoked;
        // the test proves that {@code LocalTimeConversions.toString} never calls it.
        Converter throwingMock = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Should not be called");
        });
        return Stream.of(// basic functionality
        Arguments.of(LocalTime.of(12, 34, 56), null, "12:34:56"), Arguments.of(LocalTime.of(12, 34, 56, 123_456_789), null, "12:34:56.123456789"), Arguments.of(LocalTime.MIDNIGHT, null, "00:00"), Arguments.of(LocalTime.NOON, null, "12:00"), // non‑null Converter supplied (regular mock)
        Arguments.of(LocalTime.of(23, 59, 59, 999_999_999), regularMock, "23:59:59.999999999"), // additional formatting scenarios
        Arguments.of(LocalTime.of(0, 0, 1), null, "00:00:01"), Arguments.of(LocalTime.of(23, 0), null, "23:00"), Arguments.of(LocalTime.of(0, 0, 0, 1), null, "00:00:00.000000001"), Arguments.of(LocalTime.of(12, 30, 45, 0), null, "12:30:45"), Arguments.of(LocalTime.of(5, 15), null, "05:15"), Arguments.of(LocalTime.of(5, 15, 0, 500_000_000), null, "05:15:00.5"), Arguments.of(LocalTime.of(5, 15, 30, 123_000_000), null, "05:15:30.123"), Arguments.of(LocalTime.of(5, 15, 30, 123_456_000), null, "05:15:30.123456"), // custom throwing Converter – must still succeed
        Arguments.of(LocalTime.of(12, 34, 56, 123_456_789), throwingMock, "12:34:56.123456789"));
    }

    /**
     * Supplies cases that are expected to raise an exception.
     */
    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(// null source -> NullPointerException (cast on null)
        Arguments.of(null, null, NullPointerException.class), // wrong type -> ClassCastException when casting to LocalTime
        Arguments.of("2023-01-01T12:00:00", null, ClassCastException.class));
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
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toString(nullObj, converter));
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
