package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class ReflectionUtils_setConstructorCache_6_SBUTest {

    @Test
    public void testSetConstructorCache() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare a custom constructor cache with a known entry.
        // ------------------------------------------------------------
        Map<Object, Constructor<?>> customCache = new ConcurrentHashMap<>();

        // Use Object's public no‑arg constructor as a sample value.
        Constructor<?> objectCtor = Object.class.getConstructor();
        customCache.put(Object.class, objectCtor);

        // ------------------------------------------------------------
        // 2. Install the custom cache via the public API.
        // ------------------------------------------------------------
        ReflectionUtils.setConstructorCache(customCache);

        // ------------------------------------------------------------
        // 3. Reach into ReflectionUtils to obtain the private static cache
        //    field that the API should have swapped.
        // ------------------------------------------------------------
        Field cacheField = ReflectionUtils.class.getDeclaredField("CONSTRUCTOR_CACHE");
        cacheField.setAccessible(true);

        // The field is an AtomicReference holding the actual Map.
        @SuppressWarnings("unchecked")
        AtomicReference<Map<Object, Constructor<?>>> atomicRef =
                (AtomicReference<Map<Object, Constructor<?>>>) cacheField.get(null);
        assertNotNull("AtomicReference holding the constructor cache should not be null", atomicRef);

        // Extract the internal map.
        Map<Object, Constructor<?>> internalCache = atomicRef.get();

        // ------------------------------------------------------------
        // 4. Verify that the internal cache now contains the entry we
        //    placed in the custom map. The exact instance may be wrapped,
        //    but the mapping must be present.
        // ------------------------------------------------------------
        assertNotNull("Internal constructor cache should not be null", internalCache);
        assertTrue("Internal cache should contain the key we added",
                internalCache.containsKey(Object.class));
        assertEquals("Constructor stored in internal cache must match the one we supplied",
                objectCtor, internalCache.get(Object.class));
    }
}
