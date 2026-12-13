package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_setMethodAnnotationCache_5_STest {

    @Test
    public void testSetMethodAnnotationCache() throws Exception {
        // Use raw maps to match the (raw) signature of setMethodAnnotationCache
        Map firstCache = new HashMap();
        Map secondCache = new HashMap();

        // Set the first cache
        ReflectionUtils.setMethodAnnotationCache(firstCache);

        // The cache field in ReflectionUtils is named "methodAnnotationCache".
        // Access it directly rather than trying to guess the field by type.
        Field cacheField = ReflectionUtils.class.getDeclaredField("methodAnnotationCache");
        cacheField.setAccessible(true);

        // Verify that the internal cache now references the first map we supplied
        Object internalCache = cacheField.get(null);
        assertSame("The internal cache should be the same instance as the first map supplied",
                firstCache, internalCache);

        // Replace the cache with a second map and verify the change
        ReflectionUtils.setMethodAnnotationCache(secondCache);
        Object updatedCache = cacheField.get(null);
        assertSame("The internal cache should be updated to the second map supplied",
                secondCache, updatedCache);
    }
}
