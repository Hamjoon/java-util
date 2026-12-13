package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampConversionsTest {

    // -----------------------------------------------------------------------
    // Helper to create a Converter with default options (system zone & tz)
    // -----------------------------------------------------------------------
    private static Converter createDefaultConverter() {
        // The library provides a public constructor that accepts ConverterOptions.
        // We rely on the default behaviour of ConverterOptions (system defaults).
        return new Converter(new ConverterOptions());
    }

    // -----------------------------------------------------------------------
    // toDuration()
    // -----------------------------------------------------------------------
    @Test
    public void testToDuration_EpochAndNanos() {
        // 0 seconds + 123,456,789 nanoseconds after the epoch
        Instant instant = Instant.ofEpochSecond(0, 123_456_789L);
        Timestamp ts = Timestamp.from(instant);
        Converter conv = createDefaultConverter();

        Duration d = TimestampConversions.toDuration(ts, conv);
        assertEquals(0L, d.getSeconds());
        assertEquals(123_456_789, d.getNano());
    }

    @Test
    public void testToDuration_WithSecondsAndNanos() {
        // 5 seconds + 987,654,321 nanoseconds (which rolls into 6 seconds + 987_654_321 - 1_000_000_000)
        Instant instant = Instant.ofEpochSecond(5, 987_654_321L);
        Timestamp ts = Timestamp.from(instant);
        Converter conv = createDefaultConverter();

        Duration d = TimestampConversions.toDuration(ts, conv);
        assertEquals(5L, d.getSeconds());
        assertEquals(987_654_321, d.getNano());
    }

    // -----------------------------------------------------------------------
    // toDouble()
    // -----------------------------------------------------------------------
    @Test
    public void testToDouble_PositiveInstant() {
        Instant instant = Instant.ofEpochSecond(10, 250_000_000L); // 10.25 seconds
        Timestamp ts = Timestamp.from(instant);
        Converter conv = createDefaultConverter();

        double result = TimestampConversions.toDouble(ts, conv);
        assertEquals(10.25, result, 1e-12);
    }

    @Test
    public void testToDouble_NegativeInstant() {
        // -2.5 seconds = -3 seconds + 500,000,000 nanos (because Duration normalises the sign)
        Instant instant = Instant.ofEpochSecond(-3, 500_000_000L);
        Timestamp ts = Timestamp.from(instant);
        Converter conv = createDefaultConverter();

        double result = TimestampConversions.toDouble(ts, conv);
        assertEquals(-2.5, result, 1e-12);
    }

    // -----------------------------------------------------------------------
    // toBigDecimal()
    // -----------------------------------------------------------------------
    @Test
    public void testToBigDecimal_MatchesInstantRepresentation() {
        Instant instant = Instant.ofEpochSecond(12345, 678_901_234L);
        Timestamp ts = Timestamp.from(instant);
        Converter conv = createDefaultConverter();

        BigDecimal bd = TimestampConversions.toBigDecimal(ts, conv);
        // Expected value: seconds + nanos/1_000_000_000 as a BigDecimal
        BigDecimal expected = new BigDecimal(BigInteger.valueOf(instant.getEpochSecond()))
                .add(new BigDecimal(BigInteger.valueOf(instant.getNano()), 9));
        assertEquals(0, expected.compareTo(bd));
    }

    // -----------------------------------------------------------------------
    // toBigInteger()
    // -----------------------------------------------------------------------
    @Test
    public void testToBigInteger_FromDuration() {
        Instant instant = Instant.ofEpochSecond(7, 0);
        Timestamp ts = Timestamp.from(instant);
        Converter conv = createDefaultConverter();

        BigInteger bi = TimestampConversions.toBigInteger(ts, conv);
        // Duration of 7 seconds == 7_000_000_000 nanoseconds
        assertEquals(BigInteger.valueOf(7_000_000_000L), bi);
    }

    // -----------------------------------------------------------------------
    // toLocalDateTime()
    // -----------------------------------------------------------------------
    @Test
    public void testToLocalDateTime_UsesConverterZone() {
        // Use a known instant
        Instant instant = Instant.parse("2023-03-25T10:15:30.123456789Z");
        Timestamp ts = Timestamp.from(instant);
        // Build a Converter whose zone is UTC+2
        ConverterOptions opts = new ConverterOptions();
        opts.setZoneId(ZoneId.of("UTC+02:00"));
        Converter conv = new Converter(opts);

        LocalDateTime ldt = TimestampConversions.toLocalDateTime(ts, conv);
        // Expected LocalDateTime is the instant shifted to UTC+2
        LocalDateTime expected = instant.atZone(opts.getZoneId()).toLocalDateTime();
        assertEquals(expected, ldt);
    }

    // -----------------------------------------------------------------------
    // toOffsetDateTime()
    // -----------------------------------------------------------------------
    @Test
    public void testToOffsetDateTime_ZoneMatchesConverter() {
        Instant instant = Instant.parse("2022-12-31T23:00:00Z");
        Timestamp ts = Timestamp.from(instant);
        ConverterOptions opts = new ConverterOptions();
        opts.setZoneId(ZoneId.of("America/New_York")); // UTC‑05:00 (standard time)
        Converter conv = new Converter(opts);

        OffsetDateTime odt = TimestampConversions.toOffsetDateTime(ts, conv);
        OffsetDateTime expected = instant.atZone(opts.getZoneId()).toOffsetDateTime();
        assertEquals(expected, odt);
        // Verify the offset is -05:00
        assertEquals(ZoneOffset.ofHours(-5), odt.getOffset());
    }

    // -----------------------------------------------------------------------
    // toCalendar()
    // -----------------------------------------------------------------------
    @Test
    public void testToCalendar_ReflectsTimestampMillisAndTimeZone() {
        long millis = 1_640_995_200_000L; // 2022-01-01T00:00:00Z
        Timestamp ts = new Timestamp(millis);
        ConverterOptions opts = new ConverterOptions();
        opts.setTimeZone(TimeZone.getTimeZone("Europe/Paris"));
        Converter conv = new Converter(opts);

        Calendar cal = TimestampConversions.toCalendar(ts, conv);
        assertEquals(opts.getTimeZone(), cal.getTimeZone());
        assertEquals(millis, cal.getTimeInMillis());
    }

    // -----------------------------------------------------------------------
    // toMap()
    // -----------------------------------------------------------------------
    @Test
    public void testToMap_AllExpectedEntriesPresent() {
        Instant instant = Instant.parse("2021-07-15T08:30:45.987654321Z");
        Timestamp ts = Timestamp.from(instant);
        Converter conv = createDefaultConverter(); // default zone = system default

        Map<String, Object> map = TimestampConversions.toMap(ts, conv);
        assertEquals(5, map.size());

        // Compute the expected values using the same conversion logic as the class under test
        OffsetDateTime odt = TimestampConversions.toOffsetDateTime(ts, conv);
        String expectedDate = odt.toLocalDate().toString();
        String expectedTime = odt.toLocalTime().toString();
        String expectedZone = conv.getOptions().getZoneId().toString();
        long expectedEpoch = ts.getTime();
        int expectedNanos = odt.getNano();

        // Verify each expected value is present (key names are defined in MapConversions)
        boolean dateFound = false, timeFound = false, zoneFound = false, epochFound = false, nanosFound = false;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            Object v = entry.getValue();
            if (expectedDate.equals(v)) {
                dateFound = true;
            } else if (expectedTime.equals(v)) {
                timeFound = true;
            } else if (expectedZone.equals(v)) {
                zoneFound = true;
            } else if (expectedEpoch == ((Number) v).longValue()) {
                epochFound = true;
            } else if (expectedNanos == ((Number) v).intValue()) {
                nanosFound = true;
            }
        }
        assertTrue("DATE entry missing", dateFound);
        assertTrue("TIME entry missing", timeFound);
        assertTrue("ZONE entry missing", zoneFound);
        assertTrue("EPOCH_MILLIS entry missing", epochFound);
        assertTrue("NANOS entry missing", nanosFound);
    }

    // -----------------------------------------------------------------------
    // Defensive tests – ensure NPE is thrown for null input where appropriate
    // -----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToDuration_NullTimestamp() {
        Converter conv = createDefaultConverter();
        TimestampConversions.toDuration(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDateTime_NullTimestamp() {
        Converter conv = createDefaultConverter();
        TimestampConversions.toLocalDateTime(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullDate() {
        Converter conv = createDefaultConverter();
        TimestampConversions.toMap(null, conv);
    }
}
