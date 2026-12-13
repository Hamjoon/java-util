package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LocalDateTimeConversionsTest {

    /** Helper that creates a mock Converter returning the supplied ZoneId/TimeZone. */
    private static Converter mockConverter(ZoneId zoneId, TimeZone timeZone) {
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(zoneId);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(timeZone);

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        return mockConverter;
    }

    private static final ZoneId ZONE_UTC = ZoneId.of("UTC");
    private static final TimeZone TZ_UTC = TimeZone.getTimeZone("UTC");
    private static final Converter CONVERTER_UTC = mockConverter(ZONE_UTC, TZ_UTC);
    private static final LocalDateTime SAMPLE_LDT = LocalDateTime.of(2023, Month.MARCH, 25, 12, 34, 56, 123_000_000);

    @Test
    public void testToZonedDateTime() {
        ZonedDateTime expected = ZonedDateTime.of(SAMPLE_LDT, ZONE_UTC);
        ZonedDateTime actual = LocalDateTimeConversions.toZonedDateTime(SAMPLE_LDT, CONVERTER_UTC);
        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime() {
        ZoneOffset expectedOffset = ZoneOffset.UTC; // UTC offset is zero
        OffsetDateTime expected = SAMPLE_LDT.atOffset(expectedOffset);
        OffsetDateTime actual = LocalDateTimeConversions.toOffsetDateTime(SAMPLE_LDT, CONVERTER_UTC);
        assertEquals(expected, actual);
    }

    @Test
    public void testToInstant() {
        Instant expected = SAMPLE_LDT.atZone(ZONE_UTC).toInstant();
        Instant actual = LocalDateTimeConversions.toInstant(SAMPLE_LDT, CONVERTER_UTC);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLong() {
        long expected = SAMPLE_LDT.atZone(ZONE_UTC).toInstant().toEpochMilli();
        long actual = LocalDateTimeConversions.toLong(SAMPLE_LDT, CONVERTER_UTC);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDouble() {
        double expected = (double) LocalDateTimeConversions.toLong(SAMPLE_LDT, CONVERTER_UTC);
        double actual = LocalDateTimeConversions.toDouble(SAMPLE_LDT, CONVERTER_UTC);
        assertEquals(expected, actual, 0.0);
    }

    @Test
    public void testToLocalDateTime() {
        LocalDateTime expected = SAMPLE_LDT;
        LocalDateTime actual = LocalDateTimeConversions.toLocalDateTime(SAMPLE_LDT, CONVERTER_UTC);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDate() {
        LocalDate expected = SAMPLE_LDT.toLocalDate();
        LocalDate actual = LocalDateTimeConversions.toLocalDate(SAMPLE_LDT, CONVERTER_UTC);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalTime() {
        LocalTime expected = SAMPLE_LDT.toLocalTime();
        LocalTime actual = LocalDateTimeConversions.toLocalTime(SAMPLE_LDT, CONVERTER_UTC);
        assertEquals(expected, actual);
    }

    @Test
    public void testToAtomicLong() {
        long expected = LocalDateTimeConversions.toLong(SAMPLE_LDT, CONVERTER_UTC);
        AtomicLong actual = LocalDateTimeConversions.toAtomicLong(SAMPLE_LDT, CONVERTER_UTC);
        assertEquals(expected, actual.get());
    }

    @Test
    public void testToTimestamp() {
        Timestamp expected = Timestamp.from(SAMPLE_LDT.atZone(ZONE_UTC).toInstant());
        Timestamp actual = LocalDateTimeConversions.toTimestamp(SAMPLE_LDT, CONVERTER_UTC);
        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar() {
        ZonedDateTime zdt = SAMPLE_LDT.atZone(ZONE_UTC);
        Calendar expected = Calendar.getInstance(TZ_UTC);
        expected.setTimeInMillis(zdt.toInstant().toEpochMilli());

        Calendar actual = LocalDateTimeConversions.toCalendar(SAMPLE_LDT, CONVERTER_UTC);
        assertEquals(expected.getTimeInMillis(), actual.getTimeInMillis());
        assertEquals(expected.getTimeZone(), actual.getTimeZone());
    }

    @Test
    public void testToSqlDate() {
        java.sql.Date expected = java.sql.Date.valueOf(SAMPLE_LDT.toLocalDate());
        java.sql.Date actual = LocalDateTimeConversions.toSqlDate(SAMPLE_LDT, CONVERTER_UTC);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDate() {
        Date expected = new Date(SAMPLE_LDT.atZone(ZONE_UTC).toInstant().toEpochMilli());
        Date actual = LocalDateTimeConversions.toDate(SAMPLE_LDT, CONVERTER_UTC);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigInteger() {
        Instant instant = SAMPLE_LDT.atZone(ZONE_UTC).toInstant();
        BigInteger expected = BigInteger.valueOf(instant.toEpochMilli());
        BigInteger actual = LocalDateTimeConversions.toBigInteger(SAMPLE_LDT, CONVERTER_UTC);
        // The conversion should preserve the epoch‑millisecond value
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigDecimal() {
        Instant instant = SAMPLE_LDT.atZone(ZONE_UTC).toInstant();
        BigDecimal expected = BigDecimal.valueOf(instant.toEpochMilli());
        BigDecimal actual = LocalDateTimeConversions.toBigDecimal(SAMPLE_LDT, CONVERTER_UTC);
        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    public void testToYear() {
        Year expected = Year.of(SAMPLE_LDT.getYear());
        Year actual = LocalDateTimeConversions.toYear(SAMPLE_LDT, CONVERTER_UTC);
        assertEquals(expected, actual);
    }

    @Test
    public void testToYearMonth() {
        YearMonth expected = YearMonth.of(SAMPLE_LDT.getYear(), SAMPLE_LDT.getMonth());
        YearMonth actual = LocalDateTimeConversions.toYearMonth(SAMPLE_LDT, CONVERTER_UTC);
        assertEquals(expected, actual);
    }

    @Test
    public void testToMonthDay() {
        MonthDay expected = MonthDay.of(SAMPLE_LDT.getMonth(), SAMPLE_LDT.getDayOfMonth());
        MonthDay actual = LocalDateTimeConversions.toMonthDay(SAMPLE_LDT, CONVERTER_UTC);
        assertEquals(expected, actual);
    }

    @Test
    public void testToString() {
        String expected = SAMPLE_LDT.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        String actual = LocalDateTimeConversions.toString(SAMPLE_LDT, CONVERTER_UTC);
        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        Map<?, ?> map = LocalDateTimeConversions.toMap(SAMPLE_LDT, CONVERTER_UTC);
        assertThat(map, aMapWithSize(1));
        assertTrue(map.containsKey(MapConversions.LOCAL_DATE_TIME));
        assertEquals(SAMPLE_LDT.toString(), map.get(MapConversions.LOCAL_DATE_TIME));
    }
}
