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

    /** Helper that creates a Converter whose options are configured for the supplied zone. */
    private static Converter converterFor(ZoneId zoneId) {
        ConverterOptions options = new ConverterOptions();

        // Try to set the zoneId via a public setter; if it does not exist fall back to reflection.
        try {
            options.getClass()
                    .getMethod("setZoneId", ZoneId.class)
                    .invoke(options, zoneId);
        } catch (Exception ignored) {
            // No public setter – try to set the private field directly.
            try {
                java.lang.reflect.Field f = options.getClass().getDeclaredField("zoneId");
                f.setAccessible(true);
                f.set(options, zoneId);
            } catch (Exception e) {
                throw new RuntimeException("Unable to set zoneId on ConverterOptions", e);
            }
        }

        // TimeZone is derived from the same ZoneId.
        TimeZone tz = TimeZone.getTimeZone(zoneId);
        try {
            options.getClass()
                    .getMethod("setTimeZone", TimeZone.class)
                    .invoke(options, tz);
        } catch (Exception ignored) {
            try {
                java.lang.reflect.Field f = options.getClass().getDeclaredField("timeZone");
                f.setAccessible(true);
                f.set(options, tz);
            } catch (Exception e) {
                throw new RuntimeException("Unable to set timeZone on ConverterOptions", e);
            }
        }

        return new Converter(options);
    }

    private static final Instant SAMPLE_INSTANT = Instant.parse("2023-01-02T03:04:05.123456789Z");
    private static final ZoneId ZONE_UTC = ZoneOffset.UTC;
    private static final ZoneId ZONE_NEW_YORK = ZoneId.of("America/New_York");

    @Test
    public void testToMap() {
        Converter conv = converterFor(ZONE_UTC);
        Map<String, Object> map = InstantConversions.toMap(SAMPLE_INSTANT, conv);
        assertNotNull(map);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(MapConversions.INSTANT));
        assertEquals(SAMPLE_INSTANT.toString(), map.get(MapConversions.INSTANT));
    }

    @Test
    public void testToZonedDateTime() {
        Converter conv = converterFor(ZONE_NEW_YORK);
        ZonedDateTime zdt = InstantConversions.toZonedDateTime(SAMPLE_INSTANT, conv);
        ZonedDateTime expected = SAMPLE_INSTANT.atZone(ZONE_NEW_YORK);
        assertEquals(expected, zdt);
    }

    @Test
    public void testToOffsetDateTime() {
        Converter conv = converterFor(ZONE_NEW_YORK);
        OffsetDateTime odt = InstantConversions.toOffsetDateTime(SAMPLE_INSTANT, conv);
        // The offset for New York on 2023‑01‑02 is -05:00
        ZoneOffset expectedOffset = ZoneOffset.ofHours(-5);
        OffsetDateTime expected = SAMPLE_INSTANT.atOffset(expectedOffset);
        assertEquals(expected, odt);
    }

    @Test
    public void testToLong() {
        Converter conv = converterFor(ZONE_UTC);
        long epochMilli = InstantConversions.toLong(SAMPLE_INSTANT, conv);
        assertEquals(SAMPLE_INSTANT.toEpochMilli(), epochMilli);
    }

    @Test
    public void testToDouble() {
        Converter conv = converterFor(ZONE_UTC);
        double seconds = InstantConversions.toDouble(SAMPLE_INSTANT, conv);
        // Expected value: epoch seconds + nanos / 1_000_000_000
        double expected = SAMPLE_INSTANT.getEpochSecond() + SAMPLE_INSTANT.getNano() / 1_000_000_000d;
        assertEquals(expected, seconds, 1e-12);
    }

    @Test
    public void testToAtomicLong() {
        Converter conv = converterFor(ZONE_UTC);
        AtomicLong atomic = InstantConversions.toAtomicLong(SAMPLE_INSTANT, conv);
        assertEquals(SAMPLE_INSTANT.toEpochMilli(), atomic.get());
    }

    @Test
    public void testToTimestamp() {
        Converter conv = converterFor(ZONE_UTC);
        Timestamp ts = InstantConversions.toTimestamp(SAMPLE_INSTANT, conv);
        assertEquals(Timestamp.from(SAMPLE_INSTANT), ts);
    }

    @Test
    public void testToSqlDate() {
        Converter conv = converterFor(ZONE_NEW_YORK);
        java.sql.Date sqlDate = InstantConversions.toSqlDate(SAMPLE_INSTANT, conv);
        LocalDate expected = SAMPLE_INSTANT.atZone(ZONE_NEW_YORK).toLocalDate();
        assertEquals(java.sql.Date.valueOf(expected), sqlDate);
    }

    @Test
    public void testToDate() {
        Converter conv = converterFor(ZONE_UTC);
        Date date = InstantConversions.toDate(SAMPLE_INSTANT, conv);
        assertEquals(new Date(SAMPLE_INSTANT.toEpochMilli()), date);
    }

    @Test
    public void testToCalendar() {
        Converter conv = converterFor(ZONE_NEW_YORK);
        Calendar cal = InstantConversions.toCalendar(SAMPLE_INSTANT, conv);
        assertNotNull(cal);
        // Calendar should be set to the same instant in the supplied zone.
        assertEquals(TimeZone.getTimeZone(ZONE_NEW_YORK), cal.getTimeZone());
        assertEquals(SAMPLE_INSTANT.toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToBigInteger() {
        Converter conv = converterFor(ZONE_UTC);
        BigInteger bi = InstantConversions.toBigInteger(SAMPLE_INSTANT, conv);
        // total nanoseconds = seconds * 1_000_000_000 + nanos
        BigInteger expected = BigInteger.valueOf(SAMPLE_INSTANT.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(SAMPLE_INSTANT.getNano()));
        assertEquals(expected, bi);
    }

    @Test
    public void testToBigDecimal() {
        Converter conv = converterFor(ZONE_UTC);
        BigDecimal bd = InstantConversions.toBigDecimal(SAMPLE_INSTANT, conv);
        // The BigDecimal should represent the same value as the double conversion.
        double asDouble = SAMPLE_INSTANT.getEpochSecond() + SAMPLE_INSTANT.getNano() / 1_000_000_000d;
        assertEquals(BigDecimal.valueOf(asDouble), bd);
    }

    @Test
    public void testToLocalDateTime() {
        Converter conv = converterFor(ZONE_NEW_YORK);
        LocalDateTime ldt = InstantConversions.toLocalDateTime(SAMPLE_INSTANT, conv);
        LocalDateTime expected = SAMPLE_INSTANT.atZone(ZONE_NEW_YORK).toLocalDateTime();
        assertEquals(expected, ldt);
    }

    @Test
    public void testToLocalDate() {
        Converter conv = converterFor(ZONE_NEW_YORK);
        LocalDate ld = InstantConversions.toLocalDate(SAMPLE_INSTANT, conv);
        LocalDate expected = SAMPLE_INSTANT.atZone(ZONE_NEW_YORK).toLocalDate();
        assertEquals(expected, ld);
    }

    @Test
    public void testToLocalTime() {
        Converter conv = converterFor(ZONE_NEW_YORK);
        LocalTime lt = InstantConversions.toLocalTime(SAMPLE_INSTANT, conv);
        LocalTime expected = SAMPLE_INSTANT.atZone(ZONE_NEW_YORK).toLocalTime();
        assertEquals(expected, lt);
    }
}
