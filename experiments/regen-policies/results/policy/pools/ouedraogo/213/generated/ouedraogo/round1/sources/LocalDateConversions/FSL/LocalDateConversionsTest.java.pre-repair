package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.junit.Assert.*;

public class LocalDateConversionsTest {

    /** Helper creates a Converter whose options use the supplied ZoneId/TimeZone. */
    private Converter createConverter(ZoneId zoneId, TimeZone timeZone) {
        ConverterOptions options = new ConverterOptions();
        // The real ConverterOptions class provides setters – we assume they exist.
        options.setZoneId(zoneId);
        options.setTimeZone(timeZone);
        return new Converter(options);
    }

    @Test
    public void testToZonedDateTime_usesConverterZoneId() {
        LocalDate date = LocalDate.of(2023, Month.MARCH, 15);
        ZoneId zone = ZoneId.of("Europe/Paris");
        Converter converter = createConverter(zone, TimeZone.getTimeZone(zone));

        ZonedDateTime zdt = LocalDateConversions.toZonedDateTime(date, converter);
        assertEquals(date, zdt.toLocalDate());
        assertEquals(LocalTime.MIDNIGHT, zdt.toLocalTime());
        assertEquals(zone, zdt.getZone());
    }

    @Test
    public void testToInstant_matchesZonedDateTimeInstant() {
        LocalDate date = LocalDate.of(2020, 2, 29); // leap day
        ZoneId zone = ZoneId.of("America/New_York");
        Converter converter = createConverter(zone, TimeZone.getTimeZone(zone));

        Instant instantFromMethod = LocalDateConversions.toInstant(date, converter);
        Instant instantFromZoned = LocalDateConversions.toZonedDateTime(date, converter).toInstant();

        assertEquals(instantFromZoned, instantFromMethod);
    }

    @Test
    public void testToLong_isEpochMilliOfInstant() {
        LocalDate date = LocalDate.of(1970, 1, 1);
        ZoneId utc = ZoneId.of("UTC");
        Converter converter = createConverter(utc, TimeZone.getTimeZone(utc));

        long expected = 0L; // start of epoch at UTC midnight
        assertEquals(expected, LocalDateConversions.toLong(date, converter));
    }

    @Test
    public void testToLocalDateTime_midnight() {
        LocalDate date = LocalDate.of(1999, 12, 31);
        ZoneId zone = ZoneId.of("Asia/Tokyo");
        Converter converter = createConverter(zone, TimeZone.getTimeZone(zone));

        LocalDateTime ldt = LocalDateConversions.toLocalDateTime(date, converter);
        assertEquals(LocalDateTime.of(date, LocalTime.MIDNIGHT), ldt);
    }

    @Test
    public void testToOffsetDateTime_respectsTimeZoneOffset() {
        LocalDate date = LocalDate.of(2021, 6, 1);
        // Use a zone with a non‑hour offset (e.g., India)
        ZoneId zone = ZoneId.of("Asia/Kolkata");
        TimeZone tz = TimeZone.getTimeZone(zone);
        Converter converter = createConverter(zone, tz);

        OffsetDateTime odt = LocalDateConversions.toOffsetDateTime(date, converter);
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(tz.getOffset(System.currentTimeMillis()) / 1000);
        assertEquals(expectedOffset, odt.getOffset());
        assertEquals(date, odt.toLocalDate());
        assertEquals(LocalTime.MIDNIGHT, odt.toLocalTime());
    }

    @Test
    public void testToDouble_secondsSinceEpoch() {
        LocalDate date = LocalDate.of(1970, 1, 2); // one day after epoch
        ZoneId utc = ZoneId.of("UTC");
        Converter converter = createConverter(utc, TimeZone.getTimeZone(utc));

        double seconds = LocalDateConversions.toDouble(date, converter);
        assertEquals(86400d, seconds, 0.000001);
    }

