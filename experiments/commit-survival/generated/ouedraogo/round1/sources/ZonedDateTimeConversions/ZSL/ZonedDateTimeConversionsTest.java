package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ZonedDateTimeConversionsTest {

    // a fixed instant used by all tests
    private static final ZonedDateTime SAMPLE_ZDT =
            ZonedDateTime.of(2023, 3, 25, 15, 30, 45, 123_000_000, ZoneId.of("UTC"));

    // a mock Converter that returns a ConverterOptions with a known zone / timezone
    private static Converter mockConverter(ZoneId targetZone) {
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(targetZone);
        Mockito.when(options.getTimeZone()).thenReturn(TimeZone.getTimeZone(targetZone));
        return converter;
    }

    @Test
    public void testToLong() {
        long expected = SAMPLE_ZDT.toInstant().toEpochMilli();
        long actual = ZonedDateTimeConversions.toLong(SAMPLE_ZDT, mockConverter(ZoneId.of("UTC")));
        assertEquals(expected, actual);
    }

    @Test
    public void testToDouble() {
        long epochMilli = SAMPLE_ZDT.toInstant().toEpochMilli();
        double expected = (double) epochMilli; // InstantConversions.toDouble is expected to behave like this
        double actual = ZonedDateTimeConversions.toDouble(SAMPLE_ZDT, mockConverter(ZoneId.of("UTC")));
        assertEquals(expected, actual, 0.0);
    }

    @Test
    public void testToInstant() {
        Instant expected = SAMPLE_ZDT.toInstant();
        Instant actual = ZonedDateTimeConversions.toInstant(SAMPLE_ZDT, mockConverter(ZoneId.of("UTC")));
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDateTime_WithZoneConversion() {
        ZoneId targetZone = ZoneId.of("America/New_York");
        ZonedDateTime adjusted = SAMPLE_ZDT.withZoneSameInstant(targetZone);
        LocalDateTime expected = adjusted.toLocalDateTime();

        LocalDateTime actual = ZonedDateTimeConversions.toLocalDateTime(SAMPLE_ZDT, mockConverter(targetZone));
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDate() {
        ZoneId targetZone = ZoneId.of("Asia/Tokyo");
        ZonedDateTime adjusted = SAMPLE_ZDT.withZoneSameInstant(targetZone);
        LocalDate expected = adjusted.toLocalDate();

        LocalDate actual = ZonedDateTimeConversions.toLocalDate(SAMPLE_ZDT, mockConverter(targetZone));
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalTime() {
        ZoneId targetZone = ZoneId.of("Europe/Paris");
        ZonedDateTime adjusted = SAMPLE_ZDT.withZoneSameInstant(targetZone);
        LocalTime expected = adjusted.toLocalTime();

        LocalTime actual = ZonedDateTimeConversions.toLocalTime(SAMPLE_ZDT, mockConverter(targetZone));
        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime() {
        OffsetDateTime expected = SAMPLE_ZDT.toOffsetDateTime();
        OffsetDateTime actual = ZonedDateTimeConversions.toOffsetDateTime(SAMPLE_ZDT, mockConverter(ZoneId.of("UTC")));
        assertEquals(expected, actual);
    }

    @Test
    public void testToAtomicLong() {
        long epochMilli = SAMPLE_ZDT.toInstant().toEpochMilli();
        AtomicLong expected = new AtomicLong(epochMilli);
        AtomicLong actual = ZonedDateTimeConversions.toAtomicLong(SAMPLE_ZDT, mockConverter(ZoneId.of("UTC")));
        assertEquals(expected, actual);
    }

    @Test
    public void testToTimestamp() {
        Timestamp expected = Timestamp.from(SAMPLE_ZDT.toInstant());
        Timestamp actual = ZonedDateTimeConversions.toTimestamp(SAMPLE_ZDT, mockConverter(ZoneId.of("UTC")));
        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar() {
        ZoneId targetZone = ZoneId.of("America/Los_Angeles");
        Calendar cal = ZonedDateTimeConversions.toCalendar(SAMPLE_ZDT, mockConverter(targetZone));

        long expectedMillis = SAMPLE_ZDT.toInstant().toEpochMilli();
        assertEquals(expectedMillis, cal.getTimeInMillis());
        assertEquals(TimeZone.getTimeZone(targetZone), cal.getTimeZone());
    }

    @Test
    public void testToSqlDate() {
        long epochMilli = SAMPLE_ZDT.toInstant().toEpochMilli();
        java.sql.Date expected = new java.sql.Date(epochMilli);
        java.sql.Date actual = ZonedDateTimeConversions.toSqlDate(SAMPLE_ZDT, mockConverter(ZoneId.of("UTC")));
        assertEquals(expected, actual);
    }

    @Test
    public void testToDate() {
        long epochMilli = SAMPLE_ZDT.toInstant().toEpochMilli();
        Date expected = new Date(epochMilli);
        Date actual = ZonedDateTimeConversions.toDate(SAMPLE_ZDT, mockConverter(ZoneId.of("UTC")));
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigInteger() {
        long epochMilli = SAMPLE_ZDT.toInstant().toEpochMilli();
        BigInteger expected = BigInteger.valueOf(epochMilli);
        BigInteger actual = ZonedDateTimeConversions.toBigInteger(SAMPLE_ZDT, mockConverter(ZoneId.of("UTC")));
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigDecimal() {
        long epochMilli = SAMPLE_ZDT.toInstant().toEpochMilli();
        BigDecimal expected = BigDecimal.valueOf((double) epochMilli);
        BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(SAMPLE_ZDT, mockConverter(ZoneId.of("UTC")));
        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    public void testToString() {
        String expected = SAMPLE_ZDT.format(DateTimeFormatter.ISO_DATE_TIME);
        String actual = ZonedDateTimeConversions.toString(SAMPLE_ZDT, mockConverter(ZoneId.of("UTC")));
        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        Map<String, Object> map = ZonedDateTimeConversions.toMap(SAMPLE_ZDT, mockConverter(ZoneId.of("UTC")));

        assertThat(map, aMapWithSize(3));
        assertEquals(SAMPLE_ZDT.toLocalDate().toString(), map.get(MapConversions.DATE));
        assertEquals(SAMPLE_ZDT.toLocalTime().toString(), map.get(MapConversions.TIME));
        assertEquals(SAMPLE_ZDT.getZone().toString(), map.get(MapConversions.ZONE));
    }
}
