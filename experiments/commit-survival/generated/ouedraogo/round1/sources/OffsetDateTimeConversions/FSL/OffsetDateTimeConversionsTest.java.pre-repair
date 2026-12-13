package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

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

public class OffsetDateTimeConversionsTest {

    /** Helper that creates a mock Converter whose options return UTC zone/zone‑id. */
    private static Converter utcConverter() {
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        return mockConverter;
    }

    /** A reusable OffsetDateTime used by most tests (2021‑05‑04T12:34:56.123Z). */
    private static final OffsetDateTime SAMPLE_ODT =
            OffsetDateTime.of(
                    LocalDateTime.of(2021, Month.MAY, 4, 12, 34, 56, 123_000_000),
                    ZoneOffset.UTC);

    @Test
    public void testToInstant() {
        Converter conv = utcConverter();
        Instant instant = OffsetDateTimeConversions.toInstant(SAMPLE_ODT, conv);
        assertEquals(SAMPLE_ODT.toInstant(), instant);
    }

    @Test
    public void testToLong() {
        Converter conv = utcConverter();
        long epochMilli = OffsetDateTimeConversions.toLong(SAMPLE_ODT, conv);
        assertEquals(SAMPLE_ODT.toInstant().toEpochMilli(), epochMilli);
    }

    @Test
    public void testToLocalDateTime() {
        Converter conv = utcConverter();
        LocalDateTime ldt = OffsetDateTimeConversions.toLocalDateTime(SAMPLE_ODT, conv);
        // With UTC zone the local date‑time should be identical to the original one.
        assertEquals(SAMPLE_ODT.toLocalDateTime(), ldt);
    }

    @Test
    public void testToLocalDate() {
        Converter conv = utcConverter();
        LocalDate ld = OffsetDateTimeConversions.toLocalDate(SAMPLE_ODT, conv);
        assertEquals(SAMPLE_ODT.toLocalDate(), ld);
    }

    @Test
    public void testToLocalTime() {
        Converter conv = utcConverter();
        LocalTime lt = OffsetDateTimeConversions.toLocalTime(SAMPLE_ODT, conv);
        assertEquals(SAMPLE_ODT.toLocalTime(), lt);
    }

    @Test
    public void testToAtomicLong() {
        Converter conv = utcConverter();
        AtomicLong al = OffsetDateTimeConversions.toAtomicLong(SAMPLE_ODT, conv);
        assertEquals(OffsetDateTimeConversions.toLong(SAMPLE_ODT, conv), al.get());
    }

    @Test
    public void testToTimestamp() {
        Converter conv = utcConverter();
        Timestamp ts = OffsetDateTimeConversions.toTimestamp(SAMPLE_ODT, conv);
        assertEquals(Timestamp.from(SAMPLE_ODT.toInstant()), ts);
    }

    @Test
    public void testToCalendar() {
        Converter conv = utcConverter();
        Calendar cal = OffsetDateTimeConversions.toCalendar(SAMPLE_ODT, conv);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(SAMPLE_ODT.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDate() {
        Converter conv = utcConverter();
        java.sql.Date sqlDate = OffsetDateTimeConversions.toSqlDate(SAMPLE_ODT, conv);
        assertEquals(new java.sql.Date(SAMPLE_ODT.toInstant().toEpochMilli()), sqlDate);
    }

    @Test
    public void testToZonedDateTime() {
        Converter conv = utcConverter();
        ZonedDateTime zdt = OffsetDateTimeConversions.toZonedDateTime(SAMPLE_ODT, conv);
        assertEquals(SAMPLE_ODT.toInstant().atZone(ZoneId.of("UTC")), zdt);
    }

    @Test
    public void testToDate() {
        Converter conv = utcConverter();
        Date date = OffsetDateTimeConversions.toDate(SAMPLE_ODT, conv);
        assertEquals(new Date(SAMPLE_ODT.toInstant().toEpochMilli()), date);
    }

    @Test
    public void testToBigInteger() {
        Converter conv = utcConverter();
        Instant instant = SAMPLE_ODT.toInstant();
        // Expected: seconds * 1_000_000_000 + nanos
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(instant.getNano()));
        BigInteger result = OffsetDateTimeConversions.toBigInteger(SAMPLE_ODT, conv);
        assertEquals(expected, result);
    }

    @Test
    public void testToBigDecimal() {
        Converter conv = utcConverter();
        Instant instant = SAMPLE_ODT.toInstant();
        // Expected: seconds + nanos / 1_000_000_000 as a BigDecimal
        BigDecimal expected = BigDecimal.valueOf(instant.getEpochSecond())
                .add(BigDecimal.valueOf(instant.getNano(), 9));
        BigDecimal result = OffsetDateTimeConversions.toBigDecimal(SAMPLE_ODT, conv);
        assertEquals(0, expected.compareTo(result));
    }

    @Test
    public void testToOffsetTime() {
        Converter conv = utcConverter();
        OffsetTime ot = OffsetDateTimeConversions.toOffsetTime(SAMPLE_ODT, conv);
        assertEquals(SAMPLE_ODT.toOffsetTime(), ot);
    }

    @Test
    public void testToString() {
        Converter conv = utcConverter();
        String str = OffsetDateTimeConversions.toString(SAMPLE_ODT, conv);
        assertEquals(SAMPLE_ODT.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME), str);
    }

    @Test
    public void testToMap() {
        Converter conv = utcConverter();
        Map<String, Object> map = OffsetDateTimeConversions.toMap(SAMPLE_ODT, conv);
        assertThat(map, allOf(
                hasEntry(MapConversions.DATE, SAMPLE_ODT.toLocalDate().toString()),
                hasEntry(MapConversions.TIME, SAMPLE_ODT.toLocalTime().toString()),
                hasEntry(MapConversions.OFFSET, SAMPLE_ODT.getOffset().toString())
        ));
        // Verify map implementation type
        assertTrue(map instanceof CompactLinkedMap);
    }

    @Test
    public void testToDouble() {
        Converter conv = utcConverter();
        Instant instant = SAMPLE_ODT.toInstant();
        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000d;
        double result = OffsetDateTimeConversions.toDouble(SAMPLE_ODT, conv);
        assertEquals(expected, result, 1e-12);
    }
}
