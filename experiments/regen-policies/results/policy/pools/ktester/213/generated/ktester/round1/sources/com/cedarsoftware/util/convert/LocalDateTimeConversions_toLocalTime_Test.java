package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toLocalTime_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    /**
     * Simple holder used by the parameterized string‑format tests.
     */
    private static final class ArgumentsHolder {

        final String input;

        final LocalTime expected;

        final String description;

        ArgumentsHolder(String input, LocalTime expected, String description) {
            this.input = input;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter can be instantiated with its default constructor.
        // This avoids the need for a concrete ConverterOptions implementation.
//         converter = new Converter();
        // Force the JVM default zone to UTC so that Date/Calendar based tests are deterministic.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the pattern tidy.
        converter = null;
    }

    private static Stream<ArgumentsHolder> stringFormatsProvider() {
        return Stream.of(// ISO‑8601 with offset – offset is ignored when extracting LocalTime
        new ArgumentsHolder("2023-07-19T15:45:30+02:00", LocalTime.of(15, 45, 30), "ISO‑8601 string with offset – the offset is ignored when extracting the LocalTime"), // Plain time‑only string
        new ArgumentsHolder("15:45:30", LocalTime.of(15, 45, 30), "Plain time‑only string – should be parsed directly to LocalTime"), // Space‑separated date‑time string (non‑ISO)
        new ArgumentsHolder("2023-07-19 15:45:30", LocalTime.of(15, 45, 30), "Space‑separated date‑time string – treated as LocalDateTime then LocalTime"));
    }

    @Test
    void toLocalTime_fromString() {
        // "10:15:30" is a standard ISO‑local‑time representation.
        String source = "10:15:30";
        LocalTime expected = LocalTime.of(10, 15, 30);
        LocalTime actual = LocalDateTimeConversions.toLocalTime(source, converter);
        assertEquals(expected, actual, "String should be converted to the correct LocalTime");
    }

    @Test
    void toLocalTime_fromLocalDateTime() {
        LocalDateTime source = LocalDateTime.of(2023, Month.JULY, 19, 15, 45, 30);
        LocalTime expected = LocalTime.of(15, 45, 30);
        LocalTime actual = LocalDateTimeConversions.toLocalTime(source, converter);
        assertEquals(expected, actual, "LocalDateTime should yield its LocalTime component");
    }

    @Test
    void toLocalTime_fromZonedDateTime() {
        ZonedDateTime source = ZonedDateTime.of(2022, 3, 15, 9, 45, 0, 0, ZoneOffset.UTC);
        LocalTime expected = LocalTime.of(9, 45, 0);
        LocalTime actual = LocalDateTimeConversions.toLocalTime(source, converter);
        assertEquals(expected, actual, "ZonedDateTime should be converted to its LocalTime");
    }

    @Test
    void toLocalTime_fromMapWithTimeKey() {
        // The Converter treats a map with a "time" key (epoch‑millis) as a Date‑like source.
        long epochMillis = Instant.parse("2021-06-01T12:34:56Z").toEpochMilli();
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("time", epochMillis);
        // The resulting LocalTime depends on the system default zone.
        // To make the test deterministic we convert the epoch millis to a ZonedDateTime
        // using the same zone that the Converter will use (the default zone).
        ZoneId zone = ZoneId.systemDefault();
        LocalTime expected = Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalTime();
        LocalTime actual = LocalDateTimeConversions.toLocalTime(source, converter);
        assertEquals(expected, actual, "Map with 'time' key should be interpreted as epoch millis");
    }

    @Test
    void toLocalTime_nullSource_returnsNull() {
        // According to Converter's contract, a null source yields null for object results.
        assertNull(LocalDateTimeConversions.toLocalTime(null, converter), "Converting a null source should return null");
    }

    @Test
    void toLocalTime_unsupportedType_throwsException() {
        // An arbitrary type that the Converter cannot turn into a ZonedDateTime.
        Object unsupported = new Object();
        assertThrows(RuntimeException.class, () -> LocalDateTimeConversions.toLocalTime(unsupported, converter), "Converting an unsupported type should result in a runtime exception");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("stringFormatsProvider")
    void toLocalTime_fromStringFormats(ArgumentsHolder holder) {
        LocalTime actual = LocalDateTimeConversions.toLocalTime(holder.input, converter);
        assertEquals(holder.expected, actual, () -> "String '" + holder.input + "' should be converted to LocalTime " + holder.expected);
    }

    @Test
    void toLocalTime_fromLocalTime() {
        LocalTime source = LocalTime.of(15, 45, 30);
        LocalTime actual = LocalDateTimeConversions.toLocalTime(source, converter);
        assertEquals(source, actual, "LocalTime input should be returned unchanged");
    }

    @Test
    void toLocalTime_fromDate() {
        // Instant 2023‑07‑19T15:45:30Z -> with UTC default zone yields same local time
        Date source = Date.from(Instant.parse("2023-07-19T15:45:30Z"));
        LocalTime expected = LocalTime.of(15, 45, 30);
        LocalTime actual = LocalDateTimeConversions.toLocalTime(source, converter);
        assertEquals(expected, actual, "Date representing an instant in UTC should yield correct LocalTime");
    }

    @Test
    void toLocalTime_fromCalendar() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTime(Date.from(Instant.parse("2023-07-19T15:45:30Z")));
        LocalTime expected = LocalTime.of(15, 45, 30);
        LocalTime actual = LocalDateTimeConversions.toLocalTime(cal, converter);
        assertEquals(expected, actual, "Calendar set to UTC should produce the same LocalTime as Date");
    }

    @Test
    void toLocalTime_fromTimestamp() {
        Timestamp ts = Timestamp.from(Instant.parse("2023-07-19T15:45:30Z"));
        LocalTime expected = LocalTime.of(15, 45, 30);
        LocalTime actual = LocalDateTimeConversions.toLocalTime(ts, converter);
        assertEquals(expected, actual, "Timestamp based on UTC instant should yield correct LocalTime");
    }

    @Test
    void toLocalTime_nullConverter_throwsNPE() {
        String source = "2023-07-19T15:45:30+02:00";
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toLocalTime(source, null), "Passing a null Converter should result in NullPointerException");
    }

    @Test
    void toLocalTime_unsupportedType_throwsIllegalArgumentException() {
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toLocalTime(unsupported, converter), "Unsupported source type should cause IllegalArgumentException");
    }
}