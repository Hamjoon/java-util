package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link CaseInsensitiveMap#replaceCache(LRUCache)}.
 */
public class CaseInsensitiveMap_replaceCache_2_SDTest {

    @Test
    public void testReplaceCache() throws Exception {
        // --------------------------------------------------------------------
        // 1. Verify normal map behaviour before cache replacement
        // --------------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("FirstKey", 1);
        assertEquals("Value should be retrievable case‑insensitively before cache swap",
                Integer.valueOf(1), map.get("firstkey"));

        // --------------------------------------------------------------------
        // 2. Replace the internal cache with a mock and verify the field is updated
        // --------------------------------------------------------------------
        LRUCache mockCache = Mockito.mock(LRUCache.class);
        CaseInsensitiveMap.replaceCache(mockCache);

        // Use reflection to read the private static cache field
        Field cacheField = CaseInsensitiveMap.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        Object actualCache = cacheField.get(null);
        assertSame("The static cache field should now reference the mock cache",
                mockCache, actualCache);

        // --------------------------------------------------------------------
        // 3. Verify that the map continues to work after the cache swap
        // --------------------------------------------------------------------
        map.put("SecondKey", 2);
        assertEquals("New entry should be retrievable case‑insensitively after cache swap",
                Integer.valueOf(2), map.get("secondkey"));
        // Existing entry must still be valid
        assertEquals("Existing entry must remain valid after cache swap",
                Integer.valueOf(1), map.get("FIRSTKEY"));

        // --------------------------------------------------------------------
        // 4. Verify that a null argument causes NullPointerException
        // --------------------------------------------------------------------
        try {
            CaseInsensitiveMap.replaceCache(null);
            fail("replaceCache(null) should throw NullPointerException");
        } catch (NullPointerException ignored) {
            // expected
        }
    }
}
