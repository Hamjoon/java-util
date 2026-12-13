package com.cedarsoftware.util;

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
        Map<Class<?>, Collection<Field>> customCache = new HashMap<>();

        // Invoke the method under test
        ReflectionUtils.setClassFieldsCache(customCache);

        // Locate the private static cache field inside ReflectionUtils by its exact name
        Field cacheField = ReflectionUtils.class.getDeclaredField("classFieldsCache");
        assertNotNull("Unable to locate the internal class fields cache in ReflectionUtils", cacheField);
        assertTrue("Cache field must be static", java.lang.reflect.Modifier.isStatic(cacheField.getModifiers()));
        cacheField.setAccessible(true);

        // Verify that the internal cache reference is exactly the one we supplied
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<Field>> internalCache =
                (Map<Class<?>, Collection<Field>>) cacheField.get(null);

        assertSame(
                "The internal cache should be the same instance supplied to setClassFieldsCache",
                customCache,
                internalCache
        );

        // Additionally, ensure that modifications to the supplied map are reflected internally
        customCache.put(String.class, java.util.Collections.emptyList());
        assertTrue(
                "Changes to the supplied map must be visible through the internal cache",
                internalCache.containsKey(String.class)
        );
    }
}
