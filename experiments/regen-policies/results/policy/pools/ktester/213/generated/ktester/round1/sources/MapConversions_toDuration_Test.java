package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

class MapConversions_toDuration_Test {

    /**
     * The {@link Converter} used for all test cases.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter can be instantiated with its default constructor.
        // (ConverterOptions is abstract and cannot be instantiated directly.)
//         converter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the test tidy.
        converter = null;
    }

    @Test
    void toDuration_usesDurationKey_StringValue() {
        // GIVEN – a map containing the ISO‑8601 duration string under the primary key "duration"
        Map<String, Object> source = new HashMap<>();
        // 1 hour 30 minutes
        source.put(MapConversions.DURATION, "PT1H30M");
        // WHEN – the conversion is performed
        Duration result = MapConversions.toDuration(source, converter);
        // THEN – the expected Duration instance is returned
        Duration expected = Duration.ofHours(1).plusMinutes(30);
        assertEquals(expected, result);
    }

    @Test
    void toDuration_usesValueKey_NumberValue() {
        // GIVEN – a map containing a numeric value (seconds) under the secondary key "value"
        Map<String, Object> source = new HashMap<>();
        // 90 seconds
        source.put(MapConversions.VALUE, 90L);
        // WHEN – the conversion is performed
        Duration result = MapConversions.toDuration(source, converter);
        // THEN – the numeric value is interpreted as seconds
        Duration expected = Duration.ofSeconds(90);
        assertEquals(expected, result);
    }

    @Test
    void toDuration_missingKeys_returnsNull() {
        // GIVEN – a map that does not contain any of the recognised duration keys
        Map<String, Object> source = new HashMap<>();
        source.put("unrelated", "data");
        // WHEN – the conversion is performed
        Duration result = MapConversions.toDuration(source, converter);
        // THEN – the method should return null (dispatch falls back to null)
        assertNull(result);
    }

    @Test
    void toDuration_fromDurationObject() {
        // GIVEN – a Duration instance as the source
        Duration source = Duration.ofMinutes(2);
        // WHEN
        Duration result = MapConversions.toDuration(source, converter);
        // THEN – the same instance should be returned (no conversion)
        assertSame(source, result);
    }

    @Test
    void toDuration_fromStringISO() {
        // GIVEN – an ISO‑8601 duration string
        String source = "PT15M";
        // WHEN
        Duration result = MapConversions.toDuration(source, converter);
        // THEN
        assertEquals(Duration.ofMinutes(15), result);
    }

    @Test
    void toDuration_fromNumberSeconds() {
        // GIVEN – a numeric value interpreted as seconds
        Long source = 30L;
        // WHEN
        Duration result = MapConversions.toDuration(source, converter);
        // THEN
        assertEquals(Duration.ofSeconds(30), result);
    }

    @Test
    void toDuration_fromMapDurationKey() {
        // GIVEN – a map with the primary key "duration" holding an ISO‑8601 string
        Map<String, Object> source = Map.of("duration", "PT1H");
        // WHEN
        Duration result = MapConversions.toDuration(source, converter);
        // THEN
        assertEquals(Duration.ofHours(1), result);
    }

    @Test
    void toDuration_fromMapValueKeyNumber() {
        // GIVEN – a map with the secondary key "value" holding a numeric value
        Map<String, Object> source = Map.of("value", 45);
        // WHEN
        Duration result = MapConversions.toDuration(source, converter);
        // THEN
        assertEquals(Duration.ofSeconds(45), result);
    }

    @Test
    void toDuration_keyPriority() {
        // GIVEN – both keys present; "duration" should win over "value"
        Map<String, Object> source = Map.of("duration", "PT2H", "value", "PT3H");
        // WHEN
        Duration result = MapConversions.toDuration(source, converter);
        // THEN
        assertEquals(Duration.ofHours(2), result);
    }

    @Test
    void toDuration_fallbackWhenNull() {
        // GIVEN – "duration" key exists but is null; fallback to "value"
        Map<String, Object> source = new HashMap<>();
        source.put("duration", null);
        source.put("value", "PT5M");
        // WHEN
        Duration result = MapConversions.toDuration(source, converter);
        // THEN
        assertEquals(Duration.ofMinutes(5), result);
    }

    @Test
    void toDuration_nullInput() {
        // GIVEN – a null source
        Object source = null;
        // WHEN
        Duration result = MapConversions.toDuration(source, converter);
        // THEN
        assertNull(result);
    }

    @Test
    void toDuration_invalidString() {
        // GIVEN – a non‑parsable string
        String source = "not-a-duration";
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toDuration(source, converter));
    }

    @Test
    void toDuration_unsupportedType() {
        // GIVEN – a Boolean which cannot be converted to Duration
        Boolean source = true;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toDuration(source, converter));
    }

    @Test
    void toDuration_nullConverter() {
        // GIVEN – a valid Duration source but a null Converter
        Duration source = Duration.ofSeconds(10);
        Converter nullConverter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MapConversions.toDuration(source, nullConverter));
    }

    @Test
    void toDuration_mapBooleanValue() {
        // GIVEN – a map where the "duration" key holds a Boolean
        Map<String, Object> source = Map.of("duration", true);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toDuration(source, converter));
    }

    @Test
    void toDuration_mapListValue() {
        // GIVEN – a map where the "value" key holds a List (unsupported)
        Map<String, Object> source = Map.of("value", List.of(1, 2, 3));
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toDuration(source, converter));
    }

    @Test
    void toDuration_emptyString() {
        // GIVEN – an empty string
        String source = "";
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toDuration(source, converter));
    }

    @Test
    void toDuration_whitespaceString() {
        // GIVEN – a string containing only whitespace
        String source = "   ";
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toDuration(source, converter));
    }

    @Test
    void toDuration_nanNumber() {
        // GIVEN – Double.NaN as the source
        Double source = Double.NaN;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toDuration(source, converter));
    }

    @Test
    void toDuration_infiniteNumber() {
        // GIVEN – Double.POSITIVE_INFINITY as the source
        Double source = Double.POSITIVE_INFINITY;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toDuration(source, converter));
    }
}