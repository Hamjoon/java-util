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
 */
public class ReflectionUtils_setConstructorCache_6_STest {

    // Simple class used only to obtain a Constructor instance for the test.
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

        // Use reflection to read the private static field that holds the cache.
        Field cacheField = ReflectionUtils.class.getDeclaredField("constructorCache");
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
