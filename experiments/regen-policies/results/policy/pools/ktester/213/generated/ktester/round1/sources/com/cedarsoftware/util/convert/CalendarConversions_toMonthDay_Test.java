package com.cedarsoftware.util.convert;

import java.time.MonthDay;
import java.util.Calendar;
import java.util.TimeZone;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toMonthDay_Test {

    // Converter used by the method under test – it supplies the ZoneId option.
    private final Converter converter = new Converter(new DefaultConverterOptions());

    // UTC+9
    private static final TimeZone TOKYO = TimeZone.getTimeZone("Asia/Tokyo");

    // UTC+1/+2
    private static final TimeZone PARIS = TimeZone.getTimeZone("Europe/Paris");

    // UTC‑5/‑4
    private static final TimeZone NEW_YORK = TimeZone.getTimeZone("America/New_York");

    /**
     * Helper that creates a {@link Calendar} with the supplied fields.
     * The month argument follows the conventional 1‑based numbering (January = 1).
     */
    private Calendar createCalendar(int year, int month, int day, int hour, int minute, int second, int millis, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        // avoid leftover fields
        cal.clear();
        // months are 0‑based
        cal.set(year, month - 1, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, millis);
        return cal;
    }

    /**
     * Creates a {@link Calendar} that represents the given {@link Instant} in the supplied {@link TimeZone}.
     * The calendar is cleared before the instant is set to avoid leftover fields.
     */
    private static Calendar calendarFromInstant(Instant instant, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.clear();
        cal.setTime(Date.from(instant));
        return cal;
    }

    /**
     * Constructs a {@link Converter} whose internal options return the supplied {@link ZoneId}.
     * The method uses reflection to set the private {@code zoneId} field inside
     * {@code DefaultConverterOptions}.  If the {@code Converter} or its options are {@code null},
     * the caller can handle that separately.
     */
    private static Converter buildConverterWithZone(ZoneId zone) {
        try {
            DefaultConverterOptions options = new DefaultConverterOptions();
            // 1️⃣  Try a public setter (the preferred way)
            try {
                Method setter = options.getClass().getMethod("setZoneId", ZoneId.class);
                setter.invoke(options, zone);
            } catch (NoSuchMethodException ignored) {
                // 2️⃣  No setter – try to inject directly into a field
                Field zoneField = null;
                Class<?> cls = options.getClass();
                while (cls != null && zoneField == null) {
                    for (Field f : cls.getDeclaredFields()) {
                        if (ZoneId.class.isAssignableFrom(f.getType()) || f.getName().toLowerCase().contains("zone")) {
                            zoneField = f;
                            break;
                        }
                    }
                    cls = cls.getSuperclass();
                }
                if (zoneField != null) {
                    zoneField.setAccessible(true);
                    zoneField.set(options, zone);
                } else {
                    // If we cannot locate a place to store the zone we still create the
                    // converter – the tests that rely on a specific zone will fail,
                    // making the problem obvious.
                    throw new IllegalStateException("Unable to locate a ZoneId field or setter in DefaultConverterOptions");
                }
            }
            return new Converter(options);
        } catch (Exception e) {
            throw new RuntimeException("Failed to build Converter with zone " + zone, e);
        }
    }

    /**
     * Parses a string of the form "--MM-dd" into a {@link MonthDay}.
     */
    private static MonthDay parseMonthDay(String iso) {
        return MonthDay.parse(iso);
    }

    /**
     * Valid conversion scenarios – each argument is: Calendar, ZoneId, expected "--MM-dd".
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Typical conversion: 2023‑05‑15 10:00 UTC → May 15
        Arguments.of(calendarFromInstant(Instant.parse("2023-05-15T10:00:00Z"), TimeZone.getTimeZone("UTC")), ZoneId.of("UTC"), "--05-15"), // Leap‑year handling: 2020‑02‑29 23:00 UTC → Feb 29
        Arguments.of(calendarFromInstant(Instant.parse("2020-02-29T23:00:00Z"), TimeZone.getTimeZone("UTC")), ZoneId.of("UTC"), "--02-29"), // Timezone shift causing previous day: 2023‑01‑01 01:00 UTC → 2022‑12‑31 in New York
        Arguments.of(calendarFromInstant(Instant.parse("2023-01-01T01:00:00Z"), TimeZone.getTimeZone("UTC")), ZoneId.of("America/New_York"), "--12-31"), // Forward shift to next year: 2022‑12‑31 23:30 UTC → 2023‑01‑01 in Tokyo
        Arguments.of(calendarFromInstant(Instant.parse("2022-12-31T23:30:00Z"), TimeZone.getTimeZone("UTC")), ZoneId.of("Asia/Tokyo"), "--01-01"), // Europe/Paris summer offset (+02): 2023‑07‑14 22:00 UTC → 2023‑07‑15
        Arguments.of(calendarFromInstant(Instant.parse("2023-07-14T22:00:00Z"), TimeZone.getTimeZone("UTC")), ZoneId.of("Europe/Paris"), "--07-15"), // Unix epoch start: 1970‑01‑01 00:00 UTC → Jan 1
        Arguments.of(calendarFromInstant(Instant.parse("1970-01-01T00:00:00Z"), TimeZone.getTimeZone("UTC")), ZoneId.of("UTC"), "--01-01"), // Leap day with forward shift (Kolkata +05:30): 2020‑02‑29 23:30 UTC → 2020‑03‑01
        Arguments.of(calendarFromInstant(Instant.parse("2020-02-29T23:30:00Z"), TimeZone.getTimeZone("UTC")), ZoneId.of("Asia/Kolkata"), "--03-01"), // Custom offset zone (+03:45): 2023‑03‑10 20:30 UTC → 2023‑03‑11
        Arguments.of(calendarFromInstant(Instant.parse("2023-03-10T20:30:00Z"), TimeZone.getTimeZone("UTC")), ZoneOffset.ofHoursMinutes(3, 45), "--03-11"));
    }

    /**
     * Invalid input scenarios – each argument is: from object, Converter (may be null), expected exception class.
     */
    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// Wrong type: java.util.Date instead of Calendar
        Arguments.of(new Date(), buildConverterWithZone(ZoneId.of("UTC")), ClassCastException.class), // Null Calendar
        Arguments.of(null, buildConverterWithZone(ZoneId.of("UTC")), NullPointerException.class), // Converter with null ZoneId (options contain a null ZoneId)
        Arguments.of(calendarFromInstant(Instant.parse("2023-05-15T10:00:00Z"), TimeZone.getTimeZone("UTC")), buildConverterWithZone(null), NullPointerException.class), // Null Converter
        Arguments.of(calendarFromInstant(Instant.parse("2023-05-15T10:00:00Z"), TimeZone.getTimeZone("UTC")), null, NullPointerException.class), // Converter whose options are null (simulated via Mockito)
        Arguments.of(calendarFromInstant(Instant.parse("2023-05-15T10:00:00Z"), TimeZone.getTimeZone("UTC")), mockConverterWithNullOptions(), NullPointerException.class));
    }

    /**
     * Creates a Mockito mock of {@link Converter} whose {@code getOptions()} returns {@code null}.
     */
    private static Converter mockConverterWithNullOptions() {
        Converter mock = org.mockito.Mockito.mock(Converter.class);
        org.mockito.Mockito.when(mock.getOptions()).thenReturn(null);
        return mock;
    }

    @Test
    void testToMonthDay() {
        // Simple sanity checks using the default converter (UTC)
        assertEquals(MonthDay.of(1, 2), CalendarConversions.toMonthDay(createCalendar(1888, 1, 2, 3, 45, 20, 222, NEW_YORK), converter));
        assertEquals(MonthDay.of(12, 31), CalendarConversions.toMonthDay(createCalendar(1969, 12, 31, 14, 25, 35, 444, TOKYO), converter));
        assertEquals(MonthDay.of(1, 1), CalendarConversions.toMonthDay(createCalendar(1970, 1, 1, 8, 50, 40, 666, PARIS), converter));
        assertEquals(MonthDay.of(6, 15), CalendarConversions.toMonthDay(createCalendar(2023, 6, 15, 17, 10, 5, 999, NEW_YORK), converter));
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("validConversionProvider")
    void testToMonthDay_ValidConversions(Calendar calendar, ZoneId zoneId, String expectedIso) {
        // Arrange: build a Converter that supplies the required ZoneId.
        Converter converter = buildConverterWithZone(zoneId);
        // Act
        MonthDay result = CalendarConversions.toMonthDay(calendar, converter);
        // Assert
        MonthDay expected = parseMonthDay(expectedIso);
        assertEquals(expected, result, () -> String.format("Expected MonthDay %s for calendar %s with zone %s", expected, calendar.getTime(), zoneId));
    }

    @ParameterizedTest(name = "[{index}] expects {2}")
    @MethodSource("invalidInputProvider")
    void testToMonthDay_InvalidInputs(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        // The method under test is expected to throw the supplied exception type.
        assertThrows(expectedException, () -> CalendarConversions.toMonthDay(from, converter), () -> String.format("Expected %s when converting from %s with converter %s", expectedException.getSimpleName(), from == null ? "null" : from.getClass().getSimpleName(), converter == null ? "null" : converter.getClass().getSimpleName()));
    }

//     @Test
//     void testToMonthDay_OriginalExamples() {
//         // These examples were present in the starter test class; they are kept for completeness.
//         assertEquals(MonthDay.of(1, 2), CalendarConversions.toMonthDay(createCalendar(1888, 1, 2, 3, 45, 20, 222, NEW_YOURK), converter));
//         assertEquals(MonthDay.of(12, 31), CalendarConversions.toMonthDay(createCalendar(1969, 12, 31, 14, 25, 35, 444, TOKYO), converter));
//         assertEquals(MonthDay.of(1, 1), CalendarConversions.toMonthDay(createCalendar(1970, 1, 1, 8, 50, 40, 666, PARIS), converter));
//         assertEquals(MonthDay.of(6, 15), CalendarConversions.toMonthDay(createCalendar(2023, 6, 15, 17, 10, 5, 999, NEW_YOURK), converter));
//     }
}