package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.junit.Assert.*;

public class ZonedDateTimeConversionsTest {

    /** Helper that creates a {@link Converter} whose {@link ConverterOptions} are forced to use the supplied {@link ZoneId}. */
    private static Converter converterWithZone(ZoneId zone) {
        try {
            ConverterOptions options = new ConverterOptions();

            // Most recent versions of the library expose a ZoneId field called „zoneId“ and a TimeZone field called „timeZone“.
            // Using reflection keeps the test independent of the exact visibility of those fields.
            Field zoneIdField = ConverterOptions.class.getDeclaredField("zoneId");
            zoneIdField.setAccessible(true);
            zoneIdField.set(options, zone);

            Field timeZoneField = ConverterOptions.class.getDeclaredField("timeZone");
            timeZoneField.setAccessible(true);
            timeZoneField.set(options, TimeZone.getTimeZone(zone));

            return new Converter(options);
        } catch (Exception e) {
            throw new RuntimeException("Unable to configure ConverterOptions via reflection", e);
        }
    }

    /** A ZonedDateTime that is not in UTC – useful for zone‑conversion tests. */
    private static final ZonedDateTime ZDT_NY = ZonedDateTime.of(
            2023, 3, 15, 10, 30, 45, 123_456_789,
            ZoneId.of("America/New_York"));

    /** Same instant as {@link #ZDT_NY} but expressed in UTC. */
    private static final ZonedDateTime ZDT_UTC = ZDT_NY.withZoneSameInstant(ZoneOffset.UTC);

    @Test
    public void testToLong() {
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        long expected = ZDT_NY.toInstant().toEpochMilli();
        assertEquals(expected, ZonedDateTimeConversions.toLong(ZDT_NY, conv));
    }

    @Test
    public void testToDouble() {
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        double expected = InstantConversions.toDouble(ZDT_NY.toInstant(), conv);
        assertEquals(expected, ZonedDateTimeConversions.toDouble(ZDT_NY, conv), 0.0);
    }

    @Test
    public void testToInstant() {
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        Instant expected = ZDT_NY.toInstant();
        assertEquals(expected, ZonedDateTimeConversions.toInstant(ZDT_NY, conv));
    }

    @Test
    public void testToLocalDateTime_sameZone() {
        Converter conv = converterWithZone(ZoneId.of("America/New_York"));
        LocalDateTime expected = ZDT_NY.toLocalDateTime();
        assertEquals(expected, ZonedDateTimeConversions.toLocalDateTime(ZDT_NY, conv));
    }

    @Test
    public void testToLocalDateTime_differentZone() {
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        // Adjusted to UTC first, then take the local date‑time.
        LocalDateTime expected = ZDT_NY.withZoneSameInstant(ZoneId.of("UTC")).toLocalDateTime();
        assertEquals(expected, ZonedDateTimeConversions.toLocalDateTime(ZDT_NY, conv));
    }

    @Test
    public void testToLocalDate() {
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        LocalDate expected = ZDT_NY.withZoneSameInstant(ZoneId.of("UTC")).toLocalDate();
        assertEquals(expected, ZonedDateTimeConversions.toLocalDate(ZDT_NY, conv));
    }

    @Test
    public void testToLocalTime() {
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        LocalTime expected = ZDT_NY.withZoneSameInstant(ZoneId.of("UTC")).toLocalTime();
        assertEquals(expected, ZonedDateTimeConversions.toLocalTime(ZDT_NY, conv));
    }

    @Test
    public void testToOffsetDateTime() {
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        OffsetDateTime expected = ZDT_NY.toOffsetDateTime();
        assertEquals(expected, ZonedDateTimeConversions.toOffsetDateTime(ZDT_NY, conv));
    }

    @Test
    public void testToAtomicLong() {
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        long expected = ZDT_NY.toInstant().toEpochMilli();
        assertEquals(new AtomicLong(expected), ZonedDateTimeConversions.toAtomicLong(ZDT_NY, conv));
    }

