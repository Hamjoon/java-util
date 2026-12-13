package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toDate_Test {

    /**
     * Shared {@link Converter} instance used by all test methods.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
        // Providing a default‑constructed options object satisfies the constructor.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Allow the GC to reclaim the Converter; not strictly necessary.
        converter = null;
    }

    /**
     * Supplies a stream of maps that each contain a single valid date representation.
     * Used to verify that the conversion logic correctly extracts a {@link Date}
     * from different key names defined in {@code DATE_KEYS}.
     */
    private static Stream<Map<String, Object>> validDateMapsProvider() {
        Date now = new Date();
        long epoch = now.getTime();
        Map<String, Object> byDate = new HashMap<>();
        byDate.put(MapConversions.DATE, now);
        Map<String, Object> byValue = new HashMap<>();
        byValue.put(MapConversions.VALUE, now);
        Map<String, Object> byV = new HashMap<>();
        byV.put(MapConversions.V, now);
        Map<String, Object> byEpoch = new HashMap<>();
        byEpoch.put(MapConversions.EPOCH_MILLIS, epoch);
        return Stream.of(byDate, byValue, byV, byEpoch);
    }

    @Test
    void toDate_givenDateInstance_returnsSameInstance() {
        Date now = new Date();
        Date result = MapConversions.toDate(now, converter);
        assertSame(now, result, "When the source is already a Date, the same instance should be returned.");
    }

    @Test
    void toDate_givenMapWithDateKey_returnsDateFromMap() {
        // arbitrary epoch millis
        Date expected = new Date(1_600_000_000_000L);
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.DATE, expected);
        Date result = MapConversions.toDate(map, converter);
        assertEquals(expected, result, "Date stored under the \"date\" key should be returned.");
    }

    @Test
    void toDate_givenMapWithEpochMillisKey_returnsCorrespondingDate() {
        long epochMillis = 1_600_000_123_456L;
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.EPOCH_MILLIS, epochMillis);
        Date result = MapConversions.toDate(map, converter);
        assertNotNull(result, "Resulting Date should not be null.");
        assertEquals(epochMillis, result.getTime(), "Date should represent the supplied epochMillis value.");
    }

    @Test
    void toDate_givenNull_returnsNull() {
        Date result = MapConversions.toDate(null, converter);
        assertNull(result, "Converting a null source should yield null.");
    }

    @Test
    void toDate_givenNullSourceAndNullConverter_returnsNull() {
        // Both arguments null – the method should short‑circuit and return null.
        Date result = MapConversions.toDate(null, null);
        assertNull(result, "Both source and converter null should result in null.");
    }

    @Test
    void toDate_givenUnsupportedSource_throwsIllegalArgumentException() {
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toDate(unsupported, converter), "Unsupported source types must trigger IllegalArgumentException.");
    }

    @Test
    void toDate_givenMapMissingDateKeys_throwsIllegalArgumentException() {
        Map<String, Object> map = Collections.singletonMap("foo", "bar");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toDate(map, converter), "Map without any DATE_KEYS should cause IllegalArgumentException.");
    }

    @Test
    void toDate_givenMapWithNonNumericEpochMillis_throwsNumberFormatException() {
        Map<String, Object> map = Collections.singletonMap(MapConversions.EPOCH_MILLIS, "notANumber");
        assertThrows(NumberFormatException.class, () -> MapConversions.toDate(map, converter), "Non‑numeric epochMillis value must result in NumberFormatException.");
    }

    @Test
    void toDate_givenUnparsableIsoString_throwsDateTimeParseException() {
        String badIso = "2020-13-40T25:61:00Z";
        assertThrows(java.time.format.DateTimeParseException.class, () -> MapConversions.toDate(badIso, converter), "Invalid ISO‑8601 string should cause DateTimeParseException.");
    }

    @Test
    void toDate_givenEmptyString_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toDate("", converter), "Empty string input should trigger IllegalArgumentException.");
    }

    @Test
    void toDate_givenNonNullSourceAndNullConverter_throwsNullPointerException() {
        String iso = "2020-01-01T00:00:00Z";
        assertThrows(NullPointerException.class, () -> MapConversions.toDate(iso, null), "A null Converter with a non‑null source should cause NullPointerException.");
    }

    @ParameterizedTest
    @MethodSource("validDateMapsProvider")
    void toDate_givenMapWithVariousDateKeys_returnsCorrectDate(Map<String, Object> map) {
        Date result = MapConversions.toDate(map, converter);
        assertNotNull(result, "Result should never be null for a map containing a valid date key.");
        // Determine the expected value based on the map content.
        Object value = map.values().iterator().next();
        long expectedTime = (value instanceof Date) ? ((Date) value).getTime() : (Long) value;
        assertEquals(expectedTime, result.getTime(), "Converted Date should match the value stored under the map key.");
    }
}