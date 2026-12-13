package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.junit.Before;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class BigDecimalConversionsTest {

    private Converter mockConverter;
    private ConverterOptions mockOptions;

    @Before
    public void setUp() {
        mockConverter = mock(Converter.class);
        mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
    }

    /* ----------------------------------------------------------------------
     * List of methods under test (package‑private static)
     * ----------------------------------------------------------------------
     * Calendar               toCalendar(Object from, Converter converter)
     * Instant                toInstant(Object from, Converter converter)
     * Duration               toDuration(Object from, Converter converter)
     * LocalTime              toLocalTime(Object from, Converter converter)
     * LocalDate              toLocalDate(Object from, Converter converter)
     * LocalDateTime          toLocalDateTime(Object from, Converter converter)
     * OffsetDateTime         toOffsetDateTime(Object from, Converter converter)
     * ZonedDateTime          toZonedDateTime(Object from, Converter converter)
     * Date                   toDate(Object from, Converter converter)
     * java.sql.Date          toSqlDate(Object from, Converter converter)
     * Timestamp              toTimestamp(Object from, Converter converter)
     * BigInteger             toBigInteger(Object from, Converter converter)
     * String                 toString(Object from, Converter converter)
     * UUID                   toUUID(Object from, Converter converter)
     * BigDecimal             secondsAndNanosToDouble(long seconds, long nanos)
     */

    // ----------------------------------------------------------------------
    // Basic functional tests
    // ----------------------------------------------------------------------

    @Test
    public void testToCalendar_WithFractionalSeconds() {
        BigDecimal seconds = new BigDecimal("1.234"); // 1.234 s = 1234 ms
        Calendar cal = BigDecimalConversions.toCalendar(seconds, mockConverter);
        assertNotNull(cal);
        assertEquals(1234L, cal.getTimeInMillis());
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
    }

    @Test
    public void testToInstant_WithFractionalSeconds() {
        BigDecimal seconds = new BigDecimal("10.123456789"); // 10 s + 123456789 ns
        Instant instant = BigDecimalConversions.toInstant(seconds, mockConverter);
        assertEquals(10L, instant.getEpochSecond());
        assertEquals(123456789L, instant.getNano());
    }

    @Test
    public void testToDuration_WithFractionalSeconds() {
        BigDecimal seconds = new BigDecimal("5.5"); // 5 s + 0.5 s = 500,000,000 ns
        Duration duration = BigDecimalConversions.toDuration(seconds, mockConverter);
        assertEquals(5L, duration.getSeconds());
        assertEquals(500_000_000L, duration.getNano());
    }

    @Test
    public void testToLocalTime_ValidMidday() {
        BigDecimal seconds = new BigDecimal("43200.123456789"); // 12:00:00.123456789
        LocalTime time = BigDecimalConversions.toLocalTime(seconds, mockConverter);
        assertEquals(12, time.getHour());
        assertEquals(0, time.getMinute());
        assertEquals(0, time.getSecond());
        assertEquals(123_456_789, time.getNano());
    }

    @Test
    public void testToLocalDate_FromInstant() {
        // Use epoch 2022-03-15T00:00:00Z
        BigDecimal seconds = BigDecimal.valueOf(Instant.parse("2022-03-15T00:00:00Z").getEpochSecond());
        LocalDate date = BigDecimalConversions.toLocalDate(seconds, mockConverter);
        assertEquals(LocalDate.of(2022, 3, 15), date);
    }

    @Test
    public void testToLocalDateTime_FromInstant() {
        BigDecimal seconds = new BigDecimal("1678838400.250000000"); // 2023-03-14T12:00:00.250Z
        LocalDateTime ldt = BigDecimalConversions.toLocalDateTime(seconds, mockConverter);
        assertEquals(LocalDateTime.of(2023, 3, 14, 12, 0, 0, 250_000_000), ldt);
    }

    @Test
    public void testToOffsetDateTime_FromInstant() {
        BigDecimal seconds = new BigDecimal("0"); // epoch
        OffsetDateTime odt = BigDecimalConversions.toOffsetDateTime(seconds, mockConverter);
        assertEquals(OffsetDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC), odt);
    }

    @Test
    public void testToZonedDateTime_FromInstant() {
        BigDecimal seconds = new BigDecimal("0");
        ZonedDateTime zdt = BigDecimalConversions.toZonedDateTime(seconds, mockConverter);
        assertEquals(ZonedDateTime.ofInstant(Instant.EPOCH, ZoneId.of("UTC")), zdt);
    }

    @Test
    public void testToDate_FromInstant() {
        BigDecimal seconds = new BigDecimal("1625097600"); // 2021-07-01T00:00:00Z
        Date date = BigDecimalConversions.toDate(seconds, mockConverter);
        assertEquals(Date.from(Instant.ofEpochSecond(1625097600L)), date);
    }

    @Test
    public void testToSqlDate_FromInstant() {
        BigDecimal seconds = new BigDecimal("0"); // epoch
        java.sql.Date sqlDate = BigDecimalConversions.toSqlDate(seconds, mockConverter);
        assertEquals(new java.sql.Date(0L), sqlDate);
    }

    @Test
    public void testToTimestamp_FromInstant() {
        BigDecimal seconds = new BigDecimal("12345.678"); // 12345 s + 678 ms
        Timestamp ts = BigDecimalConversions.toTimestamp(seconds, mockConverter);
        Instant expected = Instant.ofEpochSecond(12345L, 678_000_000L);
        assertEquals(Timestamp.from(expected), ts);
    }

    @Test
    public void testToBigInteger_TruncatesFraction() {
        BigDecimal value = new BigDecimal("98765.4321");
        BigInteger bi = BigDecimalConversions.toBigInteger(value, mockConverter);
        assertEquals(BigInteger.valueOf(98765L), bi);
    }

    @Test
    public void testToString_StripsTrailingZeros() {
        BigDecimal value = new BigDecimal("123.4500");
        String str = BigDecimalConversions.toString(value, mockConverter);
        assertEquals("123.45", str);
    }

    @Test
    public void testToUUID_ZeroValue() {
        BigDecimal zero = BigDecimal.ZERO;
        UUID uuid = BigDecimalConversions.toUUID(zero, mockConverter);
        assertNotNull(uuid);
        // The exact value depends on BigIntegerConversions implementation; we only assert non‑null.
    }

    @Test
    public void testSecondsAndNanosToDouble_Basic() {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(7L, 250_000_000L);
        assertEquals(new BigDecimal("7.25"), result);
    }

    // ----------------------------------------------------------------------
    // Edge‑case and exception handling tests
    // ----------------------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_NegativeSeconds() {
        BigDecimal negative = new BigDecimal("-1");
        BigDecimalConversions.toLocalTime(negative, mockConverter);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_ExceedsOneDay() {
        // 24 hours = 86400 seconds, which is out of range (max 86399.999999999)
        BigDecimal tooBig = new BigDecimal("86400");
        BigDecimalConversions.toLocalTime(tooBig, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToInstant_NullInput() {
        BigDecimalConversions.toInstant(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendar_NullConverter() {
        BigDecimalConversions.toCalendar(BigDecimal.ONE, null);
    }

    @Test
    public void testToString_Zero() {
        BigDecimal zero = BigDecimal.ZERO;
        String result = BigDecimalConversions.toString(zero, mockConverter);
        assertEquals("0", result);
    }

    @Test
    public void testSecondsAndNanosToDouble_ZeroNanos() {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(0L, 0L);
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    public void testSecondsAndNanosToDouble_MaxNanos() {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(1L, 999_999_999L);
        assertEquals(new BigDecimal("1.999999999"), result);
    }
}
