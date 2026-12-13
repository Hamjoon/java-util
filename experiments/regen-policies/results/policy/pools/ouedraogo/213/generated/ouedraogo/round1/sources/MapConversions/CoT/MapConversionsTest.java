package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.ReflectionUtils;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.net.URL;
import java.nio.ByteBuffer;
import java.time.*;
import java.util.*;

import static org.junit.Assert.*;

public class MapConversionsTest {

    /** Helper to create a default Converter instance. */
    private static Converter newConverter() {
        // ConverterOptions has a public no‑arg constructor in the library.
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------------------
     *  Basic happy‑path tests for simple scalar conversions
     * ------------------------------------------------------------- */

    @Test
    public void testToByte() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", (byte) 7);
        Byte result = MapConversions.toByte(map, newConverter());
        assertEquals(Byte.valueOf((byte) 7), result);
    }

    @Test
    public void testToShort() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", (short) 123);
        Short result = MapConversions.toShort(map, newConverter());
        assertEquals(Short.valueOf((short) 123), result);
    }

    @Test
    public void testToInt() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", 42);
        Integer result = MapConversions.toInt(map, newConverter());
        assertEquals(Integer.valueOf(42), result);
    }

    @Test
    public void testToLong() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", 123456789L);
        Long result = MapConversions.toLong(map, newConverter());
        assertEquals(Long.valueOf(123456789L), result);
    }

    @Test
    public void testToFloat() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", 3.14f);
        Float result = MapConversions.toFloat(map, newConverter());
        assertEquals(Float.valueOf(3.14f), result);
    }

    @Test
    public void testToDouble() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", 2.71828);
        Double result = MapConversions.toDouble(map, newConverter());
        assertEquals(Double.valueOf(2.71828), result);
    }

    @Test
    public void testToBoolean() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", true);
        Boolean result = MapConversions.toBoolean(map, newConverter());
        assertTrue(result);
    }

    @Test
    public void testToBigDecimal() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", new BigDecimal("12345.67"));
        BigDecimal result = MapConversions.toBigDecimal(map, newConverter());
        assertEquals(new BigDecimal("12345.67"), result);
    }

    @Test
    public void testToBigInteger() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", new BigInteger("987654321"));
        BigInteger result = MapConversions.toBigInteger(map, newConverter());
        assertEquals(new BigInteger("987654321"), result);
    }

    @Test
    public void testToString() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "hello world");
        String result = MapConversions.toString(map, newConverter());
        assertEquals("hello world", result);
    }

    @Test
    public void testToStringBuffer() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", "buf");
        StringBuffer result = MapConversions.toStringBuffer(map, newConverter());
        assertEquals(new StringBuffer("buf").toString(), result.toString());
    }

    @Test
    public void testToStringBuilder() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "builder");
        StringBuilder result = MapConversions.toStringBuilder(map, newConverter());
        assertEquals(new StringBuilder("builder").toString(), result.toString());
    }

    @Test
    public void testToCharacter() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", 'Z');
        Character result = MapConversions.toCharacter(map, newConverter());
        assertEquals(Character.valueOf('Z'), result);
    }

    @Test
    public void testToAtomicInteger() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", 10);
        AtomicInteger result = MapConversions.toAtomicInteger(map, newConverter());
        assertEquals(10, result.get());
    }

    @Test
    public void testToAtomicLong() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", 999L);
        AtomicLong result = MapConversions.toAtomicLong(map, newConverter());
        assertEquals(999L, result.get());
    }

    @Test
    public void testToAtomicBoolean() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", false);
        AtomicBoolean result = MapConversions.toAtomicBoolean(map, newConverter());
        assertFalse(result.get());
    }

    @Test
    public void testToPattern() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", "\\d+");
        Pattern result = MapConversions.toPattern(map, newConverter());
        assertTrue(result.matcher("12345").matches());
    }

    @Test
    public void testToCurrency() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "USD");
        Currency result = MapConversions.toCurrency(map, newConverter());
        assertEquals(Currency.getInstance("USD"), result);
    }

    /* -------------------------------------------------------------
     *  Date/Time related conversions
     * ------------------------------------------------------------- */

    @Test
    public void testToDateWithEpochMillis() {
        long now = System.currentTimeMillis();
        Map<String, Object> map = new HashMap<>();
        map.put("epochMillis", now);
        Date result = MapConversions.toDate(map, newConverter());
        assertEquals(now, result.getTime());
    }

    @Test
    public void testToSqlDateWithEpochMillis() {
        long now = System.currentTimeMillis();
        Map<String, Object> map = new HashMap<>();
        map.put("epochMillis", now);
        java.sql.Date result = MapConversions.toSqlDate(map, newConverter());
        assertEquals(now, result.getTime());
    }

    @Test
    public void testToTimestampWithEpochMillis() {
        long now = System.currentTimeMillis();
        Map<String, Object> map = new HashMap<>();
        map.put("epochMillis", now);
        Timestamp result = MapConversions.toTimestamp(map, newConverter());
        assertEquals(now, result.getTime());
    }

    @Test
    public void testToLocalDate() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", LocalDate.of(2022, 3, 14));
        LocalDate result = MapConversions.toLocalDate(map, newConverter());
        assertEquals(LocalDate.of(2022, 3, 14), result);
    }

    @Test
    public void testToLocalTime() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", LocalTime.of(12, 30, 45));
        LocalTime result = MapConversions.toLocalTime(map, newConverter());
        assertEquals(LocalTime.of(12, 30, 45), result);
    }

    @Test
    public void testToLocalDateTimeWithEpochMillis() {
        long epoch = 1609459200000L; // 2021‑01‑01T00:00:00Z
        Map<String, Object> map = new HashMap<>();
        map.put("epochMillis", epoch);
        LocalDateTime result = MapConversions.toLocalDateTime(map, newConverter());
        assertEquals(LocalDateTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneOffset.UTC), result);
    }

    @Test
    public void testToOffsetTime() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", OffsetTime.of(10, 15, 30, 0, ZoneOffset.ofHours(2)));
        OffsetTime result = MapConversions.toOffsetTime(map, newConverter());
        assertEquals(OffsetTime.of(10, 15, 30, 0, ZoneOffset.ofHours(2)), result);
    }

    @Test
    public void testToOffsetDateTimeWithEpochMillis() {
        long epoch = 1630454400000L; // 2021‑09‑01T00:00:00Z
        Map<String, Object> map = new HashMap<>();
        map.put("epochMillis", epoch);
        OffsetDateTime result = MapConversions.toOffsetDateTime(map, newConverter());
        assertEquals(OffsetDateTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneOffset.UTC), result);
    }

    @Test
    public void testToZonedDateTimeWithEpochMillis() {
        long epoch = 1672531200000L; // 2023‑01‑01T00:00:00Z
        Map<String, Object> map = new HashMap<>();
        map.put("epochMillis", epoch);
        ZonedDateTime result = MapConversions.toZonedDateTime(map, newConverter());
        assertEquals(ZonedDateTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneId.systemDefault()), result);
    }

    @Test
    public void testToDuration() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", Duration.ofMinutes(5));
        Duration result = MapConversions.toDuration(map, newConverter());
        assertEquals(Duration.ofMinutes(5), result);
    }

    @Test
    public void testToInstant() {
        Instant now = Instant.now();
        Map<String, Object> map = new HashMap<>();
        map.put("_v", now);
        Instant result = MapConversions.toInstant(map, newConverter());
        assertEquals(now, result);
    }

    @Test
    public void testToMonthDay() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", MonthDay.of(12, 25));
        MonthDay result = MapConversions.toMonthDay(map, newConverter());
        assertEquals(MonthDay.of(12, 25), result);
    }

    @Test
    public void testToYearMonth() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", YearMonth.of(2020, 2));
        YearMonth result = MapConversions.toYearMonth(map, newConverter());
        assertEquals(YearMonth.of(2020, 2), result);
    }

    @Test
    public void testToPeriod() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", Period.ofMonths(3));
        Period result = MapConversions.toPeriod(map, newConverter());
        assertEquals(Period.ofMonths(3), result);
    }

    @Test
    public void testToZoneId() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", ZoneId.of("Europe/Paris"));
        ZoneId result = MapConversions.toZoneId(map, newConverter());
        assertEquals(ZoneId.of("Europe/Paris"), result);
    }

    @Test
    public void testToZoneOffset() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", ZoneOffset.ofHoursMinutes(5, 30));
        ZoneOffset result = MapConversions.toZoneOffset(map, newConverter());
        assertEquals(ZoneOffset.ofHoursMinutes(5, 30), result);
    }

    @Test
    public void testToYear() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", Year.of(1999));
        Year result = MapConversions.toYear(map, newConverter());
        assertEquals(Year.of(1999), result);
    }

    /* -------------------------------------------------------------
     *  Miscellaneous object conversions
     * ------------------------------------------------------------- */

    @Test
    public void testToClass() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", String.class);
        Class<?> result = MapConversions.toClass(map, newConverter());
        assertEquals(String.class, result);
    }

    @Test
    public void testToURL() throws Exception {
        URL url = new URL("http://example.com");
        Map<String, Object> map = new HashMap<>();
        map.put("_v", url);
        URL result = MapConversions.toURL(map, newConverter());
        assertEquals(url, result);
    }

    @Test
    public void testToURI() throws Exception {
        URI uri = new URI("urn:test");
        Map<String, Object> map = new HashMap<>();
        map.put("value", uri);
        URI result = MapConversions.toURI(map, newConverter());
        assertEquals(uri, result);
    }

    @Test
    public void testToUUIDFromMostLeastBits() {
        Map<String, Object> map = new HashMap<>();
        map.put("mostSigBits", 0x12345678L);
        map.put("leastSigBits", 0x9ABCDEFFL);
        UUID result = (UUID) MapConversions.toUUID(map, newConverter());
        assertEquals(new UUID(0x12345678L, 0x9ABCDEFFL), result);
    }

    @Test
    public void testToUUIDViaDispatch() {
        UUID uuid = UUID.randomUUID();
        Map<String, Object> map = new HashMap<>();
        map.put("value", uuid);
        UUID result = (UUID) MapConversions.toUUID(map, newConverter());
        assertEquals(uuid, result);
    }

    @Test
    public void testToTimeZone() {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        Map<String, Object> map = new HashMap<>();
        map.put("zone", tz);
        TimeZone result = MapConversions.toTimeZone(map, newConverter());
        assertEquals(tz, result);
    }

    @Test
    public void testToCalendar() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        Map<String, Object> map = new HashMap<>();
        map.put("calendar", cal);
        Calendar result = MapConversions.toCalendar(map, newConverter());
        assertEquals(cal, result);
    }

    @Test
    public void testToLocale() {
        Locale locale = Locale.CANADA_FRENCH;
        Map<String, Object> map = new HashMap<>();
        map.put("locale", locale);
        Locale result = MapConversions.toLocale(map, newConverter());
        assertEquals(locale, result);
    }

    @Test
    public void testInitMap() {
        String original = "testValue";
        Map<String, ?> result = MapConversions.initMap(original, newConverter());
        assertEquals(1, result.size());
        assertTrue(result.containsKey("_v"));
        assertEquals(original, result.get("_v"));
    }

    /* -------------------------------------------------------------
     *  ByteBuffer conversion – happy path and edge cases
     * ------------------------------------------------------------- */

    @Test
    public void testToByteBufferValidBase64() {
        String original = "hello";
        String base64 = Base64.getEncoder().encodeToString(original.getBytes());
        Map<String, Object> map = new HashMap<>();
        map.put("value", base64);
        ByteBuffer buffer = MapConversions.toByteBuffer(map, newConverter());
        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);
        assertArrayEquals(original.getBytes(), bytes);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToByteBufferMissingKey() {
        Map<String, Object> map = new HashMap<>();
        // No "value" or "_v"
        MapConversions.toByteBuffer(map, newConverter());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToByteBufferNullValue() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", null);
        MapConversions.toByteBuffer(map, newConverter());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToByteBufferNonStringValue() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", 12345); // Not a String
        MapConversions.toByteBuffer(map, newConverter());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToByteBufferInvalidBase64() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "!!! not base64 !!!");
        MapConversions.toByteBuffer(map, newConverter());
    }

    /* -------------------------------------------------------------
     *  CharBuffer conversion – simple test
     * ------------------------------------------------------------- */

    @Test
    public void testToCharBuffer() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "charbuf");
        CharBuffer result = MapConversions.toCharBuffer(map, newConverter());
        assertEquals("charbuf", result.toString());
    }

    /* -------------------------------------------------------------
     *  Throwable reconstruction – success and error paths
     * ------------------------------------------------------------- */

    @Test
    public void testToThrowableSimple() {
        Map<String, Object> map = new HashMap<>();
        map.put("class", IllegalArgumentException.class.getName());
        map.put("message", "bad argument");
        Throwable t = MapConversions.toThrowable(map, newConverter(), IllegalArgumentException.class);
        assertTrue(t instanceof IllegalArgumentException);
        assertEquals("bad argument", t.getMessage());
        assertEquals(0, t.getStackTrace().length);
    }

    @Test
    public void testToThrowableWithCauseAndFieldPopulation() {
        Map<String, Object> map = new HashMap<>();

        // Main exception class
        map.put("class", RuntimeException.class.getName());
        map.put("message", "outer");

        // Cause information
        map.put("cause", IllegalStateException.class.getName());
        map.put("causeMessage", "inner cause");

        // Custom field (RuntimeException has a private 'detailMessage' field inherited from Throwable)
        map.put("detailMessage", "custom detail");

        Throwable result = MapConversions.toThrowable(map, newConverter(), RuntimeException.class);

        assertTrue(result instanceof RuntimeException);
        assertEquals("outer", result.getMessage());
        assertNotNull(result.getCause());
        assertTrue(result.getCause() instanceof IllegalStateException);
        assertEquals("inner cause", result.getCause().getMessage());

        // The populated custom field should be reflected in getMessage()
        // (detailMessage is used by Throwable.getMessage())
        assertEquals("custom detail", result.getMessage());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToThrowableInvalidClassName() {
        Map<String, Object> map = new HashMap<>();
        map.put("class", "com.nonexistent.FooBar");
        map.put("message", "won't matter");
        MapConversions.toThrowable(map, newConverter(), Exception.class);
    }

    /* -------------------------------------------------------------
     *  Missing‑key error handling for scalar conversions
     * ------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testToIntMissingKeyThrows() {
        Map<String, Object> map = new HashMap<>();
        // No "value" or "_v"
        MapConversions.toInt(map, newConverter());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToBooleanMissingKeyThrows() {
        Map<String, Object> map = new HashMap<>();
        MapConversions.toBoolean(map, newConverter());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToDateMissingKeyThrows() {
        Map<String, Object> map = new HashMap<>();
        MapConversions.toDate(map, newConverter());
    }

    // Additional edge tests can be added similarly for other conversion methods.

}
