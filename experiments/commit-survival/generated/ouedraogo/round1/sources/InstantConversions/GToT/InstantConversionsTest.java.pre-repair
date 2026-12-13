package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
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
import static org.hamcrest.Matchers.*;

public class InstantConversionsTest {

    /* -------------------------------------------------------------
     * Helper – a very small stub of ConverterOptions that lets us
     * control the ZoneId and TimeZone returned by a real Converter.
     * ------------------------------------------------------------- */
    private static final class StubOptions extends ConverterOptions {
        private final ZoneId zoneId;
        private final TimeZone timeZone;

        StubOptions(ZoneId zoneId, TimeZone timeZone) {
            this.zoneId = zoneId;
            this.timeZone = timeZone;
        }

        @Override
        public ZoneId getZoneId() {
            return zoneId;
        }

        @Override
        public TimeZone getTimeZone() {
            return timeZone;
        }
    }

    /** Creates a real {@link Converter} whose options return the supplied
     *  zone information.  The converter itself is never used for any
     *  conversion – only its {@code getOptions()} method is required by
     *  {@link InstantConversions}. */
    private static Converter converterWith(ZoneId zoneId, TimeZone timeZone) {
        return new Converter(new StubOptions(zoneId, timeZone));
    }

    /** A reusable Instant that contains both a non‑zero epoch second
     *  and a non‑zero nanosecond part. */
    private static final Instant SAMPLE_INSTANT =
            Instant.ofEpochSecond(1_609_459_200L, 123_456_789); // 2021‑01‑01T00:00:00.123456789Z

    /* ------------------------------------------------------------------
     * 1.  toMap – basic functionality & edge cases (epoch, negative epoch)
     * ------------------------------------------------------------------ */
    @Test
    public void testToMapBasic() {
        Map<String, Object> map = InstantConversions.toMap(SAMPLE_INSTANT,
                converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));

