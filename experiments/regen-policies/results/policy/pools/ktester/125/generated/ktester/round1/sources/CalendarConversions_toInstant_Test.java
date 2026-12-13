package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Locale;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toInstant_Test {

    @Mock
    Converter // not used by the method but required by the signature
    converter;

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// 2020‑01‑01T00:00:00Z in UTC
        arguments(new GregorianCalendar(TimeZone.getTimeZone("UTC"), Locale.US) {

            {
                set(2020, Calendar.JANUARY, 1, 0, 0, 0);
                set(Calendar.MILLISECOND, 0);
            }
        }, Instant.ofEpochMilli(1577836800000L), "UTC GregorianCalendar for 2020‑01‑01T00:00:00Z"), // 2020‑01‑01T00:00:00 local New York (UTC‑05:00) => 2020‑01‑01T05:00:00Z
        arguments(new GregorianCalendar(TimeZone.getTimeZone("America/New_York")) {

            {
                set(2020, Calendar.JANUARY, 1, 0, 0, 0);
                set(Calendar.MILLISECOND, 0);
            }
        }, Instant.ofEpochMilli(1577854800000L), "America/New_York calendar at local midnight 2020‑01‑01"), // 1960‑01‑01T00:00:00Z (pre‑epoch)
        arguments(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                set(1960, Calendar.JANUARY, 1, 0, 0, 0);
                set(Calendar.MILLISECOND, 0);
            }
        }, Instant.ofEpochMilli(-315619200000L), "UTC GregorianCalendar for 1960‑01‑01T00:00:00Z"), // Unix epoch (1970‑01‑01T00:00:00Z)
        arguments(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                set(1970, Calendar.JANUARY, 1, 0, 0, 0);
                set(Calendar.MILLISECOND, 0);
            }
        }, Instant.ofEpochMilli(0L), "UTC GregorianCalendar for the Unix epoch"), // Sub‑second precision (milliseconds)
        arguments(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                set(2021, Calendar.MARCH, 14, 1, 23, 45);
                set(Calendar.MILLISECOND, 123);
            }
        }, Instant.ofEpochMilli(1615685025123L), "UTC GregorianCalendar with 123 ms fraction"), // Extreme positive offset GMT+14, local midnight => UTC 14 h earlier
        arguments(new GregorianCalendar(TimeZone.getTimeZone("GMT+14")) {

            {
                set(2020, Calendar.JANUARY, 1, 0, 0, 0);
                set(Calendar.MILLISECOND, 0);
            }
        }, Instant.ofEpochMilli(1577786400000L), "GMT+14 calendar at local midnight 2020‑01‑01"), // Daylight‑saving time (America/New_York, summer)
        arguments(new GregorianCalendar(TimeZone.getTimeZone("America/New_York")) {

            {
                set(2021, Calendar.JUNE, 1, 12, 0, 0);
                set(Calendar.MILLISECOND, 0);
            }
        }, Instant.ofEpochMilli(1622563200000L), "New York EDT 2021‑06‑01 12:00 local => UTC 16:00"), // Changing timezone after fields set (UTC -> Los_Angeles)
        // Expected instant should stay at 2020‑01‑01T00:00Z (i.e., 2020‑01‑01T08:00Z after the zone change)
        arguments(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                set(2020, Calendar.JANUARY, 1, 0, 0, 0);
                set(Calendar.MILLISECOND, 0);
                setTimeZone(TimeZone.getTimeZone("America/Los_Angeles"));
            }
        }, Instant.ofEpochMilli(1577865600000L), "Timezone changed after setting fields; instant should stay at 2020‑01‑01T00:00Z"), // Far‑future date year 3000
        arguments(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                set(3000, Calendar.JANUARY, 1, 0, 0, 0);
                set(Calendar.MILLISECOND, 0);
            }
        }, Instant.parse("3000-01-01T00:00:00Z"), "UTC GregorianCalendar for year 3000‑01‑01"), // Pre‑epoch date year 1900
        arguments(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                set(1900, Calendar.JANUARY, 1, 0, 0, 0);
                set(Calendar.MILLISECOND, 0);
            }
        }, Instant.ofEpochMilli(-2208988800000L), "UTC GregorianCalendar for 1900‑01‑01T00:00:00Z"), // Converter argument ignored (non‑null mock)
        arguments(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                set(2022, Calendar.MAY, 15, 8, 30, 0);
                set(Calendar.MILLISECOND, 0);
            }
        }, Instant.ofEpochMilli(1652603400000L), "Non‑null Converter should be ignored"));
    }

    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(arguments(null, NullPointerException.class, "Null Calendar reference must throw NullPointerException"), arguments("I am not a calendar", ClassCastException.class, "Non‑Calendar object must throw ClassCastException"));
    }

    @Test
    void toInstant_WithGregorianCalendar_ReturnsSameInstant() {
        // GIVEN
        Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        calendar.set(2023, Calendar.MARCH, 15, 12, 30, 45);
        calendar.set(Calendar.MILLISECOND, 123);
        Instant expected = calendar.toInstant();
        // WHEN
        Instant actual = CalendarConversions.toInstant(calendar, converter);
        // THEN
        assertEquals(expected, actual, "The instant returned by CalendarConversions.toInstant should match Calendar.toInstant()");
    }

    @Test
    void toInstant_WithNull_ThrowsNullPointerException() {
        // GIVEN
        Calendar nullCalendar = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CalendarConversions.toInstant(nullCalendar, converter), "Calling toInstant with a null Calendar should throw NullPointerException");
    }

    @Test
    void toInstant_WithNonCalendarObject_ThrowsClassCastException() {
        // GIVEN
        Object notACalendar = "I am not a calendar";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CalendarConversions.toInstant(notACalendar, converter), "Calling toInstant with an object that is not a Calendar should throw ClassCastException");
    }

    @ParameterizedTest(name = "{index} => {2}")
    @MethodSource("successfulConversionProvider")
    void toInstant_SuccessfulConversion(Calendar calendar, Instant expected, String description) {
        // WHEN
        Instant actual = CalendarConversions.toInstant(calendar, converter);
        // THEN
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{index} => expecting {1}")
    @MethodSource("exceptionProvider")
    void toInstant_ExceptionCases(Object input, Class<? extends Throwable> expectedException, String description) {
        // WHEN / THEN
        assertThrows(expectedException, () -> CalendarConversions.toInstant(input, converter), description);
    }
}
