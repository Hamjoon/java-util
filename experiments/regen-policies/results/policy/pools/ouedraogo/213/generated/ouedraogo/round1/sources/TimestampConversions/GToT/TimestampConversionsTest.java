package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Before;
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

    private Converter converter;
    private ConverterOptions options;

    @Before
    public void setUp() {
        // Create a mock ConverterOptions that always returns UTC zone / timezone
        options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getZoneId()).thenReturn(ZoneOffset.UTC);
        Mockito.when(options.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));

        // Mock the Converter to return the mocked options
        converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
    }

    /* ----------------------------------------------------------------------
     * Helper to create a Timestamp from an instant with optional nanos.
     * ---------------------------------------------------------------------- */
    private Timestamp ts(Instant instant) {
        Timestamp t = Timestamp.from(instant);
        // Timestamp.from sets nanos correctly from the instant, but we keep the method
        // because some tests need to tweak nanos manually.
        return t;
    }

    /* ----------------------------------------------------------------------
     * 1. toDouble
     * ---------------------------------------------------------------------- */
    @Test
    public void testToDoubleTypical() {
        Instant instant = Instant.parse("2023-03-01T12:34:56.789Z");
        Timestamp ts = ts(instant);
        double result = TimestampConversions.toDouble(ts, converter);
        // Expected double = seconds + nanos/1e9
        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000.0;
        assertEquals(expected, result, 1e-12);
    }

    @Test(expected = ClassCastException.class)
    public void testToDoubleWithWrongType() {
        TimestampConversions.toDouble("not a timestamp", converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToDoubleWithNull() {
        TimestampConversions.toDouble(null, converter);
    }

    /* ----------------------------------------------------------------------
     * 2. toBigDecimal
     * ---------------------------------------------------------------------- */
    @Test
    public void testToBigDecimalTypical() {
        Instant instant = Instant.parse("2021-12-31T23:59:59.123456789Z");
        Timestamp ts = ts(instant);
        BigDecimal bd = TimestampConversions.toBigDecimal(ts, converter);
        // InstantConversions.toBigDecimal uses seconds + nanos/1e9 as BigDecimal
        BigDecimal expected = BigDecimal.valueOf(instant.getEpochSecond())
                .add(BigDecimal.valueOf(instant.getNano(), 9));
        assertEquals(0, expected.compareTo(bd));
    }

    @Test(expected = ClassCastException.class)
    public void testToBigDecimalWrongType() {
        TimestampConversions.toBigDecimal(123, converter);
    }

    /* ----------------------------------------------------------------------
     * 3. toBigInteger
     * ---------------------------------------------------------------------- */
    @Test
    public void testToBigIntegerTypical() {
        Instant instant = Instant.ofEpochSecond(1_600_000_000L, 0);
        Timestamp ts = ts(instant);
        BigInteger bi = TimestampConversions.toBigInteger(ts, converter);
        // InstantConversions.toBigInteger returns epoch seconds as BigInteger
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond());
        assertEquals(expected, bi);
    }

    @Test(expected = ClassCastException.class)
    public void testToBigIntegerWrongType() {
        TimestampConversions.toBigInteger(new Object(), converter);
    }

    /* ----------------------------------------------------------------------
     * 4. toLocalDateTime
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLocalDateTimeUTC() {
        Instant instant = Instant.parse("2022-01-02T03:04:05.006Z");
        Timestamp ts = ts(instant);
        LocalDateTime ldt = TimestampConversions.toLocalDateTime(ts, converter);
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        assertEquals(expected, ldt);
    }

    @Test(expected = ClassCastException.class)
    public void testToLocalDateTimeWrongType() {
        TimestampConversions.toLocalDateTime(42, converter);
    }

    /* ----------------------------------------------------------------------
     * 5. toDuration
     * ---------------------------------------------------------------------- */
    @Test
    public void testToDurationFromEpoch() {
        Instant instant = Instant.EPOCH.plusSeconds(12345).plusNanos(678_900_000);
        Timestamp ts = ts(instant);
        Duration dur = TimestampConversions.toDuration(ts, converter);
        Duration expected = Duration.between(Instant.EPOCH, instant);
        assertEquals(expected, dur);
    }

    @Test
    public void testToDurationBeforeEpoch() {
        Instant instant = Instant.EPOCH.minusSeconds(10).minusNanos(500_000_000);
        Timestamp ts = ts(instant);
        Duration dur = TimestampConversions.toDuration(ts, converter);
        Duration expected = Duration.between(Instant.EPOCH, instant);
        assertEquals(expected, dur);
        assertTrue(dur.isNegative());
    }

    /* ----------------------------------------------------------------------
     * 6. toOffsetDateTime
     * ---------------------------------------------------------------------- */
    @Test
    public void testToOffsetDateTimeUTC() {
        Instant instant = Instant.parse("2020-06-15T12:00:00Z");
        Timestamp ts = ts(instant);
        OffsetDateTime odt = TimestampConversions.toOffsetDateTime(ts, converter);
        OffsetDateTime expected = instant.atOffset(ZoneOffset.UTC);
        assertEquals(expected, odt);
    }

    @Test(expected = ClassCastException.class)
    public void testToOffsetDateTimeWrongType() {
        TimestampConversions.toOffsetDateTime(new Date(), converter);
    }

    /* ----------------------------------------------------------------------
     * 7. toCalendar
     * ---------------------------------------------------------------------- */
    @Test
    public void testToCalendarUTC() {
        Instant instant = Instant.parse("1999-12-31T23:59:59.999Z");
        Timestamp ts = ts(instant);
        Calendar cal = TimestampConversions.toCalendar(ts, converter);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(instant.toEpochMilli(), cal.getTimeInMillis());
    }

    @Test(expected = ClassCastException.class)
    public void testToCalendarWrongType() {
        TimestampConversions.toCalendar("string", converter);
    }

    /* ----------------------------------------------------------------------
     * 8. toDate
     * ---------------------------------------------------------------------- */
    @Test
    public void testToDate() {
        Instant instant = Instant.now();
        Timestamp ts = ts(instant);
        Date date = TimestampConversions.toDate(ts, converter);
        assertEquals(Date.from(instant), date);
    }

    @Test(expected = ClassCastException.class)
    public void testToDateWrongType() {
        TimestampConversions.toDate(5.5, converter);
    }

    /* ----------------------------------------------------------------------
     * 9. toSqlDate
     * ---------------------------------------------------------------------- */
    @Test
    public void testToSqlDate() {
        Instant instant = Instant.parse("2021-07-04T00:00:00Z");
        Timestamp ts = ts(instant);
        java.sql.Date sqlDate = TimestampConversions.toSqlDate(ts, converter);
        assertEquals(java.sql.Date.valueOf(LocalDate.of(2021, 7, 4)), sqlDate);
    }

    @Test(expected = ClassCastException.class)
    public void testToSqlDateWrongType() {
        TimestampConversions.toSqlDate(new Object(), converter);
    }

    /* ----------------------------------------------------------------------
     * 10. toLong
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLong() {
        Timestamp ts = Timestamp.valueOf("2022-02-22 22:22:22.222222222");
        long millis = TimestampConversions.toLong(ts, converter);
        assertEquals(ts.getTime(), millis);
    }

    @Test(expected = ClassCastException.class)
    public void testToLongWrongType() {
        TimestampConversions.toLong(Boolean.TRUE, converter);
    }

    /* ----------------------------------------------------------------------
     * 11. toYear
     * ---------------------------------------------------------------------- */
    @Test
    public void testToYear() {
        Instant instant = Instant.parse("2015-08-20T12:34:56Z");
        Timestamp ts = ts(instant);
        Year year = TimestampConversions.toYear(ts, converter);
        assertEquals(Year.of(2015), year);
    }

    /* ----------------------------------------------------------------------
     * 12. toYearMonth
     * ---------------------------------------------------------------------- */
    @Test
    public void testToYearMonth() {
        Instant instant = Instant.parse("1995-12-31T23:59:59Z");
        Timestamp ts = ts(instant);
        YearMonth ym = TimestampConversions.toYearMonth(ts, converter);
        assertEquals(YearMonth.of(1995, 12), ym);
    }

    /* ----------------------------------------------------------------------
     * 13. toMonthDay
     * ---------------------------------------------------------------------- */
    @Test
    public void testToMonthDay() {
        Instant instant = Instant.parse("2000-02-29T00:00:00Z");
        Timestamp ts = ts(instant);
        MonthDay md = TimestampConversions.toMonthDay(ts, converter);
        assertEquals(MonthDay.of(2, 29), md);
    }

    /* ----------------------------------------------------------------------
     * 14. toString (millisecond precision)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToStringMillisecondPrecision() {
        // Nanos divisible by 1_000_000 -> millisecond precision
        Timestamp ts = Timestamp.valueOf("2023-01-01 12:00:00.123456789");
        ts.setNanos(123_000_000); // exactly 123 ms
        String result = TimestampConversions.toString(ts, converter);
        // Expected pattern: yyyy-MM-dd'T'HH:mm:ss.SSS'Z'
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
                .withZone(ZoneOffset.UTC);
        String expected = fmt.format(ts.toInstant());
        assertEquals(expected, result);
    }

    /* ----------------------------------------------------------------------
     * 15. toString (nanosecond precision)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToStringNanosecondPrecision() {
        // Nanos NOT divisible by 1_000_000 -> nanosecond precision
        Timestamp ts = Timestamp.valueOf("2023-01-01 12:00:00.123456789");
        ts.setNanos(123_456_789);
        String result = TimestampConversions.toString(ts, converter);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSSSS'Z'")
                .withZone(ZoneOffset.UTC);
        String expected = fmt.format(ts.toInstant());
        assertEquals(expected, result);
    }

    @Test(expected = ClassCastException.class)
    public void testToStringWrongType() {
        TimestampConversions.toString(12345, converter);
    }

    /* ----------------------------------------------------------------------
     * 16. toMap
     * ---------------------------------------------------------------------- */
    @Test
    public void testToMap() {
        Timestamp ts = Timestamp.valueOf("2022-05-05 05:05:05.005");
        Map<String, Object> map = TimestampConversions.toMap(ts, converter);
        // The key used by TimestampConversions is MapConversions.TIMESTAMP.
        // Assuming that constant equals "timestamp".
        assertThat(map.keySet(), hasItem("timestamp"));
        assertThat(map.get("timestamp"), is(instanceOf(String.class)));
        // Verify that the formatted string matches toString()
        assertEquals(TimestampConversions.toString(ts, converter), map.get("timestamp"));
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWrongType() {
        TimestampConversions.toMap(new Object(), converter);
    }

    /* ----------------------------------------------------------------------
     * 17. Null handling for all methods (generic test)
     * ---------------------------------------------------------------------- */
    @Test
    public void testAllMethodsNullInput() {
        // List of method references that should throw NPE when the 'from' argument is null
        List<Runnable> actions = Arrays.asList(
                () -> TimestampConversions.toDouble(null, converter),
                () -> TimestampConversions.toBigDecimal(null, converter),
                () -> TimestampConversions.toBigInteger(null, converter),
                () -> TimestampConversions.toLocalDateTime(null, converter),
                () -> TimestampConversions.toDuration(null, converter),
                () -> TimestampConversions.toOffsetDateTime(null, converter),
                () -> TimestampConversions.toCalendar(null, converter),
                () -> TimestampConversions.toDate(null, converter),
                () -> TimestampConversions.toSqlDate(null, converter),
                () -> TimestampConversions.toLong(null, converter),
                () -> TimestampConversions.toYear(null, converter),
                () -> TimestampConversions.toYearMonth(null, converter),
                () -> TimestampConversions.toMonthDay(null, converter),
                () -> TimestampConversions.toString(null, converter),
                () -> TimestampConversions.toMap(null, converter)
        );

        for (Runnable r : actions) {
            try {
                r.run();
                fail("Expected NullPointerException");
            } catch (NullPointerException | ClassCastException ignored) {
                // Both NPE (from cast) or explicit NPE are acceptable for null input
            }
        }
    }
}
