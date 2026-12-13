package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class LocalDateTimeConversionsTest {

    /** Helper that creates a Converter whose options return UTC zone / time‑zone. */
    private static Converter createUtcConverter() {
        // Mock the ConverterOptions to return UTC ZoneId and TimeZone
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        Mockito.when(options.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));

        // Mock the Converter to return the mocked options
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        return converter;
    }

    private static final LocalDateTime SAMPLE_LDT = LocalDateTime.of(
            2023, Month.MARCH.getValue(), 15,
            12, 30, 45, 123_456_789); // 2023‑03‑15T12:30:45.123456789

    @Test
    public void testToZonedDateTime() {
        Converter converter = createUtcConverter();
        ZonedDateTime zdt = LocalDateTimeConversions.toZonedDateTime(SAMPLE_LDT, converter);
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
        assertEquals(SAMPLE_LDT, zdt.toLocalDateTime());
    }

    @Test
    public void testToOffsetDateTime() {
        Converter converter = createUtcConverter();
        OffsetDateTime odt = LocalDateTimeConversions.toOffsetDateTime(SAMPLE_LDT, converter);
        // UTC offset is +00:00
        assertEquals(ZoneOffset.UTC, odt.getOffset());
        assertEquals(SAMPLE_LDT, odt.toLocalDateTime());
    }

    @Test
    public void testToInstant() {
        Converter converter = createUtcConverter();
        Instant instant = LocalDateTimeConversions.toInstant(SAMPLE_LDT, converter);
        ZonedDateTime expected = ZonedDateTime.of(SAMPLE_LDT, ZoneId.of("UTC"));
        assertEquals(expected.toInstant(), instant);
    }

    @Test
    public void testToLong() {
        Converter converter = createUtcConverter();
        long epochMilli = LocalDateTimeConversions.toLong(SAMPLE_LDT, converter);
        Instant instant = LocalDateTimeConversions.toInstant(SAMPLE_LDT, converter);
        assertEquals(instant.toEpochMilli(), epochMilli);
    }

    @Test
    public void testToDouble() {
        Converter converter = createUtcConverter();
        double d = LocalDateTimeConversions.toDouble(SAMPLE_LDT, converter);
        // The implementation delegates to InstantConversions.toDouble,
        // which for a UTC instant is effectively the epoch milli as double.
        double expected = (double) LocalDateTimeConversions.toLong(SAMPLE_LDT, converter);
        assertEquals(expected, d, 0.0);
    }

    @Test
    public void testToLocalDateTime() {
        Converter converter = createUtcConverter();
        LocalDateTime ldt = LocalDateTimeConversions.toLocalDateTime(SAMPLE_LDT, converter);
        assertEquals(SAMPLE_LDT, ldt);
    }

    @Test
    public void testToLocalDate() {
        Converter converter = createUtcConverter();
        LocalDate date = LocalDateTimeConversions.toLocalDate(SAMPLE_LDT, converter);
        assertEquals(SAMPLE_LDT.toLocalDate(), date);
    }

    @Test
    public void testToLocalTime() {
        Converter converter = createUtcConverter();
        LocalTime time = LocalDateTimeConversions.toLocalTime(SAMPLE_LDT, converter);
        assertEquals(SAMPLE_LDT.toLocalTime(), time);
    }

    @Test
    public void testToAtomicLong() {
        Converter converter = createUtcConverter();
        AtomicLong atomic = LocalDateTimeConversions.toAtomicLong(SAMPLE_LDT, converter);
        assertEquals(LocalDateTimeConversions.toLong(SAMPLE_LDT, converter), atomic.get());
    }

    @Test
    public void testToTimestamp() {
        Converter converter = createUtcConverter();
        Timestamp ts = LocalDateTimeConversions.toTimestamp(SAMPLE_LDT, converter);
        Instant instant = LocalDateTimeConversions.toInstant(SAMPLE_LDT, converter);
        assertEquals(Timestamp.from(instant), ts);
    }

    @Test
    public void testToCalendar() {
        Converter converter = createUtcConverter();
        Calendar cal = LocalDateTimeConversions.toCalendar(SAMPLE_LDT, converter);
        long expectedMillis = LocalDateTimeConversions.toLong(SAMPLE_LDT, converter);
        assertEquals(expectedMillis, cal.getTimeInMillis());
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
    }

    @Test
    public void testToSqlDate() {
        Converter converter = createUtcConverter();
        java.sql.Date sqlDate = LocalDateTimeConversions.toSqlDate(SAMPLE_LDT, converter);
        LocalDate expected = SAMPLE_LDT.toLocalDate();
        assertEquals(java.sql.Date.valueOf(expected), sqlDate);
    }

    @Test
    public void testToDate() {
        Converter converter = createUtcConverter();
        Date date = LocalDateTimeConversions.toDate(SAMPLE_LDT, converter);
        assertEquals(LocalDateTimeConversions.toLong(SAMPLE_LDT, converter), date.getTime());
    }

    @Test
    public void testToBigInteger() {
        Converter converter = createUtcConverter();
        BigInteger bi = LocalDateTimeConversions.toBigInteger(SAMPLE_LDT, converter);
        Instant instant = LocalDateTimeConversions.toInstant(SAMPLE_LDT, converter);
        BigInteger expected = InstantConversions.toBigInteger(instant, converter);
        assertEquals(expected, bi);
    }

    @Test
    public void testToBigDecimal() {
        Converter converter = createUtcConverter();
        BigDecimal bd = LocalDateTimeConversions.toBigDecimal(SAMPLE_LDT, converter);
        Instant instant = LocalDateTimeConversions.toInstant(SAMPLE_LDT, converter);
        BigDecimal expected = InstantConversions.toBigDecimal(instant, converter);
        assertEquals(0, expected.compareTo(bd));
    }

    @Test
    public void testToYear() {
        Converter converter = createUtcConverter();
        Year year = LocalDateTimeConversions.toYear(SAMPLE_LDT, converter);
        assertEquals(Year.of(2023), year);
    }

    @Test
    public void testToYearMonth() {
        Converter converter = createUtcConverter();
        YearMonth ym = LocalDateTimeConversions.toYearMonth(SAMPLE_LDT, converter);
        assertEquals(YearMonth.of(2023, 3), ym);
    }

    @Test
    public void testToMonthDay() {
        Converter converter = createUtcConverter();
        MonthDay md = LocalDateTimeConversions.toMonthDay(SAMPLE_LDT, converter);
        assertEquals(MonthDay.of(3, 15), md);
    }

    @Test
    public void testToString() {
        Converter converter = createUtcConverter();
        String s = LocalDateTimeConversions.toString(SAMPLE_LDT, converter);
        assertEquals(SAMPLE_LDT.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME), s);
    }

    @Test
    public void testToMap() {
        Converter converter = createUtcConverter();
        Map<?, ?> map = LocalDateTimeConversions.toMap(SAMPLE_LDT, converter);
        assertThat(map, Matchers.aMapWithSize(1));
        // The constant key is defined in MapConversions.LOCAL_DATE_TIME – we know its value is "localDateTime"
        assertEquals(SAMPLE_LDT.toString(), map.get("localDateTime"));
    }
}
