package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.UUIDConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;
import java.util.UUID;

import static org.junit.Assert.*;

public class UUIDConversions_toMap_3_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a UUID and a mock Converter (not used by the method)
        UUID uuid = UUID.randomUUID();
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Map<String, Object> result = UUIDConversions.toMap(uuid, mockConverter);

        // Assert: result is a non‑null CompactLinkedMap containing the expected entry
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Result should be instance of CompactLinkedMap",
                result instanceof CompactLinkedMap);

        // The map should contain exactly one entry
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // Verify the key and value
        String expectedKey = MapConversions.UUID;
        Object actualValue = result.get(expectedKey);
        assertNotNull("Map should contain the UUID key", actualValue);
        assertEquals("Stored UUID string should match the original UUID",
                uuid.toString(), actualValue);
    }
}
