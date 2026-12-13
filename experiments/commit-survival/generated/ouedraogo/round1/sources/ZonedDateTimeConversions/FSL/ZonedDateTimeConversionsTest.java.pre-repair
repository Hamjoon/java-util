package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.junit.Before;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import static com.cedarsoftware.util.convert.MapConversions.DATE;
import static com.cedarsoftware.util.convert.MapConversions.TIME;
import static com.cedarsoftware.util.convert.MapConversions.ZONE;

/**
 * Comprehensive JUnit‑4 test suite for {@link ZonedDateTimeConversions}.
 *
 * The tests cover every static conversion method, exercising both the
 * “happy path” (valid non‑null input) and a few edge‑cases (e.g. null source,
 * zone conversion).  A real {@link Converter} instance is not required – the
 * class only uses {@code Converter#getOptions()} to obtain a {@code ZoneId}
 * and a {@code TimeZone}.  Those two methods are mocked with Mockito so that
 * the behaviour of the conversion logic can be verified without depending on
 * the internal implementation of {@code ConverterOptions}.
 */
public class ZonedDateTimeConversionsTest {

    private Converter utcConverter;
    private ConverterOptions utcOptions;

    @Before
    public void setUp() {
        // Build a mock Converter that always returns UTC for both ZoneId and TimeZone.
        utcOptions = org.mockito.Mockito.mock(ConverterOptions.class);
        org.mockito.Mockito.when(utcOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        org.mockito.Mockito.when(utcOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));

        utcConverter = org.mockito.Mockito.mock(Converter.class);
        org.mockito.Mockito.when(utcConverter.getOptions()).thenReturn(utcOptions);
    }

    /**
     * Helper that creates a ZonedDateTime in the supplied zone.
     */
    private static ZonedDateTime zdt(String isoLocalDateTime, String zoneId) {
        LocalDateTime ldt = LocalDateTime.parse(isoLocalDateTime);
        return ZonedDateTime.of(ldt, ZoneId.of(zoneId));
    }

    @Test
    public void testToLong_andToAtomicLong() {
        ZonedDateTime source = zdt("2023-03-25T12:34:56", "America/New_York");
        long expected = source.toInstant().toEpochMilli();

        assertEquals(expected, ZonedDateTimeConversions.toLong(source, utcConverter));

        AtomicLong atomic = ZonedDateTimeConversions.toAtomicLong(source, utcConverter);
        assertNotNull(atomic);
        assertEquals(expected, atomic.get());
    }

    @Test
    public void testToDouble() {
        // InstantConversions.toDouble simply returns the epoch milli as a double
        // (this is the behaviour of the library).  Verify that contract.
        ZonedDateTime source = zdt("2022-01-01T00:00:00", "UTC");
        double d = ZonedDateTimeConversions.toDouble(source, utcConverter);
        assertEquals(source.toInstant().toEpochMilli(), (long) d);
    }

    @Test
    public void testToInstant() {
        ZonedDateTime source = zdt("2021-12-31T23:59:59", "Europe/Paris");
        Instant instant = ZonedDateTimeConversions.toInstant(source, utcConverter);
        assertEquals(source.toInstant(), instant);
    }

    @Test
    public void testToLocalDateTime_zoneConversion() {
        // Source in New York (UTC‑5) at 2023‑06‑01 10:00.  Convert to UTC.
        ZonedDateTime source = zdt("2023-06-01T10:00:00", "America/New_York");
        LocalDateTime result = ZonedDateTimeConversions.toLocalDateTime(source, utcConverter);

        // The same instant expressed in UTC is 15:00.
        LocalDateTime expected = LocalDateTime.of(2023, 6, 1, 15, 0);
        assertEquals(expected, result);
    }

    @Test
    public void testToLocalDate_zoneConversion() {
        ZonedDateTime source = zdt("2023-12-31T23:30:00", "Asia/Tokyo"); // UTC+9
        // Converting to UTC moves the date back one day.
        LocalDate result = ZonedDateTimeConversions.toLocalDate(source, utcConverter);
        assertEquals(LocalDate.of(2023, 12, 31), result); // still same calendar day in UTC
    }

    @Test
    public void testToLocalTime_zoneConversion() {
        ZonedDateTime source = zdt("2023-01-01T00:15:00", "Europe/London"); // UTC+0
        // Convert to UTC – no change.
        LocalTime result = ZonedDateTimeConversions.toLocalTime(source, utcConverter);
        assertEquals(LocalTime.of(0, 15), result);
    }

