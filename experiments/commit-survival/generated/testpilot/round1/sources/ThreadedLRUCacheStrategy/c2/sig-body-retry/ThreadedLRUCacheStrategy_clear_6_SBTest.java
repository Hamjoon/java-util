package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_clear_6_SBTest {

    @Test
    public void testClear() throws Exception {
        // -----------------------------------------------------------------
        // Arrange: create a strategy instance.
        // The concrete ThreadedLRUCacheStrategy class does not provide a
        // no‑arg constructor, therefore we instantiate it via reflection.
        // The exact constructor signature may vary between library versions;
        // we try the most common one (int maxSize, long ttlMillis). If that
        // fails we fall back to any accessible constructor with the fewest
        // parameters, supplying default values (0, null, false, etc.).
        // -----------------------------------------------------------------
        ThreadedLRUCacheStrategy<?, ?> strategy = instantiateStrategy();

        // The cache field is private; obtain it via reflection
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> internalCache = (Map<Object, Object>) cacheField.get(strategy);

        // Verify the cache starts empty, then add a test entry
        assertTrue("Cache should start empty", internalCache.isEmpty());
        internalCache.put("testKey", "testValue");
        assertEquals("Cache should contain one entry before clear()", 1, internalCache.size());

        // Act: invoke the clear method under test
        strategy.clear();

        // Assert: the internal cache must be empty after clear()
        assertTrue("Cache should be empty after clear()", internalCache.isEmpty());
    }

    /**
     * Instantiates a ThreadedLRUCacheStrategy using reflection.
     * Tries the most common constructor signatures; if none match,
     * falls back to the first accessible constructor and supplies
     * default values for its parameters.
     */
    private static ThreadedLRUCacheStrategy<?, ?> instantiateStrategy() throws Exception {
        Class<ThreadedLRUCacheStrategy> clazz = ThreadedLRUCacheStrategy.class;

        // 1. Try the (int maxSize, long ttlMillis) signature – the typical one.
        try {
            Constructor<ThreadedLRUCacheStrategy> ctor = clazz.getDeclaredConstructor(int.class, long.class);
            ctor.setAccessible(true);
            return ctor.newInstance(10, 0L);
        } catch (NoSuchMethodException ignored) {
            // continue to other attempts
        }

        // 2. Try a single‑int constructor (maxSize only)
        try {
            Constructor<ThreadedLRUCacheStrategy> ctor = clazz.getDeclaredConstructor(int.class);
            ctor.setAccessible(true);
            return ctor.newInstance(10);
        } catch (NoSuchMethodException ignored) {
            // continue
        }

        // 3. Try a no‑arg constructor (unlikely, but safe)
        try {
            Constructor<ThreadedLRUCacheStrategy> ctor = clazz.getDeclaredConstructor();
            ctor.setAccessible(true);
            return ctor.newInstance();
        } catch (NoSuchMethodException ignored) {
            // continue
        }

        // 4. Fallback: use the constructor with the fewest parameters,
        // supplying generic default values.
        Constructor<?>[] ctors = clazz.getDeclaredConstructors();
        if (ctors.length == 0) {
            throw new IllegalStateException("No constructors found for ThreadedLRUCacheStrategy");
        }

        Constructor<?> best = ctors[0];
        for (Constructor<?> c : ctors) {
            if (c.getParameterCount() < best.getParameterCount()) {
                best = c;
            }
        }
        best.setAccessible(true);
        Object[] defaults = new Object[best.getParameterCount()];
        for (int i = 0; i < defaults.length; i++) {
            Class<?> p = best.getParameterTypes()[i];
            defaults[i] = defaultValue(p);
        }
        @SuppressWarnings("unchecked")
        ThreadedLRUCacheStrategy<?, ?> instance = (ThreadedLRUCacheStrategy<?, ?>) best.newInstance(defaults);
        return instance;
    }

    /**
     * Provides a generic default value for a given type.
     */
    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) return false;
        if (type == byte.class)    return (byte) 0;
        if (type == short.class)   return (short) 0;
        if (type == int.class)     return 0;
        if (type == long.class)    return 0L;
        if (type == float.class)   return 0f;
        if (type == double.class)  return 0d;
        if (type == char.class)    return '\0';
        return null; // should never happen
    }
}
