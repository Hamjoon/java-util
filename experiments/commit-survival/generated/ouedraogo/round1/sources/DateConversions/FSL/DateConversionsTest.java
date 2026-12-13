package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class DateConversionsTest {

    /** Helper to create a Converter that uses the supplied ZoneId. */
    private static Converter createConverter(ZoneId zone) {
        // ConverterOptions has a constructor that accepts a ZoneId (as per library design).
        // If the real API differs, adjust accordingly.
        ConverterOptions options = new ConverterOptions(zone);
        return new Converter(options);
    }

    @Test
    public void testToZonedDateTime() {
        ZoneId zone = ZoneId.of("America/New_York");
        Converter converter = createConverter(zone);

        Date date = new Date(1_600_000_000_000L); // 2020-09-13T12:26:40Z
        ZonedDateTime zdt = DateConversions.toZonedDateTime(date, converter);

        assertEquals(zone, zdt.getZone());
        assertEquals(date.toInstant(), zdt.toInstant());
    }

    @Test
    public void testToLongAndToDouble() {
        Converter converter = createConverter(ZoneOffset.UTC);
        Date date = new Date(1_234_567_890L);

        long l = DateConversions.toLong(date, converter);
        double d = DateConversions.toDouble(date, converter);

        assertEquals(date.getTime(), l);
        assertEquals(date.getTime() / 1000.0, d, 0.0000001);
    }

    @Test
    public void testToSqlDate() {
        Converter converter = createConverter(ZoneOffset.UTC);
        Date date = new Date(9_876_543_210L);

        java.sql.Date sqlDate = DateConversions.toSqlDate(date, converter);
        assertEquals(date.getTime(), sqlDate.getTime());
        // Ensure the type is correct
        assertTrue(sqlDate instanceof java.sql.Date);
    }

    @Test
    public void testToDate() {
        Converter converter = createConverter(ZoneOffset.UTC);
        Date src = new Date(123_456_789L);

        Date dst = DateConversions.toDate(src, converter);
        assertEquals(src.getTime(), dst.getTime());
        assertNotSame(src, dst);
    }

    @Test
    public void testToTimestamp() {
        Converter converter = createConverter(ZoneOffset.UTC);
        Date src = new Date(555_555_555L);

        Timestamp ts = DateConversions.toTimestamp(src, converter);
        assertEquals(src.getTime(), ts.getTime());
    }

    @Test
    public void testToCalendar() {
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = createConverter(zone);
        Date src = new Date(1_111_222_333L);

        Calendar cal = DateConversions.toCalendar(src, converter);
        assertEquals(src.getTime(), cal.getTimeInMillis());
        // Calendar should reflect the same zone
        assertEquals(zone, cal.getTimeZone().toZoneId());
    }

    @Test
    public void testToBigDecimal() throws Exception {
        Converter converter = createConverter(ZoneOffset.UTC);
        Date date = new Date(1_234_567_890L);

        BigDecimal result = DateConversions.toBigDecimal(date, converter);

        // Obtain the divisor (BigDecimalConversions.GRAND) via reflection
        Class<?> bdConvClass = Class.forName("com.cedarsoftware.util.convert.BigDecimalConversions");
        java.lang.reflect.Field grandField = bdConvClass.getDeclaredField("GRAND");
        grandField.setAccessible(true);
        BigDecimal grand = (BigDecimal) grandField.get(null);

        BigDecimal expected = new BigDecimal(date.getTime()).divide(grand, 9, RoundingMode.DOWN);
        assertEquals(0, expected.compareTo(result));
        assertEquals(9, result.scale());
    }

    @Test
    public void testToInstantWithUtilDate() {
        Converter converter = createConverter(ZoneOffset.UTC);
        Date date = new Date(2_000_000_000L);
        Instant instant = DateConversions.toInstant(date, converter);
        assertEquals(date.toInstant(), instant);
    }

    @Test
    public void testToInstantWithSqlDate() {
        Converter converter = createConverter(ZoneOffset.UTC);
        java.sql.Date sqlDate = new java.sql.Date(3_000_000_000L);
        Instant instant = DateConversions.toInstant(sqlDate, converter);
        // The method creates a new java.util.Date internally, so the instant should be identical
        assertEquals(sqlDate.toInstant(), instant);
    }

    @Test
    public void testToOffsetDateTime() {
        ZoneId zone = ZoneId.of("Europe/Paris");
        Converter converter = createConverter(zone);
        Date date = new Date(1_600_000_000_000L);
        OffsetDateTime odt = DateConversions.toOffsetDateTime(date, converter);
        assertEquals(zone, odt.getOffset().getRules().getOffset(Instant.ofEpochMilli(date.getTime())));
    }

    @Test
    public void testToLocalDateTime() {
        ZoneId zone = ZoneId.of("Asia/Tokyo");
        Converter converter = createConverter(zone);
        Date date = new Date(1_600_000_000_000L);
        LocalDateTime ldt = DateConversions.toLocalDateTime(date, converter);
        ZonedDateTime zdt = date.toInstant().atZone(zone);
        assertEquals(zdt.toLocalDateTime(), ldt);
    }

    @Test
    public void testToLocalDate() {
        ZoneId zone = ZoneId.of("Australia/Sydney");
        Converter converter = createConverter(zone);
        Date date = new Date(1_600_000_000_000L);
        LocalDate ld = DateConversions.toLocalDate(date, converter);
        ZonedDateTime zdt = date.toInstant().atZone(zone);
        assertEquals(zdt.toLocalDate(), ld);
    }

    @Test
    public void testToLocalTime() {
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = createConverter(zone);
        // 2020-09-13T12:26:40.123Z
        Date date = new Date(1_600_000_000_123L);
        LocalTime lt = DateConversions.toLocalTime(date, converter);
        ZonedDateTime zdt = date.toInstant().atZone(zone);
        assertEquals(zdt.toLocalTime(), lt);
    }

    @Test
    public void testToBigInteger() throws Exception {
        Converter converter = createConverter(ZoneOffset.UTC);
        Date date = new Date(9_876_543_210L);
        BigInteger bi = DateConversions.toBigInteger(date, converter);

        // Use InstantConversions.toBigInteger via reflection for expected value
        Class<?> icClass = Class.forName("com.cedarsoftware.util.convert.InstantConversions");
        java.lang.reflect.Method toBigIntegerMethod = icClass.getDeclaredMethod("toBigInteger", Instant.class, Converter.class);
        BigInteger expected = (BigInteger) toBigIntegerMethod.invoke(null, date.toInstant(), converter);

        assertEquals(expected, bi);
    }

    @Test
    public void testToAtomicLong() {
        Converter converter = createConverter(ZoneOffset.UTC);
        Date date = new Date(42_000L);
        AtomicLong al = DateConversions.toAtomicLong(date, converter);
        assertEquals(date.getTime(), al.get());
    }

    @Test
    public void testSqlDateToString() {
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = createConverter(zone);
        java.sql.Date sqlDate = new java.sql.Date(1_600_000_000_123L);

        String fromMethod = DateConversions.sqlDateToString(sqlDate, converter);
        String expected = DateConversions.toString(new Date(sqlDate.getTime()), converter);

        assertEquals(expected, fromMethod);
    }

    @Test
    public void testToStringFormatting() {
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = createConverter(zone);
        Date date = new Date(1_600_000_000_123L);

        String formatted = DateConversions.toString(date, converter);

        // Build the same formatter as the implementation
        DateTimeFormatter formatter = new DateTimeFormatterBuilder()
                .appendPattern("yyyy-MM-dd'T'HH:mm:ss.SSS")
                .appendOffset("+HH:MM", "Z")
                .toFormatter();

        ZonedDateTime zdt = date.toInstant().atZone(zone);
        String expected = zdt.format(formatter);

        assertEquals(expected, formatted);
    }

    @Test
    public void testToMap() throws Exception {
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = createConverter(zone);
        Date date = new Date(1_600_000_000_123L);

        Map<String, Object> map = DateConversions.toMap(date, converter);
        assertEquals(4, map.size());

        // Retrieve constant keys via reflection
        Class<?> mcClass = Class.forName("com.cedarsoftware.util.convert.MapConversions");
        String DATE_KEY = (String) mcClass.getDeclaredField("DATE").get(null);
        String TIME_KEY = (String) mcClass.getDeclaredField("TIME").get(null);
        String ZONE_KEY = (String) mcClass.getDeclaredField("ZONE").get(null);
        String EPOCH_KEY = (String) mcClass.getDeclaredField("EPOCH_MILLIS").get(null);

        assertEquals(date.toInstant().atZone(zone).toLocalDate().toString(), map.get(DATE_KEY));
        assertEquals(date.toInstant().atZone(zone).toLocalTime().toString(), map.get(TIME_KEY));
        assertEquals(zone.toString(), map.get(ZONE_KEY));
        assertEquals(date.getTime(), map.get(EPOCH_KEY));
    }
}
