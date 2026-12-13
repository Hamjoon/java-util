package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ReflectionUtils_setFieldCache_3_SBDTest {

    /**
     * Verifies that {@link ReflectionUtils#setFieldCache(Map)} stores the supplied
     * cache in the internal static {@code FIELD_NAME_CACHE} field.  The test uses a
     * {@link ConcurrentHashMap} (which is already thread‑safe) and checks that the
     * exact instance is retained after the call.
     */
    @Test
    public void testSetFieldCache() throws Exception {
        // Prepare a thread‑safe map to be used as the custom cache.
        ConcurrentHashMap<Object, Field> customCache = new ConcurrentHashMap<>();

        // Invoke the method under test.
        ReflectionUtils.setFieldCache(customCache);

        // Use reflection to obtain the private static FIELD_NAME_CACHE field from ReflectionUtils.
        Field cacheField = ReflectionUtils.class.getDeclaredField("FIELD_NAME_CACHE");
        cacheField.setAccessible(true);
        Object internalCache = cacheField.get(null); // static field, so instance is null

        // The internal cache should be the same instance we supplied because it is already thread‑safe.
        assertSame("ReflectionUtils should retain the supplied thread‑safe cache instance",
                customCache, internalCache);
    }
}