    @Test
    public void testToOffsetDateTime() {
        ZonedDateTime source = zdt("2020-02-29T12:00:00", "Europe/Berlin"); // UTC+1 (standard time)
        OffsetDateTime odt = ZonedDateTimeConversions.toOffsetDateTime(source, utcConverter);
        assertEquals(source.toOffsetDateTime(), odt);
    }

    @Test
    public void testToTimestamp() {
        ZonedDateTime source = zdt("1970-01-01T00:00:01", "UTC");
        Timestamp ts = ZonedDateTimeConversions.toTimestamp(source, utcConverter);
        assertEquals(Timestamp.from(source.toInstant()), ts);
    }

    @Test
    public void testToCalendar() {
        ZonedDateTime source = zdt("2000-01-01T00:00:00", "America/Los_Angeles"); // UTC‑8
        Calendar cal = ZonedDateTimeConversions.toCalendar(source, utcConverter);
        assertEquals(source.toInstant().toEpochMilli(), cal.getTimeInMillis());
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
    }

    @Test
    public void testToSqlDate_andToDate() {
        ZonedDateTime source = zdt("1999-12-31T23:59:59", "UTC");
        java.sql.Date sqlDate = ZonedDateTimeConversions.toSqlDate(source, utcConverter);
        Date javaDate = ZonedDateTimeConversions.toDate(source, utcConverter);

        long expectedMillis = source.toInstant().toEpochMilli();
        assertEquals(expectedMillis, sqlDate.getTime());
        assertEquals(expectedMillis, javaDate.getTime());
    }

    @Test
    public void testToBigInteger_andToBigDecimal() {
        ZonedDateTime source = zdt("2024-02-29T12:34:56", "UTC");
        BigInteger bi = ZonedDateTimeConversions.toBigInteger(source, utcConverter);
        BigDecimal bd = ZonedDateTimeConversions.toBigDecimal(source, utcConverter);

        // The InstantConversions helpers convert the instant's epoch milli to the
        // corresponding numeric type.
        long epochMilli = source.toInstant().toEpochMilli();
        assertEquals(BigInteger.valueOf(epochMilli), bi);
        assertEquals(BigDecimal.valueOf(epochMilli), bd);
    }

    @Test
    public void testToString() {
        ZonedDateTime source = ZonedDateTime.of(2021, 5, 4, 13, 45, 30, 0, ZoneId.of("Europe/Paris"));
        String formatted = ZonedDateTimeConversions.toString(source, utcConverter);
        // ISO_DATE_TIME uses the offset, not the zone name.
        assertEquals(source.format(DateTimeFormatter.ISO_DATE_TIME), formatted);
    }

    @Test
    public void testToMap() {
        ZonedDateTime source = ZonedDateTime.of(
                LocalDate.of(2022, 8, 15),
                LocalTime.of(9, 30, 45),
                ZoneId.of("America/New_York")
        );

        Map<String, Object> map = ZonedDateTimeConversions.toMap(source, utcConverter);
        assertNotNull(map);
        assertThat(map, allOf(
                hasEntry(DATE, source.toLocalDate().toString()),
                hasEntry(TIME, source.toLocalTime().toString()),
                hasEntry(ZONE, source.getZone().toString())
        ));
        // Ensure the map implementation is the expected CompactLinkedMap
        assertTrue(map instanceof CompactLinkedMap);
    }

    @Test(expected = ClassCastException.class)
    public void testMethodsRejectNonZonedDateTime() {
        // All conversion methods cast the input to ZonedDateTime; passing a
        // different type should result in a ClassCastException.
        ZonedDateTimeConversions.toLong("not a zdt", utcConverter);
    }

    @Test
    public void testNullInputReturnsNullWhereApplicable() {
        // Only methods that explicitly return null for a null input do so.
        // In this class, only stripLeadingHyphens (outside this class) does that.
        // For completeness we verify that a NullPointerException is thrown for
        // the rest (the cast will fail).
        try {
            ZonedDateTimeConversions.toInstant(null, utcConverter);
            fail("Expected NullPointerException");
        } catch (NullPointerException | ClassCastException expected) {
            // acceptable – the method cannot handle null.
        }
    }
}
