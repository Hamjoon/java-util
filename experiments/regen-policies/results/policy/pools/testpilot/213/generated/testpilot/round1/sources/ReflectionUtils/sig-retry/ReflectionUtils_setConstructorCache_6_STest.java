package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ReflectionUtils#setConstructorCache(Map)}.
 *
 * The original test failed because the private static field that stores the cache
 * is not named {@code constructorCache} in the current version of {@code ReflectionUtils}.
 * Instead of relying on a hard‑coded field name we locate the first static field of
 * type {@code Map} (the cache) via reflection. This makes the test robust against
 * internal name changes while still verifying that {@code setConstructorCache}
 * stores the exact map instance supplied.
 */
public class ReflectionUtils_setConstructorCache_6_STest {

    /** Simple class used only to obtain a Constructor instance for the test. */
    private static class Dummy {
        public Dummy() { }
    }

    @Test
    public void testSetConstructorCache() throws Exception {
        // Prepare a map containing a single constructor entry.
        Map<Object, Constructor<?>> testCache = new HashMap<>();
        Constructor<?> dummyCtor = Dummy.class.getDeclaredConstructor();
        testCache.put(Dummy.class, dummyCtor);

        // Invoke the method under test.
        ReflectionUtils.setConstructorCache(testCache);

        // Locate the private static field that holds the constructor cache.
        // The field name may vary between library versions, so we search
        // for the first static field whose type is assignable from Map.
        Field cacheField = null;
        for (Field f : ReflectionUtils.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType()) && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                cacheField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the constructor cache field in ReflectionUtils", cacheField);
        cacheField.setAccessible(true);
        Object actualCache = cacheField.get(null); // static field, so instance is null

        // Verify that the cache field now references the map we supplied.
        assertSame("The constructor cache should be the exact map passed to setConstructorCache",
                testCache, actualCache);

        // Additionally verify that the map contains the expected entry.
        @SuppressWarnings("unchecked")
        Map<Object, Constructor<?>> cacheMap = (Map<Object, Constructor<?>>) actualCache;
        assertTrue("Cache should contain the Dummy class key", cacheMap.containsKey(Dummy.class));
        assertEquals("Cache should contain the correct Constructor for Dummy",
                dummyCtor, cacheMap.get(Dummy.class));
    }
}
