package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_hashCode_15_SBTest {

    @Test
    public void testHashCode() {
        // -------------------------------------------------
        // Scenario 1 – single non‑null key/value pair
        // -------------------------------------------------
        LockingLRUCacheStrategy<Object, Object> cache1 = new LockingLRUCacheStrategy<>(10);
        cache1.put("key", "value");

        int expected1 = 1;
        expected1 = 31 * expected1 + "key".hashCode();          // key contribution
        expected1 = 31 * expected1 + "value".hashCode();        // value contribution

        assertEquals("Hash code with a single entry should match manual calculation",
                     expected1, cache1.hashCode());

        // -------------------------------------------------
        // Scenario 2 – single entry where both key and value are null
        // -------------------------------------------------
        LockingLRUCacheStrategy<Object, Object> cache2 = new LockingLRUCacheStrategy<>(10);
        cache2.put(null, null);

        int expected2 = 1;
        expected2 = 31 * expected2 + 0;   // null key contributes 0
        expected2 = 31 * expected2 + 0;   // null value contributes 0

        assertEquals("Hash code with null key/value should be 31*31 (i.e., 961)",
                     expected2, cache2.hashCode());

        // -------------------------------------------------
        // Scenario 3 – two entries to verify order (LRU puts most‑recent at the front)
        // -------------------------------------------------
        LockingLRUCacheStrategy<Object, Object> cache3 = new LockingLRUCacheStrategy<>(10);
        cache3.put("first", 1);   // older entry
        cache3.put("second", 2);  // newer entry – will appear first in the iteration

        int expected3 = 1;
        // newer entry ("second", 2) is visited first
        expected3 = 31 * expected3 + "second".hashCode();
        expected3 = 31 * expected3 + Integer.valueOf(2).hashCode();
        // older entry ("first", 1) is visited next
        expected3 = 31 * expected3 + "first".hashCode();
        expected3 = 31 * expected3 + Integer.valueOf(1).hashCode();

        assertEquals("Hash code with two entries should reflect LRU order (newest first)",
                     expected3, cache3.hashCode());
    }
}
