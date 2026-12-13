package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class TTLCache_putAll_9_SBTest {

    @Test
    public void testPutAll() {
        // Arrange: create a TTLCache and a source map with several entries
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>();
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);

        // Act: put all entries from the source map into the cache
        cache.putAll(source);

        // Assert: the cache now contains exactly the entries from the source map
        assertEquals("Cache size should match source map size after putAll", source.size(), cache.size());
        for (Map.Entry<String, Integer> e : source.entrySet()) {
            assertEquals("Cache should return the correct value for key " + e.getKey(),
                         e.getValue(), cache.get(e.getKey()));
        }

        // Modify the original map after the putAll call and verify the cache is unaffected
        source.put("four", 4);
        assertNull("Cache should not contain entries added to the source map after putAll",
                   cache.get("four"));
        assertEquals("Cache size should remain unchanged after source map mutation",
                     3, cache.size());
    }
}
