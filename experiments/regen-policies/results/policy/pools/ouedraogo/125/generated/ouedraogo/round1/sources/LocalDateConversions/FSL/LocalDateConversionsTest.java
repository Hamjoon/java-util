package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import java.util.*;
import java.math.*;
import java.sql.Timestamp;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Comprehensive JUnit‑4 test suite for {@code LocalDateConversions}.
 * All public static methods are exercised with a deterministic UTC
 * configuration and with an additional non‑UTC configuration where
 * the behaviour depends on the supplied {@link ConverterOptions}.
 */
public class LocalDateConversionsTest {

    /** Helper that builds a {@link Converter} configured for the given {@link ZoneId}. */
    private static Converter makeConverter(ZoneId zoneId, TimeZone timeZone) {
        // ConverterOptions is part of the library – it provides setters for zoneId and timeZone.
        // The exact API is not shown in the source, but a typical implementation offers
        // setZoneId(ZoneId) and setTimeZone(TimeZone).  The test uses those methods.
        ConverterOptions options = new ConverterOptions();
        options.setZoneId(zoneId);
        options.setTimeZone(timeZone);
        return new Converter(options);
    }

    /** The reference date used in all tests: 2023‑03‑15 (midnight). */
    private static final LocalDate REFERENCE_DATE = LocalDate.of(2023, 3, 15);

    /** Expected epoch‑millis for the reference date at UTC midnight. */
    private static final long EXPECTED_EPOCH_MILLIS = REFERENCE_DATE
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli();

    /** Expected {@link ZonedDateTime} for the reference date at UTC midnight. */
    private static final ZonedDateTime EXPECTED_ZONED_UTC = ZonedDateTime.of(
            REFERENCE_DATE, LocalTime.MIDNIGHT, ZoneOffset.UTC);

    @Test
    public void testToInstant_Utc() {
        Converter converter = makeConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        Instant instant = LocalDateConversions.toInstant(REFERENCE_DATE, converter);
        assertEquals("Instant should represent UTC midnight of the reference date",
                EXPECTED_ZONED_UTC.toInstant(), instant);
    }

    @Test
    public void testToLong_Utc() {
        Converter converter = makeConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        long epochMilli = LocalDateConversions.toLong(REFERENCE_DATE, converter);
        assertEquals("Epoch milli must match expected UTC value", EXPECTED_EPOCH_MILLIS, epochMilli);
    }

    @Test
    public void testToLocalDateTime_Utc() {
        Converter converter = makeConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        LocalDateTime ldt = LocalDateConversions.toLocalDateTime(REFERENCE_DATE, converter);
        assertEquals("LocalDateTime should be midnight", LocalTime.MIDNIGHT, ldt.toLocalTime());
        assertEquals("Date part must be unchanged", REFERENCE_DATE, ldt.toLocalDate());
    }

    @Test
    public void testToZonedDateTime_Utc() {
        Converter converter = makeConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        ZonedDateTime zdt = LocalDateConversions.toZonedDateTime(REFERENCE_DATE, converter);
        assertEquals("ZonedDateTime must match expected UTC value", EXPECTED_ZONED_UTC, zdt);
    }

    @Test
    public void testToZonedDateTime_NonUtc() {
        ZoneId zoneId = ZoneId.of("America/New_York"); // UTC‑5 or UTC‑4 depending on DST
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Converter converter = makeConverter(zoneId, tz);

        ZonedDateTime zdt = LocalDateConversions.toZonedDateTime(REFERENCE_DATE, converter);
        ZonedDateTime expected = ZonedDateTime.of(REFERENCE_DATE, LocalTime.MIDNIGHT, zoneId);
        assertEquals("ZonedDateTime must honour the supplied ZoneId", expected, zdt);
    }

    @Test
    public void testToOffsetDateTime_Utc() {
        Converter converter = makeConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        OffsetDateTime odt = LocalDateConversions.toOffsetDateTime(REFERENCE_DATE, converter);
        assertEquals("Offset must be zero for UTC", ZoneOffset.UTC, odt.getOffset());
        assertEquals("Date part must be unchanged", REFERENCE_DATE, odt.toLocalDate());
        assertEquals("Time must be midnight", LocalTime.MIDNIGHT, odt.toLocalTime());
    }