    @Test
    public void testToAtomicLong_containsCorrectValue() {
        LocalDate date = LocalDate.of(2000, 1, 1);
        ZoneId utc = ZoneId.of("UTC");
        Converter converter = createConverter(utc, TimeZone.getTimeZone(utc));

        AtomicLong atomic = LocalDateConversions.toAtomicLong(date, converter);
        assertEquals(LocalDateConversions.toLong(date, converter), atomic.get());
    }

    @Test
    public void testToTimestamp_epochDayBased() {
        // 1970‑01‑01 has epochDay = 0, so timestamp should be 0
        LocalDate epoch = LocalDate.of(1970, 1, 1);
        Converter converter = createConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        Timestamp ts = LocalDateConversions.toTimestamp(epoch, converter);
        assertEquals(0L, ts.getTime());

        // 1970‑01‑02 => epochDay = 1 => 86400_000 ms
        LocalDate nextDay = LocalDate.of(1970, 1, 2);
        Timestamp ts2 = LocalDateConversions.toTimestamp(nextDay, converter);
        assertEquals(86_400_000L, ts2.getTime());
    }

    @Test
    public void testToCalendar_matchesZonedDateTimeMillis() {
        LocalDate date = LocalDate.of(2022, 11, 30);
        ZoneId zone = ZoneId.of("Europe/London");
        TimeZone tz = TimeZone.getTimeZone(zone);
        Converter converter = createConverter(zone, tz);

        Calendar cal = LocalDateConversions.toCalendar(date, converter);
        ZonedDateTime zdt = LocalDateConversions.toZonedDateTime(date, converter);
        assertEquals(tz, cal.getTimeZone());
        assertEquals(zdt.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDate_andToDate() {
        LocalDate date = LocalDate.of(1995, 5, 23);
        Converter converter = createConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        java.sql.Date sqlDate = LocalDateConversions.toSqlDate(date, converter);
        assertEquals(java.sql.Date.valueOf(date), sqlDate);

        Date utilDate = LocalDateConversions.toDate(date, converter);
        assertEquals(LocalDateConversions.toLong(date, converter), utilDate.getTime());
    }

    @Test
    public void testToBigInteger_andToBigDecimal() {
        LocalDate date = LocalDate.of(2025, 12, 31);
        Converter converter = createConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        Instant instant = LocalDateConversions.toInstant(date, converter);
        BigInteger bi = LocalDateConversions.toBigInteger(date, converter);
        BigDecimal bd = LocalDateConversions.toBigDecimal(date, converter);

        // Assuming InstantConversions uses epoch‑millis as the numeric representation
        assertEquals(BigInteger.valueOf(instant.toEpochMilli()), bi);
        assertEquals(BigDecimal.valueOf(instant.toEpochMilli()), bd);
    }

    @Test
    public void testToYear_YearMonth_MonthDay() {
        LocalDate date = LocalDate.of(2001, 4, 15);
        Converter converter = createConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        Year year = LocalDateConversions.toYear(date, converter);
        YearMonth ym = LocalDateConversions.toYearMonth(date, converter);
        MonthDay md = LocalDateConversions.toMonthDay(date, converter);

        assertEquals(Year.of(2001), year);
        assertEquals(YearMonth.of(2001, 4), ym);
        assertEquals(MonthDay.of(4, 15), md);
    }

    @Test
    public void testToString_isoFormat() {
        LocalDate date = LocalDate.of(2023, 1, 9);
        Converter converter = createConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        String formatted = LocalDateConversions.toString(date, converter);
        assertEquals(date.format(DateTimeFormatter.ISO_LOCAL_DATE), formatted);
    }

    @Test
    public void testToMap_containsLocalDateString() {
        LocalDate date = LocalDate.of(2020, 7, 4);
        Converter converter = createConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        Map<String, Object> map = LocalDateConversions.toMap(date, converter);
        assertNotNull(map);
        // MapConversions.LOCAL_DATE is expected to be the key name for the date string.
        assertEquals(date.toString(), map.get(MapConversions.LOCAL_DATE));
        assertEquals(1, map.size());
    }
}
