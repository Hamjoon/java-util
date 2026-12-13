package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

public class ReflectionUtils_setSortedConstructorsCache_7_SBDTest {

    @Test
    public void testSetSortedConstructorsCache() throws Exception {
        // Prepare a thread‑safe map that will be used as the custom cache.
        Map<Object, Constructor<?>[]> customCache = new ConcurrentHashMap<>();

        // Preserve the original cache so we can restore it after the test.
        Field cacheField = ReflectionUtils.class.getDeclaredField("SORTED_CONSTRUCTORS_CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Constructor<?>[]> originalCache = (Map<Object, Constructor<?>[]>) cacheField.get(null);

        try {
            // Invoke the method under test.
            ReflectionUtils.setSortedConstructorsCache(customCache);

            // Verify that the static field now references the map we supplied.
            @SuppressWarnings("unchecked")
            Map<Object, Constructor<?>[]> afterCache = (Map<Object, Constructor<?>[]>) cacheField.get(null);
            assertSame("The sorted constructors cache should be replaced by the supplied map",
                    customCache, afterCache);
        } finally {
            // Restore the original cache to avoid side‑effects for other tests.
            // The ReflectionUtils class uses a private static final field, but we can still
            // reset it via reflection because the test runs in the same JVM.
            Field modifiersField = Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(cacheField, cacheField.getModifiers() & ~Modifier.FINAL);
            cacheField.set(null, originalCache);
        }
    }
}
