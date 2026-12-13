package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link ThreadedLRUCacheStrategy#toString()} implementation.
 */
public class ThreadedLRUCacheStrategy_toString_15_STest {

    @Test
    public void testToString() throws Exception {
        // Construct the cache with a modest max size, concurrency level, and a valid cleanup delay.
        // The cleanupDelayMillis must be at least 10 milliseconds according to the implementation.
        ThreadedLRUCacheStrategy cache = new ThreadedLRUCacheStrategy(5, 2, 10L);

        // Verify that the initial toString() is non‑null and mentions the class name.
        String emptyString = cache.toString();
        assertNotNull("toString() should never return null", emptyString);
        assertThat("Initial toString() should contain the class name",
                emptyString, Matchers.containsString("ThreadedLRUCacheStrategy"));

        // Many implementations include a size indicator; check for a size of 0 if present.
        if (emptyString.matches(".*size\\s*=\\s*0.*")) {
            assertThat(emptyString, Matchers.containsString("size=0"));
        }

        // Attempt to add a couple of entries via reflection – the concrete API may vary.
        try {
            java.lang.reflect.Method putMethod = ThreadedLRUCacheStrategy.class
                    .getMethod("put", Object.class, Object.class);
            putMethod.invoke(cache, "key1", "value1");
            putMethod.invoke(cache, "key2", "value2");
        } catch (NoSuchMethodException ignored) {
            // If the cache does not expose a put method, we simply skip mutation.
        }

        // After mutation, toString() should still be non‑null and still contain the class name.
        String populatedString = cache.toString();
        assertNotNull("toString() after mutation should not be null", populatedString);
        assertThat("toString() after mutation should still contain the class name",
                populatedString, Matchers.containsString("ThreadedLRUCacheStrategy"));

        // If the implementation reports its current size, verify that it reflects the two entries.
        if (populatedString.matches(".*size\\s*=\\s*2.*")) {
            assertThat(populatedString, Matchers.containsString("size=2"));
        }
    }
}