    @Test
    public void testToTimestamp() {
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        Timestamp expected = Timestamp.from(ZDT_NY.toInstant());
        assertEquals(expected, ZonedDateTimeConversions.toTimestamp(ZDT_NY, conv));
    }

    @Test
    public void testToCalendar() {
        Converter conv = converterWithZone(ZoneId.of("America/Los_Angeles"));
        Calendar cal = ZonedDateTimeConversions.toCalendar(ZDT_NY, conv);
        assertEquals(TimeZone.getTimeZone(ZoneId.of("America/Los_Angeles")), cal.getTimeZone());
        assertEquals(ZDT_NY.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDate() {
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        java.sql.Date expected = java.sql.Date.valueOf(
                ZDT_NY.withZoneSameInstant(ZoneId.of("UTC")).toLocalDate());
        assertEquals(expected, ZonedDateTimeConversions.toSqlDate(ZDT_NY, conv));
    }

    @Test
    public void testToDate() {
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        Date expected = new Date(ZDT_NY.toInstant().toEpochMilli());
        assertEquals(expected, ZonedDateTimeConversions.toDate(ZDT_NY, conv));
    }

    @Test
    public void testToBigInteger() {
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        Instant instant = ZDT_NY.toInstant();
        BigInteger expected = InstantConversions.toBigInteger(instant, conv);
        assertEquals(expected, ZonedDateTimeConversions.toBigInteger(ZDT_NY, conv));
    }

    @Test
    public void testToBigDecimal() {
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        Instant instant = ZDT_NY.toInstant();
        BigDecimal expected = InstantConversions.toBigDecimal(instant, conv);
        assertEquals(expected, ZonedDateTimeConversions.toBigDecimal(ZDT_NY, conv));
    }

    @Test
    public void testToYear() {
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        Year expected = Year.from(
                ZDT_NY.withZoneSameInstant(ZoneId.of("UTC")).toLocalDate());
        assertEquals(expected, ZonedDateTimeConversions.toYear(ZDT_NY, conv));
    }

    @Test
    public void testToYearMonth() {
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        YearMonth expected = YearMonth.from(
                ZDT_NY.withZoneSameInstant(ZoneId.of("UTC")).toLocalDate());
        assertEquals(expected, ZonedDateTimeConversions.toYearMonth(ZDT_NY, conv));
    }

    @Test
    public void testToMonthDay() {
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        MonthDay expected = MonthDay.from(
                ZDT_NY.withZoneSameInstant(ZoneId.of("UTC")).toLocalDate());
        assertEquals(expected, ZonedDateTimeConversions.toMonthDay(ZDT_NY, conv));
    }

    @Test
    public void testToString() {
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        String expected = ZDT_NY.format(DateTimeFormatter.ISO_ZONED_DATE_TIME);
        assertEquals(expected, ZonedDateTimeConversions.toString(ZDT_NY, conv));
    }

    @Test
    public void testToMap() {
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        String zdtStr = ZDT_NY.format(DateTimeFormatter.ISO_ZONED_DATE_TIME);
        Map<String, Object> map = ZonedDateTimeConversions.toMap(ZDT_NY, conv);
        assertNotNull(map);
        assertEquals(1, map.size());
        assertEquals(zdtStr, map.get(MapConversions.ZONED_DATE_TIME));
    }

    /** Verify that a {@code null} source causes a {@link NullPointerException}. */
    @Test(expected = NullPointerException.class)
    public void testNullInput() {
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        ZonedDateTimeConversions.toLong(null, conv);
    }

    /** Verify that passing an object of the wrong type throws {@link ClassCastException}. */
    @Test(expected = ClassCastException.class)
    public void testWrongTypeInput() {
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        ZonedDateTimeConversions.toLong("Not a ZonedDateTime", conv);
    }
}
