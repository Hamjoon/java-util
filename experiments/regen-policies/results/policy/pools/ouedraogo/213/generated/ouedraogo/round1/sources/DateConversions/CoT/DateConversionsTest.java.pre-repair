package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class DateConversionsTest {

    /*** Helper to create a Converter with a known ZoneId (UTC) ***/
    private static Converter createConverter() {
        // Assuming ConverterOptions has a no‑arg constructor that defaults to UTC.
        // If not, the test will still work with the system default zone, because we
        // always obtain the zone from the same Converter instance.
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    /*** 1. List of static conversion methods (package‑private) ***/
    //    static ZonedDateTime toZonedDateTime(Object from, Converter converter)
    //    static long          toLong(Object from, Converter converter)
    //    static double        toDouble(Object from, Converter converter)
    //    static java.sql.Date  toSqlDate(Object from, Converter converter)
    //    static Date          toDate(Object from, Converter converter)
    //    static Timestamp     toTimestamp(Object from, Converter converter)
    //    static Calendar      toCalendar(Object from, Converter converter)
    //    static BigDecimal    toBigDecimal(Object from, Converter converter)
    //    static Instant       toInstant(Object from, Converter converter)
    //    static OffsetDateTime toOffsetDateTime(Object from, Converter converter)
    //    static LocalDateTime toLocalDateTime(Object from, Converter converter)
    //    static LocalDate     toLocalDate(Object from, Converter converter)
    //    static LocalTime     toLocalTime(Object from, Converter converter)
    //    static BigInteger    toBigInteger(Object from, Converter converter)
    //    static AtomicLong    toAtomicLong(Object from, Converter converter)
    //    static Year          toYear(Object from, Converter converter)
    //    static YearMonth     toYearMonth(Object from, Converter converter)
    //    static MonthDay      toMonthDay(Object from, Converter converter)
    //    static String        toString(Object from, Converter converter)
    //    static Map<String,Object> toMap(Object from, Converter converter)

    /* --------------------------------------------------------------
       Basic functional tests – one per conversion method
       -------------------------------------------------------------- */

    @Test
    public void testToZonedDateTime() {
        Converter converter = createConverter();
        Date now = new Date();
        ZonedDateTime zdt = DateConversions.toZonedDateTime(now, converter);
        assertEquals(now.toInstant(), zdt.toInstant());
        assertEquals(converter.getOptions().getZoneId(), zdt.getZone());
    }

    @Test
    public void testToLong() {
        Converter converter = createConverter();
        Date d = new Date(1_234_567_890L);
        long l = DateConversions.toLong(d, converter);
        assertEquals(1_234_567_890L, l);
    }

    @Test
    public void testToDouble() {
        Converter converter = createConverter();
        Date d = new Date(1_500L); // 1.5 seconds after epoch
        double v = DateConversions.toDouble(d, converter);
        assertEquals(1.5, v, 0.000001);
    }

    @Test
    public void testToSqlDate() {
        Converter converter = createConverter();
        // 2022‑03‑14 12:34:56 UTC
        Instant i = Instant.parse("2022-03-14T12:34:56Z");
        Date d = Date.from(i);
        java.sql.Date sqlDate = DateConversions.toSqlDate(d, converter);
        assertEquals(java.sql.Date.valueOf(LocalDate.of(2022, 3, 14)), sqlDate);
    }

    @Test
    public void testToDate() {
        Converter converter = createConverter();
        Date original = new Date();
        Date copy = DateConversions.toDate(original, converter);
        assertEquals(original.getTime(), copy.getTime());
    }

    @Test
    public void testToTimestamp() {
        Converter converter = createConverter();
        Date d = new Date(9_876_543_210L);
        Timestamp ts = DateConversions.toTimestamp(d, converter);
        assertEquals(d.getTime(), ts.getTime());
    }

    @Test
    public void testToCalendar() {
        Converter converter = createConverter();
        Date d = new Date(123_456_789L);
        Calendar cal = DateConversions.toCalendar(d, converter);
        assertNotNull(cal);
        assertEquals(d.getTime(), cal.getTimeInMillis());
    }

    @Test
    public void testToBigDecimal() {
        Converter converter = createConverter();
        Date d = new Date(1_234_567_890L);
        BigDecimal bd = DateConversions.toBigDecimal(d, converter);
        // The result should have a scale of 9 (as the method specifies)
        assertEquals(9, bd.scale());

        // Verify numeric value is epochMillis / 1000 (to 9 decimal places, rounded down)
        BigDecimal expected = new BigDecimal(d.getTime())
                .divide(new BigDecimal("1000"), 9, java.math.RoundingMode.DOWN);
        assertEquals(expected, bd);
    }

    @Test
    public void testToInstantWithUtilDate() {
        Converter converter = createConverter();
        Date d = new Date(5_000L);
        Instant i = DateConversions.toInstant(d, converter);
        assertEquals(d.toInstant(), i);
    }

    @Test
    public void testToInstantWithSqlDate() {
        Converter converter = createConverter();
        java.sql.Date sql = java.sql.Date.valueOf("2020-02-29");
        Instant i = DateConversions.toInstant(sql, converter);
        // sqlDate represents midnight UTC of the date; compare epoch millis
        assertEquals(sql.getTime(), i.toEpochMilli());
    }

    @Test
    public void testToOffsetDateTime() {
        Converter converter = createConverter();
        Date d = new Date(0L);
        OffsetDateTime odt = DateConversions.toOffsetDateTime(d, converter);
        assertEquals(Instant.ofEpochMilli(0L), odt.toInstant());
        assertEquals(converter.getOptions().getZoneId(), odt.getOffset().getRules().getOffset(Instant.EPOCH));
    }

    @Test
    public void testToLocalDateTime() {
        Converter converter = createConverter();
        Date d = new Date(1_600_000_000_000L); // 2020‑09‑13T12:26:40Z
        LocalDateTime ldt = DateConversions.toLocalDateTime(d, converter);
        assertEquals(LocalDateTime.ofInstant(d.toInstant(), converter.getOptions().getZoneId()), ldt);
    }

    @Test
    public void testToLocalDate() {
        Converter converter = createConverter();
        Date d = Date.from(Instant.parse("2021-12-31T23:59:59Z"));
        LocalDate ld = DateConversions.toLocalDate(d, converter);
        assertEquals(LocalDate.of(2021, 12, 31), ld);
    }

    @Test
    public void testToLocalTime() {
        Converter converter = createConverter();
        Date d = Date.from(Instant.parse("2021-01-01T08:15:30.123Z"));
        LocalTime lt = DateConversions.toLocalTime(d, converter);
        assertEquals(LocalTime.of(8, 15, 30, 123_000_000), lt);
    }

    @Test
    public void testToBigInteger() {
        Converter converter = createConverter();
        Date d = new Date(1_000L);
        BigInteger bi = DateConversions.toBigInteger(d, converter);
        // InstantConversions.toBigInteger simply returns the epoch seconds as a BigInteger.
        // Since we don't have its source, we verify that the value matches the epoch seconds.
        BigInteger expected = BigInteger.valueOf(d.toInstant().getEpochSecond());
        assertEquals(expected, bi);
    }

    @Test
    public void testToAtomicLong() {
        Converter converter = createConverter();
        Date d = new Date(42L);
        AtomicLong al = DateConversions.toAtomicLong(d, converter);
        assertEquals(42L, al.get());
    }

    @Test
    public void testToYear() {
        Converter converter = createConverter();
        Date d = Date.from(Instant.parse("2015-07-20T00:00:00Z"));
        Year y = DateConversions.toYear(d, converter);
        assertEquals(Year.of(2015), y);
    }

    @Test
    public void testToYearMonth() {
        Converter converter = createConverter();
        Date d = Date.from(Instant.parse("1999-12-31T00:00:00Z"));
        YearMonth ym = DateConversions.toYearMonth(d, converter);
        assertEquals(YearMonth.of(1999, 12), ym);
    }

    @Test
    public void testToMonthDay() {
        Converter converter = createConverter();
        Date d = Date.from(Instant.parse("2000-02-29T00:00:00Z"));
        MonthDay md = DateConversions.toMonthDay(d, converter);
        assertEquals(MonthDay.of(2, 29), md);
    }

    @Test
    public void testToStringFormatting() {
        Converter converter = createConverter();
        Date epoch = new Date(0L);
        String s = DateConversions.toString(epoch, converter);
        // The formatter forces exactly three decimal places.
        assertEquals("1970-01-01T00:00:00.000Z", s);
    }

    @Test
    public void testToMap() {
        Converter converter = createConverter();
        Date now = new Date();
        Map<String, Object> map = DateConversions.toMap(now, converter);
        assertNotNull(map);
        assertEquals(1, map.size());

        // The value must be the same string produced by toString()
        String expectedValue = DateConversions.toString(now, converter);
        Object actualValue = map.values().iterator().next();
        assertTrue(actualValue instanceof String);
        assertEquals(expectedValue, actualValue);
    }

    /* --------------------------------------------------------------
       Edge‑case / exception tests
       -------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInput() {
        Converter converter = createConverter();
        DateConversions.toLong(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToZonedDateTime_WrongType() {
        Converter converter = createConverter();
        DateConversions.toZonedDateTime("not a date", converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToInstant_NullInput() {
        Converter converter = createConverter();
        DateConversions.toInstant(null, converter);
    }

    @Test
    public void testNegativeEpoch() {
        Converter converter = createConverter();
        // Date before 1970‑01‑01
        Date beforeEpoch = new Date(-123_456_789L);
        long l = DateConversions.toLong(beforeEpoch, converter);
        assertEquals(-123_456_789L, l);

        // Verify that toString still formats correctly (negative epoch becomes a negative instant)
        String s = DateConversions.toString(beforeEpoch, converter);
        Instant expectedInstant = Instant.ofEpochMilli(-123_456_789L);
        String expected = DateConversions.MILLIS_FMT.format(expectedInstant);
        assertEquals(expected, s);
    }

    @Test
    public void testToBigDecimal_RoundingDown() {
        Converter converter = createConverter();
        // Choose a millisecond value that is not an exact multiple of 1000
        Date d = new Date(1_234_567_891L); // 1 ms extra
        BigDecimal bd = DateConversions.toBigDecimal(d, converter);
        // Expected value = 1234567.891 / 1000 = 1234.567891 (scale 9, rounded down)
        BigDecimal expected = new BigDecimal("1234567.891")
                .divide(new BigDecimal("1000"), 9, java.math.RoundingMode.DOWN);
        assertEquals(expected, bd);
    }

    @Test
    public void testToString_WithMillisecondsPrecision() {
        Converter converter = createConverter();
        // 2022‑01‑01T12:34:56.789Z
        Date d = Date.from(Instant.parse("2022-01-01T12:34:56.789Z"));
        String s = DateConversions.toString(d, converter);
        assertEquals("2022-01-01T12:34:56.789Z", s);
    }
}
