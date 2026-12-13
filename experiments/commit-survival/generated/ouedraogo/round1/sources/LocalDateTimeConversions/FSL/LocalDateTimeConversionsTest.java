package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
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

public class LocalDateTimeConversionsTest {

    /** Helper to create a mock Converter that uses the supplied ZoneId / TimeZone */
    private Converter mockConverter(ZoneId zoneId, TimeZone timeZone) {
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(zoneId);
        Mockito.when(options.getTimeZone()).thenReturn(timeZone);
        return converter;
    }

    @Test
    public void testToZonedDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 12, 34, 56, 123_000_000);
        Converter converter = mockConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        ZonedDateTime zdt = LocalDateTimeConversions.toZonedDateTime(ldt, converter);
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
        assertEquals(ldt, zdt.toLocalDateTime());
    }

    @Test
    public void testToOffsetDateTime_Utc() {
        LocalDateTime ldt = LocalDateTime.of(2022, 12, 31, 23, 0);
        Converter converter = mockConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        OffsetDateTime odt = LocalDateTimeConversions.toOffsetDateTime(ldt, converter);
        assertEquals(ZoneOffset.UTC, odt.getOffset());
        assertEquals(ldt, odt.toLocalDateTime());
    }

    @Test
    public void testToInstantAndLongAndDouble() {
        LocalDateTime ldt = LocalDateTime.of(2021, 1, 1, 0, 0, 0, 0);
        Converter converter = mockConverter(ZoneId.of("America/New_York"), TimeZone.getTimeZone("America/New_York"));

        // expected instant based on the supplied zone
        ZonedDateTime expectedZdt = ZonedDateTime.of(ldt, ZoneId.of("America/New_York"));
        Instant expectedInstant = expectedZdt.toInstant();

        // toInstant
        Instant actualInstant = LocalDateTimeConversions.toInstant(ldt, converter);
        assertEquals(expectedInstant, actualInstant);

        // toLong (epoch milli)
        long expectedMillis = expectedInstant.toEpochMilli();
        long actualMillis = LocalDateTimeConversions.toLong(ldt, converter);
        assertEquals(expectedMillis, actualMillis);

        // toDouble – compare with the static helper in InstantConversions
        double expectedDouble = InstantConversions.toDouble(expectedInstant, converter);
        double actualDouble = LocalDateTimeConversions.toDouble(ldt, converter);
        assertEquals(expectedDouble, actualDouble, 0.0);
    }

    @Test
    public void testToLocalDateTimeDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2020, 2, 29, 15, 45, 30);
        Converter converter = mockConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        assertEquals(ldt, LocalDateTimeConversions.toLocalDateTime(ldt, converter));
        assertEquals(ldt.toLocalDate(), LocalDateTimeConversions.toLocalDate(ldt, converter));
        assertEquals(ldt.toLocalTime(), LocalDateTimeConversions.toLocalTime(ldt, converter));
    }

    @Test
    public void testToAtomicLong() {
        LocalDateTime ldt = LocalDateTime.of(2019, 7, 4, 9, 30);
        Converter converter = mockConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        AtomicLong atomic = LocalDateTimeConversions.toAtomicLong(ldt, converter);
        long expected = LocalDateTimeConversions.toLong(ldt, converter);
        assertEquals(expected, atomic.get());
    }

    @Test
    public void testToTimestamp() {
        LocalDateTime ldt = LocalDateTime.of(2018, 12, 25, 0, 0);
        Converter converter = mockConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        Timestamp ts = LocalDateTimeConversions.toTimestamp(ldt, converter);
        Instant expected = ldt.atZone(ZoneId.of("UTC")).toInstant();
        assertEquals(Timestamp.from(expected), ts);
    }

    @Test
    public void testToCalendar() {
        LocalDateTime ldt = LocalDateTime.of(2017, 3, 14, 2, 30);
        Converter converter = mockConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        Calendar cal = LocalDateTimeConversions.toCalendar(ldt, converter);
        Instant expected = ldt.atZone(ZoneId.of("UTC")).toInstant();
        assertEquals(expected.toEpochMilli(), cal.getTimeInMillis());
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
    }

    @Test
    public void testToSqlDateAndDate() {
        LocalDateTime ldt = LocalDateTime.of(2016, 6, 30, 23, 59, 59);
        Converter converter = mockConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        java.sql.Date sqlDate = LocalDateTimeConversions.toSqlDate(ldt, converter);
        Date utilDate = LocalDateTimeConversions.toDate(ldt, converter);
        long expectedMillis = LocalDateTimeConversions.toLong(ldt, converter);

        assertEquals(expectedMillis, sqlDate.getTime());
        assertEquals(expectedMillis, utilDate.getTime());
    }

    @Test
    public void testToBigIntegerAndBigDecimal() {
        LocalDateTime ldt = LocalDateTime.of(2015, 5, 5, 5, 5, 5);
        Converter converter = mockConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        Instant instant = LocalDateTimeConversions.toInstant(ldt, converter);
        BigInteger expectedBigInt = InstantConversions.toBigInteger(instant, converter);
        BigDecimal expectedBigDec = InstantConversions.toBigDecimal(instant, converter);

        assertEquals(expectedBigInt, LocalDateTimeConversions.toBigInteger(ldt, converter));
        assertEquals(0, expectedBigDec.compareTo(LocalDateTimeConversions.toBigDecimal(ldt, converter)));
    }

    @Test
    public void testToStringFormatting() {
        LocalDateTime ldt = LocalDateTime.of(2024, 1, 2, 3, 4, 5, 600_000_000);
        Converter converter = mockConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        String formatted = LocalDateTimeConversions.toString(ldt, converter);
        assertEquals(ldt.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME), formatted);
    }

    @Test
    public void testToMap() {
        LocalDateTime ldt = LocalDateTime.of(2024, 12, 31, 23, 59, 59);
        Converter converter = mockConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        Map<?, ?> map = LocalDateTimeConversions.toMap(ldt, converter);
        assertEquals(2, map.size());
        assertTrue(map.containsKey(MapConversions.DATE));
        assertTrue(map.containsKey(MapConversions.TIME));
        assertEquals(ldt.toLocalDate().toString(), map.get(MapConversions.DATE));
        assertEquals(ldt.toLocalTime().toString(), map.get(MapConversions.TIME));
    }
}
