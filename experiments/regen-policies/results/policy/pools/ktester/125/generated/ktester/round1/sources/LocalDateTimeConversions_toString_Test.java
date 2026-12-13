package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toString_Test {

    /**
     * A mock {@link Converter} – the implementation does not use it, but we provide one
     *  to satisfy the method signature.
     */
    @Mock
    Converter mockConverter;

    /**
     * Provides normal, fractional‑second and boundary {@link LocalDateTime} values.
     * The {@code Converter} argument is {@code null} for all cases except the
     * explicit “non‑null converter ignored” case, where a mock is supplied.
     */
    private static Stream<Arguments> validLocalDateTimeProvider() {
        return Stream.of(// Valid LocalDateTime conversion – no fractional seconds
        Arguments.of(LocalDateTime.of(2023, 5, 15, 10, 30, 45), null, "2023-05-15T10:30:45"), // Valid LocalDateTime conversion – with nanoseconds
        Arguments.of(LocalDateTime.of(2023, 5, 15, 10, 30, 45, 123_456_789), null, "2023-05-15T10:30:45.123456789"), // Boundary – minimum value
        Arguments.of(LocalDateTime.MIN, null, "-999999999-01-01T00:00"), // Boundary – maximum value
        Arguments.of(LocalDateTime.MAX, null, "+999999999-12-31T23:59:59.999999999"), // Non‑null converter ignored (using the mock created by Mockito)
        Arguments.of(LocalDateTime.of(2022, 12, 31, 23, 59, 59), // The mock will be injected later; placeholder null is replaced in test
        null, "2022-12-31T23:59:59"));
    }

    @Test
    void toString_formatsLocalDateTimeCorrectly() {
        // GIVEN
        LocalDateTime dateTime = LocalDateTime.of(2023, 5, 17, 14, 30, 45, 123_000_000);
        String expected = dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        // WHEN
        String actual = LocalDateTimeConversions.toString(dateTime, mockConverter);
        // THEN
        assertEquals(expected, actual, "The formatted string should match ISO_LOCAL_DATE_TIME representation");
    }

    @Test
    void toString_nullInput_throwsNullPointerException() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toString(nullObj, mockConverter), "Passing null should result in NullPointerException because of the cast");
    }

    @Test
    void toString_wrongType_throwsClassCastException() {
        // GIVEN
        Object notALocalDateTime = "2023-05-17T14:30:45";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateTimeConversions.toString(notALocalDateTime, mockConverter), "Passing an object that is not a LocalDateTime should cause ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {0} → \"{2}\"")
    @MethodSource("validLocalDateTimeProvider")
    void toString_formatsValidLocalDateTimes(LocalDateTime from, Converter converter, String expected) {
        // If the provider supplied a null converter for the "non‑null converter ignored" case,
        // replace it with the mock so that the test still verifies the method works with a
        // non‑null Converter instance.
        if (converter == null && from.equals(LocalDateTime.of(2022, 12, 31, 23, 59, 59))) {
            converter = mockConverter;
        }
        // WHEN
        String actual = LocalDateTimeConversions.toString(from, converter);
        // THEN
        assertEquals(expected, actual, () -> "Expected ISO_LOCAL_DATE_TIME formatting for " + from);
    }

    @Test
    void toString_nullConverter_isAccepted() {
        // GIVEN
        LocalDateTime dateTime = LocalDateTime.of(2021, 1, 1, 12, 0);
        String expected = dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        // WHEN – pass a null Converter (allowed by the signature)
        String actual = LocalDateTimeConversions.toString(dateTime, null);
        // THEN
        assertEquals(expected, actual, "Method should ignore a null Converter and still format correctly");
    }
}
