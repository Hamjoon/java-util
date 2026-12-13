package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ReflectionUtils#setClassAnnotationCache(Map)}.
 */
public class ReflectionUtils_setClassAnnotationCache_4_SDTest {

    @Test
    public void testSetClassAnnotationCache() throws Exception {
        // Arrange: create a mock Map that pretends to be a cache
        @SuppressWarnings("unchecked")
        Map<Object, Annotation> mockCache = Mockito.mock(Map.class);

        // Act: set the custom cache via the static method
        ReflectionUtils.setClassAnnotationCache(mockCache);

        // Assert: the internal static field that holds the cache now references the mock
        // The field name is not part of the public API, so we locate it reflectively.
        Field cacheField = null;
        for (Field f : ReflectionUtils.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // Heuristic: the first Map‑typed static field is the cache we are interested in.
                // (If there are multiple, we further check that it is static.)
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    cacheField = f;
                    break;
                }
            }
        }

        if (cacheField == null) {
            fail("Unable to locate the internal class‑annotation cache field in ReflectionUtils.");
        }

        cacheField.setAccessible(true);
        Object actualCache = cacheField.get(null); // static field, so instance is null

        assertSame("The cache set via setClassAnnotationCache should be stored internally.", mockCache, actualCache);
    }
}
