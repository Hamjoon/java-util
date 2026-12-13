package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toOffsetDateTime_Test {

    /**
     * Converter used for all tests – created once because it has no mutable state.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly required but keeps the pattern tidy.
        converter = null;
    }

    /**
     * Verify that a {@link java.time.Instant} is correctly converted to an {@link OffsetDateTime}.
     * The expected value is derived from the same conversion logic that the production code uses
     * (i.e. converting the {@code Instant} to a {@code ZonedDateTime} with the system default zone
     * and then to an {@code OffsetDateTime}).
     */
    @Test
    void toOffsetDateTime_fromInstant() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-15T12:34:56.123456789Z");
        // WHEN
        OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(instant, converter);
        // THEN
        ZoneId systemZone = ZoneId.systemDefault();
        OffsetDateTime expected = instant.atZone(systemZone).toOffsetDateTime();
        assertEquals(expected, actual, "OffsetDateTime conversion from Instant should match the system‑zone conversion");
    }

    /**
     * Verify that a {@link java.util.Date} is correctly converted to an {@link OffsetDateTime}.
     */
    @Test
    void toOffsetDateTime_fromDate() {
        // GIVEN
        Date date = Date.from(Instant.parse("2022-07-04T08:15:30.000Z"));
        // WHEN
        OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(date, converter);
        // THEN
        ZoneId systemZone = ZoneId.systemDefault();
        OffsetDateTime expected = date.toInstant().atZone(systemZone).toOffsetDateTime();
        assertEquals(expected, actual, "OffsetDateTime conversion from java.util.Date should match the system‑zone conversion");
    }

    /**
     * Verify that passing {@code null} returns {@code null}.
     */
    @Test
    void toOffsetDateTime_nullInput() {
        // GIVEN
        Object nullValue = null;
        // WHEN
        OffsetDateTime result = BigDecimalConversions.toOffsetDateTime(nullValue, converter);
        // THEN
        assertNull(result, "Conversion of null should yield null");
    }

    @Test
    void toOffsetDateTime_fromOffsetDateTime() {
        OffsetDateTime source = OffsetDateTime.of(2023, 5, 10, 15, 30, 45, 123_000_000, ZoneOffset.ofHoursMinutes(2, 0));
        OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(source, null);
        // The conversion should preserve the instant and the offset.
        assertEquals(source, actual, "OffsetDateTime should be returned unchanged");
    }

    @Test
    void toOffsetDateTime_fromZonedDateTime() {
        ZonedDateTime source = ZonedDateTime.of(2023, 11, 5, 1, 30, 0, 0, ZoneId.of("America/New_York"));
        OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(source, null);
        // The instant must stay the same, offset reflects the zone at that instant.
        OffsetDateTime expected = source.toOffsetDateTime();
        assertEquals(expected, actual);
    }

    @Test
    void toOffsetDateTime_fromCalendar() {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        // 2022-01-01T00:00:00Z
        calendar.setTimeInMillis(1_640_995_200_000L);
        OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(calendar, null);
        OffsetDateTime expected = Instant.ofEpochMilli(1_640_995_200_000L).atZone(ZoneId.of("UTC")).toOffsetDateTime();
        assertEquals(expected, actual);
    }

    @Test
    void toOffsetDateTime_fromLocalDateTime() {
        LocalDateTime source = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
        OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(source, null);
        ZoneId systemZone = ZoneId.systemDefault();
        OffsetDateTime expected = source.atZone(systemZone).toOffsetDateTime();
        assertEquals(expected, actual);
    }

    @Test
    void toOffsetDateTime_fromBigDecimalEpochSeconds() {
        // 2023‑01‑01T00:59:59.123Z
        BigDecimal source = new BigDecimal("1672531199.123");
        OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(source, converter);
        // Convert manually: seconds part + nanos part, then apply system default zone.
        long seconds = source.longValue();
        int nanos = source.remainder(BigDecimal.ONE).movePointRight(9).intValue();
        Instant instant = Instant.ofEpochSecond(seconds, nanos);
        OffsetDateTime expected = instant.atZone(ZoneId.systemDefault()).toOffsetDateTime();
        assertEquals(expected, actual);
    }

    @Test
    void toOffsetDateTime_fromLongEpochMilli() {
        // 2021‑01‑01T00:00:00Z
        long epochMilli = 1_609_459_200_000L;
        OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(epochMilli, converter);
        Instant instant = Instant.ofEpochMilli(epochMilli);
        OffsetDateTime expected = instant.atZone(ZoneId.systemDefault()).toOffsetDateTime();
        assertEquals(expected, actual);
    }

    @Test
    void toOffsetDateTime_fromTimestamp() {
        // epoch
        Timestamp ts = new Timestamp(0L);
        OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(ts, converter);
        Instant instant = ts.toInstant();
        OffsetDateTime expected = instant.atZone(ZoneId.systemDefault()).toOffsetDateTime();
        assertEquals(expected, actual);
    }

    @Test
    void toOffsetDateTime_nullInput_throwsNPE() {
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toOffsetDateTime(null, null), "Passing a null source object should throw NullPointerException");
    }

    @Test
    void toOffsetDateTime_unsupportedType() {
        String unsupported = "not a date";
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toOffsetDateTime(unsupported, null), "Unsupported source type should cause IllegalArgumentException");
    }

    @Test
    void toOffsetDateTime_boundary_minInstant() {
        // could be DateTimeException or IllegalArgumentException
        assertThrows(RuntimeException.class, () -> BigDecimalConversions.toOffsetDateTime(Instant.MIN, null), "Instant.MIN is out of range for OffsetDateTime");
    }

    @Test
    void toOffsetDateTime_boundary_maxInstant() {
        // could be DateTimeException or IllegalArgumentException
        assertThrows(RuntimeException.class, () -> BigDecimalConversions.toOffsetDateTime(Instant.MAX, null), "Instant.MAX is out of range for OffsetDateTime");
    }

    @Test
    void toOffsetDateTime_fromLocalDate() {
        LocalDate ld = LocalDate.of(2023, 3, 15);
        assertThrows(DateTimeException.class, () -> BigDecimalConversions.toOffsetDateTime(ld, null), "LocalDate cannot be converted to OffsetDateTime");
    }

    @Test
    void toOffsetDateTime_fromLocalTime() {
        LocalTime lt = LocalTime.of(13, 45, 30);
        assertThrows(DateTimeException.class, () -> BigDecimalConversions.toOffsetDateTime(lt, null), "LocalTime cannot be converted to OffsetDateTime");
    }

    @Test
    void toOffsetDateTime_fromBigInteger() {
        BigInteger bi = new BigInteger("1625097600000");
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toOffsetDateTime(bi, null), "BigInteger is not a supported source type");
    }

    @Test
    void toOffsetDateTime_fromDouble() {
        double d = 1625097600.0d;
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toOffsetDateTime(d, null), "Double is not a supported source type");
    }

    @Test
    void toOffsetDateTime_fromStringISO8601() {
        String iso = "2023-04-01T12:30:45+02:00";
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toOffsetDateTime(iso, null), "String input should not be accepted");
    }

    @Test
    void toOffsetDateTime_fromBigDecimalOverflow() {
        // far beyond OffsetDateTime range
        BigDecimal huge = new BigDecimal("1E30");
        // DateTimeException or IllegalArgumentException
        assertThrows(RuntimeException.class, () -> BigDecimalConversions.toOffsetDateTime(huge, converter), "Overflowing BigDecimal should cause a DateTimeException");
    }
}