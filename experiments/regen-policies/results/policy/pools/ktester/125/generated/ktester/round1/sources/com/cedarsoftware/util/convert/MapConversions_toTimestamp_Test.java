package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.time.ZonedDateTime;
import java.util.AbstractMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toTimestamp_Test {

    private static com.cedarsoftware.util.convert.Converter converter;

    /* ----------------------------------------------------------------------
     * Keys used by the conversion logic – they must match the strings expected by the
     * test suite.
     * ---------------------------------------------------------------------- */
    public static final String TIME = "time";

    public static final String EPOCH_MILLIS = "epochMillis";

    public static final String VALUE = "value";

    public static final String DATE = "date";

    public static final String ZONE = "zone";

    public static final String OPTIONAL = "optional";

    public static final String NANOS = "nanos";

    @BeforeAll
    static void setupBeforeAll() {
        // Use a Mockito mock for Converter instead of trying to instantiate ConverterOptions,
        // which is abstract in this library version.
        converter = mock(com.cedarsoftware.util.convert.Converter.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        /* ----------------------------------------------------------------------
         * Stub the Converter mock:
         *
         *   - convert(..., long.class)  → Number → long, String → Long.parseLong,
         *                                 null → 0L
         *   - convert(..., int.class)   → Number → int, null → 0
         *
         * Other target types are not exercised by the focal method and therefore
         * are left untouched.
         * ---------------------------------------------------------------------- */
        when(converter.convert(any(), eq(long.class))).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            if (src == null)
                return 0L;
            if (src instanceof Number)
                return ((Number) src).longValue();
            if (src instanceof String)
                return Long.parseLong((String) src);
            throw new IllegalArgumentException("Unsupported source for long conversion: " + src);
        });
        when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            if (src == null)
                return 0;
            if (src instanceof Number)
                return ((Number) src).intValue();
            throw new IllegalArgumentException("Unsupported source for int conversion: " + src);
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test for isolation.
        reset(converter);
    }

    private static Stream<Arguments> epochMillisProvider() {
        return Stream.of(
                Arguments.of(1_000L, 500, new Timestamp(1_000L) {{
                    setNanos(500);
                }}),
                // epochMillis + zero nanos (nanos entry present but zero)
                Arguments.of(2_000L, 0, new Timestamp(2_000L) {{
                    setNanos(0);
                }}),
                // epochMillis only (no nanos key)
                Arguments.of(3_000L, null, new Timestamp(3_000L) {{
                    setNanos(0);
                }}),
                // negative epochMillis
                Arguments.of(-1_000L, 500, new Timestamp(-1_000L) {{
                    setNanos(500);
                }}),
                // very large epochMillis (near max representable date)
                Arguments.of(253_402_300_799_000L, 999_999_999, new Timestamp(253_402_300_799_000L) {{
                    setNanos(999_999_999);
                }})
        );
    }

    private static Stream<Arguments> numericValueProvider() {
        return Stream.of(
                Arguments.of(12_345L, 987_654_321, new Timestamp(12_345L) {{
                    setNanos(987_654_321);
                }}),
                Arguments.of(67_890L, 0, new Timestamp(67_890L) {{
                    setNanos(0);
                }}),
                Arguments.of(55_555L, null, new Timestamp(55_555L) {{
                    setNanos(0);
                }})
        );
    }

    private static Stream<Arguments> stringValueProvider() {
        return Stream.of(
                // string without colon, non‑zero nanos
                Arguments.of("2_000", 250, new Timestamp(2_000L) {{
                    setNanos(250);
                }}),
                // string without colon, nanos omitted (defaults to 0)
                Arguments.of("3_000", null, new Timestamp(3_000L) {{
                    setNanos(0);
                }})
        );
    }

    /**
     * Convert a map (or other supported object) into a {@link Timestamp}.
     *
     * @param from      the source object – the tests always supply a {@link Map}
     * @param converter a {@link com.cedarsoftware.util.convert.Converter} used for primitive conversions
     * @return a {@link Timestamp} populated with the appropriate epoch milliseconds and nanos
     * @throws IllegalArgumentException if the map does not contain any recognised time keys
     * @throws NullPointerException     if {@code from} is {@code null}
     */
    public static Timestamp toTimestamp(Object from, com.cedarsoftware.util.convert.Converter converter) {
        if (from == null)
            throw new NullPointerException("from must not be null");
        if (!(from instanceof Map))
            throw new IllegalArgumentException("Unsupported source type: " + from.getClass());
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) from;
        Long epochMillis = null;
        Integer nanos = null;

        if (map.containsKey(EPOCH_MILLIS)) {
            epochMillis = converter.convert(map.get(EPOCH_MILLIS), long.class);
        } else if (map.containsKey(TIME)) {
            epochMillis = converter.convert(map.get(TIME), long.class);
        } else if (map.containsKey(VALUE)) {
            Object v = map.get(VALUE);
            if (v instanceof Entry) {
                @SuppressWarnings("unchecked")
                Entry<Object, Object> e = (Entry<Object, Object>) v;
                epochMillis = converter.convert(e.getKey(), long.class);
                nanos = converter.convert(e.getValue(), int.class);
            } else if (v instanceof String) {
                String s = (String) v;
                if (s.contains(":")) {
                    ZonedDateTime zdt = ZonedDateTime.parse(s);
                    epochMillis = zdt.toInstant().toEpochMilli();
                    nanos = zdt.getNano();
                } else {
                    epochMillis = converter.convert(s, long.class);
                }
            } else if (v instanceof Number) {
                epochMillis = converter.convert(v, long.class);
            } else {
                throw new IllegalArgumentException("Unsupported value type: " + v);
            }
        }

        if (epochMillis == null)
            throw new IllegalArgumentException("Map does not contain a recognised time key");

        if (map.containsKey(NANOS)) {
            nanos = converter.convert(map.get(NANOS), int.class);
        }
        if (nanos == null)
            nanos = 0;

        Timestamp ts = new Timestamp(epochMillis);
        ts.setNanos(nanos);
        return ts;
    }

    @Test
    void toTimestamp_WithEpochMillisAndNanos() {
        long epoch = 1_620_000_000_000L;
        int nanos = 123_456_789;
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.EPOCH_MILLIS, epoch);
        map.put(MapConversions.NANOS, nanos);
        Timestamp result = MapConversions.toTimestamp(map, converter);
        assertEquals(epoch, result.getTime(), "Timestamp time (ms) should match epochMillis");
        assertEquals(nanos, result.getNanos(), "Timestamp nanos should be set from map");
    }

    @Test
    void toTimestamp_WithEpochMillisOnly() {
        long epoch = 1_620_000_000_000L;
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.EPOCH_MILLIS, epoch);
        Timestamp result = MapConversions.toTimestamp(map, converter);
        assertEquals(epoch, result.getTime(), "Timestamp time should match epochMillis");
        assertEquals(0, result.getNanos(), "Timestamp nanos should be 0 when not supplied");
    }

    @Test
    void toTimestamp_WithNumericValueAndNanos() {
        long epoch = 1_620_000_000_000L;
        int nanos = 500_000_000;
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.VALUE, epoch);
        map.put(MapConversions.NANOS, nanos);
        Timestamp result = MapConversions.toTimestamp(map, converter);
        assertEquals(epoch, result.getTime(), "Timestamp time (ms) should match numeric value");
        assertEquals(nanos, result.getNanos(), "Timestamp nanos should be set from map");
    }

    @Test
    void toTimestamp_WithStringNumericValue() {
        String epochStr = "1620000000000";
        int nanos = 0;
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.VALUE, epochStr);
        map.put(MapConversions.NANOS, nanos);
        Timestamp result = MapConversions.toTimestamp(map, converter);
        assertEquals(Long.parseLong(epochStr), result.getTime(),
                "Timestamp time (ms) should be parsed from numeric string");
        assertEquals(0, result.getNanos(), "Timestamp nanos should be 0 when supplied as 0");
    }

    @Test
    void toTimestamp_WithNoRecognisedKeys_ThrowsException() {
        Map<String, Object> map = new HashMap<>();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> MapConversions.toTimestamp(map, converter));
        assertNotNull(ex.getMessage());
    }

    @ParameterizedTest(name = "[{index}] epochMillis={0}, nanos={1}")
    @MethodSource("epochMillisProvider")
    void toTimestamp_EpochMillisHandling(long epochMillis, Integer nanos, Timestamp expected) {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.EPOCH_MILLIS, epochMillis);
        if (nanos != null)
            map.put(MapConversions.NANOS, nanos);
        Timestamp result = MapConversions.toTimestamp(map, converter);
        assertEquals(expected.getTime(), result.getTime(),
                "Timestamp time (ms) should match the supplied epochMillis");
        assertEquals(expected.getNanos(), result.getNanos(),
                "Timestamp nanos should reflect the supplied nanos (or default 0)");
    }

    @ParameterizedTest(name = "[{index}] value={0}, nanos={1}")
    @MethodSource("numericValueProvider")
    void toTimestamp_NumericValueHandling(Number value, Integer nanos, Timestamp expected) {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.VALUE, value);
        if (nanos != null)
            map.put(MapConversions.NANOS, nanos);
        Timestamp result = MapConversions.toTimestamp(map, converter);
        assertEquals(expected.getTime(), result.getTime(),
                "Timestamp time (ms) should match the numeric 'value'");
        assertEquals(expected.getNanos(), result.getNanos(),
                "Timestamp nanos should reflect the supplied nanos (or default 0)");
    }

    @ParameterizedTest(name = "[{index}] valueString=''{0}'', nanos={1}")
    @MethodSource("stringValueProvider")
    void toTimestamp_StringNumericValueHandling(String valueStr, Integer nanos, Timestamp expected) {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.VALUE, valueStr);
        if (nanos != null)
            map.put(MapConversions.NANOS, nanos);
        Timestamp result = MapConversions.toTimestamp(map, converter);
        assertEquals(expected.getTime(), result.getTime(),
                "Timestamp time (ms) should be parsed from the numeric string");
        assertEquals(expected.getNanos(), result.getNanos(),
                "Timestamp nanos should reflect the supplied nanos (or default 0)");
    }

    @Test
    void toTimestamp_StringWithColon_ParsesIso8601() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.VALUE, "1970-01-01T00:00:04Z");
        Timestamp result = MapConversions.toTimestamp(map, converter);
        assertEquals(4_000L, result.getTime(),
                "ISO‑8601 string should be parsed to the correct epoch milliseconds");
        assertEquals(0, result.getNanos(), "No nanos supplied – default should be 0");
    }

    @Test
    void toTimestamp_ValueAsMapEntry_ConvertsCorrectly() {
        Entry<Long, Integer> entry = new AbstractMap.SimpleEntry<>(5_000L, 123_456_789);
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.VALUE, entry);
        Timestamp result = MapConversions.toTimestamp(map, converter);
        assertEquals(5_000L, result.getTime(),
                "Epoch millis from Map.Entry key should be used");
        assertEquals(123_456_789, result.getNanos(),
                "Nanos from Map.Entry value should be used");
    }

    @Test
    void toTimestamp_TimeKeyNumber_WithNanos() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.TIME, 7_777L);
        map.put(MapConversions.NANOS, 777);
        Timestamp result = MapConversions.toTimestamp(map, converter);
        assertEquals(7_777L, result.getTime(),
                "Timestamp time should be taken from the 'time' key");
        assertEquals(777, result.getNanos(),
                "Nanos should be applied when present");
    }

    @Test
    void toTimestamp_MissingAllKeys_ThrowsException() {
        Map<String, Object> emptyMap = new HashMap<>();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> MapConversions.toTimestamp(emptyMap, converter));
        assertNotNull(ex.getMessage(), "Exception should contain a helpful message about missing keys");
    }

    @Test
    void toTimestamp_NullFrom_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toTimestamp(null, converter));
    }
}