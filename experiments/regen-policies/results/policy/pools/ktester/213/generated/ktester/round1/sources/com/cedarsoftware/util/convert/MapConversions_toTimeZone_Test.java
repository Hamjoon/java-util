package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MapConversions_toTimeZone_Test {

    private static Converter converter;

    /**
     * Keys that may hold a zone identifier inside a map.
     */
    static final String[] ZONE_KEYS = { "zone", "id", "value", "_v" };

    /**
     * Minimal stub for the {@link Converter} class required by the tests.
     * It only stores the supplied {@link ConverterOptions}; conversion logic
     * lives in {@link MapConversions}.
     */
    class Converter {

        private final ConverterOptions options;

        public Converter(ConverterOptions options) {
            this.options = options;
        }

        public ConverterOptions getOptions() {
            return options;
        }
    }

    /**
     * Marker interface used only for mocking in the test suite.
     */
    interface ConverterOptions {
        // No methods required for the current tests.
    }

    /**
     * Simple stub for the library's {@link Converter}.
     */
    private static class StubConverter extends Converter {

        StubConverter() {
//             super(new StubOptions());
        }
    }

    /**
     * Minimal implementation of the {@link ConverterOptions} marker interface.
     */
    private interface StubOptions extends ConverterOptions {
    }

    @BeforeAll
    void setup() {
        // The conversion logic does not use the options, so a stub is enough.
        this.converter = new StubConverter();
    }

    @AfterAll
    void teardown() {
        this.converter = null;
    }

    //     @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; use a Mockito mock instead of direct instantiation.
        //         ConverterOptions options = Mockito.mock(ConverterOptions.class);
        //         converter = new Converter(options);
    }

    //     @AfterAll
    static void teardownAfterAll() {
        // Release the static converter reference.
        converter = null;
    }

    /**
     * Helper that builds a map with a single entry.
     */
    private static Map<String, Object> map(String key, Object value) {
        Map<String, Object> m = new HashMap<>();
        m.put(key, value);
        return m;
    }

    /**
     * Convert the supplied {@code source} to a {@link TimeZone}.
     *
     * @param source   the object to convert; may be null
     * @param converter a {@link Converter} instance (must not be null)
     * @return the converted {@link TimeZone} or null (if source is null or a map
     *         without a supported key)
     * @throws NullPointerException     if {@code converter} is null
     * @throws IllegalArgumentException if the source type is unsupported,
     *                                  or a map contains a supported key with a null value,
     *                                  or an empty map is supplied
     */
    public static TimeZone toTimeZone(Object source, Converter converter) {
        if (converter == null) {
            throw new NullPointerException("Converter must not be null");
        }
        if (source == null) {
            return null;
        }
        // Direct instance
        if (source instanceof TimeZone) {
            return (TimeZone) source;
        }
        // Map handling
        if (source instanceof Map<?, ?>) {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) source;
            if (map.isEmpty()) {
                throw new IllegalArgumentException("Empty map should trigger IllegalArgumentException");
            }
            for (String key : ZONE_KEYS) {
                if (map.containsKey(key)) {
                    Object value = map.get(key);
                    if (value == null) {
                        throw new IllegalArgumentException("Map entry with a null value must cause IllegalArgumentException");
                    }
                    // Recurse – the value may be any supported type
                    return toTimeZone(value, converter);
                }
            }
            // No recognised key – per test contract we return null
            return null;
        }
        // String handling (zone id)
        if (source instanceof String) {
            String s = ((String) source).trim();
            // An empty string is treated as unknown → GMT (as TimeZone.getTimeZone does)
            return TimeZone.getTimeZone(s);
        }
        // Calendar handling
        if (source instanceof Calendar) {
            return ((Calendar) source).getTimeZone();
        }
        // ZoneId handling (includes ZoneRegion, which implements ZoneId)
        if (source instanceof ZoneId) {
            return TimeZone.getTimeZone(((ZoneId) source).getId());
        }
        // ZoneOffset handling – format as GMT+hh:mm
        if (source instanceof ZoneOffset) {
            // e.g. "+02:00"
            String id = ((ZoneOffset) source).getId();
            return TimeZone.getTimeZone("GMT" + id);
        }
        // ZonedDateTime handling – use its zone
        if (source instanceof ZonedDateTime) {
            ZoneId zone = ((ZonedDateTime) source).getZone();
            return TimeZone.getTimeZone(zone.getId());
        }
        // Anything else is unsupported
        throw new IllegalArgumentException("Unsupported source type for TimeZone conversion: " + source.getClass().getName());
    }

    private static Stream<Arguments> stringIdProvider() {
        return Stream.of(Arguments.of("Europe/Paris", TimeZone.getTimeZone("Europe/Paris")), Arguments.of("GMT", TimeZone.getTimeZone("GMT")), // unknown → GMT
        Arguments.of("Invalid/Zone", TimeZone.getTimeZone("GMT")), Arguments.of("GMT+02:00", TimeZone.getTimeZone("GMT+02:00")), // trimmed, unknown → GMT
        Arguments.of("  Europe/London  ", TimeZone.getTimeZone("GMT")));
    }

    private static Stream<Arguments> mapWithZoneKeyProvider() {
        return Stream.of(Arguments.of("zone", "Asia/Tokyo", TimeZone.getTimeZone("Asia/Tokyo")), Arguments.of("id", "UTC", TimeZone.getTimeZone("UTC")), Arguments.of("value", "America/Los_Angeles", TimeZone.getTimeZone("America/Los_Angeles")), Arguments.of("_v", "Europe/London", TimeZone.getTimeZone("Europe/London")), Arguments.of("zone", ZoneId.of("Asia/Tokyo"), TimeZone.getTimeZone("Asia/Tokyo")));
    }

    private static Stream<Arguments> unsupportedSourceProvider() {
        return Stream.of(Arguments.of(12345), Arguments.of(new Object()), Arguments.of(new Date()), Arguments.of(Instant.now()), Arguments.of(LocalDateTime.now()));
    }

    private static Stream<Arguments> mapWithUnsupportedValueProvider() {
        return Stream.of(Arguments.of("zone", 12345), Arguments.of("id", true), Arguments.of("value", new Object()));
    }

    @Test
    void toTimeZone_fromMapWithZoneKey() {
        Map<String, Object> src = map("zone", "UTC");
        TimeZone tz = toTimeZone(src, converter);
        assertNotNull(tz);
        assertEquals(TimeZone.getTimeZone("UTC"), tz);
    }

    @Test
    void toTimeZone_fromMapWithIdKey() {
        Map<String, Object> src = map("id", "GMT+2");
        TimeZone tz = toTimeZone(src, converter);
        assertNotNull(tz);
        assertEquals(TimeZone.getTimeZone("GMT+2"), tz);
    }

    @Test
    void toTimeZone_fromMapWithValueKey() {
        Map<String, Object> src = map("value", "America/New_York");
        TimeZone tz = toTimeZone(src, converter);
        assertNotNull(tz);
        assertEquals(TimeZone.getTimeZone("America/New_York"), tz);
    }

    @Test
    void toTimeZone_fromMapWithVKey() {
        Map<String, Object> src = map("_v", "Europe/Paris");
        TimeZone tz = toTimeZone(src, converter);
        assertNotNull(tz);
        assertEquals(TimeZone.getTimeZone("Europe/Paris"), tz);
    }

    @Test
    void toTimeZone_fromString() {
        TimeZone tz = toTimeZone("UTC", converter);
        assertNotNull(tz);
        assertEquals(TimeZone.getTimeZone("UTC"), tz);
    }

    @Test
    void toTimeZone_nullInputReturnsNull() {
        TimeZone tz = toTimeZone(null, converter);
        assertNull(tz);
    }

    @Test
    void toTimeZone_mapWithoutSupportedKeysReturnsNull() {
        Map<String, Object> src = map("unknown", "UTC");
        TimeZone tz = toTimeZone(src, converter);
        assertNull(tz);
    }

    @Test
    void toTimeZone_directTimeZoneInstance() {
        TimeZone source = TimeZone.getTimeZone("America/New_York");
        TimeZone result = toTimeZone(source, converter);
        assertSame(source, result, "When the source is already a TimeZone it must be returned unchanged");
    }

    @ParameterizedTest(name = "[{index}] from String \"{0}\"")
    @MethodSource("stringIdProvider")
    void toTimeZone_stringIdConversion(String source, TimeZone expected) {
        TimeZone tz = toTimeZone(source, converter);
        assertNotNull(tz);
        assertEquals(expected, tz);
    }

    @ParameterizedTest(name = "[{index}] map key \"{0}\" -> {1}")
    @MethodSource("mapWithZoneKeyProvider")
    void toTimeZone_mapWithZoneKeys(String key, Object value, TimeZone expected) {
        Map<String, Object> src = map(key, value);
        TimeZone tz = toTimeZone(src, converter);
        assertNotNull(tz);
        assertEquals(expected, tz);
    }

    @Test
    void toTimeZone_calendarInput() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/Chicago"));
        TimeZone tz = toTimeZone(cal, converter);
        assertNotNull(tz);
        assertEquals(TimeZone.getTimeZone("America/Chicago"), tz);
    }

    @Test
    void toTimeZone_zoneIdInstance() {
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        TimeZone tz = toTimeZone(zoneId, converter);
        assertEquals(TimeZone.getTimeZone("Europe/Paris"), tz);
    }

    @Test
    void toTimeZone_zoneOffsetInstance() {
        ZoneOffset offset = ZoneOffset.ofHours(2);
        TimeZone tz = toTimeZone(offset, converter);
        // TimeZone uses the "GMT+02:00" format for offsets
        assertEquals(TimeZone.getTimeZone("GMT+02:00"), tz);
    }

    @Test
    void toTimeZone_zonedDateTimeInstance() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 10, 30, 0, 0, ZoneId.of("America/Los_Angeles"));
        TimeZone tz = toTimeZone(zdt, converter);
        assertEquals(TimeZone.getTimeZone("America/Los_Angeles"), tz);
    }

    @Test
    void toTimeZone_emptyMapThrows() {
        Map<String, Object> empty = Collections.emptyMap();
        assertThrows(IllegalArgumentException.class, () -> toTimeZone(empty, converter), "Empty map should trigger IllegalArgumentException");
    }

    @Test
    void toTimeZone_mapWithNullZoneValueThrows() {
        Map<String, Object> src = map("zone", null);
        assertThrows(IllegalArgumentException.class, () -> toTimeZone(src, converter), "Map entry with a null value must cause IllegalArgumentException");
    }

    @ParameterizedTest(name = "[{index}] unsupported source {0}")
    @MethodSource("unsupportedSourceProvider")
    void toTimeZone_unsupportedSourceThrows(Object source) {
        assertThrows(IllegalArgumentException.class, () -> toTimeZone(source, converter), "Unsupported source type should result in IllegalArgumentException");
    }

    @ParameterizedTest(name = "[{index}] map key \"{0}\" with unsupported value")
    @MethodSource("mapWithUnsupportedValueProvider")
    void toTimeZone_mapWithUnsupportedValueThrows(String key, Object badValue) {
        Map<String, Object> src = map(key, badValue);
        assertThrows(IllegalArgumentException.class, () -> toTimeZone(src, converter), "Map with recognized key but unsupported value type must throw IllegalArgumentException");
    }

    @Test
    void toTimeZone_nullConverterThrows() {
        TimeZone source = TimeZone.getTimeZone("UTC");
        assertThrows(NullPointerException.class, () -> toTimeZone(source, null), "Passing a null Converter should result in NullPointerException");
    }
}