package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link ZonedDateTimeConversions}.
 *
 * The tests cover:
 *   • Normal operation of each conversion method.
 *   • Edge cases such as {@code null} input (expected NPE).
 *   • Zone‑conversion behaviour when the {@link Converter} is configured with a different zone.
 *   • Consistency with the corresponding {@link InstantConversions} helpers where applicable.
 *
 * No external mocking frameworks are used – all objects are instantiated via the public
 * constructors / factory methods that appear in the supplied source code.
 */
public class ZonedDateTimeConversionsTest {

    /**
     * Helper that creates a {@link Converter} whose {@link ConverterOptions}
     * are configured to use the supplied {@link ZoneId} (and matching {@link TimeZone}).
     */
    private static Converter createConverterWithZone(ZoneId zoneId) throws Exception {
        ConverterOptions options = new ConverterOptions();               // default instance
        // The real ConverterOptions class is not visible; we set its private fields via reflection.
        Field zoneIdField = ConverterOptions.class.getDeclaredField("zoneId");
        zoneIdField.setAccessible(true);
        zoneIdField.set(options, zoneId);

        Field timeZoneField = ConverterOptions.class.getDeclaredField("timeZone");
        timeZoneField.setAccessible(true);
        timeZoneField.set(options, TimeZone.getTimeZone(zoneId));

        return new Converter(options);
    }

