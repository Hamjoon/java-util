package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import java.util.Collection;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;

public class TTLCache_values_11_STest {

    @Test
    public void testValues() throws Exception {
        // Create a cache with a short TTL (200 ms)
        TTLCache<String, Integer> cache = new TTLCache<>(200);
        // Populate the cache
        cache.put("a", 1);
        cache.put("b", 2);

        // Verify that values() returns both entries before they expire
        Collection<Integer> initialValues = cache.values();
        assertThat(initialValues, containsInAnyOrder(1, 2));

        // Wait long enough for the entries to become stale
        Thread.sleep(300);

        // Explicitly purge stale entries – TTLCache does not automatically
        // remove them on a values() call.
        cache.purgeStaleEntries();

        // After expiration, values() should be empty
        Collection<Integer> afterExpiration = cache.values();
        assertTrue("Expected no values after TTL expiration", afterExpiration.isEmpty());
    }
}
