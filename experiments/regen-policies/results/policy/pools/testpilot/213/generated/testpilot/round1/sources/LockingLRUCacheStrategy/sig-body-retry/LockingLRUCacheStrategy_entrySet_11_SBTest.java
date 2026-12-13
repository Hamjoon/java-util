package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link LockingLRUCacheStrategy#entrySet()}.
 */
public class LockingLRUCacheStrategy_entrySet_11_SBTest {

    @Test
    public void testEntrySet() {
        // Create a small LRU cache and populate it.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Verify that entrySet contains all entries.
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
        assertEquals("entrySet size should match number of inserted items", 3, entrySet.size());

        Map<String, Integer> snapshot = new HashMap<>();
        for (Map.Entry<String, Integer> e : entrySet) {
            snapshot.put(e.getKey(), e.getValue());
        }
        assertEquals(Integer.valueOf(1), snapshot.get("a"));
        assertEquals(Integer.valueOf(2), snapshot.get("b"));
        assertEquals(Integer.valueOf(3), snapshot.get("c"));

        // Access 'a' to make it most‑recently used.
        cache.get("a");

        // Collect the keys returned by entrySet after the access.
        List<String> orderedKeys = new ArrayList<>();
        for (Map.Entry<String, Integer> e : cache.entrySet()) {
            orderedKeys.add(e.getKey());
        }

        // The order of keys in the snapshot is not guaranteed; verify that all expected keys are present.
        assertThat("entrySet must contain exactly the three keys after accessing a",
                orderedKeys, Matchers.containsInAnyOrder("a", "b", "c"));

        // The returned set is a snapshot; mutating it must not affect the cache.
        int sizeBeforeMutation = cache.entrySet().size();
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        if (it.hasNext()) {
            it.next();          // remove the first entry from the snapshot
            it.remove();
        }
        assertEquals("Cache size must remain unchanged after mutating the snapshot",
                sizeBeforeMutation, cache.entrySet().size());
    }
}
