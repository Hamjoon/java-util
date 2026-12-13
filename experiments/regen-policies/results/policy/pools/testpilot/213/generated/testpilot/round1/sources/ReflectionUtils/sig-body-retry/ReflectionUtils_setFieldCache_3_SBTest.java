package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class ReflectionUtils_setFieldCache_3_SBTest {

    @Test
    public void testSetFieldCache() throws Exception {
        // Prepare a map with a known entry
        Map<Object, Field> testMap = new HashMap<>();
        Field sampleField = String.class.getDeclaredField("value"); // any existing field
        Object key = "sampleKey";
        testMap.put(key, sampleField);

        // Invoke the method under test
        ReflectionUtils.setFieldCache(testMap);

        // Use reflection to obtain the private static FIELD_NAME_CACHE field from ReflectionUtils
        Field cacheField = ReflectionUtils.class.getDeclaredField("FIELD_NAME_CACHE");
        cacheField.setAccessible(true);
        Object cacheObj = cacheField.get(null);

        // The cache is expected to be an AtomicReference holding the actual map
        assertNotNull("FIELD_NAME_CACHE should not be null", cacheObj);
        assertTrue("FIELD_NAME_CACHE should be an AtomicReference",
                cacheObj instanceof AtomicReference);

        @SuppressWarnings("unchecked")
        AtomicReference<Map<Object, Field>> ref = (AtomicReference<Map<Object, Field>>) cacheObj;
        Map<Object, Field> internalCache = ref.get();

        // Verify that the internal cache is a synchronized wrapper
        assertNotNull("Internal cache should not be null", internalCache);
        assertTrue("Internal cache should be a synchronized map",
                internalCache.getClass().getName().contains("SynchronizedMap"));

        // Verify that the entry we added is present in the internal cache
        assertTrue("Internal cache should contain the test key", internalCache.containsKey(key));
        assertEquals("Field stored in cache should match the one we supplied",
                sampleField, internalCache.get(key));

        // The internal cache should not be the same instance as the map we passed (it should be wrapped)
        assertNotSame("Internal cache should be a wrapped version, not the original map",
                testMap, internalCache);
    }
}
