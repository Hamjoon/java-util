package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.junit.Before;
import java.time.*;
import java.util.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class LocalDateTimeConversionsTest {

    private Converter utcConverter;
    private Converter nyConverter;
    private ZoneId utcZone = ZoneId.of("UTC");
    private ZoneId nyZone = ZoneId.of("America/New_York");
    private TimeZone utcTimeZone = TimeZone.getTimeZone("UTC");
    private TimeZone nyTimeZone = TimeZone.getTimeZone("America/New_York");

    @Before
    public void setUp() {
        utcConverter = mockConverter(utcZone, utcTimeZone);
        nyConverter = mockConverter(nyZone, nyTimeZone);
    }

    /** Helper to create a mock Converter that returns the supplied ZoneId/TimeZone */
    private Converter mockConverter(ZoneId zoneId, TimeZone timeZone) {
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(zoneId);
        when(options.getTimeZone()).thenReturn(timeZone);
        return converter;
    }

    /* ---------------------------------------------------------------------- */
    /* Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToZonedDateTime_Utc() {
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 12, 30, 45, 123_000_000);
        ZonedDateTime expected = ZonedDateTime.of(ldt, utcZone);
        ZonedDateTime actual = LocalDateTimeConversions.toZonedDateTime(ldt, utcConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToZonedDateTime_NewYork() {
        LocalDateTime ldt = LocalDateTime.of(2023, 3, 12, 2, 30); // DST transition day
        ZonedDateTime expected = ZonedDateTime.of(ldt, nyZone);
        ZonedDateTime actual = LocalDateTimeConversions.toZonedDateTime(ldt, nyConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime_Utc() {
        LocalDateTime ldt = LocalDateTime.of(2022, 1, 1, 0, 0);
        OffsetDateTime actual = LocalDateTimeConversions.toOffsetDateTime(ldt, utcConverter);
        ZoneOffset expectedOffset = ZoneOffset.UTC;
        assertEquals(ldt, actual.toLocalDateTime());
        assertEquals(expectedOffset, actual.getOffset());
    }

    @Test
    public void testToOffsetDateTime_NewYork() {
        LocalDateTime ldt = LocalDateTime.of(2022, 7, 1, 12, 0);
        OffsetDateTime actual = LocalDateTimeConversions.toOffsetDateTime(ldt, nyConverter);
        ZoneOffset expectedOffset = ZoneOffset.ofHours(-4); // EDT in July
        assertEquals(ldt, actual.toLocalDateTime());
        assertEquals(expectedOffset, actual.getOffset());
    }

    @Test
    public void testToInstant() {
        LocalDateTime ldt = LocalDateTime.of(2021, 12, 31, 23, 59, 59);
        Instant expected = ZonedDateTime.of(ldt, utcZone).toInstant();
        Instant actual = LocalDateTimeConversions.toInstant(ldt, utcConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLong() {
        LocalDateTime ldt = LocalDateTime.of(2020, 2, 29, 6, 15, 0);
        long expected = ZonedDateTime.of(ldt, utcZone).toInstant().toEpochMilli();
        long actual = LocalDateTimeConversions.toLong(ldt, utcConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDouble() {
        LocalDateTime ldt = LocalDateTime.of(2019, 1, 1, 0, 0);
        double actual = LocalDateTimeConversions.toDouble(ldt, utcConverter);
        double expected = (double) LocalDateTimeConversions.toLong(ldt, utcConverter);
        assertEquals(expected, actual, 0.0);
    }

    @Test
    public void testToLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.now().withNano(0);
        LocalDateTime actual = LocalDateTimeConversions.toLocalDateTime(ldt, utcConverter);
        assertEquals(ldt, actual);
    }

    @Test
    public void testToLocalDate() {
        LocalDateTime ldt = LocalDateTime.of(2022, 8, 15, 10, 20);
        LocalDate expected = LocalDate.of(2022, 8, 15);
        LocalDate actual = LocalDateTimeConversions.toLocalDate(ldt, utcConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalTime() {
        LocalDateTime ldt = LocalDateTime.of(2022, 8, 15, 10, 20, 30, 400_000_000);
        LocalTime expected = LocalTime.of(10, 20, 30, 400_000_000);
        LocalTime actual = LocalDateTimeConversions.toLocalTime(ldt, utcConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToAtomicLong() {
        LocalDateTime ldt = LocalDateTime.of(2000, 1, 1, 0, 0);
        long expected = LocalDateTimeConversions.toLong(ldt, utcConverter);
        AtomicLong actual = LocalDateTimeConversions.toAtomicLong(ldt, utcConverter);
        assertEquals(expected, actual.get());
    }

    @Test
    public void testToTimestamp() {
        LocalDateTime ldt = LocalDateTime.of(2025, 12, 31, 23, 59, 59, 999_000_000);
        Timestamp expected = Timestamp.from(ldt.atZone(utcZone).toInstant());
        Timestamp actual = LocalDateTimeConversions.toTimestamp(ldt, utcConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar_Utc() {
        LocalDateTime ldt = LocalDateTime.of(2023, 4, 5, 12, 0);
        Calendar actual = LocalDateTimeConversions.toCalendar(ldt, utcConverter);
        long expectedMillis = ldt.atZone(utcZone).toInstant().toEpochMilli();
        assertEquals(utcTimeZone, actual.getTimeZone());
        assertEquals(expectedMillis, actual.getTimeInMillis());
    }

    @Test
    public void testToCalendar_NewYork() {
        LocalDateTime ldt = LocalDateTime.of(2023, 4, 5, 12, 0);
        Calendar actual = LocalDateTimeConversions.toCalendar(ldt, nyConverter);
        long expectedMillis = ldt.atZone(nyZone).toInstant().toEpochMilli();
        assertEquals(nyTimeZone, actual.getTimeZone());
        assertEquals(expectedMillis, actual.getTimeInMillis());
    }

    @Test
    public void testToSqlDate() {
        LocalDateTime ldt = LocalDateTime.of(2022, 11, 30, 0, 0);
        java.sql.Date expected = new java.sql.Date(LocalDateTimeConversions.toLong(ldt, utcConverter));
        java.sql.Date actual = LocalDateTimeConversions.toSqlDate(ldt, utcConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDate() {
        LocalDateTime ldt = LocalDateTime.of(2022, 11, 30, 12, 45);
        Date expected = new Date(LocalDateTimeConversions.toLong(ldt, utcConverter));
        Date actual = LocalDateTimeConversions.toDate(ldt, utcConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigInteger() {
        LocalDateTime ldt = LocalDateTime.of(2021, 6, 15, 8, 30);
        BigInteger expected = BigInteger.valueOf(LocalDateTimeConversions.toLong(ldt, utcConverter));
        BigInteger actual = LocalDateTimeConversions.toBigInteger(ldt, utcConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigDecimal() {
        LocalDateTime ldt = LocalDateTime.of(2021, 6, 15, 8, 30);
        BigDecimal expected = new BigDecimal(LocalDateTimeConversions.toLong(ldt, utcConverter));
        BigDecimal actual = LocalDateTimeConversions.toBigDecimal(ldt, utcConverter);
        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    public void testToString() {
        LocalDateTime ldt = LocalDateTime.of(2022, 3, 14, 15, 9, 26, 535_000_000);
        String expected = ldt.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        String actual = LocalDateTimeConversions.toString(ldt, utcConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        LocalDateTime ldt = LocalDateTime.of(2022, 12, 25, 7, 30, 15);
        Map<?, ?> map = LocalDateTimeConversions.toMap(ldt, utcConverter);
        assertThat(map.keySet(), hasSize(2));
        assertEquals(ldt.toLocalDate().toString(), map.get("date"));
        assertEquals(ldt.toLocalTime().toString(), map.get("time"));
    }

    /* ---------------------------------------------------------------------- */
    /* Edge case / exception tests                                           */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullInput() {
        LocalDateTimeConversions.toZonedDateTime(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToOffsetDateTime_NullInput() {
        LocalDateTimeConversions.toOffsetDateTime(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToInstant_NullInput() {
        LocalDateTimeConversions.toInstant(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInput() {
        LocalDateTimeConversions.toLong(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_NullInput() {
        LocalDateTimeConversions.toDouble(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDateTime_NullInput() {
        LocalDateTimeConversions.toLocalDateTime(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDate_NullInput() {
        LocalDateTimeConversions.toLocalDate(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTime_NullInput() {
        LocalDateTimeConversions.toLocalTime(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_NullInput() {
        LocalDateTimeConversions.toAtomicLong(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToTimestamp_NullInput() {
        LocalDateTimeConversions.toTimestamp(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendar_NullInput() {
        LocalDateTimeConversions.toCalendar(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToSqlDate_NullInput() {
        LocalDateTimeConversions.toSqlDate(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToDate_NullInput() {
        LocalDateTimeConversions.toDate(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullInput() {
        LocalDateTimeConversions.toBigInteger(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullInput() {
        LocalDateTimeConversions.toBigDecimal(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullInput() {
        LocalDateTimeConversions.toString(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput() {
        LocalDateTimeConversions.toMap(null, utcConverter);
    }

    /* ---------------------------------------------------------------------- */
    /* Additional edge scenarios (extreme dates)                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testExtremeFutureDate_Utc() {
        LocalDateTime ldt = LocalDateTime.of(9999, 12, 31, 23, 59, 59);
        ZonedDateTime zdt = LocalDateTimeConversions.toZonedDateTime(ldt, utcConverter);
        assertEquals(ldt, zdt.toLocalDateTime());
        // Verify that conversion to epoch milli does not overflow (will be a large positive number)
        long epochMilli = LocalDateTimeConversions.toLong(ldt, utcConverter);
        assertTrue(epochMilli > 0);
    }

    @Test
    public void testExtremePastDate_Utc() {
        LocalDateTime ldt = LocalDateTime.of(-9999, 1, 1, 0, 0);
        ZonedDateTime zdt = LocalDateTimeConversions.toZonedDateTime(ldt, utcConverter);
        assertEquals(ldt, zdt.toLocalDateTime());
        long epochMilli = LocalDateTimeConversions.toLong(ldt, utcConverter);
        assertTrue(epochMilli < 0);
    }
}
