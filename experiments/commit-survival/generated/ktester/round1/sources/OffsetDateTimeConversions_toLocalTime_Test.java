package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toLocalTime_Test {

    /**
     * The Converter used for all tests – created once per test class.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter requires a ConverterOptions instance; use the default options.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing to clean up globally.
        converter = null;
    }

    @Test
    void toLocalTime_fromString() {
        // given
        String source = "13:45:20";
        // when
        LocalTime result = OffsetDateTimeConversions.toLocalTime(source, converter);
        // then
        assertEquals(LocalTime.of(13, 45, 20), result);
    }

    @Test
    void toLocalTime_fromLocalTime() {
        // given
        // 123 ms
        LocalTime source = LocalTime.of(9, 30, 15, 123_000_000);
        // when
        LocalTime result = OffsetDateTimeConversions.toLocalTime(source, converter);
        // then
        // The nanosecond part is preserved by the conversion chain.
        assertEquals(source, result);
    }

    @Test
    void toLocalTime_fromDate() {
        // given: a java.util.Date representing 2023‑03‑15T08:20:45Z
        Instant instant = Instant.parse("2023-03-15T08:20:45Z");
        Date source = Date.from(instant);
        // when
        LocalTime result = OffsetDateTimeConversions.toLocalTime(source, converter);
        // then
        // The default zone used by the conversion is the system default.
        // We compute the expected LocalTime in that zone.
        LocalTime expected = instant.atZone(ZoneId.systemDefault()).toLocalTime();
        assertEquals(expected, result);
    }

    @Test
    void toLocalTime_fromZonedDateTime() {
        // given
        ZonedDateTime source = ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("Europe/Paris"));
        // when
        LocalTime result = OffsetDateTimeConversions.toLocalTime(source, converter);
        // then
        assertEquals(source.toLocalTime(), result);
    }

    @Test
    void toLocalTime_fromOffsetDateTime() {
        // given
        OffsetDateTime source = OffsetDateTime.of(2021, 6, 10, 14, 5, 30, 0, ZoneOffset.ofHours(-5));
        // when
        LocalTime result = OffsetDateTimeConversions.toLocalTime(source, converter);
        // then
        // OffsetDateTime is first turned into a ZonedDateTime using its offset.
        ZonedDateTime zdt = source.toZonedDateTime();
        assertEquals(zdt.toLocalTime(), result);
    }

    @Test
    void toLocalTime_fromCalendar() {
        // given: Calendar set to a known instant
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTime(Date.from(Instant.parse("2020-01-01T12:34:56Z")));
        // when
        LocalTime result = OffsetDateTimeConversions.toLocalTime(cal, converter);
        // then
        LocalTime expected = Instant.ofEpochMilli(cal.getTimeInMillis()).atZone(ZoneId.systemDefault()).toLocalTime();
        assertEquals(expected, result);
    }

    @Test
    void toLocalTime_fromTimestamp() {
        // given
        Timestamp ts = Timestamp.valueOf("2024-07-20 16:45:12.3456789");
        // when
        LocalTime result = OffsetDateTimeConversions.toLocalTime(ts, converter);
        // then
        LocalTime expected = ts.toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
        assertEquals(expected, result);
    }

    @Test
    void toLocalTime_fromLongEpochMilli() {
        // given: epoch milliseconds for 2022‑02‑02T10:15:30Z
        long epochMilli = Instant.parse("2022-02-02T10:15:30Z").toEpochMilli();
        // when
        LocalTime result = OffsetDateTimeConversions.toLocalTime(epochMilli, converter);
        // then
        LocalTime expected = Instant.ofEpochMilli(epochMilli).atZone(ZoneId.systemDefault()).toLocalTime();
        assertEquals(expected, result);
    }

    @Test
    void toLocalTime_fromNull_returnsNull() {
        // given
        Object source = null;
        // when
        LocalTime result = OffsetDateTimeConversions.toLocalTime(source, converter);
        // then
        assertNull(result);
    }

    @Test
    void toLocalTime_invalidType_throwsException() {
        // given an object that the conversion framework cannot handle
        Object source = new Object();
        // when / then
        assertThrows(RuntimeException.class, () -> OffsetDateTimeConversions.toLocalTime(source, converter));
    }
}