package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.TimeZone;
import org.mockito.Mockito;

/**
 * Tests for {@link TimeZoneConversions#toMap(Object, Converter)}.
 */
public class TimeZoneConversions_toMap_3_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a TimeZone instance and a dummy Converter (not used by the method)
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Converter dummyConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Map<String, Object> result = TimeZoneConversions.toMap(tz, dummyConverter);

        // Assert: the result should be a CompactLinkedMap with a single entry
        assertNotNull("Result map should not be null", result);
        assertEquals("Result map should contain exactly one entry", 1, result.size());

        // The key used by TimeZoneConversions is the constant ZONE; we verify the value matches tz.getID()
        Object value = result.values().iterator().next();
        assertEquals("Map value should be the TimeZone ID", tz.getID(), value);

        // Additionally, verify that the map is an instance of CompactLinkedMap (the expected implementation)
        assertTrue("Result map should be a CompactLinkedMap", result instanceof CompactLinkedMap);
    }
}
