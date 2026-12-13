package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class ReflectionUtils_setClassFieldsCache_2_SBTest {

    @Test
    public void testSetClassFieldsCache() throws Exception {
        // -----------------------------------------------------------------
        // 1. Capture the original cache (the field is an AtomicReference) so we can restore it after the test.
        // -----------------------------------------------------------------
        Field cacheField = ReflectionUtils.class.getDeclaredField("FIELDS_CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicReference<Map<Object, Collection<java.lang.reflect.Field>>> cacheRef =
                (AtomicReference<Map<Object, Collection<java.lang.reflect.Field>>>) cacheField.get(null);
        Map<Object, Collection<java.lang.reflect.Field>> originalCache = cacheRef.get();

        // -----------------------------------------------------------------
        // 2. Build a new cache map with a known entry.
        // -----------------------------------------------------------------
        Map<Object, Collection<java.lang.reflect.Field>> newCache = new HashMap<>();
        // Use a dummy key – any object works.
        String dummyKey = "dummyKey";
        // Use an empty collection of Fields (the content is irrelevant for this test).
        Collection<java.lang.reflect.Field> dummyFields = Collections.emptyList();
        newCache.put(dummyKey, dummyFields);

        try {
            // -----------------------------------------------------------------
            // 3. Invoke the method under test.
            // -----------------------------------------------------------------
            ReflectionUtils.setClassFieldsCache(newCache);

            // -----------------------------------------------------------------
            // 4. Retrieve the internal cache and verify it now contains the entry
            //    we supplied. The internal cache is stored inside the AtomicReference,
            //    so we obtain its current value.
            // -----------------------------------------------------------------
            Map<Object, Collection<java.lang.reflect.Field>> internalCache = cacheRef.get();

            assertNotNull("Internal cache should not be null after setClassFieldsCache", internalCache);
            assertTrue("Internal cache should contain the dummy key we added",
                    internalCache.containsKey(dummyKey));
            assertEquals("The collection associated with the dummy key should match",
                    dummyFields, internalCache.get(dummyKey));
        } finally {
            // -----------------------------------------------------------------
            // 5. Restore the original cache to avoid side‑effects for other tests.
            // -----------------------------------------------------------------
            ReflectionUtils.setClassFieldsCache(originalCache);
        }
    }
}
