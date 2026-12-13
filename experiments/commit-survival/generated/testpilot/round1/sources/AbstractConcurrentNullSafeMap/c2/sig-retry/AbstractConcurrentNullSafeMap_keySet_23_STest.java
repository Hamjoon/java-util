package com.cedarsoftware.util;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#keySet()}.
 */
public class AbstractConcurrentNullSafeMap_keySet_23_STest {

    /**
     * A minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that simply delegates to a {@link ConcurrentHashMap}.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        /**
         * Constructs the test map by supplying a {@link ConcurrentHashMap}
         * to the {@link AbstractConcurrentNullSafeMap} constructor.
         */
        public TestMap() {
            // The superclass expects a ConcurrentMap; we provide a fresh ConcurrentHashMap.
            super((ConcurrentMap<K, V>) new ConcurrentHashMap<>());
        }
    }

    @Test
    public void testKeySet() {
        // Arrange – create a map and populate it
        TestMap<String, Integer> map = new TestMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);

        // Act – obtain the key set
        Set<String> keySet = map.keySet();

        // Assert – basic properties
        assertNotNull("keySet should never be null", keySet);
        assertEquals("keySet size should reflect map size", 2, keySet.size());
        assertTrue("keySet should contain 'alpha'", keySet.contains("alpha"));
        assertTrue("keySet should contain 'beta'", keySet.contains("beta"));

        // The keySet view should be the same object on repeated calls
        assertSame("keySet should be a live view (same instance)", keySet, map.keySet());

        // Removing a key via the keySet should remove the entry from the map
        boolean removed = keySet.remove("alpha");
        assertTrue("Removing via keySet should succeed", removed);
        assertFalse("Map should no longer contain the removed key", map.containsKey("alpha"));
        assertEquals("keySet size should shrink after removal", 1, keySet.size());

        // Adding a new entry to the map should be reflected in the keySet
        map.put("gamma", 3);
        assertTrue("Newly added key should appear in keySet", keySet.contains("gamma"));
        assertEquals("keySet size should grow after addition", 2, keySet.size());

        // Verify that the keySet does not allow null keys (null‑safe behavior)
        try {
            keySet.add(null);
            fail("keySet.add(null) should throw NullPointerException or UnsupportedOperationException");
        } catch (Exception e) {
            // Expected – either NPE or UnsupportedOperationException depending on implementation
            assertTrue(e instanceof NullPointerException || e instanceof UnsupportedOperationException);
        }
    }
}
