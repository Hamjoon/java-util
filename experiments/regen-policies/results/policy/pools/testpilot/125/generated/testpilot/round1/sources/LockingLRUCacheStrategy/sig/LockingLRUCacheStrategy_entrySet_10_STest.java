package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Arrays;

/**
 * Tests for {@link LockingLRUCacheStrategy#entrySet()}.
 */
public class LockingLRUCacheStrategy_entrySet_10_STest {

    @Test
    public void testEntrySet() {
        // Create a cache (unbounded for the purpose of this test)
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>();

        // Populate the cache with three entries
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Verify entrySet reflects the three entries
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
        assertEquals("Entry set should contain three elements", 3, entrySet.size());

        // Collect the keys present in the entry set
        Set<String> keys = new HashSet<>();
        for (Map.Entry<String, Integer> e : entrySet) {
            keys.add(e.getKey());
        }
        assertThat("Entry set should contain keys a, b, c", keys,
                Matchers.containsInAnyOrder("a", "b", "c"));

        // Verify that the values are correct via the entry set
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("a".equals(e.getKey())) {
                assertEquals(Integer.valueOf(1), e.getValue());
            } else if ("b".equals(e.getKey())) {
                assertEquals(Integer.valueOf(2), e.getValue());
            } else if ("c".equals(e.getKey())) {
                assertEquals(Integer.valueOf(3), e.getValue());
            } else {
                fail("Unexpected key in entry set: " + e.getKey());
            }
        }

        // Remove entry "b" via the iterator of the entry set
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("b".equals(e.getKey())) {
                it.remove(); // should remove the mapping from the cache as well
                break;
            }
        }

        // After removal, the cache must no longer contain key "b"
        assertNull("Key 'b' should have been removed from the cache", cache.get("b"));

        // The entry set should now contain only two entries
        Set<Map.Entry<String, Integer>> entrySetAfterRemoval = cache.entrySet();
        assertEquals("Entry set should contain two elements after removal", 2, entrySetAfterRemoval.size());

        Set<String> remainingKeys = new HashSet<>();
        for (Map.Entry<String, Integer> e : entrySetAfterRemoval) {
            remainingKeys.add(e.getKey());
        }
        assertThat("Remaining keys should be a and c", remainingKeys,
                Matchers.containsInAnyOrder("a", "c"));
    }
}
