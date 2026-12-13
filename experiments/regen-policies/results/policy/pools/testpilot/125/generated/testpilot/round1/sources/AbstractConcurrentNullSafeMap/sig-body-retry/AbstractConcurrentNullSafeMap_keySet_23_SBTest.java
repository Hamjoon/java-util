package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code keySet()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_keySet_23_SBTest {

    @Test
    public void testKeySet() {
        // Create a concrete instance of the abstract class using an anonymous subclass,
        // supplying a backing ConcurrentMap as required by the constructor.
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<>()) {
            // No additional behaviour required for the test.
        };

        // Populate the map, including a null key (the map is null‑safe).
        map.put("alpha", "A");
        map.put(null, "NULL");
        map.put("beta", "B");

        // Obtain the key set view.
        Set<String> keySet = map.keySet();

        // -----------------------------------------------------------------
        // 1. Basic size and containment checks
        // -----------------------------------------------------------------
        assertEquals("Key set size should reflect the number of entries", 3, keySet.size());
        assertTrue("Key set should contain \"alpha\"", keySet.contains("alpha"));
        assertTrue("Key set should contain \"beta\"", keySet.contains("beta"));
        assertTrue("Key set should contain null key", keySet.contains(null));

        // -----------------------------------------------------------------
        // 2. Iterator must return all keys, including null, in the same order
        //    as the underlying map's iterator (order is not guaranteed for a
        //    concurrent map, so we only check the presence of each element).
        // -----------------------------------------------------------------
        Iterator<String> it = keySet.iterator();
        assertTrue("Iterator should have at least one element", it.hasNext());

        // Collect iterator results.
        java.util.Set<String> iteratedKeys = new java.util.HashSet<>();
        while (it.hasNext()) {
            iteratedKeys.add(it.next());
        }
        assertThat("Iterator should have visited all keys", iteratedKeys,
                containsInAnyOrder("alpha", "beta", null));

        // -----------------------------------------------------------------
        // 3. Remove a non‑null key via the key set view.
        // -----------------------------------------------------------------
        assertTrue("Removing an existing key via keySet should return true", keySet.remove("alpha"));
        assertFalse("Map should no longer contain the removed key", map.containsKey("alpha"));
        assertEquals("Size should decrease after removal", 2, keySet.size());

        // -----------------------------------------------------------------
        // 4. Remove the null key via the key set view.
        // -----------------------------------------------------------------
        assertTrue("Removing the null key via keySet should return true", keySet.remove(null));
        assertFalse("Map should no longer contain the null key", map.containsKey(null));
        assertEquals("Size should decrease after removing null key", 1, keySet.size());

        // -----------------------------------------------------------------
        // 5. Clear the remaining entries via the key set view.
        // -----------------------------------------------------------------
        keySet.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertEquals("Key set should be empty after clear()", 0, keySet.size());
    }
}
