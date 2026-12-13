package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code putAll} method of {@link TTLCache}.
 */
public class TTLCache_putAll_9_STest {

    @Test
    public void testPutAll() {
        // Create a cache (default TTL is fine for this test)
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>();

        // First map to insert
        Map<String, Integer> first = new HashMap<>();
        first.put("a", 1);
        first.put("b", 2);

        // Put all entries from the first map
        cache.putAll(first);

        // Verify that the entries are present
        assertEquals("Cache should contain 2 entries after first putAll", 2, cache.size());
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(2), cache.get("b"));

        // Add a pre‑existing entry directly to the cache
        cache.put("a", 10); // overwrite "a" with a different value

        // Second map contains an overlapping key ("a") and a new key ("c")
        Map<String, Integer> second = new HashMap<>();
        second.put("a", 5);   // should replace the value 10
        second.put("c", 3);   // new entry

        // Put all entries from the second map
        cache.putAll(second);

        // Verify that overlapping key was updated and new key added
        assertEquals("Cache should now contain 3 entries", 3, cache.size());
        assertEquals("Overlapping key should be updated to the value from second map", Integer.valueOf(5), cache.get("a"));
        assertEquals(Integer.valueOf(2), cache.get("b")); // unchanged
        assertEquals(Integer.valueOf(3), cache.get("c")); // newly added

        // Ensure that modifications to the original map after putAll do not affect the cache
        second.put("d", 4);
        assertNull("Cache must not reflect changes made to the source map after putAll", cache.get("d"));
    }
}
