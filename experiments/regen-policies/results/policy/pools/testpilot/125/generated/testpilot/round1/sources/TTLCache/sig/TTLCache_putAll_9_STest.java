package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Collections;

/**
 * Tests for {@link TTLCache#putAll(Map)}.
 */
public class TTLCache_putAll_9_STest {

    @Test
    public void testPutAll() {
        // Create a TTLCache with a generous TTL so entries do not expire during the test.
        TTLCache<String, Integer> cache = new TTLCache<>(10_000L);

        // 1. Verify that putAll adds all entries from the supplied map.
        Map<String, Integer> initialMap = new HashMap<>();
        initialMap.put("one", 1);
        initialMap.put("two", 2);
        cache.putAll(initialMap);

        assertEquals("Cache should contain two entries after first putAll", 2, cache.size());
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));

        // 2. Verify that putAll overwrites existing keys with new values.
        Map<String, Integer> overwriteMap = Collections.singletonMap("one", 10);
        cache.putAll(overwriteMap);
        assertEquals("Cache size should remain unchanged after overwriting an existing key", 2, cache.size());
        assertEquals("Value for key 'one' should be overwritten", Integer.valueOf(10), cache.get("one"));
        assertEquals("Value for key 'two' should stay unchanged", Integer.valueOf(2), cache.get("two"));

        // 3. Verify that a null argument results in a NullPointerException.
        try {
            cache.putAll(null);
            fail("Expected NullPointerException when calling putAll with null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes.
        }
    }
}
