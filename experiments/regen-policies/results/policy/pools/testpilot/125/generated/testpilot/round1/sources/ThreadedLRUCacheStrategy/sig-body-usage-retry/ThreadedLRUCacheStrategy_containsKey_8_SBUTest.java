package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_containsKey_8_SBUTest {

    /**
     * Creates a {@link ThreadedLRUCacheStrategy} instance using reflection.
     * The library has changed its constructors over time – older versions
     * expose a (int, long) constructor, newer ones a (int, long, boolean)
     * constructor, and some releases a no‑arg constructor.  This helper
     * tries the known signatures in order, falling back to the next one if
     * the previous is not present.  It makes the constructor accessible
     * and supplies sensible default arguments.
     */
    private static ThreadedLRUCacheStrategy createCacheStrategy() {
        Class<ThreadedLRUCacheStrategy> clazz = ThreadedLRUCacheStrategy.class;

        // 1) (int maxSize, long ttl, boolean useWeakReferences)
        try {
            Constructor<ThreadedLRUCacheStrategy> ctor =
                    clazz.getDeclaredConstructor(int.class, long.class, boolean.class);
            ctor.setAccessible(true);
            return ctor.newInstance(10, 0L, false);
        } catch (NoSuchMethodException ignored) {
            // continue to next signature
        } catch (Exception e) {
            throw new RuntimeException("Failed to instantiate ThreadedLRUCacheStrategy via (int,long,boolean)", e);
        }

        // 2) (int maxSize, long ttl)
        try {
            Constructor<ThreadedLRUCacheStrategy> ctor =
                    clazz.getDeclaredConstructor(int.class, long.class);
            ctor.setAccessible(true);
            return ctor.newInstance(10, 0L);
        } catch (NoSuchMethodException ignored) {
            // continue to next signature
        } catch (Exception e) {
            throw new RuntimeException("Failed to instantiate ThreadedLRUCacheStrategy via (int,long)", e);
        }

        // 3) (int maxSize)
        try {
            Constructor<ThreadedLRUCacheStrategy> ctor =
                    clazz.getDeclaredConstructor(int.class);
            ctor.setAccessible(true);
            return ctor.newInstance(10);
        } catch (NoSuchMethodException ignored) {
            // continue to next signature
        } catch (Exception e) {
            throw new RuntimeException("Failed to instantiate ThreadedLRUCacheStrategy via (int)", e);
        }

        // 4) no‑arg constructor
        try {
            Constructor<ThreadedLRUCacheStrategy> ctor =
                    clazz.getDeclaredConstructor();
            ctor.setAccessible(true);
            return ctor.newInstance();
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
