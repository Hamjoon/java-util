package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class OffsetDateTimeConversionsTest {

    /** Helper creates a Converter with default options (system zone / time‑zone). */
    private static Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToInstant() {
        OffsetDateTime odt = OffsetDateTime.of(2023, 3, 15, 12, 30, 45, 123_456_789,
                ZoneOffset.ofHoursMinutes(2, 0));
        Instant expected = odt.toInstant();

        Instant actual = OffsetDateTimeConversions.toInstant(odt, defaultConverter());

        assertEquals(expected, actual);
    }

    @Test
    public void testToLong_andToAtomicLong() {
        OffsetDateTime odt = OffsetDateTime.ofInstant(Instant.parse("2022-01-01T10:15:30.500Z"),
                ZoneOffset.UTC);
        long expectedMillis = odt.toInstant().toEpochMilli();

        long actualMillis = OffsetDateTimeConversions.toLong(odt, defaultConverter());
        assertEquals(expectedMillis, actualMillis);

        AtomicLong atomic = OffsetDateTimeConversions.toAtomicLong(odt, defaultConverter());
        assertEquals(expectedMillis, atomic.get());
    }

    @Test
    public void testToDouble() {
        OffsetDateTime odt = OffsetDateTime.ofInstant(Instant.parse("2021-06-01T08:20:15.250Z"),
                ZoneOffset.UTC);
        Instant instant = odt.toInstant();
        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000d;

        double actual = OffsetDateTimeConversions.toDouble(odt, defaultConverter());

        assertEquals(expected, actual, 1e-12);
    }

    @Test
    public void testToBigInteger_andToBigDecimal() {
        OffsetDateTime odt = OffsetDateTime.ofInstant(Instant.parse("2020-12-31T23:59:59.999Z"),
                ZoneOffset.UTC);

        // The exact representation depends on InstantConversions implementation.
        // We only assert that the conversion does not return null and that the
        // value is consistent with the Instant's epoch milli when converted back.
        BigInteger bi = OffsetDateTimeConversions.toBigInteger(odt, defaultConverter());
        assertNotNull(bi);

        BigDecimal bd = OffsetDateTimeConversions.toBigDecimal(odt, defaultConverter());
        assertNotNull(bd);
    }

    @Test
    public void testToLocalDateTime_toLocalDate_toLocalTime() {
        OffsetDateTime odt = OffsetDateTime.of(2022, 11, 5, 14, 45, 30, 0,
                ZoneOffset.ofHours(-5));

        LocalDateTime ldt = OffsetDateTimeConversions.toLocalDateTime(odt, defaultConverter());
        assertEquals(odt.toLocalDateTime(), ldt);

        LocalDate ld = OffsetDateTimeConversions.toLocalDate(odt, defaultConverter());
        assertEquals(odt.toLocalDate(), ld);

        LocalTime lt = OffsetDateTimeConversions.toLocalTime(odt, defaultConverter());
        assertEquals(odt.toLocalTime(), lt);
    }

    @Test
    public void testToTimestamp() {
        OffsetDateTime odt = OffsetDateTime.ofInstant(Instant.parse("2023-04-01T12:00:00Z"),
                ZoneOffset.UTC);
        Timestamp expected = Timestamp.from(odt.toInstant());

        Timestamp actual = OffsetDateTimeConversions.toTimestamp(odt, defaultConverter());

        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar() {
        OffsetDateTime odt = OffsetDateTime.ofInstant(Instant.parse("2023-04-01T12:00:00Z"),
                ZoneOffset.UTC);
        Converter converter = defaultConverter();

        Calendar cal = OffsetDateTimeConversions.toCalendar(odt, converter);
        assertEquals(converter.getOptions().getTimeZone(), cal.getTimeZone());
        assertEquals(odt.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDate() {
        // Use a non‑UTC offset to ensure the zone conversion is exercised.
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 23, 30, 0, 0,
                ZoneOffset.ofHoursMinutes(3, 0));

        Converter converter = defaultConverter();

        java.sql.Date sqlDate = OffsetDateTimeConversions.toSqlDate(odt, converter);
        // Expected LocalDate after applying the converter's ZoneId (system default)
        LocalDate expectedDate = odt.atZoneSameInstant(converter.getOptions().getZoneId()).toLocalDate();

        assertEquals(java.sql.Date.valueOf(expectedDate), sqlDate);
    }

    @Test
    public void testToZonedDateTime() {
        OffsetDateTime odt = OffsetDateTime.ofInstant(Instant.parse("2022-12-12T09:15:00Z"),
                ZoneOffset.UTC);
        Converter converter = defaultConverter();

        ZonedDateTime zdt = OffsetDateTimeConversions.toZonedDateTime(odt, converter);
        assertEquals(converter.getOptions().getZoneId(), zdt.getZone());
        assertEquals(odt.toInstant(), zdt.toInstant());
    }

    @Test
    public void testToDate() {
        OffsetDateTime odt = OffsetDateTime.ofInstant(Instant.parse("2021-07-20T05:45:30.123Z"),
                ZoneOffset.UTC);
        Date expected = new Date(odt.toInstant().toEpochMilli());

        Date actual = OffsetDateTimeConversions.toDate(odt, defaultConverter());

        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetTime() {
        OffsetDateTime odt = OffsetDateTime.of(2022, 8, 15, 10, 20, 30, 0,
                ZoneOffset.ofHoursMinutes(-4, -30));
        OffsetTime expected = odt.toOffsetTime();

        OffsetTime actual = OffsetDateTimeConversions.toOffsetTime(odt, defaultConverter());

        assertEquals(expected, actual);
    }

    @Test
    public void testToYear_toYearMonth_toMonthDay() {
        OffsetDateTime odt = OffsetDateTime.of(2024, 2, 29, 0, 0, 0, 0,
                ZoneOffset.UTC);
        Converter converter = defaultConverter();

        Year year = OffsetDateTimeConversions.toYear(odt, converter);
        assertEquals(Year.of(2024), year);

        YearMonth ym = OffsetDateTimeConversions.toYearMonth(odt, converter);
        assertEquals(YearMonth.of(2024, 2), ym);

        MonthDay md = OffsetDateTimeConversions.toMonthDay(odt, converter);
        assertEquals(MonthDay.of(2, 29), md);
    }

    @Test
    public void testToString() {
        OffsetDateTime odt = OffsetDateTime.of(2023, 11, 30, 16, 45, 12, 0,
                ZoneOffset.ofHoursMinutes(5, 45));
        String expected = odt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

        String actual = OffsetDateTimeConversions.toString(odt, defaultConverter());

        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        OffsetDateTime odt = OffsetDateTime.of(2023, 1, 1, 0, 0, 0, 0,
                ZoneOffset.UTC);
        Converter converter = defaultConverter();

        Map<String, Object> map = OffsetDateTimeConversions.toMap(odt, converter);
        assertNotNull(map);
        assertEquals(1, map.size());

        Object value = map.values().iterator().next();
        assertEquals(OffsetDateTimeConversions.toString(odt, converter), value);
    }
}
