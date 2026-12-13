package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_containsValue_8_SBTest {

    @Test
    public void testContainsValue() {
        // Create a TTLCache with a generous max size and TTL (time‑to‑live) so entries do not expire during the test.
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>(100, 60_000L); // 1 minute TTL

        // Populate the cache with a few entries, including a null value.
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("nullValue", null);

        // Positive checks – the values we inserted should be reported as present.
        assertTrue("Cache should contain value 1", cache.containsValue(1));
        assertTrue("Cache should contain value 2", cache.containsValue(2));
        assertTrue("Cache should contain a null value", cache.containsValue(null));

        // Negative checks – values that were never added must not be reported as present.
        assertFalse("Cache should not contain value 3", cache.containsValue(3));
        assertFalse("Cache should not contain a different object with same toString",
                cache.containsValue(Integer.valueOf(1).toString()));
    }
}
