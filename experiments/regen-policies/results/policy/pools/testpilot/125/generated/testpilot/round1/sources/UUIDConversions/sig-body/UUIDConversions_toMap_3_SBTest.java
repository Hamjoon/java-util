package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Map;
import java.util.UUID;

public class UUIDConversions_toMap_3_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a random UUID and a mock Converter (not used by the method)
        UUID uuid = UUID.randomUUID();
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static toMap method
        Map<String, Object> result = UUIDConversions.toMap(uuid, mockConverter);

        // Assert: result is a non‑null map containing exactly one entry with the correct key/value
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain the UUID key", result.containsKey(MapConversions.UUID));
        assertEquals("Map value should be the UUID string representation",
                     uuid.toString(),
                     result.get(MapConversions.UUID));
    }
}
