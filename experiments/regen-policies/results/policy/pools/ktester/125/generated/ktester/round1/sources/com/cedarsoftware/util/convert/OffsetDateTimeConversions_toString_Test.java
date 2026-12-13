package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.format.DateTimeFormatter;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.time.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toString_Test {

    /**
     * The Converter is not used by the method under test, but we provide a mock to satisfy the signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * A simple non‑null Converter implementation used for the “non‑null converter” test case.
     */
//     private static final Converter DUMMY_CONVERTER = new Converter() {
    };

    private static Stream<Arguments> successCases() {
        return Stream.of(// Normal Cases
        arguments("Standard UTC offset without fractional seconds", OffsetDateTime.of(2023, 3, 15, 10, 30, 45, 0, ZoneOffset.UTC), null, "2023-03-15T10:30:45Z"), arguments("Positive offset with milliseconds", OffsetDateTime.of(2021, 12, 31, 23, 59, 59, 123_000_000, ZoneOffset.ofHoursMinutes(5, 30)), null, "2021-12-31T23:59:59.123+05:30"), arguments("Negative hour offset without minutes", OffsetDateTime.of(1999, 7, 4, 0, 0, 0, 0, ZoneOffset.ofHours(-7)), null, "1999-07-04T00:00:00-07:00"), arguments("Maximum nanosecond precision with non‑standard negative offset", OffsetDateTime.of(2000, 2, 29, 12, 0, 0, 999_999_999, ZoneOffset.ofHoursMinutes(-3, -45)), null, "2000-02-29T12:00:00.999999999-03:45"), // Edge Cases
        arguments("Minimum representable OffsetDateTime", OffsetDateTime.MIN, null, "-999999999-01-01T00:00:00-18:00"), arguments("Maximum representable OffsetDateTime", OffsetDateTime.MAX, null, "+999999999-12-31T23:59:59.999999999+18:00"), arguments("Epoch instant conversion", OffsetDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC), null, "1970-01-01T00:00:00Z"), // Additional Normal Cases
        arguments("Positive offset consisting of minutes only (+00:45)", OffsetDateTime.of(2022, 5, 10, 15, 20, 30, 0, ZoneOffset.ofHoursMinutes(0, 45)), null, "2022-05-10T15:20:30+00:45"), arguments("Negative offset consisting of minutes only (-00:30)", OffsetDateTime.of(2022, 5, 10, 15, 20, 30, 0, ZoneOffset.ofHoursMinutes(0, -30)), null, "2022-05-10T15:20:30-00:30"), arguments("Maximum standard positive offset (+14:00) with three‑digit millisecond fraction", OffsetDateTime.of(2024, 12, 31, 23, 59, 59, 1_000_000, ZoneOffset.ofHours(14)), null, "2024-12-31T23:59:59.001+14:00"), arguments("Maximum standard negative offset (-12:00) with full nanosecond precision", OffsetDateTime.of(2024, 1, 1, 0, 0, 0, 999_999_999, ZoneOffset.ofHours(-12)), null, "2024-01-01T00:00:00.999999999-12:00"), arguments("Zero offset (UTC) with a single nanosecond", OffsetDateTime.of(2023, 3, 15, 10, 30, 45, 1, ZoneOffset.UTC), null, "2023-03-15T10:30:45.000000001Z"), arguments("Non‑null Converter instance is ignored", OffsetDateTime.of(2021, 1, 1, 12, 0, 0, 0, ZoneOffset.UTC), DUMMY_CONVERTER, "2021-01-01T12:00:00Z"), // Additional Edge Cases
        arguments("Instant before Unix epoch with negative offset", OffsetDateTime.ofInstant(Instant.ofEpochSecond(-12345), ZoneOffset.ofHoursMinutes(-5, -45)), null, "1969-12-31T14:49:15-05:45"), arguments("Year zero (ISO‑8601 year 0) with UTC offset", OffsetDateTime.of(0, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), null, "0000-01-01T00:00:00Z"), arguments("Negative year (10 BCE) with UTC offset", OffsetDateTime.of(-10, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC), null, "-0010-12-31T23:59:59Z"));
    }

    private static Stream<Arguments> errorCases() {
        return Stream.of(arguments("Null source should throw NullPointerException", null, null, NullPointerException.class), arguments("String source should throw ClassCastException", "2023-03-15T10:30:45Z", null, ClassCastException.class), arguments("java.util.Date source should throw ClassCastException", new java.util.Date(), null, ClassCastException.class), arguments("Arbitrary Object source should throw ClassCastException", new Object(), null, ClassCastException.class), arguments("Integer source should throw ClassCastException", Integer.valueOf(12345), null, ClassCastException.class));
    }

    @Test
    void toString_returnsIsoOffsetDateTimeString() {
        // GIVEN
        OffsetDateTime offsetDateTime = OffsetDateTime.of(// year
        2023, // month
        5, // day
        15, // hour
        10, // minute
        20, // second
        30, // nano
        0, ZoneOffset.ofHoursMinutes(2, 30));
        String expected = offsetDateTime.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        // WHEN
        String actual = OffsetDateTimeConversions.toString(offsetDateTime, mockConverter);
        // THEN
        assertEquals(expected, actual, "The string representation should match ISO_OFFSET_DATE_TIME format");
    }

    @Test
    void toString_nullFrom_throwsNullPointerException() {
        // GIVEN
        Object nullValue = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toString(nullValue, mockConverter), "Calling toString with a null source should result in NPE because the method casts and calls format()");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("successCases")
    void toString_success(String description, OffsetDateTime from, Converter converter, String expected) {
        // WHEN
        String actual = OffsetDateTimeConversions.toString(from, converter);
        // THEN
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("errorCases")
    void toString_error(String description, Object from, Converter converter, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toString(from, converter), description);
    }
}