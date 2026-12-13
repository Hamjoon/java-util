package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_isEmpty_7_STest {

    /**
     * Creates an instance of {@link LockingLRUCacheStrategy} using reflection.
     * The library does not provide a public no‑arg constructor, so we locate the
     * first declared constructor and invoke it with default values (zero / false / null)
     * for its parameters.
     */
    @SuppressWarnings("unchecked")
    private static <K, V> LockingLRUCacheStrategy<K, V> createStrategyInstance() throws Exception {
        Constructor<?>[] ctors = LockingLRUCacheStrategy.class.getDeclaredConstructors();
        if (ctors.length == 0) {
            throw new IllegalStateException("No constructors found for LockingLRUCacheStrategy");
        }
        Constructor<?> ctor = ctors[0];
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
                    args[i] = 0f;
                } else if (p == double.class) {
                    args[i] = 0d;
                } else if (p == char.class) {
                    args[i] = '\0';
                } else {
                    args[i] = 0; // fallback for any other primitive
                }
            } else {
                args[i] = null; // object parameters – null is acceptable for the test
            }
        }

        return (LockingLRUCacheStrategy<K, V>) ctor.newInstance(args);
    }

    @Test
    public void testIsEmpty() throws Exception {
        // Obtain a fresh instance via reflection (the library does not expose a public no‑arg ctor).
        LockingLRUCacheStrategy<Object, Object> strategy = createStrategyInstance();

        // Initially the cache must be empty.
        assertTrue("Cache should be empty immediately after construction", strategy.isEmpty());

        // Use reflection to inject a non‑empty backing map.
        Field mapField = LockingLRUCacheStrategy.class.getDeclaredField("map");
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> nonEmptyMap = new ConcurrentHashMapNullSafe<>();
        nonEmptyMap.put("testKey", "testValue");

        // Replace the internal map with the one that already contains an entry.
        mapField.set(strategy, nonEmptyMap);

        // Now the cache must report that it is not empty.
        assertFalse("Cache should report non‑empty after a entry is injected", strategy.isEmpty());

        // Clear the injected map and verify that the cache becomes empty again.
        nonEmptyMap.clear();
        assertTrue("Cache should be empty after clearing the internal map", strategy.isEmpty());
    }
}
