package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedMap;
import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactCILinkedMap}.
 * The test accesses the method via a concrete subclass that exposes it publicly.
 */
public class CompactCILinkedMap_getNewMap_1_SBTest {

    /**
     * Simple concrete subclass that makes {@code getNewMap()} visible for testing.
     */
    private static class TestMap extends CompactCILinkedMap<String, Integer> {
        /** Exposes the protected {@code getNewMap()} method. */
        public Map<String, Integer> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Arrange: create an instance of the test subclass.
        TestMap testMap = new TestMap();

        // Act: obtain a new map via the protected method.
        Map<String, Integer> newMap = testMap.exposeGetNewMap();

        // Assert 1: the returned map is a CaseInsensitiveMap.
        assertTrue("Returned map should be a CaseInsensitiveMap",
                newMap instanceof CaseInsensitiveMap);

        // Assert 2: the map is initially empty.
        assertTrue("New map should be empty", newMap.isEmpty());

        // Assert 3: the map behaves case‑insensitively.
        // (Cast is safe because of the previous instanceof check.)
        @SuppressWarnings("unchecked")
        CaseInsensitiveMap<String, Integer> ciMap = (CaseInsensitiveMap<String, Integer>) newMap;
        ciMap.put("Key", 42);
        assertEquals("Value should be retrievable with original case",
                Integer.valueOf(42), ciMap.get("Key"));
        assertEquals("Value should be retrievable with lower case",
                Integer.valueOf(42), ciMap.get("key"));
        assertEquals("Value should be retrievable with upper case",
                Integer.valueOf(42), ciMap.get("KEY"));
        assertEquals("Map size should be 1 after a single insertion", 1, ciMap.size());
    }
}
