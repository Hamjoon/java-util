package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OffsetDateTimeConversionsTest {

    /** Helper that creates a mock Converter with predictable options (ZoneId and TimeZone). */
    private Converter mockConverter(ZoneId zoneId) {
        // Mock the ConverterOptions to return the supplied ZoneId / TimeZone
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(zoneId);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone(zoneId));

        // Mock the Converter to return the mocked options
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        return mockConverter;
    }

    /** Sample OffsetDateTime used for all tests. */
    private OffsetDateTime sampleOffsetDateTime() {
        // 2021-05-15T12:34:56.123456789+02:30
        return OffsetDateTime.of(
                2021, 5, 15,
                12, 34, 56, 123_456_789,
                ZoneOffset.ofHoursMinutes(2, 30));
    }

    @Test
    public void testToInstant() {
        OffsetDateTime odt = sampleOffsetDateTime();
        Converter converter = mockConverter(ZoneId.of("UTC"));
        Instant expected = odt.toInstant();
        Instant actual = OffsetDateTimeConversions.toInstant(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLong() {
        OffsetDateTime odt = sampleOffsetDateTime();
        Converter converter = mockConverter(ZoneId.of("UTC"));
        long expected = odt.toInstant().toEpochMilli();
        long actual = OffsetDateTimeConversions.toLong(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDateTime() {
        OffsetDateTime odt = sampleOffsetDateTime();
        ZoneId zoneId = ZoneId.of("America/New_York");
        Converter converter = mockConverter(zoneId);
        LocalDateTime expected = odt.toInstant().atZone(zoneId).toLocalDateTime();
        LocalDateTime actual = OffsetDateTimeConversions.toLocalDateTime(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDate() {
        OffsetDateTime odt = sampleOffsetDateTime();
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        Converter converter = mockConverter(zoneId);
        LocalDate expected = odt.toInstant().atZone(zoneId).toLocalDate();
        LocalDate actual = OffsetDateTimeConversions.toLocalDate(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalTime() {
        OffsetDateTime odt = sampleOffsetDateTime();
        ZoneId zoneId = ZoneId.of("Asia/Tokyo");
        Converter converter = mockConverter(zoneId);
        LocalTime expected = odt.toInstant().atZone(zoneId).toLocalTime();
        LocalTime actual = OffsetDateTimeConversions.toLocalTime(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToAtomicLong() {
        OffsetDateTime odt = sampleOffsetDateTime();
        Converter converter = mockConverter(ZoneId.of("UTC"));
        long expected = odt.toInstant().toEpochMilli();
        AtomicLong actual = OffsetDateTimeConversions.toAtomicLong(odt, converter);
        assertEquals(expected, actual.get());
    }

    @Test
    public void testToTimestamp() {
        OffsetDateTime odt = sampleOffsetDateTime();
        Converter converter = mockConverter(ZoneId.of("UTC"));
        Timestamp expected = Timestamp.from(odt.toInstant());
        Timestamp actual = OffsetDateTimeConversions.toTimestamp(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar() {
        OffsetDateTime odt = sampleOffsetDateTime();
        ZoneId zoneId = ZoneId.of("America/Los_Angeles");
        Converter converter = mockConverter(zoneId);
        Calendar calendar = OffsetDateTimeConversions.toCalendar(odt, converter);
        assertEquals(TimeZone.getTimeZone(zoneId), calendar.getTimeZone());
        assertEquals(odt.toInstant().toEpochMilli(), calendar.getTimeInMillis());
    }

    @Test
    public void testToSqlDate() {
        OffsetDateTime odt = sampleOffsetDateTime();
        Converter converter = mockConverter(ZoneId.of("UTC"));
        java.sql.Date expected = new java.sql.Date(odt.toInstant().toEpochMilli());
        java.sql.Date actual = OffsetDateTimeConversions.toSqlDate(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToZonedDateTime() {
        OffsetDateTime odt = sampleOffsetDateTime();
        ZoneId zoneId = ZoneId.of("Europe/London");
        Converter converter = mockConverter(zoneId);
        ZonedDateTime expected = odt.toInstant().atZone(zoneId);
        ZonedDateTime actual = OffsetDateTimeConversions.toZonedDateTime(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDate() {
        OffsetDateTime odt = sampleOffsetDateTime();
        Converter converter = mockConverter(ZoneId.of("UTC"));
        Date expected = new Date(odt.toInstant().toEpochMilli());
        Date actual = OffsetDateTimeConversions.toDate(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigInteger() {
        OffsetDateTime odt = sampleOffsetDateTime();
        Converter converter = mockConverter(ZoneId.of("UTC"));
        Instant instant = odt.toInstant();
        BigInteger expected = InstantConversions.toBigInteger(instant, converter);
        BigInteger actual = OffsetDateTimeConversions.toBigInteger(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigDecimal() {
        OffsetDateTime odt = sampleOffsetDateTime();
        Converter converter = mockConverter(ZoneId.of("UTC"));
        Instant instant = odt.toInstant();
        BigDecimal expected = InstantConversions.toBigDecimal(instant, converter);
        BigDecimal actual = OffsetDateTimeConversions.toBigDecimal(odt, converter);
        assertEquals(0, expected.compareTo(actual)); // compareTo for scale‑independent equality
    }

    @Test
    public void testToOffsetTime() {
        OffsetDateTime odt = sampleOffsetDateTime();
        Converter converter = mockConverter(ZoneId.of("UTC"));
        OffsetTime expected = odt.toOffsetTime();
        OffsetTime actual = OffsetDateTimeConversions.toOffsetTime(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToString() {
        OffsetDateTime odt = sampleOffsetDateTime();
        Converter converter = mockConverter(ZoneId.of("UTC"));
        String expected = odt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        String actual = OffsetDateTimeConversions.toString(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        OffsetDateTime odt = sampleOffsetDateTime();
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        Converter converter = mockConverter(zoneId);
        Map<String, Object> map = OffsetDateTimeConversions.toMap(odt, converter);
        ZonedDateTime zdt = odt.toInstant().atZone(zoneId);

        assertThat(map, allOf(
                hasEntry(MapConversions.DATE, zdt.toLocalDate().toString()),
                hasEntry(MapConversions.TIME, zdt.toLocalTime().toString()),
                hasEntry(MapConversions.OFFSET, zdt.getOffset().toString())
        ));
        // Ensure map is a CompactLinkedMap (behaviourally a Map is enough for the test)
        assertTrue(map instanceof CompactLinkedMap);
    }

    @Test
    public void testToDouble() {
        OffsetDateTime odt = sampleOffsetDateTime();
        Converter converter = mockConverter(ZoneId.of("UTC"));
        Instant instant = odt.toInstant();
        double expected = BigDecimalConversions.secondsAndNanosToDouble(
                instant.getEpochSecond(),
                instant.getNano()).doubleValue();
        double actual = OffsetDateTimeConversions.toDouble(odt, converter);
        assertEquals(expected, actual, 0.0);
    }
}
