package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class TimestampConversionsTest {

    /** Helper creates a Converter whose options are set to UTC – this removes any dependence on the host JVM defaults. */
    private static Converter utcConverter() {
        ConverterOptions options = new ConverterOptions();
        // The real ConverterOptions class provides these setters (they exist in the library).
        options.setZoneId(ZoneOffset.UTC);
        options.setTimeZone(TimeZone.getTimeZone("UTC"));
        return new Converter(options);
    }

    /** Creates a Timestamp from a LocalDateTime and a nanosecond fraction. */
    private static Timestamp ts(int year, int month, int day, int hour, int minute, int second,
                               int nanoOfSecond) {
        LocalDateTime ldt = LocalDateTime.of(year, month, day, hour, minute, second, nanoOfSecond);
        return Timestamp.valueOf(ldt);
    }

    @Test
    public void testToDouble_MillisecondPrecision() {
        // 2023‑03‑25T12:34:56.789Z  (exactly millisecond precision)
        Timestamp timestamp = ts(2023, 3, 25, 12, 34, 56, 789_000_000);
        Converter converter = utcConverter();

        double actual = TimestampConversions.toDouble(timestamp, converter);

        // Expected: milliseconds since epoch expressed as seconds with fraction.
        double expected = timestamp.getTime() / 1000.0; // getTime() is ms, %1_000_000 == 0
        assertEquals(expected, actual, 1e-12);
    }

    @Test
    public void testToDouble_NanosecondPrecision() {
        // 2023‑03‑25T12:34:56.789123456Z  (nanosecond precision)
        Timestamp timestamp = ts(2023, 3, 25, 12, 34, 56, 789_123_456);
        Converter converter = utcConverter();

        double actual = TimestampConversions.toDouble(timestamp, converter);

        // Compute expected double manually:
        // whole milliseconds part:
        double base = timestamp.getTime() / 1000.0;
        // extra nanoseconds beyond the millisecond:
        double extra = (timestamp.getNanos() % 1_000_000) / 1_000_000_000.0;
        double expected = base + extra;
        assertEquals(expected, actual, 1e-12);
    }

    @Test
    public void testToBigDecimal() {
        Timestamp timestamp = ts(2022, 5, 10, 1, 2, 3, 456_789_123);
        Converter converter = utcConverter();

        BigDecimal actual = TimestampConversions.toBigDecimal(timestamp, converter);

        // Expected: seconds since epoch + nanos as a decimal fraction.
        Instant instant = timestamp.toInstant();
        long epochSeconds = instant.getEpochSecond();
        int nanos = instant.getNano();
        BigDecimal expected = BigDecimal.valueOf(epochSeconds).add(BigDecimal.valueOf(nanos, 9));
        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    public void testToBigInteger() {
        Timestamp timestamp = ts(2021, 12, 31, 23, 59, 59, 999_999_999);
        Converter converter = utcConverter();

        BigInteger actual = TimestampConversions.toBigInteger(timestamp, converter);

        // Expected: total nanoseconds since epoch.
        Instant instant = timestamp.toInstant();
        long seconds = instant.getEpochSecond();
        int nanos = instant.getNano();
        BigInteger expected = BigInteger.valueOf(seconds).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(nanos));
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDateTime() {
        Timestamp timestamp = ts(2020, 2, 29, 6, 30, 15, 0);
        Converter converter = utcConverter();

        LocalDateTime actual = TimestampConversions.toLocalDateTime(timestamp, converter);
        LocalDateTime expected = timestamp.toInstant().atZone(ZoneOffset.UTC).toLocalDateTime();

        assertEquals(expected, actual);
    }

    @Test
    public void testToDuration() {
        Timestamp timestamp = ts(1970, 1, 2, 0, 0, 0, 123_456_789);
        Converter converter = utcConverter();

        Duration actual = TimestampConversions.toDuration(timestamp, converter);
        Duration expected = Duration.between(Instant.EPOCH, timestamp.toInstant());

        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime() {
        Timestamp timestamp = ts(2019, 7, 4, 12, 0, 0, 0);
        Converter converter = utcConverter();

        OffsetDateTime actual = TimestampConversions.toOffsetDateTime(timestamp, converter);
        OffsetDateTime expected = ZonedDateTime.ofInstant(timestamp.toInstant(), ZoneOffset.UTC).toOffsetDateTime();

        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar() {
        Timestamp timestamp = ts(2018, 11, 30, 23, 59, 59, 0);
        Converter converter = utcConverter();

        Calendar actual = TimestampConversions.toCalendar(timestamp, converter);
        Calendar expected = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        expected.setTimeInMillis(timestamp.getTime());

        assertEquals(expected.getTimeInMillis(), actual.getTimeInMillis());
        assertEquals(expected.getTimeZone(), actual.getTimeZone());
    }

    @Test
    public void testToDate() {
        Timestamp timestamp = ts(2017, 6, 15, 8, 45, 30, 250_000_000);
        Converter converter = utcConverter();

        Date actual = TimestampConversions.toDate(timestamp, converter);
        Date expected = Date.from(timestamp.toInstant());

        assertEquals(expected, actual);
    }

    @Test
    public void testToSqlDate() {
        Timestamp timestamp = ts(2016, 1, 1, 0, 0, 0, 0);
        Converter converter = utcConverter();

        java.sql.Date actual = TimestampConversions.toSqlDate(timestamp, converter);
        java.sql.Date expected = java.sql.Date.valueOf(
                timestamp.toInstant().atZone(ZoneOffset.UTC).toLocalDate());

        assertEquals(expected, actual);
    }

    @Test
    public void testToLong() {
        Timestamp timestamp = ts(2015, 12, 31, 23, 59, 59, 0);
        Converter converter = utcConverter();

        long actual = TimestampConversions.toLong(timestamp, converter);
        assertEquals(timestamp.getTime(), actual);
    }

    @Test
    public void testToYear() {
        Timestamp timestamp = ts(2014, 4, 5, 12, 0, 0, 0);
        Converter converter = utcConverter();

        Year actual = TimestampConversions.toYear(timestamp, converter);
        Year expected = Year.from(timestamp.toInstant().atZone(ZoneOffset.UTC).toLocalDate());

        assertEquals(expected, actual);
    }

    @Test
    public void testToYearMonth() {
        Timestamp timestamp = ts(2013, 5, 31, 23, 0, 0, 0);
        Converter converter = utcConverter();

        YearMonth actual = TimestampConversions.toYearMonth(timestamp, converter);
        YearMonth expected = YearMonth.from(timestamp.toInstant().atZone(ZoneOffset.UTC).toLocalDate());

        assertEquals(expected, actual);
    }

    @Test
    public void testToMonthDay() {
        Timestamp timestamp = ts(2012, 2, 29, 6, 0, 0, 0);
        Converter converter = utcConverter();

        MonthDay actual = TimestampConversions.toMonthDay(timestamp, converter);
        MonthDay expected = MonthDay.from(timestamp.toInstant().atZone(ZoneOffset.UTC).toLocalDate());

        assertEquals(expected, actual);
    }

    @Test
    public void testToString_MillisecondPrecision() {
        // Nanos exactly divisible by 1_000_000 → millisecond pattern
        Timestamp timestamp = ts(2022, 8, 15, 10, 20, 30, 500_000_000);
        Converter converter = utcConverter();

        String actual = TimestampConversions.toString(timestamp, converter);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
                .withZone(ZoneOffset.UTC);
        String expected = fmt.format(timestamp.toInstant());

        assertEquals(expected, actual);
    }

    @Test
    public void testToString_NanosecondPrecision() {
        // Nanos not divisible by 1_000_000 → nanosecond pattern
        Timestamp timestamp = ts(2022, 8, 15, 10, 20, 30, 500_123_456);
        Converter converter = utcConverter();

        String actual = TimestampConversions.toString(timestamp, converter);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSSSS'Z'")
                .withZone(ZoneOffset.UTC);
        String expected = fmt.format(timestamp.toInstant());

        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        Timestamp timestamp = ts(2021, 12, 31, 23, 59, 59, 999_000_000);
        Converter converter = utcConverter();

        Map<String, Object> actual = TimestampConversions.toMap(timestamp, converter);
        assertTrue(actual.containsKey(MapConversions.TIMESTAMP));

        String stringFromMap = (String) actual.get(MapConversions.TIMESTAMP);
        String expectedString = TimestampConversions.toString(timestamp, converter);
        assertEquals(expectedString, stringFromMap);
    }
}
