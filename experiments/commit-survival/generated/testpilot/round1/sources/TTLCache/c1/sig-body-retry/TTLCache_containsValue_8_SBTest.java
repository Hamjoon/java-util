package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_containsValue_8_SBTest {

    @Test
    public void testContainsValue() {
        // Create a TTLCache with a modest size and a long TTL so entries do not expire during the test
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>(5, 60_000L); // 5 entries, 60‑second TTL

        // Populate the cache with several entries, including a null value
        cache.put("first",  1);
        cache.put("second", 2);
        cache.put("third",  null);

        // Positive checks – the values we inserted must be reported as present
        assertTrue("Cache should contain value 1", cache.containsValue(1));
        assertTrue("Cache should contain value 2", cache.containsValue(2));
        assertTrue("Cache should contain a null value", cache.containsValue(null));

        // Negative checks – values that were never added must not be reported as present
        assertFalse("Cache should not contain value 3", cache.containsValue(3));
        assertFalse("Cache should not contain a different object equal to 1", cache.containsValue(new Integer(99)));

        // Verify that containsValue uses equals semantics (different Integer instance with same int value)
        Integer anotherOne = Integer.valueOf(1);
        assertTrue("Cache should contain value equal to another Integer(1)", cache.containsValue(anotherOne));
    }
}
