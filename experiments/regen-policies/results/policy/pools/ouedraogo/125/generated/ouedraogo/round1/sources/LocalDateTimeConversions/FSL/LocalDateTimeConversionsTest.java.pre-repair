package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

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

public class LocalDateTimeConversionsTest {

    /** Helper creates a Converter that uses the system default ZoneId / TimeZone. */
    private static Converter defaultConverter() {
        // The public API shows a constructor that accepts ConverterOptions.
        // We rely on the default constructor of ConverterOptions (if any) to give us sensible defaults.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToZonedDateTime() {
        Converter converter = defaultConverter();
        ZoneId zone = converter.getOptions().getZoneId();

        LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 10, 30, 45, 123_000_000);
        ZonedDateTime expected = ZonedDateTime.of(ldt, zone);

        ZonedDateTime actual = LocalDateTimeConversions.toZonedDateTime(ldt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime() {
        Converter converter = defaultConverter();
        ZoneId zone = converter.getOptions().getZoneId();
        TimeZone tz = converter.getOptions().getTimeZone();

        LocalDateTime ldt = LocalDateTime.of(2021, 12, 31, 23, 59, 59);
        ZoneOffset offset = ZoneOffset.ofTotalSeconds(tz.getOffset(System.currentTimeMillis()) / 1000);
        OffsetDateTime expected = ldt.atOffset(offset);

        OffsetDateTime actual = LocalDateTimeConversions.toOffsetDateTime(ldt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToInstantAndLongAndDouble() {
        Converter converter = defaultConverter();
        ZoneId zone = converter.getOptions().getZoneId();

        LocalDateTime ldt = LocalDateTime.of(1970, 1, 1, 0, 0, 1, 500_000_000); // 1.5 seconds after epoch
        Instant expectedInstant = ldt.atZone(zone).toInstant();

        Instant actualInstant = LocalDateTimeConversions.toInstant(ldt, converter);
        assertEquals(expectedInstant, actualInstant);

        long expectedLong = expectedInstant.toEpochMilli();
        assertEquals(expectedLong, LocalDateTimeConversions.toLong(ldt, converter));

        double expectedDouble = InstantConversions.toDouble(expectedInstant, converter);
        assertEquals(expectedDouble, LocalDateTimeConversions.toDouble(ldt, converter), 0.0);
    }

    @Test
    public void testToLocalDateTimeDateAndTime() {
        Converter converter = defaultConverter();

        LocalDateTime ldt = LocalDateTime.of(1999, 12, 31, 23, 59, 59);
        assertEquals(ldt, LocalDateTimeConversions.toLocalDateTime(ldt, converter));
        assertEquals(ldt.toLocalDate(), LocalDateTimeConversions.toLocalDate(ldt, converter));
        assertEquals(ldt.toLocalTime(), LocalDateTimeConversions.toLocalTime(ldt, converter));
    }

    @Test
    public void testToAtomicLong() {
        Converter converter = defaultConverter();

        LocalDateTime ldt = LocalDateTime.of(2000, 1, 1, 0, 0, 0);
        long epochMilli = ldt.atZone(converter.getOptions().getZoneId()).toInstant().toEpochMilli();

        AtomicLong atomicLong = LocalDateTimeConversions.toAtomicLong(ldt, converter);
        assertEquals(epochMilli, atomicLong.get());
    }

    @Test
    public void testToTimestamp() {
        Converter converter = defaultConverter();

        LocalDateTime ldt = LocalDateTime.of(2022, 2, 22, 22, 22, 22, 222_000_000);
        Timestamp ts = LocalDateTimeConversions.toTimestamp(ldt, converter);

        long expected = ldt.atZone(converter.getOptions().getZoneId()).toInstant().toEpochMilli();
        assertEquals(expected, ts.getTime());
    }

    @Test
    public void testToCalendar() {
        Converter converter = defaultConverter();

        LocalDateTime ldt = LocalDateTime.of(2020, 6, 30, 12, 0, 0);
        Calendar cal = LocalDateTimeConversions.toCalendar(ldt, converter);

        long expectedMillis = ldt.atZone(converter.getOptions().getZoneId()).toInstant().toEpochMilli();
        assertEquals(expectedMillis, cal.getTimeInMillis());

        // Verify that the Calendar uses the same TimeZone as the converter options
        assertEquals(converter.getOptions().getTimeZone(), cal.getTimeZone());
    }

    @Test
    public void testToSqlDateAndDate() {
        Converter converter = defaultConverter();

        LocalDateTime ldt = LocalDateTime.of(2010, 5, 20, 5, 5, 5);
        long expected = ldt.atZone(converter.getOptions().getZoneId()).toInstant().toEpochMilli();

        java.sql.Date sqlDate = LocalDateTimeConversions.toSqlDate(ldt, converter);
        assertEquals(expected, sqlDate.getTime());

        Date javaDate = LocalDateTimeConversions.toDate(ldt, converter);
        assertEquals(expected, javaDate.getTime());
    }

    @Test
    public void testToBigIntegerAndBigDecimal() {
        Converter converter = defaultConverter();

        LocalDateTime ldt = LocalDateTime.of(2030, 1, 1, 0, 0, 0);
        Instant instant = ldt.atZone(converter.getOptions().getZoneId()).toInstant();

        BigInteger expectedBigInt = InstantConversions.toBigInteger(instant, converter);
        BigDecimal expectedBigDec = InstantConversions.toBigDecimal(instant, converter);

        assertEquals(expectedBigInt, LocalDateTimeConversions.toBigInteger(ldt, converter));
        assertEquals(expectedBigDec, LocalDateTimeConversions.toBigDecimal(ldt, converter));
    }

    @Test
    public void testToString() {
        Converter converter = defaultConverter();

        LocalDateTime ldt = LocalDateTime.of(2005, 8, 15, 13, 45, 30, 0);
        String expected = ldt.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        assertEquals(expected, LocalDateTimeConversions.toString(ldt, converter));
    }

    @Test
    public void testToMap() {
        Converter converter = defaultConverter();

        LocalDateTime ldt = LocalDateTime.of(1995, 12, 25, 6, 30, 15);
        Map<?, ?> map = LocalDateTimeConversions.toMap(ldt, converter);

        assertTrue(map instanceof Map);
        assertEquals(2, map.size());

        // Keys are defined in MapConversions – we use the literal strings that the implementation uses.
        assertEquals(ldt.toLocalDate().toString(), map.get("date"));
        assertEquals(ldt.toLocalTime().toString(), map.get("time"));
    }
}
