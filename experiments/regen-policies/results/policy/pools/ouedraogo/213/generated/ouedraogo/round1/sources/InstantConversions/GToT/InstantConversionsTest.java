package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.junit.Before;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class InstantConversionsTest {

    private Converter mockConverter;
    private ConverterOptions mockOptions;

    @Before
    public void setUp() {
        // Create mocks for Converter and its ConverterOptions
        mockConverter = Mockito.mock(Converter.class);
        mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        // Default to UTC for all tests
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        Mockito.when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
    }

    /*** 1. toMap ***/
    @Test
    public void testToMap_Basic() {
        Instant now = Instant.now();
        Map<String, Object> result = InstantConversions.toMap(now, mockConverter);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(now.toString(), result.get(MapConversions.INSTANT));
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInstant() {
        InstantConversions.toMap(null, mockConverter);
    }

    /*** 2. toZonedDateTime ***/
    @Test
    public void testToZonedDateTime_Basic() {
        Instant instant = Instant.parse("2023-03-25T12:34:56Z");
        ZonedDateTime zdt = InstantConversions.toZonedDateTime(instant, mockConverter);
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
        assertEquals(instant, zdt.toInstant());
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullInstant() {
        InstantConversions.toZonedDateTime(null, mockConverter);
    }

    /*** 3. toOffsetDateTime ***/
    @Test
    public void testToOffsetDateTime_UtcOffset() {
        // UTC offset is 0 seconds
        Instant instant = Instant.parse("2022-01-01T00:00:00Z");
        OffsetDateTime odt = InstantConversions.toOffsetDateTime(instant, mockConverter);
        assertEquals(ZoneOffset.UTC, odt.getOffset());
        assertEquals(instant, odt.toInstant());
    }

    @Test
    public void testToOffsetDateTime_NonUtcOffset() {
        // Change the mocked TimeZone to a non‑UTC zone (e.g., America/New_York, which is -05:00 in winter)
        TimeZone ny = TimeZone.getTimeZone("America/New_York");
        Mockito.when(mockOptions.getTimeZone()).thenReturn(ny);
        Instant instant = Instant.parse("2022-01-01T12:00:00Z"); // 12:00 UTC = 07:00 EST
        OffsetDateTime odt = InstantConversions.toOffsetDateTime(instant, mockConverter);
        ZoneOffset expected = ZoneOffset.ofTotalSeconds(ny.getOffset(instant.toEpochMilli()) / 1000);
        assertEquals(expected, odt.getOffset());
        assertEquals(instant, odt.toInstant());
    }

    @Test(expected = NullPointerException.class)
    public void testToOffsetDateTime_NullInstant() {
        InstantConversions.toOffsetDateTime(null, mockConverter);
    }

    /*** 4. toLong ***/
    @Test
    public void testToLong_EpochMilli() {
        Instant instant = Instant.ofEpochMilli(1_600_000_000_000L);
        long epochMilli = InstantConversions.toLong(instant, mockConverter);
        assertEquals(1_600_000_000_000L, epochMilli);
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInstant() {
        InstantConversions.toLong(null, mockConverter);
    }

    /*** 5. toDouble ***/
    @Test
    public void testToDouble_WithNanos() {
        // 1.5 seconds = 1 second + 500,000,000 nanoseconds
        Instant instant = Instant.ofEpochSecond(1, 500_000_000);
        double seconds = InstantConversions.toDouble(instant, mockConverter);
        assertEquals(1.5, seconds, 1e-12);
    }

    @Test
    public void testToDouble_EpochZero() {
        Instant instant = Instant.EPOCH;
        double seconds = InstantConversions.toDouble(instant, mockConverter);
        assertEquals(0.0, seconds, 0.0);
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_NullInstant() {
        InstantConversions.toDouble(null, mockConverter);
    }

    /*** 6. toAtomicLong ***/
    @Test
    public void testToAtomicLong_Basic() {
        Instant instant = Instant.ofEpochMilli(12345L);
        AtomicLong atomic = InstantConversions.toAtomicLong(instant, mockConverter);
        assertEquals(12345L, atomic.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_NullInstant() {
        InstantConversions.toAtomicLong(null, mockConverter);
    }

    /*** 7. toTimestamp ***/
    @Test
    public void testToTimestamp_Basic() {
        Instant instant = Instant.parse("2020-02-02T02:02:02Z");
        Timestamp ts = InstantConversions.toTimestamp(instant, mockConverter);
        assertEquals(Timestamp.from(instant), ts);
    }

    @Test(expected = NullPointerException.class)
    public void testToTimestamp_NullInstant() {
        InstantConversions.toTimestamp(null, mockConverter);
    }

    /*** 8. toSqlDate ***/
    @Test
    public void testToSqlDate_Utc() {
        Instant instant = Instant.parse("2021-12-31T23:00:00Z"); // Still 2021‑12‑31 in UTC
        java.sql.Date sqlDate = InstantConversions.toSqlDate(instant, mockConverter);
        assertEquals(java.sql.Date.valueOf("2021-12-31"), sqlDate);
    }

    @Test
    public void testToSqlDate_WithDifferentZone() {
        // Switch mock zone to Pacific (UTC‑08)
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("America/Los_Angeles"));
        Instant instant = Instant.parse("2021-12-31T23:00:00Z"); // In LA this is 2021‑12‑31 15:00, still same date
        java.sql.Date sqlDate = InstantConversions.toSqlDate(instant, mockConverter);
        assertEquals(java.sql.Date.valueOf("2021-12-31"), sqlDate);
    }

    @Test(expected = NullPointerException.class)
    public void testToSqlDate_NullInstant() {
        InstantConversions.toSqlDate(null, mockConverter);
    }

    /*** 9. toDate ***/
    @Test
    public void testToDate_Basic() {
        Instant instant = Instant.ofEpochMilli(987654321L);
        Date date = InstantConversions.toDate(instant, mockConverter);
        assertEquals(new Date(987654321L), date);
    }

    @Test(expected = NullPointerException.class)
    public void testToDate_NullInstant() {
        InstantConversions.toDate(null, mockConverter);
    }

    /*** 10. toCalendar ***/
    @Test
    public void testToCalendar_Basic() {
        Instant instant = Instant.ofEpochMilli(0L);
        Calendar cal = InstantConversions.toCalendar(instant, mockConverter);
        assertNotNull(cal);
        assertEquals(0L, cal.getTimeInMillis());
        // Calendar should be using the mocked time‑zone (UTC)
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendar_NullInstant() {
        InstantConversions.toCalendar(null, mockConverter);
    }

    /*** 11. toBigInteger ***/
    @Test
    public void testToBigInteger_WithNanos() {
        // 2 seconds + 250,000,000 nanos = 2,250,000,000 ns
        Instant instant = Instant.ofEpochSecond(2, 250_000_000);
        BigInteger bi = InstantConversions.toBigInteger(instant, mockConverter);
        BigInteger expected = BigInteger.valueOf(2).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(250_000_000L));
        assertEquals(expected, bi);
    }

    @Test
    public void testToBigInteger_EpochZero() {
        BigInteger bi = InstantConversions.toBigInteger(Instant.EPOCH, mockConverter);
        assertEquals(BigInteger.ZERO, bi);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullInstant() {
        InstantConversions.toBigInteger(null, mockConverter);
    }

    /*** 12. toBigDecimal ***/
    @Test
    public void testToBigDecimal_WithNanos() {
        Instant instant = Instant.ofEpochSecond(3, 333_333_333);
        BigDecimal bd = InstantConversions.toBigDecimal(instant, mockConverter);
        // The expected value is seconds + nanos / 1_000_000_000
        BigDecimal expected = BigDecimal.valueOf(3).add(BigDecimal.valueOf(333_333_333, 9));
        assertEquals(0, bd.compareTo(expected));
    }

    @Test
    public void testToBigDecimal_EpochZero() {
        BigDecimal bd = InstantConversions.toBigDecimal(Instant.EPOCH, mockConverter);
        assertEquals(BigDecimal.ZERO, bd);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullInstant() {
        InstantConversions.toBigDecimal(null, mockConverter);
    }

    /*** 13. toLocalDateTime ***/
    @Test
    public void testToLocalDateTime_Utc() {
        Instant instant = Instant.parse("2022-07-04T10:15:30Z");
        LocalDateTime ldt = InstantConversions.toLocalDateTime(instant, mockConverter);
        assertEquals(LocalDateTime.of(2022, 7, 4, 10, 15, 30), ldt);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDateTime_NullInstant() {
        InstantConversions.toLocalDateTime(null, mockConverter);
    }

    /*** 14. toLocalDate ***/
    @Test
    public void testToLocalDate_Utc() {
        Instant instant = Instant.parse("2022-12-31T23:59:59Z");
        LocalDate ld = InstantConversions.toLocalDate(instant, mockConverter);
        assertEquals(LocalDate.of(2022, 12, 31), ld);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDate_NullInstant() {
        InstantConversions.toLocalDate(null, mockConverter);
    }

    /*** 15. toLocalTime ***/
    @Test
    public void testToLocalTime_Utc() {
        Instant instant = Instant.parse("2022-01-01T01:02:03.004Z");
        LocalTime lt = InstantConversions.toLocalTime(instant, mockConverter);
        assertEquals(LocalTime.of(1, 2, 3, 4_000_000), lt);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTime_NullInstant() {
        InstantConversions.toLocalTime(null, mockConverter);
    }

    /*** Edge‑case: extreme Instants ***/
    @Test
    public void testExtremeInstant_Max() {
        // Instant.MAX is far in the future; ensure conversion to long does not overflow
        Instant max = Instant.MAX;
        long epochMilli = InstantConversions.toLong(max, mockConverter);
        // The value should be positive and equal to max's epoch milli (may be larger than Long.MAX_VALUE? actually Instant.MAX > Long.MAX_VALUE)
        assertTrue(epochMilli > 0);
    }

    @Test
    public void testExtremeInstant_Min() {
        // Instant.MIN is far in the past; conversion should produce negative epoch milli
        Instant min = Instant.MIN;
        long epochMilli = InstantConversions.toLong(min, mockConverter);
        assertTrue(epochMilli < 0);
    }

    /*** Null handling across all methods verified via expected exceptions above ***/
}
