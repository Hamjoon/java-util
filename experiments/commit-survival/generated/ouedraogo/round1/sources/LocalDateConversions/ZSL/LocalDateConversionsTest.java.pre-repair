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

public class LocalDateConversionsTest {

    /** Helper creates a Converter with default options (system zone & timezone). */
    private static Converter createDefaultConverter() {
        // ConverterOptions is part of the library; it provides a public no‑arg constructor.
        ConverterOptions options = new ConverterOptions();
        // Use the system default ZoneId and TimeZone – no explicit configuration required.
        return new Converter(options);
    }

    @Test
    public void testToInstantAndToLong() {
        LocalDate date = LocalDate.of(2021, 3, 14);
        Converter converter = createDefaultConverter();

        Instant instant = LocalDateConversions.toInstant(date, converter);
        long epochMilli = LocalDateConversions.toLong(date, converter);

        // The instant should represent midnight at the start of the given date in the
        // converter's ZoneId.
        ZonedDateTime zdt = date.atStartOfDay(converter.getOptions().getZoneId());
        assertEquals(zdt.toInstant(), instant);
        assertEquals(zdt.toInstant().toEpochMilli(), epochMilli);
    }

    @Test
    public void testToLocalDateTime() {
        LocalDate date = LocalDate.of(1999, 12, 31);
        Converter converter = createDefaultConverter();

        LocalDateTime ldt = LocalDateConversions.toLocalDateTime(date, converter);
        // Expect midnight (00:00) local date‑time.
        assertEquals(LocalDateTime.of(1999, 12, 31, 0, 0), ldt);
    }

    @Test
    public void testToZonedDateTime() {
        LocalDate date = LocalDate.of(2000, 1, 1);
        Converter converter = createDefaultConverter();

        ZonedDateTime zdt = LocalDateConversions.toZonedDateTime(date, converter);
        ZonedDateTime expected = ZonedDateTime.of(date, LocalTime.MIDNIGHT, converter.getOptions().getZoneId());

        assertEquals(expected, zdt);
        assertEquals(0, zdt.getHour());
        assertEquals(0, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
    }

    @Test
    public void testToOffsetDateTime() {
        LocalDate date = LocalDate.of(2022, 2, 28);
        Converter converter = createDefaultConverter();

        OffsetDateTime odt = LocalDateConversions.toOffsetDateTime(date, converter);
        TimeZone tz = converter.getOptions().getTimeZone();
        // Compute the expected offset in seconds for the current instant.
        int offsetSeconds = tz.getOffset(System.currentTimeMillis()) / 1000;
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(offsetSeconds);
        OffsetDateTime expected = OffsetDateTime.of(date, LocalTime.MIDNIGHT, expectedOffset);

        assertEquals(expected, odt);
        assertEquals(0, odt.getHour());
        assertEquals(0, odt.getMinute());
        assertEquals(0, odt.getSecond());
    }

    @Test
    public void testToDouble() {
        LocalDate date = LocalDate.of(1970, 1, 2); // one day after epoch
        Converter converter = createDefaultConverter();

        double seconds = LocalDateConversions.toDouble(date, converter);
        // One day = 86400 seconds.
        assertEquals(86400.0, seconds, 0.0);
    }

    @Test
    public void testToAtomicLong() {
        LocalDate date = LocalDate.of(1970, 1, 1);
        Converter converter = createDefaultConverter();

        AtomicLong atomic = LocalDateConversions.toAtomicLong(date, converter);
        assertEquals(0L, atomic.get());
    }

    @Test
    public void testToTimestamp() {
        LocalDate date = LocalDate.of(1970, 1, 1);
        Converter converter = createDefaultConverter();

        Timestamp ts = LocalDateConversions.toTimestamp(date, converter);
        // epochDay = 0, so timestamp should be 0.
        assertEquals(0L, ts.getTime());

        // Test a non‑epoch date.
        LocalDate other = LocalDate.of(1970, 1, 2);
        Timestamp ts2 = LocalDateConversions.toTimestamp(other, converter);
        assertEquals(86400L * 1000L, ts2.getTime());
    }

    @Test
    public void testToCalendar() {
        LocalDate date = LocalDate.of(2020, 5, 15);
        Converter converter = createDefaultConverter();

        Calendar cal = LocalDateConversions.toCalendar(date, converter);
        ZonedDateTime zdt = LocalDateConversions.toZonedDateTime(date, converter);
        assertEquals(zdt.toInstant().toEpochMilli(), cal.getTimeInMillis());

        // Verify the calendar uses the converter's timezone.
        assertEquals(converter.getOptions().getTimeZone(), cal.getTimeZone());
    }

    @Test
    public void testToSqlDateAndDate() {
        LocalDate date = LocalDate.of(2005, 7, 20);
        Converter converter = createDefaultConverter();

        java.sql.Date sqlDate = LocalDateConversions.toSqlDate(date, converter);
        Date utilDate = LocalDateConversions.toDate(date, converter);

        long expectedMillis = LocalDateConversions.toLong(date, converter);
        assertEquals(expectedMillis, sqlDate.getTime());
        assertEquals(expectedMillis, utilDate.getTime());
    }

    @Test
    public void testToBigIntegerAndBigDecimal() {
        LocalDate date = LocalDate.of(2010, 10, 10);
        Converter converter = createDefaultConverter();

        BigInteger bi = LocalDateConversions.toBigInteger(date, converter);
        BigDecimal bd = LocalDateConversions.toBigDecimal(date, converter);

        long epochMilli = LocalDateConversions.toLong(date, converter);
        assertEquals(BigInteger.valueOf(epochMilli), bi);
        assertEquals(BigDecimal.valueOf(epochMilli), bd);
    }

    @Test
    public void testToString() {
        LocalDate date = LocalDate.of(1995, 12, 25);
        Converter converter = createDefaultConverter();

        String s = LocalDateConversions.toString(date, converter);
        assertEquals("1995-12-25", s);
    }

    @Test
    public void testToMap() {
        LocalDate date = LocalDate.of(2023, 8, 1);
        Converter converter = createDefaultConverter();

        Map<String, Object> map = LocalDateConversions.toMap(date, converter);
        assertNotNull(map);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(MapConversions.DATE));
        assertEquals(date.toString(), map.get(MapConversions.DATE));
        // Verify the map is a CompactLinkedMap (behaviourally a Map, no direct type check needed)
        assertTrue(map instanceof CompactLinkedMap);
    }

    @Test
    public void testAllConversionsConsistency() {
        LocalDate date = LocalDate.of(2001, 9, 11);
        Converter converter = createDefaultConverter();

        // Cross‑verify that different conversion paths agree on epoch milliseconds.
        long viaLong = LocalDateConversions.toLong(date, converter);
        long viaInstant = LocalDateConversions.toInstant(date, converter).toEpochMilli();
        long viaZoned = LocalDateConversions.toZonedDateTime(date, converter).toInstant().toEpochMilli();

        assertEquals(viaLong, viaInstant);
        assertEquals(viaLong, viaZoned);
    }
}
