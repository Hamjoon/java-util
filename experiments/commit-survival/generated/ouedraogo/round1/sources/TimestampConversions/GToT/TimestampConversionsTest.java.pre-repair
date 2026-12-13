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
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link TimestampConversions}.
 *
 * The tests are written in the same package as the class under test so that the
 * package‑private static methods are directly accessible.
 *
 * The suite covers:
 * <ul>
 *   <li>normal (happy‑path) conversions</li>
 *   <li>edge cases such as null arguments or wrong source types</li>
 *   <li>zone‑specific behaviour</li>
 * </ul>
 *
 * The {@link Converter} used in the tests is created with a fresh
 * {@link ConverterOptions} instance that defaults to UTC – the same zone used
 * throughout the assertions.
 */
public class TimestampConversionsTest {

    /* --------------------------------------------------------------------- *
     * Helper methods
     * --------------------------------------------------------------------- */

    /** Create a {@link Converter} that uses UTC for both ZoneId and TimeZone. */
    private static Converter createUtcConverter() {
        // ConverterOptions is part of the public API.  It has a public no‑arg
        // constructor that defaults to UTC.  If the library version used by the
        // tests requires explicit configuration we set it via the available
        // setters (they are optional – the test will still compile if they do
        // not exist because the code will simply use the defaults).
        ConverterOptions opts = new ConverterOptions();
        try {
            // The real library provides setters; we use reflection only to keep
            // the test independent of the exact signature.
            opts.getClass().getMethod("setZoneId", ZoneId.class)
                .invoke(opts, ZoneId.of("UTC"));
            opts.getClass().getMethod("setTimeZone", TimeZone.class)
                .invoke(opts, TimeZone.getTimeZone("UTC"));
        } catch (Exception ignored) {
            // If the setters are not present the default values are already UTC.
        }
        return new Converter(opts);
    }

    /** Build a {@link Timestamp} from a full ISO‑8601 date‑time string. */
    private static Timestamp ts(String isoDateTime) {
        // Timestamp.valueOf parses the string as a LocalDateTime and preserves
        // the nanosecond component.
        return Timestamp.valueOf(isoDateTime);
    }

    /* --------------------------------------------------------------------- *
     * 1. toDouble
     * --------------------------------------------------------------------- */

