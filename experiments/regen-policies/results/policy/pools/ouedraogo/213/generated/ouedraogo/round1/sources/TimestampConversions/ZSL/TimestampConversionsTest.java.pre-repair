package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimestampConversionsTest {

    private static final ZoneId UTC_ZONE = ZoneId.of("UTC");
    private static final TimeZone UTC_TZ = TimeZone.getTimeZone("UTC");

    private Converter createUtcConverter() {
        ConverterOptions options = new ConverterOptions();
        // Assuming these setters exist – they are required by TimestampConversions
        options.setZoneId(UTC_ZONE);
        options.setTimeZone(UTC_TZ);
        return new Converter(options);
    }

    private Timestamp createTimestamp(long epochMilli, int nanos) {
        Timestamp ts = new Timestamp(epochMilli);
        ts.setNanos(nanos);
        return ts;
    }

    @Test
    public void testToDouble_MillisecondPrecision() {
        Converter converter = createUtcConverter();
        // 1 second + 250 milliseconds = 1250 ms
        Timestamp ts = createTimestamp(1_250L, 250_000_000);
        double actual = TimestampConversions.toDouble(ts, converter);
        double expected = 1.25; // 1 second + 0.25
        assertEquals(expected, actual, 1e-12);
    }

    @Test
    public void testToDouble_NanosecondPrecision() {
        Converter converter = createUtcConverter();
        // 2 seconds + 123,456,789 nanoseconds
        Timestamp ts = createTimestamp(2_000L, 123_456_789);
        double actual = TimestampConversions.toDouble(ts, converter);
        double expected = 2.123456789;
        assertEquals(expected, actual, 1e-12);
    }

    @Test
    public void testToBigDecimal() {
        Converter converter = createUtcConverter();
        Timestamp ts = createTimestamp(5_000L, 500_000_000); // 5 seconds + 0.5
        BigDecimal actual = TimestampConversions.toBigDecimal(ts, converter);

        Instant instant = ts.toInstant();
        BigDecimal seconds = BigDecimal.valueOf(instant.getEpochSecond());
        BigDecimal nanos = BigDecimal.valueOf(instant.getNano()).divide(BigDecimal.valueOf(1_000_000_000));
        BigDecimal expected = seconds.add(nanos);

        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    public void testToBigInteger() {
        Converter converter = createUtcConverter();
        Timestamp ts = createTimestamp(8_000L, 0);
        BigInteger actual = TimestampConversions.toBigInteger(ts, converter);
        Instant instant = ts.toInstant();
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond());
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDateTime() {
        Converter converter = createUtcConverter();
        Timestamp ts = createTimestamp(1_600_000_000_000L, 0); // arbitrary moment
        LocalDateTime expected = ts.toInstant().atZone(UTC_ZONE).toLocalDateTime();
        LocalDateTime actual = TimestampConversions.toLocalDateTime(ts, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDuration() {
        Converter converter = createUtcConverter();
        Timestamp ts = createTimestamp(3_456_789L, 0);
        Duration expected = Duration.between(Instant.EPOCH, ts.toInstant());
        Duration actual = TimestampConversions.toDuration(ts, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime() {
        Converter converter = createUtcConverter();
        Timestamp ts = createTimestamp(2_200_000_000L, 0);
        ZonedDateTime zdt = ZonedDateTime.ofInstant(ts.toInstant(), UTC_ZONE);
        OffsetDateTime expected = zdt.toOffsetDateTime();
        OffsetDateTime actual = TimestampConversions.toOffsetDateTime(ts, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar() {
        Converter converter = createUtcConverter();
        Timestamp ts = createTimestamp(9_999_999L, 0);
        Calendar cal = TimestampConversions.toCalendar(ts, converter);
        assertEquals(ts.getTime(), cal.getTimeInMillis());
        assertEquals(UTC_TZ, cal.getTimeZone());
    }

    @Test
    public void testToDate() {
        Converter converter = createUtcConverter();
        Timestamp ts = createTimestamp(12_345_678L, 0);
        Date expected = Date.from(ts.toInstant());
        Date actual = TimestampConversions.toDate(ts, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToSqlDate() {
        Converter converter = createUtcConverter();
        Timestamp ts = createTimestamp(0L, 0);
        java.sql.Date expected = java.sql.Date.valueOf(
                ts.toInstant().atZone(UTC_ZONE).toLocalDate()
        );
        java.sql.Date actual = TimestampConversions.toSqlDate(ts, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLong() {
        Converter converter = createUtcConverter();
        Timestamp ts = createTimestamp(123_456_789L, 0);
        long expected = ts.getTime();
        long actual = TimestampConversions.toLong(ts, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToYear() {
        Converter converter = createUtcConverter();
        Timestamp ts = createTimestamp(0L, 0); // 1970-01-01
        Year expected = Year.from(ts.toInstant().atZone(UTC_ZONE).toLocalDate());
        Year actual = TimestampConversions.toYear(ts, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToYearMonth() {
        Converter converter = createUtcConverter();
        Timestamp ts = createTimestamp(0L, 0);
        YearMonth expected = YearMonth.from(ts.toInstant().atZone(UTC_ZONE).toLocalDate());
        YearMonth actual = TimestampConversions.toYearMonth(ts, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToMonthDay() {
        Converter converter = createUtcConverter();
        Timestamp ts = createTimestamp(0L, 0);
        MonthDay expected = MonthDay.from(ts.toInstant().atZone(UTC_ZONE).toLocalDate());
        MonthDay actual = TimestampConversions.toMonthDay(ts, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToString_MillisecondPrecision() {
        Converter converter = createUtcConverter();
        // nanos divisible by 1_000_000 => millisecond pattern
        Timestamp ts = createTimestamp(1_600_000_000_000L, 123_000_000); // 123 ms
        String actual = TimestampConversions.toString(ts, converter);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
                .withZone(ZoneOffset.UTC);
        String expected = fmt.format(ts.toInstant());
        assertEquals(expected, actual);
    }

    @Test
    public void testToString_NanosecondPrecision() {
        Converter converter = createUtcConverter();
        // nanos NOT divisible by 1_000_000 => nanosecond pattern
        Timestamp ts = createTimestamp(1_600_000_000_000L, 123_456_789);
        String actual = TimestampConversions.toString(ts, converter);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSSSS'Z'")
                .withZone(ZoneOffset.UTC);
        String expected = fmt.format(ts.toInstant());
        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        Converter converter = createUtcConverter();
        Timestamp ts = createTimestamp(0L, 0);
        Map<String, Object> map = TimestampConversions.toMap(ts, converter);
        assertEquals(1, map.size());
        String expectedValue = TimestampConversions.toString(ts, converter);
        assertTrue(map.containsValue(expectedValue));
    }
}
