package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class ReflectionUtils_setClassAnnotationCache_4_SBTest {

    @Test
    public void testSetClassAnnotationCache() throws Exception {
        // Prepare a map instance to be used as the cache
        Map<Object, Annotation> firstCache = new HashMap<>();
        // Set the cache via the public API
        ReflectionUtils.setClassAnnotationCache(firstCache);

        // Verify that the internal static field now points to the same instance
        Field cacheField = ReflectionUtils.class.getDeclaredField("CLASS_ANNOTATION_CACHE");
        cacheField.setAccessible(true);
        Object internalCache = cacheField.get(null);
        assertSame("The internal cache should be the same instance that was supplied", firstCache, internalCache);

        // Now replace the cache with a different map (including null) and verify again
        Map<Object, Annotation> secondCache = new HashMap<>();
        ReflectionUtils.setClassAnnotationCache(secondCache);
        internalCache = cacheField.get(null);
        assertSame("The internal cache should be updated to the new map instance", secondCache, internalCache);

        // Finally, set the cache to null and ensure the field reflects that
        ReflectionUtils.setClassAnnotationCache(null);
        internalCache = cacheField.get(null);
        assertNull("The internal cache should be null after setting null", internalCache);
    }
}
