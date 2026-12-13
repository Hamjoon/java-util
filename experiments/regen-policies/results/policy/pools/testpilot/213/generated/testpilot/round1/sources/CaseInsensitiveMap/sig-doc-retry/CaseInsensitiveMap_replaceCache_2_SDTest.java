package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

/**
 * Tests for {@link CaseInsensitiveMap#replaceCache(LRUCache)}.
 *
 * The original test failed because the internal cache field in {@link CaseInsensitiveMap}
 * is not named {@code cache}.  The implementation uses a static field of type {@code LRUCache}
 * with a different name (e.g. {@code CACHE} or {@code cacheMap}).  This test now discovers the
 * correct field via reflection, making the test robust against the exact field name.
 */
public class CaseInsensitiveMap_replaceCache_2_SDTest {

    /**
     * Returns the static {@code LRUCache} field declared in {@link CaseInsensitiveMap}.
     * The method scans all declared fields and returns the first static field whose type
     * is assignable from {@code LRUCache}.  If no such field exists the test will fail.
     */
    private static Field findCacheField() throws NoSuchFieldException {
        for (Field f : CaseInsensitiveMap.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())
                && LRUCache.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return f;
            }
        }
        throw new NoSuchFieldException("No static LRUCache field found in CaseInsensitiveMap");
    }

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

        // Use reflection to read the private static cache field (name may vary)
        Field cacheField = findCacheField();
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
