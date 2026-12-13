package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code ReflectionUtils#setSortedConstructorsCache(Map<Object, Constructor<?>[]>)} method.
 * The test verifies that the internal static cache field is replaced by the supplied map.
 */
public class ReflectionUtils_setSortedConstructorsCache_7_STest {

    // Simple class used for the test – it has a single public constructor.
    public static class Dummy {
        public Dummy() {}
    }

    @Test
    public void testSetSortedConstructorsCache() throws Exception {
        // --------------------------------------------------------------------
        // 1. Build a custom cache map containing a known entry.
        // --------------------------------------------------------------------
        Constructor<?> dummyCtor = Dummy.class.getDeclaredConstructor();
        Map<Object, Constructor<?>[]> customCache = new HashMap<>();
        customCache.put(Dummy.class, new Constructor<?>[]{ dummyCtor });

        // --------------------------------------------------------------------
        // 2. Invoke the method under test.
        // --------------------------------------------------------------------
        ReflectionUtils.setSortedConstructorsCache(customCache);

        // --------------------------------------------------------------------
        // 3. Retrieve the private static field that holds the cache.
        //    The field name in the current implementation of ReflectionUtils is
        //    "sortedConstructorsCache". If the name ever changes, the test will
        //    fail, which is appropriate because the contract of the public
        //    method is to replace that exact field.
        // --------------------------------------------------------------------
        Field cacheField = ReflectionUtils.class.getDeclaredField("sortedConstructorsCache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Constructor<?>[]> actualCache = (Map<Object, Constructor<?>[]>) cacheField.get(null);

        // --------------------------------------------------------------------
        // 4. Verify that the cache reference is exactly the map we supplied.
        // --------------------------------------------------------------------
        assertSame("The internal cache should be the same instance supplied to setSortedConstructorsCache",
                customCache, actualCache);

        // --------------------------------------------------------------------
        // 5. Verify that the entry we placed is present and unchanged.
        // --------------------------------------------------------------------
        Constructor<?>[] storedArray = actualCache.get(Dummy.class);
        assertNotNull("The entry for Dummy.class must be present in the cache", storedArray);
        assertArrayEquals("The stored constructor array must match the one we supplied",
                new Constructor<?>[]{ dummyCtor }, storedArray);
    }
}
