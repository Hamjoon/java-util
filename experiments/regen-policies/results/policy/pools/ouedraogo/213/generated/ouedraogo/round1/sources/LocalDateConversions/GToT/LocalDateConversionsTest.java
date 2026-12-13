package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class LocalDateConversionsTest {

    /** Helper to create a default Converter (uses system defaults for zone/time‑zone). */
    private static Converter defaultConverter() {
        // The public API only provides a constructor that takes ConverterOptions.
        // Using the default constructor of ConverterOptions (assumed to initialise with system defaults).
        return new Converter(new ConverterOptions());
    }

    // -----------------------------------------------------------------------
    // Basic functional tests
    // -----------------------------------------------------------------------

    @Test
    public void testToInstant() {
        LocalDate date = LocalDate.of(2020, Month.FEBRUARY, 29);
        Converter conv = defaultConverter();

        Instant instant = LocalDateConversions.toInstant(date, conv);
        // Expected: start of day in the converter's zone, expressed as an Instant.
        ZonedDateTime zdt = ZonedDateTime.of(date, LocalTime.MIDNIGHT, conv.getOptions().getZoneId());
        assertEquals(zdt.toInstant(), instant);
    }

    @Test
    public void testToLong() {
        LocalDate date = LocalDate.of(1970, 1, 1);
        Converter conv = defaultConverter();

        long epochMilli = LocalDateConversions.toLong(date, conv);
        // 1970‑01‑01 at midnight in the default zone => epoch milli may be non‑zero if zone offset != UTC.
        ZonedDateTime zdt = ZonedDateTime.of(date, LocalTime.MIDNIGHT, conv.getOptions().getZoneId());
        assertEquals(zdt.toInstant().toEpochMilli(), epochMilli);
    }

    @Test
    public void testToLocalDateTime() {
        LocalDate date = LocalDate.of(2001, 12, 31);
        Converter conv = defaultConverter();

        LocalDateTime ldt = LocalDateConversions.toLocalDateTime(date, conv);
        assertEquals(LocalDateTime.of(date, LocalTime.MIDNIGHT), ldt);
    }

    @Test
    public void testToZonedDateTime() {
        LocalDate date = LocalDate.of(1999, 12, 31);
        Converter conv = defaultConverter();

        ZonedDateTime zdt = LocalDateConversions.toZonedDateTime(date, conv);
        ZonedDateTime expected = ZonedDateTime.of(date, LocalTime.MIDNIGHT, conv.getOptions().getZoneId());
        assertEquals(expected, zdt);
    }

    @Test
    public void testToOffsetDateTime() {
        LocalDate date = LocalDate.of(2021, 3, 14);
        Converter conv = defaultConverter();

        OffsetDateTime odt = LocalDateConversions.toOffsetDateTime(date, conv);
        TimeZone tz = conv.getOptions().getTimeZone();
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(tz.getOffset(System.currentTimeMillis()) / 1000);
        OffsetDateTime expected = OffsetDateTime.of(date, LocalTime.MIDNIGHT, expectedOffset);
        assertEquals(expected, odt);
    }

    @Test
    public void testToDouble() {
        LocalDate date = LocalDate.of(2000, 1, 1);
        Converter conv = defaultConverter();

        double seconds = LocalDateConversions.toDouble(date, conv);
        long millis = LocalDateConversions.toLong(date, conv);
        assertEquals(millis / 1000d, seconds, 0.000001);
    }

    @Test
    public void testToAtomicLong() {
        LocalDate date = LocalDate.of(2010, 5, 15);
        Converter conv = defaultConverter();

        AtomicLong atomic = LocalDateConversions.toAtomicLong(date, conv);
        assertEquals(LocalDateConversions.toLong(date, conv), atomic.get());
    }

    @Test
    public void testToTimestamp() {
        LocalDate date = LocalDate.of(1970, 1, 2); // one day after epoch
        Converter conv = defaultConverter();

        Timestamp ts = LocalDateConversions.toTimestamp(date, conv);
        long expectedMillis = date.toEpochDay() * 86400L * 1000L;
        assertEquals(expectedMillis, ts.getTime());
    }

    @Test
    public void testToCalendar() {
        LocalDate date = LocalDate.of(2022, 8, 31);
        Converter conv = defaultConverter();

        Calendar cal = LocalDateConversions.toCalendar(date, conv);
        ZonedDateTime zdt = LocalDateConversions.toZonedDateTime(date, conv);
        assertEquals(zdt.toInstant().toEpochMilli(), cal.getTimeInMillis());
        assertEquals(conv.getOptions().getTimeZone(), cal.getTimeZone());
    }

    @Test
    public void testToSqlDate() {
        LocalDate date = LocalDate.of(1995, 12, 25);
        Converter conv = defaultConverter();

        java.sql.Date sqlDate = LocalDateConversions.toSqlDate(date, conv);
        assertEquals(java.sql.Date.valueOf(date), sqlDate);
    }

    @Test
    public void testToDate() {
        LocalDate date = LocalDate.of(2005, 6, 30);
        Converter conv = defaultConverter();

        Date utilDate = LocalDateConversions.toDate(date, conv);
        assertEquals(LocalDateConversions.toLong(date, conv), utilDate.getTime());
    }

    @Test
    public void testToBigInteger() {
        LocalDate date = LocalDate.of(2015, 4, 1);
        Converter conv = defaultConverter();

        BigInteger bi = LocalDateConversions.toBigInteger(date, conv);
        Instant instant = LocalDateConversions.toInstant(date, conv);
        // InstantConversions.toBigInteger simply returns the epoch milli as a BigInteger.
        assertEquals(BigInteger.valueOf(instant.toEpochMilli()), bi);
    }

    @Test
    public void testToBigDecimal() {
        LocalDate date = LocalDate.of(2018, 11, 11);
        Converter conv = defaultConverter();

        BigDecimal bd = LocalDateConversions.toBigDecimal(date, conv);
        Instant instant = LocalDateConversions.toInstant(date, conv);
        // InstantConversions.toBigDecimal simply returns the epoch milli as a BigDecimal.
        assertEquals(BigDecimal.valueOf(instant.toEpochMilli()), bd);
    }

    @Test
    public void testToYear() {
        LocalDate date = LocalDate.of(2023, 7, 19);
        Converter conv = defaultConverter();

        Year year = LocalDateConversions.toYear(date, conv);
        assertEquals(Year.of(2023), year);
    }

    @Test
    public void testToYearMonth() {
        LocalDate date = LocalDate.of(2024, 2, 29);
        Converter conv = defaultConverter();

        YearMonth ym = LocalDateConversions.toYearMonth(date, conv);
        assertEquals(YearMonth.of(2024, 2), ym);
    }

    @Test
    public void testToMonthDay() {
        LocalDate date = LocalDate.of(2021, 12, 31);
        Converter conv = defaultConverter();

        MonthDay md = LocalDateConversions.toMonthDay(date, conv);
        assertEquals(MonthDay.of(12, 31), md);
    }

    @Test
    public void testToString() {
        LocalDate date = LocalDate.of(2009, 9, 9);
        Converter conv = defaultConverter();

        String str = LocalDateConversions.toString(date, conv);
        assertEquals(date.format(DateTimeFormatter.ISO_LOCAL_DATE), str);
    }

    @Test
    public void testToMap() {
        LocalDate date = LocalDate.of(2011, 1, 1);
        Converter conv = defaultConverter();

        Map<String, Object> map = LocalDateConversions.toMap(date, conv);
        assertEquals(1, map.size());
        Map.Entry<String, Object> entry = map.entrySet().iterator().next();
        assertEquals(date.toString(), entry.getValue());
        // The key is defined in MapConversions.LOCAL_DATE; we only assert it is non‑null.
        assertNotNull(entry.getKey());
    }

    // -----------------------------------------------------------------------
    // Edge‑case / exception tests
    // -----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToInstant_NullInput() {
        Converter conv = defaultConverter();
        LocalDateConversions.toInstant(null, conv);
    }

    @Test(expected = ClassCastException.class)
    public void testToInstant_WrongType() {
        Converter conv = defaultConverter();
        LocalDateConversions.toInstant("not a LocalDate", conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullInput() {
        Converter conv = defaultConverter();
        LocalDateConversions.toZonedDateTime(null, conv);
    }

    @Test(expected = ClassCastException.class)
    public void testToZonedDateTime_WrongType() {
        Converter conv = defaultConverter();
        LocalDateConversions.toZonedDateTime(12345, conv);
    }

    @Test
    public void testToTimestamp_EpochDayZero() {
        LocalDate epoch = LocalDate.ofEpochDay(0); // 1970‑01‑01
        Converter conv = defaultConverter();

        Timestamp ts = LocalDateConversions.toTimestamp(epoch, conv);
        assertEquals(0L, ts.getTime());
    }

    @Test
    public void testToTimestamp_FarFuture() {
        LocalDate farFuture = LocalDate.of(3000, 1, 1);
        Converter conv = defaultConverter();

        Timestamp ts = LocalDateConversions.toTimestamp(farFuture, conv);
        long expected = farFuture.toEpochDay() * 86400L * 1000L;
        assertEquals(expected, ts.getTime());
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput() {
        Converter conv = defaultConverter();
        LocalDateConversions.toMap(null, conv);
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WrongType() {
        Converter conv = defaultConverter();
        LocalDateConversions.toMap(Boolean.TRUE, conv);
    }

    // -----------------------------------------------------------------------
    // Additional sanity checks for time‑zone handling
    // -----------------------------------------------------------------------

    @Test
    public void testOffsetDateTime_UsesConverterTimeZone() {
        // Create a ConverterOptions with a known TimeZone (GMT+05:30)
        ConverterOptions opts = new ConverterOptions();
        opts.setTimeZone(TimeZone.getTimeZone("GMT+05:30"));
        opts.setZoneId(ZoneId.of("GMT+05:30"));
        Converter conv = new Converter(opts);

        LocalDate date = LocalDate.of(2022, 1, 1);
        OffsetDateTime odt = LocalDateConversions.toOffsetDateTime(date, conv);
        ZoneOffset expectedOffset = ZoneOffset.ofHoursMinutes(5, 30);
        assertEquals(expectedOffset, odt.getOffset());
    }

    @Test
    public void testZonedDateTime_UsesConverterZoneId() {
        ConverterOptions opts = new ConverterOptions();
        opts.setZoneId(ZoneId.of("America/New_York"));
        opts.setTimeZone(TimeZone.getTimeZone("America/New_York"));
        Converter conv = new Converter(opts);

        LocalDate date = LocalDate.of(2022, 6, 15);
        ZonedDateTime zdt = LocalDateConversions.toZonedDateTime(date, conv);
        assertEquals(ZoneId.of("America/New_York"), zdt.getZone());
    }
}
