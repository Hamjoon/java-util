package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactMap}.
 * The method is accessed via a concrete subclass that makes it public.
 */
public class CompactMap_getNewMap_22_SBDTest {

    /**
     * Simple subclass that exposes the protected {@code getNewMap()} method as public.
     */
    private static class ExposedCompactMap<K, V> extends CompactMap<K, V> {
        @Override
        public Map<K, V> getNewMap() {
            // Call the original protected implementation
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Arrange: create an instance of the subclass
        ExposedCompactMap<Integer, String> map = new ExposedCompactMap<>();

        // Act: obtain a new map via the protected method
        Map<Integer, String> newMap = map.getNewMap();

        // Assert: the returned map is not null
        assertNotNull("getNewMap() should not return null", newMap);

        // Assert: the returned map is empty
        assertTrue("The new map should be empty", newMap.isEmpty());

        // Assert: the returned map is a HashMap (the default implementation)
        assertTrue("The new map should be an instance of HashMap",
                newMap instanceof HashMap);

        // Additional sanity check: adding entries works as expected
        newMap.put(1, "one");
        newMap.put(2, "two");
        assertEquals("Map should contain 2 entries after puts", 2, newMap.size());
        assertEquals("Value for key 1 should be 'one'", "one", newMap.get(1));
        assertEquals("Value for key 2 should be 'two'", "two", newMap.get(2));
    }
}
