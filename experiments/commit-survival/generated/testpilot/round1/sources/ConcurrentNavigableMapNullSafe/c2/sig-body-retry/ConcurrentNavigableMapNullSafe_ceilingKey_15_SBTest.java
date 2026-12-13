package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_ceilingKey_15_SBTest {

    @Test
    public void testCeilingKey() {
        // Create a null‑safe concurrent navigable map and populate it.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(null, 0);          // explicit null key
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);

        // When the null key is present, ceilingKey(null) must return the null key itself.
        assertNull("Ceiling of null should be the null key itself when it exists", map.ceilingKey(null));

        // Exact matches return the same key.
        assertEquals("Ceiling of existing key 'a' should be 'a'", "a", map.ceilingKey("a"));

        // Keys that are not present should return the least key greater than the argument.
        assertEquals("Ceiling of 'b' should be 'c'", "c", map.ceilingKey("b"));
        assertEquals("Ceiling of 'd' should be 'e'", "e", map.ceilingKey("d"));

        // A key greater than any existing key yields null.
        assertNull("Ceiling of a key beyond the greatest element should be null", map.ceilingKey("z"));

        // Remove the explicit null key and verify that null is now treated as the
        // smallest possible key. According to the current implementation,
        // ceilingKey(null) returns null when the map does not contain a null key.
        map.remove(null);
        assertNull("After removing null key, ceiling of null should be null", map.ceilingKey(null));
    }
}
