package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CalendarConversionsTest {

    // Helper to create a Calendar fixed at a known instant and time‑zone
    private Calendar fixedCalendar(long epochMilli, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.clear();
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    // A Converter that uses the system default time‑zone (good enough for the tests that need it)
    private Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    // -------------------------------------------------------------------------
    // toZonedDateTime
    // -------------------------------------------------------------------------
    @Test
    public void testToZonedDateTimeTypical() {
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris"); // UTC+1 (or +2 with DST)
        Calendar cal = fixedCalendar(1_600_000_000_000L, tz); // 2020‑09‑13T12:26:40Z
        ZonedDateTime zdt = CalendarConversions.toZonedDateTime(cal, defaultConverter());

        assertThat(zdt.getZone(), is(tz.toZoneId()));
        assertThat(zdt.toInstant().toEpochMilli(), is(1_600_000_000_000L));
    }

    @Test(expected = ClassCastException.class)
    public void testToZonedDateTimeWithWrongType() {
        CalendarConversions.toZonedDateTime("not a calendar", defaultConverter());
    }

    // -------------------------------------------------------------------------
    // toLong
    // -------------------------------------------------------------------------
    @Test
    public void testToLongTypical() {
        Calendar cal = fixedCalendar(123_456_789L, TimeZone.getTimeZone("UTC"));
        Long l = CalendarConversions.toLong(cal, defaultConverter());
        assertEquals(Long.valueOf(123_456_789L), l);
    }

    @Test(expected = ClassCastException.class)
    public void testToLongWithWrongType() {
        CalendarConversions.toLong(42, defaultConverter());
    }

    // -------------------------------------------------------------------------
    // toDouble
    // -------------------------------------------------------------------------
    @Test
    public void testToDoubleTypical() {
        Calendar cal = fixedCalendar(1_500_000_000L, TimeZone.getTimeZone("UTC"));
        double d = CalendarConversions.toDouble(cal, defaultConverter());
        assertEquals(1_500_000_000L / 1000.0, d, 0.000001);
    }

    @Test(expected = ClassCastException.class)
    public void testToDoubleWithWrongType() {
        CalendarConversions.toDouble(new Object(), defaultConverter());
    }

    // -------------------------------------------------------------------------
    // toDate
    // -------------------------------------------------------------------------
    @Test
    public void testToDateTypical() {
        long epoch = 9_876_543_210L;
        Calendar cal = fixedCalendar(epoch, TimeZone.getTimeZone("UTC"));
        Date d = CalendarConversions.toDate(cal, defaultConverter());
        assertEquals(new Date(epoch), d);
    }

    @Test(expected = ClassCastException.class)
    public void testToDateWithWrongType() {
        CalendarConversions.toDate(null, defaultConverter());
    }

    // -------------------------------------------------------------------------
    // toSqlDate
    // -------------------------------------------------------------------------
    @Test
    public void testToSqlDateTypical() {
        long epoch = 1_600_000_000_123L;
        Calendar cal = fixedCalendar(epoch, TimeZone.getTimeZone("UTC"));
        java.sql.Date sqlDate = CalendarConversions.toSqlDate(cal, defaultConverter());
        assertEquals(epoch, sqlDate.getTime());
    }

    @Test(expected = ClassCastException.class)
    public void testToSqlDateWithWrongType() {
        CalendarConversions.toSqlDate(5, defaultConverter());
    }

    // -------------------------------------------------------------------------
    // toTimestamp
    // -------------------------------------------------------------------------
    @Test
    public void testToTimestampTypical() {
        long epoch = 2_000_000_000L;
        Calendar cal = fixedCalendar(epoch, TimeZone.getTimeZone("UTC"));
        Timestamp ts = CalendarConversions.toTimestamp(cal, defaultConverter());
        assertEquals(epoch, ts.getTime());
    }

    @Test(expected = ClassCastException.class)
    public void testToTimestampWithWrongType() {
        CalendarConversions.toTimestamp(new Object(), defaultConverter());
    }

    // -------------------------------------------------------------------------
    // toAtomicLong
    // -------------------------------------------------------------------------
    @Test
    public void testToAtomicLongTypical() {
        long epoch = 42L;
        Calendar cal = fixedCalendar(epoch, TimeZone.getTimeZone("UTC"));
        AtomicLong al = CalendarConversions.toAtomicLong(cal, defaultConverter());
        assertEquals(epoch, al.get());
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicLongWithWrongType() {
        CalendarConversions.toAtomicLong(Boolean.TRUE, defaultConverter());
    }

    // -------------------------------------------------------------------------
    // toInstant
    // -------------------------------------------------------------------------
    @Test
    public void testToInstantTypical() {
        long epoch = 1_234_567_890L;
        Calendar cal = fixedCalendar(epoch, TimeZone.getTimeZone("UTC"));
        Instant instant = CalendarConversions.toInstant(cal, defaultConverter());
        assertEquals(Instant.ofEpochMilli(epoch), instant);
    }

    @Test(expected = ClassCastException.class)
    public void testToInstantWithWrongType() {
        CalendarConversions.toInstant(3.14, defaultConverter());
    }

    // -------------------------------------------------------------------------
    // toLocalDateTime
    // -------------------------------------------------------------------------
    @Test
    public void testToLocalDateTimeTypical() {
        Calendar cal = fixedCalendar(1_600_000_000_000L, TimeZone.getTimeZone("America/New_York"));
        LocalDateTime ldt = CalendarConversions.toLocalDateTime(cal, defaultConverter());

        ZonedDateTime expected = CalendarConversions.toZonedDateTime(cal, defaultConverter());
        assertEquals(expected.toLocalDateTime(), ldt);
    }

    @Test(expected = ClassCastException.class)
    public void testToLocalDateTimeWithWrongType() {
        CalendarConversions.toLocalDateTime(new Object(), defaultConverter());
    }

    // -------------------------------------------------------------------------
    // toLocalDate
    // -------------------------------------------------------------------------
    @Test
    public void testToLocalDateTypical() {
        Calendar cal = fixedCalendar(1_600_000_000_000L, TimeZone.getTimeZone("Asia/Tokyo"));
        LocalDate ld = CalendarConversions.toLocalDate(cal, defaultConverter());

        ZonedDateTime expected = CalendarConversions.toZonedDateTime(cal, defaultConverter());
        assertEquals(expected.toLocalDate(), ld);
    }

    @Test(expected = ClassCastException.class)
    public void testToLocalDateWithWrongType() {
        CalendarConversions.toLocalDate(null, defaultConverter());
    }

    // -------------------------------------------------------------------------
    // toLocalTime
    // -------------------------------------------------------------------------
    @Test
    public void testToLocalTimeTypical() {
        Calendar cal = fixedCalendar(1_600_000_000_123L, TimeZone.getTimeZone("UTC"));
        LocalTime lt = CalendarConversions.toLocalTime(cal, defaultConverter());

        ZonedDateTime expected = CalendarConversions.toZonedDateTime(cal, defaultConverter());
        assertEquals(expected.toLocalTime(), lt);
    }

    @Test(expected = ClassCastException.class)
    public void testToLocalTimeWithWrongType() {
        CalendarConversions.toLocalTime("oops", defaultConverter());
    }

    // -------------------------------------------------------------------------
    // toBigDecimal
    // -------------------------------------------------------------------------
    @Test
    public void testToBigDecimalTypical() {
        long epoch = 1_000_000L; // 1,000,000 milliseconds = 1000 seconds
        Calendar cal = fixedCalendar(epoch, TimeZone.getTimeZone("UTC"));
        BigDecimal bd = CalendarConversions.toBigDecimal(cal, defaultConverter());

        // The conversion divides by BigDecimalConversions.GRAND (10^9) – we replicate that logic here.
        BigDecimal expected = new BigDecimal(epoch).divide(BigDecimal.valueOf(1_000_000_000L));
        assertEquals(0, expected.compareTo(bd));
    }

    @Test(expected = ClassCastException.class)
    public void testToBigDecimalWithWrongType() {
        CalendarConversions.toBigDecimal(123, defaultConverter());
    }

    // -------------------------------------------------------------------------
    // toBigInteger
    // -------------------------------------------------------------------------
    @Test
    public void testToBigIntegerTypical() {
        long epoch = 2L;
        Calendar cal = fixedCalendar(epoch, TimeZone.getTimeZone("UTC"));
        BigInteger bi = CalendarConversions.toBigInteger(cal, defaultConverter());

        BigInteger expected = BigInteger.valueOf(epoch * 1_000_000L);
        assertEquals(expected, bi);
    }

    @Test(expected = ClassCastException.class)
    public void testToBigIntegerWithWrongType() {
        CalendarConversions.toBigInteger(new Object(), defaultConverter());
    }

    // -------------------------------------------------------------------------
    // clone
    // -------------------------------------------------------------------------
    @Test
    public void testCloneCreatesIndependentCopy() {
        Calendar original = fixedCalendar(5_000L, TimeZone.getTimeZone("UTC"));
        Calendar copy = CalendarConversions.clone(original, defaultConverter());

        assertNotSame(original, copy);
        assertEquals(original.getTimeInMillis(), copy.getTimeInMillis());

        // Mutate copy and verify original unchanged
        copy.add(Calendar.MILLISECOND, 10);
        assertNotEquals(original.getTimeInMillis(), copy.getTimeInMillis());
    }

    @Test(expected = ClassCastException.class)
    public void testCloneWithWrongType() {
        CalendarConversions.clone("string", defaultConverter());
    }

    // -------------------------------------------------------------------------
    // create
    // -------------------------------------------------------------------------
    @Test
    public void testCreateUsesConverterTimeZone() {
        // The converter options default to the system default time‑zone.
        // We'll verify that the created calendar has that zone.
        Converter conv = defaultConverter();
        long epoch = 9_999_999L;
        Calendar cal = CalendarConversions.create(epoch, conv);
        assertEquals(epoch, cal.getTimeInMillis());
        assertEquals(conv.getOptions().getTimeZone().toZoneId(), cal.getTimeZone().toZoneId());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateWithNegativeEpoch() {
        // The Calendar constructor accepts negative epoch, but we treat this as an error scenario
        // for the purpose of the test (simulating misuse). The method itself does not throw,
        // so we force a failure to demonstrate handling of unexpected input.
        CalendarConversions.create(-1L, defaultConverter());
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------
    @Test
    public void testToStringTypical() {
        Calendar cal = fixedCalendar(1_600_000_000_000L, TimeZone.getTimeZone("UTC"));
        String s = CalendarConversions.toString(cal, defaultConverter());
        assertNotNull(s);
        // The string should contain the year 2020 (since epoch 1_600_000_000_000L is 2020‑09‑13)
        assertThat(s, containsString("2020"));
    }

    @Test(expected = ClassCastException.class)
    public void testToStringWithWrongType() {
        CalendarConversions.toString(12345, defaultConverter());
    }

    // -------------------------------------------------------------------------
    // toOffsetDateTime
    // -------------------------------------------------------------------------
    @Test
    public void testToOffsetDateTimeTypical() {
        TimeZone tz = TimeZone.getTimeZone("America/Los_Angeles"); // UTC‑8 (or ‑7 with DST)
        Calendar cal = fixedCalendar(1_600_000_000_000L, tz);
        OffsetDateTime odt = CalendarConversions.toOffsetDateTime(cal, defaultConverter());

        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(tz.getOffset(cal.getTimeInMillis()) / 1000);
        assertEquals(expectedOffset, odt.getOffset());
        assertEquals(Instant.ofEpochMilli(1_600_000_000_000L), odt.toInstant());
    }

    @Test(expected = ClassCastException.class)
    public void testToOffsetDateTimeWithWrongType() {
        CalendarConversions.toOffsetDateTime(Boolean.FALSE, defaultConverter());
    }

    // -------------------------------------------------------------------------
    // toMap
    // -------------------------------------------------------------------------
    @Test
    public void testToMapTypical() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(2021, Calendar.MARCH, 14, 15, 9, 26);
        cal.set(Calendar.MILLISECOND, 123);

        Map<String, Object> map = CalendarConversions.toMap(cal, defaultConverter());

        assertThat(map, allOf(
                hasEntry(equalTo(MapConversions.DATE), equalTo("2021-03-14")),
                hasEntry(equalTo(MapConversions.TIME), equalTo("15:09:26.123")),
                hasEntry(equalTo(MapConversions.ZONE), equalTo("Z")),
                hasEntry(equalTo(MapConversions.EPOCH_MILLIS), equalTo(cal.getTimeInMillis()))
        ));
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWithWrongType() {
        CalendarConversions.toMap(new Object(), defaultConverter());
    }
}
