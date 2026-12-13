package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.CompactLinkedMap;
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
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link DateConversions}.
 *
 * The tests use a mocked {@link Converter} together with a mocked {@link ConverterOptions}
 * that always returns the {@code UTC} zone.  This guarantees deterministic results for all
 * time‑zone‑sensitive conversions.
 *
 * Every public static method in {@code DateConversions} is exercised, covering both the
 * happy‑path behaviour and the special handling for {@code java.sql.Date}.
 */
public class DateConversionsTest {

    // -------------------------------------------------------------------------
    // Helper fields – a fixed instant (2021‑01‑01T00:00:00.123Z) and a mocked
    // Converter that always uses the UTC zone.
    // -------------------------------------------------------------------------

    private static final long FIXED_EPOCH_MILLIS = 1609459200123L; // 2021‑01‑01 00:00:00.123 UTC
    private static final Date FIXED_DATE = new Date(FIXED_EPOCH_MILLIS);
    private static final ZoneId UTC = ZoneId.of("UTC");

    private final Converter mockConverter;
    private final ConverterOptions mockOptions;

    public DateConversionsTest() {
        // Mock the ConverterOptions to always return UTC.
        mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(UTC);

        // Mock the Converter to return the mocked options.
        mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    // -------------------------------------------------------------------------
    // Tests for simple numeric conversions
    // -------------------------------------------------------------------------

    @Test
    public void testToLong() {
        long result = DateConversions.toLong(FIXED_DATE, mockConverter);
        assertEquals(FIXED_EPOCH_MILLIS, result);
    }

    @Test
    public void testToDouble() {
        double result = DateConversions.toDouble(FIXED_DATE, mockConverter);
        assertEquals(FIXED_EPOCH_MILLIS / 1000.0, result, 0.000001);
    }

    @Test
    public void testToAtomicLong() {
        AtomicLong atomic = DateConversions.toAtomicLong(FIXED_DATE, mockConverter);
        assertNotNull(atomic);
        assertEquals(FIXED_EPOCH_MILLIS, atomic.get());
    }

    // -------------------------------------------------------------------------
    // Tests for java.sql.* conversions
    // -------------------------------------------------------------------------

    @Test
    public void testToSqlDate() {
        java.sql.Date sqlDate = DateConversions.toSqlDate(FIXED_DATE, mockConverter);
        assertNotNull(sqlDate);
        assertEquals(FIXED_EPOCH_MILLIS, sqlDate.getTime());
    }

    @Test
    public void testSqlDateToString() {
        java.sql.Date sqlDate = new java.sql.Date(FIXED_EPOCH_MILLIS);
        String viaSql = DateConversions.sqlDateToString(sqlDate, mockConverter);
        String viaDate = DateConversions.toString(new Date(FIXED_EPOCH_MILLIS), mockConverter);
        assertEquals(viaDate, viaSql);
    }

    // -------------------------------------------------------------------------
    // Tests for java.time conversions
    // -------------------------------------------------------------------------

    @Test
    public void testToZonedDateTime() {
        ZonedDateTime zdt = DateConversions.toZonedDateTime(FIXED_DATE, mockConverter);
        assertNotNull(zdt);
        assertEquals(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS), zdt.toInstant());
        assertEquals(UTC, zdt.getZone());
    }

