package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.HashMap;
import java.util.Map;

public class TTLCache_putAll_9_SBTest {

    @Test
    public void testPutAll() {
        // Create a TTLCache with a generous TTL so entries do not expire during the test
        TTLCache<String, Integer> realCache = new TTLCache<>(1000L);
        // Spy on the cache to verify that put(...) is invoked for each map entry
        TTLCache<String, Integer> cache = Mockito.spy(realCache);

        // Prepare a map with several entries
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);

        // Call the method under test
        cache.putAll(source);

        // Verify that put was called exactly once for each key/value pair
        for (Map.Entry<String, Integer> e : source.entrySet()) {
            Mockito.verify(cache, Mockito.times(1)).put(e.getKey(), e.getValue());
        }

        // Verify that the entries are now present in the cache
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertEquals(Integer.valueOf(3), cache.get("three"));
    }
}
