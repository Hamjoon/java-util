package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.*;

public class TrackingMap_informAdditionalUsage_17_SBTest {

    @Test
    public void testInformAdditionalUsage() throws Exception {
        // Arrange: create a TrackingMap and a collection of keys to add
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        Collection<String> additional = Arrays.asList("alpha", "beta", "gamma");

        // Act: inform the map about additional usage
        map.informAdditionalUsage(additional);

        // Use reflection to obtain the private readKeys field
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(map);

        // Assert: the readKeys set now contains all the additional keys
        assertNotNull("readKeys should not be null after informAdditionalUsage", readKeys);
        assertEquals("readKeys should contain exactly the additional keys",
                     new HashSet<>(additional), readKeys);

        // Also verify that calling with an empty collection does not modify the set
        int sizeBefore = readKeys.size();
        map.informAdditionalUsage(Collections.emptyList());
        assertEquals("readKeys size should remain unchanged when adding an empty collection",
                     sizeBefore, readKeys.size());
    }
}
