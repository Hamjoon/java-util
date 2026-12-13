package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;
import java.util.concurrent.ConcurrentHashMap;
import java.lang.reflect.Field;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code keySet()} view returned by {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_keySet_23_SBTest {

    @Test
    public void testKeySet() throws Exception {
        // -----------------------------------------------------------------
        // Create a concrete instance of the abstract class.
        // -----------------------------------------------------------------
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>() {
            // no extra behaviour – we just need a concrete class
        };

        // -----------------------------------------------------------------
        // Inject a real ConcurrentHashMap into the protected internalMap field.
        // -----------------------------------------------------------------
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<Object, Object> backing = new ConcurrentHashMap<>();
        internalMapField.set(map, backing);

        // -----------------------------------------------------------------
        // Populate the map, including a null key (the class is null‑safe).
        // -----------------------------------------------------------------
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put(null, 99);   // null key is allowed by the null‑safe wrapper

        // -----------------------------------------------------------------
        // Obtain the key set view.
        // -----------------------------------------------------------------
        Set<String> keySet = map.keySet();

        // -----------------------------------------------------------------
        // Basic size and containment checks.
        // -----------------------------------------------------------------
        assertEquals("Key set should contain three entries", 3, keySet.size());
        assertTrue("Key set must contain 'alpha'", keySet.contains("alpha"));
        assertTrue("Key set must contain 'beta'", keySet.contains("beta"));
        assertTrue("Key set must contain null key", keySet.contains(null));
        assertFalse("Key set must not contain 'gamma'", keySet.contains("gamma"));

        // -----------------------------------------------------------------
        // Iterator must return the same elements (order not guaranteed).
        // -----------------------------------------------------------------
        assertThat("Iterator should return all keys",
                java.util.Collections.list((Iterator<String>) keySet.iterator()),
                Matchers.containsInAnyOrder("alpha", "beta", null));

        // -----------------------------------------------------------------
        // Remove a key via the Set view and verify the map reflects the change.
        // -----------------------------------------------------------------
        assertTrue("Removing existing key should return true", keySet.remove("alpha"));
        assertFalse("Map should no longer contain 'alpha'", map.containsKey("alpha"));
        assertEquals("Key set size should shrink after removal", 2, keySet.size());

        // -----------------------------------------------------------------
        // Remove the null key via the Set view.
        // -----------------------------------------------------------------
        assertTrue("Removing null key should return true", keySet.remove(null));
        assertFalse("Map should no longer contain null key", map.containsKey(null));
        assertEquals("Key set size should shrink after null removal", 1, keySet.size());

        // -----------------------------------------------------------------
        // Clear the remaining entries via the Set view.
        // -----------------------------------------------------------------
        keySet.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertTrue("Key set should be empty after clear()", keySet.isEmpty());

        // -----------------------------------------------------------------
        // Verify that iterator.remove() works on a fresh population.
        // -----------------------------------------------------------------
        map.put("x", 10);
        map.put("y", 20);
        Set<String> ks2 = map.keySet();
        Iterator<String> it = ks2.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("x".equals(k)) {
                it.remove(); // remove via iterator
            }
        }
        assertFalse("Map should no longer contain 'x' after iterator.remove()", map.containsKey("x"));
        assertTrue("Map should still contain 'y'", map.containsKey("y"));
        assertEquals("Key set size should be 1 after iterator removal", 1, ks2.size());
    }
}
