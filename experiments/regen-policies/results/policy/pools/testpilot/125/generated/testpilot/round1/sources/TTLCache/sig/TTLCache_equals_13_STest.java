package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_equals_13_STest {

    @Test
    public void testEquals() {
        // Create two caches with the same TTL (time‑to‑live) value.
        TTLCache<String, String> cache1 = new TTLCache<>(1000);
        TTLCache<String, String> cache2 = new TTLCache<>(1000);

        // Both caches are empty – they should be equal.
        assertTrue("Two empty caches with the same TTL must be equal", cache1.equals(cache2));
        assertTrue("Symmetry: cache2 should equal cache1", cache2.equals(cache1));

        // Populate both caches with identical entries.
        cache1.put("key1", "value1");
        cache2.put("key1", "value1");
        cache1.put("key2", "value2");
        cache2.put("key2", "value2");

        // Now they contain the same data – equality must hold.
        assertTrue("Caches with identical contents must be equal", cache1.equals(cache2));
        assertTrue("Symmetry after population", cache2.equals(cache1));

        // Change cache2 – add an extra entry.
        cache2.put("extra", "extraValue");
        assertFalse("Caches with different contents must not be equal", cache1.equals(cache2));
        assertFalse("Symmetry after divergence", cache2.equals(cache1));

        // Verify that equals returns false for null and for an unrelated type.
        assertFalse("Cache must not be equal to null", cache1.equals(null));
        assertFalse("Cache must not be equal to an object of a different class", cache1.equals("some string"));
    }
}
