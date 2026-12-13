package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Arrays;

/**
 * Tests for {@link ThreadedLRUCacheStrategy#keySet()}.
 */
public class ThreadedLRUCacheStrategy_keySet_11_STest {

    @Test
    public void testKeySet() {
        // Create a cache strategy instance (explicit generic type arguments are required)
        ThreadedLRUCacheStrategy<String, Integer> strategy = new ThreadedLRUCacheStrategy<String, Integer>();

        // Populate the cache with a few entries
        strategy.put("a", 1);
        strategy.put("b", 2);

        // Obtain the key set view
        Set<String> keySet = strategy.keySet();

        // Basic sanity checks
        assertNotNull("keySet should not be null", keySet);
        assertEquals("keySet should contain exactly two keys", 2, keySet.size());
        assertTrue("keySet should contain key 'a'", keySet.contains("a"));
        assertTrue("keySet should contain key 'b'", keySet.contains("b"));
        assertTrue("keySet should contain exactly the expected keys",
                keySet.containsAll(Arrays.asList("a", "b")));

        // Verify that the keySet is a live view – attempt to remove a key via the set
        boolean removalSupported;
        try {
            boolean removed = keySet.remove("a");
            removalSupported = true;
            assertTrue("remove(\"a\") should report true when supported", removed);
        } catch (UnsupportedOperationException e) {
            removalSupported = false;
        }

        if (removalSupported) {
            // When removal is supported the underlying cache must reflect the change
            assertNull("Entry for 'a' should be gone after removal via keySet", strategy.get("a"));
            assertEquals("keySet size should shrink after removal", 1, keySet.size());
            assertFalse("keySet should no longer contain 'a'", keySet.contains("a"));
        } else {
            // When removal is not supported the cache must remain unchanged
            assertEquals("Cache should still contain two entries when removal is unsupported", 2, strategy.size());
            assertTrue("keySet should still contain 'a' when removal is unsupported", keySet.contains("a"));
        }

        // Add another entry and verify that the keySet reflects the new key
        strategy.put("c", 3);
        assertTrue("keySet should contain newly added key 'c'", keySet.contains("c"));

        // Expected size after the optional removal and the new addition
        int expectedSize = removalSupported ? 2 : 3;
        assertEquals("keySet size should match expected size after addition", expectedSize, keySet.size());
    }
}
