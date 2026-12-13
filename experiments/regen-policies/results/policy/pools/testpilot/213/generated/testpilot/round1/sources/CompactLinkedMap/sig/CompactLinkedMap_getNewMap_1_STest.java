package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactLinkedMap}.
 * The method is accessed via a simple subclass that exposes it as a public method.
 */
public class CompactLinkedMap_getNewMap_1_STest {

    /**
     * Simple subclass that makes the protected {@code getNewMap()} method visible for testing.
     */
    private static class TestableCompactLinkedMap<K, V> extends CompactLinkedMap<K, V> {
        public Map<K, V> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Arrange – create an instance of the testable subclass
        TestableCompactLinkedMap<String, Integer> map = new TestableCompactLinkedMap<>();

        // Act – obtain two separate map instances from the protected method
        Map<String, Integer> first = map.exposeGetNewMap();
        Map<String, Integer> second = map.exposeGetNewMap();

        // Assert – both maps are non‑null
        assertNotNull("First map should not be null", first);
        assertNotNull("Second map should not be null", second);

        // Assert – they are distinct objects (a new map is created each call)
        assertNotSame("Each call should return a new map instance", first, second);

        // Assert – they are of the same concrete class
        assertEquals("Both maps should be of the same concrete type",
                first.getClass(), second.getClass());

        // Assert – modifications to one map do not affect the other
        first.put("key", 42);
        assertFalse("Second map must not contain entries added to the first map",
                second.containsKey("key"));
        assertTrue("First map must contain the inserted entry", first.containsKey("key"));
        assertEquals("Value associated with 'key' should be 42", Integer.valueOf(42), first.get("key"));
    }
}
