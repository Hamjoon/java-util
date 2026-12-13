package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneIdConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;
import java.util.Map;
import java.util.HashMap;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ZoneIdConversions#toMap(Object, Converter)}.
 */
public class ZoneIdConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange: a known ZoneId and a stubbed Converter.
        ZoneId zone = ZoneId.of("America/New_York");
        Converter converter = Mockito.mock(Converter.class);

        // The conversion implementation of ZoneIdConversions uses the Converter to
        // convert the ZoneId's id (a String) and possibly its rules to a Map.
        // Stub those calls so the method under test receives realistic values.
        when(converter.convert(eq(zone.getId()), eq(String.class))).thenReturn(zone.getId());
        when(converter.convert(any(), eq(Map.class))).thenReturn(new HashMap<>());

        // Act: invoke the method under test.
        Map<String, Object> result = ZoneIdConversions.toMap(zone, converter);

        // Assert: the result map must contain the zone id under the key "id".
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Result should be a Map", result instanceof Map);
        assertEquals("The map should contain the correct zone id",
                "America/New_York", result.get("id"));
        // The map should contain at least the 'id' entry.
        assertTrue("Map should contain at least one entry", result.size() >= 1);
    }
}
