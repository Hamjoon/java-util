package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_containsKey_8_SBTest {

    @Test
    public void testContainsKey() {
        // Create a cache strategy with a modest capacity.
        ThreadedLRUCacheStrategy<String, String> strategy = new ThreadedLRUCacheStrategy<>(5);

        // The cache should initially be empty.
        assertFalse("Cache should not contain a key that was never added.", strategy.containsKey("alpha"));

        // Add a key/value pair.
        strategy.put("alpha", "first");
        assertTrue("Cache should contain the key after it has been put.", strategy.containsKey("alpha"));

        // A different key that hasn't been added must not be present.
        assertFalse("Cache should not contain unrelated keys.", strategy.containsKey("beta"));

        // Remove the key and verify it is no longer reported as present.
        strategy.remove("alpha");
        assertFalse("Cache should not contain the key after removal.", strategy.containsKey("alpha"));
    }
}
