package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code putAll} method of {@link LRUCache}.
 * The test verifies that:
 * <ul>
 *   <li>All entries from the supplied map are added to the cache.</li>
 *   <li>Existing keys are overwritten with the new values.</li>
 *   <li>The cache size reflects the number of distinct keys after the operation.</li>
 * </ul>
 */
public class LRUCache_putAll_3_SBTest {

    @Test
    public void testPutAll() {
        // Create a cache with a capacity larger than the number of test entries
        LRUCache<String, Integer> cache = new LRUCache<>(5);

        // Seed the cache with a single entry
        cache.put("alpha", 1);

        // Prepare a map containing three entries, one of which duplicates the existing key
        Map<String, Integer> source = new HashMap<>();
        source.put("beta", 2);
        source.put("gamma", 3);
        source.put("alpha", 42); // this should replace the original value for "alpha"

        // Invoke the method under test
        cache.putAll(source);

        // Verify that the cache now contains exactly three distinct keys
        assertEquals("Cache should contain three distinct keys after putAll", 3, cache.size());

        // Verify that the values have been correctly stored/overwritten
        assertEquals("Value for key 'alpha' should be overwritten by putAll", Integer.valueOf(42), cache.get("alpha"));
        assertEquals("Value for key 'beta' should be present", Integer.valueOf(2), cache.get("beta"));
        assertEquals("Value for key 'gamma' should be present", Integer.valueOf(3), cache.get("gamma"));

        // Ensure that a key not supplied to putAll is still absent
        assertNull("Key 'delta' was never added and should be absent", cache.get("delta"));
    }
}
