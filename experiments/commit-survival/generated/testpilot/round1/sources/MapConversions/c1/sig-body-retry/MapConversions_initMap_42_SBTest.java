package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MapConversions_initMap_42_SBTest {

    @Test
    public void testInitMap() {
        // Arrange
        String payload = "sample value";
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        Map<String, ?> result = MapConversions.initMap(payload, mockConverter);

        // Assert – basic contract
        assertNotNull("Resulting map must not be null", result);
        assertThat("Resulting map should be a CompactLinkedMap", result, instanceOf(CompactLinkedMap.class));
        assertEquals("Map must contain exactly one entry", 1, result.size());

        // The map should contain the payload as its sole value, regardless of the key name.
        Object storedValue = result.values().iterator().next();
        assertSame("The stored value must be the original object", payload, storedValue);

        // Verify that the converter is not used by initMap (it only wraps the object)
        Mockito.verifyNoInteractions(mockConverter);
    }
}
