package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;

class MapConversions_toZoneOffset_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; use an anonymous concrete subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    /**
     * Creates a {@link Calendar} whose {@code timeZone} field is {@code null}.
     */
    private static Calendar createCalendarWithNullTimeZone() {
        Calendar cal = Calendar.getInstance();
        try {
            Field tzField = Calendar.class.getDeclaredField("timeZone");
            tzField.setAccessible(true);
            tzField.set(cal, null);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Unable to nullify Calendar.timeZone", e);
        }
        return cal;
    }

    /**
     * Simple wrapper to build a map with a single entry.
     */
    private static Map<String, Object> mapOf(String key, Object value) {
        Map<String, Object> map = new HashMap<>(1);
        map.put(key, value);
        return map;
    }

    private static Stream<Arguments> validStringProvider() {
        return Stream.of(Arguments.of("+02:00", ZoneOffset.ofHours(2)), Arguments.of("-03:30", ZoneOffset.ofHoursMinutes(-3, -30)), Arguments.of("Z", ZoneOffset.UTC), Arguments.of("+02", ZoneOffset.ofHours(2)), Arguments.of("-00:00", ZoneOffset.UTC));
    }

    private static Stream<Arguments> invalidStringProvider() {
        return Stream.of(Arguments.of("invalid-offset", IllegalArgumentException.class), Arguments.of("+25:00", DateTimeException.class), Arguments.of("-03:61", DateTimeException.class), Arguments.of("+01:00:30", DateTimeException.class), Arguments.of("-05:15:45", DateTimeException.class), Arguments.of("+19:00", DateTimeException.class), Arguments.of("-19:30", DateTimeException.class), Arguments.of("+02:60", DateTimeException.class), Arguments.of("-04:99", DateTimeException.class));
    }

    private static Stream<Arguments> validMapProvider() {
        return Stream.of(Arguments.of(mapOf("zoneOffset", "+01:15"), ZoneOffset.ofHoursMinutes(1, 15)), Arguments.of(mapOf("value", "-04:45"), ZoneOffset.ofHoursMinutes(-4, -45)), Arguments.of(mapOf("_v", "+00:30"), ZoneOffset.ofHoursMinutes(0, 30)), // integer seconds (value key)
        Arguments.of(mapOf("value", 5400), ZoneOffset.ofHoursMinutes(1, 30)), // map value already a ZoneOffset
        Arguments.of(mapOf("zoneOffset", ZoneOffset.ofHoursMinutes(3, 45)), ZoneOffset.ofHoursMinutes(3, 45)), Arguments.of(mapOf("_v", ZoneOffset.ofHours(-1)), ZoneOffset.ofHours(-1)));
    }

    private static Stream<Arguments> invalidMapProvider() {
        return Stream.of(// map missing recognised keys
        Arguments.of(mapOf("unknown", "+01:00"), IllegalArgumentException.class), // empty map
        Arguments.of(new HashMap<>(), IllegalArgumentException.class), // recognised key but null value
        Arguments.of(mapOf("value", null), NullPointerException.class), // unsupported value type (Boolean)
        Arguments.of(mapOf("value", true), IllegalArgumentException.class), // numeric Long that cannot be interpreted as seconds
        Arguments.of(mapOf("zoneOffset", 12345L), IllegalArgumentException.class), // malformed string value
        Arguments.of(mapOf("zoneOffset", "-03:61"), DateTimeException.class), Arguments.of(mapOf("_v", "+25:00"), DateTimeException.class));
    }

    private static Stream<Arguments> unsupportedSourceProvider() {
        return Stream.of(// Integer
        Arguments.of(12345, IllegalArgumentException.class), // ZoneId not a ZoneOffset
        Arguments.of(ZoneId.of("America/New_York"), IllegalArgumentException.class));
    }

    @Test
    void shouldReturnSameInstanceWhenSourceIsAlreadyZoneOffset() {
        // +02:30
        ZoneOffset expected = ZoneOffset.ofHoursMinutes(2, 30);
        ZoneOffset actual = MapConversions.toZoneOffset(expected, converter);
        assertSame(expected, actual, "When the source object is already a ZoneOffset it should be returned unchanged");
    }

    @Test
    void shouldParseStringFromZoneOffsetKey() {
        Map<String, Object> map = new HashMap<>();
        map.put("zoneOffset", "+01:45");
        ZoneOffset result = MapConversions.toZoneOffset(map, converter);
        assertEquals(ZoneOffset.ofHoursMinutes(1, 45), result);
    }

    @Test
    void shouldParseStringFromValueKey() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "-04:00");
        ZoneOffset result = MapConversions.toZoneOffset(map, converter);
        assertEquals(ZoneOffset.ofHours(-4), result);
    }

    @Test
    void shouldParseStringFromVKey() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", "+00:00");
        ZoneOffset result = MapConversions.toZoneOffset(map, converter);
        assertEquals(ZoneOffset.UTC, result);
    }

    @Test
    void shouldConvertIntegerSecondsFromValueKey() {
        Map<String, Object> map = new HashMap<>();
        // 5400 seconds = +01:30
        map.put("value", 5400);
        ZoneOffset result = MapConversions.toZoneOffset(map, converter);
        assertEquals(ZoneOffset.ofHoursMinutes(1, 30), result);
    }

    @Test
    void shouldReturnNullWhenSourceIsNull() {
        ZoneOffset result = MapConversions.toZoneOffset(null, converter);
        assertNull(result, "Null source should produce a null ZoneOffset");
    }

    @Test
    void shouldThrowExceptionForInvalidString() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "invalid-offset");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toZoneOffset(map, converter), "An invalid offset string should cause IllegalArgumentException");
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "{index} => input=''{0}'', expected={1}")
    @MethodSource("validStringProvider")
    void shouldParseValidString(String input, ZoneOffset expected) {
        ZoneOffset result = MapConversions.toZoneOffset(input, converter);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "{index} => input=''{0}'' throws {1}")
    @MethodSource("invalidStringProvider")
    void shouldThrowOnInvalidString(String input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toZoneOffset(input, converter));
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "{index} => map={0}, expected={1}")
    @MethodSource("validMapProvider")
    void shouldParseMapWithAlias(Map<String, Object> map, ZoneOffset expected) {
        ZoneOffset result = MapConversions.toZoneOffset(map, converter);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "{index} => map={0} throws {1}")
    @MethodSource("invalidMapProvider")
    void shouldThrowOnInvalidMap(Map<String, Object> map, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toZoneOffset(map, converter));
    }

    // ----------------------------------------------------------------------
    @Test
    void shouldConvertFromTimeZone() {
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        ZoneOffset result = MapConversions.toZoneOffset(tz, converter);
        assertEquals(ZoneOffset.ofHours(2), result);
    }

    @Test
    void shouldConvertFromCalendar() {
        TimeZone tz = TimeZone.getTimeZone("UTC-05:00");
        Calendar cal = Calendar.getInstance(tz);
        ZoneOffset result = MapConversions.toZoneOffset(cal, converter);
        assertEquals(ZoneOffset.ofHours(-5), result);
    }

    @Test
    void shouldThrowWhenCalendarHasNullTimeZone() {
        Calendar cal = createCalendarWithNullTimeZone();
        assertThrows(NullPointerException.class, () -> MapConversions.toZoneOffset(cal, converter));
    }

    @Test
    void shouldThrowWhenConverterIsNull() {
        assertThrows(NullPointerException.class, () -> MapConversions.toZoneOffset("+01:00", null), "A null Converter argument must cause NullPointerException");
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "{index} => source={0} throws {1}")
    @MethodSource("unsupportedSourceProvider")
    void shouldThrowOnUnsupportedSource(Object source, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toZoneOffset(source, converter));
    }
}
