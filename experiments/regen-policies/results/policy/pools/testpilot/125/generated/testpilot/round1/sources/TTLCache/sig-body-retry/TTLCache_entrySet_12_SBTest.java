package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import java.util.Iterator;

/**
 * Tests the {@code entrySet()} view of {@link TTLCache}.
 */
public class TTLCache_entrySet_12_SBTest {

    @Test
    public void testEntrySet() {
        // Create a cache (default constructor works for the test – TTL is irrelevant here)
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>();

        // Populate the cache with a few entries
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);

        // Obtain the entry set view
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();

        // The entry set must reflect the current contents of the cache
        assertEquals("Entry set size should match number of entries in cache", 3, entrySet.size());

        // Verify that each expected key/value pair is present in the entry set
        boolean foundOne = false, foundTwo = false, foundThree = false;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("one".equals(e.getKey())) {
                assertEquals(Integer.valueOf(1), e.getValue());
                foundOne = true;
            } else if ("two".equals(e.getKey())) {
                assertEquals(Integer.valueOf(2), e.getValue());
                foundTwo = true;
            } else if ("three".equals(e.getKey())) {
                assertEquals(Integer.valueOf(3), e.getValue());
                foundThree = true;
            } else {
                fail("Unexpected entry in entrySet: " + e);
            }
        }
        assertTrue("Entry for key 'one' should be present", foundOne);
        assertTrue("Entry for key 'two' should be present", foundTwo);
        assertTrue("Entry for key 'three' should be present", foundThree);

        // Remove an entry via the entry set and verify that the cache reflects the removal
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        assertTrue("Iterator should have at least one element", it.hasNext());
        Map.Entry<String, Integer> first = it.next();
        it.remove(); // remove the first entry

        // After removal, both the entry set and the cache must be one element smaller
        assertEquals("Entry set size should decrease after removal", 2, entrySet.size());
        assertFalse("Cache should no longer contain the removed key", cache.containsKey(first.getKey()));
        assertEquals("Cache size should decrease after removal", 2, cache.size());

        // Verify that the remaining entries are still accessible through the cache
        for (Map.Entry<String, Integer> e : entrySet) {
            assertTrue("Cache must still contain key from entrySet", cache.containsKey(e.getKey()));
            assertEquals("Cache value must match entrySet value", e.getValue(), cache.get(e.getKey()));
        }

        // The entry set should be unmodifiable with respect to addition – expect
        // UnsupportedOperationException when trying to add a new entry.
        try {
            entrySet.add(new Map.Entry<String, Integer>() {
                @Override public String getKey() { return "four"; }
                @Override public Integer getValue() { return 4; }
                @Override public Integer setValue(Integer value) { return null; }
                @Override public boolean equals(Object o) { return false; }
                @Override public int hashCode() { return 0; }
            });
            fail("Adding to entrySet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
