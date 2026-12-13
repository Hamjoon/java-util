package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ZonedDateTimeConversionsTest {

    /** ----------------------------------------------------------------------
     *  Helper to build a Converter whose options contain the supplied ZoneId.
     *  The library’s ConverterOptions class is not shown, but in the real
     *  library it provides `setZoneId(ZoneId)` and `setTimeZone(TimeZone)`.
     *  ---------------------------------------------------------------------- */
    private static Converter createConverter(ZoneId zoneId) {
        ConverterOptions options = new ConverterOptions();
        options.setZoneId(zoneId);
        // Calendar and other legacy APIs use java.util.TimeZone
        options.setTimeZone(TimeZone.getTimeZone(zoneId));
        return new Converter(options);
    }

    /** ----------------------------------------------------------------------
     *  1. toLong – basic conversion
     *  ---------------------------------------------------------------------- */
    @Test
    public void testToLong_basic() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_600_000_000_000L), ZoneOffset.UTC);
        Converter converter = createConverter(ZoneOffset.UTC);
        long result = ZonedDateTimeConversions.toLong(zdt, converter);
        assertEquals(1_600_000_000_000L, result);
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_nullFrom() {
        Converter converter = createConverter(ZoneOffset.UTC);
        ZonedDateTimeConversions.toLong(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_nullConverter() {
        ZonedDateTime zdt = ZonedDateTime.now();
        ZonedDateTimeConversions.toLong(zdt, null);
    }

    /** ----------------------------------------------------------------------
     *  2. toDouble – delegate to InstantConversions (expected to be epoch milli as double)
     *  ---------------------------------------------------------------------- */
    @Test
    public void testToDouble_basic() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(123456789L), ZoneId.of("Europe/Paris"));
        Converter converter = createConverter(ZoneId.of("Europe/Paris"));
        double d = ZonedDateTimeConversions.toDouble(zdt, converter);
        assertEquals(123456789.0, d, 0.0);
    }

    /** ----------------------------------------------------------------------
     *  3. toInstant – simple extraction
     *  ---------------------------------------------------------------------- */
    @Test
    public void testToInstant_basic() {
        Instant instant = Instant.now();
        ZonedDateTime zdt = instant.atZone(ZoneId.systemDefault());
        Converter converter = createConverter(ZoneId.systemDefault());
        assertEquals(instant, ZonedDateTimeConversions.toInstant(zdt, converter));
    }

    /** ----------------------------------------------------------------------
     *  4. toLocalDateTime – zone conversion
     *  ---------------------------------------------------------------------- */
    @Test
    public void testToLocalDateTime_zoneShift() {
        // 2022‑01‑01T12:00Z → America/New_York should be 2022‑01‑01T07:00‑05:00 (same instant)
        ZonedDateTime utc = ZonedDateTime.of(LocalDateTime.of(2022, 1, 1, 12, 0), ZoneOffset.UTC);
        Converter converter = createConverter(ZoneId.of("America/New_York"));
        LocalDateTime ldt = ZonedDateTimeConversions.toLocalDateTime(utc, converter);
        assertEquals(LocalDateTime.of(2022, 1, 1, 7, 0), ldt);
    }

    /** ----------------------------------------------------------------------
     *  5. toLocalDate – zone conversion edge (date roll‑over)
     *  ---------------------------------------------------------------------- */
    @Test
    public void testToLocalDate_rollover() {
        // 2022‑12‑31T23:30‑05:00 → UTC becomes 2023‑01‑01T04:30Z (date changes)
        ZonedDateTime source = ZonedDateTime.of(LocalDateTime.of(2022, 12, 31, 23, 30), ZoneId.of("America/New_York"));
        Converter converter = createConverter(ZoneOffset.UTC);
        LocalDate ld = ZonedDateTimeConversions.toLocalDate(source, converter);
        assertEquals(LocalDate.of(2023, 1, 1), ld);
    }

    /** ----------------------------------------------------------------------
     *  6. toLocalTime – zone conversion edge (time roll‑over)
     *  ---------------------------------------------------------------------- */
    @Test
    public void testToLocalTime_rollover() {
        // Same moment as above, but we look at the time part in UTC
        ZonedDateTime source = ZonedDateTime.of(LocalDateTime.of(2022, 12, 31, 23, 30), ZoneId.of("America/New_York"));
        Converter converter = createConverter(ZoneOffset.UTC);
        LocalTime lt = ZonedDateTimeConversions.toLocalTime(source, converter);
        assertEquals(LocalTime.of(4, 30), lt);
    }

    /** ----------------------------------------------------------------------
     *  7. toOffsetDateTime – straightforward conversion
     *  ---------------------------------------------------------------------- */
    @Test
    public void testToOffsetDateTime_basic() {
        ZonedDateTime zdt = ZonedDateTime.of(LocalDateTime.of(2021, 5, 15, 10, 20), ZoneId.of("Europe/Berlin"));
        Converter converter = createConverter(ZoneId.of("Europe/Berlin"));
        OffsetDateTime odt = ZonedDateTimeConversions.toOffsetDateTime(zdt, converter);
        assertEquals(zdt.toOffsetDateTime(), odt);
    }

    /** ----------------------------------------------------------------------
     *  8. toAtomicLong – wraps the long value
     *  ---------------------------------------------------------------------- */
    @Test
    public void testToAtomicLong_basic() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(987654321L), ZoneId.of("UTC"));
        Converter converter = createConverter(ZoneId.of("UTC"));
        AtomicLong al = ZonedDateTimeConversions.toAtomicLong(zdt, converter);
        assertEquals(987654321L, al.get());
    }

    /** ----------------------------------------------------------------------
     *  9. toTimestamp – converts to java.sql.Timestamp
     *  ---------------------------------------------------------------------- */
    @Test
    public void testToTimestamp_basic() {
        Instant instant = Instant.parse("2020-02-29T12:34:56.789Z");
        ZonedDateTime zdt = instant.atZone(ZoneId.of("UTC"));
        Converter converter = createConverter(ZoneId.of("UTC"));
        Timestamp ts = ZonedDateTimeConversions.toTimestamp(zdt, converter);
        assertEquals(Timestamp.from(instant), ts);
    }

    /** ----------------------------------------------------------------------
     * 10. toCalendar – respects ConverterOptions.timeZone
     *  ---------------------------------------------------------------------- */
    @Test
    public void testToCalendar_timeZoneRespected() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_600_000_000_000L), ZoneId.of("UTC"));
        ZoneId targetZone = ZoneId.of("Asia/Tokyo");
        Converter converter = createConverter(targetZone);
        Calendar cal = ZonedDateTimeConversions.toCalendar(zdt, converter);

        // Calendar should be set to the same instant but with the target TimeZone
        assertEquals(TimeZone.getTimeZone(targetZone), cal.getTimeZone());
        assertEquals(1_600_000_000_000L, cal.getTimeInMillis());
    }

    /** ----------------------------------------------------------------------
     * 11. toSqlDate – epoch‑millis based java.sql.Date
     *  ---------------------------------------------------------------------- */
    @Test
    public void testToSqlDate_basic() {
        long epoch = 1_234_567_890_123L;
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneId.of("UTC"));
        Converter converter = createConverter(ZoneId.of("UTC"));
        java.sql.Date sqlDate = ZonedDateTimeConversions.toSqlDate(zdt, converter);
        assertEquals(epoch, sqlDate.getTime());
    }

    /** ----------------------------------------------------------------------
     * 12. toDate – java.util.Date
     *  ---------------------------------------------------------------------- */
    @Test
    public void testToDate_basic() {
        long epoch = 2_000_000_000_000L;
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneId.of("UTC"));
        Converter converter = createConverter(ZoneId.of("UTC"));
        Date date = ZonedDateTimeConversions.toDate(zdt, converter);
        assertEquals(epoch, date.getTime());
    }

    /** ----------------------------------------------------------------------
     * 13. toBigInteger – delegating to InstantConversions (expect epoch‑millis)
     *  ---------------------------------------------------------------------- */
    @Test
    public void testToBigInteger_basic() {
        long epoch = 123_456_789L;
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneId.of("UTC"));
        Converter converter = createConverter(ZoneId.of("UTC"));
        BigInteger bi = ZonedDateTimeConversions.toBigInteger(zdt, converter);
        assertEquals(BigInteger.valueOf(epoch), bi);
    }

    /** ----------------------------------------------------------------------
     * 14. toBigDecimal – delegating to InstantConversions (expect epoch‑millis as decimal)
     *  ---------------------------------------------------------------------- */
    @Test
    public void testToBigDecimal_basic() {
        long epoch = 987_654_321L;
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneId.of("UTC"));
        Converter converter = createConverter(ZoneId.of("UTC"));
        BigDecimal bd = ZonedDateTimeConversions.toBigDecimal(zdt, converter);
        assertEquals(BigDecimal.valueOf(epoch), bd);
    }

    /** ----------------------------------------------------------------------
     * 15. toString – ISO‑8601 format
     *  ---------------------------------------------------------------------- */
    @Test
    public void testToString_isoFormat() {
        ZonedDateTime zdt = ZonedDateTime.of(LocalDateTime.of(2021, 12, 31, 23, 59, 59), ZoneId.of("Europe/London"));
        Converter converter = createConverter(ZoneId.of("Europe/London"));
        String s = ZonedDateTimeConversions.toString(zdt, converter);
        assertEquals(zdt.format(DateTimeFormatter.ISO_DATE_TIME), s);
    }

    /** ----------------------------------------------------------------------
     * 16. toMap – map contains DATE, TIME and ZONE keys with correct values
     *  ---------------------------------------------------------------------- */
    @Test
    public void testToMap_contents() {
        ZonedDateTime zdt = ZonedDateTime.of(
                LocalDate.of(2022, 8, 15),
                LocalTime.of(13, 45, 30, 123_000_000),
                ZoneId.of("America/Los_Angeles"));
        Converter converter = createConverter(ZoneId.of("America/Los_Angeles"));
        Map<String, Object> map = ZonedDateTimeConversions.toMap(zdt, converter);

        assertThat(map, allOf(
                hasEntry(MapConversions.DATE, "2022-08-15"),
                hasEntry(MapConversions.TIME, "13:45:30.123"),
                hasEntry(MapConversions.ZONE, "America/Los_Angeles")
        ));
        // Verify map implementation is CompactMap (insertion‑order preserving)
        assertTrue(map instanceof CompactMap);
    }

    /** ----------------------------------------------------------------------
     *  Edge‑case: Passing a non‑ZonedDateTime object (ClassCastException)
     *  ---------------------------------------------------------------------- */
    @Test(expected = ClassCastException.class)
    public void testToLong_wrongType() {
        Converter converter = createConverter(ZoneOffset.UTC);
        ZonedDateTimeConversions.toLong("not a ZonedDateTime", converter);
    }

    /** ----------------------------------------------------------------------
     *  Edge‑case: Null zone in ConverterOptions – expect NPE when zone is accessed
     *  ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testToLocalDate_nullZoneInOptions() {
        // Build options with a null ZoneId
        ConverterOptions options = new ConverterOptions();
        options.setZoneId(null);               // deliberately null
        options.setTimeZone(TimeZone.getDefault());
        Converter converter = new Converter(options);
        ZonedDateTime zdt = ZonedDateTime.now();
        ZonedDateTimeConversions.toLocalDate(zdt, converter);
    }

    /** ----------------------------------------------------------------------
     *  Edge‑case: Very early instant (before epoch) – ensure sign handling
     *  ---------------------------------------------------------------------- */
    @Test
    public void testToLong_preEpoch() {
        Instant instant = Instant.parse("-0005-01-01T00:00:00Z"); // year 5 BC
        ZonedDateTime zdt = instant.atZone(ZoneOffset.UTC);
        Converter converter = createConverter(ZoneOffset.UTC);
        long epochMilli = ZonedDateTimeConversions.toLong(zdt, converter);
        assertEquals(instant.toEpochMilli(), epochMilli);
    }
}
