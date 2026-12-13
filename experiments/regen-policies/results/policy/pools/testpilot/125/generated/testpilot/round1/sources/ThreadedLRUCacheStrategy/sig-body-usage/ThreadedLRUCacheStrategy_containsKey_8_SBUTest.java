package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_containsKey_8_SBUTest {

    /**
     * Creates a {@link ThreadedLRUCacheStrategy} instance using reflection.
     * The library provides either a no‑arg constructor or a constructor
     * taking (int maxSize, long ttl).  This helper tries both so the test
     * compiles against any version of the library.
     */
    private static ThreadedLRUCacheStrategy createCacheStrategy() {
        try {
            // Prefer the (int, long) constructor – typical for the library.
            Constructor<ThreadedLRUCacheStrategy> ctor =
                    ThreadedLRUCacheStrategy.class.getDeclaredConstructor(int.class, long.class);
            ctor.setAccessible(true);
            return ctor.newInstance(10, 0L);               // 10 entries, no TTL
        } catch (NoSuchMethodException ignored) {
            // Fall back to a no‑arg constructor if it exists.
            try {
                Constructor<ThreadedLRUCacheStrategy> ctor =
                        ThreadedLRUCacheStrategy.class.getDeclaredConstructor();
                ctor.setAccessible(true);
                return ctor.newInstance();
            } catch (Exception e) {
                throw new RuntimeException("Unable to instantiate ThreadedLRUCacheStrategy", e);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to instantiate ThreadedLRUCacheStrategy", e);
        }
    }

    @Test
    public void testContainsKey() {
        ThreadedLRUCacheStrategy cache = createCacheStrategy();

        // The cache should be empty initially.
        assertFalse("Empty cache must not contain any key", cache.containsKey("alpha"));

        // Insert a key/value pair.
        cache.put("alpha", "first");
        assertTrue("Cache must report true for a key that was put", cache.containsKey("alpha"));

        // A different key that was never added must be reported as absent.
        assertFalse("Cache must report false for a key that was never added", cache.containsKey("beta"));

        // Null keys are not allowed in the underlying ConcurrentHashMapNullSafe;
        // the contract of containsKey should therefore return false rather than throwing.
        assertFalse("Cache must return false for a null key", cache.containsKey(null));

        // Remove the existing key and verify that it is no longer present.
        cache.remove("alpha");
        assertFalse("After removal, the key must no longer be present", cache.containsKey("alpha"));
    }
}
