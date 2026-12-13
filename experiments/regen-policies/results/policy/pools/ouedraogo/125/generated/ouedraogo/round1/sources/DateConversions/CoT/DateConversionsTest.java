package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DateConversionsTest {

    /** Helper that creates a Converter with the default options (system default zone). */
    private static Converter createDefaultConverter() {
        // ConverterOptions is part of the library; we assume it has a public no‑arg constructor.
        // The default instance will use the JVM default ZoneId which is fine for our deterministic checks
        // because we always obtain the zone from the same Converter instance.
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    /** A fixed instant used across many tests – 2021‑01‑01T00:00:00.123Z */
    private static final long FIXED_EPOCH_MILLIS = 1609459200123L;
    private static final Date FIXED_DATE = new Date(FIXED_EPOCH_MILLIS);
    private static final java.sql.Date FIXED_SQL_DATE = new java.sql.Date(FIXED_EPOCH_MILLIS);

    /* ----------------------------------------------------------------------
     *  List of public (package‑private) static methods in DateConversions
     * ---------------------------------------------------------------------- */
    // static ZonedDateTime toZonedDateTime(Object from, Converter converter)
    // static long          toLong(Object from, Converter converter)
    // static double        toDouble(Object from, Converter converter)
    // static java.sql.Date toSqlDate(Object from, Converter converter)
    // static Date          toDate(Object from, Converter converter)
    // static Timestamp     toTimestamp(Object from, Converter converter)
    // static Calendar      toCalendar(Object from, Converter converter)
    // static BigDecimal    toBigDecimal(Object from, Converter converter)
    // static Instant       toInstant(Object from, Converter converter)
    // static OffsetDateTime toOffsetDateTime(Object from, Converter converter)
    // static LocalDateTime toLocalDateTime(Object from, Converter converter)
    // static LocalDate     toLocalDate(Object from, Converter converter)
    // static LocalTime     toLocalTime(Object from, Converter converter)
    // static BigInteger    toBigInteger(Object from, Converter converter)
    // static AtomicLong    toAtomicLong(Object from, Converter converter)
    // static String        sqlDateToString(Object from, Converter converter)
    // static String        toString(Object from, Converter converter)
    // static Map<String,Object> toMap(Object from, Converter converter)

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testToZonedDateTime() {
        Converter conv = createDefaultConverter();
        ZoneId zone = conv.getOptions().getZoneId();

        ZonedDateTime expected = Instant.ofEpochMilli(FIXED_DATE.getTime()).atZone(zone);
        ZonedDateTime actual = DateConversions.toZonedDateTime(FIXED_DATE, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLong() {
        Converter conv = createDefaultConverter();
        long actual = DateConversions.toLong(FIXED_DATE, conv);
        assertEquals(FIXED_EPOCH_MILLIS, actual);
    }

    @Test
    public void testToDouble() {
        Converter conv = createDefaultConverter();
        double actual = DateConversions.toDouble(FIXED_DATE, conv);
        assertEquals(FIXED_EPOCH_MILLIS / 1000.0, actual, 0.000001);
    }

    @Test
    public void testToSqlDate() {
        Converter conv = createDefaultConverter();
        java.sql.Date sqlDate = DateConversions.toSqlDate(FIXED_DATE, conv);
        assertEquals(FIXED_EPOCH_MILLIS, sqlDate.getTime());
    }

    @Test
    public void testToDate() {
        Converter conv = createDefaultConverter();
        Date date = DateConversions.toDate(FIXED_DATE, conv);
        assertEquals(FIXED_EPOCH_MILLIS, date.getTime());
    }

    @Test
    public void testToTimestamp() {
        Converter conv = createDefaultConverter();
        Timestamp ts = DateConversions.toTimestamp(FIXED_DATE, conv);
        assertEquals(FIXED_EPOCH_MILLIS, ts.getTime());
    }

    @Test
    public void testToCalendar() {
        Converter conv = createDefaultConverter();
        Calendar cal = DateConversions.toCalendar(FIXED_DATE, conv);
        assertEquals(FIXED_EPOCH_MILLIS, cal.getTimeInMillis());
    }

    @Test
    public void testToBigDecimal() {
        Converter conv = createDefaultConverter();
        BigDecimal bd = DateConversions.toBigDecimal(FIXED_DATE, conv);
        assertNotNull(bd);
        // The conversion divides by BigDecimalConversions.GRAND (scale 9, rounding DOWN).
        // We verify that multiplying back by 1000 (the assumed divisor) yields the original millis,
        // allowing for truncation of fractional part.
        BigDecimal reconstructed = bd.multiply(BigDecimal.valueOf(1000));
        assertEquals(FIXED_EPOCH_MILLIS, reconstructed.setScale(0, RoundingMode.DOWN).longValue());
        assertEquals(9, bd.scale());
    }

    @Test
    public void testToInstantWithUtilDate() {
        Converter conv = createDefaultConverter();
        Instant instant = DateConversions.toInstant(FIXED_DATE, conv);
        assertEquals(FIXED_EPOCH_MILLIS, instant.toEpochMilli());
    }

    @Test
    public void testToInstantWithSqlDate() {
        Converter conv = createDefaultConverter();
        // java.sql.Date is a subclass of java.util.Date – the method creates a new java.util.Date
        // to avoid the sql‑date‑specific toInstant implementation.
        Instant instant = DateConversions.toInstant(FIXED_SQL_DATE, conv);
        assertEquals(FIXED_EPOCH_MILLIS, instant.toEpochMilli());
    }

    @Test
    public void testToOffsetDateTime() {
        Converter conv = createDefaultConverter();
        ZoneId zone = conv.getOptions().getZoneId();

        OffsetDateTime expected = DateConversions.toInstant(FIXED_DATE, conv)
                .atZone(zone).toOffsetDateTime();
        OffsetDateTime actual = DateConversions.toOffsetDateTime(FIXED_DATE, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDateTime() {
        Converter conv = createDefaultConverter();
        LocalDateTime expected = DateConversions.toZonedDateTime(FIXED_DATE, conv).toLocalDateTime();
        LocalDateTime actual = DateConversions.toLocalDateTime(FIXED_DATE, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDate() {
        Converter conv = createDefaultConverter();
        LocalDate expected = DateConversions.toZonedDateTime(FIXED_DATE, conv).toLocalDate();
        LocalDate actual = DateConversions.toLocalDate(FIXED_DATE, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalTime() {
        Converter conv = createDefaultConverter();
        LocalTime expected = DateConversions.toZonedDateTime(FIXED_DATE, conv).toLocalTime();
        LocalTime actual = DateConversions.toLocalTime(FIXED_DATE, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigInteger() {
        Converter conv = createDefaultConverter();
        BigInteger bi = DateConversions.toBigInteger(FIXED_DATE, conv);
        assertNotNull(bi);
        // Verify that the BigInteger corresponds to the epoch milli value (InstantConversions
        // converts an Instant to a BigInteger representing the epoch millis).
        assertEquals(BigInteger.valueOf(FIXED_EPOCH_MILLIS), bi);
    }

    @Test
    public void testToAtomicLong() {
        Converter conv = createDefaultConverter();
        AtomicLong al = DateConversions.toAtomicLong(FIXED_DATE, conv);
        assertEquals(FIXED_EPOCH_MILLIS, al.get());
    }

    @Test
    public void testSqlDateToString() {
        Converter conv = createDefaultConverter();
        String expected = DateConversions.toString(new Date(FIXED_SQL_DATE.getTime()), conv);
        String actual = DateConversions.sqlDateToString(FIXED_SQL_DATE, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToStringFormatting() {
        Converter conv = createDefaultConverter();
        ZoneId zone = conv.getOptions().getZoneId();

        ZonedDateTime zdt = FIXED_DATE.toInstant().atZone(zone);
        DateTimeFormatter fmt = new DateTimeFormatterBuilder()
                .appendPattern("yyyy-MM-dd'T'HH:mm:ss.SSS")
                .appendOffset("+HH:MM", "Z")
                .toFormatter();

        String expected = zdt.format(fmt);
        String actual = DateConversions.toString(FIXED_DATE, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        Converter conv = createDefaultConverter();
        Map<String, Object> map = DateConversions.toMap(FIXED_DATE, conv);
        assertNotNull(map);
        assertEquals(4, map.size());

        ZoneId zone = conv.getOptions().getZoneId();
        ZonedDateTime zdt = DateConversions.toZonedDateTime(FIXED_DATE, conv);

        assertEquals(zdt.toLocalDate().toString(), map.get(MapConversions.DATE));
        assertEquals(zdt.toLocalTime().toString(), map.get(MapConversions.TIME));
        assertEquals(zone.toString(), map.get(MapConversions.ZONE));
        assertEquals(FIXED_EPOCH_MILLIS, map.get(MapConversions.EPOCH_MILLIS));
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case & exception tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullInput() {
        Converter conv = createDefaultConverter();
        DateConversions.toZonedDateTime(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInput() {
        Converter conv = createDefaultConverter();
        DateConversions.toLong(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_NullInput() {
        Converter conv = createDefaultConverter();
        DateConversions.toDouble(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToSqlDate_NullInput() {
        Converter conv = createDefaultConverter();
        DateConversions.toSqlDate(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToDate_NullInput() {
        Converter conv = createDefaultConverter();
        DateConversions.toDate(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToTimestamp_NullInput() {
        Converter conv = createDefaultConverter();
        DateConversions.toTimestamp(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendar_NullInput() {
        Converter conv = createDefaultConverter();
        DateConversions.toCalendar(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullInput() {
        Converter conv = createDefaultConverter();
        DateConversions.toBigDecimal(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToInstant_NullInput() {
        Converter conv = createDefaultConverter();
        DateConversions.toInstant(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToOffsetDateTime_NullInput() {
        Converter conv = createDefaultConverter();
        DateConversions.toOffsetDateTime(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDateTime_NullInput() {
        Converter conv = createDefaultConverter();
        DateConversions.toLocalDateTime(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDate_NullInput() {
        Converter conv = createDefaultConverter();
        DateConversions.toLocalDate(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTime_NullInput() {
        Converter conv = createDefaultConverter();
        DateConversions.toLocalTime(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullInput() {
        Converter conv = createDefaultConverter();
        DateConversions.toBigInteger(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_NullInput() {
        Converter conv = createDefaultConverter();
        DateConversions.toAtomicLong(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testSqlDateToString_NullInput() {
        Converter conv = createDefaultConverter();
        DateConversions.sqlDateToString(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullInput() {
        Converter conv = createDefaultConverter();
        DateConversions.toString(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput() {
        Converter conv = createDefaultConverter();
        DateConversions.toMap(null, conv);
    }

    /** Verify that passing an object that is not a java.util.Date causes a ClassCastException. */
    @Test(expected = ClassCastException.class)
    public void testToLong_WithWrongType() {
        Converter conv = createDefaultConverter();
        DateConversions.toLong("not a date", conv);
    }

    /** Verify that a java.sql.Date is handled correctly by toInstant (branch where instance‑of is true). */
    @Test
    public void testToInstant_SqlDateBranch() {
        Converter conv = createDefaultConverter();
        Instant instant = DateConversions.toInstant(FIXED_SQL_DATE, conv);
        assertEquals(FIXED_EPOCH_MILLIS, instant.toEpochMilli());
    }
}
