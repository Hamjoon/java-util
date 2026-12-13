package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_put_1_SBTest {

    @Test
    public void testPut() {
        // Create a TTLCache with a max size of 2 entries and a TTL of 1 second.
        // Explicit generic type arguments are required for compatibility with older Java versions.
        TTLCache<String, String> cache = new TTLCache<String, String>(2, 1000L);

        // 1. Simple put – verify that the value can be retrieved.
        cache.put("a", "1");
        assertEquals("1", cache.get("a"));

        // 2. Put a second entry – still within maxSize.
        cache.put("b", "2");
        assertEquals("2", cache.get("b"));
        assertEquals("1", cache.get("a")); // both entries present

        // 3. Put a third entry – should trigger LRU eviction of the least‑recently‑used key ("a").
        cache.put("c", "3");
        assertNull("Entry 'a' should have been evicted due to maxSize limit", cache.get("a"));
        assertEquals("2", cache.get("b"));
        assertEquals("3", cache.get("c"));

        // 4. Replace an existing key – put should return the previous value and update the stored value.
        String previous = cache.put("b", "22");
        assertEquals("2", previous);
        assertEquals("22", cache.get("b"));
    }
}
