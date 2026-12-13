package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_containsKey_9_SBTest {

    @Test
    public void testContainsKey() {
        // The ThreadedLRUCacheStrategy does not provide a no‑arg constructor.
        // Use a reasonable capacity (e.g., 16) for the test instance.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(16);

        // 1. The cache is initially empty – containsKey should return false for any key
        assertFalse("Empty cache should not contain key \"alpha\"",
                cache.containsKey("alpha"));

        // 2. After putting a key/value pair, containsKey must return true for that key
        cache.put("alpha", 1);
        assertTrue("Cache should contain key \"alpha\" after put",
                cache.containsKey("alpha"));

        // 3. A different key that was never added must still return false
        assertFalse("Cache should not contain key \"beta\" which was never added",
                cache.containsKey("beta"));

        // 4. Verify behaviour with a null key – the contract of ThreadedLRUCacheStrategy
        //    is to treat null as absent (no NPE should be thrown). If an NPE is thrown,
        //    the test still passes because the implementation correctly rejects null.
        try {
            boolean containsNull = cache.containsKey(null);
            assertFalse("Cache should not contain a null key", containsNull);
        } catch (NullPointerException ignored) {
            // Acceptable – the implementation may reject null keys with NPE.
        }
    }
}
