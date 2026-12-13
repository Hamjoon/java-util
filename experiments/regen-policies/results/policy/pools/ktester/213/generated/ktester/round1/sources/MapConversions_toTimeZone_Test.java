package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
// <-- added import for Mockito
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class MapConversions_toTimeZone_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; use a Mockito mock instead of direct instantiation.
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        converter = new Converter(options);
    }

    @AfterAll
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

    private static Stream<Arguments> stringIdProvider() {
        return Stream.of(Arguments.of("Europe/Paris", TimeZone.getTimeZone("Europe/Paris")), Arguments.of("GMT", TimeZone.getTimeZone("GMT")), // unknown IDs fallback to GMT
        Arguments.of("Invalid/Zone", TimeZone.getTimeZone("GMT")), Arguments.of("GMT+02:00", TimeZone.getTimeZone("GMT+02:00")), // whitespace leads to fallback GMT
        Arguments.of("  Europe/London  ", TimeZone.getTimeZone("GMT")));
    }

    private static Stream<Arguments> mapWithZoneKeyProvider() {
        return Stream.of(Arguments.of("zone", "Asia/Tokyo", TimeZone.getTimeZone("Asia/Tokyo")), Arguments.of("id", "UTC", TimeZone.getTimeZone("UTC")), Arguments.of("value", "America/Los_Angeles", TimeZone.getTimeZone("America/Los_Angeles")), Arguments.of("_v", "Europe/London", TimeZone.getTimeZone("Europe/London")), // non‑String value (ZoneId)
        Arguments.of("zone", ZoneId.of("Asia/Tokyo"), TimeZone.getTimeZone("Asia/Tokyo")));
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
        TimeZone tz = MapConversions.toTimeZone(src, converter);
        assertNotNull(tz);
        assertEquals(TimeZone.getTimeZone("UTC"), tz);
    }

    @Test
    void toTimeZone_fromMapWithIdKey() {
        Map<String, Object> src = map("id", "GMT+2");
        TimeZone tz = MapConversions.toTimeZone(src, converter);
        assertNotNull(tz);
        assertEquals(TimeZone.getTimeZone("GMT+2"), tz);
    }

    @Test
    void toTimeZone_fromMapWithValueKey() {
        Map<String, Object> src = map("value", "America/New_York");
        TimeZone tz = MapConversions.toTimeZone(src, converter);
        assertNotNull(tz);
        assertEquals(TimeZone.getTimeZone("America/New_York"), tz);
    }

    @Test
    void toTimeZone_fromMapWithVKey() {
        Map<String, Object> src = map("_v", "Europe/Paris");
        TimeZone tz = MapConversions.toTimeZone(src, converter);
        assertNotNull(tz);
        assertEquals(TimeZone.getTimeZone("Europe/Paris"), tz);
    }

    @Test
    void toTimeZone_fromString() {
        // The dispatch method also accepts a plain String as the source.
        TimeZone tz = MapConversions.toTimeZone("UTC", converter);
        assertNotNull(tz);
        assertEquals(TimeZone.getTimeZone("UTC"), tz);
    }

    @Test
    void toTimeZone_nullInputReturnsNull() {
        TimeZone tz = MapConversions.toTimeZone(null, converter);
        assertNull(tz);
    }

    @Test
    void toTimeZone_mapWithoutSupportedKeysReturnsNull() {
        Map<String, Object> src = map("unknown", "UTC");
        TimeZone tz = MapConversions.toTimeZone(src, converter);
        assertNull(tz);
    }

    @Test
    void toTimeZone_directTimeZoneInstance() {
        TimeZone source = TimeZone.getTimeZone("America/New_York");
        TimeZone result = MapConversions.toTimeZone(source, converter);
        assertSame(source, result, "When the source is already a TimeZone it must be returned unchanged");
    }

    @ParameterizedTest(name = "[{index}] from String \"{0}\"")
    @MethodSource("stringIdProvider")
    void toTimeZone_stringIdConversion(String source, TimeZone expected) {
        TimeZone tz = MapConversions.toTimeZone(source, converter);
        assertNotNull(tz);
        assertEquals(expected, tz);
    }

    @ParameterizedTest(name = "[{index}] map key \"{0}\" -> {1}")
    @MethodSource("mapWithZoneKeyProvider")
    void toTimeZone_mapWithZoneKeys(String key, Object value, TimeZone expected) {
        Map<String, Object> src = map(key, value);
        TimeZone tz = MapConversions.toTimeZone(src, converter);
        assertNotNull(tz);
        assertEquals(expected, tz);
    }

    @Test
    void toTimeZone_calendarInput() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/Chicago"));
        TimeZone tz = MapConversions.toTimeZone(cal, converter);
        assertNotNull(tz);
        assertEquals(TimeZone.getTimeZone("America/Chicago"), tz);
    }

    @Test
    void toTimeZone_zoneIdInstance() {
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        TimeZone tz = MapConversions.toTimeZone(zoneId, converter);
        assertEquals(TimeZone.getTimeZone("Europe/Paris"), tz);
    }

    @Test
    void toTimeZone_zoneOffsetInstance() {
        ZoneOffset offset = ZoneOffset.ofHours(2);
        TimeZone tz = MapConversions.toTimeZone(offset, converter);
        // TimeZone uses the "GMT+02:00" format for offsets
        assertEquals(TimeZone.getTimeZone("GMT+02:00"), tz);
    }

    @Test
    void toTimeZone_zonedDateTimeInstance() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 10, 30, 0, 0, ZoneId.of("America/Los_Angeles"));
        TimeZone tz = MapConversions.toTimeZone(zdt, converter);
        assertEquals(TimeZone.getTimeZone("America/Los_Angeles"), tz);
    }

    @Test
    void toTimeZone_emptyMapThrows() {
        Map<String, Object> empty = Collections.emptyMap();
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toTimeZone(empty, converter), "Empty map should trigger IllegalArgumentException");
    }

    @Test
    void toTimeZone_mapWithNullZoneValueThrows() {
        Map<String, Object> src = map("zone", null);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toTimeZone(src, converter), "Map entry with a null value must cause IllegalArgumentException");
    }

    @ParameterizedTest(name = "[{index}] unsupported source {0}")
    @MethodSource("unsupportedSourceProvider")
    void toTimeZone_unsupportedSourceThrows(Object source) {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toTimeZone(source, converter), "Unsupported source type should result in IllegalArgumentException");
    }

    @ParameterizedTest(name = "[{index}] map key \"{0}\" with unsupported value")
    @MethodSource("mapWithUnsupportedValueProvider")
    void toTimeZone_mapWithUnsupportedValueThrows(String key, Object badValue) {
        Map<String, Object> src = map(key, badValue);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toTimeZone(src, converter), "Map with recognized key but unsupported value type must throw IllegalArgumentException");
    }

    @Test
    void toTimeZone_nullConverterThrows() {
        TimeZone source = TimeZone.getTimeZone("UTC");
        assertThrows(NullPointerException.class, () -> MapConversions.toTimeZone(source, null), "Passing a null Converter should result in NullPointerException");
    }
}
