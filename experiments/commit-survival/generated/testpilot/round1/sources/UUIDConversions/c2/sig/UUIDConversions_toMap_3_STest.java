package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Map;
import java.util.UUID;
import static org.junit.Assert.*;

public class UUIDConversions_toMap_3_STest {

    @Test
    public void testToMap() {
        // Arrange: create a known UUID so we can predict its bit values
        UUID uuid = new UUID(0x0123456789ABCDEFL, 0xFEDCBA9876543210L);

        // Act: invoke the conversion method (converter argument is not used for UUID, pass null)
        Map<String, Object> result = UUIDConversions.toMap(uuid, null);

        // Assert: result must be a CompactLinkedMap (the implementation used by the conversion)
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);

        // Assert: map must contain exactly the two expected entries
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // Verify the keys are present
        assertTrue("Map should contain key 'mostSignificantBits'", result.containsKey("mostSignificantBits"));
        assertTrue("Map should contain key 'leastSignificantBits'", result.containsKey("leastSignificantBits"));

        // Verify the values match the UUID's bit fields
        assertEquals("mostSignificantBits value is incorrect",
                uuid.getMostSignificantBits(),
                result.get("mostSignificantBits"));
        assertEquals("leastSignificantBits value is incorrect",
                uuid.getLeastSignificantBits(),
                result.get("leastSignificantBits"));
    }
}
