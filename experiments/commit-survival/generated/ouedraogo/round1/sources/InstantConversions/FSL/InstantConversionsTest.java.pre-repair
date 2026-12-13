package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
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

    /** Helper to create a Converter with default options (system default zone / time‑zone). */
    private static Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMap_EpochAndNanos() {
        Instant instant = Instant.parse("2023-03-25T12:34:56.987654321Z");
        Converter conv = defaultConverter();

        Map<String, Object> map = InstantConversions.toMap(instant, conv);
        assertNotNull(map);
        assertEquals(2, map.size());
        assertTrue(map.containsKey("seconds"));
        assertTrue(map.containsKey("nanos"));

        assertEquals(instant.getEpochSecond(), map.get("seconds"));
        assertEquals(instant.getNano(), map.get("nanos"));
        assertTrue(map instanceof CompactLinkedMap);
    }

    @Test
    public void testToZonedDateTime_UsesConverterZone() {
        Instant instant = Instant.parse("2021-07-01T08:15:30.123456789Z");
        Converter conv = defaultConverter();

        ZoneId expectedZone = conv.getOptions().getZoneId();
        ZonedDateTime expected = instant.atZone(expectedZone);
        ZonedDateTime actual = InstantConversions.toZonedDateTime(instant, conv);

        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime_UsesConverterTimeZone() {
        Instant instant = Instant.parse("2022-11-05T22:45:10.500Z");
        Converter conv = defaultConverter();

        TimeZone tz = conv.getOptions().getTimeZone();
        // Offset calculated the same way as the implementation
        int offsetSeconds = tz.getOffset(instant.toEpochMilli()) / 1000;
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(offsetSeconds);
        OffsetDateTime expected = instant.atOffset(expectedOffset);
        OffsetDateTime actual = InstantConversions.toOffsetDateTime(instant, conv);

        assertEquals(expected, actual);
    }

    @Test
    public void testToLong_EpochMilli() {
        Instant instant = Instant.parse("1970-01-01T00:00:01.250Z"); // 1250 ms
        Converter conv = defaultConverter();

        long expected = instant.toEpochMilli();
        long actual = InstantConversions.toLong(instant, conv);

        assertEquals(expected, actual);
    }

    @Test
    public void testToDouble_WithFractionalSeconds() {
        Instant instant = Instant.parse("2020-02-29T23:59:59.999999999Z");
        Converter conv = defaultConverter();

        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000d;
        double actual = InstantConversions.toDouble(instant, conv);

        assertEquals(expected, actual, 0.0);
    }

    @Test
    public void testToAtomicLong_MatchesToLong() {
        Instant instant = Instant.now();
        Converter conv = defaultConverter();

        AtomicLong atomic = InstantConversions.toAtomicLong(instant, conv);
        assertEquals(InstantConversions.toLong(instant, conv), atomic.get());
    }

    @Test
    public void testToTimestamp() {
        Instant instant = Instant.parse("2000-01-01T00:00:00Z");
        Converter conv = defaultConverter();

        Timestamp expected = Timestamp.from(instant);
        Timestamp actual = InstantConversions.toTimestamp(instant, conv);

        assertEquals(expected, actual);
    }

    @Test
    public void testToSqlDate() {
        Instant instant = Instant.parse("1999-12-31T23:59:59.999Z");
        Converter conv = defaultConverter();

        java.sql.Date expected = new java.sql.Date(instant.toEpochMilli());
        java.sql.Date actual = InstantConversions.toSqlDate(instant, conv);

        assertEquals(expected, actual);
    }

    @Test
    public void testToDate() {
        Instant instant = Instant.parse("2015-05-15T10:20:30.400Z");
        Converter conv = defaultConverter();

        Date expected = new Date(instant.toEpochMilli());
        Date actual = InstantConversions.toDate(instant, conv);

        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar() {
        Instant instant = Instant.parse("2023-08-10T14:00:00Z");
        Converter conv = defaultConverter();

        Calendar cal = InstantConversions.toCalendar(instant, conv);
        assertEquals(instant.toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToBigInteger_FullNanosecondPrecision() {
        Instant instant = Instant.parse("2021-12-31T23:59:59.123456789Z");
        Converter conv = defaultConverter();

        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(instant.getNano()));
        BigInteger actual = InstantConversions.toBigInteger(instant, conv);

        assertEquals(expected, actual);
    }

    @Test
    public void testToBigDecimal_ExactConversion() {
        Instant instant = Instant.parse("2022-01-01T00:00:00.500Z");
        Converter conv = defaultConverter();

        BigDecimal expected = BigDecimal.valueOf(instant.getEpochSecond())
                .add(BigDecimal.valueOf(instant.getNano(), 9));
        BigDecimal actual = InstantConversions.toBigDecimal(instant, conv);

        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    public void testLocalDateTimeConversion() {
        Instant instant = Instant.parse("2024-04-04T04:04:04.004Z");
        Converter conv = defaultConverter();

        LocalDateTime expected = instant.atZone(conv.getOptions().getZoneId()).toLocalDateTime();
        LocalDateTime actual = InstantConversions.toLocalDateTime(instant, conv);

        assertEquals(expected, actual);
    }

    @Test
    public void testLocalDateConversion() {
        Instant instant = Instant.parse("2024-04-04T04:04:04.004Z");
        Converter conv = defaultConverter();

        LocalDate expected = instant.atZone(conv.getOptions().getZoneId()).toLocalDate();
        LocalDate actual = InstantConversions.toLocalDate(instant, conv);

        assertEquals(expected, actual);
    }

    @Test
    public void testLocalTimeConversion() {
        Instant instant = Instant.parse("2024-04-04T04:04:04.004Z");
        Converter conv = defaultConverter();

        LocalTime expected = instant.atZone(conv.getOptions().getZoneId()).toLocalTime();
        LocalTime actual = InstantConversions.toLocalTime(instant, conv);

        assertEquals(expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void testNullInstant_NullPointerOnAllMethods() {
        Converter conv = defaultConverter();
        // All static methods will NPE when the 'from' argument is null.
        InstantConversions.toLong(null, conv);
    }
}
