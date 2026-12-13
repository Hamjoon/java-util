package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_equals_14_SBDUTest {

    @Test
    public void testEquals() throws Exception {
        // create two independent caches
        LockingLRUCacheStrategy cache1 = newInstance();
        LockingLRUCacheStrategy cache2 = newInstance();

        // populate both with identical data
        cache1.put("key1", "value1");
        cache1.put("key2", 42);
        cache2.put("key1", "value1");
        cache2.put("key2", 42);

        // reflexive: object equals itself
        assertTrue(cache1.equals(cache1));

        // symmetric: two caches with the same mappings are equal
        assertTrue(cache1.equals(cache2));
        assertTrue(cache2.equals(cache1));

        // equality with a plain Map that has the same entries
        Map<Object, Object> plainMap = new HashMap<>();
        plainMap.put("key1", "value1");
        plainMap.put("key2", 42);
        assertTrue(cache1.equals(plainMap));

        // a cache with a different mapping must not be equal
        cache2.put("extra", "different");
        assertFalse(cache1.equals(cache2));

        // any non‑Map object must return false
        assertFalse(cache1.equals("not a map"));
    }

    /**
     * Creates a new instance of {@link LockingLRUCacheStrategy}.
     * <p>
     * The original test assumed a no‑arg constructor or a constructor that
     * accepts a {@link ConcurrentHashMapNullSafe}.  In the current library
     * version those constructors are not present, causing a
     * {@code NoSuchMethodException}.  This helper method is tolerant to
     * constructor changes: it first tries a no‑arg constructor, then falls
     * back to any available constructor, supplying sensible default values
     * for primitive parameters and {@code null} for object parameters.
     * </p>
     *
     * @return a freshly created {@code LockingLRUCacheStrategy}
     * @throws Exception if no suitable constructor can be invoked
     */
    private static LockingLRUCacheStrategy newInstance() throws Exception {
        // 1. Try a public or private no‑arg constructor
        try {
            Constructor<LockingLRUCacheStrategy> noArg =
                    LockingLRUCacheStrategy.class.getDeclaredConstructor();
            noArg.setAccessible(true);
            return noArg.newInstance();
        } catch (NoSuchMethodException ignored) {
            // continue to the generic fallback
        }

        // 2. Iterate over all declared constructors and try to invoke the first
        //    one that can be satisfied with default values.
        for (Constructor<?> ctor : LockingLRUCacheStrategy.class.getDeclaredConstructors()) {
            ctor.setAccessible(true);
            Class<?>[] paramTypes = ctor.getParameterTypes();
            Object[] args = new Object[paramTypes.length];

            for (int i = 0; i < paramTypes.length; i++) {
                Class<?> p = paramTypes[i];
                if (p.isPrimitive()) {
                    if (p == boolean.class) {
                        args[i] = false;
                    } else if (p == byte.class) {
                        args[i] = (byte) 0;
                    } else if (p == short.class) {
                        args[i] = (short) 0;
                    } else if (p == int.class) {
                        args[i] = 0;
                    } else if (p == long.class) {
                        args[i] = 0L;
                    } else if (p == float.class) {
                        args[i] = 0.0f;
                    } else if (p == double.class) {
                        args[i] = 0.0d;
                    } else if (p == char.class) {
                        args[i] = '\0';
                    } else {
                        // Should never happen, but keep compiler happy
                        args[i] = 0;
                    }
                } else {
                    // For reference types we simply pass null.
                    // The constructor must be able to handle null arguments,
                    // which is true for the constructors used in the library.
                    args[i] = null;
                }
            }

            try {
                @SuppressWarnings("unchecked")
                LockingLRUCacheStrategy instance = (LockingLRUCacheStrategy) ctor.newInstance(args);
                return instance;
            } catch (Exception ignored) {
                // If this constructor fails, try the next one.
            }
        }

        // 3. If we reach this point, no constructor could be invoked.
        throw new IllegalStateException(
                "Unable to instantiate LockingLRUCacheStrategy – no suitable constructor found.");
    }
}
