package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactCILinkedMap}.
 * The method is accessed via a public wrapper in a test‑only subclass.
 */
public class CompactCILinkedMap_getNewMap_1_STest {

    /**
     * Simple subclass that exposes the protected {@code getNewMap()} method.
     */
    private static class ExposedCompactCILinkedMap<K, V> extends CompactCILinkedMap<K, V> {
        public Map<K, V> getNewMapPublic() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Arrange – create an instance of the test subclass
        ExposedCompactCILinkedMap<String, Integer> map = new ExposedCompactCILinkedMap<>();

        // Act – obtain two fresh maps from the protected method
        Map<String, Integer> first = map.getNewMapPublic();
        Map<String, Integer> second = map.getNewMapPublic();

        // Assert – both maps are non‑null
        assertNotNull("First map should not be null", first);
        assertNotNull("Second map should not be null", second);

        // Assert – both maps are empty initially
        assertTrue("First map should be empty", first.isEmpty());
        assertTrue("Second map should be empty", second.isEmpty());

        // Assert – the two calls return distinct instances
        assertNotSame("Each call should return a new map instance", first, second);

        // Assert – the concrete type is CompactCILinkedMap (the implementation used by getNewMap())
        assertTrue("Returned map should be a CompactCILinkedMap", first instanceof CompactCILinkedMap);
        assertTrue("Returned map should be a CompactCILinkedMap", second instanceof CompactCILinkedMap);
    }
}
