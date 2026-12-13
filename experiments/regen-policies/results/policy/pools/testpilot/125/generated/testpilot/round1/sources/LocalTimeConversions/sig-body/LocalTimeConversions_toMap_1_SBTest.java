package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import java.time.LocalTime;
import java.util.Map;
import static org.junit.Assert.*;

public class LocalTimeConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a LocalTime instance and a mock Converter (not used by the method)
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789);
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Map<String, Object> result = LocalTimeConversions.toMap(time, mockConverter);

        // Assert: result is a non‑null map with exactly one entry
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The key must be the constant defined in MapConversions
        assertTrue("Map should contain the TIME key",
                result.containsKey(MapConversions.TIME));

        // The value must be the string representation of the LocalTime
        assertEquals("Value for TIME key should be the LocalTime string",
                time.toString(),
                result.get(MapConversions.TIME));

        // Optional: verify that the concrete map implementation is CompactMap
        assertTrue("Resulting map should be an instance of CompactMap",
                result instanceof CompactMap);
    }
}
