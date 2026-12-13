package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_setClassFieldsCache_2_STest {

    @Test
    public void testSetClassFieldsCache() throws Exception {
        // Prepare a custom cache instance
        Map<Object, Collection<java.lang.reflect.Field>> customCache = new HashMap<>();

        // Invoke the method under test
        ReflectionUtils.setClassFieldsCache(customCache);

        // Locate the private static cache field inside ReflectionUtils
        Field cacheField = null;
        for (Field f : ReflectionUtils.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // Heuristic: the first static Map field is assumed to be the cache
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    cacheField = f;
                    break;
                }
            }
        }

        assertNotNull("Unable to locate the internal class fields cache in ReflectionUtils", cacheField);
        cacheField.setAccessible(true);

        // Verify that the internal cache reference is exactly the one we supplied
        @SuppressWarnings("unchecked")
        Map<Object, Collection<java.lang.reflect.Field>> internalCache =
                (Map<Object, Collection<java.lang.reflect.Field>>) cacheField.get(null);

        assertSame("The internal cache should be the same instance supplied to setClassFieldsCache",
                customCache, internalCache);

        // Additionally, ensure that modifications to the supplied map are reflected internally
        customCache.put("testKey", java.util.Collections.emptyList());
        assertTrue("Changes to the supplied map must be visible through the internal cache",
                internalCache.containsKey("testKey"));
    }
}
