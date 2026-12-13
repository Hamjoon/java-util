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

    /**
     * Simple concrete subclass that makes the protected {@code getNewMap()}
     * method visible for testing.
     */
    private static class TestableCompactLinkedMap<K, V> extends CompactLinkedMap<K, V> {
        @Override
        public Map<K, V> getNewMap() {
            // Call the protected implementation in the superclass.
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Arrange – create an instance of the testable subclass.
        TestableCompactLinkedMap<String, Integer> map = new TestableCompactLinkedMap<>();

        // Act – obtain two fresh maps from the protected method.
        Map<String, Integer> first = map.getNewMap();
        Map<String, Integer> second = map.getNewMap();

        // Assert – both maps are non‑null.
        assertNotNull("First map should not be null", first);
        assertNotNull("Second map should not be null", second);

        // Assert – each map is empty upon creation.
        assertTrue("First map should be empty", first.isEmpty());
        assertTrue("Second map should be empty", second.isEmpty());

        // Assert – the two maps are distinct instances.
        assertNotSame("Each call should return a new map instance", first, second);

        // Additional sanity check – mutating one map does not affect the other.
        first.put("key", 42);
        assertEquals("First map should contain the inserted entry", 1, first.size());
        assertEquals("Second map should remain empty after mutating the first", 0, second.size());
    }
}
