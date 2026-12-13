package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactLinkedMap}.
 * The method is accessed via a concrete subclass that exposes it publicly.
 */
public class CompactLinkedMap_getNewMap_1_STest {

    /** Simple subclass that makes the protected method visible for testing. */
    private static class ExposedCompactLinkedMap<K, V> extends CompactLinkedMap<K, V> {
        /** Exposes the protected {@code getNewMap()} method. */
        public Map<K, V> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Arrange: create an instance of the subclass.
        ExposedCompactLinkedMap<String, Integer> map = new ExposedCompactLinkedMap<>();

        // Act: obtain a fresh map via the protected method.
        Map<String, Integer> freshMap = map.exposeGetNewMap();

        // Assert: the returned map is not null and is empty.
        assertNotNull("getNewMap() should never return null", freshMap);
        assertTrue("The map returned by getNewMap() should be empty", freshMap.isEmpty());

        // Assert: the returned map is a distinct instance (modifying it must not affect the original map).
        freshMap.put("one", 1);
        freshMap.put("two", 2);
        assertEquals("Modifying the fresh map must not change its size unexpectedly", 2, freshMap.size());
        assertEquals("The original CompactLinkedMap should still be empty", 0, map.size());

        // Assert: calling getNewMap() again yields another fresh, independent map.
        Map<String, Integer> anotherFreshMap = map.exposeGetNewMap();
        assertNotSame("Each call to getNewMap() should return a new map instance", freshMap, anotherFreshMap);
        assertTrue("The second fresh map should also be empty", anotherFreshMap.isEmpty());
    }
}
