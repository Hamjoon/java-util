package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.junit.Before;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class DateConversionsTest {

    private Converter mockConverter;
    private ConverterOptions mockOptions;
    private final ZoneId zone = ZoneId.of("UTC");

    @Before
    public void setUp() {
        mockConverter = mock(Converter.class);
        mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(zone);
    }

    // -----------------------------------------------------------------------
    //  Helper to create a java.util.Date with a known epoch milli value
    // -----------------------------------------------------------------------
    private Date dateOf(long epochMilli) {
        return new Date(epochMilli);
    }

    // -----------------------------------------------------------------------
    //  toZonedDateTime
    // -----------------------------------------------------------------------
    @Test
    public void testToZonedDateTime_Basic() {
        Date d = dateOf(1_600_000_000_000L); // 2020‑09‑13T12:26:40Z
        ZonedDateTime zdt = DateConversions.toZonedDateTime(d, mockConverter);
        assertEquals(Instant.ofEpochMilli(d.getTime()), zdt.toInstant());
        assertEquals(zone, zdt.getZone());
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullInput() {
        DateConversions.toZonedDateTime(null, mockConverter);
    }

    // -----------------------------------------------------------------------
    //  toLong
    // -----------------------------------------------------------------------
    @Test
    public void testToLong_Basic() {
        Date d = dateOf(123456789L);
        assertEquals(123456789L, DateConversions.toLong(d, mockConverter));
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInput() {
        DateConversions.toLong(null, mockConverter);
    }

    // -----------------------------------------------------------------------
    //  toDouble
    // -----------------------------------------------------------------------
    @Test
    public void testToDouble_Basic() {
        Date d = dateOf(1_500L);
        assertEquals(1.5, DateConversions.toDouble(d, mockConverter), 0.000001);
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_NullInput() {
        DateConversions.toDouble(null, mockConverter);
    }

    // -----------------------------------------------------------------------
    //  toSqlDate
    // -----------------------------------------------------------------------
    @Test
    public void testToSqlDate_Basic() {
        // 2021‑01‑01T00:00:00Z
        Date d = dateOf(1609459200000L);
        java.sql.Date sqlDate = DateConversions.toSqlDate(d, mockConverter);
        assertEquals(LocalDate.of(2021, 1, 1), sqlDate.toLocalDate());
    }

    @Test(expected = NullPointerException.class)
    public void testToSqlDate_NullInput() {
        DateConversions.toSqlDate(null, mockConverter);
    }

    // -----------------------------------------------------------------------
    //  toDate
    // -----------------------------------------------------------------------
    @Test
    public void testToDate_Basic() {
        Date d = dateOf(42L);
        Date result = DateConversions.toDate(d, mockConverter);
        assertEquals(d.getTime(), result.getTime());
        assertNotSame(d, result); // new instance
    }

    // -----------------------------------------------------------------------
    //  toTimestamp
    // -----------------------------------------------------------------------
    @Test
    public void testToTimestamp_Basic() {
        Date d = dateOf(987654321L);
        Timestamp ts = DateConversions.toTimestamp(d, mockConverter);
        assertEquals(d.getTime(), ts.getTime());
    }

    // -----------------------------------------------------------------------
    //  toCalendar
    // -----------------------------------------------------------------------
    @Test
    public void testToCalendar_Basic() {
        Date d = dateOf(1234L);
        Calendar cal = DateConversions.toCalendar(d, mockConverter);
        assertEquals(d.getTime(), cal.getTimeInMillis());
        assertEquals(zone, cal.getTimeZone().toZoneId());
    }

    // -----------------------------------------------------------------------
    //  toBigDecimal
    // -----------------------------------------------------------------------
    @Test
    public void testToBigDecimal_Basic() {
        // epoch milli that is not an exact multiple of 1000 to verify truncation
        Date d = dateOf(1_234_567_890L);
        BigDecimal bd = DateConversions.toBigDecimal(d, mockConverter);
        // Expected: epochMillis / 1000 with 9 decimal places, rounded down
        BigDecimal expected = new BigDecimal(d.getTime())
                .divide(new BigDecimal(1000), 9, RoundingMode.DOWN);
        assertEquals(expected, bd);
    }

    // -----------------------------------------------------------------------
    //  toInstant
    // -----------------------------------------------------------------------
    @Test
    public void testToInstant_WithUtilDate() {
        Date d = dateOf(5555L);
        Instant i = DateConversions.toInstant(d, mockConverter);
        assertEquals(Instant.ofEpochMilli(5555L), i);
    }

    @Test
    public void testToInstant_WithSqlDate() {
        java.sql.Date sql = java.sql.Date.valueOf("2022-03-15");
        // sql.getTime() midnight UTC of that day
        Instant i = DateConversions.toInstant(sql, mockConverter);
        // The method creates a new java.util.Date from the sql date's millis
        assertEquals(Instant.ofEpochMilli(sql.getTime()), i);
    }

    @Test(expected = NullPointerException.class)
    public void testToInstant_NullInput() {
        DateConversions.toInstant(null, mockConverter);
    }

    // -----------------------------------------------------------------------
    //  toOffsetDateTime
    // -----------------------------------------------------------------------
    @Test
    public void testToOffsetDateTime_Basic() {
        Date d = dateOf(1_600_000_000_000L);
        OffsetDateTime odt = DateConversions.toOffsetDateTime(d, mockConverter);
        assertEquals(Instant.ofEpochMilli(d.getTime()), odt.toInstant());
        assertEquals(zone, odt.getOffset().getRules().getOffset(Instant.now()));
    }

    // -----------------------------------------------------------------------
    //  toLocalDateTime
    // -----------------------------------------------------------------------
    @Test
    public void testToLocalDateTime_Basic() {
        Date d = dateOf(1_600_000_123_456L);
        LocalDateTime ldt = DateConversions.toLocalDateTime(d, mockConverter);
        assertEquals(LocalDateTime.ofInstant(Instant.ofEpochMilli(d.getTime()), zone), ldt);
    }

    // -----------------------------------------------------------------------
    //  toLocalDate
    // -----------------------------------------------------------------------
    @Test
    public void testToLocalDate_Basic() {
        Date d = dateOf(1_600_000_123_456L);
        LocalDate ld = DateConversions.toLocalDate(d, mockConverter);
        assertEquals(LocalDate.ofInstant(Instant.ofEpochMilli(d.getTime()), zone), ld);
    }

    // -----------------------------------------------------------------------
    //  toLocalTime
    // -----------------------------------------------------------------------
    @Test
    public void testToLocalTime_Basic() {
        Date d = dateOf(1_600_000_123_456L);
        LocalTime lt = DateConversions.toLocalTime(d, mockConverter);
        LocalDateTime ldt = LocalDateTime.ofInstant(Instant.ofEpochMilli(d.getTime()), zone);
        assertEquals(ldt.toLocalTime(), lt);
    }

    // -----------------------------------------------------------------------
    //  toBigInteger
    // -----------------------------------------------------------------------
    @Test
    public void testToBigInteger_Basic() {
        Date d = dateOf(9_876_543_210L);
        BigInteger bi = DateConversions.toBigInteger(d, mockConverter);
        // InstantConversions.toBigInteger is expected to return epoch milli as BigInteger
        assertEquals(BigInteger.valueOf(d.getTime()), bi);
    }

    // -----------------------------------------------------------------------
    //  toAtomicLong
    // -----------------------------------------------------------------------
    @Test
    public void testToAtomicLong_Basic() {
        Date d = dateOf(777L);
        AtomicLong al = DateConversions.toAtomicLong(d, mockConverter);
        assertEquals(777L, al.get());
    }

    // -----------------------------------------------------------------------
    //  toYear
    // -----------------------------------------------------------------------
    @Test
    public void testToYear_Basic() {
        // 2020‑01‑01 UTC
        Date d = dateOf(1577836800000L);
        Year y = DateConversions.toYear(d, mockConverter);
        assertEquals(Year.of(2020), y);
    }

    // -----------------------------------------------------------------------
    //  toYearMonth
    // -----------------------------------------------------------------------
    @Test
    public void testToYearMonth_Basic() {
        Date d = dateOf(1580515200000L); // 2020‑02‑01
        YearMonth ym = DateConversions.toYearMonth(d, mockConverter);
        assertEquals(YearMonth.of(2020, 2), ym);
    }

    // -----------------------------------------------------------------------
    //  toMonthDay
    // -----------------------------------------------------------------------
    @Test
    public void testToMonthDay_Basic() {
        Date d = dateOf(1583020800000L); // 2020‑03‑01
        MonthDay md = DateConversions.toMonthDay(d, mockConverter);
        assertEquals(MonthDay.of(3, 1), md);
    }

    // -----------------------------------------------------------------------
    //  toString
    // -----------------------------------------------------------------------
    @Test
    public void testToString_FormatsWithThreeMillis() {
        // Use a fixed instant with known milliseconds
        Instant instant = Instant.parse("2021-07-20T15:45:30.123Z");
        Date d = Date.from(instant);
        String formatted = DateConversions.toString(d, mockConverter);
        // The formatter forces exactly three fractional digits
        assertEquals("2021-07-20T15:45:30.123Z", formatted);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullInput() {
        DateConversions.toString(null, mockConverter);
    }

    // -----------------------------------------------------------------------
    //  toMap
    // -----------------------------------------------------------------------
    @Test
    public void testToMap_IncludesFormattedDate() {
        Instant instant = Instant.parse("2022-01-02T03:04:05.006Z");
        Date d = Date.from(instant);
        Map<String, Object> map = DateConversions.toMap(d, mockConverter);
        assertThat(map, hasKey(MapConversions.DATE));
        assertEquals("2022-01-02T03:04:05.006Z", map.get(MapConversions.DATE));
    }

    // -----------------------------------------------------------------------
    //  Edge Cases: Passing objects of wrong type
    // -----------------------------------------------------------------------
    @Test(expected = ClassCastException.class)
    public void testToLong_WrongType() {
        DateConversions.toLong("not a date", mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToBigDecimal_WrongType() {
        DateConversions.toBigDecimal(123, mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToZonedDateTime_WrongType() {
        DateConversions.toZonedDateTime(45.6, mockConverter);
    }
}