        assertThat(map, allOf(
                hasEntry("seconds", SAMPLE_INSTANT.getEpochSecond()),
                hasEntry("nanos", SAMPLE_INSTANT.getNano())
        ));
    }

    @Test
    public void testToMapEpochZero() {
        Instant epoch = Instant.ofEpochSecond(0L, 0);
        Map<String, Object> map = InstantConversions.toMap(epoch,
                converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));

        assertEquals(0L, map.get("seconds"));
        assertEquals(0, map.get("nanos"));
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWithWrongType() {
        InstantConversions.toMap("not an instant", converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));
    }

    /* -------------------------------------------------------------
     * 2.  toZonedDateTime – respects the ConverterOptions zoneId
     * ------------------------------------------------------------- */
    @Test
    public void testToZonedDateTimeUsesZoneId() {
        ZoneId paris = ZoneId.of("Europe/Paris");
        Converter conv = converterWith(paris, TimeZone.getTimeZone("Europe/Paris"));
        ZonedDateTime zdt = InstantConversions.toZonedDateTime(SAMPLE_INSTANT, conv);

        assertEquals(paris, zdt.getZone());
        assertEquals(SAMPLE_INSTANT.atZone(paris), zdt);
    }

    /* -------------------------------------------------------------
     * 3.  toOffsetDateTime – respects the ConverterOptions TimeZone
     * ------------------------------------------------------------- */
    @Test
    public void testToOffsetDateTimeUsesTimeZone() {
        TimeZone tz = TimeZone.getTimeZone("America/New_York"); // UTC‑05 or UTC‑04 depending on DST
        Converter conv = converterWith(ZoneId.of("UTC"), tz);

        OffsetDateTime odt = InstantConversions.toOffsetDateTime(SAMPLE_INSTANT, conv);
        ZoneOffset expected = ZoneOffset.ofTotalSeconds(tz.getOffset(SAMPLE_INSTANT.toEpochMilli()) / 1000);

        assertEquals(expected, odt.getOffset());
        assertEquals(SAMPLE_INSTANT.atOffset(expected), odt);
    }

    /* -------------------------------------------------------------
     * 4.  toLong – epoch milli conversion
     * ------------------------------------------------------------- */
    @Test
    public void testToLong() {
        long expected = SAMPLE_INSTANT.toEpochMilli();
        long actual = InstantConversions.toLong(SAMPLE_INSTANT,
                converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));
        assertEquals(expected, actual);
    }

    @Test
    public void testToLongNegativeInstant() {
        Instant beforeEpoch = Instant.ofEpochSecond(-10, 500_000_000);
        long expected = beforeEpoch.toEpochMilli();
        long actual = InstantConversions.toLong(beforeEpoch,
                converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));
        assertEquals(expected, actual);
    }

    /* -------------------------------------------------------------
     * 5.  toDouble – seconds + nanos as a double
     * ------------------------------------------------------------- */
    @Test
    public void testToDouble() {
        double expected = BigDecimalConversions
                .secondsAndNanosToDouble(SAMPLE_INSTANT.getEpochSecond(), SAMPLE_INSTANT.getNano())
                .doubleValue();

        double actual = InstantConversions.toDouble(SAMPLE_INSTANT,
                converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));

        assertEquals(expected, actual, 0.0);
    }

    @Test
    public void testToDoubleLargeNanos() {
        Instant i = Instant.ofEpochSecond(10, 999_999_999);
        double expected = BigDecimalConversions
                .secondsAndNanosToDouble(i.getEpochSecond(), i.getNano())
                .doubleValue();

        double actual = InstantConversions.toDouble(i,
                converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));

        assertEquals(expected, actual, 0.0);
    }

    /* -------------------------------------------------------------
     * 6.  toAtomicLong – wrapper around toLong
     * ------------------------------------------------------------- */
    @Test
    public void testToAtomicLong() {
        AtomicLong atomic = InstantConversions.toAtomicLong(SAMPLE_INSTANT,
                converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));

        assertEquals(SAMPLE_INSTANT.toEpochMilli(), atomic.get());
    }

    /* -------------------------------------------------------------
     * 7.  toTimestamp – uses Timestamp.from(Instant)
     * ------------------------------------------------------------- */
    @Test
    public void testToTimestamp() {
        Timestamp ts = InstantConversions.toTimestamp(SAMPLE_INSTANT,
                converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));

        assertEquals(Timestamp.from(SAMPLE_INSTANT), ts);
    }

    /* -------------------------------------------------------------
     * 8.  toSqlDate – milliseconds -> java.sql.Date
     * ------------------------------------------------------------- */
    @Test
    public void testToSqlDate() {
        java.sql.Date sqlDate = InstantConversions.toSqlDate(SAMPLE_INSTANT,
                converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));

        assertEquals(new java.sql.Date(SAMPLE_INSTANT.toEpochMilli()), sqlDate);
    }

    /* -------------------------------------------------------------
     * 9.  toDate – java.util.Date
     * ------------------------------------------------------------- */
    @Test
    public void testToDate() {
        Date date = InstantConversions.toDate(SAMPLE_INSTANT,
                converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));

        assertEquals(new Date(SAMPLE_INSTANT.toEpochMilli()), date);
    }

    /* -------------------------------------------------------------
     * 10. toCalendar – delegated to CalendarConversions.create
     * ------------------------------------------------------------- */
    @Test
    public void testToCalendar() {
        Calendar cal = InstantConversions.toCalendar(SAMPLE_INSTANT,
                converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));

        assertEquals(SAMPLE_INSTANT.toEpochMilli(), cal.getTimeInMillis());
    }

    /* -------------------------------------------------------------
     * 11. toBigInteger – seconds * 1_000_000_000 + nanos
     * ------------------------------------------------------------- */
    @Test
    public void testToBigInteger() {
        BigInteger expected = BigInteger.valueOf(SAMPLE_INSTANT.getEpochSecond())
                .multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(SAMPLE_INSTANT.getNano()));

        BigInteger actual = InstantConversions.toBigInteger(SAMPLE_INSTANT,
                converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));

        assertEquals(expected, actual);
    }

    @Test
    public void testToBigIntegerNegativeInstant() {
        Instant i = Instant.ofEpochSecond(-5, 250_000_000);
        BigInteger expected = BigInteger.valueOf(i.getEpochSecond())
                .multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(i.getNano()));

        BigInteger actual = InstantConversions.toBigInteger(i,
                converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));

        assertEquals(expected, actual);
    }

    /* -------------------------------------------------------------
     * 12. toBigDecimal – same conversion as toDouble but returns BigDecimal
     * ------------------------------------------------------------- */
    @Test
    public void testToBigDecimal() {
        BigDecimal expected = BigDecimalConversions
                .secondsAndNanosToDouble(SAMPLE_INSTANT.getEpochSecond(), SAMPLE_INSTANT.getNano());

        BigDecimal actual = InstantConversions.toBigDecimal(SAMPLE_INSTANT,
                converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));

        assertEquals(0, expected.compareTo(actual));
    }

    /* -------------------------------------------------------------
     * 13. toLocalDateTime – derived from toZonedDateTime
     * ------------------------------------------------------------- */
    @Test
    public void testToLocalDateTime() {
        ZoneId zone = ZoneId.of("Asia/Tokyo");
        Converter conv = converterWith(zone, TimeZone.getTimeZone("Asia/Tokyo"));
        LocalDateTime ldt = InstantConversions.toLocalDateTime(SAMPLE_INSTANT, conv);

        assertEquals(SAMPLE_INSTANT.atZone(zone).toLocalDateTime(), ldt);
    }

    /* -------------------------------------------------------------
     * 14. toLocalDate – derived from toZonedDateTime
     * ------------------------------------------------------------- */
    @Test
    public void testToLocalDate() {
        ZoneId zone = ZoneId.of("Australia/Sydney");
        Converter conv = converterWith(zone, TimeZone.getTimeZone("Australia/Sydney"));
        LocalDate ld = InstantConversions.toLocalDate(SAMPLE_INSTANT, conv);

        assertEquals(SAMPLE_INSTANT.atZone(zone).toLocalDate(), ld);
    }

    /* -------------------------------------------------------------
     * 15. toLocalTime – derived from toZonedDateTime
     * ------------------------------------------------------------- */
    @Test
    public void testToLocalTime() {
        ZoneId zone = ZoneId.of("Europe/London");
        Converter conv = converterWith(zone, TimeZone.getTimeZone("Europe/London"));
        LocalTime lt = InstantConversions.toLocalTime(SAMPLE_INSTANT, conv);

        assertEquals(SAMPLE_INSTANT.atZone(zone).toLocalTime(), lt);
    }

    /* -------------------------------------------------------------
     * 16. Null handling – all methods should throw NPE when
     *     the source object is null (they cast without checks)
     * ------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testToMapNull() {
        InstantConversions.toMap(null, converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTimeNull() {
        InstantConversions.toZonedDateTime(null, converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));
    }

    @Test(expected = NullPointerException.class)
    public void testToOffsetDateTimeNull() {
        InstantConversions.toOffsetDateTime(null, converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));
    }

    @Test(expected = NullPointerException.class)
    public void testToLongNull() {
        InstantConversions.toLong(null, converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));
    }

    @Test(expected = NullPointerException.class)
    public void testToDoubleNull() {
        InstantConversions.toDouble(null, converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLongNull() {
        InstantConversions.toAtomicLong(null, converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));
    }

    @Test(expected = NullPointerException.class)
    public void testToTimestampNull() {
        InstantConversions.toTimestamp(null, converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));
    }

    @Test(expected = NullPointerException.class)
    public void testToSqlDateNull() {
        InstantConversions.toSqlDate(null, converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));
    }

    @Test(expected = NullPointerException.class)
    public void testToDateNull() {
        InstantConversions.toDate(null, converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendarNull() {
        InstantConversions.toCalendar(null, converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));
    }

    @Test(expected = NullPointerException.class)
    public void testToBigIntegerNull() {
        InstantConversions.toBigInteger(null, converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimalNull() {
        InstantConversions.toBigDecimal(null, converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDateTimeNull() {
        InstantConversions.toLocalDateTime(null, converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDateNull() {
        InstantConversions.toLocalDate(null, converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTimeNull() {
        InstantConversions.toLocalTime(null, converterWith(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC")));
    }
}
