package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import com.cedarsoftware.util.CaseInsensitiveString;
import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CaseInsensitiveMap#replaceCache(LRUCache)}.
 */
public class CaseInsensitiveMap_replaceCache_2_SBDTest {

    @Test
    public void testReplaceCache() {
        // Preserve the original cache so we can restore it after the test
        LRUCache originalCache = CaseInsensitiveString.COMMON_STRINGS;

        try {
            // 1. Verify that a non‑null cache replaces the static cache field
            LRUCache mockCache = Mockito.mock(LRUCache.class);
            CaseInsensitiveMap.replaceCache(mockCache);
            assertSame("The COMMON_STRINGS field should be replaced with the provided cache",
                       mockCache, CaseInsensitiveString.COMMON_STRINGS);

            // 2. Verify that passing null throws NullPointerException
            try {
                CaseInsensitiveMap.replaceCache(null);
                fail("replaceCache(null) should throw NullPointerException");
            } catch (NullPointerException expected) {
                // expected exception – test passes
            }
        } finally {
            // Restore the original cache to avoid side‑effects for other tests
            CaseInsensitiveString.COMMON_STRINGS = originalCache;
        }
    }
}
