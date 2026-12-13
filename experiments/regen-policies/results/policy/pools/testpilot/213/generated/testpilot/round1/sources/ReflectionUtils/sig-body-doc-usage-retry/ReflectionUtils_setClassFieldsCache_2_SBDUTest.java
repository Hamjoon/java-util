package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class ReflectionUtils_setClassFieldsCache_2_SBDUTest {

    // simple class used for reflection look‑ups
    private static class TestClass {
        private int intField;
        public String strField;
        protected double dblField;
    }

    @Test
    public void testSetClassFieldsCache() throws Exception {
        // 1️⃣  Create a custom cache implementation (plain HashMap is sufficient for the test)
        Map<Object, Collection<Field>> customCache = new HashMap<>();

        // 2️⃣  Install the custom cache via the public API
        ReflectionUtils.setClassFieldsCache(customCache);

        // 3️⃣  Verify that the internal static cache reference now points to our map.
        //    The field name used by ReflectionUtils is "FIELDS_CACHE" (see source comment).
        Field cacheField = ReflectionUtils.class.getDeclaredField("FIELDS_CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicReference<Map<Object, Collection<Field>>> atomicRef =
                (AtomicReference<Map<Object, Collection<Field>>>) cacheField.get(null);
        Map<Object, Collection<Field>> internalCache = atomicRef.get();

        assertSame("ReflectionUtils should now use the supplied cache instance",
                customCache, internalCache);

        // 4️⃣  Trigger a cache population by calling a method that uses the cache.
        //    getDeclaredFields(Class<?>) populates FIELDS_CACHE with the collection of fields for the class.
        List<Field> fields = ReflectionUtils.getDeclaredFields(TestClass.class);
        assertNotNull("Returned field list must not be null", fields);
        assertEquals("Returned field list size must match the declared fields",
                TestClass.class.getDeclaredFields().length, fields.size());

        // 5️⃣  Verify that the custom cache now contains an entry for TestClass.class
        Collection<Field> cachedFields = customCache.get(TestClass.class);
        assertNotNull("Custom cache should contain an entry for TestClass after lookup", cachedFields);
        assertEquals("Cached collection size must match the declared fields",
                TestClass.class.getDeclaredFields().length, cachedFields.size());

        // 6️⃣  Ensure the cached collection is the same instance that getDeclaredFields returned
        //    (ReflectionUtils typically stores the exact collection it creates).
        assertTrue("The cached collection should contain all fields returned by the API",
                cachedFields.containsAll(fields));
    }
}
