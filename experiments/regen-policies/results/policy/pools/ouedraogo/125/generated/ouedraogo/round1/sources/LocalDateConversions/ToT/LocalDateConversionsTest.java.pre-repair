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
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LocalDateConversionsTest {

    /** Helper to create a Converter with the system default ZoneId / TimeZone. */
    private static Converter defaultConverter() {
        // The Converter class only exposes a constructor that takes a ConverterOptions.
        // We rely on the default behaviour of ConverterOptions (system defaults).
        return new Converter(new ConverterOptions());
    }

    /** Helper to obtain a static constant via reflection (used for MapConversions.DATE). */
    private static String getMapConversionsDateKey() throws Exception {
        Class<?> cls = Class.forName("com.cedarsoftware.util.convert.MapConversions");
        return (String) cls.getField("DATE").get(null);
    }

    /** Helper to invoke InstantConversions.toBigInteger via reflection. */
    private static BigInteger instantToBigInteger(Instant i, Converter c) throws Exception {
        Class<?> cls = Class.forName("com.cedarsoftware.util.convert.InstantConversions");
        return (BigInteger) cls.getMethod("toBigInteger", Instant.class, Converter.class)
                               .invoke(null, i, c);
    }

    /** Helper to invoke InstantConversions.toBigDecimal via reflection. */
    private static BigDecimal instantToBigDecimal(Instant i, Converter c) throws Exception {
        Class<?> cls = Class.forName("com.cedarsoftware.util.convert.InstantConversions");
        return (BigDecimal) cls.getMethod("toBigDecimal", Instant.class, Converter.class)
                               .invoke(null, i, c);
    }

    @Test
    public void testToZonedDateTime_Typical() {
        LocalDate ld = LocalDate.of(2020, 5, 17);
        Converter conv = defaultConverter();

        ZonedDateTime zdt = LocalDateConversions.toZonedDateTime(ld, conv);

        assertEquals(ld, zdt.toLocalDate());
        assertEquals(LocalTime.MIDNIGHT, zdt.toLocalTime());
        assertEquals(conv.getOptions().getZoneId(), zdt.getZone());
    }

    @Test
    public void testToInstant_Typical() {
        LocalDate ld = LocalDate.of(2021, 1, 1);
        Converter conv = defaultConverter();

        Instant instant = LocalDateConversions.toInstant(ld, conv);
        ZonedDateTime expected = LocalDateConversions.toZonedDateTime(ld, conv);

        assertEquals(expected.toInstant(), instant);
    }

    @Test
    public void testToLong_Typical() {
        LocalDate ld = LocalDate.of(1970, 1, 2); // one day after epoch
        Converter conv = defaultConverter();

        long epochMilli = LocalDateConversions.toLong(ld, conv);
        assertEquals(24L * 60 * 60 * 1000, epochMilli);
    }

    @Test
    public void testToLocalDateTime_Typical() {
        LocalDate ld = LocalDate.of(1999, 12, 31);
        Converter conv = defaultConverter();

        LocalDateTime ldt = LocalDateConversions.toLocalDateTime(ld, conv);
        assertEquals(ld, ldt.toLocalDate());
        assertEquals(LocalTime.MIDNIGHT, ldt.toLocalTime());
    }

    @Test
    public void testToOffsetDateTime_Typical() {
        LocalDate ld = LocalDate.of(2000, 2, 29);
        Converter conv = defaultConverter();

        OffsetDateTime odt = LocalDateConversions.toOffsetDateTime(ld, conv);
        TimeZone tz = conv.getOptions().getTimeZone();
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(tz.getOffset(System.currentTimeMillis()) / 1000);

        assertEquals(ld, odt.toLocalDate());
        assertEquals(LocalTime.MIDNIGHT, odt.toLocalTime());
        assertEquals(expectedOffset, odt.getOffset());
    }

    @Test
    public void testToDouble_Typical() {
        LocalDate ld = LocalDate.of(1970, 1, 1);
        Converter conv = defaultConverter();

        double d = LocalDateConversions.toDouble(ld, conv);
        // epoch start => 0 seconds
        assertEquals(0d, d, 0.000001);
    }

    @Test
    public void testToAtomicLong_Typical() {
        LocalDate ld = LocalDate.of(1970, 1, 2);
        Converter conv = defaultConverter();

        AtomicLong al = LocalDateConversions.toAtomicLong(ld, conv);
        assertEquals(24L * 60 * 60 * 1000, al.get());
    }

    @Test
    public void testToTimestamp_Typical() {
        LocalDate ld = LocalDate.of(1970, 1, 2);
        Converter conv = defaultConverter();

        Timestamp ts = LocalDateConversions.toTimestamp(ld, conv);
        // epoch day = 1 => 1 * 86400 * 1000
        assertEquals(24L * 60 * 60 * 1000, ts.getTime());
    }

    @Test
    public void testToCalendar_Typical() {
        LocalDate ld = LocalDate.of(2022, 3, 14);
        Converter conv = defaultConverter();

        Calendar cal = LocalDateConversions.toCalendar(ld, conv);
        Instant expected = LocalDateConversions.toInstant(ld, conv);
        assertEquals(expected.toEpochMilli(), cal.getTimeInMillis());
        assertEquals(conv.getOptions().getTimeZone(), cal.getTimeZone());
    }

    @Test
    public void testToSqlDate_Typical() {
        LocalDate ld = LocalDate.of(2020, 6, 30);
        Converter conv = defaultConverter();

        java.sql.Date sqlDate = LocalDateConversions.toSqlDate(ld, conv);
        assertEquals(LocalDateConversions.toLong(ld, conv), sqlDate.getTime());
    }

    @Test
    public void testToDate_Typical() {
        LocalDate ld = LocalDate.of(1995, 12, 17);
        Converter conv = defaultConverter();

        Date date = LocalDateConversions.toDate(ld, conv);
        assertEquals(LocalDateConversions.toLong(ld, conv), date.getTime());
    }

    @Test
    public void testToBigInteger_Typical() throws Exception {
        LocalDate ld = LocalDate.of(2005, 5, 5);
        Converter conv = defaultConverter();

        BigInteger bi = LocalDateConversions.toBigInteger(ld, conv);
        // Verify against the same conversion performed by InstantConversions via reflection
        Instant instant = LocalDateConversions.toInstant(ld, conv);
        BigInteger expected = instantToBigInteger(instant, conv);
        assertEquals(expected, bi);
    }

    @Test
    public void testToBigDecimal_Typical() throws Exception {
        LocalDate ld = LocalDate.of(2010, 10, 10);
        Converter conv = defaultConverter();

        BigDecimal bd = LocalDateConversions.toBigDecimal(ld, conv);
        Instant instant = LocalDateConversions.toInstant(ld, conv);
        BigDecimal expected = instantToBigDecimal(instant, conv);
        assertEquals(0, expected.compareTo(bd));
    }

    @Test
    public void testToString_Typical() {
        LocalDate ld = LocalDate.of(2021, 12, 31);
        Converter conv = defaultConverter();

        String s = LocalDateConversions.toString(ld, conv);
        assertEquals("2021-12-31", s);
    }

    @Test
    public void testToMap_Typical() throws Exception {
        LocalDate ld = LocalDate.of(2023, 1, 1);
        Converter conv = defaultConverter();

        Map<String, Object> map = LocalDateConversions.toMap(ld, conv);
        assertThat(map, aMapWithSize(1));

        String key = getMapConversionsDateKey();
        assertTrue(map.containsKey(key));
        assertEquals(ld.toString(), map.get(key));
    }

    @Test(expected = ClassCastException.class)
    public void testToZonedDateTime_WrongInputType() {
        // Passing a non‑LocalDate should cause a ClassCastException inside the method.
        Converter conv = defaultConverter();
        LocalDateConversions.toZonedDateTime("not a LocalDate", conv);
    }

    @Test(expected = ClassCastException.class)
    public void testToOffsetDateTime_WrongInputType() {
        Converter conv = defaultConverter();
        LocalDateConversions.toOffsetDateTime(12345, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToInstant_NullInput() {
        Converter conv = defaultConverter();
        LocalDateConversions.toInstant(null, conv);
    }

    @Test
    public void testEdgeCase_EpochDayZero() {
        LocalDate epoch = LocalDate.ofEpochDay(0); // 1970‑01‑01
        Converter conv = defaultConverter();

        assertEquals(0L, LocalDateConversions.toLong(epoch, conv));
        assertEquals(0d, LocalDateConversions.toDouble(epoch, conv), 0.0);
        assertEquals("1970-01-01", LocalDateConversions.toString(epoch, conv));
    }

    @Test
    public void testEdgeCase_FarFutureDate() {
        LocalDate farFuture = LocalDate.of(3000, 1, 1);
        Converter conv = defaultConverter();

        // Ensure no overflow occurs for epoch milli calculation
        long epochMilli = LocalDateConversions.toLong(farFuture, conv);
        assertTrue(epochMilli > 0);
        assertEquals(farFuture, LocalDateConversions.toZonedDateTime(farFuture, conv).toLocalDate());
    }
}
