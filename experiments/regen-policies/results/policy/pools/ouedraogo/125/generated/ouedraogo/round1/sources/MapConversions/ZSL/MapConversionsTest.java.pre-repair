package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.ReflectionUtils;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class MapConversionsTest {

    /** Helper to create a plain Converter with default options. */
    private static Converter newConverter() {
        // ConverterOptions has a public no‑arg constructor in the library.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToUUID_FromString() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.UUID, "123e4567-e89b-12d3-a456-426655440000");
        Object result = MapConversions.toUUID(map, conv);
        assertTrue(result instanceof UUID);
        assertEquals(UUID.fromString("123e4567-e89b-12d3-a456-426655440000"), result);
    }

    @Test
    public void testToUUID_FromMostAndLeastSigBits() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.MOST_SIG_BITS, 0x1234567890abcdefL);
        map.put(MapConversions.LEAST_SIG_BITS, 0xfedcba0987654321L);
        Object result = MapConversions.toUUID(map, conv);
        assertTrue(result instanceof UUID);
        UUID expected = new UUID(0x1234567890abcdefL, 0xfedcba0987654321L);
        assertEquals(expected, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUID_MissingKeys_Throws() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        // no UUID, no most/least bits
        MapConversions.toUUID(map, conv);
    }

    @Test
    public void testToLocale_LanguageOnly() {
        Converter conv = newConverter();
        Map<String, String> map = new CompactMap<>();
        map.put(MapConversions.LANGUAGE, "fr");
        Locale locale = MapConversions.toLocale(map, conv);
        assertEquals(Locale.FRENCH, locale);
    }

    @Test
    public void testToLocale_FullBuilder() {
        Converter conv = newConverter();
        Map<String, String> map = new CompactMap<>();
        map.put(MapConversions.LANGUAGE, "en");
        map.put(MapConversions.COUNTRY, "US");
        map.put(MapConversions.SCRIPT, "Latn");
        map.put(MapConversions.VARIANT, "POSIX");
        Locale locale = MapConversions.toLocale(map, conv);
        assertEquals("en", locale.getLanguage());
        assertEquals("US", locale.getCountry());
        assertEquals("Latn", locale.getScript());
        assertEquals("POSIX", locale.getVariant());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocale_NoLanguage_Throws() {
        Converter conv = newConverter();
        Map<String, String> map = new CompactMap<>();
        // language missing
        MapConversions.toLocale(map, conv);
    }

    @Test
    public void testToLocalDate_FromComponents() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.YEAR, 2022);
        map.put(MapConversions.MONTH, 3);
        map.put(MapConversions.DAY, 15);
        LocalDate date = MapConversions.toLocalDate(map, conv);
        assertEquals(LocalDate.of(2022, 3, 15), date);
    }

    @Test
    public void testToLocalDate_FromString() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.DATE, "2022-04-01");
        LocalDate date = MapConversions.toLocalDate(map, conv);
        assertEquals(LocalDate.of(2022, 4, 1), date);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalDate_MissingKeys_Throws() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        MapConversions.toLocalDate(map, conv);
    }

    @Test
    public void testToTimestamp_FromEpochMillisAndNanos() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.EPOCH_MILLIS, 1_600_000_000_000L);
        map.put(MapConversions.NANOS, 123_456_789);
        Timestamp ts = MapConversions.toTimestamp(map, conv);
        assertEquals(1_600_000_000_000L, ts.getTime());
        assertEquals(123_456_789, ts.getNanos());
    }

    @Test
    public void testToTimestamp_FromNumericValue() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.VALUE, 1_600_000_000_001L);
        Timestamp ts = MapConversions.toTimestamp(map, conv);
        assertEquals(1_600_000_000_001L, ts.getTime());
    }

    @Test
    public void testToTimestamp_FromDateTimeString() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        // ISO‑8601 date‑time string
        map.put(MapConversions.VALUE, "2020-09-13T12:34:56.789Z");
        Timestamp ts = MapConversions.toTimestamp(map, conv);
        // The converter should parse the string to epoch millis
        Instant expected = Instant.parse("2020-09-13T12:34:56.789Z");
        assertEquals(expected.toEpochMilli(), ts.getTime());
    }

    @Test
    public void testToDate_FromEpochMillis() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.EPOCH_MILLIS, 1_600_000_123L);
        Date date = MapConversions.toDate(map, conv);
        assertEquals(1_600_000_123L, date.getTime());
    }

    @Test
    public void testToCalendar_FromDateAndTimeAndZone() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.DATE, "2022-07-20");
        map.put(MapConversions.TIME, "15:30:45.123");
        map.put(MapConversions.ZONE, "America/New_York");
        Calendar cal = MapConversions.toCalendar(map, conv);
        assertEquals(2022, cal.get(Calendar.YEAR));
        assertEquals(Calendar.JULY, cal.get(Calendar.MONTH));
        assertEquals(20, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(15, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(30, cal.get(Calendar.MINUTE));
        assertEquals(45, cal.get(Calendar.SECOND));
        // Millis part comes from the .123 fraction
        assertEquals(123, cal.get(Calendar.MILLISECOND));
    }

    @Test
    public void testToCalendar_FromEpochMillis() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.EPOCH_MILLIS, 1_600_000_000_000L);
        Calendar cal = MapConversions.toCalendar(map, conv);
        assertEquals(1_600_000_000_000L, cal.getTimeInMillis());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCalendar_MissingKeys_Throws() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        MapConversions.toCalendar(map, conv);
    }

    @Test
    public void testToZoneId_FromZoneKey() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.ZONE, "Europe/Paris");
        ZoneId zone = MapConversions.toZoneId(map, conv);
        assertEquals(ZoneId.of("Europe/Paris"), zone);
    }

    @Test
    public void testToZoneId_FromIdKey() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.ID, "UTC");
        ZoneId zone = MapConversions.toZoneId(map, conv);
        assertEquals(ZoneOffset.UTC, zone);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToZoneId_MissingKeys_Throws() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        MapConversions.toZoneId(map, conv);
    }

    @Test
    public void testToZoneOffset_FromHoursOnly() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.HOURS, -5);
        map.put(MapConversions.MINUTES, 30);
        map.put(MapConversions.SECONDS, 0);
        ZoneOffset offset = MapConversions.toZoneOffset(map, conv);
        assertEquals(ZoneOffset.ofHoursMinutesSeconds(-5, 30, 0), offset);
    }

    @Test
    public void testToZoneOffset_FromHoursOnly_WithDefaults() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.HOURS, 2);
        ZoneOffset offset = MapConversions.toZoneOffset(map, conv);
        assertEquals(ZoneOffset.ofHours(2), offset);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToZoneOffset_MissingKeys_Throws() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        MapConversions.toZoneOffset(map, conv);
    }

    @Test
    public void testToPeriod_FromValueMap() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.VALUE, "P2Y3M5D"); // ISO‑8601 period string
        Period period = MapConversions.toPeriod(map, conv);
        assertEquals(Period.of(2, 3, 5), period);
    }

    @Test
    public void testToPeriod_FromComponents() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.YEARS, 1);
        map.put(MapConversions.MONTHS, 2);
        map.put(MapConversions.DAYS, 3);
        Period period = MapConversions.toPeriod(map, conv);
        assertEquals(Period.of(1, 2, 3), period);
    }

    @Test
    public void testToDuration_FromSecondsAndNanos() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.SECONDS, 10L);
        map.put(MapConversions.NANOS, 500_000_000);
        Duration dur = MapConversions.toDuration(map, conv);
        assertEquals(Duration.ofSeconds(10, 500_000_000), dur);
    }

    @Test
    public void testToInstant_FromSecondsAndNanos() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.SECONDS, 1_600_000_000L);
        map.put(MapConversions.NANOS, 123_456_789);
        Instant instant = MapConversions.toInstant(map, conv);
        assertEquals(Instant.ofEpochSecond(1_600_000_000L, 123_456_789), instant);
    }

    @Test
    public void testToMonthDay_FromComponents() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.MONTH, 12);
        map.put(MapConversions.DAY, 25);
        MonthDay md = MapConversions.toMonthDay(map, conv);
        assertEquals(MonthDay.of(12, 25), md);
    }

    @Test
    public void testToYearMonth_FromComponents() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.YEAR, 2021);
        map.put(MapConversions.MONTH, 9);
        YearMonth ym = MapConversions.toYearMonth(map, conv);
        assertEquals(YearMonth.of(2021, 9), ym);
    }

    @Test
    public void testToYear_FromMap() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.YEAR, 1999);
        Year year = MapConversions.toYear(map, conv);
        assertEquals(Year.of(1999), year);
    }

    @Test
    public void testToURL_FromString() throws Exception {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.URL_KEY, "https://example.com/");
        URL url = MapConversions.toURL(map, conv);
        assertEquals(new URL("https://example.com/"), url);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURL_MissingKey_Throws() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        MapConversions.toURL(map, conv);
    }

    @Test
    public void testToURI_FromString() throws Exception {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.URI_KEY, "urn:test:123");
        URI uri = MapConversions.toURI(map, conv);
        assertEquals(new URI("urn:test:123"), uri);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURI_MissingKey_Throws() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        MapConversions.toURI(map, conv);
    }

    @Test
    public void testToThrowable_WithCauseAndMessage() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.CLASS, IllegalArgumentException.class.getName());
        map.put(MapConversions.MESSAGE, "top level");
        map.put(MapConversions.CAUSE, NullPointerException.class.getName());
        map.put(MapConversions.CAUSE_MESSAGE, "inner cause");
        Throwable t = MapConversions.toThrowable(map, conv, RuntimeException.class);
        assertTrue(t instanceof IllegalArgumentException);
        assertEquals("top level", t.getMessage());
        assertNotNull(t.getCause());
        assertTrue(t.getCause() instanceof NullPointerException);
        assertEquals("inner cause", t.getCause().getMessage());
        // stack trace should be cleared
        assertEquals(0, t.getStackTrace().length);
    }

    @Test
    public void testToThrowable_FallbackClass() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        // No class entry – should fall back to the supplied target (RuntimeException)
        map.put(MapConversions.MESSAGE, "fallback");
        Throwable t = MapConversions.toThrowable(map, conv, RuntimeException.class);
        assertTrue(t instanceof RuntimeException);
        assertEquals("fallback", t.getMessage());
    }

    @Test
    public void testInitMapCreatesWrapper() {
        Converter conv = newConverter();
        Map<String, ?> result = MapConversions.initMap("payload", conv);
        assertTrue(result.containsKey(MapConversions.V));
        assertEquals("payload", result.get(MapConversions.V));
    }

    @Test
    public void testFromMap_UsesValueKey() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.VALUE, "42");
        Integer i = MapConversions.toInt(map, conv);
        assertEquals(Integer.valueOf(42), i);
    }

    @Test
    public void testFromMap_Uses_V_Key() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.V, "true");
        Boolean b = MapConversions.toBoolean(map, conv);
        assertTrue(b);
    }

    @Test
    public void testFromMap_MissingAllKeys_ThrowsDescriptiveException() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        try {
            MapConversions.toInt(map, conv);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage();
            assertThat(msg, containsString("To convert from Map to 'int' the map must include"));
            // should mention [value] and [_v] as possible keys
            assertThat(msg, containsString("[value]"));
            assertThat(msg, containsString("[_v]"));
        }
    }

    @Test
    public void testToAtomicInteger_FromNumber() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.VALUE, 7);
        AtomicInteger ai = MapConversions.toAtomicInteger(map, conv);
        assertEquals(7, ai.get());
    }

    @Test
    public void testToAtomicLong_FromStringNumber() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.VALUE, "1234567890123");
        AtomicLong al = MapConversions.toAtomicLong(map, conv);
        assertEquals(1234567890123L, al.get());
    }

    @Test
    public void testToAtomicBoolean_FromBoolean() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.VALUE, true);
        AtomicBoolean ab = MapConversions.toAtomicBoolean(map, conv);
        assertTrue(ab.get());
    }

    @Test
    public void testToStringBuilder_FromString() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.VALUE, "builder");
        StringBuilder sb = MapConversions.toStringBuilder(map, conv);
        assertEquals("builder", sb.toString());
    }

    @Test
    public void testToStringBuffer_FromString() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.VALUE, "buffer");
        StringBuffer sb = MapConversions.toStringBuffer(map, conv);
        assertEquals("buffer", sb.toString());
    }

    @Test
    public void testToCharacter_FromString() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.VALUE, "Z");
        Character c = MapConversions.toCharacter(map, conv);
        assertEquals(Character.valueOf('Z'), c);
    }

    @Test
    public void testToBigDecimal_FromString() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.VALUE, "12345.6789");
        BigDecimal bd = MapConversions.toBigDecimal(map, conv);
        assertEquals(new BigDecimal("12345.6789"), bd);
    }

    @Test
    public void testToBigInteger_FromString() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.VALUE, "9876543210");
        BigInteger bi = MapConversions.toBigInteger(map, conv);
        assertEquals(new BigInteger("9876543210"), bi);
    }

    @Test
    public void testToFloat_FromNumber() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.VALUE, 3.14f);
        Float f = MapConversions.toFloat(map, conv);
        assertEquals(Float.valueOf(3.14f), f);
    }

    @Test
    public void testToDouble_FromString() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.VALUE, "2.71828");
        Double d = MapConversions.toDouble(map, conv);
        assertEquals(Double.valueOf(2.71828), d);
    }

    @Test
    public void testToByte_FromNumber() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.VALUE, 127);
        Byte b = MapConversions.toByte(map, conv);
        assertEquals(Byte.valueOf((byte)127), b);
    }

    @Test
    public void testToShort_FromString() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.VALUE, "32000");
        Short s = MapConversions.toShort(map, conv);
        assertEquals(Short.valueOf((short)32000), s);
    }

    @Test
    public void testToClass_FromString() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.VALUE, "java.lang.String");
        Class<?> clazz = MapConversions.toClass(map, conv);
        assertEquals(String.class, clazz);
    }

    @Test
    public void testToTimeZone_FromString() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.ZONE, "GMT+2");
        TimeZone tz = MapConversions.toTimeZone(map, conv);
        assertEquals(TimeZone.getTimeZone("GMT+2"), tz);
    }

    @Test
    public void testToOffsetTime_FromComponents() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.HOUR, 9);
        map.put(MapConversions.MINUTE, 15);
        map.put(MapConversions.SECOND, 30);
        map.put(MapConversions.NANOS, 0);
        map.put(MapConversions.OFFSET_HOUR, -5);
        map.put(MapConversions.OFFSET_MINUTE, 0);
        OffsetTime ot = MapConversions.toOffsetTime(map, conv);
        assertEquals(OffsetTime.of(9, 15, 30, 0, ZoneOffset.ofHours(-5)), ot);
    }

    @Test
    public void testToOffsetDateTime_FromComponents() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.TIME, "10:20:30");
        map.put(MapConversions.OFFSET, "+02:00");
        OffsetDateTime odt = MapConversions.toOffsetDateTime(map, conv);
        assertEquals(OffsetDateTime.of(LocalDateTime.of(LocalDate.now(), LocalTime.of(10, 20, 30)), ZoneOffset.ofHours(2)), odt);
    }

    @Test
    public void testToZonedDateTime_FromComponents() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.DATE, "2023-01-01");
        map.put(MapConversions.TIME, "12:00");
        map.put(MapConversions.ZONE, "Europe/London");
        ZonedDateTime zdt = MapConversions.toZonedDateTime(map, conv);
        assertEquals(ZonedDateTime.of(LocalDate.of(2023, 1, 1), LocalTime.of(12, 0), ZoneId.of("Europe/London")), zdt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToZonedDateTime_MissingKeys_Throws() {
        Converter conv = newConverter();
        Map<String, Object> map = new CompactMap<>();
        MapConversions.toZonedDateTime(map, conv);
    }
}