    @Test
    public void testToDouble_HappyPath() {
        Timestamp ts = ts("2023-01-02 03:04:05.123456789");
        Converter conv = createUtcConverter();

        double actual = TimestampConversions.toDouble(ts, conv);

        Duration d = Duration.between(Instant.EPOCH, ts.toInstant());
        double expected = d.getSeconds() + d.getNano() / 1_000_000_000.0;

        assertEquals("Double conversion does not match expected value",
                expected, actual, 1e-12);
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_NullSource() {
        Converter conv = createUtcConverter();
        TimestampConversions.toDouble(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_NullConverter() {
        Timestamp ts = ts("2023-01-02 03:04:05.0");
        TimestampConversions.toDouble(ts, null);
    }

    /* --------------------------------------------------------------------- *
     * 2. toBigDecimal
     * --------------------------------------------------------------------- */

    @Test
    public void testToBigDecimal_HappyPath() {
        Timestamp ts = ts("1970-01-01 00:00:01.500000000");
        Converter conv = createUtcConverter();

        BigDecimal actual = TimestampConversions.toBigDecimal(ts, conv);

        // Expected: seconds + nanos / 1_000_000_000 as a BigDecimal
        Instant instant = ts.toInstant();
        BigDecimal expected = BigDecimal.valueOf(instant.getEpochSecond())
                .add(BigDecimal.valueOf(instant.getNano(), 9));

        assertEquals("BigDecimal conversion incorrect", 0,
                expected.compareTo(actual));
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullSource() {
        Converter conv = createUtcConverter();
        TimestampConversions.toBigDecimal(null, conv);
    }

    /* --------------------------------------------------------------------- *
     * 3. toBigInteger
     * --------------------------------------------------------------------- */

    @Test
    public void testToBigInteger_HappyPath() {
        Timestamp ts = ts("2022-12-31 23:59:59.999999999");
        Converter conv = createUtcConverter();

        BigInteger actual = TimestampConversions.toBigInteger(ts, conv);

        // Duration between epoch and the timestamp expressed in nanoseconds
        Duration d = Duration.between(Instant.EPOCH, ts.toInstant());
        BigInteger expected = BigInteger.valueOf(d.toNanos());

        assertEquals("BigInteger conversion incorrect", expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullSource() {
        Converter conv = createUtcConverter();
        TimestampConversions.toBigInteger(null, conv);
    }

    /* --------------------------------------------------------------------- *
     * 4. toLocalDateTime
     * --------------------------------------------------------------------- */

    @Test
    public void testToLocalDateTime_UtcZone() {
        Timestamp ts = ts("2021-06-15 12:30:45.250000000");
        Converter conv = createUtcConverter();

        LocalDateTime actual = TimestampConversions.toLocalDateTime(ts, conv);
        LocalDateTime expected = ts.toInstant()
                .atZone(ZoneId.of("UTC"))
                .toLocalDateTime();

        assertEquals("LocalDateTime conversion failed", expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDateTime_NullSource() {
        Converter conv = createUtcConverter();
        TimestampConversions.toLocalDateTime(null, conv);
    }

    /* --------------------------------------------------------------------- *
     * 5. toDuration
     * --------------------------------------------------------------------- */

    @Test
    public void testToDuration_Epoch() {
        Timestamp ts = ts("1970-01-01 00:00:00.0");
        Converter conv = createUtcConverter();

        Duration actual = TimestampConversions.toDuration(ts, conv);
        Duration expected = Duration.ZERO;

        assertEquals("Duration should be zero for epoch timestamp", expected, actual);
    }

    @Test
    public void testToDuration_NonZero() {
        Timestamp ts = ts("2000-01-01 00:00:00.123456789");
        Converter conv = createUtcConverter();

        Duration actual = TimestampConversions.toDuration(ts, conv);
        Duration expected = Duration.between(Instant.EPOCH, ts.toInstant());

        assertEquals("Duration conversion mismatch", expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void testToDuration_NullSource() {
        Converter conv = createUtcConverter();
        TimestampConversions.toDuration(null, conv);
    }

    /* --------------------------------------------------------------------- *
     * 6. toOffsetDateTime
     * --------------------------------------------------------------------- */

    @Test
    public void testToOffsetDateTime_UtcOffset() {
        Timestamp ts = ts("2020-02-29 08:15:30.000000000");
        Converter conv = createUtcConverter();

        OffsetDateTime actual = TimestampConversions.toOffsetDateTime(ts, conv);
        OffsetDateTime expected = ts.toInstant()
                .atZone(ZoneId.of("UTC"))
                .toOffsetDateTime();

        assertEquals("OffsetDateTime conversion failed", expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void testToOffsetDateTime_NullSource() {
        Converter conv = createUtcConverter();
        TimestampConversions.toOffsetDateTime(null, conv);
    }

    /* --------------------------------------------------------------------- *
     * 7. toCalendar
     * --------------------------------------------------------------------- */

    @Test
    public void testToCalendar_UtcTimeZone() {
        Timestamp ts = ts("1999-12-31 23:59:59.999000000");
        Converter conv = createUtcConverter();

        Calendar cal = TimestampConversions.toCalendar(ts, conv);

        assertEquals("Calendar time zone must be UTC",
                TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals("Calendar instant mismatch",
                ts.getTime(), cal.getTimeInMillis());
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendar_NullSource() {
        Converter conv = createUtcConverter();
        TimestampConversions.toCalendar(null, conv);
    }

    /* --------------------------------------------------------------------- *
     * 8. toMap
     * --------------------------------------------------------------------- */

    @Test
    public void testToMap_HappyPath() {
        // The map conversion expects a java.util.Date, not a Timestamp.
        // We use a plain Date that contains the same instant as the Timestamp.
        Timestamp ts = ts("2015-05-20 14:22:33.456789123");
        Date date = new Date(ts.getTime()); // milliseconds precision only
        Converter conv = createUtcConverter();

        Map<String, Object> map = TimestampConversions.toMap(date, conv);

        // Verify required keys
        assertTrue("Map must contain DATE key", map.containsKey(MapConversions.DATE));
        assertTrue("Map must contain TIME key", map.containsKey(MapConversions.TIME));
        assertTrue("Map must contain ZONE key", map.containsKey(MapConversions.ZONE));
        assertTrue("Map must contain EPOCH_MILLIS key", map.containsKey(MapConversions.EPOCH_MILLIS));
        assertTrue("Map must contain NANOS key", map.containsKey(MapConversions.NANOS));

        // Re‑create the OffsetDateTime that the implementation uses
        OffsetDateTime odt = TimestampConversions.toOffsetDateTime(ts, conv);

        assertEquals("DATE value mismatch",
                odt.toLocalDate().toString(), map.get(MapConversions.DATE));
        assertEquals("TIME value mismatch",
                odt.toLocalTime().toString(), map.get(MapConversions.TIME));
        assertEquals("ZONE value mismatch",
                conv.getOptions().getZoneId().toString(), map.get(MapConversions.ZONE));
        assertEquals("EPOCH_MILLIS value mismatch",
                date.getTime(), map.get(MapConversions.EPOCH_MILLIS));
        assertEquals("NANOS value mismatch",
                odt.getNano(), map.get(MapConversions.NANOS));
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WrongSourceType() {
        // Pass a Timestamp (which is not a Date) – the implementation casts to Date
        // and then forwards to toOffsetDateTime, causing a ClassCastException.
        Timestamp ts = ts("2022-01-01 00:00:00.0");
        Converter conv = createUtcConverter();
        TimestampConversions.toMap(ts, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullSource() {
        Converter conv = createUtcConverter();
        TimestampConversions.toMap(null, conv);
    }
}
