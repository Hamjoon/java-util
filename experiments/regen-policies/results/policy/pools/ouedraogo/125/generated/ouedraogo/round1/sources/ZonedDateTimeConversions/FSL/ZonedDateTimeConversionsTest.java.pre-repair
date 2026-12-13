package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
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

public class ZonedDateTimeConversionsTest {

    /** Helper creates a Converter that returns the supplied ZoneId/TimeZone via its options. */
    private static Converter createConverter(ZoneId zoneId, TimeZone timeZone) {
        // The real library provides a mutable ConverterOptions; we assume it has the following setters.
        ConverterOptions options = new ConverterOptions();
        options.setZoneId(zoneId);
        options.setTimeZone(timeZone);
        return new Converter(options);
    }

    @Test
    public void testToLongAndToInstantConsistency() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_600_000_000_000L), ZoneOffset.UTC);
        Converter converter = createConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));

        long epochMilli = ZonedDateTimeConversions.toLong(zdt, converter);
        assertEquals(1_600_000_000_000L, epochMilli);

        Instant instant = ZonedDateTimeConversions.toInstant(zdt, converter);
        assertEquals(Instant.ofEpochMilli(1_600_000_000_000L), instant);
        assertEquals(epochMilli, instant.toEpochMilli());
    }

    @Test
    public void testToDouble() {
        // The exact implementation of InstantConversions.toDouble is not visible.
        // We verify that the returned double is numerically equal to the epoch‑millis value.
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_234_567_890L), ZoneId.of("UTC"));
        Converter converter = createConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        double d = ZonedDateTimeConversions.toDouble(zdt, converter);
        assertEquals(1_234_567_890L, (long) d);
    }

    @Test
    public void testToLocalDateTime_WithZoneConversion() {
        // Source instant is 2022‑03‑15T12:00Z (UTC)
        ZonedDateTime source = ZonedDateTime.of(LocalDateTime.of(2022, 3, 15, 12, 0), ZoneOffset.UTC);
        // Target zone: America/New_York (UTC‑04 at that date)
        Converter converter = createConverter(ZoneId.of("America/New_York"), TimeZone.getTimeZone("America/New_York"));

        LocalDateTime result = ZonedDateTimeConversions.toLocalDateTime(source, converter);
        // 12:00 UTC => 08:00 in New York
        LocalDateTime expected = LocalDateTime.of(2022, 3, 15, 8, 0);
        assertEquals(expected, result);
    }

    @Test
    public void testToLocalDate() {
        ZonedDateTime source = ZonedDateTime.of(LocalDate.of(2021, 12, 31), LocalTime.of(23, 0), ZoneId.of("UTC"));
        // Convert to Asia/Tokyo (UTC+09) – date should become 2022‑01‑01
        Converter converter = createConverter(ZoneId.of("Asia/Tokyo"), TimeZone.getTimeZone("Asia/Tokyo"));

        LocalDate result = ZonedDateTimeConversions.toLocalDate(source, converter);
        assertEquals(LocalDate.of(2022, 1, 1), result);
    }

    @Test
    public void testToLocalTime() {
        ZonedDateTime source = ZonedDateTime.of(LocalDate.of(2021, 12, 31), LocalTime.of(22, 30), ZoneId.of("UTC"));
        // Convert to Europe/Paris (UTC+01) – time should become 23:30
        Converter converter = createConverter(ZoneId.of("Europe/Paris"), TimeZone.getTimeZone("Europe/Paris"));

        LocalTime result = ZonedDateTimeConversions.toLocalTime(source, converter);
        assertEquals(LocalTime.of(23, 30), result);
    }

    @Test
    public void testToOffsetDateTime() {
        ZonedDateTime source = ZonedDateTime.of(2020, 5, 20, 15, 45, 0, 0, ZoneId.of("Europe/Berlin"));
        Converter converter = createConverter(ZoneId.of("Europe/Berlin"), TimeZone.getTimeZone("Europe/Berlin"));

        OffsetDateTime odt = ZonedDateTimeConversions.toOffsetDateTime(source, converter);
        assertEquals(source.toOffsetDateTime(), odt);
    }

    @Test
    public void testToAtomicLong() {
        ZonedDateTime source = ZonedDateTime.ofInstant(Instant.ofEpochMilli(9_876_543_210L), ZoneId.of("UTC"));
        Converter converter = createConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        AtomicLong atomic = ZonedDateTimeConversions.toAtomicLong(source, converter);
        assertEquals(9_876_543_210L, atomic.get());
    }

    @Test
    public void testToTimestamp() {
        ZonedDateTime source = ZonedDateTime.ofInstant(Instant.ofEpochMilli(123_456_789L), ZoneId.of("UTC"));
        Converter converter = createConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        Timestamp ts = ZonedDateTimeConversions.toTimestamp(source, converter);
        assertEquals(123_456_789L, ts.getTime());
    }

    @Test
    public void testToCalendar() {
        ZonedDateTime source = ZonedDateTime.ofInstant(Instant.ofEpochMilli(555_000L), ZoneId.of("UTC"));
        TimeZone tz = TimeZone.getTimeZone("America/Los_Angeles");
        Converter converter = createConverter(ZoneId.of("America/Los_Angeles"), tz);

        Calendar cal = ZonedDateTimeConversions.toCalendar(source, converter);
        assertEquals(tz, cal.getTimeZone());
        assertEquals(555_000L, cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDateAndToDate() {
        ZonedDateTime source = ZonedDateTime.ofInstant(Instant.ofEpochMilli(2_000_000L), ZoneId.of("UTC"));
        Converter converter = createConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        java.sql.Date sqlDate = ZonedDateTimeConversions.toSqlDate(source, converter);
        assertEquals(2_000_000L, sqlDate.getTime());

        Date utilDate = ZonedDateTimeConversions.toDate(source, converter);
        assertEquals(2_000_000L, utilDate.getTime());
    }

    @Test
    public void testToBigIntegerAndBigDecimal() {
        ZonedDateTime source = ZonedDateTime.ofInstant(Instant.ofEpochMilli(7_777_777L), ZoneId.of("UTC"));
        Converter converter = createConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        BigInteger bi = ZonedDateTimeConversions.toBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(7_777_777L), bi);

        BigDecimal bd = ZonedDateTimeConversions.toBigDecimal(source, converter);
        assertEquals(BigDecimal.valueOf(7_777_777L), bd);
    }

    @Test
    public void testToString() {
        ZonedDateTime source = ZonedDateTime.of(2023, 8, 15, 10, 20, 30, 0, ZoneId.of("Europe/Paris"));
        Converter converter = createConverter(ZoneId.of("Europe/Paris"), TimeZone.getTimeZone("Europe/Paris"));

        String formatted = ZonedDateTimeConversions.toString(source, converter);
        assertEquals(source.format(DateTimeFormatter.ISO_DATE_TIME), formatted);
    }

    @Test
    public void testToMap() {
        ZonedDateTime source = ZonedDateTime.of(2022, 11, 5, 14, 45, 0, 0, ZoneId.of("Asia/Kolkata"));
        Converter converter = createConverter(ZoneId.of("Asia/Kolkata"), TimeZone.getTimeZone("Asia/Kolkata"));

        Map<String, Object> map = ZonedDateTimeConversions.toMap(source, converter);

        assertEquals(3, map.size());
        assertEquals(source.toLocalDate().toString(), map.get(MapConversions.DATE));
        assertEquals(source.toLocalTime().toString(), map.get(MapConversions.TIME));
        assertEquals(source.getZone().toString(), map.get(MapConversions.ZONE));
    }

    @Test(expected = ClassCastException.class)
    public void testInvalidInputThrowsClassCastException() {
        // All conversion methods cast the input to ZonedDateTime; passing a String should fail.
        Converter converter = createConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));
        ZonedDateTimeConversions.toLong("not a ZonedDateTime", converter);
    }
}
