package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link TTLCache#toString()} implementation.
 *
 * The test verifies that:
 * <ul>
 *   <li>The string representation contains the entries that have been added.</li>
 *   <li>Entries that have expired are no longer present in the string representation.</li>
 *   <li>An empty cache yields a non‑null, sensible string (e.g., "{}").</li>
 * </ul>
 */
public class TTLCache_toString_15_SUTest {

    @Test
    public void testToString() throws Exception {
        // Create a TTLCache with a very short TTL (200 ms) so we can test expiration.
        TTLCache<String, String> cache = new TTLCache<>(200L);

        // Populate the cache with two entries.
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // Verify that the toString() output contains both entries.
        String beforeExpiration = cache.toString();
        assertNotNull("toString() must not return null", beforeExpiration);
        assertThat("String representation should contain first entry",
                beforeExpiration, Matchers.containsString("key1=value1"));
        assertThat("String representation should contain second entry",
                beforeExpiration, Matchers.containsString("key2=value2"));

        // Wait long enough for the entries to expire.
        Thread.sleep(250L);

        // Access the entries (or any other cache operation) to force the cache
        // to purge expired items.  The TTLCache implementation removes expired
        // entries lazily on read/write operations.
        cache.get("key1");
        cache.get("key2");

        // After expiration the cache should be empty; toString() must reflect that.
        String afterExpiration = cache.toString();
        assertNotNull("toString() must not return null after expiration", afterExpiration);
        // The exact format may vary (e.g., "{}" or "TTLCache{}"), so we only assert that
        // the previously inserted key/value pairs are absent.
        assertFalse("Expired key1 must not appear in toString()",
                afterExpiration.contains("key1=value1"));
        assertFalse("Expired key2 must not appear in toString()",
                afterExpiration.contains("key2=value2"));
        // The representation of an empty cache should contain empty braces.
        assertThat("Empty cache should be represented with empty braces",
                afterExpiration, Matchers.containsString("{}"));
    }
}
