package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_containsValue_8_SBTest {

    @Test
    public void testContainsValue() {
        // Create a cache with a generous TTL so entries do not expire during the test
        // Explicitly specify the generic type arguments on the constructor to avoid
        // type‑inference issues with the diamond operator.
        TTLCache<Integer, String> cache = new TTLCache<Integer, String>(10, 60_000L); // maxSize=10, ttl=60 seconds

        // Populate the cache
        cache.put(1, "alpha");
        cache.put(2, "beta");
        cache.put(3, null); // also test a null value

        // Positive checks
        assertTrue("Cache should contain value \"alpha\"", cache.containsValue("alpha"));
        assertTrue("Cache should contain value \"beta\"",  cache.containsValue("beta"));
        assertTrue("Cache should contain a null value",   cache.containsValue(null));

        // Negative checks
        assertFalse("Cache should not contain value \"gamma\"", cache.containsValue("gamma"));
        assertFalse("Cache should not contain value of a different type", cache.containsValue(123));

        // Ensure that containsValue does not mistakenly match keys
        assertFalse("Cache should not treat a key as a value", cache.containsValue(1));
    }
}
