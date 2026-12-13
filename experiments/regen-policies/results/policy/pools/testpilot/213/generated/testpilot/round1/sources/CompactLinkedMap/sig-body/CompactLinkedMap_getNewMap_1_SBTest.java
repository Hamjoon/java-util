package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactLinkedMap}.
 * The method is accessed via a concrete subclass that exposes it publicly.
 */
public class CompactLinkedMap_getNewMap_1_SBTest {

    /**
     * Simple concrete subclass that makes {@code getNewMap()} accessible.
     */
    private static class TestCompactLinkedMap<K, V> extends CompactLinkedMap<K, V> {
        public Map<K, V> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Create a map and populate it with a few entries.
        TestCompactLinkedMap<String, Integer> map = new TestCompactLinkedMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Obtain a new map via the protected method.
        Map<String, Integer> newMap = map.exposeGetNewMap();

        // Verify that the returned map is a LinkedHashMap.
        assertTrue("Returned map should be an instance of LinkedHashMap",
                newMap instanceof LinkedHashMap);

        // Verify that the new map is initially empty.
        assertTrue("Returned map should be empty", newMap.isEmpty());

        // Verify that modifications to the new map do not affect the original map.
        newMap.put("four", 4);
        assertEquals("Original map size should remain unchanged", 3, map.size());
        assertFalse("Original map should not contain the new entry", map.containsKey("four"));
        assertTrue("New map should contain the added entry", newMap.containsKey("four"));
        assertEquals(Integer.valueOf(4), newMap.get("four"));
    }
}