    @Test
    public void testToDouble_Utc() {
        Converter converter = makeConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        double seconds = LocalDateConversions.toDouble(REFERENCE_DATE, converter);
        assertEquals("Double representation must be epoch seconds",
                EXPECTED_EPOCH_MILLIS / 1000d, seconds, 0.000001);
    }

    @Test
    public void testToAtomicLong_Utc() {
        Converter converter = makeConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        AtomicLong atomic = LocalDateConversions.toAtomicLong(REFERENCE_DATE, converter);
        assertEquals("AtomicLong must contain epoch milli", EXPECTED_EPOCH_MILLIS, atomic.get());
    }

    @Test
    public void testToTimestamp_Utc() {
        Converter converter = makeConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        Timestamp ts = LocalDateConversions.toTimestamp(REFERENCE_DATE, converter);
        assertEquals("Timestamp time must equal epoch milli of UTC midnight",
                EXPECTED_EPOCH_MILLIS, ts.getTime());
    }

    @Test
    public void testToCalendar_Utc() {
        Converter converter = makeConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        Calendar cal = LocalDateConversions.toCalendar(REFERENCE_DATE, converter);
        assertEquals("Calendar time zone must be UTC", TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals("Calendar instant must match expected epoch milli",
                EXPECTED_EPOCH_MILLIS, cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDate_Utc() {
        Converter converter = makeConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        java.sql.Date sqlDate = LocalDateConversions.toSqlDate(REFERENCE_DATE, converter);
        assertEquals("SQL Date must hold the same epoch milli", EXPECTED_EPOCH_MILLIS, sqlDate.getTime());
    }

    @Test
    public void testToDate_Utc() {
        Converter converter = makeConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        Date date = LocalDateConversions.toDate(REFERENCE_DATE, converter);
        assertEquals("java.util.Date must hold the same epoch milli", EXPECTED_EPOCH_MILLIS, date.getTime());
    }

    @Test
    public void testToBigInteger_Utc() {
        Converter converter = makeConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        BigInteger bi = LocalDateConversions.toBigInteger(REFERENCE_DATE, converter);
        assertEquals("BigInteger must equal epoch milli", BigInteger.valueOf(EXPECTED_EPOCH_MILLIS), bi);
    }

    @Test
    public void testToBigDecimal_Utc() {
        Converter converter = makeConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        BigDecimal bd = LocalDateConversions.toBigDecimal(REFERENCE_DATE, converter);
        assertEquals("BigDecimal must equal epoch milli", BigDecimal.valueOf(EXPECTED_EPOCH_MILLIS), bd);
    }

    @Test
    public void testToString_Utc() {
        Converter converter = makeConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        String s = LocalDateConversions.toString(REFERENCE_DATE, converter);
        assertEquals("String representation must be ISO‑LOCAL‑DATE", REFERENCE_DATE.format(DateTimeFormatter.ISO_LOCAL_DATE), s);
    }

    @Test
    public void testToMap_Utc() {
        Converter converter = makeConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        Map<String, Object> map = LocalDateConversions.toMap(REFERENCE_DATE, converter);
        assertEquals("Map must contain exactly one entry", 1, map.size());
        String key = map.keySet().iterator().next();
        Object value = map.get(key);
        assertEquals("Map value must be the ISO string of the date", REFERENCE_DATE.toString(), value);
        // The key used by the library is defined in MapConversions.DATE; we cannot reference it here,
        // but we verify that the key is a non‑null, non‑empty string.
        assertNotNull("Map key must be non‑null", key);
        assertFalse("Map key must not be empty", key.isEmpty());
    }

    @Test(expected = ClassCastException.class)
    public void testInvalidInputThrowsClassCastException() {
        Converter converter = makeConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        // Passing a String instead of LocalDate forces the cast inside the conversion methods to fail.
        LocalDateConversions.toInstant("not-a-date", converter);
    }
}
