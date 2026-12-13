package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class OffsetDateTimeConversionsTest {

    /** Helper to create a Converter with default options (system time‑zone). */
    private static Converter defaultConverter() {
        // Assuming ConverterOptions has a no‑arg constructor that uses the system defaults.
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    /** Helper to create an OffsetDateTime with the given offset and instant. */
    private static OffsetDateTime odt(Instant instant, ZoneOffset offset) {
        return OffsetDateTime.ofInstant(instant, offset);
    }

    /* -------------------------------------------------------------
     *  Basic functionality tests for each conversion method
     * ------------------------------------------------------------- */

    @Test
    public void testToInstant() {
        OffsetDateTime now = OffsetDateTime.now();
        Instant expected = now.toInstant();

        Instant actual = OffsetDateTimeConversions.toInstant(now, defaultConverter());

        assertEquals(expected, actual);
    }

    @Test
    public void testToLong() {
        OffsetDateTime now = OffsetDateTime.now();
        long expected = now.toInstant().toEpochMilli();

        long actual = OffsetDateTimeConversions.toLong(now, defaultConverter());

        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDateTime() {
        OffsetDateTime odt = OffsetDateTime.now();
        LocalDateTime expected = odt.atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();

        LocalDateTime actual = OffsetDateTimeConversions.toLocalDateTime(odt, defaultConverter());

        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDate() {
        OffsetDateTime odt = OffsetDateTime.now();
        LocalDate expected = odt.atZoneSameInstant(ZoneId.systemDefault()).toLocalDate();

        LocalDate actual = OffsetDateTimeConversions.toLocalDate(odt, defaultConverter());

        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalTime() {
        OffsetDateTime odt = OffsetDateTime.now();
        LocalTime expected = odt.atZoneSameInstant(ZoneId.systemDefault()).toLocalTime();

        LocalTime actual = OffsetDateTimeConversions.toLocalTime(odt, defaultConverter());

        assertEquals(expected, actual);
    }

    @Test
    public void testToAtomicLong() {
        OffsetDateTime odt = OffsetDateTime.now();
        long millis = odt.toInstant().toEpochMilli();

        AtomicLong actual = OffsetDateTimeConversions.toAtomicLong(odt, defaultConverter());

        assertEquals(millis, actual.get());
    }

    @Test
    public void testToTimestamp() {
        OffsetDateTime odt = OffsetDateTime.now();
        Timestamp expected = Timestamp.from(odt.toInstant());

        Timestamp actual = OffsetDateTimeConversions.toTimestamp(odt, defaultConverter());

        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar() {
        OffsetDateTime odt = OffsetDateTime.now();
        long millis = odt.toInstant().toEpochMilli();

        Calendar cal = OffsetDateTimeConversions.toCalendar(odt, defaultConverter());

        assertEquals(millis, cal.getTimeInMillis());
        // Time zone should be the one from ConverterOptions (system default here)
        assertEquals(ZoneId.systemDefault(), cal.getTimeZone().toZoneId());
    }

    @Test
    public void testToSqlDate() {
        OffsetDateTime odt = OffsetDateTime.now();
        long millis = odt.toInstant().toEpochMilli();

        java.sql.Date actual = OffsetDateTimeConversions.toSqlDate(odt, defaultConverter());

        assertEquals(millis, actual.getTime());
    }

    @Test
    public void testToZonedDateTime() {
        OffsetDateTime odt = OffsetDateTime.now();
        ZonedDateTime expected = odt.toInstant().atZone(ZoneId.systemDefault());

        ZonedDateTime actual = OffsetDateTimeConversions.toZonedDateTime(odt, defaultConverter());

        assertEquals(expected, actual);
    }

    @Test
    public void testToDate() {
        OffsetDateTime odt = OffsetDateTime.now();
        long millis = odt.toInstant().toEpochMilli();

        Date actual = OffsetDateTimeConversions.toDate(odt, defaultConverter());

        assertEquals(millis, actual.getTime());
    }

    @Test
    public void testToBigInteger() {
        OffsetDateTime odt = OffsetDateTime.now();
        Instant instant = odt.toInstant();
        BigInteger expected = InstantConversions.toBigInteger(instant, defaultConverter());

        BigInteger actual = OffsetDateTimeConversions.toBigInteger(odt, defaultConverter());

        assertEquals(expected, actual);
    }

    @Test
    public void testToBigDecimal() {
        OffsetDateTime odt = OffsetDateTime.now();
        Instant instant = odt.toInstant();
        BigDecimal expected = InstantConversions.toBigDecimal(instant, defaultConverter());

        BigDecimal actual = OffsetDateTimeConversions.toBigDecimal(odt, defaultConverter());

        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    public void testToOffsetTime() {
        OffsetDateTime odt = OffsetDateTime.now();
        OffsetTime expected = odt.toOffsetTime();

        OffsetTime actual = OffsetDateTimeConversions.toOffsetTime(odt, defaultConverter());

        assertEquals(expected, actual);
    }

    @Test
    public void testToString() {
        OffsetDateTime odt = OffsetDateTime.now();
        String expected = odt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

        String actual = OffsetDateTimeConversions.toString(odt, defaultConverter());

        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        OffsetDateTime odt = OffsetDateTime.now();
        ZonedDateTime zdt = odt.toInstant().atZone(ZoneId.systemDefault());

        Map<String, Object> map = OffsetDateTimeConversions.toMap(odt, defaultConverter());

        assertEquals(3, map.size());
        assertEquals(zdt.toLocalDate().toString(), map.get(MapConversions.DATE));
        assertEquals(zdt.toLocalTime().toString(), map.get(MapConversions.TIME));
        assertEquals(zdt.getOffset().toString(), map.get(MapConversions.OFFSET));
    }

    @Test
    public void testToDouble() {
        OffsetDateTime odt = OffsetDateTime.now();
        Instant instant = odt.toInstant();
        double expected = BigDecimalConversions.secondsAndNanosToDouble(instant.getEpochSecond(),
                                                                      instant.getNano()).doubleValue();

        double actual = OffsetDateTimeConversions.toDouble(odt, defaultConverter());

        assertEquals(expected, actual, 0.0);
    }

    /* -------------------------------------------------------------
     *  Edge‑case and exception tests
     * ------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToInstant_NullInput() {
        OffsetDateTimeConversions.toInstant(null, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToInstant_WrongType() {
        OffsetDateTimeConversions.toInstant("not an OffsetDateTime", defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInput() {
        OffsetDateTimeConversions.toLong(null, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToLong_WrongType() {
        OffsetDateTimeConversions.toLong(12345, defaultConverter());
    }

    @Test
    public void testToInstant_DifferentOffsets() {
        Instant instant = Instant.parse("2023-01-01T12:00:00Z");
        OffsetDateTime utc = odt(instant, ZoneOffset.UTC);
        OffsetDateTime plusFive = odt(instant, ZoneOffset.ofHours(5));
        OffsetDateTime minusThree = odt(instant, ZoneOffset.ofHours(-3));

        assertEquals(utc.toInstant(), OffsetDateTimeConversions.toInstant(utc, defaultConverter()));
        assertEquals(plusFive.toInstant(), OffsetDateTimeConversions.toInstant(plusFive, defaultConverter()));
        assertEquals(minusThree.toInstant(), OffsetDateTimeConversions.toInstant(minusThree, defaultConverter()));
    }

    @Test
    public void testToString_EpochStart() {
        OffsetDateTime epoch = odt(Instant.EPOCH, ZoneOffset.UTC);
        String expected = "1970-01-01T00:00:00Z";

        String actual = OffsetDateTimeConversions.toString(epoch, defaultConverter());

        assertEquals(expected, actual);
    }

    @Test
    public void testToMap_NullOffset() {
        // OffsetDateTime cannot have a null offset, but we can test with ZoneOffset.UTC to ensure map works.
        OffsetDateTime odt = odt(Instant.now(), ZoneOffset.UTC);
        Map<String, Object> map = OffsetDateTimeConversions.toMap(odt, defaultConverter());

        assertNotNull(map.get(MapConversions.OFFSET));
        assertEquals("Z", map.get(MapConversions.OFFSET));
    }

    @Test
    public void testToDouble_NegativeInstant() {
        // Use a date before epoch to verify handling of negative seconds.
        OffsetDateTime odt = odt(Instant.parse("-0001-01-01T00:00:00Z"), ZoneOffset.UTC);
        double result = OffsetDateTimeConversions.toDouble(odt, defaultConverter());

        double expected = BigDecimalConversions.secondsAndNanosToDouble(odt.toInstant().getEpochSecond(),
                                                                        odt.toInstant().getNano()).doubleValue();
        assertEquals(expected, result, 0.0);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput() {
        OffsetDateTimeConversions.toMap(null, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WrongType() {
        OffsetDateTimeConversions.toMap(42, defaultConverter());
    }
}
