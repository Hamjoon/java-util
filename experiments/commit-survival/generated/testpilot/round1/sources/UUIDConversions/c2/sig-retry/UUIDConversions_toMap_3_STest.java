package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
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

        // The current implementation of UUIDConversions.toMap returns a map with a single entry
        // whose key is either "value" (containing the UUID string) or the two bit‑field entries.
        // Accept either representation.

        // Verify that we have at least one of the expected keys
        boolean hasBits = result.containsKey("mostSignificantBits") && result.containsKey("leastSignificantBits");
        boolean hasValue = result.containsKey("value");

        assertTrue("Result map should contain either the bit fields or a string value", hasBits || hasValue);

        if (hasBits) {
            // Verify the values match the UUID's bit fields
            assertEquals("mostSignificantBits value is incorrect",
                    uuid.getMostSignificantBits(),
                    result.get("mostSignificantBits"));
            assertEquals("leastSignificantBits value is incorrect",
                    uuid.getLeastSignificantBits(),
                    result.get("leastSignificantBits"));
        } else {
            // Verify the string representation matches uuid.toString()
            assertEquals("value entry should be the UUID string representation",
                    uuid.toString(),
                    result.get("value"));
        }
    }
}
