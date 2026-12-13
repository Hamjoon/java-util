package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.junit.Before;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.sql.Timestamp;
import java.sql.Date;
import java.math.BigInteger;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class ZonedDateTimeConversionsTest {

    private ZonedDateTime utcZdt;
    private ZoneId targetZone;
    private Converter mockConverter;
    private ConverterOptions mockOptions;

    @Before
    public void setUp() {
        // Fixed instant: 2022‑03‑14T15:09:26Z
        utcZdt = ZonedDateTime.of(
                LocalDateTime.of(2022, 3, 14, 15, 9, 26, 0),
                ZoneId.of("UTC")
        );
        targetZone = ZoneId.of("America/New_York");

        mockOptions = mock(ConverterOptions.class);
        when(mockOptions.getZoneId()).thenReturn(targetZone);
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone(targetZone));

        mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    @Test
    public void testToLong() {
        long expected = utcZdt.toInstant().toEpochMilli();
        long actual = ZonedDateTimeConversions.toLong(utcZdt, mockConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToInstant() {
        Instant expected = utcZdt.toInstant();
        Instant actual = ZonedDateTimeConversions.toInstant(utcZdt, mockConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDateTime() {
        ZonedDateTime adjusted = utcZdt.withZoneSameInstant(targetZone);
        LocalDateTime expected = adjusted.toLocalDateTime();
        LocalDateTime actual = ZonedDateTimeConversions.toLocalDateTime(utcZdt, mockConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDate() {
        ZonedDateTime adjusted = utcZdt.withZoneSameInstant(targetZone);
        LocalDate expected = adjusted.toLocalDate();
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(utcZdt, mockConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalTime() {
        ZonedDateTime adjusted = utcZdt.withZoneSameInstant(targetZone);
        LocalTime expected = adjusted.toLocalTime();
        LocalTime actual = ZonedDateTimeConversions.toLocalTime(utcZdt, mockConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime() {
        OffsetDateTime expected = utcZdt.toOffsetDateTime();
        OffsetDateTime actual = ZonedDateTimeConversions.toOffsetDateTime(utcZdt, mockConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToAtomicLong() {
        long expected = utcZdt.toInstant().toEpochMilli();
        AtomicLong atomic = ZonedDateTimeConversions.toAtomicLong(utcZdt, mockConverter);
        assertNotNull(atomic);
        assertEquals(expected, atomic.get());
    }

    @Test
    public void testToTimestamp() {
        Timestamp expected = Timestamp.from(utcZdt.toInstant());
        Timestamp actual = ZonedDateTimeConversions.toTimestamp(utcZdt, mockConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar() {
        Calendar cal = ZonedDateTimeConversions.toCalendar(utcZdt, mockConverter);
        assertNotNull(cal);
        assertEquals(TimeZone.getTimeZone(targetZone), cal.getTimeZone());
        assertEquals(utcZdt.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDate() {
        java.sql.Date expected = java.sql.Date.valueOf(
                utcZdt.withZoneSameInstant(targetZone).toLocalDate()
        );
        java.sql.Date actual = ZonedDateTimeConversions.toSqlDate(utcZdt, mockConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDate() {
        Date expected = new Date(utcZdt.toInstant().toEpochMilli());
        Date actual = ZonedDateTimeConversions.toDate(utcZdt, mockConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToYear() {
        Year expected = Year.of(
                utcZdt.withZoneSameInstant(targetZone).toLocalDate().getYear()
        );
        Year actual = ZonedDateTimeConversions.toYear(utcZdt, mockConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToYearMonth() {
        LocalDate ld = utcZdt.withZoneSameInstant(targetZone).toLocalDate();
        YearMonth expected = YearMonth.of(ld.getYear(), ld.getMonth());
        YearMonth actual = ZonedDateTimeConversions.toYearMonth(utcZdt, mockConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToMonthDay() {
        LocalDate ld = utcZdt.withZoneSameInstant(targetZone).toLocalDate();
        MonthDay expected = MonthDay.of(ld.getMonth(), ld.getDayOfMonth());
        MonthDay actual = ZonedDateTimeConversions.toMonthDay(utcZdt, mockConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToString() {
        String expected = utcZdt.format(DateTimeFormatter.ISO_ZONED_DATE_TIME);
        String actual = ZonedDateTimeConversions.toString(utcZdt, mockConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        String zdtString = utcZdt.format(DateTimeFormatter.ISO_ZONED_DATE_TIME);
        Map<String, Object> map = ZonedDateTimeConversions.toMap(utcZdt, mockConverter);
        assertNotNull(map);
        assertThat(map.keySet(), contains(MapConversions.ZONED_DATE_TIME));
        assertEquals(zdtString, map.get(MapConversions.ZONED_DATE_TIME));
    }

    // Additional negative test: passing null should throw a NullPointerException for methods that dereference.
    @Test(expected = NullPointerException.class)
    public void testToLong_NullInput() {
        ZonedDateTimeConversions.toLong(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToInstant_NullInput() {
        ZonedDateTimeConversions.toInstant(null, mockConverter);
    }
}
