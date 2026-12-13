package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;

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

import static org.junit.Assert.*;

public class LocalDateConversionsTest {

    /** Helper that creates a Converter with default options (system zone & default time‑zone). */
    private static Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    /** A fixed LocalDate used for all tests – 2022‑03‑15. */
    private static final LocalDate SAMPLE_DATE = LocalDate.of(2022, 3, 15);

    /** Expected epoch‑millis for SAMPLE_DATE at midnight UTC (the zone does not affect the
     *  calculations performed by LocalDateConversions because it always uses LocalTime 00:00:00). */
    private static final long EXPECTED_EPOCH_MILLIS = SAMPLE_DATE.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();

    @Test
    public void testToInstant() {
        Converter converter = defaultConverter();
        Instant instant = LocalDateConversions.toInstant(SAMPLE_DATE, converter);
        // The instant should represent the start of the day in the converter's zone.
        ZonedDateTime zdt = LocalDateConversions.toZonedDateTime(SAMPLE_DATE, converter);
        assertEquals(zdt.toInstant(), instant);
    }

    @Test
    public void testToLong() {
        Converter converter = defaultConverter();
        long epoch = LocalDateConversions.toLong(SAMPLE_DATE, converter);
        // toLong is defined as epoch‑millis of the instant.
        assertEquals(LocalDateConversions.toInstant(SAMPLE_DATE, converter).toEpochMilli(), epoch);
    }

    @Test
    public void testToLocalDateTime() {
        Converter converter = defaultConverter();
        LocalDateTime ldt = LocalDateConversions.toLocalDateTime(SAMPLE_DATE, converter);
        // Should be midnight of the given date.
        assertEquals(LocalDateTime.of(SAMPLE_DATE, LocalTime.MIDNIGHT), ldt);
    }

    @Test
    public void testToZonedDateTime() {
        Converter converter = defaultConverter();
        ZonedDateTime zdt = LocalDateConversions.toZonedDateTime(SAMPLE_DATE, converter);
        // ZoneId must come from the converter's options.
        ZoneId expectedZone = converter.getOptions().getZoneId();
        assertEquals(expectedZone, zdt.getZone());
        assertEquals(SAMPLE_DATE, zdt.toLocalDate());
        assertEquals(LocalTime.MIDNIGHT, zdt.toLocalTime());
    }

    @Test
    public void testToOffsetDateTime() {
        Converter converter = defaultConverter();
        OffsetDateTime odt = LocalDateConversions.toOffsetDateTime(SAMPLE_DATE, converter);
        // Offset should match the TimeZone offset at the moment of conversion.
        TimeZone tz = converter.getOptions().getTimeZone();
        int offsetSeconds = tz.getOffset(System.currentTimeMillis()) / 1000;
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(offsetSeconds);
        assertEquals(expectedOffset, odt.getOffset());
        assertEquals(SAMPLE_DATE, odt.toLocalDate());
        assertEquals(LocalTime.MIDNIGHT, odt.toLocalTime());
    }

    @Test
    public void testToDouble() {
        Converter converter = defaultConverter();
        double seconds = LocalDateConversions.toDouble(SAMPLE_DATE, converter);
        // toDouble returns epoch‑millis / 1000.0
        assertEquals(LocalDateConversions.toLong(SAMPLE_DATE, converter) / 1000d, seconds, 0.0);
    }

    @Test
    public void testToAtomicLong() {
        Converter converter = defaultConverter();
        AtomicLong atomic = LocalDateConversions.toAtomicLong(SAMPLE_DATE, converter);
        assertEquals(LocalDateConversions.toLong(SAMPLE_DATE, converter), atomic.get());
    }

    @Test
    public void testToTimestamp() {
        Converter converter = defaultConverter();
        Timestamp ts = LocalDateConversions.toTimestamp(SAMPLE_DATE, converter);
        // Timestamp should be the number of days since epoch * 86400 * 1000
        long expected = SAMPLE_DATE.toEpochDay() * 86400L * 1000L;
        assertEquals(expected, ts.getTime());
    }

    @Test
    public void testToCalendar() {
        Converter converter = defaultConverter();
        Calendar cal = LocalDateConversions.toCalendar(SAMPLE_DATE, converter);
        ZonedDateTime expectedZdt = LocalDateConversions.toZonedDateTime(SAMPLE_DATE, converter);
        assertEquals(expectedZdt.toInstant().toEpochMilli(), cal.getTimeInMillis());
        assertEquals(converter.getOptions().getTimeZone(), cal.getTimeZone());
    }

    @Test
    public void testToSqlDate() {
        Converter converter = defaultConverter();
        java.sql.Date sqlDate = LocalDateConversions.toSqlDate(SAMPLE_DATE, converter);
        assertEquals(LocalDateConversions.toLong(SAMPLE_DATE, converter), sqlDate.getTime());
    }

    @Test
    public void testToDate() {
        Converter converter = defaultConverter();
        Date date = LocalDateConversions.toDate(SAMPLE_DATE, converter);
        assertEquals(LocalDateConversions.toLong(SAMPLE_DATE, converter), date.getTime());
    }

    @Test
    public void testToBigInteger() {
        Converter converter = defaultConverter();
        BigInteger bi = LocalDateConversions.toBigInteger(SAMPLE_DATE, converter);
        BigInteger expected = InstantConversions.toBigInteger(LocalDateConversions.toInstant(SAMPLE_DATE, converter), converter);
        assertEquals(expected, bi);
    }

    @Test
    public void testToBigDecimal() {
        Converter converter = defaultConverter();
        BigDecimal bd = LocalDateConversions.toBigDecimal(SAMPLE_DATE, converter);
        BigDecimal expected = InstantConversions.toBigDecimal(LocalDateConversions.toInstant(SAMPLE_DATE, converter), converter);
        assertEquals(0, expected.compareTo(bd));
    }

    @Test
    public void testToString() {
        Converter converter = defaultConverter();
        String s = LocalDateConversions.toString(SAMPLE_DATE, converter);
        assertEquals(SAMPLE_DATE.format(DateTimeFormatter.ISO_LOCAL_DATE), s);
    }

    @Test
    public void testToMap() {
        Converter converter = defaultConverter();
        Map<String, Object> map = LocalDateConversions.toMap(SAMPLE_DATE, converter);
        // The map must contain exactly one entry whose value is the ISO string of the date.
        assertEquals(1, map.size());
        assertTrue(map.containsValue(SAMPLE_DATE.toString()));
    }

    // ----------- Edge‑case / error handling tests ------------

    @Test(expected = NullPointerException.class)
    public void testToInstant_NullInput() {
        Converter converter = defaultConverter();
        LocalDateConversions.toInstant(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullInput() {
        Converter converter = defaultConverter();
        LocalDateConversions.toZonedDateTime(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToOffsetDateTime_NullInput() {
        Converter converter = defaultConverter();
        LocalDateConversions.toOffsetDateTime(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullInput() {
        Converter converter = defaultConverter();
        LocalDateConversions.toString(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput() {
        Converter converter = defaultConverter();
        LocalDateConversions.toMap(null, converter);
    }
}
