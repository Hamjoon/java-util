package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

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
import static org.hamcrest.Matchers.*;

public class LocalDateTimeConversionsTest {

    /* ----------------------------------------------------------------------
     * Helper to create a mock Converter that always returns the supplied
     * ZoneId and TimeZone.  The tests rely on UTC to make expected values
     * deterministic.
     * ---------------------------------------------------------------------- */
    private static Converter mockUtcConverter() {
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        Mockito.when(options.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
        return converter;
    }

    private static final LocalDateTime SAMPLE_LDT = LocalDateTime.of(
            2023, Month.MARCH, 25,
            12, 34, 56, 123_000_000); // 123 milliseconds

    /* ----------------------------------------------------------------------
     * 1. toZonedDateTime
     * ---------------------------------------------------------------------- */
    @Test
    public void testToZonedDateTime_basic() {
        Converter conv = mockUtcConverter();
        ZonedDateTime zdt = LocalDateTimeConversions.toZonedDateTime(SAMPLE_LDT, conv);
        assertEquals(SAMPLE_LDT, zdt.toLocalDateTime());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_nullInput() {
        Converter conv = mockUtcConverter();
        LocalDateTimeConversions.toZonedDateTime(null, conv);
    }

    @Test(expected = ClassCastException.class)
    public void testToZonedDateTime_wrongType() {
        Converter conv = mockUtcConverter();
        LocalDateTimeConversions.toZonedDateTime("not a LocalDateTime", conv);
    }

    /* ----------------------------------------------------------------------
     * 2. toOffsetDateTime
     * ---------------------------------------------------------------------- */
    @Test
    public void testToOffsetDateTime_basic() {
        Converter conv = mockUtcConverter();
        OffsetDateTime odt = LocalDateTimeConversions.toOffsetDateTime(SAMPLE_LDT, conv);
        assertEquals(SAMPLE_LDT, odt.toLocalDateTime());
        assertEquals(ZoneOffset.UTC, odt.getOffset());
    }

    /* ----------------------------------------------------------------------
     * 3. toInstant
     * ---------------------------------------------------------------------- */
    @Test
    public void testToInstant_basic() {
        Converter conv = mockUtcConverter();
        Instant instant = LocalDateTimeConversions.toInstant(SAMPLE_LDT, conv);
        // Expected instant is the same moment as SAMPLE_LDT in UTC
        Instant expected = SAMPLE_LDT.atZone(ZoneId.of("UTC")).toInstant();
        assertEquals(expected, instant);
    }

    /* ----------------------------------------------------------------------
     * 4. toLong (epoch milli)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLong_basic() {
        Converter conv = mockUtcConverter();
        long epochMilli = LocalDateTimeConversions.toLong(SAMPLE_LDT, conv);
        long expected = SAMPLE_LDT.atZone(ZoneId.of("UTC")).toInstant().toEpochMilli();
        assertEquals(expected, epochMilli);
    }

    /* ----------------------------------------------------------------------
     * 5. toDouble
     * ---------------------------------------------------------------------- */
    @Test
    public void testToDouble_basic() {
        Converter conv = mockUtcConverter();
        double d = LocalDateTimeConversions.toDouble(SAMPLE_LDT, conv);
        // The conversion ultimately uses InstantConversions; we only assert that the result
        // is a finite double and equals the epoch milli cast to double (common implementation).
        double expected = (double) LocalDateTimeConversions.toLong(SAMPLE_LDT, conv);
        assertTrue(Double.isFinite(d));
        assertEquals(expected, d, 0.0);
    }

    /* ----------------------------------------------------------------------
     * 6. toLocalDateTime
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLocalDateTime_basic() {
        Converter conv = mockUtcConverter();
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(SAMPLE_LDT, conv);
        assertEquals(SAMPLE_LDT, result);
    }

    /* ----------------------------------------------------------------------
     * 7. toLocalDate
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLocalDate_basic() {
        Converter conv = mockUtcConverter();
        LocalDate date = LocalDateTimeConversions.toLocalDate(SAMPLE_LDT, conv);
        assertEquals(SAMPLE_LDT.toLocalDate(), date);
    }

    /* ----------------------------------------------------------------------
     * 8. toLocalTime
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLocalTime_basic() {
        Converter conv = mockUtcConverter();
        LocalTime time = LocalDateTimeConversions.toLocalTime(SAMPLE_LDT, conv);
        assertEquals(SAMPLE_LDT.toLocalTime(), time);
    }

    /* ----------------------------------------------------------------------
     * 9. toAtomicLong
     * ---------------------------------------------------------------------- */
    @Test
    public void testToAtomicLong_basic() {
        Converter conv = mockUtcConverter();
        AtomicLong atomic = LocalDateTimeConversions.toAtomicLong(SAMPLE_LDT, conv);
        assertEquals(LocalDateTimeConversions.toLong(SAMPLE_LDT, conv), atomic.get());
    }

    /* ----------------------------------------------------------------------
     * 10. toTimestamp
     * ---------------------------------------------------------------------- */
    @Test
    public void testToTimestamp_basic() {
        Converter conv = mockUtcConverter();
        Timestamp ts = LocalDateTimeConversions.toTimestamp(SAMPLE_LDT, conv);
        Instant expected = SAMPLE_LDT.atZone(ZoneId.of("UTC")).toInstant();
        assertEquals(Timestamp.from(expected), ts);
    }

    /* ----------------------------------------------------------------------
     * 11. toCalendar
     * ---------------------------------------------------------------------- */
    @Test
    public void testToCalendar_basic() {
        Converter conv = mockUtcConverter();
        Calendar cal = LocalDateTimeConversions.toCalendar(SAMPLE_LDT, conv);
        long expectedMillis = SAMPLE_LDT.atZone(ZoneId.of("UTC")).toInstant().toEpochMilli();
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(expectedMillis, cal.getTimeInMillis());
    }

    /* ----------------------------------------------------------------------
     * 12. toSqlDate
     * ---------------------------------------------------------------------- */
    @Test
    public void testToSqlDate_basic() {
        Converter conv = mockUtcConverter();
        java.sql.Date sqlDate = LocalDateTimeConversions.toSqlDate(SAMPLE_LDT, conv);
        long expected = LocalDateTimeConversions.toLong(SAMPLE_LDT, conv);
        assertEquals(expected, sqlDate.getTime());
    }

    /* ----------------------------------------------------------------------
     * 13. toDate
     * ---------------------------------------------------------------------- */
    @Test
    public void testToDate_basic() {
        Converter conv = mockUtcConverter();
        Date date = LocalDateTimeConversions.toDate(SAMPLE_LDT, conv);
        long expected = LocalDateTimeConversions.toLong(SAMPLE_LDT, conv);
        assertEquals(expected, date.getTime());
    }

    /* ----------------------------------------------------------------------
     * 14. toBigInteger
     * ---------------------------------------------------------------------- */
    @Test
    public void testToBigInteger_basic() {
        Converter conv = mockUtcConverter();
        BigInteger bi = LocalDateTimeConversions.toBigInteger(SAMPLE_LDT, conv);
        // Expected is the epoch milli as a BigInteger (consistent with InstantConversions)
        BigInteger expected = BigInteger.valueOf(LocalDateTimeConversions.toLong(SAMPLE_LDT, conv));
        assertEquals(expected, bi);
    }

    /* ----------------------------------------------------------------------
     * 15. toBigDecimal
     * ---------------------------------------------------------------------- */
    @Test
    public void testToBigDecimal_basic() {
        Converter conv = mockUtcConverter();
        BigDecimal bd = LocalDateTimeConversions.toBigDecimal(SAMPLE_LDT, conv);
        // Expected is the epoch milli as a BigDecimal (consistent with InstantConversions)
        BigDecimal expected = BigDecimal.valueOf(LocalDateTimeConversions.toLong(SAMPLE_LDT, conv));
        assertEquals(0, expected.compareTo(bd));
    }

    /* ----------------------------------------------------------------------
     * 16. toString
     * ---------------------------------------------------------------------- */
    @Test
    public void testToString_basic() {
        Converter conv = mockUtcConverter();
        String str = LocalDateTimeConversions.toString(SAMPLE_LDT, conv);
        assertEquals(SAMPLE_LDT.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME), str);
    }

    /* ----------------------------------------------------------------------
     * 17. toMap
     * ---------------------------------------------------------------------- */
    @Test
    public void testToMap_basic() {
        Converter conv = mockUtcConverter();
        Map<?, ?> map = LocalDateTimeConversions.toMap(SAMPLE_LDT, conv);
        assertThat(map, allOf(
                hasEntry(MapConversions.DATE, SAMPLE_LDT.toLocalDate().toString()),
                hasEntry(MapConversions.TIME, SAMPLE_LDT.toLocalTime().toString())
        ));
        assertEquals(2, map.size());
    }

    /* ----------------------------------------------------------------------
     * Edge case: verify that methods throw appropriate exceptions when `from`
     * is null or of an unexpected type.  The first three methods are enough to
     * illustrate the contract; the rest follow the same pattern.
     * ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testToInstant_nullInput() {
        Converter conv = mockUtcConverter();
        LocalDateTimeConversions.toInstant(null, conv);
    }

    @Test(expected = ClassCastException.class)
    public void testToInstant_wrongType() {
        Converter conv = mockUtcConverter();
        LocalDateTimeConversions.toInstant(42, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_nullInput() {
        Converter conv = mockUtcConverter();
        LocalDateTimeConversions.toString(null, conv);
    }

    @Test(expected = ClassCastException.class)
    public void testToString_wrongType() {
        Converter conv = mockUtcConverter();
        LocalDateTimeConversions.toString("not a LocalDateTime", conv);
    }
}
