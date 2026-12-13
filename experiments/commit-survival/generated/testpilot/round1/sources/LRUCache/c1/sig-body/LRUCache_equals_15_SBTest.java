package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LRUCacheStrategy;
import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LRUCache_equals_15_SBTest {

    @Test
    public void testEquals() {
        // 1. Reflexive equality – the cache should be equal to itself.
        LRUCache<String, String> selfCache = new LRUCache<>(5, mock(LRUCacheStrategy.class));
        assertTrue("Cache must be equal to itself", selfCache.equals(selfCache));

        // 2. Non‑Map argument – should return false.
        assertFalse("Cache must not be equal to a non‑Map object", selfCache.equals("not a map"));

        // 3. Equality delegated to the strategy.
        @SuppressWarnings("unchecked")
        LRUCacheStrategy<String, String> strategy = mock(LRUCacheStrategy.class);
        LRUCache<String, String> cache = new LRUCache<>(5, strategy);

        Map<String, String> otherMap = new HashMap<>();
        otherMap.put("key", "value");

        // 3a. Strategy reports true.
        when(strategy.equals(otherMap)).thenReturn(true);
        assertTrue("Cache should be equal when strategy returns true", cache.equals(otherMap));

        // 3b. Strategy reports false.
        when(strategy.equals(otherMap)).thenReturn(false);
        assertFalse("Cache should not be equal when strategy returns false", cache.equals(otherMap));
    }
}
