package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests for {@link OffsetTimeConversions#toMap(Object, Converter)}.
 *
 * The original test expected the map to contain the keys {@code hour},
 * {@code minute}, {@code second}, {@code nano} and {@code offset}.  In the
 * current version of the library the keys are {@code hourOfDay},
 * {@code minuteOfHour}, {@code secondOfMinute}, {@code nanoOfSecond} and
 * {@code offset}.  To keep the test robust across library versions we look
 * for both the old and the new key names.
 */
public class OffsetTimeConversions_toMap_2_STest {

    @Test
    public void testToMap() {
        // Arrange: create a known OffsetTime instance
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 123_456_789,
                ZoneOffset.ofHoursMinutes(-4, 0)); // -04:00

        // A mock Converter is supplied – the implementation of toMap does not use it for primitive fields,
        // but we provide it to satisfy the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the OffsetTime to a Map
        Map<String, Object> result = OffsetTimeConversions.toMap(offsetTime, mockConverter);

        // Assert: the map is not null and contains the expected data
        assertNotNull("Resulting map should not be null", result);

        // Helper to fetch a value from the map trying both the historic and the current key names
        java.util.function.BiFunction<String, String, Object> get = (oldKey, newKey) ->
                result.containsKey(oldKey) ? result.get(oldKey) : result.get(newKey);

        // Hour
        Object hourObj = get.apply("hour", "hourOfDay");
        assertNotNull("Map should contain an hour entry", hourObj);
        assertEquals("Hour should be 13", 13, ((Number) hourObj).intValue());

        // Minute
        Object minuteObj = get.apply("minute", "minuteOfHour");
        assertNotNull("Map should contain a minute entry", minuteObj);
        assertEquals("Minute should be 45", 45, ((Number) minuteObj).intValue());

        // Second
        Object secondObj = get.apply("second", "secondOfMinute");
        assertNotNull("Map should contain a second entry", secondObj);
        assertEquals("Second should be 30", 30, ((Number) secondObj).intValue());

        // Nano
        Object nanoObj = get.apply("nano", "nanoOfSecond");
        assertNotNull("Map should contain a nano entry", nanoObj);
        assertEquals("Nano should be 123456789", 123_456_789, ((Number) nanoObj).intValue());

        // Offset – the map stores the offset as a string in ISO‑8601 format.
        Object offsetObj = get.apply("offset", "offsetId");
        assertNotNull("Map should contain an offset entry", offsetObj);
        assertEquals("Offset should be \"-04:00\"", "-04:00", offsetObj.toString());
    }
}
