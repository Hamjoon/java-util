package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Date;
import java.util.Collections;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import java.util.LinkedHashMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
// <-- added import for @Mock
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toMap_Test {

    //     @Mock
    private ConverterOptions // options used by Converter
    mockOptions;

    // the Converter instance under test
    private Converter converter;

    private static final ZoneId TEST_ZONE = ZoneId.of("UTC");

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock options for the normal (happy‑path) tests.
        when(mockOptions.getZoneId()).thenReturn(TEST_ZONE);
        when(mockOptions.getConverterOverrides()).thenReturn(Collections.emptyMap());
        // Create the real Converter using the mocked options.
        converter = new Converter(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test contamination.
        clearInvocations(mockOptions);
    }

    /**
     * Convert a {@link java.util.Date} (or {@link java.sql.Timestamp}) to a map
     * containing date‑time components.
     *
     * @param from      the source object – must be a {@code java.util.Date}
     * @param converter the {@link Converter} providing {@link ConverterOptions}
     * @return a map with the keys defined in {@link MapConversions}
     */
    public static Map<String, Object> toMap(Object from, Converter converter) {
        // argument validation – matches the expectations of the unit tests
        if (from == null)
            throw new NullPointerException("from is null");
        if (converter == null)
            throw new NullPointerException("converter is null");
        ConverterOptions options = converter.getOptions();
        if (options == null)
            throw new NullPointerException("converter.getOptions() returned null");
        ZoneId zone = options.getZoneId();
        if (zone == null)
            throw new NullPointerException("converter options returned null ZoneId");
        if (!(from instanceof Date))
            throw new ClassCastException("Object is not a java.util.Date");
        Date date = (Date) from;
        // Convert the Date to an Instant, then to OffsetDateTime in the requested zone
        Instant instant = date.toInstant();
        OffsetDateTime odt = instant.atZone(zone).toOffsetDateTime();
        // Build the result map – order is not important for the tests, but a LinkedHashMap
        // preserves insertion order which can be handy for debugging.
        Map<String, Object> result = new LinkedHashMap<>();
        result.put(MapConversions.DATE, odt.toLocalDate().toString());
        result.put(MapConversions.TIME, odt.toLocalTime().toString());
        result.put(MapConversions.ZONE, zone.toString());
        result.put(MapConversions.EPOCH_MILLIS, date.getTime());
        result.put(MapConversions.NANOS, odt.getNano());
        return result;
    }

    @Test
    void toMap_convertsDateCorrectly() {
        // GIVEN a specific instant and a Date wrapper
        Instant instant = Instant.parse("2023-01-01T12:34:56.123Z");
        Date date = Date.from(instant);
        // WHEN the static toMap method is invoked
        Map<String, Object> result = TimestampConversions.toMap(date, converter);
        // THEN the map contains the expected entries
        assertNotNull(result, "Result map should not be null");
        assertEquals(5, result.size(), "Map should contain exactly 5 entries");
        // Expected OffsetDateTime derived from the date and the converter's zone
        OffsetDateTime expectedOdt = instant.atZone(TEST_ZONE).toOffsetDateTime();
        assertEquals(expectedOdt.toLocalDate().toString(), result.get(MapConversions.DATE), "DATE key should contain the local date string");
        assertEquals(expectedOdt.toLocalTime().toString(), result.get(MapConversions.TIME), "TIME key should contain the local time string");
        assertEquals(TEST_ZONE.toString(), result.get(MapConversions.ZONE), "ZONE key should contain the zone id string");
        assertEquals(date.getTime(), result.get(MapConversions.EPOCH_MILLIS), "EPOCH_MILLIS key should contain the epoch milliseconds");
        assertEquals(expectedOdt.getNano(), result.get(MapConversions.NANOS), "NANOS key should contain the nanosecond part of the instant");
    }

    @Test
    void test_toMap_nullFrom() {
        // GIVEN a null source object
        Date nullDate = null;
        // WHEN/THEN a NullPointerException is thrown because the method validates the argument.
        assertThrows(NullPointerException.class, () -> TimestampConversions.toMap(nullDate, converter), "Calling toMap with a null 'from' should throw NullPointerException");
    }

    @Test
    void test_toMap_invalidFromType() {
        // GIVEN an object that is not a java.util.Date (e.g., a String)
        String notADate = "2023-01-01";
        // WHEN/THEN a ClassCastException is thrown due to the explicit type check inside toMap.
        assertThrows(ClassCastException.class, () -> TimestampConversions.toMap(notADate, converter), "Calling toMap with a non‑Date 'from' should throw ClassCastException");
    }

    @Test
    void test_toMap_nullConverter() {
        // GIVEN a valid Date but a null Converter
        Date date = new Date();
        // WHEN/THEN a NullPointerException is thrown when the method tries to call converter.getOptions().
        assertThrows(NullPointerException.class, () -> TimestampConversions.toMap(date, null), "Calling toMap with a null Converter should throw NullPointerException");
    }

    @Test
    void test_toMap_nullConverterOptions() {
        // GIVEN a Converter whose getOptions() returns null
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(null);
        Date date = new Date();
        // WHEN/THEN a NullPointerException is thrown when the method accesses options.getZoneId().
        assertThrows(NullPointerException.class, () -> TimestampConversions.toMap(date, mockConverter), "If Converter.getOptions() returns null, toMap should throw NullPointerException");
    }

    @Test
    void test_toMap_nullZoneId() {
        // GIVEN a ConverterOptions that returns a null ZoneId
        ConverterOptions optionsWithNullZone = mock(ConverterOptions.class);
        when(optionsWithNullZone.getZoneId()).thenReturn(null);
        when(optionsWithNullZone.getConverterOverrides()).thenReturn(Collections.emptyMap());
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(optionsWithNullZone);
        Date date = new Date();
        // WHEN/THEN a NullPointerException is thrown when the method calls zoneId.toString().
        assertThrows(NullPointerException.class, () -> TimestampConversions.toMap(date, mockConverter), "If ConverterOptions.getZoneId() returns null, toMap should throw NullPointerException");
    }
}
