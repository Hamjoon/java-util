package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactLinkedMap}.
 * The method is accessed via a concrete subclass that makes it public.
 */
public class CompactLinkedMap_getNewMap_1_SBTest {

    /**
     * Simple concrete subclass that exposes the protected {@code getNewMap()}
     * method as public so it can be exercised from a test.
     */
    private static class TestCompactLinkedMap<K, V> extends CompactLinkedMap<K, V> {
        @Override
        public Map<K, V> getNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Arrange – create an instance of the test subclass
        TestCompactLinkedMap<Integer, String> map = new TestCompactLinkedMap<>();

        // Act – obtain a new map from the protected method
        Map<Integer, String> newMap = map.getNewMap();

        // Assert – the returned map should be a non‑null, empty LinkedHashMap
        assertNotNull("getNewMap() must not return null", newMap);
        assertTrue("Returned map should be an instance of LinkedHashMap",
                newMap instanceof LinkedHashMap);
        assertTrue("Returned map should be empty initially", newMap.isEmpty());

        // Act – obtain a second map and verify it is a distinct instance
        Map<Integer, String> anotherMap = map.getNewMap();

        // Assert – the two maps must be different objects
        assertNotSame("Two calls to getNewMap() must produce distinct map instances",
                newMap, anotherMap);

        // Mutate the first map and ensure the second map remains unaffected
        newMap.put(1, "one");
        assertFalse("First map should contain the inserted entry", newMap.isEmpty());
        assertTrue("Second map must remain empty after mutating the first map", anotherMap.isEmpty());
    }
}
