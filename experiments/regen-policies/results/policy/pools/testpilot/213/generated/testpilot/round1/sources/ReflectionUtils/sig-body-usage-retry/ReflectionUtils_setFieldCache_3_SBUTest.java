package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class ReflectionUtils_setFieldCache_3_SBUTest {

    @Test
    public void testSetFieldCache() throws Exception {
        // Obtain the original cache (the value held inside the AtomicReference) so we can restore it later
        @SuppressWarnings("unchecked")
        AtomicReference<Map<Object, Field>> atomicCache = (AtomicReference<Map<Object, Field>>)
                getStaticFieldValue(ReflectionUtils.class, "FIELD_NAME_CACHE");
        Map<Object, Field> originalCache = atomicCache.get();

        // Create a new cache instance and set it via the public API
        Map<Object, Field> newCache = new ConcurrentHashMap<>();
        ReflectionUtils.setFieldCache(newCache);

        // Verify that the internal cache reference now points to the new map
        @SuppressWarnings("unchecked")
        AtomicReference<Map<Object, Field>> afterSetAtomic = (AtomicReference<Map<Object, Field>>)
                getStaticFieldValue(ReflectionUtils.class, "FIELD_NAME_CACHE");
        Map<Object, Field> afterSetCache = afterSetAtomic.get();

        assertSame("ReflectionUtils should use the cache instance supplied to setFieldCache()", newCache, afterSetCache);

        // Clean‑up: restore the original cache to avoid side‑effects for other tests
        ReflectionUtils.setFieldCache(originalCache);
    }

    /**
     * Utility that uses reflection to read a private static field.
     *
     * @param clazz the class containing the field
     * @param name  the field name
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object getStaticFieldValue(Class<?> clazz, String name) throws Exception {
        Field f = clazz.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(null);
    }
}
