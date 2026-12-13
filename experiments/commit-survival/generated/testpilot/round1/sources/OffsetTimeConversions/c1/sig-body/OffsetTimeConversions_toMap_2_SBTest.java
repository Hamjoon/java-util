package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.Map;

public class OffsetTimeConversions_toMap_2_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a sample OffsetTime and a mock Converter (not used by the method)
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 123_456_789, ZoneOffset.ofHoursMinutes(2, 0));
        Converter converter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Map<String, Object> result = OffsetTimeConversions.toMap(offsetTime, converter);

        // Assert: verify the map contents
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain the TIME key", result.containsKey(MapConversions.TIME));
        assertEquals("Value should be the string representation of the OffsetTime",
                offsetTime.toString(), result.get(MapConversions.TIME));

        // Optional: ensure the concrete map type is CompactLinkedMap (implementation detail)
        assertTrue("Map should be an instance of CompactLinkedMap",
                result instanceof CompactLinkedMap);
    }
}
