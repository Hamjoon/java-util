package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_equals_13_STest {

    @Test
    public void testEquals() {
        // Use a constructor that supplies a max size (TTL of 0 means no expiration)
        TTLCache<String, String> cache1 = new TTLCache<>(10);
        TTLCache<String, String> cache2 = new TTLCache<>(10);

        // Create two empty caches – they should be equal
        assertTrue("Two empty caches must be equal", cache1.equals(cache2));
        assertTrue("Equality must be symmetric", cache2.equals(cache1));

        // Equality with null and unrelated type must be false
        assertFalse("Cache must not be equal to null", cache1.equals(null));
        assertFalse("Cache must not be equal to an unrelated object", cache1.equals("some string"));

        // Add a single entry to one cache – they must now differ
        cache1.put("key1", "value1");
        assertFalse("Caches with different contents must not be equal", cache1.equals(cache2));
        assertFalse("Symmetry: second cache must also report inequality", cache2.equals(cache1));

        // Add the same entry to the second cache – they become equal again
        cache2.put("key1", "value1");
        assertTrue("Caches with identical contents must be equal", cache1.equals(cache2));
        assertTrue("Symmetry after adding same entry", cache2.equals(cache1));

        // Add a second, different entry to the second cache – inequality again
        cache2.put("key2", "value2");
        assertFalse("Caches with different number of entries must not be equal", cache1.equals(cache2));
        assertFalse("Symmetry after second cache gets extra entry", cache2.equals(cache1));

        // Bring the second cache back to the same state as the first
        cache2.remove("key2");
        assertTrue("Caches should be equal after removing the extra entry", cache1.equals(cache2));
        assertTrue("Symmetry after removal", cache2.equals(cache1));

        // Verify that modifying a value changes equality
        cache2.put("key1", "differentValue");
        assertFalse("Caches with same keys but different values must not be equal", cache1.equals(cache2));
        assertFalse("Symmetry after value change", cache2.equals(cache1));

        // Restore original value and confirm equality again
        cache2.put("key1", "value1");
        assertTrue("Caches must be equal after restoring identical values", cache1.equals(cache2));
        assertTrue("Symmetry after restoration", cache2.equals(cache1));
    }
}
