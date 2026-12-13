package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.Map;

/**
 * Tests for {@link OffsetTimeConversions#toMap(Object, Converter)}.
 */
public class OffsetTimeConversions_toMap_2_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a known OffsetTime instance
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 123_456_789, ZoneOffset.ofHoursMinutes(2, 30));

        // Act: invoke the method under test (converter is not used, so we can pass null)
        Map<String, Object> result = OffsetTimeConversions.toMap(offsetTime, null);

        // Assert: the map contains exactly one entry with the correct key and value
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The key is defined in MapConversions.OFFSET_TIME
        String expectedKey = MapConversions.OFFSET_TIME;
        assertTrue("Map should contain the key '" + expectedKey + "'", result.containsKey(expectedKey));

        // The value must be the string representation of the OffsetTime
        Object value = result.get(expectedKey);
        assertNotNull("Value for key '" + expectedKey + "' should not be null", value);
        assertTrue("Value should be a String", value instanceof String);
        assertEquals("Value should match OffsetTime.toString()", offsetTime.toString(), value);
    }
}
