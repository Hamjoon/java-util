package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DateConversionsTest {

    /* ----------------------------------------------------------------------
     * Helper to build a Converter with the system default ZoneId.
     * ---------------------------------------------------------------------- */
    private static Converter buildConverter() {
        // ConverterOptions is part of the library; we rely on its public no‑arg ctor.
        // The default zone is the JVM default zone, which is fine for our tests.
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    /* ----------------------------------------------------------------------
     * toZonedDateTime
     * ---------------------------------------------------------------------- */
    @Test
    public void testToZonedDateTime() {
        Date now = new Date();
        Converter conv = buildConverter();

        ZonedDateTime zdt = DateConversions.toZonedDateTime(now, conv);

        assertEquals(now.toInstant(), zdt.toInstant());
        assertEquals(conv.getOptions().getZoneId(), zdt.getZone());
    }

    /* ----------------------------------------------------------------------
     * toLong
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLong() {
        Date date = new Date(1_234_567_890L);
        Converter conv = buildConverter();

        long result = DateConversions.toLong(date, conv);
        assertEquals(date.getTime(), result);
    }

    /* ----------------------------------------------------------------------
     * toDouble
     * ---------------------------------------------------------------------- */
    @Test
    public void testToDouble() {
        Date date = new Date(1_500L); // 1.5 seconds
        Converter conv = buildConverter();

        double d = DateConversions.toDouble(date, conv);
        assertEquals(1.5, d, 0.000_001);
    }

    /* ----------------------------------------------------------------------
     * toSqlDate
     * ---------------------------------------------------------------------- */
    @Test
    public void testToSqlDate() {
        Date date = new Date(9_876_543_210L);
        Converter conv = buildConverter();

        java.sql.Date sqlDate = DateConversions.toSqlDate(date, conv);
        assertEquals(date.getTime(), sqlDate.getTime());
    }

    /* ----------------------------------------------------------------------
     * toDate
     * ---------------------------------------------------------------------- */
    @Test
    public void testToDate() {
        Date src = new Date(123_456L);
        Converter conv = buildConverter();

        Date dst = DateConversions.toDate(src, conv);
        assertEquals(src.getTime(), dst.getTime());
    }

    /* ----------------------------------------------------------------------
     * toTimestamp
     * ---------------------------------------------------------------------- */
    @Test
    public void testToTimestamp() {
        Date src = new Date(555_555L);
        Converter conv = buildConverter();

        Timestamp ts = DateConversions.toTimestamp(src, conv);
        assertEquals(src.getTime(), ts.getTime());
    }

    /* ----------------------------------------------------------------------
     * toCalendar
     * ---------------------------------------------------------------------- */
    @Test
    public void testToCalendar() {
        Date src = new Date(2_000_000L);
        Converter conv = buildConverter();

        Calendar cal = DateConversions.toCalendar(src, conv);
        assertEquals(src.getTime(), cal.getTimeInMillis());
    }

    /* ----------------------------------------------------------------------
     * toBigDecimal
     * ---------------------------------------------------------------------- */
    @Test
    public void testToBigDecimal() {
        Date src = new Date(1_234_567_890L);
        Converter conv = buildConverter();

        // The library divides by BigDecimalConversions.GRAND (10⁹) with scale 9.
        BigDecimal expected = new BigDecimal(src.getTime())
                .divide(new BigDecimal(1_000_000_000L), 9, RoundingMode.DOWN);

        BigDecimal actual = DateConversions.toBigDecimal(src, conv);
        assertEquals(expected, actual);
        assertEquals(9, actual.scale());
    }

    /* ----------------------------------------------------------------------
     * toInstant – java.util.Date
     * ---------------------------------------------------------------------- */
    @Test
    public void testToInstantFromUtilDate() {
        Date src = new Date(3_000_000L);
        Converter conv = buildConverter();

        Instant instant = DateConversions.toInstant(src, conv);
        assertEquals(src.toInstant(), instant);
    }

    /* ----------------------------------------------------------------------
     * toInstant – java.sql.Date
     * ---------------------------------------------------------------------- */
    @Test
    public void testToInstantFromSqlDate() {
        java.sql.Date src = new java.sql.Date(4_000_000L);
        Converter conv = buildConverter();

        Instant instant = DateConversions.toInstant(src, conv);
        // The implementation creates a java.util.Date internally.
        assertEquals(new Date(src.getTime()).toInstant(), instant);
    }

    /* ----------------------------------------------------------------------
     * toOffsetDateTime
     * ---------------------------------------------------------------------- */
    @Test
    public void testToOffsetDateTime() {
        Date src = new Date(5_555_555L);
        Converter conv = buildConverter();

        OffsetDateTime odt = DateConversions.toOffsetDateTime(src, conv);
        Instant expectedInstant = src.toInstant();
        ZoneId zone = conv.getOptions().getZoneId();

        assertEquals(expectedInstant, odt.toInstant());
        assertEquals(zone.getRules().getOffset(expectedInstant), odt.getOffset());
    }

    /* ----------------------------------------------------------------------
     * toLocalDateTime
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLocalDateTime() {
        Date src = new Date(7_777_777L);
        Converter conv = buildConverter();

        LocalDateTime ldt = DateConversions.toLocalDateTime(src, conv);
        ZonedDateTime zdt = DateConversions.toZonedDateTime(src, conv);
        assertEquals(zdt.toLocalDateTime(), ldt);
    }

    /* ----------------------------------------------------------------------
     * toLocalDate
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLocalDate() {
        Date src = new Date(8_888_888L);
        Converter conv = buildConverter();

        LocalDate ld = DateConversions.toLocalDate(src, conv);
        ZonedDateTime zdt = DateConversions.toZonedDateTime(src, conv);
        assertEquals(zdt.toLocalDate(), ld);
    }

    /* ----------------------------------------------------------------------
     * toLocalTime
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLocalTime() {
        Date src = new Date(9_999_999L);
        Converter conv = buildConverter();

        LocalTime lt = DateConversions.toLocalTime(src, conv);
        ZonedDateTime zdt = DateConversions.toZonedDateTime(src, conv);
        assertEquals(zdt.toLocalTime(), lt);
    }

    /* ----------------------------------------------------------------------
     * toBigInteger
     * ---------------------------------------------------------------------- */
    @Test
    public void testToBigInteger() {
        Date src = new Date(12_345_678L);
        Converter conv = buildConverter();

        // The exact conversion is delegated to InstantConversions; we only verify
        // that the result is consistent with the underlying Instant.
        BigInteger bi = DateConversions.toBigInteger(src, conv);
        Instant instant = src.toInstant();

        // InstantConversions typically returns the epoch seconds multiplied by 1_000_000_000
        // plus the nanos part. Re‑create that logic here for verification.
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(instant.getNano()));
        assertEquals(expected, bi);
    }

    /* ----------------------------------------------------------------------
     * toAtomicLong
     * ---------------------------------------------------------------------- */
    @Test
    public void testToAtomicLong() {
        Date src = new Date(66_666L);
        Converter conv = buildConverter();

        AtomicLong al = DateConversions.toAtomicLong(src, conv);
        assertEquals(src.getTime(), al.get());
    }

    /* ----------------------------------------------------------------------
     * sqlDateToString
     * ---------------------------------------------------------------------- */
    @Test
    public void testSqlDateToString() {
        java.sql.Date sqlDate = new java.sql.Date(1_234_567L);
        Converter conv = buildConverter();

        String result = DateConversions.sqlDateToString(sqlDate, conv);
        // The format is ISO‑8601 with milliseconds and zone offset.
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXXXX");
        String expected = ZonedDateTime.ofInstant(sqlDate.toInstant(), conv.getOptions().getZoneId())
                .format(fmt);
        assertEquals(expected, result);
    }

    /* ----------------------------------------------------------------------
     * toString
     * ---------------------------------------------------------------------- */
    @Test
    public void testToStringFormatting() {
        // Use a fixed instant to make the test deterministic.
        Instant fixed = Instant.parse("2023-03-15T12:34:56.123456789Z");
        Date src = Date.from(fixed);
        Converter conv = buildConverter();

        String formatted = DateConversions.toString(src, conv);

        // Regex: yyyy-MM-dd'T'HH:mm:ss.SSS+hh:mm or Z
        assertThat(formatted, matchesPattern("^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}[+-]\\d{2}:\\d{2}$"));
        // Verify that the milliseconds part matches the source instant.
        String millisPart = formatted.substring(formatted.length() - 9, formatted.length() - 6);
        assertEquals(String.format("%03d", fixed.toEpochMilli() % 1000), millisPart);
    }

    /* ----------------------------------------------------------------------
     * toMap
     * ---------------------------------------------------------------------- */
    @Test
    public void testToMap() {
        Date src = new Date(10_000_000L);
        Converter conv = buildConverter();

        Map<String, Object> map = DateConversions.toMap(src, conv);

        assertEquals(4, map.size());

        ZonedDateTime zdt = DateConversions.toZonedDateTime(src, conv);
        assertEquals(zdt.toLocalDate().toString(), map.get(MapConversions.DATE));
        assertEquals(zdt.toLocalTime().toString(), map.get(MapConversions.TIME));
        assertEquals(conv.getOptions().getZoneId().toString(), map.get(MapConversions.ZONE));
        assertEquals(src.getTime(), map.get(MapConversions.EPOCH_MILLIS));
    }
}
