package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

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
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link LocalDateTimeConversions}.  All static conversion
 * methods are exercised with a deterministic {@link Converter} that is
 * configured to use the UTC time‑zone.  The tests verify that the returned
 * values are exactly what the JDK time‑API would produce for the same
 * input, and that the auxiliary conversion helpers (e.g. {@code InstantConversions})
 * are exercised indirectly via the public API.
 */
public class LocalDateTimeConversionsTest {

    /** A {@link Converter} that always works with UTC. */
    private static final Converter UTC_CONVERTER = createUtcConverter();

    /** Helper that builds a {@link Converter} whose {@link ConverterOptions}
     *  are forced to UTC.  The library’s {@code ConverterOptions} class
     *  provides mutators for the zone and the legacy {@code TimeZone}. */
    private static Converter createUtcConverter() {
        ConverterOptions options = new ConverterOptions();
        // The real API of ConverterOptions includes these mutators – they are
        // part of the public library and therefore safe to use in tests.
        options.setZoneId(ZoneId.of("UTC"));
        options.setTimeZone(TimeZone.getTimeZone("UTC"));
        return new Converter(options);
    }

    /** A sample {@link LocalDateTime} used by most test cases. */
    private static final LocalDateTime SAMPLE_LDT = LocalDateTime.of(
            2023, Month.MARCH, 15, 12, 34, 56, 123_456_789);

    /** Expected epoch‑millis for {@link #SAMPLE_LDT} when interpreted as UTC. */
    private static final long EXPECTED_EPOCH_MILLIS = SAMPLE_LDT
            .atZone(ZoneOffset.UTC).toInstant().toEpochMilli();

    @Test
    public void testToZonedDateTime() {
        ZonedDateTime zdt = LocalDateTimeConversions.toZonedDateTime(SAMPLE_LDT, UTC_CONVERTER);
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
        assertEquals(SAMPLE_LDT, zdt.toLocalDateTime());
    }

    @Test
    public void testToOffsetDateTime() {
        OffsetDateTime odt = LocalDateTimeConversions.toOffsetDateTime(SAMPLE_LDT, UTC_CONVERTER);
        // UTC offset is zero seconds.
        assertEquals(ZoneOffset.UTC, odt.getOffset());
        assertEquals(SAMPLE_LDT, odt.toLocalDateTime());
    }

    @Test
    public void testToInstant() {
        Instant instant = LocalDateTimeConversions.toInstant(SAMPLE_LDT, UTC_CONVERTER);
        assertEquals(Instant.ofEpochMilli(EXPECTED_EPOCH_MILLIS), instant);
    }

    @Test
    public void testToLong() {
        long epochMilli = LocalDateTimeConversions.toLong(SAMPLE_LDT, UTC_CONVERTER);
        assertEquals(EXPECTED_EPOCH_MILLIS, epochMilli);
    }

    @Test
    public void testToDouble() {
        double d = LocalDateTimeConversions.toDouble(SAMPLE_LDT, UTC_CONVERTER);
        // The library’s InstantConversions converts the instant to a double
        // by returning the epoch‑millis as a double value.
        assertEquals((double) EXPECTED_EPOCH_MILLIS, d, 0.0);
    }

    @Test
    public void testToLocalDateTime() {
        LocalDateTime ldt = LocalDateTimeConversions.toLocalDateTime(SAMPLE_LDT, UTC_CONVERTER);
        assertEquals(SAMPLE_LDT, ldt);
    }

    @Test
    public void testToLocalDate() {
        LocalDate date = LocalDateTimeConversions.toLocalDate(SAMPLE_LDT, UTC_CONVERTER);
        assertEquals(SAMPLE_LDT.toLocalDate(), date);
    }

    @Test
    public void testToLocalTime() {
        LocalTime time = LocalDateTimeConversions.toLocalTime(SAMPLE_LDT, UTC_CONVERTER);
        assertEquals(SAMPLE_LDT.toLocalTime(), time);
    }

    @Test
    public void testToAtomicLong() {
        AtomicLong atomic = LocalDateTimeConversions.toAtomicLong(SAMPLE_LDT, UTC_CONVERTER);
        assertEquals(EXPECTED_EPOCH_MILLIS, atomic.get());
    }

    @Test
    public void testToTimestamp() {
        Timestamp ts = LocalDateTimeConversions.toTimestamp(SAMPLE_LDT, UTC_CONVERTER);
        Instant expected = SAMPLE_LDT.atZone(ZoneOffset.UTC).toInstant();
        assertEquals(Timestamp.from(expected), ts);
    }

    @Test
    public void testToCalendar() {
        Calendar cal = LocalDateTimeConversions.toCalendar(SAMPLE_LDT, UTC_CONVERTER);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(EXPECTED_EPOCH_MILLIS, cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDate() {
        java.sql.Date sqlDate = LocalDateTimeConversions.toSqlDate(SAMPLE_LDT, UTC_CONVERTER);
        assertEquals(EXPECTED_EPOCH_MILLIS, sqlDate.getTime());
    }

    @Test
    public void testToDate() {
        Date date = LocalDateTimeConversions.toDate(SAMPLE_LDT, UTC_CONVERTER);
        assertEquals(EXPECTED_EPOCH_MILLIS, date.getTime());
    }

    @Test
    public void testToBigInteger() {
        BigInteger bi = LocalDateTimeConversions.toBigInteger(SAMPLE_LDT, UTC_CONVERTER);
        assertEquals(BigInteger.valueOf(EXPECTED_EPOCH_MILLIS), bi);
    }

    @Test
    public void testToBigDecimal() {
        BigDecimal bd = LocalDateTimeConversions.toBigDecimal(SAMPLE_LDT, UTC_CONVERTER);
        assertEquals(BigDecimal.valueOf(EXPECTED_EPOCH_MILLIS), bd);
    }

    @Test
    public void testToString() {
        String s = LocalDateTimeConversions.toString(SAMPLE_LDT, UTC_CONVERTER);
        assertEquals(SAMPLE_LDT.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME), s);
    }

    @Test
    public void testToMap() {
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) LocalDateTimeConversions.toMap(SAMPLE_LDT, UTC_CONVERTER);
        assertThat(map.keySet(), containsInAnyOrder(MapConversions.DATE, MapConversions.TIME));
        assertEquals(SAMPLE_LDT.toLocalDate().toString(), map.get(MapConversions.DATE));
        assertEquals(SAMPLE_LDT.toLocalTime().toString(), map.get(MapConversions.TIME));
    }

    @Test
    public void testRoundTripThroughAllConversions() {
        // Verify that converting to a primitive type and back yields the same LDT.
        long epoch = LocalDateTimeConversions.toLong(SAMPLE_LDT, UTC_CONVERTER);
        Instant instant = Instant.ofEpochMilli(epoch);
        ZonedDateTime zdt = instant.atZone(ZoneId.of("UTC"));
        LocalDateTime roundTrip = zdt.toLocalDateTime();

        assertEquals(SAMPLE_LDT, roundTrip);
    }
}
