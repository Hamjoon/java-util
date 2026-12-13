package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class LocalDateTimeConversionsTest {

    /**
     * Helper that builds a Converter mock returning a ConverterOptions mock
     * whose ZoneId and TimeZone are configured to the supplied zone.
     */
    private Converter createConverterWithZone(ZoneId zoneId) {
        // Mock the ConverterOptions
        ConverterOptions optionsMock = mock(ConverterOptions.class);
        when(optionsMock.getZoneId()).thenReturn(zoneId);
        when(optionsMock.getTimeZone()).thenReturn(TimeZone.getTimeZone(zoneId));

        // Mock the Converter itself
        Converter converterMock = mock(Converter.class);
        when(converterMock.getOptions()).thenReturn(optionsMock);
        return converterMock;
    }

    @Test
    public void testToZonedDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2023, 3, 25, 12, 34, 56, 0);
        ZoneId zone = ZoneId.of("America/New_York");
        Converter converter = createConverterWithZone(zone);

        ZonedDateTime result = LocalDateTimeConversions.toZonedDateTime(ldt, converter);
        ZonedDateTime expected = ZonedDateTime.of(ldt, zone);
        assertEquals(expected, result);
    }

    @Test
    public void testToOffsetDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2023, 6, 15, 8, 0);
        ZoneId zone = ZoneId.of("Europe/Paris");
        Converter converter = createConverterWithZone(zone);

        OffsetDateTime result = LocalDateTimeConversions.toOffsetDateTime(ldt, converter);
        ZoneOffset offset = ZoneOffset.ofTotalSeconds(
                converter.getOptions().getTimeZone().getOffset(System.currentTimeMillis()) / 1000);
        OffsetDateTime expected = ldt.atOffset(offset);
        assertEquals(expected, result);
    }

    @Test
    public void testToInstantAndToLong() {
        LocalDateTime ldt = LocalDateTime.of(2022, 12, 31, 23, 59, 59, 0);
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = createConverterWithZone(zone);

        Instant instant = LocalDateTimeConversions.toInstant(ldt, converter);
        long epochMilli = LocalDateTimeConversions.toLong(ldt, converter);

        Instant expectedInstant = ZonedDateTime.of(ldt, zone).toInstant();
        assertEquals(expectedInstant, instant);
        assertEquals(expectedInstant.toEpochMilli(), epochMilli);
    }

    @Test
    public void testToDouble() {
        LocalDateTime ldt = LocalDateTime.of(2021, 1, 1, 0, 0);
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = createConverterWithZone(zone);

        double result = LocalDateTimeConversions.toDouble(ldt, converter);
        long expectedLong = LocalDateTimeConversions.toLong(ldt, converter);
        assertEquals((double) expectedLong, result, 0.0);
    }

    @Test
    public void testToLocalDateTimeDateAndTime() {
        LocalDateTime ldt = LocalDateTime.of(2020, 5, 20, 14, 45, 30);
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = createConverterWithZone(zone);

        LocalDateTime resultLdt = LocalDateTimeConversions.toLocalDateTime(ldt, converter);
        LocalDate resultDate = LocalDateTimeConversions.toLocalDate(ldt, converter);
        LocalTime resultTime = LocalDateTimeConversions.toLocalTime(ldt, converter);

        assertEquals(ldt, resultLdt);
        assertEquals(ldt.toLocalDate(), resultDate);
        assertEquals(ldt.toLocalTime(), resultTime);
    }

    @Test
    public void testToAtomicLong() {
        LocalDateTime ldt = LocalDateTime.of(2019, 7, 4, 9, 30);
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = createConverterWithZone(zone);

        AtomicLong atomicLong = LocalDateTimeConversions.toAtomicLong(ldt, converter);
        long expected = LocalDateTimeConversions.toLong(ldt, converter);
        assertEquals(expected, atomicLong.get());
    }

    @Test
    public void testToTimestamp() {
        LocalDateTime ldt = LocalDateTime.of(2018, 11, 30, 23, 59, 59);
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = createConverterWithZone(zone);

        Timestamp ts = LocalDateTimeConversions.toTimestamp(ldt, converter);
        Instant expectedInstant = ZonedDateTime.of(ldt, zone).toInstant();
        assertEquals(Timestamp.from(expectedInstant), ts);
    }

    @Test
    public void testToCalendar() {
        LocalDateTime ldt = LocalDateTime.of(2017, 2, 28, 12, 0);
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = createConverterWithZone(zone);

        Calendar cal = LocalDateTimeConversions.toCalendar(ldt, converter);
        long expectedMillis = LocalDateTimeConversions.toLong(ldt, converter);
        assertEquals(expectedMillis, cal.getTimeInMillis());
        assertEquals(TimeZone.getTimeZone(zone), cal.getTimeZone());
    }

    @Test
    public void testToSqlDateAndDate() {
        LocalDateTime ldt = LocalDateTime.of(2016, 4, 1, 0, 0);
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = createConverterWithZone(zone);

        java.sql.Date sqlDate = LocalDateTimeConversions.toSqlDate(ldt, converter);
        Date utilDate = LocalDateTimeConversions.toDate(ldt, converter);
        long expected = LocalDateTimeConversions.toLong(ldt, converter);

        assertEquals(expected, sqlDate.getTime());
        assertEquals(expected, utilDate.getTime());
    }

    @Test
    public void testToBigIntegerAndBigDecimal() {
        LocalDateTime ldt = LocalDateTime.of(2015, 12, 31, 23, 59);
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = createConverterWithZone(zone);

        BigInteger bi = LocalDateTimeConversions.toBigInteger(ldt, converter);
        BigDecimal bd = LocalDateTimeConversions.toBigDecimal(ldt, converter);
        long expected = LocalDateTimeConversions.toLong(ldt, converter);

        assertEquals(BigInteger.valueOf(expected), bi);
        assertEquals(BigDecimal.valueOf(expected), bd);
    }

    @Test
    public void testToString() {
        LocalDateTime ldt = LocalDateTime.of(2024, 1, 2, 3, 4, 5, 600_000_000);
        Converter converter = createConverterWithZone(ZoneId.of("UTC"));

        String result = LocalDateTimeConversions.toString(ldt, converter);
        assertEquals(ldt.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME), result);
    }

    @Test
    public void testToMap() {
        LocalDateTime ldt = LocalDateTime.of(2024, 8, 15, 10, 20, 30);
        Converter converter = createConverterWithZone(ZoneId.of("UTC"));

        Map<?, ?> map = LocalDateTimeConversions.toMap(ldt, converter);
        assertThat(map, hasKey(MapConversions.DATE));
        assertThat(map, hasKey(MapConversions.TIME));
        assertEquals(ldt.toLocalDate().toString(), map.get(MapConversions.DATE));
        assertEquals(ldt.toLocalTime().toString(), map.get(MapConversions.TIME));
        // Ensure map is a CompactMap (insertion order)
        assertTrue(map instanceof CompactMap);
    }
}
