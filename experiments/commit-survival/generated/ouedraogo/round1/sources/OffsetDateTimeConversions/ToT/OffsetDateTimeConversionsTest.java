package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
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
import java.util.TimeZone;

import static org.junit.Assert.*;

public class OffsetDateTimeConversionsTest {

    /** Helper to create a Converter with default options (system default zone & time‑zone). */
    private static Converter createDefaultConverter() {
        // ConverterOptions is assumed to have a public no‑arg constructor that supplies the system defaults.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToInstant() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-03-15T10:15:30+02:00");
        Converter converter = createDefaultConverter();

        Instant expected = odt.toInstant();
        Instant actual = OffsetDateTimeConversions.toInstant(odt, converter);

        assertEquals(expected, actual);
    }

    @Test
    public void testToLong() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-03-15T10:15:30.123456789+02:00");
        Converter converter = createDefaultConverter();

        long expected = odt.toInstant().toEpochMilli();
        long actual = OffsetDateTimeConversions.toLong(odt, converter);

        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDateTime() {
        OffsetDateTime odt = OffsetDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC);
        Converter converter = createDefaultConverter();

        LocalDateTime expected = odt.toInstant()
                .atZone(converter.getOptions().getZoneId())
                .toLocalDateTime();
        LocalDateTime actual = OffsetDateTimeConversions.toLocalDateTime(odt, converter);

        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDate() {
        OffsetDateTime odt = OffsetDateTime.of(2020, 2, 29, 5, 0, 0, 0, ZoneOffset.ofHours(-5));
        Converter converter = createDefaultConverter();

        LocalDate expected = odt.toInstant()
                .atZone(converter.getOptions().getZoneId())
                .toLocalDate();
        LocalDate actual = OffsetDateTimeConversions.toLocalDate(odt, converter);

        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalTime() {
        OffsetDateTime odt = OffsetDateTime.of(2022, 7, 4, 12, 30, 45, 987654321, ZoneOffset.ofHoursMinutes(3, 45));
        Converter converter = createDefaultConverter();

        LocalTime expected = odt.toInstant()
                .atZone(converter.getOptions().getZoneId())
                .toLocalTime();
        LocalTime actual = OffsetDateTimeConversions.toLocalTime(odt, converter);

        assertEquals(expected, actual);
    }

    @Test
    public void testToAtomicLong() {
        OffsetDateTime odt = OffsetDateTime.parse("1970-01-01T00:00:01Z");
        Converter converter = createDefaultConverter();

        AtomicLong expected = new AtomicLong(odt.toInstant().toEpochMilli());
        AtomicLong actual = OffsetDateTimeConversions.toAtomicLong(odt, converter);

        assertEquals(expected.get(), actual.get());
    }

    @Test
    public void testToTimestamp() {
        OffsetDateTime odt = OffsetDateTime.parse("2000-01-01T00:00:00+00:00");
        Converter converter = createDefaultConverter();

        Timestamp expected = Timestamp.from(odt.toInstant());
        Timestamp actual = OffsetDateTimeConversions.toTimestamp(odt, converter);

        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar() {
        OffsetDateTime odt = OffsetDateTime.ofInstant(Instant.ofEpochMilli(123456789L), ZoneOffset.UTC);
        Converter converter = createDefaultConverter();

        Calendar actual = OffsetDateTimeConversions.toCalendar(odt, converter);
        Calendar expected = Calendar.getInstance(converter.getOptions().getTimeZone());
        expected.setTimeInMillis(odt.toInstant().toEpochMilli());

        assertEquals(expected.getTimeInMillis(), actual.getTimeInMillis());
        assertEquals(expected.getTimeZone(), actual.getTimeZone());
    }

    @Test
    public void testToSqlDate() {
        OffsetDateTime odt = OffsetDateTime.parse("2021-08-15T00:00:00+00:00");
        Converter converter = createDefaultConverter();

        java.sql.Date expected = new java.sql.Date(odt.toInstant().toEpochMilli());
        java.sql.Date actual = OffsetDateTimeConversions.toSqlDate(odt, converter);

        assertEquals(expected, actual);
    }

    @Test
    public void testToZonedDateTime() {
        OffsetDateTime odt = OffsetDateTime.of(2022, 10, 5, 14, 20, 30, 0, ZoneOffset.ofHours(-4));
        Converter converter = createDefaultConverter();

        ZonedDateTime expected = odt.toInstant().atZone(converter.getOptions().getZoneId());
        ZonedDateTime actual = OffsetDateTimeConversions.toZonedDateTime(odt, converter);

        assertEquals(expected, actual);
    }

    @Test
    public void testToDate() {
        OffsetDateTime odt = OffsetDateTime.parse("1999-12-31T23:59:59Z");
        Converter converter = createDefaultConverter();

        Date expected = new Date(odt.toInstant().toEpochMilli());
        Date actual = OffsetDateTimeConversions.toDate(odt, converter);

        assertEquals(expected, actual);
    }

    @Test
    public void testToBigInteger() {
        OffsetDateTime odt = OffsetDateTime.parse("2020-01-01T00:00:00.123456789Z");
        Converter converter = createDefaultConverter();

        Instant instant = odt.toInstant();
        // InstantConversions.toBigInteger(instant) is effectively epoch seconds * 1_000_000_000 + nanos
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(instant.getNano()));
        BigInteger actual = OffsetDateTimeConversions.toBigInteger(odt, converter);

        assertEquals(expected, actual);
    }

    @Test
    public void testToBigDecimal() {
        OffsetDateTime odt = OffsetDateTime.parse("2020-01-01T00:00:00.500000000Z");
        Converter converter = createDefaultConverter();

        Instant instant = odt.toInstant();
        // Conversion to BigDecimal: seconds + nanos/1_000_000_000
        BigDecimal expected = BigDecimal.valueOf(instant.getEpochSecond())
                .add(BigDecimal.valueOf(instant.getNano(), 9));
        BigDecimal actual = OffsetDateTimeConversions.toBigDecimal(odt, converter);

        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    public void testToOffsetTime() {
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 9, 15, 0, 0, ZoneOffset.ofHoursMinutes(2, 30));
        Converter converter = createDefaultConverter();

        OffsetTime expected = odt.toOffsetTime();
        OffsetTime actual = OffsetDateTimeConversions.toOffsetTime(odt, converter);

        assertEquals(expected, actual);
    }

    @Test
    public void testToString() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-04-01T12:34:56+09:00");
        Converter converter = createDefaultConverter();

        String expected = odt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        String actual = OffsetDateTimeConversions.toString(odt, converter);

        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        OffsetDateTime odt = OffsetDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-8));
        Converter converter = createDefaultConverter();

        Map<String, Object> actual = OffsetDateTimeConversions.toMap(odt, converter);
        ZonedDateTime zdt = odt.toInstant().atZone(converter.getOptions().getZoneId());

        assertEquals(3, actual.size());
        assertEquals(zdt.toLocalDate().toString(), actual.get(MapConversions.DATE));
        assertEquals(zdt.toLocalTime().toString(), actual.get(MapConversions.TIME));
        assertEquals(zdt.getOffset().toString(), actual.get(MapConversions.OFFSET));
    }

    @Test
    public void testToDouble() {
        OffsetDateTime odt = OffsetDateTime.ofInstant(Instant.ofEpochSecond(1609459200L, 250_000_000), ZoneOffset.UTC);
        Converter converter = createDefaultConverter();

        Instant instant = odt.toInstant();
        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000.0;
        double actual = OffsetDateTimeConversions.toDouble(odt, converter);

        assertEquals(expected, actual, 1e-12);
    }

    /** Verify that a null source causes a NullPointerException for all conversion methods. */
    @Test
    public void testNullInputThrowsNPE() {
        Converter converter = createDefaultConverter();

        // Array of lambdas invoking each static method with null input.
        Runnable[] calls = new Runnable[]{
                () -> OffsetDateTimeConversions.toInstant(null, converter),
                () -> OffsetDateTimeConversions.toLong(null, converter),
                () -> OffsetDateTimeConversions.toLocalDateTime(null, converter),
                () -> OffsetDateTimeConversions.toLocalDate(null, converter),
                () -> OffsetDateTimeConversions.toLocalTime(null, converter),
                () -> OffsetDateTimeConversions.toAtomicLong(null, converter),
                () -> OffsetDateTimeConversions.toTimestamp(null, converter),
                () -> OffsetDateTimeConversions.toCalendar(null, converter),
                () -> OffsetDateTimeConversions.toSqlDate(null, converter),
                () -> OffsetDateTimeConversions.toZonedDateTime(null, converter),
                () -> OffsetDateTimeConversions.toDate(null, converter),
                () -> OffsetDateTimeConversions.toBigInteger(null, converter),
                () -> OffsetDateTimeConversions.toBigDecimal(null, converter),
                () -> OffsetDateTimeConversions.toOffsetTime(null, converter),
                () -> OffsetDateTimeConversions.toString(null, converter),
                () -> OffsetDateTimeConversions.toMap(null, converter),
                () -> OffsetDateTimeConversions.toDouble(null, converter)
        };

        for (Runnable r : calls) {
            try {
                r.run();
                fail("Expected NullPointerException");
            } catch (NullPointerException expected) {
                // expected
            }
        }
    }
}
