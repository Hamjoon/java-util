package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class LRUCache_get_2_SBTest {

    @Test
    public void testGet() throws Exception {
        // Create a cache instance (capacity 5 – the exact value is irrelevant for this test)
        LRUCache<String, Integer> cache = new LRUCache<>(5);

        // Mock the underlying strategy that LRUCache delegates to
        @SuppressWarnings("unchecked")
        ThreadedLRUCacheStrategy<String, Integer> mockStrategy =
                (ThreadedLRUCacheStrategy<String, Integer>) Mockito.mock(ThreadedLRUCacheStrategy.class);

        // Define behaviour of the mock: key "one" maps to 1, key "missing" maps to null
        Mockito.when(mockStrategy.get("one")).thenReturn(1);
        Mockito.when(mockStrategy.get("missing")).thenReturn(null);

        // Inject the mock strategy into the cache via reflection (the field is private)
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cache, mockStrategy);

        // ---- Exercise the method under test ----
        Integer valuePresent = cache.get("one");
        Integer valueAbsent  = cache.get("missing");

        // ---- Verify results ----
        assertEquals(Integer.valueOf(1), valuePresent);
        assertNull(valueAbsent);

        // Verify that the cache really delegated to the strategy exactly once per key
        Mockito.verify(mockStrategy, Mockito.times(1)).get("one");
        Mockito.verify(mockStrategy, Mockito.times(1)).get("missing");
        Mockito.verifyNoMoreInteractions(mockStrategy);
    }
}
