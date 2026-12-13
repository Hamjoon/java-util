package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.fail;

public class LRUCache_putAll_3_SBTest {

    @Test
    public void testPutAll() {
        // Prepare a source map with a few entries
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "one");
        source.put(2, "two");
        source.put(3, "three");

        // Create an LRUCache instance (capacity is arbitrary for this test)
        LRUCache<Integer, String> cache = new LRUCache<>(5);

        // Mock the internal strategy that LRUCache delegates to
        @SuppressWarnings("unchecked")
        ThreadedLRUCacheStrategy<Integer, String> mockStrategy =
                (ThreadedLRUCacheStrategy<Integer, String>) Mockito.mock(ThreadedLRUCacheStrategy.class);

        // Replace the private 'strategy' field with the mock using reflection
        try {
            Field strategyField = LRUCache.class.getDeclaredField("strategy");
            strategyField.setAccessible(true);
            strategyField.set(cache, mockStrategy);
        } catch (Exception e) {
            fail("Unable to inject mock strategy via reflection: " + e);
        }

        // Invoke the method under test
        cache.putAll(source);

        // Verify that the strategy's putAll method was called exactly once with the same map
        Mockito.verify(mockStrategy, Mockito.times(1)).putAll(source);
    }
}
