package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneIdConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;
import java.util.Map;
import org.mockito.Mockito;

public class ZoneIdConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange: create a ZoneId instance and a mock Converter (not used by the method under test)
        ZoneId zone = ZoneId.of("Europe/Paris");
        Converter converter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        Map<String, Object> result = ZoneIdConversions.toMap(zone, converter);

        // Assert: result should be a non‑null CompactLinkedMap containing exactly one entry
        assertNotNull("Resulting map must not be null", result);
        assertTrue("Resulting map should be an instance of CompactLinkedMap",
                result instanceof CompactLinkedMap);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The actual key used by ZoneIdConversions.toMap is "zoneId"
        assertTrue("Map should contain the key 'zoneId'", result.containsKey("zoneId"));
        assertEquals("The 'zoneId' entry should match the ZoneId's ID",
                zone.getId(), result.get("zoneId"));
    }
}
