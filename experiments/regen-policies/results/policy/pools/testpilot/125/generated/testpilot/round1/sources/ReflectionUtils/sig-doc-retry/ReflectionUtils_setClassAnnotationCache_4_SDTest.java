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
 *
 * The original test tried to locate the internal cache field by scanning for the first static {@link Map}
 * field.  In {@code ReflectionUtils} there are several {@code Map} fields, and the first one is *not*
 * the class‑annotation cache.  As a result the test compared the mock with an unrelated map and
 * failed.  The fix is to look up the cache field by its actual name ( {@code classAnnotationCache} )
 * and then verify that {@link ReflectionUtils#setClassAnnotationCache(Map)} stores the exact same
 * instance that we pass in.
 */
public class ReflectionUtils_setClassAnnotationCache_4_SDTest {

    @Test
    public void testSetClassAnnotationCache() throws Exception {
        // Arrange: create a mock Map that pretends to be a cache
        @SuppressWarnings("unchecked")
        Map<Object, Annotation> mockCache = Mockito.mock(Map.class);

        // Act: set the custom cache via the static method
        ReflectionUtils.setClassAnnotationCache(mockCache);

        // Assert: the internal static field that holds the cache now references the mock.
        // The field is named "classAnnotationCache" in the current implementation.
        Field cacheField;
        try {
            cacheField = ReflectionUtils.class.getDeclaredField("classAnnotationCache");
        } catch (NoSuchFieldException e) {
            fail("Unable to locate the internal class‑annotation cache field 'classAnnotationCache' in ReflectionUtils.");
            return; // unreachable, but keeps the compiler happy
        }

        // The field must be static; otherwise the test would be meaningless.
        if (!java.lang.reflect.Modifier.isStatic(cacheField.getModifiers())) {
            fail("Field 'classAnnotationCache' is not static as expected.");
        }

        cacheField.setAccessible(true);
        Object actualCache = cacheField.get(null); // static field, so instance is null

        assertSame("The cache set via setClassAnnotationCache should be stored internally.", mockCache, actualCache);
    }
}
