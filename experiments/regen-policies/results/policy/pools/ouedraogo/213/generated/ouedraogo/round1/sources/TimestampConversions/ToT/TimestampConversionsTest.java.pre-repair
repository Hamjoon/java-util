package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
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

public class TimestampConversionsTest {

    /** Helper to create a Converter whose options return the supplied ZoneId/TimeZone. */
    private static Converter converterWithZone(ZoneId zoneId) {
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getZoneId()).thenReturn(zoneId);
        Mockito.when(options.getTimeZone()).thenReturn(TimeZone.getTimeZone(zoneId));
        return new Converter(options);
    }

    /** Helper to create a Timestamp with the given epoch milli and nanos fraction (0‑999_999). */
    private static Timestamp createTimestamp(long epochMilli, int extraNanos) {
        Timestamp ts = new Timestamp(epochMilli);
        // Timestamp stores nanos as the total nanosecond fraction of the second.
        // Preserve the millisecond part already encoded in epochMilli.
        int millis = (int) (epochMilli % 1000);
        int nanosFromMillis = millis * 1_000_000;
        ts.setNanos(nanosFromMillis + extraNanos);
        return ts;
    }

    @Test
    public void testToDouble_MillisecondPrecision() {
        // Timestamp exactly on a millisecond boundary (nanos % 1_000_000 == 0)
        Timestamp ts = createTimestamp(1_600_000_000_123L, 0); // 2020‑09‑13T12:26:40.123Z
        Converter conv = converterWithZone(ZoneOffset.UTC);
        double result = TimestampConversions.toDouble(ts, conv);

        Duration d = Duration.between(Instant.EPOCH, ts.toInstant());
        double expected = BigDecimalConversions.secondsAndNanosToDouble(d.getSeconds(), d.getNano()).doubleValue();

        assertEquals(expected, result, 0.0);
    }

    @Test
    public void testToDouble_NanosecondPrecision() {
        // Timestamp with additional nanoseconds beyond the millisecond precision
        Timestamp ts = createTimestamp(1_600_000_000_123L, 456_789); // extra 456,789 ns
        Converter conv = converterWithZone(ZoneOffset.UTC);
        double result = TimestampConversions.toDouble(ts, conv);

        Duration d = Duration.between(Instant.EPOCH, ts.toInstant());
        double expected = BigDecimalConversions.secondsAndNanosToDouble(d.getSeconds(), d.getNano()).doubleValue();

        assertEquals(expected, result, 0.0);
    }

    @Test
    public void testToBigDecimal() {
        Timestamp ts = createTimestamp(0L, 0);
        Converter conv = converterWithZone(ZoneOffset.UTC);
        BigDecimal bd = TimestampConversions.toBigDecimal(ts, conv);
        assertEquals(BigDecimal.ZERO, bd);
    }

    @Test
    public void testToBigInteger() {
        Timestamp ts = createTimestamp(0L, 0);
        Converter conv = converterWithZone(ZoneOffset.UTC);
        BigInteger bi = TimestampConversions.toBigInteger(ts, conv);
        assertEquals(BigInteger.ZERO, bi);
    }

    @Test
    public void testToLocalDateTime_WithZone() {
        // Use a non‑UTC zone to verify conversion respects the supplied ZoneId
        ZoneId zone = ZoneId.of("America/New_York"); // UTC‑05:00 (standard time)
        Timestamp ts = Timestamp.valueOf("2021-03-14 02:30:00.0"); // DST transition moment
        Converter conv = converterWithZone(zone);

        LocalDateTime ldt = TimestampConversions.toLocalDateTime(ts, conv);
        // The instant is 2021‑03‑14T07:30:00Z; in New York it should be 2021‑03‑14T02:30
        assertThat(ldt, is(LocalDateTime.of(2021, 3, 14, 2, 30, 0)));
    }

    @Test
    public void testToDuration() {
        Timestamp ts = Timestamp.valueOf("1970-01-01 00:00:01.500"); // 1.5 seconds after epoch
        Converter conv = converterWithZone(ZoneOffset.UTC);
        Duration d = TimestampConversions.toDuration(ts, conv);
        assertEquals(1, d.getSeconds());
        assertEquals(500_000_000, d.getNano());
    }

    @Test
    public void testToOffsetDateTime() {
        ZoneId zone = ZoneId.of("Europe/Paris"); // UTC+01:00 (standard)
        Timestamp ts = Timestamp.valueOf("2022-12-25 12:00:00.0");
        Converter conv = converterWithZone(zone);

        OffsetDateTime odt = TimestampConversions.toOffsetDateTime(ts, conv);
        assertEquals(ZoneOffset.ofHours(1), odt.getOffset());
        assertEquals(LocalDateTime.of(2022, 12, 25, 12, 0), odt.toLocalDateTime());
    }

    @Test
    public void testToCalendar() {
        ZoneId zone = ZoneId.of("Asia/Tokyo"); // UTC+09:00
        Timestamp ts = Timestamp.valueOf("2020-01-01 00:00:00.0");
        Converter conv = converterWithZone(zone);

        Calendar cal = TimestampConversions.toCalendar(ts, conv);
        assertEquals(TimeZone.getTimeZone(zone), cal.getTimeZone());
        assertEquals(2020, cal.get(Calendar.YEAR));
        assertEquals(Calendar.JANUARY, cal.get(Calendar.MONTH));
        assertEquals(1, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(0, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, cal.get(Calendar.MINUTE));
        assertEquals(0, cal.get(Calendar.SECOND));
        assertEquals(0, cal.get(Calendar.MILLISECOND));
    }

    @Test
    public void testToDate() {
        Timestamp ts = Timestamp.valueOf("2021-07-20 15:45:30.123");
        Converter conv = converterWithZone(ZoneOffset.UTC);
        Date date = TimestampConversions.toDate(ts, conv);
        assertEquals(Date.from(ts.toInstant()), date);
    }

    @Test
    public void testToSqlDate() {
        Timestamp ts = Timestamp.valueOf("2022-02-28 23:59:59.999");
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        java.sql.Date sqlDate = TimestampConversions.toSqlDate(ts, conv);
        assertEquals(java.sql.Date.valueOf("2022-02-28"), sqlDate);
    }

    @Test
    public void testToLong() {
        Timestamp ts = new Timestamp(1_234_567_890L);
        ts.setNanos(123_456_789);
        Converter conv = converterWithZone(ZoneOffset.UTC);
        long value = TimestampConversions.toLong(ts, conv);
        assertEquals(1_234_567_890L, value);
    }

    @Test
    public void testToYear() {
        Timestamp ts = Timestamp.valueOf("1999-12-31 23:59:59.0");
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        Year year = TimestampConversions.toYear(ts, conv);
        assertEquals(Year.of(1999), year);
    }

    @Test
    public void testToYearMonth() {
        Timestamp ts = Timestamp.valueOf("2005-07-15 00:00:00.0");
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        YearMonth ym = TimestampConversions.toYearMonth(ts, conv);
        assertEquals(YearMonth.of(2005, 7), ym);
    }

    @Test
    public void testToMonthDay() {
        Timestamp ts = Timestamp.valueOf("2010-02-28 12:00:00.0");
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        MonthDay md = TimestampConversions.toMonthDay(ts, conv);
        assertEquals(MonthDay.of(2, 28), md);
    }

    @Test
    public void testToString_MillisecondPrecision() {
        // nanos divisible by 1_000_000 -> millisecond pattern
        Timestamp ts = createTimestamp(1_600_000_000_123L, 0);
        Converter conv = converterWithZone(ZoneOffset.UTC);
        String s = TimestampConversions.toString(ts, conv);
        // Expected format: yyyy-MM-dd'T'HH:mm:ss.SSS'Z'
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
                .withZone(ZoneOffset.UTC);
        String expected = fmt.format(ts.toInstant());
        assertEquals(expected, s);
    }

    @Test
    public void testToString_NanosecondPrecision() {
        // nanos NOT divisible by 1_000_000 -> nanosecond pattern
        Timestamp ts = createTimestamp(1_600_000_000_123L, 456_789);
        Converter conv = converterWithZone(ZoneOffset.UTC);
        String s = TimestampConversions.toString(ts, conv);
        // Expected format: yyyy-MM-dd'T'HH:mm:ss.SSSSSSSSS'Z'
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSSSS'Z'")
                .withZone(ZoneOffset.UTC);
        String expected = fmt.format(ts.toInstant());
        assertEquals(expected, s);
    }

    @Test
    public void testToMap() {
        Timestamp ts = Timestamp.valueOf("2023-05-01 10:20:30.0");
        Converter conv = converterWithZone(ZoneId.of("UTC"));
        Map<String, Object> map = TimestampConversions.toMap(ts, conv);
        assertEquals(1, map.size());
        Object value = map.values().iterator().next();
        assertTrue(value instanceof String);
        String expected = TimestampConversions.toString(ts, conv);
        assertEquals(expected, value);
    }

    @Test(expected = ClassCastException.class)
    public void testInvalidInputThrowsClassCastException() {
        // All conversion methods cast the input to Timestamp; passing a String should fail.
        Converter conv = converterWithZone(ZoneOffset.UTC);
        TimestampConversions.toLong("not a timestamp", conv);
    }
}
