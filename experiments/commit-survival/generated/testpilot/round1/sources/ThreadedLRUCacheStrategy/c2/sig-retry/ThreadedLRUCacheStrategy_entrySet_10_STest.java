package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_entrySet_10_STest {

    @Test
    public void testEntrySet() {
        // create a cache with a small max size so we can test eviction later
        // ThreadedLRUCacheStrategy expects two constructor arguments: maxSize and concurrencyLevel.
        // Using a concurrency level of 1 keeps the test deterministic.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(3, 1);

        // populate the cache
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // obtain the entry set and verify its contents
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
        assertEquals("Entry set should contain three elements", 3, entrySet.size());
        assertTrue(entrySet.stream().anyMatch(e -> "one".equals(e.getKey()) && Integer.valueOf(1).equals(e.getValue())));
        assertTrue(entrySet.stream().anyMatch(e -> "two".equals(e.getKey()) && Integer.valueOf(2).equals(e.getValue())));
        assertTrue(entrySet.stream().anyMatch(e -> "three".equals(e.getKey()) && Integer.valueOf(3).equals(e.getValue())));

        // remove an entry via the iterator of the entry set
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("two".equals(e.getKey())) {
                it.remove();               // should remove the mapping from the cache as well
                break;
            }
        }

        // the cache must no longer contain the removed key
        assertNull("Key \"two\" should have been removed from the cache", cache.get("two"));
        // the entry set must now reflect the removal
        assertEquals("Entry set should now contain two elements", 2, cache.entrySet().size());

        // add a new entry – this should be reflected in the entry set
        cache.put("four", 4);
        Set<Map.Entry<String, Integer>> entrySetAfterAdd = cache.entrySet();
        assertEquals("Entry set should contain three elements after adding a fourth entry", 3, entrySetAfterAdd.size());
        assertTrue(entrySetAfterAdd.stream()
                .anyMatch(e -> "four".equals(e.getKey()) && Integer.valueOf(4).equals(e.getValue())));

        // verify that the entry set is a live view: updating a value through an entry updates the cache
        Map.Entry<String, Integer> entry = entrySetAfterAdd.stream()
                .filter(e -> "one".equals(e.getKey()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Expected entry for key \"one\" not found"));
        entry.setValue(10);
        assertEquals("Cache should reflect the updated value", Integer.valueOf(10), cache.get("one"));
    }
}
