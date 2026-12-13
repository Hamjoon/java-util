package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import java.util.Map;
import java.util.Set;
import java.util.Iterator;
import static org.junit.Assert.*;

public class LRUCache_entrySet_10_SBTest {

    @Test
    public void testEntrySet() {
        // Create a small LRU cache and populate it
        LRUCache<Integer, String> cache = new LRUCache<>(3);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Obtain the entry set and verify it reflects the cache contents
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertEquals("Entry set should contain three elements", 3, entrySet.size());

        // Verify each expected entry is present
        assertTrue("Entry (1, \"one\") missing", entrySet.stream()
                .anyMatch(e -> e.getKey().equals(1) && e.getValue().equals("one")));
        assertTrue("Entry (2, \"two\") missing", entrySet.stream()
                .anyMatch(e -> e.getKey().equals(2) && e.getValue().equals("two")));
        assertTrue("Entry (3, \"three\") missing", entrySet.stream()
                .anyMatch(e -> e.getKey().equals(3) && e.getValue().equals("three")));

        // Remove the entry with key 2 via the iterator of the entry set
        Iterator<Map.Entry<Integer, String>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, String> e = it.next();
            if (e.getKey().equals(2)) {
                it.remove();
                break;
            }
        }

        // The cache and the entry set must now be in sync and reflect the removal
        assertFalse("Cache should no longer contain key 2", cache.containsKey(2));
        assertEquals("Cache size should be 2 after removal", 2, cache.size());
        assertEquals("Entry set size should be 2 after removal", 2, entrySet.size());
        assertTrue("Entry set should not contain key 2", entrySet.stream()
                .noneMatch(e -> e.getKey().equals(2)));
    }
}
