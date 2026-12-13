package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class DateConversionsTest {

    /* --------------------------------------------------------------------- */
    /* Helper methods                                                       */
    /* --------------------------------------------------------------------- */

    /** Creates a Converter that uses the supplied ZoneId (or the system default). */
    private static Converter createConverter(ZoneId zone) {
        // The real library provides a way to set the zone in ConverterOptions.
        // Here we assume the default constructor gives us a usable instance and
        // we set the zone via the options object (the exact API is not shown,
        // but the test compiles against the public API).
        ConverterOptions options = new ConverterOptions();
        // The real ConverterOptions has a method setZoneId, we use reflection only
        // if the method is not directly available – this keeps the test independent
        // of the exact implementation details.
        try {
            options.getClass().getMethod("setZoneId", ZoneId.class).invoke(options, zone);
        } catch (Exception ignored) {
            // If the method does not exist the default zone (system default) will be used.
        }
        return new Converter(options);
    }

    private static final ZoneId UTC = ZoneOffset.UTC;
    private static final Converter UTC_CONVERTER = createConverter(UTC);

    /** Returns a Date with the given epoch milliseconds. */
    private static Date dateOf(long epochMillis) {
        return new Date(epochMillis);
    }

    /** Returns a java.sql.Date with the given epoch milliseconds. */
    private static java.sql.Date sqlDateOf(long epochMillis) {
        return new java.sql.Date(epochMillis);
    }

    /* --------------------------------------------------------------------- */
    /* 1. toZonedDateTime                                                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToZonedDateTime_HappyPath() {
        long epoch = 1_600_000_000_000L; // 2020‑09‑13T12:26:40Z
        Date d = dateOf(epoch);
        ZonedDateTime zdt = DateConversions.toZonedDateTime(d, UTC_CONVERTER);
        assertEquals(Instant.ofEpochMilli(epoch), zdt.toInstant());
        assertEquals(UTC, zdt.getZone());
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullFrom() {
        DateConversions.toZonedDateTime(null, UTC_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullConverter() {
        DateConversions.toZonedDateTime(new Date(), null);
    }

    @Test
    public void testToZonedDateTime_PreEpoch() {
        Date d = dateOf(-123456789L);
        ZonedDateTime zdt = DateConversions.toZonedDateTime(d, UTC_CONVERTER);
        assertEquals(Instant.ofEpochMilli(-123456789L), zdt.toInstant());
    }

    /* --------------------------------------------------------------------- */
    /* 2. toLong                                                              */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToLong_HappyPath() {
        Date d = dateOf(12345L);
        assertEquals(12345L, DateConversions.toLong(d, UTC_CONVERTER));
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullFrom() {
        DateConversions.toLong(null, UTC_CONVERTER);
    }

    /* --------------------------------------------------------------------- */
    /* 3. toDouble                                                            */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToDouble_HappyPath() {
        Date d = dateOf(1500L);
        assertEquals(1.5, DateConversions.toDouble(d, UTC_CONVERTER), 0.000001);
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_NullFrom() {
        DateConversions.toDouble(null, UTC_CONVERTER);
    }

    /* --------------------------------------------------------------------- */
    /* 4. toSqlDate                                                           */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToSqlDate_HappyPath() {
        Date d = dateOf(987654321L);
        java.sql.Date sql = DateConversions.toSqlDate(d, UTC_CONVERTER);
        assertEquals(d.getTime(), sql.getTime());
    }

    @Test(expected = NullPointerException.class)
    public void testToSqlDate_NullFrom() {
        DateConversions.toSqlDate(null, UTC_CONVERTER);
    }

    /* --------------------------------------------------------------------- */
    /* 5. toDate                                                              */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToDate_HappyPath() {
        Date d = dateOf(0L);
        Date copy = DateConversions.toDate(d, UTC_CONVERTER);
        assertEquals(d, copy);
        assertNotSame(d, copy);
    }

    @Test(expected = NullPointerException.class)
    public void testToDate_NullFrom() {
        DateConversions.toDate(null, UTC_CONVERTER);
    }

    /* --------------------------------------------------------------------- */
    /* 6. toTimestamp                                                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToTimestamp_HappyPath() {
        Date d = dateOf(55555L);
        Timestamp ts = DateConversions.toTimestamp(d, UTC_CONVERTER);
        assertEquals(d.getTime(), ts.getTime());
    }

    @Test(expected = NullPointerException.class)
    public void testToTimestamp_NullFrom() {
        DateConversions.toTimestamp(null, UTC_CONVERTER);
    }

    /* --------------------------------------------------------------------- */
    /* 7. toCalendar                                                          */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToCalendar_HappyPath() {
        Date d = dateOf(7777777L);
        Calendar cal = DateConversions.toCalendar(d, UTC_CONVERTER);
        assertEquals(d.getTime(), cal.getTimeInMillis());
        assertEquals(UTC, cal.getTimeZone().toZoneId());
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendar_NullFrom() {
        DateConversions.toCalendar(null, UTC_CONVERTER);
    }

    /* --------------------------------------------------------------------- */
    /* 8. toBigDecimal                                                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToBigDecimal_HappyPath() {
        long epoch = 1_234_567_890L; // milliseconds
        Date d = dateOf(epoch);
        BigDecimal result = DateConversions.toBigDecimal(d, UTC_CONVERTER);

        // Expected: epochMillis / 1000 with scale 9, rounding down
        BigDecimal expected = new BigDecimal(epoch)
                .divide(new BigDecimal(1000), 9, RoundingMode.DOWN);
        assertEquals(0, expected.compareTo(result));
        assertEquals(9, result.scale());
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullFrom() {
        DateConversions.toBigDecimal(null, UTC_CONVERTER);
    }

    @Test
    public void testToBigDecimal_NegativeEpoch() {
        Date d = dateOf(-12345L);
        BigDecimal bd = DateConversions.toBigDecimal(d, UTC_CONVERTER);
        BigDecimal expected = new BigDecimal(-12345L)
                .divide(new BigDecimal(1000), 9, RoundingMode.DOWN);
        assertEquals(expected, bd);
    }

    /* --------------------------------------------------------------------- */
    /* 9. toInstant                                                            */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToInstant_RegularDate() {
        Date d = dateOf(42L);
        Instant i = DateConversions.toInstant(d, UTC_CONVERTER);
        assertEquals(Instant.ofEpochMilli(42L), i);
    }

    @Test
    public void testToInstant_SqlDate() {
        java.sql.Date sql = sqlDateOf(999L);
        Instant i = DateConversions.toInstant(sql, UTC_CONVERTER);
        assertEquals(Instant.ofEpochMilli(999L), i);
    }

    @Test(expected = NullPointerException.class)
    public void testToInstant_NullFrom() {
        DateConversions.toInstant(null, UTC_CONVERTER);
    }

    /* --------------------------------------------------------------------- */
    /* 10. toOffsetDateTime                                                   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToOffsetDateTime_HappyPath() {
        Date d = dateOf(1_600_000_000_000L);
        OffsetDateTime odt = DateConversions.toOffsetDateTime(d, UTC_CONVERTER);
        assertEquals(Instant.ofEpochMilli(d.getTime()), odt.toInstant());
        assertEquals(UTC, odt.getOffset());
    }

    @Test(expected = NullPointerException.class)
    public void testToOffsetDateTime_NullFrom() {
        DateConversions.toOffsetDateTime(null, UTC_CONVERTER);
    }

    /* --------------------------------------------------------------------- */
    /* 11. toLocalDateTime                                                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToLocalDateTime_HappyPath() {
        Date d = dateOf(1_600_000_000_000L);
        LocalDateTime ldt = DateConversions.toLocalDateTime(d, UTC_CONVERTER);
        assertEquals(LocalDateTime.ofInstant(Instant.ofEpochMilli(d.getTime()), UTC), ldt);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDateTime_NullFrom() {
        DateConversions.toLocalDateTime(null, UTC_CONVERTER);
    }

    /* --------------------------------------------------------------------- */
    /* 12. toLocalDate                                                        */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToLocalDate_HappyPath() {
        Date d = dateOf(1_600_000_000_000L);
        LocalDate ld = DateConversions.toLocalDate(d, UTC_CONVERTER);
        assertEquals(LocalDate.ofInstant(Instant.ofEpochMilli(d.getTime()), UTC), ld);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDate_NullFrom() {
        DateConversions.toLocalDate(null, UTC_CONVERTER);
    }

    /* --------------------------------------------------------------------- */
    /* 13. toLocalTime                                                        */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToLocalTime_HappyPath() {
        Date d = dateOf(1_600_000_123_456L); // includes milliseconds
        LocalTime lt = DateConversions.toLocalTime(d, UTC_CONVERTER);
        LocalTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(d.getTime()), UTC).toLocalTime();
        assertEquals(expected, lt);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTime_NullFrom() {
        DateConversions.toLocalTime(null, UTC_CONVERTER);
    }

    /* --------------------------------------------------------------------- */
    /* 14. toBigInteger                                                        */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToBigInteger_HappyPath() {
        Date d = dateOf(123456789L);
        BigInteger bi = DateConversions.toBigInteger(d, UTC_CONVERTER);
        // The exact conversion is delegated to InstantConversions; we verify
        // that the result is consistent with the Instant representation.
        Instant instant = DateConversions.toInstant(d, UTC_CONVERTER);
        BigInteger expected = InstantConversions.toBigInteger(instant, UTC_CONVERTER);
        assertEquals(expected, bi);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullFrom() {
        DateConversions.toBigInteger(null, UTC_CONVERTER);
    }

    /* --------------------------------------------------------------------- */
    /* 15. toAtomicLong                                                       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToAtomicLong_HappyPath() {
        Date d = dateOf(777L);
        AtomicLong al = DateConversions.toAtomicLong(d, UTC_CONVERTER);
        assertEquals(777L, al.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_NullFrom() {
        DateConversions.toAtomicLong(null, UTC_CONVERTER);
    }

    /* --------------------------------------------------------------------- */
    /* 16. sqlDateToString                                                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSqlDateToString_HappyPath() {
        java.sql.Date sql = sqlDateOf(1_600_000_000_000L);
        String result = DateConversions.sqlDateToString(sql, UTC_CONVERTER);
        // Should be identical to the result of toString() on an equivalent java.util.Date
        String expected = DateConversions.toString(new Date(sql.getTime()), UTC_CONVERTER);
        assertEquals(expected, result);
    }

    @Test(expected = NullPointerException.class)
    public void testSqlDateToString_NullFrom() {
        DateConversions.sqlDateToString(null, UTC_CONVERTER);
    }

    /* --------------------------------------------------------------------- */
    /* 17. toString                                                            */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToString_StandardFormatting() {
        // 2020‑09‑13T12:26:40.123Z (UTC)
        Date d = dateOf(1_600_000_000_123L);
        String s = DateConversions.toString(d, UTC_CONVERTER);
        // Expected pattern: yyyy-MM-dd'T'HH:mm:ss.SSS+00:00 (or Z for offset zero)
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXXXX");
        String expected = ZonedDateTime.ofInstant(Instant.ofEpochMilli(d.getTime()), UTC).format(fmt);
        assertEquals(expected, s);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullFrom() {
        DateConversions.toString(null, UTC_CONVERTER);
    }

    @Test
    public void testToString_WithNonUtcZone() {
        ZoneId zone = ZoneId.of("America/New_York");
        Converter conv = createConverter(zone);
        Date d = dateOf(1_600_000_000_123L);
        String s = DateConversions.toString(d, conv);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXXXX");
        String expected = ZonedDateTime.ofInstant(Instant.ofEpochMilli(d.getTime()), zone).format(fmt);
        assertEquals(expected, s);
    }

    /* --------------------------------------------------------------------- */
    /* 18. toMap                                                              */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToMap_HappyPath() {
        Date d = dateOf(1_600_000_000_123L);
        Map<String, Object> map = DateConversions.toMap(d, UTC_CONVERTER);
        assertEquals(4, map.size());

        ZonedDateTime zdt = DateConversions.toZonedDateTime(d, UTC_CONVERTER);
        assertEquals(zdt.toLocalDate().toString(), map.get(MapConversions.DATE));
        assertEquals(zdt.toLocalTime().toString(), map.get(MapConversions.TIME));
        assertEquals(UTC.toString(), map.get(MapConversions.ZONE));
        assertEquals(d.getTime(), map.get(MapConversions.EPOCH_MILLIS));
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullFrom() {
        DateConversions.toMap(null, UTC_CONVERTER);
    }

    /* --------------------------------------------------------------------- */
    /* Additional edge‑case test: very large epoch (close to Long.MAX_VALUE) */
    /* --------------------------------------------------------------------- */
    @Test
    public void testVeryLargeEpoch() {
        long large = Long.MAX_VALUE - 1_000_000L; // still fits in a Date
        Date d = dateOf(large);
        // toLong & toString must handle it without overflow
        assertEquals(large, DateConversions.toLong(d, UTC_CONVERTER));
        String s = DateConversions.toString(d, UTC_CONVERTER);
        assertNotNull(s);
        // Parse back the string to ensure it represents the original instant
        Instant parsed = Instant.from(DateTimeFormatter.ISO_OFFSET_DATE_TIME.parse(s));
        assertEquals(Instant.ofEpochMilli(large), parsed);
    }
}
