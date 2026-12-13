package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class InstantConversionsTest {

    /** Helper to create a Converter that returns the supplied ZoneId and TimeZone. */
    private static Converter createConverter(ZoneId zoneId, TimeZone timeZone) {
        // ConverterOptions is assumed to have a default constructor and setters for zoneId and timeZone.
        ConverterOptions options = new ConverterOptions();
        // The real library provides these setters – they are used here for the test.
        options.setZoneId(zoneId);
        options.setTimeZone(timeZone);
        return new Converter(options);
    }

    /** A reusable Instant used by many tests – 2023‑03‑25T12:34:56.123456789Z */
    private static final Instant SAMPLE_INSTANT = Instant.ofEpochSecond(
            1679746496L,               // epoch seconds for 2023‑03‑25T12:34:56Z
            123_456_789L);             // nanoseconds

    /** --------------------------------------------------------------------- */
    /** BASIC FUNCTIONALITY TESTS */
    /** --------------------------------------------------------------------- */

    @Test
    public void testToMap() {
        Converter conv = createConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        Map<String, Object> map = InstantConversions.toMap(SAMPLE_INSTANT, conv);
        assertEquals(2, map.size());
        assertEquals(SAMPLE_INSTANT.getEpochSecond(), map.get("seconds"));
        assertEquals(SAMPLE_INSTANT.getNano(), map.get("nanos"));
    }

    @Test
    public void testToZonedDateTime() {
        ZoneId zone = ZoneId.of("America/New_York");
        Converter conv = createConverter(zone, TimeZone.getTimeZone(zone));
        ZonedDateTime zdt = InstantConversions.toZonedDateTime(SAMPLE_INSTANT, conv);
        assertEquals(SAMPLE_INSTANT.atZone(zone), zdt);
    }

    @Test
    public void testToOffsetDateTime() {
        // Use a time zone with a non‑zero offset (e.g., Europe/Paris, +01:00 or +02:00 with DST)
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris");
        ZoneId zoneId = tz.toZoneId();
        Converter conv = createConverter(zoneId, tz);
        OffsetDateTime odt = InstantConversions.toOffsetDateTime(SAMPLE_INSTANT, conv);
        // Compute expected offset at the instant instant
        int totalSeconds = tz.getOffset(SAMPLE_INSTANT.toEpochMilli()) / 1000;
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(totalSeconds);
        assertEquals(SAMPLE_INSTANT.atOffset(expectedOffset), odt);
    }

    @Test
    public void testToLong() {
        Converter conv = createConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        long millis = InstantConversions.toLong(SAMPLE_INSTANT, conv);
        assertEquals(SAMPLE_INSTANT.toEpochMilli(), millis);
    }

    @Test
    public void testToDouble() {
        Converter conv = createConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        double d = InstantConversions.toDouble(SAMPLE_INSTANT, conv);
        double expected = SAMPLE_INSTANT.getEpochSecond() + SAMPLE_INSTANT.getNano() / 1_000_000_000d;
        assertEquals(expected, d, 1e-12);
    }

    @Test
    public void testToAtomicLong() {
        Converter conv = createConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        AtomicLong al = InstantConversions.toAtomicLong(SAMPLE_INSTANT, conv);
        assertEquals(SAMPLE_INSTANT.toEpochMilli(), al.get());
    }

    @Test
    public void testToTimestamp() {
        Converter conv = createConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        Timestamp ts = InstantConversions.toTimestamp(SAMPLE_INSTANT, conv);
        assertEquals(Timestamp.from(SAMPLE_INSTANT), ts);
    }

    @Test
    public void testToSqlDate() {
        Converter conv = createConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        java.sql.Date sqlDate = InstantConversions.toSqlDate(SAMPLE_INSTANT, conv);
        assertEquals(SAMPLE_INSTANT.toEpochMilli(), sqlDate.getTime());
    }

    @Test
    public void testToDate() {
        Converter conv = createConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        Date date = InstantConversions.toDate(SAMPLE_INSTANT, conv);
        assertEquals(SAMPLE_INSTANT.toEpochMilli(), date.getTime());
    }

    @Test
    public void testToCalendar() {
        Converter conv = createConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        Calendar cal = InstantConversions.toCalendar(SAMPLE_INSTANT, conv);
        assertEquals(SAMPLE_INSTANT.toEpochMilli(), cal.getTimeInMillis());
        // Calendar should be set to the same time zone supplied by the ConverterOptions
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
    }

    @Test
    public void testToBigInteger() {
        Converter conv = createConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        BigInteger bi = InstantConversions.toBigInteger(SAMPLE_INSTANT, conv);
        BigInteger expected = BigInteger.valueOf(SAMPLE_INSTANT.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(SAMPLE_INSTANT.getNano()));
        assertEquals(expected, bi);
    }

    @Test
    public void testToBigDecimal() {
        Converter conv = createConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        BigDecimal bd = InstantConversions.toBigDecimal(SAMPLE_INSTANT, conv);
        BigDecimal expected = BigDecimal.valueOf(SAMPLE_INSTANT.getEpochSecond())
                .add(BigDecimal.valueOf(SAMPLE_INSTANT.getNano()).divide(BigDecimal.valueOf(1_000_000_000L)));
        assertEquals(0, expected.compareTo(bd));
    }

    @Test
    public void testToLocalDateTime() {
        Converter conv = createConverter(ZoneId.of("Asia/Tokyo"), TimeZone.getTimeZone("Asia/Tokyo"));
        LocalDateTime ldt = InstantConversions.toLocalDateTime(SAMPLE_INSTANT, conv);
        assertEquals(SAMPLE_INSTANT.atZone(ZoneId.of("Asia/Tokyo")).toLocalDateTime(), ldt);
    }

    @Test
    public void testToLocalDate() {
        Converter conv = createConverter(ZoneId.of("Asia/Tokyo"), TimeZone.getTimeZone("Asia/Tokyo"));
        LocalDate ld = InstantConversions.toLocalDate(SAMPLE_INSTANT, conv);
        assertEquals(SAMPLE_INSTANT.atZone(ZoneId.of("Asia/Tokyo")).toLocalDate(), ld);
    }

    @Test
    public void testToLocalTime() {
        Converter conv = createConverter(ZoneId.of("Asia/Tokyo"), TimeZone.getTimeZone("Asia/Tokyo"));
        LocalTime lt = InstantConversions.toLocalTime(SAMPLE_INSTANT, conv);
        assertEquals(SAMPLE_INSTANT.atZone(ZoneId.of("Asia/Tokyo")).toLocalTime(), lt);
    }

    /** --------------------------------------------------------------------- */
    /** EDGE CASES AND EXCEPTION HANDLING */
    /** --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInstant() {
        Converter conv = createConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        InstantConversions.toMap(null, conv);
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WrongType() {
        Converter conv = createConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        InstantConversions.toMap("not an instant", conv);
    }

    @Test
    public void testToLong_EpochZero() {
        Instant epoch = Instant.EPOCH; // 1970‑01‑01T00:00:00Z
        Converter conv = createConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        assertEquals(0L, InstantConversions.toLong(epoch, conv));
    }

    @Test
    public void testToLong_NegativeInstant() {
        Instant beforeEpoch = Instant.ofEpochSecond(-10, -500_000_000); // -10.5 seconds
        Converter conv = createConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        long expected = beforeEpoch.toEpochMilli(); // should be -10500
        assertEquals(expected, InstantConversions.toLong(beforeEpoch, conv));
    }

    @Test
    public void testToDouble_MaxNanos() {
        Instant maxNanos = Instant.ofEpochSecond(1L, 999_999_999L);
        Converter conv = createConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        double d = InstantConversions.toDouble(maxNanos, conv);
        double expected = 1.0 + 0.999_999_999;
        assertEquals(expected, d, 1e-12);
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullInstant() {
        Converter conv = createConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        InstantConversions.toZonedDateTime(null, conv);
    }

    @Test(expected = ClassCastException.class)
    public void testToZonedDateTime_WrongType() {
        Converter conv = createConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        InstantConversions.toZonedDateTime(12345, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToOffsetDateTime_NullInstant() {
        Converter conv = createConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        InstantConversions.toOffsetDateTime(null, conv);
    }

    @Test
    public void testToOffsetDateTime_ZeroOffset() {
        TimeZone utc = TimeZone.getTimeZone("UTC");
        Converter conv = createConverter(ZoneOffset.UTC, utc);
        OffsetDateTime odt = InstantConversions.toOffsetDateTime(SAMPLE_INSTANT, conv);
        assertEquals(ZoneOffset.UTC, odt.getOffset());
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullInstant() {
        Converter conv = createConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        InstantConversions.toBigInteger(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullInstant() {
        Converter conv = createConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        InstantConversions.toBigDecimal(null, conv);
    }

    @Test
    public void testToLocalDateTime_Epoch() {
        Instant epoch = Instant.EPOCH;
        Converter conv = createConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));
        LocalDateTime ldt = InstantConversions.toLocalDateTime(epoch, conv);
        assertEquals(LocalDateTime.ofEpochSecond(0, 0, ZoneOffset.UTC), ldt);
    }

    @Test
    public void testToLocalDate_Epoch() {
        Instant epoch = Instant.EPOCH;
        Converter conv = createConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));
        LocalDate ld = InstantConversions.toLocalDate(epoch, conv);
        assertEquals(LocalDate.ofEpochDay(0), ld);
    }

    @Test
    public void testToLocalTime_Epoch() {
        Instant epoch = Instant.EPOCH;
        Converter conv = createConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));
        LocalTime lt = InstantConversions.toLocalTime(epoch, conv);
        assertEquals(LocalTime.MIDNIGHT, lt);
    }

    /** --------------------------------------------------------------------- */
    /** HELPERS */
    /** --------------------------------------------------------------------- */

    // The test class lives in the same package as InstantConversions,
    // allowing direct access to its package‑private static methods.
}
