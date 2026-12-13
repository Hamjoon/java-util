package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.junit.Before;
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

public class OffsetDateTimeConversionsTest {

    private Converter converter;
    private ConverterOptions options;

    @Before
    public void setUp() {
        // Create a mock Converter that returns a mock ConverterOptions with UTC zone / timezone.
        converter = Mockito.mock(Converter.class);
        options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        Mockito.when(options.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
    }

    /**
     * Helper to create a deterministic OffsetDateTime for the tests.
     */
    private OffsetDateTime sampleOffsetDateTime() {
        // 2022‑03‑15T12:34:56.789+02:00
        return OffsetDateTime.of(
                LocalDateTime.of(2022, Month.MARCH, 15, 12, 34, 56, 789_000_000),
                ZoneOffset.ofHours(2));
    }

    @Test
    public void testToInstant() {
        OffsetDateTime odt = sampleOffsetDateTime();
        Instant expected = odt.toInstant();
        Instant actual = OffsetDateTimeConversions.toInstant(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLong() {
        OffsetDateTime odt = sampleOffsetDateTime();
        long expected = odt.toInstant().toEpochMilli();
        long actual = OffsetDateTimeConversions.toLong(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToAtomicLong() {
        OffsetDateTime odt = sampleOffsetDateTime();
        long expected = odt.toInstant().toEpochMilli();
        AtomicLong atomic = OffsetDateTimeConversions.toAtomicLong(odt, converter);
        assertNotNull(atomic);
        assertEquals(expected, atomic.get());
    }

    @Test
    public void testToDouble() {
        OffsetDateTime odt = sampleOffsetDateTime();
        Instant instant = odt.toInstant();
        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000d;
        double actual = OffsetDateTimeConversions.toDouble(odt, converter);
        assertEquals(expected, actual, 1e-12);
    }

    @Test
    public void testToBigInteger() {
        OffsetDateTime odt = sampleOffsetDateTime();
        // The exact conversion performed by InstantConversions.toBigInteger is not public,
        // but we know it must be based on the same instant.  We verify that the result is
        // non‑null and that its string representation matches the epoch‑millis value.
        BigInteger result = OffsetDateTimeConversions.toBigInteger(odt, converter);
        assertNotNull(result);
        BigInteger expected = BigInteger.valueOf(odt.toInstant().toEpochMilli());
        assertEquals(expected, result);
    }

    @Test
    public void testToBigDecimal() {
        OffsetDateTime odt = sampleOffsetDateTime();
        // Similar to the BigInteger test – we verify the scale and value correspond to the
        // epoch‑millis representation.
        BigDecimal result = OffsetDateTimeConversions.toBigDecimal(odt, converter);
        assertNotNull(result);
        BigDecimal expected = new BigDecimal(odt.toInstant().toEpochMilli());
        assertEquals(0, expected.compareTo(result));
    }

    @Test
    public void testToLocalDateTime() {
        OffsetDateTime odt = sampleOffsetDateTime();
        // Convert to ZonedDateTime in UTC then extract LocalDateTime.
        ZonedDateTime zdt = odt.toInstant().atZone(ZoneId.of("UTC"));
        LocalDateTime expected = zdt.toLocalDateTime();
        LocalDateTime actual = OffsetDateTimeConversions.toLocalDateTime(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDate() {
        OffsetDateTime odt = sampleOffsetDateTime();
        ZonedDateTime zdt = odt.toInstant().atZone(ZoneId.of("UTC"));
        LocalDate expected = zdt.toLocalDate();
        LocalDate actual = OffsetDateTimeConversions.toLocalDate(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalTime() {
        OffsetDateTime odt = sampleOffsetDateTime();
        ZonedDateTime zdt = odt.toInstant().atZone(ZoneId.of("UTC"));
        LocalTime expected = zdt.toLocalTime();
        LocalTime actual = OffsetDateTimeConversions.toLocalTime(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToTimestamp() {
        OffsetDateTime odt = sampleOffsetDateTime();
        Timestamp expected = Timestamp.from(odt.toInstant());
        Timestamp actual = OffsetDateTimeConversions.toTimestamp(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar() {
        OffsetDateTime odt = sampleOffsetDateTime();
        long expectedMillis = odt.toInstant().toEpochMilli();
        Calendar cal = OffsetDateTimeConversions.toCalendar(odt, converter);
        assertNotNull(cal);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(expectedMillis, cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDate() {
        OffsetDateTime odt = sampleOffsetDateTime();
        java.sql.Date expected = java.sql.Date.valueOf(
                odt.atZoneSameInstant(ZoneId.of("UTC")).toLocalDate());
        java.sql.Date actual = OffsetDateTimeConversions.toSqlDate(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToZonedDateTime() {
        OffsetDateTime odt = sampleOffsetDateTime();
        ZonedDateTime expected = odt.toInstant().atZone(ZoneId.of("UTC"));
        ZonedDateTime actual = OffsetDateTimeConversions.toZonedDateTime(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDate() {
        OffsetDateTime odt = sampleOffsetDateTime();
        Date expected = new Date(odt.toInstant().toEpochMilli());
        Date actual = OffsetDateTimeConversions.toDate(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetTime() {
        OffsetDateTime odt = sampleOffsetDateTime();
        OffsetTime expected = odt.toOffsetTime();
        OffsetTime actual = OffsetDateTimeConversions.toOffsetTime(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToYear() {
        OffsetDateTime odt = sampleOffsetDateTime();
        Year expected = Year.from(
                odt.atZoneSameInstant(ZoneId.of("UTC")).toLocalDate());
        Year actual = OffsetDateTimeConversions.toYear(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToYearMonth() {
        OffsetDateTime odt = sampleOffsetDateTime();
        YearMonth expected = YearMonth.from(
                odt.atZoneSameInstant(ZoneId.of("UTC")).toLocalDate());
        YearMonth actual = OffsetDateTimeConversions.toYearMonth(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToMonthDay() {
        OffsetDateTime odt = sampleOffsetDateTime();
        MonthDay expected = MonthDay.from(
                odt.atZoneSameInstant(ZoneId.of("UTC")).toLocalDate());
        MonthDay actual = OffsetDateTimeConversions.toMonthDay(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToString() {
        OffsetDateTime odt = sampleOffsetDateTime();
        String expected = odt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        String actual = OffsetDateTimeConversions.toString(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        OffsetDateTime odt = sampleOffsetDateTime();
        Map<String, Object> map = OffsetDateTimeConversions.toMap(odt, converter);
        assertNotNull(map);
        assertThat(map.entrySet(), hasSize(1));
        // The key is defined in MapConversions.OFFSET_DATE_TIME – we do not have direct
        // access, so we verify that the sole value equals the formatted string.
        Object value = map.values().iterator().next();
        assertTrue(value instanceof String);
        assertEquals(OffsetDateTimeConversions.toString(odt, converter), value);
    }

    @Test(expected = ClassCastException.class)
    public void testInvalidInputThrowsClassCastException() {
        // All conversion methods assume the input is an OffsetDateTime.
        // Passing a different type should result in a ClassCastException.
        String notAnOffsetDateTime = "2022-01-01T00:00Z";
        OffsetDateTimeConversions.toInstant(notAnOffsetDateTime, converter);
    }

    @Test
    public void testNullInputProducesNullPointerException() {
        try {
            OffsetDateTimeConversions.toInstant(null, converter);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
        }
    }
}
