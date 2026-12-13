package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ReflectionUtils_setFieldCache_3_SBDTest {

    /**
     * Verifies that {@link ReflectionUtils#setFieldCache(Map)} copies the supplied
     * entries into the internal static {@code FIELD_NAME_CACHE} field.  The method
     * does not keep a direct reference to the supplied map (it creates its own
     * thread‑safe cache), so the test checks that the contents are transferred
     * correctly.
     */
    @Test
    public void testSetFieldCacheCopiesEntries() throws Exception {
        // Prepare a thread‑safe map with a known entry.
        ConcurrentHashMap<Object, Field> customCache = new ConcurrentHashMap<>();
        Field sampleField = String.class.getDeclaredField("value"); // any existing field
        customCache.put("sampleKey", sampleField);

        // Invoke the method under test.
        ReflectionUtils.setFieldCache(customCache);

        // Use reflection to obtain the private static FIELD_NAME_CACHE field from ReflectionUtils.
        Field cacheField = ReflectionUtils.class.getDeclaredField("FIELD_NAME_CACHE");
        cacheField.setAccessible(true);
        Object internalCacheObj = cacheField.get(null); // static field, so instance is null

        // Verify that the internal cache exists and is a Map.
        assertNotNull("FIELD_NAME_CACHE should not be null after setFieldCache", internalCacheObj);
        assertTrue("FIELD_NAME_CACHE should be a Map", internalCacheObj instanceof Map);

        @SuppressWarnings("unchecked")
        Map<Object, Field> internalCache = (Map<Object, Field>) internalCacheObj;

        // The internal cache should contain the entry we placed in the custom cache.
        assertEquals("Internal cache should contain exactly one entry", 1, internalCache.size());
        assertSame("The field stored in the internal cache should be the same instance we supplied",
                sampleField, internalCache.get("sampleKey"));
    }
}