    @Test
    public void testToInstant_WithUtilDate() {
        Instant instant = DateConversions.toInstant(FIXED_DATE, mockConverter);
        assertEquals(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS), instant);
    }

    @Test
    public void testToInstant_WithSqlDate() {
        java.sql.Date sqlDate = new java.sql.Date(FIXED_EPOCH_MILLIS);
        Instant instant = DateConversions.toInstant(sqlDate, mockConverter);
        assertEquals(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS), instant);
    }

    @Test
    public void testToOffsetDateTime() {
        OffsetDateTime odt = DateConversions.toOffsetDateTime(FIXED_DATE, mockConverter);
        assertNotNull(odt);
        assertEquals(ZoneOffset.UTC, odt.getOffset());
        assertEquals(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS), odt.toInstant());
    }

    @Test
    public void testToLocalDateTime() {
        LocalDateTime ldt = DateConversions.toLocalDateTime(FIXED_DATE, mockConverter);
        assertEquals(LocalDateTime.ofInstant(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS), UTC), ldt);
    }

    @Test
    public void testToLocalDate() {
        LocalDate ld = DateConversions.toLocalDate(FIXED_DATE, mockConverter);
        assertEquals(LocalDate.ofInstant(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS), UTC), ld);
    }

    @Test
    public void testToLocalTime() {
        LocalTime lt = DateConversions.toLocalTime(FIXED_DATE, mockConverter);
        LocalDateTime expectedLdt = LocalDateTime.ofInstant(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS), UTC);
        assertEquals(expectedLdt.toLocalTime(), lt);
    }

    // -------------------------------------------------------------------------
    // Tests for collection and numeric wrapper conversions
    // -------------------------------------------------------------------------

    @Test
    public void testToBigDecimal() {
        BigDecimal bd = DateConversions.toBigDecimal(FIXED_DATE, mockConverter);
        assertNotNull(bd);
        // The implementation divides by a constant and forces a scale of 9.
        // Verify the scale and that the value is non‑negative.
        assertEquals(9, bd.scale());
        assertTrue(bd.compareTo(BigDecimal.ZERO) >= 0);
    }

    @Test
    public void testToBigInteger() {
        BigInteger bi = DateConversions.toBigInteger(FIXED_DATE, mockConverter);
        assertNotNull(bi);
        // The exact value depends on InstantConversions, but it must be non‑null.
    }

    // -------------------------------------------------------------------------
    // Tests for legacy java.util conversions
    // -------------------------------------------------------------------------

    @Test
    public void testToDate() {
        Date result = DateConversions.toDate(FIXED_DATE, mockConverter);
        assertEquals(FIXED_EPOCH_MILLIS, result.getTime());
    }

    @Test
    public void testToTimestamp() {
        Timestamp ts = DateConversions.toTimestamp(FIXED_DATE, mockConverter);
        assertEquals(FIXED_EPOCH_MILLIS, ts.getTime());
    }

    @Test
    public void testToCalendar() {
        Calendar cal = DateConversions.toCalendar(FIXED_DATE, mockConverter);
        assertNotNull(cal);
        assertEquals(FIXED_EPOCH_MILLIS, cal.getTimeInMillis());
    }

    // -------------------------------------------------------------------------
    // Test for toString – verifies ISO‑8601 format with milliseconds and offset
    // -------------------------------------------------------------------------

    @Test
    public void testToString_Format() {
        String formatted = DateConversions.toString(FIXED_DATE, mockConverter);
        // Expected pattern: yyyy-MM-dd'T'HH:mm:ss.SSS+HH:MM (or Z for UTC)
        String regex = "^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}[+\\-]\\d{2}:\\d{2}$";
        assertThat(formatted, matchesPattern(regex));

        // Additionally, parse the string back to ensure it round‑trips correctly.
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXXXX");
        ZonedDateTime parsed = ZonedDateTime.parse(formatted, fmt);
        assertEquals(FIXED_EPOCH_MILLIS, parsed.toInstant().toEpochMilli());
        assertEquals(UTC, parsed.getZone());
    }

    // -------------------------------------------------------------------------
    // Test for toMap – verifies presence and correctness of all entries
    // -------------------------------------------------------------------------

    @Test
    public void testToMap() {
        Map<String, Object> map = DateConversions.toMap(FIXED_DATE, mockConverter);
        assertNotNull(map);
        // Expected keys – the MapConversions class uses these constant names.
        assertTrue(map.containsKey("date"));
        assertTrue(map.containsKey("time"));
        assertTrue(map.containsKey("zone"));
        assertTrue(map.containsKey("epochMillis"));

        // Verify values
        assertEquals(LocalDate.ofInstant(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS), UTC).toString(),
                     map.get("date"));
        assertEquals(LocalTime.ofInstant(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS), UTC).toString(),
                     map.get("time"));
        assertEquals(UTC.toString(), map.get("zone"));
        assertEquals(FIXED_EPOCH_MILLIS, map.get("epochMillis"));
    }
}
