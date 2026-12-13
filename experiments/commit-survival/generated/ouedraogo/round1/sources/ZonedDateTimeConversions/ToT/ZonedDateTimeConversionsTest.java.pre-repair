package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.ExpectedException;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.sql.Date as SqlDate;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ZonedDateTimeConversionsTest {

    private ZonedDateTime utcZdt;
    private ZonedDateTime nyZdt;
    private Converter utcConverter;
    private Converter nyConverter;
    private ConverterOptions utcOptions;
    private ConverterOptions nyOptions;

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Before
    public void setUp() {
        // Fixed instant for reproducibility: 2022-03-15T12:34:56.789Z
        Instant instant = Instant.parse("2022-03-15T12:34:56.789Z");
        utcZdt = ZonedDateTime.ofInstant(instant, ZoneId.of("UTC"));
        nyZdt  = ZonedDateTime.ofInstant(instant, ZoneId.of("America/New_York"));

        // Mock options to return specific ZoneId / TimeZone
        utcOptions = mock(ConverterOptions.class);
        when(utcOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        when(utcOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));

        nyOptions = mock(ConverterOptions.class);
        when(nyOptions.getZoneId()).thenReturn(ZoneId.of("America/New_York"));
        when(nyOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("America/New_York"));

        // Mock converters to return the above options
        utcConverter = mock(Converter.class);
        when(utcConverter.getOptions()).thenReturn(utcOptions);

        nyConverter = mock(Converter.class);
        when(nyConverter.getOptions()).thenReturn(nyOptions);
    }

    // -------------------------------------------------------------------------
    // toLong
    // -------------------------------------------------------------------------
    @Test
    public void testToLongTypical() {
        long expected = utcZdt.toInstant().toEpochMilli();
        long actual = ZonedDateTimeConversions.toLong(utcZdt, utcConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLongNull() {
        thrown.expect(NullPointerException.class);
        ZonedDateTimeConversions.toLong(null, utcConverter);
    }

    @Test
    public void testToLongWrongType() {
        thrown.expect(ClassCastException.class);
        ZonedDateTimeConversions.toLong("not a ZonedDateTime", utcConverter);
    }

    // -------------------------------------------------------------------------
    // toDouble
    // -------------------------------------------------------------------------
    @Test
    public void testToDoubleTypical() {
        double result = ZonedDateTimeConversions.toDouble(utcZdt, utcConverter);
        // The implementation delegates to InstantConversions.toDouble which (by contract of this library)
        // returns a double representation of the epoch milli.  Verify that casting back to long yields the same.
        long asLong = (long) result;
        assertEquals(ZonedDateTimeConversions.toLong(utcZdt, utcConverter), asLong);
    }

    // -------------------------------------------------------------------------
    // toInstant
    // -------------------------------------------------------------------------
    @Test
    public void testToInstantMatchesZdtInstant() {
        Instant expected = utcZdt.toInstant();
        Instant actual = ZonedDateTimeConversions.toInstant(utcZdt, utcConverter);
        assertEquals(expected, actual);
    }

    // -------------------------------------------------------------------------
    // toLocalDateTime (zone conversion)
    // -------------------------------------------------------------------------
    @Test
    public void testToLocalDateTimeZoneAdjustment() {
        // utcZdt is 12:34:56 UTC, New York is UTC-4 (EDT) on the date => 08:34:56
        LocalDateTime expected = utcZdt.withZoneSameInstant(ZoneId.of("America/New_York")).toLocalDateTime();
        LocalDateTime actual = ZonedDateTimeConversions.toLocalDateTime(utcZdt, nyConverter);
        assertEquals(expected, actual);
    }

    // -------------------------------------------------------------------------
    // toLocalDate
    // -------------------------------------------------------------------------
    @Test
    public void testToLocalDateZoneAdjustment() {
        LocalDate expected = utcZdt.withZoneSameInstant(ZoneId.of("America/New_York")).toLocalDate();
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(utcZdt, nyConverter);
        assertEquals(expected, actual);
    }

    // -------------------------------------------------------------------------
    // toLocalTime
    // -------------------------------------------------------------------------
    @Test
    public void testToLocalTimeZoneAdjustment() {
        LocalTime expected = utcZdt.withZoneSameInstant(ZoneId.of("America/New_York")).toLocalTime();
        LocalTime actual = ZonedDateTimeConversions.toLocalTime(utcZdt, nyConverter);
        assertEquals(expected, actual);
    }

    // -------------------------------------------------------------------------
    // toOffsetDateTime
    // -------------------------------------------------------------------------
    @Test
    public void testToOffsetDateTimeMatches() {
        OffsetDateTime expected = utcZdt.toOffsetDateTime();
        OffsetDateTime actual = ZonedDateTimeConversions.toOffsetDateTime(utcZdt, utcConverter);
        assertEquals(expected, actual);
    }

    // -------------------------------------------------------------------------
    // toAtomicLong
    // -------------------------------------------------------------------------
    @Test
    public void testToAtomicLongValue() {
        AtomicLong atomic = ZonedDateTimeConversions.toAtomicLong(utcZdt, utcConverter);
        assertEquals(ZonedDateTimeConversions.toLong(utcZdt, utcConverter), atomic.get());
    }

    // -------------------------------------------------------------------------
    // toTimestamp
    // -------------------------------------------------------------------------
    @Test
    public void testToTimestampMatchesInstant() {
        Timestamp expected = Timestamp.from(utcZdt.toInstant());
        Timestamp actual = ZonedDateTimeConversions.toTimestamp(utcZdt, utcConverter);
        assertEquals(expected, actual);
    }

    // -------------------------------------------------------------------------
    // toCalendar
    // -------------------------------------------------------------------------
    @Test
    public void testToCalendarTimeZoneAndTime() {
        Calendar cal = ZonedDateTimeConversions.toCalendar(utcZdt, utcConverter);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(utcZdt.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToCalendarWithDifferentZone() {
        Calendar cal = ZonedDateTimeConversions.toCalendar(nyZdt, nyConverter);
        assertEquals(TimeZone.getTimeZone("America/New_York"), cal.getTimeZone());
        assertEquals(nyZdt.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    // -------------------------------------------------------------------------
    // toSqlDate
    // -------------------------------------------------------------------------
    @Test
    public void testToSqlDateValue() {
        SqlDate expected = new SqlDate(ZonedDateTimeConversions.toLong(utcZdt, utcConverter));
        SqlDate actual = ZonedDateTimeConversions.toSqlDate(utcZdt, utcConverter);
        assertEquals(expected.getTime(), actual.getTime());
    }

    // -------------------------------------------------------------------------
    // toDate
    // -------------------------------------------------------------------------
    @Test
    public void testToDateValue() {
        Date expected = new Date(ZonedDateTimeConversions.toLong(utcZdt, utcConverter));
        Date actual = ZonedDateTimeConversions.toDate(utcZdt, utcConverter);
        assertEquals(expected.getTime(), actual.getTime());
    }

    // -------------------------------------------------------------------------
    // toBigInteger
    // -------------------------------------------------------------------------
    @Test
    public void testToBigIntegerMatchesEpochMilli() {
        BigInteger expected = BigInteger.valueOf(ZonedDateTimeConversions.toLong(utcZdt, utcConverter));
        BigInteger actual = ZonedDateTimeConversions.toBigInteger(utcZdt, utcConverter);
        assertEquals(expected, actual);
    }

    // -------------------------------------------------------------------------
    // toBigDecimal
    // -------------------------------------------------------------------------
    @Test
    public void testToBigDecimalMatchesEpochMilli() {
        BigDecimal expected = BigDecimal.valueOf(ZonedDateTimeConversions.toLong(utcZdt, utcConverter));
        BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(utcZdt, utcConverter);
        assertEquals(0, expected.compareTo(actual));
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------
    @Test
    public void testToStringIsoFormat() {
        String expected = utcZdt.format(DateTimeFormatter.ISO_DATE_TIME);
        String actual = ZonedDateTimeConversions.toString(utcZdt, utcConverter);
        assertEquals(expected, actual);
    }

    // -------------------------------------------------------------------------
    // toMap
    // -------------------------------------------------------------------------
    @Test
    public void testToMapContainsAllKeys() {
        Map<String, Object> map = ZonedDateTimeConversions.toMap(utcZdt, utcConverter);
        assertThat(map, allOf(
                hasEntry(MapConversions.DATE, utcZdt.toLocalDate().toString()),
                hasEntry(MapConversions.TIME, utcZdt.toLocalTime().toString()),
                hasEntry(MapConversions.ZONE, utcZdt.getZone().toString())
        ));
        // Verify map implementation type
        assertTrue(map instanceof CompactLinkedMap);
    }

    // -------------------------------------------------------------------------
    // Edge cases for null and wrong type across several methods
    // -------------------------------------------------------------------------
    @Test
    public void testMethodsThrowOnNullInput() {
        String[] methodNames = {
                "toLong", "toDouble", "toInstant", "toLocalDateTime",
                "toLocalDate", "toLocalTime", "toOffsetDateTime",
                "toAtomicLong", "toTimestamp", "toCalendar",
                "toSqlDate", "toDate", "toBigInteger", "toBigDecimal",
                "toString", "toMap"
        };
        for (String name : methodNames) {
            try {
                ZonedDateTimeConversions.class.getDeclaredMethod(name, Object.class, Converter.class)
                        .invoke(null, null, utcConverter);
                fail("Expected NullPointerException for method " + name);
            } catch (Exception e) {
                // unwrap reflection wrapper
                Throwable cause = e.getCause();
                assertTrue("Expected NPE for " + name, cause instanceof NullPointerException);
            }
        }
    }

    @Test
    public void testMethodsThrowOnWrongType() {
        Object wrong = "I am not a ZonedDateTime";
        String[] methodNames = {
                "toLong", "toDouble", "toInstant", "toLocalDateTime",
                "toLocalDate", "toLocalTime", "toOffsetDateTime",
                "toAtomicLong", "toTimestamp", "toCalendar",
                "toSqlDate", "toDate", "toBigInteger", "toBigDecimal",
                "toString", "toMap"
        };
        for (String name : methodNames) {
            try {
                ZonedDateTimeConversions.class.getDeclaredMethod(name, Object.class, Converter.class)
                        .invoke(null, wrong, utcConverter);
                fail("Expected ClassCastException for method " + name);
            } catch (Exception e) {
                Throwable cause = e.getCause();
                assertTrue("Expected ClassCastException for " + name, cause instanceof ClassCastException);
            }
        }
    }
}
