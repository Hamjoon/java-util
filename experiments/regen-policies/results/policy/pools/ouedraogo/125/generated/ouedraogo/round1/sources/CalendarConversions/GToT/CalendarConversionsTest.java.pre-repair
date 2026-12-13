package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;

import static org.junit.Assert.*;

public class CalendarConversionsTest {

    /** Helper to create a Converter with default options (system default time‑zone). */
    private static Converter createDefaultConverter() {
        // Assuming ConverterOptions has a public no‑arg constructor.
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    /** Helper to build a Calendar with the supplied epoch milli and the converter’s time‑zone. */
    private static Calendar calendarFromEpoch(long epochMilli, Converter converter) {
        Calendar cal = Calendar.getInstance(converter.getOptions().getTimeZone());
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    /* ---------------------------------------------------------------------- */
    /* 1. toZonedDateTime(Object, Converter)                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToZonedDateTime_Basic() {
        Converter converter = createDefaultConverter();
        long epoch = 1_600_000_000_000L; // 2020‑09‑13T12:26:40Z
        Calendar cal = calendarFromEpoch(epoch, converter);
        ZonedDateTime zdt = CalendarConversions.toZonedDateTime(cal, converter);
        assertEquals(Instant.ofEpochMilli(epoch), zdt.toInstant());
        assertEquals(converter.getOptions().getTimeZone().toZoneId(), zdt.getZone());
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullInput() {
        CalendarConversions.toZonedDateTime(null, createDefaultConverter());
    }

    /* ---------------------------------------------------------------------- */
    /* 2. toLong(Object, Converter)                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToLong_Basic() {
        Converter converter = createDefaultConverter();
        long epoch = System.currentTimeMillis();
        Calendar cal = calendarFromEpoch(epoch, converter);
        Long result = CalendarConversions.toLong(cal, converter);
        assertEquals(Long.valueOf(epoch), result);
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInput() {
        CalendarConversions.toLong(null, createDefaultConverter());
    }

    /* ---------------------------------------------------------------------- */
    /* 3. toDouble(Object, Converter)                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToDouble_Basic() {
        Converter converter = createDefaultConverter();
        long epoch = 1_234_567_890_123L; // arbitrary
        Calendar cal = calendarFromEpoch(epoch, converter);
        double d = CalendarConversions.toDouble(cal, converter);
        assertEquals(epoch / 1000.0, d, 0.0);
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_NullInput() {
        CalendarConversions.toDouble(null, createDefaultConverter());
    }

    /* ---------------------------------------------------------------------- */
    /* 4. toDate(Object, Converter)                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToDate_Basic() {
        Converter converter = createDefaultConverter();
        long epoch = 2_000_000_000_000L;
        Calendar cal = calendarFromEpoch(epoch, converter);
        Date date = CalendarConversions.toDate(cal, converter);
        assertEquals(new Date(epoch), date);
    }

    @Test(expected = NullPointerException.class)
    public void testToDate_NullInput() {
        CalendarConversions.toDate(null, createDefaultConverter());
    }

    /* ---------------------------------------------------------------------- */
    /* 5. toSqlDate(Object, Converter)                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToSqlDate_Basic() {
        Converter converter = createDefaultConverter();
        long epoch = 1_500_000_000_000L;
        Calendar cal = calendarFromEpoch(epoch, converter);
        java.sql.Date sqlDate = CalendarConversions.toSqlDate(cal, converter);
        assertEquals(new java.sql.Date(epoch), sqlDate);
    }

    @Test(expected = NullPointerException.class)
    public void testToSqlDate_NullInput() {
        CalendarConversions.toSqlDate(null, createDefaultConverter());
    }

    /* ---------------------------------------------------------------------- */
    /* 6. toTimestamp(Object, Converter)                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToTimestamp_Basic() {
        Converter converter = createDefaultConverter();
        long epoch = 1_600_123_456_789L;
        Calendar cal = calendarFromEpoch(epoch, converter);
        Timestamp ts = CalendarConversions.toTimestamp(cal, converter);
        assertEquals(epoch, ts.getTime());
    }

    @Test(expected = NullPointerException.class)
    public void testToTimestamp_NullInput() {
        CalendarConversions.toTimestamp(null, createDefaultConverter());
    }

    /* ---------------------------------------------------------------------- */
    /* 7. toAtomicLong(Object, Converter)                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToAtomicLong_Basic() {
        Converter converter = createDefaultConverter();
        long epoch = 987_654_321_000L;
        Calendar cal = calendarFromEpoch(epoch, converter);
        AtomicLong atomic = CalendarConversions.toAtomicLong(cal, converter);
        assertEquals(epoch, atomic.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_NullInput() {
        CalendarConversions.toAtomicLong(null, createDefaultConverter());
    }

    /* ---------------------------------------------------------------------- */
    /* 8. toInstant(Object, Converter)                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToInstant_Basic() {
        Converter converter = createDefaultConverter();
        long epoch = 1_234_000_000_000L;
        Calendar cal = calendarFromEpoch(epoch, converter);
        Instant instant = CalendarConversions.toInstant(cal, converter);
        assertEquals(Instant.ofEpochMilli(epoch), instant);
    }

    @Test(expected = NullPointerException.class)
    public void testToInstant_NullInput() {
        CalendarConversions.toInstant(null, createDefaultConverter());
    }

    /* ---------------------------------------------------------------------- */
    /* 9. toLocalDateTime(Object, Converter)                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToLocalDateTime_Basic() {
        Converter converter = createDefaultConverter();
        long epoch = 1_600_000_000_000L;
        Calendar cal = calendarFromEpoch(epoch, converter);
        LocalDateTime ldt = CalendarConversions.toLocalDateTime(cal, converter);
        assertEquals(LocalDateTime.ofInstant(Instant.ofEpochMilli(epoch), converter.getOptions().getTimeZone().toZoneId()), ldt);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDateTime_NullInput() {
        CalendarConversions.toLocalDateTime(null, createDefaultConverter());
    }

    /* ---------------------------------------------------------------------- */
    /* 10. toLocalDate(Object, Converter)                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToLocalDate_Basic() {
        Converter converter = createDefaultConverter();
        long epoch = 1_600_000_000_000L;
        Calendar cal = calendarFromEpoch(epoch, converter);
        LocalDate ld = CalendarConversions.toLocalDate(cal, converter);
        assertEquals(LocalDate.ofInstant(Instant.ofEpochMilli(epoch), converter.getOptions().getTimeZone().toZoneId()), ld);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDate_NullInput() {
        CalendarConversions.toLocalDate(null, createDefaultConverter());
    }

    /* ---------------------------------------------------------------------- */
    /* 11. toLocalTime(Object, Converter)                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToLocalTime_Basic() {
        Converter converter = createDefaultConverter();
        long epoch = 1_600_000_123_456L;
        Calendar cal = calendarFromEpoch(epoch, converter);
        LocalTime lt = CalendarConversions.toLocalTime(cal, converter);
        assertEquals(LocalTime.ofInstant(Instant.ofEpochMilli(epoch), converter.getOptions().getTimeZone().toZoneId()), lt);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTime_NullInput() {
        CalendarConversions.toLocalTime(null, createDefaultConverter());
    }

    /* ---------------------------------------------------------------------- */
    /* 12. toBigDecimal(Object, Converter)                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToBigDecimal_Basic() {
        Converter converter = createDefaultConverter();
        long epoch = 1_234_567_890L; // milliseconds
        Calendar cal = calendarFromEpoch(epoch, converter);
        BigDecimal result = CalendarConversions.toBigDecimal(cal, converter);
        // The library divides by BigDecimalConversions.GRAND (presumably 1000)
        BigDecimal expected = new BigDecimal(epoch).divide(BigDecimalConversions.GRAND);
        assertEquals(0, expected.compareTo(result));
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullInput() {
        CalendarConversions.toBigDecimal(null, createDefaultConverter());
    }

    /* ---------------------------------------------------------------------- */
    /* 13. toBigInteger(Object, Converter)                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToBigInteger_Basic() {
        Converter converter = createDefaultConverter();
        long epoch = 1_000_000L;
        Calendar cal = calendarFromEpoch(epoch, converter);
        BigInteger bi = CalendarConversions.toBigInteger(cal, converter);
        // The method multiplies by 1_000_000 (microseconds)
        BigInteger expected = BigInteger.valueOf(epoch * 1_000_000L);
        assertEquals(expected, bi);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullInput() {
        CalendarConversions.toBigInteger(null, createDefaultConverter());
    }

    /* ---------------------------------------------------------------------- */
    /* 14. clone(Object, Converter)                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testClone_Basic() {
        Converter converter = createDefaultConverter();
        Calendar original = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        original.setTimeInMillis(1_600_000_000_000L);
        Calendar copy = CalendarConversions.clone(original, converter);
        assertNotSame(original, copy);
        assertEquals(original.getTimeInMillis(), copy.getTimeInMillis());
        assertEquals(original.getTimeZone(), copy.getTimeZone());
    }

    @Test(expected = NullPointerException.class)
    public void testClone_NullInput() {
        CalendarConversions.clone(null, createDefaultConverter());
    }

    /* ---------------------------------------------------------------------- */
    /* 15. create(long, Converter)                                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCreate_Basic() {
        Converter converter = createDefaultConverter();
        long epoch = 1_600_123_456_789L;
        Calendar cal = CalendarConversions.create(epoch, converter);
        assertEquals(epoch, cal.getTimeInMillis());
        // The created calendar should use the converter’s time‑zone
        assertEquals(converter.getOptions().getTimeZone(), cal.getTimeZone());
    }

    /* ---------------------------------------------------------------------- */
    /* 16. toString(Object, Converter)                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToString_Basic() {
        Converter converter = createDefaultConverter();
        Calendar cal = calendarFromEpoch(1_600_000_000_000L, converter);
        String expected = DateConversions.toString(cal.getTime(), converter);
        String actual = CalendarConversions.toString(cal, converter);
        assertEquals(expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullInput() {
        CalendarConversions.toString(null, createDefaultConverter());
    }

    /* ---------------------------------------------------------------------- */
    /* 17. toOffsetDateTime(Object, Converter)                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToOffsetDateTime_Basic() {
        Converter converter = createDefaultConverter();
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        cal.setTimeInMillis(1_600_000_000_000L); // 2020‑09‑13T12:26:40Z
        OffsetDateTime odt = CalendarConversions.toOffsetDateTime(cal, converter);
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(cal.getTimeZone().getOffset(cal.getTimeInMillis()) / 1000);
        assertEquals(Instant.ofEpochMilli(cal.getTimeInMillis()), odt.toInstant());
        assertEquals(expectedOffset, odt.getOffset());
    }

    @Test(expected = NullPointerException.class)
    public void testToOffsetDateTime_NullInput() {
        CalendarConversions.toOffsetDateTime(null, createDefaultConverter());
    }

    /* ---------------------------------------------------------------------- */
    /* 18. toMap(Object, Converter)                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToMap_Basic() {
        Converter converter = createDefaultConverter();
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2021, Calendar.MARCH, 14, 15, 9, 26);
        cal.set(Calendar.MILLISECOND, 123);
        Map<String, Object> map = CalendarConversions.toMap(cal, converter);

        // Expected values
        String expectedDate = LocalDate.of(2021, 3, 14).toString();
        String expectedTime = LocalTime.of(15, 9, 26, 123_000_000).toString(); // 123 ms = 123 000 000 ns
        String expectedZone = "Z"; // UTC zone id
        Long expectedEpoch = cal.getTimeInMillis();

        assertEquals(expectedDate, map.get(MapConversions.DATE));
        assertEquals(expectedTime, map.get(MapConversions.TIME));
        assertEquals(expectedZone, map.get(MapConversions.ZONE));
        assertEquals(expectedEpoch, map.get(MapConversions.EPOCH_MILLIS));
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput() {
        CalendarConversions.toMap(null, createDefaultConverter());
    }
}
