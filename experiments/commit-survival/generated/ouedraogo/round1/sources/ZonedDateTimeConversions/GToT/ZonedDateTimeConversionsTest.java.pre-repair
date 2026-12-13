package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.junit.Before;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ZonedDateTimeConversions}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>basic happy‑path usage of every public static conversion method</li>
 *   <li>edge‑cases such as {@code null} arguments and arguments of the wrong type</li>
 *   <li>zone‑conversion logic by supplying a {@link Converter} whose {@link ConverterOptions}
 *       return a different {@link ZoneId} / {@link java.util.TimeZone}</li>
 *   <li>extreme dates (epoch start and far‑future dates)</li>
 * </ul>
 */
public class ZonedDateTimeConversionsTest
{
    // -----------------------------------------------------------------------
    // Helper fields
    // -----------------------------------------------------------------------
    private Converter mockConverter;
    private ConverterOptions mockOptions;
    private final ZoneId targetZone = ZoneId.of("America/New_York");
    private final java.util.TimeZone targetTimeZone = java.util.TimeZone.getTimeZone("America/New_York");

    @Before
    public void setUp()
    {
        // Mockito based stubs for Converter and its options.
        mockOptions = mock(ConverterOptions.class);
        when(mockOptions.getZoneId()).thenReturn(targetZone);
        when(mockOptions.getTimeZone()).thenReturn(targetTimeZone);

        mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    // -----------------------------------------------------------------------
    // 1. toLong
    // -----------------------------------------------------------------------
    @Test
    public void testToLong_HappyPath()
    {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_600_000_000_000L), ZoneOffset.UTC);
        long expected = zdt.toInstant().toEpochMilli();
        assertEquals(expected, ZonedDateTimeConversions.toLong(zdt, mockConverter));
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInput()
    {
        ZonedDateTimeConversions.toLong(null, mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToLong_WrongType()
    {
        ZonedDateTimeConversions.toLong("not a ZonedDateTime", mockConverter);
    }

    // -----------------------------------------------------------------------
    // 2. toDouble
    // -----------------------------------------------------------------------
    @Test
    public void testToDouble_HappyPath()
    {
        // InstantConversions.toDouble ultimately returns the epoch milli as a double.
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(123_456_789L), ZoneOffset.UTC);
        double expected = (double) zdt.toInstant().toEpochMilli();
        assertEquals(expected, ZonedDateTimeConversions.toDouble(zdt, mockConverter), 0.0);
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_NullInput()
    {
        ZonedDateTimeConversions.toDouble(null, mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToDouble_WrongType()
    {
        ZonedDateTimeConversions.toDouble(42, mockConverter);
    }

    // -----------------------------------------------------------------------
    // 3. toInstant
    // -----------------------------------------------------------------------
    @Test
    public void testToInstant_HappyPath()
    {
        ZonedDateTime zdt = ZonedDateTime.now(ZoneId.of("UTC"));
        Instant expected = zdt.toInstant();
        assertEquals(expected, ZonedDateTimeConversions.toInstant(zdt, mockConverter));
    }

    @Test(expected = NullPointerException.class)
    public void testToInstant_NullInput()
    {
        ZonedDateTimeConversions.toInstant(null, mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToInstant_WrongType()
    {
        ZonedDateTimeConversions.toInstant(Boolean.TRUE, mockConverter);
    }

    // -----------------------------------------------------------------------
    // 4. toLocalDateTime (zone conversion is exercised)
    // -----------------------------------------------------------------------
    @Test
    public void testToLocalDateTime_ZoneConversion()
    {
        // Source ZonedDateTime in UTC
        ZonedDateTime source = ZonedDateTime.of(2022, 3, 14, 15, 9, 26, 0, ZoneOffset.UTC);
        // Expected LocalDateTime after converting to target zone (America/New_York)
        ZonedDateTime adjusted = source.withZoneSameInstant(targetZone);
        LocalDateTime expected = adjusted.toLocalDateTime();

        assertEquals(expected, ZonedDateTimeConversions.toLocalDateTime(source, mockConverter));
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDateTime_NullInput()
    {
        ZonedDateTimeConversions.toLocalDateTime(null, mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToLocalDateTime_WrongType()
    {
        ZonedDateTimeConversions.toLocalDateTime(123, mockConverter);
    }

    // -----------------------------------------------------------------------
    // 5. toLocalDate
    // -----------------------------------------------------------------------
    @Test
    public void testToLocalDate_ZoneConversion()
    {
        ZonedDateTime source = ZonedDateTime.of(1999, 12, 31, 23, 0, 0, 0, ZoneId.of("Europe/London"));
        ZonedDateTime adjusted = source.withZoneSameInstant(targetZone);
        LocalDate expected = adjusted.toLocalDate();

        assertEquals(expected, ZonedDateTimeConversions.toLocalDate(source, mockConverter));
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDate_NullInput()
    {
        ZonedDateTimeConversions.toLocalDate(null, mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToLocalDate_WrongType()
    {
        ZonedDateTimeConversions.toLocalDate(new Object(), mockConverter);
    }

    // -----------------------------------------------------------------------
    // 6. toLocalTime
    // -----------------------------------------------------------------------
    @Test
    public void testToLocalTime_ZoneConversion()
    {
        ZonedDateTime source = ZonedDateTime.of(2021, 6, 1, 12, 30, 45, 0, ZoneId.of("Asia/Tokyo"));
        ZonedDateTime adjusted = source.withZoneSameInstant(targetZone);
        LocalTime expected = adjusted.toLocalTime();

        assertEquals(expected, ZonedDateTimeConversions.toLocalTime(source, mockConverter));
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTime_NullInput()
    {
        ZonedDateTimeConversions.toLocalTime(null, mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToLocalTime_WrongType()
    {
        ZonedDateTimeConversions.toLocalTime(Boolean.FALSE, mockConverter);
    }

    // -----------------------------------------------------------------------
    // 7. toOffsetDateTime
    // -----------------------------------------------------------------------
    @Test
    public void testToOffsetDateTime_HappyPath()
    {
        ZonedDateTime source = ZonedDateTime.of(2020, 5, 20, 10, 15, 30, 0, ZoneId.of("Europe/Paris"));
        OffsetDateTime expected = source.toOffsetDateTime();
        assertEquals(expected, ZonedDateTimeConversions.toOffsetDateTime(source, mockConverter));
    }

    @Test(expected = NullPointerException.class)
    public void testToOffsetDateTime_NullInput()
    {
        ZonedDateTimeConversions.toOffsetDateTime(null, mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToOffsetDateTime_WrongType()
    {
        ZonedDateTimeConversions.toOffsetDateTime(3.14, mockConverter);
    }

    // -----------------------------------------------------------------------
    // 8. toAtomicLong
    // -----------------------------------------------------------------------
    @Test
    public void testToAtomicLong_HappyPath()
    {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(9_876_543_210L), ZoneOffset.UTC);
        long expected = zdt.toInstant().toEpochMilli();
        AtomicLong atomic = ZonedDateTimeConversions.toAtomicLong(zdt, mockConverter);
        assertEquals(expected, atomic.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_NullInput()
    {
        ZonedDateTimeConversions.toAtomicLong(null, mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicLong_WrongType()
    {
        ZonedDateTimeConversions.toAtomicLong(new Integer(5), mockConverter);
    }

    // -----------------------------------------------------------------------
    // 9. toTimestamp
    // -----------------------------------------------------------------------
    @Test
    public void testToTimestamp_HappyPath()
    {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochSecond(1_600_000_000L), ZoneOffset.UTC);
        Timestamp expected = Timestamp.from(zdt.toInstant());
        assertEquals(expected, ZonedDateTimeConversions.toTimestamp(zdt, mockConverter));
    }

    @Test(expected = NullPointerException.class)
    public void testToTimestamp_NullInput()
    {
        ZonedDateTimeConversions.toTimestamp(null, mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToTimestamp_WrongType()
    {
        ZonedDateTimeConversions.toTimestamp(Boolean.TRUE, mockConverter);
    }

    // -----------------------------------------------------------------------
    // 10. toCalendar
    // -----------------------------------------------------------------------
    @Test
    public void testToCalendar_UsesTargetTimeZone()
    {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_234_567_890L), ZoneOffset.UTC);
        Calendar cal = ZonedDateTimeConversions.toCalendar(zdt, mockConverter);
        assertEquals(targetTimeZone, cal.getTimeZone());
        assertEquals(zdt.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendar_NullInput()
    {
        ZonedDateTimeConversions.toCalendar(null, mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToCalendar_WrongType()
    {
        ZonedDateTimeConversions.toCalendar("oops", mockConverter);
    }

    // -----------------------------------------------------------------------
    // 11. toSqlDate
    // -----------------------------------------------------------------------
    @Test
    public void testToSqlDate_HappyPath()
    {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC);
        java.sql.Date sqlDate = ZonedDateTimeConversions.toSqlDate(zdt, mockConverter);
        assertEquals(0L, sqlDate.getTime());
    }

    @Test(expected = NullPointerException.class)
    public void testToSqlDate_NullInput()
    {
        ZonedDateTimeConversions.toSqlDate(null, mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToSqlDate_WrongType()
    {
        ZonedDateTimeConversions.toSqlDate(12345, mockConverter);
    }

    // -----------------------------------------------------------------------
    // 12. toDate
    // -----------------------------------------------------------------------
    @Test
    public void testToDate_HappyPath()
    {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(42L), ZoneOffset.UTC);
        Date date = ZonedDateTimeConversions.toDate(zdt, mockConverter);
        assertEquals(42L, date.getTime());
    }

    @Test(expected = NullPointerException.class)
    public void testToDate_NullInput()
    {
        ZonedDateTimeConversions.toDate(null, mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToDate_WrongType()
    {
        ZonedDateTimeConversions.toDate(Boolean.FALSE, mockConverter);
    }

    // -----------------------------------------------------------------------
    // 13. toBigInteger
    // -----------------------------------------------------------------------
    @Test
    public void testToBigInteger_HappyPath()
    {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(7_777_777L), ZoneOffset.UTC);
        // InstantConversions.toBigInteger simply returns the epoch milli as a BigInteger.
        BigInteger expected = BigInteger.valueOf(zdt.toInstant().toEpochMilli());
        assertEquals(expected, ZonedDateTimeConversions.toBigInteger(zdt, mockConverter));
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullInput()
    {
        ZonedDateTimeConversions.toBigInteger(null, mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToBigInteger_WrongType()
    {
        ZonedDateTimeConversions.toBigInteger("not a date", mockConverter);
    }

    // -----------------------------------------------------------------------
    // 14. toBigDecimal
    // -----------------------------------------------------------------------
    @Test
    public void testToBigDecimal_HappyPath()
    {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(9_999_999L), ZoneOffset.UTC);
        // InstantConversions.toBigDecimal returns the epoch milli as a BigDecimal.
        BigDecimal expected = BigDecimal.valueOf(zdt.toInstant().toEpochMilli());
        assertEquals(expected, ZonedDateTimeConversions.toBigDecimal(zdt, mockConverter));
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullInput()
    {
        ZonedDateTimeConversions.toBigDecimal(null, mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToBigDecimal_WrongType()
    {
        ZonedDateTimeConversions.toBigDecimal(new Object(), mockConverter);
    }

    // -----------------------------------------------------------------------
    // 15. toString
    // -----------------------------------------------------------------------
    @Test
    public void testToString_FormatsAsISO()
    {
        ZonedDateTime zdt = ZonedDateTime.of(2021, 11, 7, 12, 30, 45, 123_000_000, ZoneId.of("Europe/Berlin"));
        String expected = zdt.format(DateTimeFormatter.ISO_DATE_TIME);
        assertEquals(expected, ZonedDateTimeConversions.toString(zdt, mockConverter));
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullInput()
    {
        ZonedDateTimeConversions.toString(null, mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToString_WrongType()
    {
        ZonedDateTimeConversions.toString(Boolean.TRUE, mockConverter);
    }

    // -----------------------------------------------------------------------
    // 16. toMap
    // -----------------------------------------------------------------------
    @Test
    public void testToMap_ContainsAllKeys()
    {
        ZonedDateTime zdt = ZonedDateTime.of(2000, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC"));
        Map<String, Object> map = ZonedDateTimeConversions.toMap(zdt, mockConverter);

        // Keys are defined in MapConversions
        assertThat(map.keySet(), containsInAnyOrder(MapConversions.DATE, MapConversions.TIME, MapConversions.ZONE));

        assertEquals(zdt.toLocalDate().toString(), map.get(MapConversions.DATE));
        assertEquals(zdt.toLocalTime().toString(), map.get(MapConversions.TIME));
        assertEquals(zdt.getZone().toString(), map.get(MapConversions.ZONE));
        assertTrue(map.get(MapConversions.DATE) instanceof String);
        assertTrue(map.get(MapConversions.TIME) instanceof String);
        assertTrue(map.get(MapConversions.ZONE) instanceof String);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput()
    {
        ZonedDateTimeConversions.toMap(null, mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WrongType()
    {
        ZonedDateTimeConversions.toMap(12345, mockConverter);
    }

    // -----------------------------------------------------------------------
    // Edge‑case: extreme dates
    // -----------------------------------------------------------------------
    @Test
    public void testExtremeDates_Epoch()
    {
        ZonedDateTime epoch = ZonedDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC);
        assertEquals(0L, ZonedDateTimeConversions.toLong(epoch, mockConverter));
        assertEquals(0L, ZonedDateTimeConversions.toDate(epoch, mockConverter).getTime());
        assertEquals(0L, ZonedDateTimeConversions.toSqlDate(epoch, mockConverter).getTime());
    }

    @Test
    public void testExtremeDates_FarFuture()
    {
        // Year 3000-01-01T00:00Z
        ZonedDateTime future = ZonedDateTime.of(3000, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        long millis = future.toInstant().toEpochMilli();

        assertEquals(millis, ZonedDateTimeConversions.toLong(future, mockConverter));
        assertEquals(millis, ZonedDateTimeConversions.toDate(future, mockConverter).getTime());
        assertEquals(millis, ZonedDateTimeConversions.toSqlDate(future, mockConverter).getTime());
    }
}
