package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Set;

public class TrackingMap_informAdditionalUsage_17_SBTest {

    @Test
    public void testInformAdditionalUsage() throws Exception {
        // Arrange: create a TrackingMap and populate it with some entries
        // TrackingMap does not provide a no‑arg constructor, so we use the
        // constructor that accepts an initial capacity.
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>(16);
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Use reflection to obtain the private readKeys field
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(map);

        // Verify the initial state of readKeys is empty
        assertTrue("readKeys should be empty before informAdditionalUsage", readKeys.isEmpty());

        // Act: inform the map of additional usage
        Collection<String> additional = Arrays.asList("alpha", "delta", "epsilon");
        map.informAdditionalUsage(additional);

        // Assert: readKeys now contains exactly the keys supplied in the additional collection
        assertEquals("readKeys should contain exactly three entries after informAdditionalUsage",
                     3, readKeys.size());
        assertTrue("readKeys should contain 'alpha'", readKeys.contains("alpha"));
        assertTrue("readKeys should contain 'delta'", readKeys.contains("delta"));
        assertTrue("readKeys should contain 'epsilon'", readKeys.contains("epsilon"));
    }
}
