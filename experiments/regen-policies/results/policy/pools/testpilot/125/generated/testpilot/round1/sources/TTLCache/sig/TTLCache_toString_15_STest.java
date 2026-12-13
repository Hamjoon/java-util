package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link TTLCache#toString()} implementation.
 */
public class TTLCache_toString_15_STest {

    @Test
    public void testToString() {
        // Create a TTLCache with a generous TTL so the entry does not expire during the test.
        TTLCache<String, String> cache = new TTLCache<>(10_000L); // 10 seconds TTL

        // Populate the cache with a known entry.
        String key = "testKey";
        String value = "testValue";
        cache.put(key, value);

        // Obtain the string representation.
        String representation = cache.toString();

        // Basic sanity checks.
        assertNotNull("toString() should never return null", representation);
        assertFalse("toString() should not be empty", representation.isEmpty());

        // The representation should contain the cache class name (helps ensure we are not getting a
        // default Object.toString()) and the key/value we inserted.
        assertThat("toString() should contain the class name and stored data",
                representation,
                Matchers.allOf(
                        Matchers.containsString(TTLCache.class.getSimpleName()),
                        Matchers.containsString(key),
                        Matchers.containsString(value)
                ));

        // Additionally, verify that the reported size matches the number of entries we added.
        // Many TTLCache implementations include the size in their toString output.
        assertThat("toString() should reflect the correct size",
                representation,
                Matchers.containsString("size=1"));
    }
}
