package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.UUID;
import java.util.Map;
import org.mockito.Mockito;

public class UUIDConversions_toMap_3_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a UUID and a mock Converter (the converter is not used by the method)
        UUID uuid = UUID.randomUUID();
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Map<String, Object> result = UUIDConversions.toMap(uuid, mockConverter);

        // Assert: verify the map contents and type
        assertNotNull("Result map should not be null", result);
        assertEquals("Result map should contain exactly one entry", 1, result.size());
        assertTrue("Result map should contain the UUID key", result.containsKey(MapConversions.UUID));
        assertEquals("Value should be the UUID string representation",
                     uuid.toString(),
                     result.get(MapConversions.UUID));
        assertTrue("Result map should be an instance of CompactLinkedMap",
                   result instanceof CompactLinkedMap);
    }
}
