package com.cedarsoftware.util.convert;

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
import static org.hamcrest.Matchers.*;

public class LocalDateConversionsTest {

    private static final ZoneId UTC_ZONE = ZoneId.of("UTC");
    private static final TimeZone UTC_TZ = TimeZone.getTimeZone("UTC");

    /**
     * Helper creates a mock {@link Converter} that returns a {@link ConverterOptions}
     * configured with the supplied {@link ZoneId} and {@link TimeZone}.
     */
    private static Converter mockConverter(ZoneId zoneId, TimeZone timeZone) {
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(zoneId);
        Mockito.when(options.getTimeZone()).thenReturn(timeZone);
        return converter;
    }

    @Test
    public void testToZonedDateTime() {
        LocalDate date = LocalDate.of(2020, 2, 29); // leap day
        Converter converter = mockConverter(UTC_ZONE, UTC_TZ);

        ZonedDateTime result = LocalDateConversions.toZonedDateTime(date, converter);
        ZonedDateTime expected = ZonedDateTime.of(date, LocalTime.MIDNIGHT, UTC_ZONE);

        assertEquals(expected, result);
    }

    @Test
    public void testToInstant() {
        LocalDate date = LocalDate.of(2021, 12, 31);
        Converter converter = mockConverter(UTC_ZONE, UTC_TZ);

        Instant result = LocalDateConversions.toInstant(date, converter);
        Instant expected = ZonedDateTime.of(date, LocalTime.MIDNIGHT, UTC_ZONE).toInstant();

        assertEquals(expected, result);
    }

    @Test
    public void testToLong_and_ToDate_and_ToSqlDate_and_ToCalendar() {
        LocalDate date = LocalDate.of(1970, 1, 2); // one day after epoch
        Converter converter = mockConverter(UTC_ZONE, UTC_TZ);

        long epochMilli = LocalDateConversions.toLong(date, converter);
        assertEquals(24L * 60 * 60 * 1000, epochMilli); // one day in milliseconds

        // toDate
        Date dateObj = LocalDateConversions.toDate(date, converter);
        assertEquals(epochMilli, dateObj.getTime());

        // toSqlDate
        java.sql.Date sqlDate = LocalDateConversions.toSqlDate(date, converter);
        assertEquals(epochMilli, sqlDate.getTime());

        // toCalendar
        Calendar calendar = LocalDateConversions.toCalendar(date, converter);
        assertEquals(TimeZone.getTimeZone("UTC"), calendar.getTimeZone());
        assertEquals(epochMilli, calendar.getTimeInMillis());
    }

    @Test
    public void testToLocalDateTime() {
        LocalDate date = LocalDate.of(1999, 12, 31);
        Converter converter = mockConverter(UTC_ZONE, UTC_TZ);

        LocalDateTime result = LocalDateConversions.toLocalDateTime(date, converter);
        LocalDateTime expected = LocalDateTime.of(1999, 12, 31, 0, 0);
        assertEquals(expected, result);
    }

    @Test
    public void testToOffsetDateTime() {
        LocalDate date = LocalDate.of(2000, 1, 1);
        Converter converter = mockConverter(UTC_ZONE, UTC_TZ);

        OffsetDateTime result = LocalDateConversions.toOffsetDateTime(date, converter);
        OffsetDateTime expected = OffsetDateTime.of(date, LocalTime.MIDNIGHT, ZoneOffset.UTC);
        assertEquals(expected, result);
    }

    @Test
    public void testToDouble() {
        LocalDate date = LocalDate.of(2022, 3, 14);
        Converter converter = mockConverter(UTC_ZONE, UTC_TZ);

        double result = LocalDateConversions.toDouble(date, converter);
        long epochMilli = LocalDateConversions.toLong(date, converter);
        double expected = epochMilli / 1000d;

        assertEquals(expected, result, 0.000001);
    }

    @Test
    public void testToAtomicLong() {
        LocalDate date = LocalDate.of(1985, 6, 15);
        Converter converter = mockConverter(UTC_ZONE, UTC_TZ);

        AtomicLong atomicLong = LocalDateConversions.toAtomicLong(date, converter);
        long expected = LocalDateConversions.toLong(date, converter);
        assertEquals(expected, atomicLong.get());
    }

    @Test
    public void testToTimestamp() {
        LocalDate date = LocalDate.of(1970, 1, 1); // epoch day 0
        Converter converter = mockConverter(UTC_ZONE, UTC_TZ);

        Timestamp ts = LocalDateConversions.toTimestamp(date, converter);
        long expectedMillis = date.toEpochDay() * 86400L * 1000L;
        assertEquals(expectedMillis, ts.getTime());
    }

    @Test
    public void testToBigIntegerAndBigDecimal() {
        LocalDate date = LocalDate.of(2020, 5, 20);
        Converter converter = mockConverter(UTC_ZONE, UTC_TZ);

        // Expected values are derived by delegating to InstantConversions (the same code path
        // used inside LocalDateConversions).  This guarantees the test stays in sync with the
        // library's implementation.
        Instant instant = LocalDateConversions.toInstant(date, converter);
        BigInteger expectedBigInt = InstantConversions.toBigInteger(instant, converter);
        BigDecimal expectedBigDec = InstantConversions.toBigDecimal(instant, converter);

        BigInteger resultBigInt = LocalDateConversions.toBigInteger(date, converter);
        BigDecimal resultBigDec = LocalDateConversions.toBigDecimal(date, converter);

        assertEquals(expectedBigInt, resultBigInt);
        assertEquals(expectedBigDec, resultBigDec);
    }

    @Test
    public void testToString() {
        LocalDate date = LocalDate.of(1995, 12, 25);
        Converter converter = mockConverter(UTC_ZONE, UTC_TZ);

        String result = LocalDateConversions.toString(date, converter);
        String expected = date.format(DateTimeFormatter.ISO_LOCAL_DATE);
        assertEquals(expected, result);
    }

    @Test
    public void testToMap() {
        LocalDate date = LocalDate.of(2001, 9, 11);
        Converter converter = mockConverter(UTC_ZONE, UTC_TZ);

        Map<String, Object> map = LocalDateConversions.toMap(date, converter);
        assertThat(map, aMapWithSize(1));
        assertThat(map.values(), contains(date.toString()));
    }

    @Test
    public void testAllConversionsConsistency() {
        // This test runs the whole conversion chain and checks that the millisecond value
        // remains stable across the different representations.
        LocalDate date = LocalDate.of(2010, 1, 1);
        Converter converter = mockConverter(UTC_ZONE, UTC_TZ);

        long epochMilli = LocalDateConversions.toLong(date, converter);
        Instant instant = LocalDateConversions.toInstant(date, converter);
        assertEquals(epochMilli, instant.toEpochMilli());

        ZonedDateTime zdt = LocalDateConversions.toZonedDateTime(date, converter);
        assertEquals(epochMilli, zdt.toInstant().toEpochMilli());

        LocalDateTime ldt = LocalDateConversions.toLocalDateTime(date, converter);
        assertEquals(zdt.toLocalDateTime(), ldt);
    }
}
