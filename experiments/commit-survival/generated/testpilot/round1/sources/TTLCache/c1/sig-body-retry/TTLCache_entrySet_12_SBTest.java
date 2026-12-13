package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Map;
import java.util.Iterator;

/**
 * Fixed test for {@link TTLCache#entrySet()}.
 * The original test used the diamond operator with a non‑generic {@code TTLCache},
 * which caused a compilation error. This version uses the raw type and performs
 * the necessary casts, keeping the test logic unchanged.
 */
public class TTLCache_entrySet_12_SBTest {

    @SuppressWarnings({ "rawtypes", "unchecked" })
    @Test
    public void testEntrySet() {
        // Create a cache and populate it with two entries
        TTLCache cache = new TTLCache();               // raw type – TTLCache is not generic
        cache.put("a", 1);
        cache.put("b", 2);

        // Retrieve the entry set
        Set entrySet = cache.entrySet();               // raw Set

        // Verify the size matches the number of inserted entries
        assertEquals("Entry set size should be 2", 2, entrySet.size());

        // Verify that the entry set contains the expected key/value pairs
        boolean containsA = false;
        boolean containsB = false;
        for (Object obj : entrySet) {
            Map.Entry e = (Map.Entry) obj;
            if ("a".equals(e.getKey()) && Integer.valueOf(1).equals(e.getValue())) {
                containsA = true;
            }
            if ("b".equals(e.getKey()) && Integer.valueOf(2).equals(e.getValue())) {
                containsB = true;
            }
        }
        assertTrue("Entry set should contain entry (a,1)", containsA);
        assertTrue("Entry set should contain entry (b,2)", containsB);

        // Modify a value through the entry and verify the cache reflects the change
        Iterator it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry e = (Map.Entry) it.next();
            if ("a".equals(e.getKey())) {
                e.setValue(10);
                break;
            }
        }
        assertEquals("Cache should reflect updated value for key 'a'",
                Integer.valueOf(10), cache.get("a"));

        // Remove an entry via the entry set and verify the cache updates accordingly
        Map.Entry entryToRemove = null;
        for (Object obj : entrySet) {
            Map.Entry e = (Map.Entry) obj;
            if ("b".equals(e.getKey())) {
                entryToRemove = e;
                break;
            }
        }
        assertNotNull("Entry to remove should be found", entryToRemove);
        boolean removed = entrySet.remove(entryToRemove);
        assertTrue("Entry set should report successful removal", removed);
        assertNull("Cache should no longer contain key 'b' after removal", cache.get("b"));
        assertEquals("Entry set size should be 1 after removal", 1, entrySet.size());
    }
}
