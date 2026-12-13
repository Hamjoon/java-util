package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests the {@code ReflectionUtils#setSortedConstructorsCache(Map<Object, Constructor<?>[]>)} method.
 * The test verifies that the internal static cache field is replaced by the supplied map,
 * without relying on the exact field name (which may vary between library versions).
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
        // 3. Locate the static field that actually stores the cache.
        //    The field name may differ across versions, so we locate it by
        //    type (Map) and by identity (the field's value must be the same
        //    instance we supplied).
        // --------------------------------------------------------------------
        Field[] fields = ReflectionUtils.class.getDeclaredFields();
        Map<Object, Constructor<?>[]> actualCache = null;

        for (Field f : fields) {
            if (Modifier.isStatic(f.getModifiers()) && Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                Object value = f.get(null);
                if (value == customCache) {
                    @SuppressWarnings("unchecked")
                    Map<Object, Constructor<?>[]> cast = (Map<Object, Constructor<?>[]>) value;
                    actualCache = cast;
                    break;
                }
            }
        }

        assertNotNull("The internal cache map should be the same instance supplied to setSortedConstructorsCache",
                actualCache);

        // --------------------------------------------------------------------
        // 4. Verify that the entry we placed is present and unchanged.
        // --------------------------------------------------------------------
        Constructor<?>[] storedArray = actualCache.get(Dummy.class);
        assertNotNull("The entry for Dummy.class must be present in the cache", storedArray);
        assertArrayEquals("The stored constructor array must match the one we supplied",
                new Constructor<?>[]{ dummyCtor }, storedArray);

        // --------------------------------------------------------------------
        // 5. Additionally, confirm that the public accessor method uses the
        //    supplied cache (i.e., getSortedConstructors returns the same array).
        // --------------------------------------------------------------------
        Constructor<?>[] fromGetter = ReflectionUtils.getSortedConstructors(Dummy.class);
        assertArrayEquals("ReflectionUtils.getSortedConstructors should return the array from the custom cache",
                new Constructor<?>[]{ dummyCtor }, fromGetter);
    }
}
