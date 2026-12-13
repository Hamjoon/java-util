package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.junit.Before;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TimestampConversionsTest {

    private Converter mockConverter;
    private ConverterOptions mockOptions;
    private ZoneId utcZone;
    private TimeZone utcTimeZone;

    @Before
    public void setUp() {
        utcZone = ZoneId.of("UTC");
        utcTimeZone = TimeZone.getTimeZone("UTC");

        mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(utcZone);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(utcTimeZone);

        mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    /**
     * Helper to create a Timestamp for a given instant.
     */
    private Timestamp timestampOf(Instant instant) {
        // Timestamp stores nanoseconds separately, we need to set them correctly.
        Timestamp ts = new Timestamp(instant.toEpochMilli());
        ts.setNanos(instant.getNano());
        return ts;
    }

    // ----------------------------------------------------------------------
    //  PUBLIC METHOD LIST
    // ----------------------------------------------------------------------
    // static double               toDouble(Object from, Converter converter)
    // static BigDecimal           toBigDecimal(Object from, Converter converter)
    // static BigInteger           toBigInteger(Object from, Converter converter)
    // static LocalDateTime        toLocalDateTime(Object from, Converter converter)
    // static Duration             toDuration(Object from, Converter converter)
    // static OffsetDateTime       toOffsetDateTime(Object from, Converter converter)
    // static Calendar             toCalendar(Object from, Converter converter)
    // static Map<String,Object>   toMap(Object from, Converter converter)

    // ----------------------------------------------------------------------
    //  BASIC FUNCTIONALITY TESTS
    // ----------------------------------------------------------------------
    @Test
    public void testToDuration_Basic() {
        Instant instant = Instant.parse("2023-01-01T12:34:56.123456789Z");
        Timestamp ts = timestampOf(instant);

        Duration expected = Duration.between(Instant.EPOCH, instant);
        Duration actual = TimestampConversions.toDuration(ts, mockConverter);

        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDateTime_Basic() {
        Instant instant = Instant.parse("2022-12-31T23:59:59.999999999Z");
        Timestamp ts = timestampOf(instant);

        LocalDateTime expected = instant.atZone(utcZone).toLocalDateTime();
        LocalDateTime actual = TimestampConversions.toLocalDateTime(ts, mockConverter);

        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime_Basic() {
        Instant instant = Instant.parse("2021-06-15T08:30:15.500000000Z");
        Timestamp ts = timestampOf(instant);

        OffsetDateTime expected = instant.atZone(utcZone).toOffsetDateTime();
        OffsetDateTime actual = TimestampConversions.toOffsetDateTime(ts, mockConverter);

        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar_Basic() {
        Instant instant = Instant.parse("2020-05-20T10:20:30.250000000Z");
        Timestamp ts = timestampOf(instant);

        Calendar cal = TimestampConversions.toCalendar(ts, mockConverter);
        assertEquals(ts.getTime(), cal.getTimeInMillis());
        assertEquals(utcTimeZone, cal.getTimeZone());
    }

    @Test
    public void testToMap_Basic() {
        Instant instant = Instant.parse("2019-03-01T00:00:00.123456789Z");
        Timestamp ts = timestampOf(instant);

        Map<String, Object> map = TimestampConversions.toMap(ts, mockConverter);
        assertNotNull(map);
        assertEquals(5, map.size());

        // Derive expected values using the same conversion logic as the method.
        OffsetDateTime odt = TimestampConversions.toOffsetDateTime(ts, mockConverter);

        // Since we don't have the exact constant names from MapConversions, we verify by content.
        assertThat(map.values(), hasItems(
                (Object) odt.toLocalDate().toString(),
                (Object) odt.toLocalTime().toString(),
                (Object) utcZone.toString(),
                (Object) ts.getTime(),
                (Object) odt.getNano()
        ));

        // Verify that each key maps to the expected value.
        assertEquals(odt.toLocalDate().toString(), map.get("date"));
        assertEquals(odt.toLocalTime().toString(), map.get("time"));
        assertEquals(utcZone.toString(), map.get("zone"));
        assertEquals(ts.getTime(), map.get("epochMillis"));
        assertEquals(odt.getNano(), map.get("nanos"));
    }

    @Test
    public void testToDouble_Basic() {
        Instant instant = Instant.parse("2024-02-29T15:45:30.987654321Z");
        Timestamp ts = timestampOf(instant);

        double actual = TimestampConversions.toDouble(ts, mockConverter);
        Duration d = Duration.between(Instant.EPOCH, instant);
        double expected = d.getSeconds() + d.getNano() / 1_000_000_000d;

        // Allow a small delta due to possible rounding differences.
        assertEquals(expected, actual, 1e-12);
    }

    @Test
    public void testToBigDecimal_Basic() {
        Instant instant = Instant.parse("2025-12-31T23:59:59.999999999Z");
        Timestamp ts = timestampOf(instant);

        BigDecimal bd = TimestampConversions.toBigDecimal(ts, mockConverter);
        assertNotNull(bd);
        // The exact string representation depends on InstantConversions implementation,
        // but we can at least verify that it encodes the same epoch second and nanos.
        BigDecimal expected = new BigDecimal(instant.getEpochSecond())
                .add(new BigDecimal(instant.getNano()).divide(new BigDecimal(1_000_000_000)));
        assertEquals(0, bd.compareTo(expected));
    }

    @Test
    public void testToBigInteger_Basic() {
        Instant instant = Instant.parse("1970-01-01T00:00:01.000000001Z");
        Timestamp ts = timestampOf(instant);

        BigInteger bi = TimestampConversions.toBigInteger(ts, mockConverter);
        assertNotNull(bi);
        // Duration in nanoseconds should be 1_000_000_001
        BigInteger expected = BigInteger.valueOf(1_000_000_001L);
        assertEquals(expected, bi);
    }

    // ----------------------------------------------------------------------
    //  EDGE CASES & EXCEPTION TESTS
    // ----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToDuration_NullInput() {
        TimestampConversions.toDuration(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToDuration_NullConverter() {
        Timestamp ts = timestampOf(Instant.now());
        TimestampConversions.toDuration(ts, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToDuration_InvalidObject() {
        TimestampConversions.toDuration("not a timestamp", mockConverter);
    }

    @Test
    public void testToDuration_EpochZero() {
        Timestamp ts = new Timestamp(0L);
        ts.setNanos(0);
        Duration d = TimestampConversions.toDuration(ts, mockConverter);
        assertEquals(Duration.ZERO, d);
    }

    @Test
    public void testToLocalDateTime_DifferentZone() {
        ZoneId newYork = ZoneId.of("America/New_York");
        Mockito.when(mockOptions.getZoneId()).thenReturn(newYork);

        Instant instant = Instant.parse("2022-03-13T07:30:00Z"); // DST change day
        Timestamp ts = timestampOf(instant);

        LocalDateTime expected = instant.atZone(newYork).toLocalDateTime();
        LocalDateTime actual = TimestampConversions.toLocalDateTime(ts, mockConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar_NullInput() {
        try {
            TimestampConversions.toCalendar(null, mockConverter);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
        }
    }

    @Test
    public void testToMap_NullInput() {
        try {
            TimestampConversions.toMap(null, mockConverter);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
        }
    }

    @Test
    public void testToMap_InvalidObject() {
        try {
            TimestampConversions.toMap(new Object(), mockConverter);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) {
        }
    }

    @Test
    public void testToDouble_LargeFutureTimestamp() {
        // Year 3000-01-01T00:00:00Z
        Instant instant = Instant.parse("3000-01-01T00:00:00Z");
        Timestamp ts = timestampOf(instant);

        double result = TimestampConversions.toDouble(ts, mockConverter);
        // Expected is seconds since epoch (approx 1.0e10) as double.
        double expected = instant.getEpochSecond();
        assertEquals(expected, result, 1e-3);
    }
}
