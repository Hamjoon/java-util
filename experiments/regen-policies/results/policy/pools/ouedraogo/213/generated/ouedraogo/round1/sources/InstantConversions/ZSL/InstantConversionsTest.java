package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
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

public class InstantConversionsTest {

    /** Helper creates a Converter that uses UTC for both ZoneId and TimeZone. */
    private Converter utcConverter() {
        // Assume ConverterOptions has a public no‑arg constructor and setters for zoneId/timeZone.
        ConverterOptions options = new ConverterOptions();
        // The real library uses ZoneId and TimeZone; we set them via reflection if setters are not present.
        try {
            // Try conventional setters first
            options.getClass().getMethod("setZoneId", ZoneId.class).invoke(options, ZoneId.of("UTC"));
            options.getClass().getMethod("setTimeZone", TimeZone.class).invoke(options, TimeZone.getTimeZone("UTC"));
        } catch (Exception ignored) {
            // Fallback: directly set the private fields via reflection
            try {
                java.lang.reflect.Field zoneIdField = options.getClass().getDeclaredField("zoneId");
                zoneIdField.setAccessible(true);
                zoneIdField.set(options, ZoneId.of("UTC"));

                java.lang.reflect.Field timeZoneField = options.getClass().getDeclaredField("timeZone");
                timeZoneField.setAccessible(true);
                timeZoneField.set(options, TimeZone.getTimeZone("UTC"));
            } catch (Exception e) {
                throw new RuntimeException("Unable to configure ConverterOptions for tests", e);
            }
        }
        return new Converter(options);
    }

    private final Instant sampleInstant = Instant.parse("2023-03-25T12:34:56.123456789Z");
    private final Converter utcConverter = utcConverter();

    @Test
    public void testToMap() {
        Map<String, Object> map = InstantConversions.toMap(sampleInstant, utcConverter);
        assertNotNull(map);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(MapConversions.INSTANT));
        assertEquals(sampleInstant.toString(), map.get(MapConversions.INSTANT));
    }

    @Test
    public void testToZonedDateTime() {
        ZonedDateTime zdt = InstantConversions.toZonedDateTime(sampleInstant, utcConverter);
        assertEquals(sampleInstant.atZone(ZoneId.of("UTC")), zdt);
    }

    @Test
    public void testToOffsetDateTime() {
        OffsetDateTime odt = InstantConversions.toOffsetDateTime(sampleInstant, utcConverter);
        // UTC offset is zero
        assertEquals(sampleInstant.atOffset(ZoneOffset.UTC), odt);
    }

    @Test
    public void testToLong() {
        long epochMilli = InstantConversions.toLong(sampleInstant, utcConverter);
        assertEquals(sampleInstant.toEpochMilli(), epochMilli);
    }

    @Test
    public void testToDouble() {
        double d = InstantConversions.toDouble(sampleInstant, utcConverter);
        double expected = sampleInstant.getEpochSecond() + sampleInstant.getNano() / 1_000_000_000d;
        assertEquals(expected, d, 1e-12);
    }

    @Test
    public void testToAtomicLong() {
        AtomicLong atomic = InstantConversions.toAtomicLong(sampleInstant, utcConverter);
        assertEquals(sampleInstant.toEpochMilli(), atomic.get());
    }

    @Test
    public void testToTimestamp() {
        Timestamp ts = InstantConversions.toTimestamp(sampleInstant, utcConverter);
        assertEquals(Timestamp.from(sampleInstant), ts);
    }

    @Test
    public void testToSqlDate() {
        java.sql.Date sqlDate = InstantConversions.toSqlDate(sampleInstant, utcConverter);
        java.sql.Date expected = java.sql.Date.valueOf(sampleInstant.atZone(ZoneId.of("UTC")).toLocalDate());
        assertEquals(expected, sqlDate);
    }

    @Test
    public void testToDate() {
        Date date = InstantConversions.toDate(sampleInstant, utcConverter);
        Date expected = new Date(sampleInstant.toEpochMilli());
        assertEquals(expected, date);
    }

    @Test
    public void testToCalendar() {
        Calendar cal = InstantConversions.toCalendar(sampleInstant, utcConverter);
        assertNotNull(cal);
        assertEquals(sampleInstant.toEpochMilli(), cal.getTimeInMillis());
        // The calendar should be in the UTC time zone
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
    }

    @Test
    public void testToBigInteger() {
        BigInteger bi = InstantConversions.toBigInteger(sampleInstant, utcConverter);
        BigInteger expected = BigInteger.valueOf(sampleInstant.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(sampleInstant.getNano()));
        assertEquals(expected, bi);
    }

    @Test
    public void testToBigDecimal() {
        BigDecimal bd = InstantConversions.toBigDecimal(sampleInstant, utcConverter);
        // Build expected BigDecimal with full precision
        BigDecimal seconds = new BigDecimal(sampleInstant.getEpochSecond());
        BigDecimal nanos = new BigDecimal(sampleInstant.getNano())
                .divide(BigDecimal.valueOf(1_000_000_000L));
        BigDecimal expected = seconds.add(nanos);
        assertEquals(0, expected.compareTo(bd));
    }

    @Test
    public void testToLocalDateTime() {
        LocalDateTime ldt = InstantConversions.toLocalDateTime(sampleInstant, utcConverter);
        assertEquals(sampleInstant.atZone(ZoneId.of("UTC")).toLocalDateTime(), ldt);
    }

    @Test
    public void testToLocalDate() {
        LocalDate ld = InstantConversions.toLocalDate(sampleInstant, utcConverter);
        assertEquals(sampleInstant.atZone(ZoneId.of("UTC")).toLocalDate(), ld);
    }

    @Test
    public void testToLocalTime() {
        LocalTime lt = InstantConversions.toLocalTime(sampleInstant, utcConverter);
        assertEquals(sampleInstant.atZone(ZoneId.of("UTC")).toLocalTime(), lt);
    }
}
