package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.*;

import static org.junit.Assert.*;

public class CalendarConversionsTest {

    /** Helper to build a Calendar in a given zone and epoch milli. */
    private static Calendar calendarOf(long epochMilli, ZoneId zone) {
        TimeZone tz = TimeZone.getTimeZone(zone);
        Calendar cal = Calendar.getInstance(tz);
        cal.clear();
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    /** Simple Converter using default options (system zone). */
    private static Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToLong() {
        long now = System.currentTimeMillis();
        Calendar cal = calendarOf(now, ZoneId.systemDefault());
        Long result = CalendarConversions.toLong(cal, defaultConverter());
        assertEquals(Long.valueOf(now), result);
    }

    @Test
    public void testToAtomicLong() {
        long now = System.currentTimeMillis();
        Calendar cal = calendarOf(now, ZoneId.systemDefault());
        AtomicLong result = CalendarConversions.toAtomicLong(cal, defaultConverter());
        assertEquals(now, result.get());
    }

    @Test
    public void testToDouble() {
        long now = System.currentTimeMillis();
        Calendar cal = calendarOf(now, ZoneId.systemDefault());
        double result = CalendarConversions.toDouble(cal, defaultConverter());
        assertEquals(now / 1000.0, result, 0.000001);
    }

    @Test
    public void testToBigDecimal() {
        long now = System.currentTimeMillis();
        Calendar cal = calendarOf(now, ZoneId.systemDefault());
        BigDecimal result = CalendarConversions.toBigDecimal(cal, defaultConverter());

        // BigDecimalConversions.GRAND is the divisor used in the implementation.
        // Verify that result * GRAND == epoch millis.
        BigDecimal multiplied = result.multiply(BigDecimalConversions.GRAND);
        assertEquals(BigDecimal.valueOf(now), multiplied);
    }

    @Test
    public void testToBigInteger() {
        long now = System.currentTimeMillis();
        Calendar cal = calendarOf(now, ZoneId.systemDefault());
        BigInteger result = CalendarConversions.toBigInteger(cal, defaultConverter());
        assertEquals(BigInteger.valueOf(now).multiply(BigInteger.valueOf(1_000_000L)), result);
    }

    @Test
    public void testToDateAndSqlDate() {
        long now = System.currentTimeMillis();
        Calendar cal = calendarOf(now, ZoneId.systemDefault());
        Date date = CalendarConversions.toDate(cal, defaultConverter());
        assertEquals(new Date(now), date);

        java.sql.Date sqlDate = CalendarConversions.toSqlDate(cal, defaultConverter());
        // sqlDate should represent the same local date as the calendar in its zone.
        LocalDate expected = cal.toInstant()
                .atZone(defaultConverter().getOptions().getZoneId())
                .toLocalDate();
        assertEquals(expected, sqlDate.toLocalDate());
    }

    @Test
    public void testToTimestamp() {
        long now = System.currentTimeMillis();
        Calendar cal = calendarOf(now, ZoneId.systemDefault());
        Timestamp ts = CalendarConversions.toTimestamp(cal, defaultConverter());
        assertEquals(now, ts.getTime());
    }

    @Test
    public void testToInstantAndZonedDateTime() {
        long now = System.currentTimeMillis();
        ZoneId zone = ZoneId.of("America/New_York");
        Calendar cal = calendarOf(now, zone);
        Instant instant = CalendarConversions.toInstant(cal, defaultConverter());
        assertEquals(cal.toInstant(), instant);

        ZonedDateTime zdt = CalendarConversions.toZonedDateTime(cal, defaultConverter());
        assertEquals(zone, zdt.getZone());
        assertEquals(instant, zdt.toInstant());
    }

    @Test
    public void testLocalDateTimeLocalDateLocalTime() {
        long now = System.currentTimeMillis();
        ZoneId zone = ZoneId.of("Europe/Paris");
        Calendar cal = calendarOf(now, zone);
        LocalDateTime ldt = CalendarConversions.toLocalDateTime(cal, defaultConverter());
        LocalDate ld = CalendarConversions.toLocalDate(cal, defaultConverter());
        LocalTime lt = CalendarConversions.toLocalTime(cal, defaultConverter());

        ZonedDateTime zdt = cal.toInstant().atZone(zone);
        assertEquals(zdt.toLocalDateTime(), ldt);
        assertEquals(zdt.toLocalDate(), ld);
        assertEquals(zdt.toLocalTime(), lt);
    }

    @Test
    public void testCloneCreatesIndependentCopy() {
        Calendar original = calendarOf(123456789L, ZoneId.of("UTC"));
        Calendar clone = CalendarConversions.clone(original, defaultConverter());

        assertNotSame(original, clone);
        assertEquals(original.getTimeInMillis(), clone.getTimeInMillis());
        assertEquals(original.getTimeZone().getID(), clone.getTimeZone().getID());

        // Mutate clone and verify original unchanged.
        clone.add(Calendar.MILLISECOND, 1000);
        assertNotEquals(original.getTimeInMillis(), clone.getTimeInMillis());
    }

    @Test
    public void testCreateFactoryMethod() {
        long epoch = 9876543210L;
        ZoneId zone = ZoneId.of("UTC");
        Calendar created = CalendarConversions.create(epoch, defaultConverter());

        assertEquals(epoch, created.getTimeInMillis());
        // The zone used by create() comes from ConverterOptions; defaultOptions uses system zone.
        // We only assert that the instant matches.
    }

    @Test
    public void testYearMonthAndMonthDay() {
        Calendar cal = calendarOf(0L, ZoneId.of("UTC")); // 1970-01-01
        Year year = CalendarConversions.toYear(cal, defaultConverter());
        YearMonth ym = CalendarConversions.toYearMonth(cal, defaultConverter());
        MonthDay md = CalendarConversions.toMonthDay(cal, defaultConverter());

        assertEquals(1970, year.getValue());
        assertEquals(YearMonth.of(1970, 1), ym);
        assertEquals(MonthDay.of(1, 1), md);
    }

    @Test
    public void testToStringWithOffsetZone() {
        // Use a GMT+02:00 offset which becomes a ZoneOffset instance.
        ZoneId offsetZone = ZoneOffset.ofHours(2);
        Calendar cal = calendarOf(1609459200123L, offsetZone); // 2021-01-01T00:00:00.123Z
        String result = CalendarConversions.toString(cal, defaultConverter());

        // Expected pattern: yyyy-MM-dd'T'HH:mm:ss[.fraction]XXX
        DateTimeFormatter parser = new DateTimeFormatterBuilder()
                .appendPattern("yyyy-MM-dd'T'HH:mm:ss")
                .optionalStart()
                .appendFraction(ChronoField.NANO_OF_SECOND, 0, 9, true)
                .optionalEnd()
                .appendPattern("XXX")
                .toFormatter();

        ZonedDateTime parsed = ZonedDateTime.parse(result, parser);
        assertEquals(offsetZone, parsed.getOffset());
        assertEquals(2021, parsed.getYear());
        assertEquals(1, parsed.getMonthValue());
        assertEquals(1, parsed.getDayOfMonth());
        assertEquals(0, parsed.getHour());
        assertEquals(0, parsed.getMinute());
        assertEquals(0, parsed.getSecond());
        // fraction 123 ms -> 123_000_000 nanoseconds
        assertEquals(123_000_000, parsed.getNano());
    }

    @Test
    public void testToStringWithRegionZoneAndAbbreviationMapping() {
        // Use an abbreviation that maps to a region zone, e.g., "EST" -> "America/New_York"
        // Ensure the abbreviation exists in DateUtilities.ABBREVIATION_TO_TIMEZONE
        // If not present, the test falls back to using the original zone.
        String abbreviation = "EST";
        String mapped = DateUtilities.ABBREVIATION_TO_TIMEZONE.get(abbreviation);
        ZoneId zone = (mapped != null) ? ZoneId.of(mapped) : ZoneId.of(abbreviation);

        Calendar cal = calendarOf(1609459200000L, zone); // 2021-01-01T00:00:00Z
        String result = CalendarConversions.toString(cal, defaultConverter());

        // Expected pattern: yyyy-MM-dd'T'HH:mm:ss[.fraction]XXX[VV]
        DateTimeFormatter parser = new DateTimeFormatterBuilder()
                .appendPattern("yyyy-MM-dd'T'HH:mm:ss")
                .optionalStart()
                .appendFraction(ChronoField.NANO_OF_SECOND, 0, 9, true)
                .optionalEnd()
                .appendPattern("XXX'['VV']'")
                .toFormatter();

        ZonedDateTime parsed = ZonedDateTime.parse(result, parser);
        ZoneId expectedZone = (mapped != null) ? ZoneId.of(mapped) : zone;
        assertEquals(expectedZone, parsed.getZone());
        assertEquals(2021, parsed.getYear());
        assertEquals(1, parsed.getMonthValue());
        assertEquals(1, parsed.getDayOfMonth());
    }

    @Test
    public void testToMapContainsCalendarKey() {
        Calendar cal = calendarOf(12345L, ZoneId.of("UTC"));
        Map<String, Object> map = CalendarConversions.toMap(cal, defaultConverter());
        assertTrue(map.containsKey(MapConversions.CALENDAR));
        assertEquals(CalendarConversions.toString(cal, defaultConverter()), map.get(MapConversions.CALENDAR));
    }

    @Test
    public void testOffsetDateTimeConversion() {
        ZoneId zone = ZoneOffset.ofHoursMinutes(5, 30); // +05:30
        Calendar cal = calendarOf(1622505600000L, zone); // 2021-06-01T00:00:00Z
        OffsetDateTime odt = CalendarConversions.toOffsetDateTime(cal, defaultConverter());

        OffsetDateTime expected = cal.toInstant().atOffset(ZoneOffset.ofTotalSeconds(cal.getTimeZone().getOffset(cal.getTimeInMillis()) / 1000));
        assertEquals(expected, odt);
    }
}
