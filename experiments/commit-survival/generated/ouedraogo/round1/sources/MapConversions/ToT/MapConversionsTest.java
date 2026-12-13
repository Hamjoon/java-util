package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Before;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class MapConversionsTest {

    private Converter converter;

    /**
     * Create a {@link Converter} that knows how to handle the few conversions we need for the
     * test suite.  The real {@code Converter} implementation is fairly heavyweight; we only need a
     * minimal set of conversion functions to exercise the logic inside {@link MapConversions}.
     */
    @Before
    public void setUp() {
        // The real Converter has a public constructor that accepts a ConverterOptions instance.
        // For the purpose of these tests a default‑constructed options object is sufficient.
        converter = new Converter(new ConverterOptions());

        // String → URL
        converter.addConversion(String.class, URL.class, (Convert<URL>) from -> {
            try {
                return new URL((String) from);
            } catch (Exception e) {
                throw new IllegalArgumentException(e);
            }
        });

        // String → URI
        converter.addConversion(String.class, URI.class, (Convert<URI>) from -> URI.create((String) from));

        // String → UUID
        converter.addConversion(String.class, UUID.class, (Convert<UUID>) from -> UUID.fromString((String) from));

        // Number → primitive wrappers (auto‑boxing works for most cases, but we add explicit
        // conversions for clarity)
        converter.addConversion(Number.class, Long.class, (Convert<Long>) from -> ((Number) from).longValue());
        converter.addConversion(Number.class, Integer.class, (Convert<Integer>) from -> ((Number) from).intValue());
        converter.addConversion(Number.class, Short.class, (Convert<Short>) from -> ((Number) from).shortValue());
        converter.addConversion(Number.class, Byte.class, (Convert<Byte>) from -> ((Number) from).byteValue());
        converter.addConversion(Number.class, Double.class, (Convert<Double>) from -> ((Number) from).doubleValue());
        converter.addConversion(Number.class, Float.class, (Convert<Float>) from -> ((Number) from).floatValue());
        converter.addConversion(Number.class, Boolean.class, (Convert<Boolean>) from -> ((Number) from).intValue() != 0);
        converter.addConversion(Number.class, Character.class, (Convert<Character>) from -> (char) ((Number) from).intValue());
    }

    /* --------------------------------------------------------------
     *  UUID conversion tests
     * -------------------------------------------------------------- */
    @Test
    public void testToUUID_WithUuidKey() {
        UUID expected = UUID.randomUUID();
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.UUID, expected.toString()); // value as String, converter will turn into UUID

        Object result = MapConversions.toUUID(map, converter);
        assertTrue(result instanceof UUID);
        assertEquals(expected, result);
    }

    @Test
    public void testToUUID_WithMostAndLeastSigBits() {
        long most = 0x1234567890ABCDEFL;
        long least = 0x0FEDCBA098765432L;
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.MOST_SIG_BITS, most);
        map.put(MapConversions.LEAST_SIG_BITS, least);

        Object result = MapConversions.toUUID(map, converter);
        assertTrue(result instanceof UUID);
        UUID uuid = (UUID) result;
        assertEquals(most, uuid.getMostSignificantBits());
        assertEquals(least, uuid.getLeastSignificantBits());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUID_UnsupportedMapThrows() {
        Map<String, Object> map = new HashMap<>(); // empty map – no keys that MapConversions knows about
        MapConversions.toUUID(map, converter);
    }

    /* --------------------------------------------------------------
     *  Date / Timestamp conversion tests
     * -------------------------------------------------------------- */
    @Test
    public void testToDate_WithEpochMillis() {
        long epoch = System.currentTimeMillis();
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.EPOCH_MILLIS, epoch);

        Date date = MapConversions.toDate(map, converter);
        assertEquals(epoch, date.getTime());
    }

    @Test
    public void testToDate_WithValueKey() {
        Date now = new Date();
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.V, now);

        Date result = MapConversions.toDate(map, converter);
        assertSame(now, result);
    }

    @Test
    public void testToTimestamp_WithEpochAndNanos() {
        long epoch = 1_600_000_000_000L; // some fixed epoch millis
        int nanos = 123_456_789;
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.EPOCH_MILLIS, epoch);
        map.put(MapConversions.NANOS, nanos);

        Timestamp ts = MapConversions.toTimestamp(map, converter);
        assertEquals(epoch, ts.getTime());
        assertEquals(nanos, ts.getNanos());
    }

    @Test
    public void testToTimestamp_WithTimeComponents() {
        // Build a map that supplies date, time and zone – the internal toEpochMillis will be exercised.
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.DATE, LocalDate.of(2021, 3, 14));
        map.put(MapConversions.TIME, LocalTime.of(15, 9, 26, 123_000_000)); // 123 ms
        map.put(MapConversions.ZONE, ZoneId.of("UTC"));

        Timestamp ts = MapConversions.toTimestamp(map, converter);
        ZonedDateTime zdt = ZonedDateTime.of(
                LocalDate.of(2021, 3, 14),
                LocalTime.of(15, 9, 26, 123_000_000),
                ZoneId.of("UTC"));
        assertEquals(zdt.toInstant().toEpochMilli(), ts.getTime());
        assertEquals(123_000_000, ts.getNanos());
    }

    /* --------------------------------------------------------------
     *  Locale conversion tests
     * -------------------------------------------------------------- */
    @Test
    public void testToLocale_FullBuilder() {
        Map<String, String> map = new HashMap<>();
        map.put(MapConversions.LANGUAGE, "en");
        map.put(MapConversions.COUNTRY, "US");
        map.put(MapConversions.SCRIPT, "Latn");
        map.put(MapConversions.VARIANT, "POSIX");

        Locale locale = MapConversions.toLocale(map, converter);
        assertEquals("en", locale.getLanguage());
        assertEquals("US", locale.getCountry());
        assertEquals("Latn", locale.getScript());
        assertEquals("POSIX", locale.getVariant());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocale_MissingLanguageThrows() {
        Map<String, String> map = new HashMap<>();
        // no language key
        MapConversions.toLocale(map, converter);
    }

    /* --------------------------------------------------------------
     *  Period conversion tests
     * -------------------------------------------------------------- */
    @Test
    public void testToPeriod_WithExplicitFields() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.YEARS, 2);
        map.put(MapConversions.MONTHS, 3);
        map.put(MapConversions.DAYS, 4);

        Period period = MapConversions.toPeriod(map, converter);
        assertEquals(Period.of(2, 3, 4), period);
    }

    @Test
    public void testToPeriod_WithValueKeyFallsBack() {
        Period expected = Period.of(5, 6, 7);
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.V, expected);

        Period result = MapConversions.toPeriod(map, converter);
        assertSame(expected, result);
    }

    /* --------------------------------------------------------------
     *  ZoneOffset conversion tests
     * -------------------------------------------------------------- */
    @Test
    public void testToZoneOffset_WithHoursMinutesSeconds() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOURS, -5);
        map.put(MapConversions.MINUTES, 30);
        map.put(MapConversions.SECONDS, 15);

        ZoneOffset offset = MapConversions.toZoneOffset(map, converter);
        assertEquals(ZoneOffset.ofHoursMinutesSeconds(-5, 30, 15), offset);
    }

    @Test
    public void testToZoneOffset_FallbackValueKey() {
        ZoneOffset expected = ZoneOffset.UTC;
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.V, expected);

        ZoneOffset result = MapConversions.toZoneOffset(map, converter);
        assertSame(expected, result);
    }

    /* --------------------------------------------------------------
     *  URL and URI conversion tests
     * -------------------------------------------------------------- */
    @Test
    public void testToURL_WithUrlString() throws Exception {
        String urlStr = "http://example.com/test";
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.URL_KEY, urlStr);

        URL url = MapConversions.toURL(map, converter);
        assertEquals(new URL(urlStr), url);
    }

    @Test
    public void testToURL_WithValueKey() throws Exception {
        URL url = new URL("https://cedarsoftware.com");
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.V, url);

        URL result = MapConversions.toURL(map, converter);
        assertSame(url, result);
    }

    @Test
    public void testToURI_WithUriString() throws Exception {
        String uriStr = "urn:example:test";
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.URI_KEY, uriStr);

        URI uri = MapConversions.toURI(map, converter);
        assertEquals(URI.create(uriStr), uri);
    }

    @Test
    public void testToURI_WithValueKey() throws Exception {
        URI uri = URI.create("mailto:user@example.com");
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.V, uri);

        URI result = MapConversions.toURI(map, converter);
        assertSame(uri, result);
    }

    /* --------------------------------------------------------------
     *  Throwable conversion tests
     * -------------------------------------------------------------- */
    @Test
    public void testToThrowable_RecreatesExceptionWithCause() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.CLASS, IllegalArgumentException.class.getName());
        map.put(MapConversions.MESSAGE, "main exception");
        map.put(MapConversions.CAUSE, NullPointerException.class.getName());
        map.put(MapConversions.CAUSE_MESSAGE, "cause exception");

        Throwable t = MapConversions.toThrowable(map, converter);
        assertTrue(t instanceof IllegalArgumentException);
        assertEquals("main exception", t.getMessage());
        assertNotNull(t.getCause());
        assertTrue(t.getCause() instanceof NullPointerException);
        assertEquals("cause exception", t.getCause().getMessage());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToThrowable_InvalidClassThrows() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.CLASS, "non.existent.ClassName");
        map.put(MapConversions.MESSAGE, "oops");
        MapConversions.toThrowable(map, converter);
    }

    /* --------------------------------------------------------------
     *  fromMap error message verification
     * -------------------------------------------------------------- */
    @Test
    public void testFromMap_GeneratesHelpfulErrorMessage() {
        Map<String, Object> map = new HashMap<>();
        map.put("someKey", "someValue"); // not a recognized key

        try {
            // Directly invoke the private helper via reflection to verify the exception text.
            java.lang.reflect.Method m = MapConversions.class.getDeclaredMethod(
                    "fromMap", Object.class, Converter.class, Class.class, String[][].class);
            m.setAccessible(true);
            m.invoke(null, map, converter, Integer.class, new String[][]{{"intKey"}});
            fail("Expected IllegalArgumentException");
        } catch (Exception e) {
            Throwable cause = e.getCause(); // reflection wraps the original
            assertTrue(cause instanceof IllegalArgumentException);
            String msg = cause.getMessage();
            assertThat(msg, containsString("To convert from Map to 'Integer' the map must include"));
            assertThat(msg, containsString("[intKey]"));
            assertThat(msg, containsString("[value]"));
            assertThat(msg, containsString("[_v]"));
        }
    }

    /* --------------------------------------------------------------
     *  Helper to build a map with the special _v key (used by initMap)
     * -------------------------------------------------------------- */
    @Test
    public void testInitMapCreatesWrapper() {
        String original = "hello";
        Map<String, ?> wrapper = MapConversions.initMap(original, converter);
        assertTrue(wrapper.containsKey(MapConversions.V));
        assertEquals(original, wrapper.get(MapConversions.V));
    }
}
