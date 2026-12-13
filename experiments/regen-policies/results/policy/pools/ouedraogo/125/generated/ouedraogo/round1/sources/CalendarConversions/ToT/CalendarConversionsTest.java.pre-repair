package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CalendarConversionsTest {

    /* ---------------------------------------------------------------------- */
    /* Helper methods                                                         */
    /* ---------------------------------------------------------------------- */

    /**
     * Creates a {@link Calendar} set to the given epoch milliseconds and
     * configured with the supplied {@link TimeZone}.
     */
    private static Calendar calendarOf(long epochMilli, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.clear();
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    /**
     * Returns a default {@link Converter} instance.  The constructor of
     * {@link Converter} requires a {@link ConverterOptions} object; the
     * default options contain the system default time‑zone, which is sufficient
     * for the tests that do not depend on a specific zone.
     */
    private static Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for toZonedDateTime                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToZonedDateTime_Simple() {
        long epoch = 1_600_000_000_000L; // 2020‑09‑13T12:26:40Z
        Calendar cal = calendarOf(epoch, TimeZone.getTimeZone("UTC"));
        ZonedDateTime zdt = CalendarConversions.toZonedDateTime(cal, defaultConverter());

        assertEquals(Instant.ofEpochMilli(epoch), zdt.toInstant());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
    }

    @Test
    public void testToZonedDateTime_WithOffsetZone() {
        long epoch = 1_600_000_000_000L;
        TimeZone tz = TimeZone.getTimeZone("America/New_York"); // UTC‑05:00 (or -04 in DST)
        Calendar cal = calendarOf(epoch, tz);
        ZonedDateTime zdt = CalendarConversions.toZonedDateTime(cal, defaultConverter());

        assertEquals(Instant.ofEpochMilli(epoch), zdt.toInstant());
        assertEquals(tz.toZoneId(), zdt.getZone());
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for toLong                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToLong() {
        long epoch = System.currentTimeMillis();
        Calendar cal = calendarOf(epoch, TimeZone.getDefault());
        Long result = CalendarConversions.toLong(cal, defaultConverter());

        assertEquals(Long.valueOf(epoch), result);
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for toDouble                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToDouble() {
        long epoch = 1_234_567_890L; // milliseconds
        Calendar cal = calendarOf(epoch, TimeZone.getDefault());
        double expected = epoch / 1000.0;
        assertEquals(expected, CalendarConversions.toDouble(cal, defaultConverter()), 0.0);
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for toDate                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToDate() {
        long epoch = 0L;
        Calendar cal = calendarOf(epoch, TimeZone.getDefault());
        Date date = CalendarConversions.toDate(cal, defaultConverter());

        assertEquals(new Date(epoch), date);
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for toSqlDate                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToSqlDate() {
        long epoch = 1_555_555_555_555L;
        Calendar cal = calendarOf(epoch, TimeZone.getDefault());
        java.sql.Date sqlDate = CalendarConversions.toSqlDate(cal, defaultConverter());

        assertEquals(new java.sql.Date(epoch), sqlDate);
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for toTimestamp                                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToTimestamp() {
        long epoch = 1_600_123_456_789L;
        Calendar cal = calendarOf(epoch, TimeZone.getDefault());
        Timestamp ts = CalendarConversions.toTimestamp(cal, defaultConverter());

        assertEquals(epoch, ts.getTime());
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for toAtomicLong                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToAtomicLong() {
        long epoch = 9_876_543_210L;
        Calendar cal = calendarOf(epoch, TimeZone.getDefault());
        AtomicLong al = CalendarConversions.toAtomicLong(cal, defaultConverter());

        assertEquals(epoch, al.get());
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for toInstant                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToInstant() {
        long epoch = 1_234_567_890_123L;
        Calendar cal = calendarOf(epoch, TimeZone.getDefault());
        Instant instant = CalendarConversions.toInstant(cal, defaultConverter());

        assertEquals(Instant.ofEpochMilli(epoch), instant);
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for toLocalDateTime, toLocalDate, toLocalTime                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testLocalDateTimeConversions() {
        long epoch = 1_600_000_000_000L; // 2020‑09‑13T12:26:40Z
        Calendar cal = calendarOf(epoch, TimeZone.getTimeZone("Europe/Paris"));
        ZonedDateTime zdt = CalendarConversions.toZonedDateTime(cal, defaultConverter());

        assertEquals(zdt.toLocalDateTime(),
                CalendarConversions.toLocalDateTime(cal, defaultConverter()));
        assertEquals(zdt.toLocalDate(),
                CalendarConversions.toLocalDate(cal, defaultConverter()));
        assertEquals(zdt.toLocalTime(),
                CalendarConversions.toLocalTime(cal, defaultConverter()));
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for toBigDecimal                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToBigDecimal() {
        long epoch = 1_600_000_000_000L;
        Calendar cal = calendarOf(epoch, TimeZone.getDefault());

        // BigDecimalConversions.GRAND is a public constant – use it directly.
        BigDecimal expected = new BigDecimal(epoch).divide(BigDecimalConversions.GRAND);
        BigDecimal actual = CalendarConversions.toBigDecimal(cal, defaultConverter());

        assertEquals(0, expected.compareTo(actual));
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for toBigInteger                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToBigInteger() {
        long epoch = 123_456L;
        Calendar cal = calendarOf(epoch, TimeZone.getDefault());

        BigInteger expected = BigInteger.valueOf(epoch * 1_000_000L);
        BigInteger actual = CalendarConversions.toBigInteger(cal, defaultConverter());

        assertEquals(expected, actual);
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for clone (deep copy)                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCloneIndependence() {
        Calendar original = calendarOf(1_600_000_000_000L, TimeZone.getDefault());
        Calendar copy = CalendarConversions.clone(original, defaultConverter());

        assertNotSame(original, copy);
        assertEquals(original.getTimeInMillis(), copy.getTimeInMillis());

        // Mutate original – copy must stay unchanged.
        original.setTimeInMillis(0L);
        assertEquals(0L, original.getTimeInMillis());
        assertEquals(1_600_000_000_000L, copy.getTimeInMillis());
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for create                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCreateUsesConverterTimeZone() {
        // Build a Converter whose options specify a non‑default zone.
        ConverterOptions opts = new ConverterOptions();
        opts.setTimeZone(TimeZone.getTimeZone("Asia/Tokyo"));
        Converter conv = new Converter(opts);

        long epoch = 1_600_000_000_000L;
        Calendar cal = CalendarConversions.create(epoch, conv);

        assertEquals(epoch, cal.getTimeInMillis());
        assertEquals(TimeZone.getTimeZone("Asia/Tokyo"), cal.getTimeZone());
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for toString (delegates to DateConversions)                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToStringMatchesDateConversions() {
        long epoch = 1_600_000_123_456L;
        Calendar cal = calendarOf(epoch, TimeZone.getDefault());

        String expected = DateConversions.toString(cal.getTime(), defaultConverter());
        String actual = CalendarConversions.toString(cal, defaultConverter());

        assertEquals(expected, actual);
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for toOffsetDateTime                                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToOffsetDateTime() {
        long epoch = 1_600_000_000_000L;
        TimeZone tz = TimeZone.getTimeZone("America/Los_Angeles"); // UTC‑08:00 /‑07:00
        Calendar cal = calendarOf(epoch, tz);

        OffsetDateTime odt = CalendarConversions.toOffsetDateTime(cal, defaultConverter());

        // Expected offset in seconds
        int offsetSeconds = tz.getOffset(epoch) / 1000;
        OffsetDateTime expected = Instant.ofEpochMilli(epoch).atOffset(ZoneOffset.ofTotalSeconds(offsetSeconds));

        assertEquals(expected, odt);
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for toMap                                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToMapStructureAndValues() {
        // 2020‑09‑13 15:45:30.123 in a specific zone
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Europe/Berlin"));
        cal.clear();
        cal.set(2020, Calendar.SEPTEMBER, 13, 15, 45, 30);
        cal.set(Calendar.MILLISECOND, 123);

        Map<String, Object> map = CalendarConversions.toMap(cal, defaultConverter());

        // Verify keys
        assertThat(map.keySet(), containsInAnyOrder(
                MapConversions.DATE,
                MapConversions.TIME,
                MapConversions.ZONE,
                MapConversions.EPOCH_MILLIS));

        // Verify values
        String expectedDate = LocalDate.of(2020, 9, 13).toString();
        String expectedTime = LocalTime.of(15, 45, 30, 123_000_000).toString(); // nanos = ms * 1_000_000
        String expectedZone = cal.getTimeZone().toZoneId().toString();
        Long expectedEpoch = cal.getTimeInMillis();

        assertEquals(expectedDate, map.get(MapConversions.DATE));
        assertEquals(expectedTime, map.get(MapConversions.TIME));
        assertEquals(expectedZone, map.get(MapConversions.ZONE));
        assertEquals(expectedEpoch, map.get(MapConversions.EPOCH_MILLIS));
    }

    /* ---------------------------------------------------------------------- */
    /* Error handling – null arguments                                         */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_Null() {
        CalendarConversions.toZonedDateTime(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_Null() {
        CalendarConversions.toLong(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testClone_Null() {
        CalendarConversions.clone(null, defaultConverter());
    }

    // Additional null‑argument tests can be added similarly for other methods,
    // but the pattern is the same – a NPE is expected because the implementation
    // casts the argument to Calendar without checks.
}
