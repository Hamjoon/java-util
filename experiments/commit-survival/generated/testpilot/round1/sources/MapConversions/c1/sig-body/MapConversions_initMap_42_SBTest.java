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

        // The key used by MapConversions is the constant "V"
        assertTrue("Map must contain the key \"V\"", result.containsKey("V"));
        assertSame("The value stored under \"V\" must be the original object", payload, result.get("V"));

        // Verify that the converter is not used by initMap (it only wraps the object)
        Mockito.verifyNoInteractions(mockConverter);
    }
}
