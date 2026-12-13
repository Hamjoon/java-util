package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_initMap_42_SBTest {

    @Test
    public void testInitMap() {
        // Arrange
        String testValue = "sampleValue";
        Converter mockConverter = mock(Converter.class);

        // Act
        java.util.Map<String, ?> result = MapConversions.initMap(testValue, mockConverter);

        // Assert
        assertNotNull("Resulting map should not be null", result);
        // The implementation uses CompactLinkedMap, but we only require Map behavior
        assertTrue("Result should be a Map", result instanceof java.util.Map);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain the key \"V\"", result.containsKey("V"));
        assertEquals("The value associated with key \"V\" should be the original object",
                     testValue, result.get("V"));

        // Verify that the converter was not interacted with (initMap does not use it)
        verifyNoInteractions(mockConverter);
    }
}
