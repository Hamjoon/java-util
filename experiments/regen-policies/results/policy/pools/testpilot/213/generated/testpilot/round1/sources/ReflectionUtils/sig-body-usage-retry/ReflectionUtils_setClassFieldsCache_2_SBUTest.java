package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class ReflectionUtils_setClassFieldsCache_2_SBUTest {

    @Test
    public void testSetClassFieldsCache() throws Exception {
        // Prepare a custom cache with a known entry
        Map<Object, Collection<Field>> customCache = new HashMap<>();
        // Use the fields of ReflectionUtils itself as dummy data
        Collection<Field> utilsFields = java.util.Arrays.asList(ReflectionUtils.class.getDeclaredFields());
        customCache.put("testKey", utilsFields);

        // Invoke the method under test
        ReflectionUtils.setClassFieldsCache(customCache);

        // Access the private static FIELDS_CACHE field inside ReflectionUtils
        Field cacheField = ReflectionUtils.class.getDeclaredField("FIELDS_CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicReference<Map<Object, Collection<Field>>> atomicRef =
                (AtomicReference<Map<Object, Collection<Field>>>) cacheField.get(null);

        // Retrieve the actual map stored inside the AtomicReference
        Map<Object, Collection<Field>> actualCache = atomicRef.get();

        // Verify that the cache is not null and contains the entry we inserted
        assertNotNull("FIELDS_CACHE should not be null after setClassFieldsCache", actualCache);
        assertTrue("FIELDS_CACHE should contain the test key", actualCache.containsKey("testKey"));
        // The collection stored may be a wrapped version, but its size must match
        assertEquals("Stored collection size should match the one supplied",
                utilsFields.size(),
                actualCache.get("testKey").size());
    }
}
