package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Before;
import org.junit.Test;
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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class OffsetDateTimeConversionsTest {

    private Converter converter;
    private ConverterOptions options;
    private final OffsetDateTime sample = OffsetDateTime.of(
            2021, 12, 31, 23, 59, 58, 123_456_789, ZoneOffset.UTC);

    @Before
    public void setUp() {
        // Use Mockito to provide a deterministic time‑zone environment (UTC)
        converter = mock(Converter.class);
        options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
    }

    @Test
    public void testToInstant() {
        Instant expected = sample.toInstant();
        Instant actual = OffsetDateTimeConversions.toInstant(sample, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLongAndAtomicLong() {
        long expectedMillis = sample.toInstant().toEpochMilli();
        long actualMillis = OffsetDateTimeConversions.toLong(sample, converter);
        assertEquals(expectedMillis, actualMillis);

        AtomicLong atomic = OffsetDateTimeConversions.toAtomicLong(sample, converter);
        assertEquals(expectedMillis, atomic.get());
    }

    @Test
    public void testToDouble() {
        Instant instant = sample.toInstant();
        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000d;
        double actual = OffsetDateTimeConversions.toDouble(sample, converter);
        assertEquals(expected, actual, 1e-12);
    }

    @Test
    public void testToBigInteger() {
        Instant instant = sample.toInstant();
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(instant.getNano()));
        BigInteger actual = OffsetDateTimeConversions.toBigInteger(sample, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigDecimal() {
        Instant instant = sample.toInstant();
        BigDecimal seconds = new BigDecimal(instant.getEpochSecond());
        BigDecimal nanos = new BigDecimal(instant.getNano())
                .divide(new BigDecimal(1_000_000_000), BigDecimal.ROUND_UNNECESSARY);
        BigDecimal expected = seconds.add(nanos);
        BigDecimal actual = OffsetDateTimeConversions.toBigDecimal(sample, converter);
        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    public void testToLocalDateTimeDateAndTime() {
        ZonedDateTime zdt = sample.toInstant().atZone(ZoneId.of("UTC"));
        assertEquals(zdt.toLocalDateTime(),
                OffsetDateTimeConversions.toLocalDateTime(sample, converter));
        assertEquals(zdt.toLocalDate(),
                OffsetDateTimeConversions.toLocalDate(sample, converter));
        assertEquals(zdt.toLocalTime(),
                OffsetDateTimeConversions.toLocalTime(sample, converter));
    }

    @Test
    public void testToTimestamp() {
        Timestamp expected = Timestamp.from(sample.toInstant());
        Timestamp actual = OffsetDateTimeConversions.toTimestamp(sample, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar() {
        Calendar calendar = OffsetDateTimeConversions.toCalendar(sample, converter);
        assertEquals(TimeZone.getTimeZone("UTC"), calendar.getTimeZone());
        assertEquals(sample.toInstant().toEpochMilli(), calendar.getTimeInMillis());
    }

    @Test
    public void testToSqlDate() {
        java.sql.Date expected = java.sql.Date.valueOf(
                sample.atZoneSameInstant(ZoneId.of("UTC")).toLocalDate());
        java.sql.Date actual = OffsetDateTimeConversions.toSqlDate(sample, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToZonedDateTime() {
        ZonedDateTime expected = sample.toInstant().atZone(ZoneId.of("UTC"));
        ZonedDateTime actual = OffsetDateTimeConversions.toZonedDateTime(sample, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDate() {
        Date expected = new Date(sample.toInstant().toEpochMilli());
        Date actual = OffsetDateTimeConversions.toDate(sample, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetTime() {
        OffsetTime expected = sample.toOffsetTime();
        OffsetTime actual = OffsetDateTimeConversions.toOffsetTime(sample, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToYearMonthAndYearAndMonthDay() {
        LocalDate localDate = sample.atZoneSameInstant(ZoneId.of("UTC")).toLocalDate();

        Year expectedYear = Year.from(localDate);
        YearMonth expectedYearMonth = YearMonth.from(localDate);
        MonthDay expectedMonthDay = MonthDay.from(localDate);

        assertEquals(expectedYear, OffsetDateTimeConversions.toYear(sample, converter));
        assertEquals(expectedYearMonth, OffsetDateTimeConversions.toYearMonth(sample, converter));
        assertEquals(expectedMonthDay, OffsetDateTimeConversions.toMonthDay(sample, converter));
    }

    @Test
    public void testToString() {
        String expected = sample.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        String actual = OffsetDateTimeConversions.toString(sample, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        Map<String, Object> map = OffsetDateTimeConversions.toMap(sample, converter);
        assertThat(map, aMapWithSize(1));
        // The key used by OffsetDateTimeConversions is MapConversions.OFFSET_DATE_TIME.
        // Since we cannot reference that constant without the class, we assert the key string.
        assertTrue(map.containsKey("offsetDateTime"));
        assertEquals(OffsetDateTimeConversions.toString(sample, converter), map.get("offsetDateTime"));
    }
}
