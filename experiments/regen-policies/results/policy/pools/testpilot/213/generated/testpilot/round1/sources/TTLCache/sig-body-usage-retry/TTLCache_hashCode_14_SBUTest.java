package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

/**
 * Tests the {@code hashCode()} implementation of {@link TTLCache}.
 */
public class TTLCache_hashCode_14_SBUTest {

    @Test
    public void testHashCode() {
        // Create a TTLCache with a modest size and TTL (values are irrelevant for hashCode)
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>(10, 1000L);

        // Populate the cache – include a null key/value to verify null‑handling logic
        cache.put("alpha", 1);
        cache.put("beta", 2);
        cache.put(null, null);

        // Compute the expected hash code using the same algorithm that TTLCache.hashCode() uses.
        int expected = 1;
        for (Map.Entry<String, Integer> e : cache.entrySet()) {
            Object key = e.getKey();
            Object value = e.getValue();
            expected = 31 * expected + (key == null ? 0 : key.hashCode());
            expected = 31 * expected + (value == null ? 0 : value.hashCode());
        }

        // Verify that the cache's hashCode matches the manually calculated value.
        assertEquals("hashCode should match manual calculation", expected, cache.hashCode());

        // Changing the contents must change the hash code.
        int hashBefore = cache.hashCode();
        cache.put("gamma", 3);               // add a new entry
        int hashAfterAdd = cache.hashCode();
        assertThat("hashCode must change after adding an entry", hashAfterAdd,
                Matchers.not(Matchers.equalTo(hashBefore)));

        // Removing an entry must also affect the hash code.
        cache.remove("alpha");
        int hashAfterRemove = cache.hashCode();
        assertThat("hashCode must change after removing an entry", hashAfterRemove,
                Matchers.not(Matchers.equalTo(hashAfterAdd)));
    }
}