    @Test
    public void testToLong() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 3, 14, 15, 9, 26, 123_000_000,
                                            ZoneId.of("UTC"));
        Converter converter = new Converter(new ConverterOptions()); // zone irrelevant for toLong
        long expected = zdt.toInstant().toEpochMilli();
        assertEquals(expected, ZonedDateTimeConversions.toLong(zdt, converter));
    }

    @Test
    public void testToDouble() {
        ZonedDateTime zdt = ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 500_000_000,
                                            ZoneId.of("UTC"));
        Converter converter = new Converter(new ConverterOptions());
        double result = ZonedDateTimeConversions.toDouble(zdt, converter);
        // InstantConversions.toDouble is expected to return epoch‑seconds with fractional part.
        double expected = zdt.toInstant().getEpochSecond() + zdt.toInstant().getNano() / 1_000_000_000d;
        assertEquals(expected, result, 1e-12);
    }

    @Test
    public void testToInstant() {
        ZonedDateTime zdt = ZonedDateTime.now();
        Converter converter = new Converter(new ConverterOptions());
        Instant result = ZonedDateTimeConversions.toInstant(zdt, converter);
        assertEquals(zdt.toInstant(), result);
    }

    @Test
    public void testToLocalDateTime_SameZone() throws Exception {
        ZoneId zone = ZoneId.systemDefault(); // use system default for simplicity
        ZonedDateTime zdt = ZonedDateTime.of(2021, 5, 4, 12, 30, 45, 0, zone);
        Converter converter = createConverterWithZone(zone); // same zone
        LocalDateTime expected = zdt.withZoneSameInstant(zone).toLocalDateTime();
        assertEquals(expected, ZonedDateTimeConversions.toLocalDateTime(zdt, converter));
    }

    @Test
    public void testToLocalDate_DifferentZone() throws Exception {
        ZonedDateTime source = ZonedDateTime.of(2021, 12, 31, 23, 0, 0, 0,
                                                ZoneId.of("America/New_York"));
        // Converter configured for UTC – the date should become 2022‑01‑01
        Converter converter = createConverterWithZone(ZoneId.of("UTC"));
        LocalDate result = ZonedDateTimeConversions.toLocalDate(source, converter);
        LocalDate expected = source.withZoneSameInstant(ZoneId.of("UTC")).toLocalDate();
        assertEquals(expected, result);
    }

    @Test
    public void testToLocalTime_DifferentZone() throws Exception {
        ZonedDateTime source = ZonedDateTime.of(2021, 12, 31, 23, 15, 0, 0,
                                                ZoneId.of("America/Los_Angeles"));
        // Converter configured for Europe/Paris (+1 hour offset from UTC)
        Converter converter = createConverterWithZone(ZoneId.of("Europe/Paris"));
        LocalTime result = ZonedDateTimeConversions.toLocalTime(source, converter);
        LocalTime expected = source.withZoneSameInstant(ZoneId.of("Europe/Paris")).toLocalTime();
        assertEquals(expected, result);
    }

    @Test
    public void testToOffsetDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2020, 2, 29, 6, 30, 0, 0,
                                            ZoneId.of("Asia/Tokyo"));
        Converter converter = new Converter(new ConverterOptions());
        OffsetDateTime result = ZonedDateTimeConversions.toOffsetDateTime(zdt, converter);
        assertEquals(zdt.toOffsetDateTime(), result);
    }

    @Test
    public void testToAtomicLong() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_600_000_000_000L),
                                                   ZoneId.of("UTC"));
        Converter converter = new Converter(new ConverterOptions());
        AtomicLong atomic = ZonedDateTimeConversions.toAtomicLong(zdt, converter);
        assertEquals(zdt.toInstant().toEpochMilli(), atomic.get());
    }

    @Test
    public void testToTimestamp() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.now(), ZoneId.of("UTC"));
        Converter converter = new Converter(new ConverterOptions());
        Timestamp ts = ZonedDateTimeConversions.toTimestamp(zdt, converter);
        assertEquals(Timestamp.from(zdt.toInstant()), ts);
    }

    @Test
    public void testToCalendar() throws Exception {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_234_567_890L),
                                                   ZoneId.of("UTC"));
        // Use a converter with a non‑UTC time zone to verify the Calendar’s time‑zone is set.
        Converter converter = createConverterWithZone(ZoneId.of("America/New_York"));
        Calendar cal = ZonedDateTimeConversions.toCalendar(zdt, converter);
        assertEquals(TimeZone.getTimeZone("America/New_York"), cal.getTimeZone());
        assertEquals(zdt.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDate() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(9_876_543_210L),
                                                   ZoneId.of("UTC"));
        Converter converter = new Converter(new ConverterOptions());
        java.sql.Date sqlDate = ZonedDateTimeConversions.toSqlDate(zdt, converter);
        assertEquals(new java.sql.Date(9_876_543_210L), sqlDate);
    }

    @Test
    public void testToDate() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(123_456_789L),
                                                   ZoneId.of("UTC"));
        Converter converter = new Converter(new ConverterOptions());
        Date date = ZonedDateTimeConversions.toDate(zdt, converter);
        assertEquals(new Date(123_456_789L), date);
    }

    @Test
    public void testToBigInteger() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochSecond(1_600_000_000L, 250_000_000),
                                                   ZoneId.of("UTC"));
        Converter converter = new Converter(new ConverterOptions());
        BigInteger result = ZonedDateTimeConversions.toBigInteger(zdt, converter);
        BigInteger expected = InstantConversions.toBigInteger(zdt.toInstant(), converter);
        assertEquals(expected, result);
    }

    @Test
    public void testToBigDecimal() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochSecond(1_600_000_000L, 750_000_000),
                                                   ZoneId.of("UTC"));
        Converter converter = new Converter(new ConverterOptions());
        BigDecimal result = ZonedDateTimeConversions.toBigDecimal(zdt, converter);
        BigDecimal expected = InstantConversions.toBigDecimal(zdt.toInstant(), converter);
        assertEquals(0, expected.compareTo(result)); // compareTo == 0 means numerically equal
    }

    @Test
    public void testToString() {
        ZonedDateTime zdt = ZonedDateTime.of(2022, 8, 15, 10, 20, 30, 0, ZoneId.of("Europe/London"));
        Converter converter = new Converter(new ConverterOptions());
        String expected = zdt.format(DateTimeFormatter.ISO_DATE_TIME);
        assertEquals(expected, ZonedDateTimeConversions.toString(zdt, converter));
    }

    @Test
    public void testToMap() {
        ZonedDateTime zdt = ZonedDateTime.of(2021, 11, 7, 2, 30, 0, 0,
                                            ZoneId.of("America/New_York"));
        Converter converter = new Converter(new ConverterOptions());
        Map<String, Object> map = ZonedDateTimeConversions.toMap(zdt, converter);
        assertThat(map, allOf(
                hasEntry(MapConversions.DATE, zdt.toLocalDate().toString()),
                hasEntry(MapConversions.TIME, zdt.toLocalTime().toString()),
                hasEntry(MapConversions.ZONE, zdt.getZone().toString())
        ));
        assertEquals(3, map.size());
    }

    @Test(expected = NullPointerException.class)
    public void testNullInputThrowsNPE() {
        Converter converter = new Converter(new ConverterOptions());
        ZonedDateTimeConversions.toLong(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testNullConverterThrowsNPE() {
        ZonedDateTime zdt = ZonedDateTime.now();
        ZonedDateTimeConversions.toLong(zdt, null);
    }
}
