package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ReflectionUtils_setFieldCache_3_SUTest {

    // simple class used for reflection look‑ups
    private static class Dummy {
        private int value;
    }

    @Test
    public void testSetFieldCache() {
        // 1️⃣ create a fresh cache and install it
        Map<Object, Field> customCache = new ConcurrentHashMap<>();
        ReflectionUtils.setFieldCache(customCache);

        // 2️⃣ invoke a method that should populate the cache
        Field field = ReflectionUtils.getField(Dummy.class, "value");
        assertNotNull("ReflectionUtils.getField should return the field", field);
        assertEquals("Field name must match", "value", field.getName());

        // 3️⃣ verify that the cache we supplied is the one that got populated
        assertTrue("Custom cache must contain the retrieved field",
                customCache.containsValue(field));

        // 4️⃣ sanity check – the cache reference inside ReflectionUtils should be the same object
        // (the internal field is private; we reach it via reflection)
        try {
            java.lang.reflect.Field internalCacheField = ReflectionUtils.class
                    .getDeclaredField("fieldCache");
            internalCacheField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Object, Field> internalCache = (Map<Object, Field>) internalCacheField.get(null);
            assertSame("Internal cache reference must be the custom cache we set",
                    customCache, internalCache);
        } catch (NoSuchFieldException e) {
            // If the implementation uses a different name, fall back to checking any static Map field
            boolean found = false;
            for (java.lang.reflect.Field f : ReflectionUtils.class.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())
                        && Map.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    try {
                        @SuppressWarnings("unchecked")
                        Map<Object, Field> map = (Map<Object, Field>) f.get(null);
                        if (map == customCache) {
                            found = true;
                            break;
                        }
                    } catch (IllegalAccessException iae) {
                        fail("Unable to access static Map field during fallback: " + iae);
                    }
                }
            }
            assertTrue("Custom cache should be stored in a static Map field of ReflectionUtils", found);
        } catch (IllegalAccessException e) {
            fail("Unable to access internal cache field: " + e);
        }
    }
}
