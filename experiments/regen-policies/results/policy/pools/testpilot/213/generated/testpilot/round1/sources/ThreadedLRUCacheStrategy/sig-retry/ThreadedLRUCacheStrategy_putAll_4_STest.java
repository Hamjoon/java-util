package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_putAll_4_STest {

    @Test
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void testPutAll() throws Exception {
        // The generic constructor of ThreadedLRUCacheStrategy does not match the
        // diamond‑operator usage in the original test, so we instantiate it as a
        // raw type and suppress the unchecked warnings.
        ThreadedLRUCacheStrategy cache = new ThreadedLRUCacheStrategy(100);

        // First map – two entries.
        Map<Integer, String> first = new HashMap<>();
        first.put(1, "one");
        first.put(2, "two");

        // Put all entries from the first map.
        cache.putAll(first);

        // Verify that the internal map now contains the two entries.
        Map<?, ?> internalMap = getInternalMap(cache);
        assertEquals("Internal map should contain 2 entries after first putAll", 2, internalMap.size());
        assertEquals("one", internalMap.get(1));
        assertEquals("two", internalMap.get(2));

        // Second map – one new entry and one overlapping entry with a new value.
        Map<Integer, String> second = new HashMap<>();
        second.put(2, "TWO");   // overlapping key, new value
        second.put(3, "three"); // new key

        // Put all entries from the second map.
        cache.putAll(second);

        // Verify that the internal map now contains three entries,
        // that the overlapping key was updated, and the new key was added.
        internalMap = getInternalMap(cache);
        assertEquals("Internal map should contain 3 entries after second putAll", 3, internalMap.size());
        assertEquals("TWO", internalMap.get(2));   // value should be updated
        assertEquals("three", internalMap.get(3)); // new entry should be present
        assertEquals("one", internalMap.get(1));   // unchanged entry should still be present
    }

    /**
     * Uses reflection to obtain the private field that stores the cache entries.
     * The implementation of {@link ThreadedLRUCacheStrategy} keeps its data in a field
     * named {@code map}. If the field name changes, this helper will need to be updated.
     */
    @SuppressWarnings("unchecked")
    private static Map<?, ?> getInternalMap(ThreadedLRUCacheStrategy<?, ?> cache) throws Exception {
        Field mapField;
        try {
            mapField = ThreadedLRUCacheStrategy.class.getDeclaredField("map");
        } catch (NoSuchFieldException e) {
            // Fallback to the name used in older versions.
            mapField = ThreadedLRUCacheStrategy.class.getDeclaredField("cacheMap");
        }
        mapField.setAccessible(true);
        Object mapObj = mapField.get(cache);
        assertNotNull("Internal map field should not be null", mapObj);
        return (Map<?, ?>) mapObj;
    }
}
