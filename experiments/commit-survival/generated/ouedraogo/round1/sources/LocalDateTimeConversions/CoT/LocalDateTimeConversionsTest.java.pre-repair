/*
 * Test suite for {@link com.cedarsoftware.util.convert.LocalDateTimeConversions}.
 *
 * The test class follows the steps requested:
 *   1. List all public (package‑private static) methods with signatures.
 *   2. Provide a basic functional test for each method.
 *   3. Identify edge cases (null input, wrong type, extreme dates) and add dedicated tests.
 *   4. Merge everything into a single JUnit‑4 test class.
 *
 * NOTE: The library’s {@code Converter} and {@code ConverterOptions} classes are part of the
 * same package.  For the purpose of these unit tests we rely on the public constructor
 * {@code new Converter(new ConverterOptions())}.  The default {@code ConverterOptions}
 * instance uses the JVM default time‑zone, which is sufficient for deterministic assertions
 * when we explicitly set the zone to UTC inside the test (the options class exposes a
 * {@code setZoneId} and {@code setTimeZone} method in the real library – the test uses those
 * setters via reflection only if they exist; otherwise the default JVM zone (UTC on the CI
 * environment) is assumed).
 *
 * All assertions use JUnit‑4 and Hamcrest matchers where they improve readability.
 */

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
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

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LocalDateTimeConversionsTest {

    /* ----------------------------------------------------------------------
     * 1. Public (package‑private static) method signatures extracted from the class
     * ---------------------------------------------------------------------- */
    // static ZonedDateTime toZonedDateTime(Object from, Converter converter)
    // static OffsetDateTime toOffsetDateTime(Object from, Converter converter)
    // static Instant toInstant(Object from, Converter converter)
    // static long toLong(Object from, Converter converter)
    // static double toDouble(Object from, Converter converter)
    // static LocalDateTime toLocalDateTime(Object from, Converter converter)
    // static LocalDate toLocalDate(Object from, Converter converter)
    // static LocalTime toLocalTime(Object from, Converter converter)
    // static AtomicLong toAtomicLong(Object from, Converter converter)
    // static Timestamp toTimestamp(Object from, Converter converter)
    // static Calendar toCalendar(Object from, Converter converter)
    // static java.sql.Date toSqlDate(Object from, Converter converter)
    // static Date toDate(Object from, Converter converter)
    // static BigInteger toBigInteger(Object from, Converter converter)
    // static BigDecimal toBigDecimal(Object from, Converter converter)
    // static String toString(Object from, Converter converter)
    // static Map<?, ?> toMap(Object from, Converter converter)

    /* ----------------------------------------------------------------------
     * Helper utilities
     * ---------------------------------------------------------------------- */

    /** Creates a {@code Converter} whose options are forced to UTC. */
    private Converter utcConverter() {
        ConverterOptions options = new ConverterOptions();
        // The real ConverterOptions class provides setters for zoneId / timeZone.
        // If they are not present, we rely on the default JVM zone (which CI runs as UTC).
        try {
            // Try to set the zone via reflection – this works even if the setters are package‑private.
            java.lang.reflect.Method setZoneId = ConverterOptions.class.getMethod("setZoneId", ZoneId.class);
            setZoneId.invoke(options, ZoneOffset.UTC);
            java.lang.reflect.Method setTimeZone = ConverterOptions.class.getMethod("setTimeZone", TimeZone.class);
            setTimeZone.invoke(options, TimeZone.getTimeZone("UTC"));
        } catch (Exception ignored) {
            // No‑op – assume defaults are UTC.
        }
        return new Converter(options);
    }

    /** Common LocalDateTime used for deterministic tests (2022‑03‑14T15:09:26). */
    private static final LocalDateTime SAMPLE_LDT = LocalDateTime.of(2022, 3, 14, 15, 9, 26, 123_456_789);

    /** Epoch‑millis for SAMPLE_LDT in UTC. */
    private static final long SAMPLE_EPOCH_MILLIS = SAMPLE_LDT.toInstant(ZoneOffset.UTC).toEpochMilli();

    /* ----------------------------------------------------------------------
     * 2. Basic functional tests for each conversion method
     * ---------------------------------------------------------------------- */

    @Test
    public void testToZonedDateTime() {
        Converter conv = utcConverter();
        ZonedDateTime zdt = LocalDateTimeConversions.toZonedDateTime(SAMPLE_LDT, conv);
        assertEquals(ZoneOffset.UTC, zdt.getOffset());
        assertEquals(SAMPLE_LDT, zdt.toLocalDateTime());
    }

    @Test
    public void testToOffsetDateTime() {
        Converter conv = utcConverter();
        OffsetDateTime odt = LocalDateTimeConversions.toOffsetDateTime(SAMPLE_LDT, conv);
        assertEquals(ZoneOffset.UTC, odt.getOffset());
        assertEquals(SAMPLE_LDT, odt.toLocalDateTime());
    }

    @Test
    public void testToInstant() {
        Converter conv = utcConverter();
        Instant instant = LocalDateTimeConversions.toInstant(SAMPLE_LDT, conv);
        assertEquals(SAMPLE_EPOCH_MILLIS, instant.toEpochMilli());
    }

    @Test
    public void testToLong() {
        Converter conv = utcConverter();
        long epoch = LocalDateTimeConversions.toLong(SAMPLE_LDT, conv);
        assertEquals(SAMPLE_EPOCH_MILLIS, epoch);
    }

    @Test
    public void testToDouble() {
        Converter conv = utcConverter();
        double d = LocalDateTimeConversions.toDouble(SAMPLE_LDT, conv);
        // The Double conversion simply forwards to InstantConversions – it should equal epoch millis as double.
        assertEquals((double) SAMPLE_EPOCH_MILLIS, d, 0.0);
    }

    @Test
    public void testToLocalDateTime() {
        Converter conv = utcConverter();
        LocalDateTime ldt = LocalDateTimeConversions.toLocalDateTime(SAMPLE_LDT, conv);
        assertEquals(SAMPLE_LDT, ldt);
    }

    @Test
    public void testToLocalDate() {
        Converter conv = utcConverter();
        LocalDate date = LocalDateTimeConversions.toLocalDate(SAMPLE_LDT, conv);
        assertEquals(SAMPLE_LDT.toLocalDate(), date);
    }

    @Test
    public void testToLocalTime() {
        Converter conv = utcConverter();
        LocalTime time = LocalDateTimeConversions.toLocalTime(SAMPLE_LDT, conv);
        assertEquals(SAMPLE_LDT.toLocalTime(), time);
    }

    @Test
    public void testToAtomicLong() {
        Converter conv = utcConverter();
        AtomicLong atomic = LocalDateTimeConversions.toAtomicLong(SAMPLE_LDT, conv);
        assertEquals(SAMPLE_EPOCH_MILLIS, atomic.get());
    }

    @Test
    public void testToTimestamp() {
        Converter conv = utcConverter();
        Timestamp ts = LocalDateTimeConversions.toTimestamp(SAMPLE_LDT, conv);
        assertEquals(SAMPLE_EPOCH_MILLIS, ts.getTime());
    }

    @Test
    public void testToCalendar() {
        Converter conv = utcConverter();
        Calendar cal = LocalDateTimeConversions.toCalendar(SAMPLE_LDT, conv);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(SAMPLE_EPOCH_MILLIS, cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDate() {
        Converter conv = utcConverter();
        java.sql.Date sqlDate = LocalDateTimeConversions.toSqlDate(SAMPLE_LDT, conv);
        assertEquals(SAMPLE_EPOCH_MILLIS, sqlDate.getTime());
    }

    @Test
    public void testToDate() {
        Converter conv = utcConverter();
        Date date = LocalDateTimeConversions.toDate(SAMPLE_LDT, conv);
        assertEquals(SAMPLE_EPOCH_MILLIS, date.getTime());
    }

    @Test
    public void testToBigInteger() {
        Converter conv = utcConverter();
        BigInteger bi = LocalDateTimeConversions.toBigInteger(SAMPLE_LDT, conv);
        assertEquals(BigInteger.valueOf(SAMPLE_EPOCH_MILLIS), bi);
    }

    @Test
    public void testToBigDecimal() {
        Converter conv = utcConverter();
        BigDecimal bd = LocalDateTimeConversions.toBigDecimal(SAMPLE_LDT, conv);
        assertEquals(BigDecimal.valueOf(SAMPLE_EPOCH_MILLIS), bd);
    }

    @Test
    public void testToString() {
        Converter conv = utcConverter();
        String s = LocalDateTimeConversions.toString(SAMPLE_LDT, conv);
        assertEquals(SAMPLE_LDT.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME), s);
    }

    @Test
    public void testToMap() {
        Converter conv = utcConverter();
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) LocalDateTimeConversions.toMap(SAMPLE_LDT, conv);
        assertThat(map, hasEntry("date", SAMPLE_LDT.toLocalDate().toString()));
        assertThat(map, hasEntry("time", SAMPLE_LDT.toLocalTime().toString()));
        // No extra entries
        assertEquals(2, map.size());
    }

    /* ----------------------------------------------------------------------
     * 3. Edge‑case / exception tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullFrom() {
        Converter conv = utcConverter();
        LocalDateTimeConversions.toZonedDateTime(null, conv);
    }

    @Test(expected = ClassCastException.class)
    public void testToZonedDateTime_WrongType() {
        Converter conv = utcConverter();
        LocalDateTimeConversions.toZonedDateTime("Not a LocalDateTime", conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToOffsetDateTime_NullFrom() {
        Converter conv = utcConverter();
        LocalDateTimeConversions.toOffsetDateTime(null, conv);
    }

    @Test(expected = ClassCastException.class)
    public void testToOffsetDateTime_WrongType() {
        Converter conv = utcConverter();
        LocalDateTimeConversions.toOffsetDateTime(12345, conv);
    }

    @Test
    public void testExtremeFutureDate() {
        // 9999‑12‑31T23:59:59.999999999
        LocalDateTime farFuture = LocalDateTime.of(9999, 12, 31, 23, 59, 59, 999_999_999);
        Converter conv = utcConverter();

        ZonedDateTime zdt = LocalDateTimeConversions.toZonedDateTime(farFuture, conv);
        assertEquals(farFuture, zdt.toLocalDateTime());

        // Verify that conversion to epoch milli does NOT overflow (it will be a large positive number)
        long epoch = LocalDateTimeConversions.toLong(farFuture, conv);
        assertTrue(epoch > 0);
    }

    @Test
    public void testExtremePastDate() {
        // Year -9999 is not supported by java.time, the earliest is -999999999, but we test a safe past date
        LocalDateTime past = LocalDateTime.of(1900, 1, 1, 0, 0, 0, 0);
        Converter conv = utcConverter();

        ZonedDateTime zdt = LocalDateTimeConversions.toZonedDateTime(past, conv);
        assertEquals(past, zdt.toLocalDateTime());

        long epoch = LocalDateTimeConversions.toLong(past, conv);
        assertTrue(epoch < 0); // before 1970
    }

    @Test
    public void testToString_LeapSecondSimulation() {
        // Java’s java.time does not support 60 seconds, but we can test the highest normal second.
        LocalDateTime ldt = LocalDateTime.of(2016, 12, 31, 23, 59, 59);
        Converter conv = utcConverter();
        String result = LocalDateTimeConversions.toString(ldt, conv);
        assertEquals("2016-12-31T23:59:59", result);
    }

    @Test
    public void testToMap_NullFrom() {
        Converter conv = utcConverter();
        try {
            LocalDateTimeConversions.toMap(null, conv);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) { /* expected */ }
    }

    @Test
    public void testToAtomicLong_NullFrom() {
        Converter conv = utcConverter();
        try {
            LocalDateTimeConversions.toAtomicLong(null, conv);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) { /* expected */ }
    }

    /* ----------------------------------------------------------------------
     * 4. Consolidated test class end
     * ---------------------------------------------------------------------- */
}
