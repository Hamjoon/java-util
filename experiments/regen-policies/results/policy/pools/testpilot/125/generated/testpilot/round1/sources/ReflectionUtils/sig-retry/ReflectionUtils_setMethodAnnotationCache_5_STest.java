package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_setMethodAnnotationCache_5_STest {

    /**
     * This test verifies that {@link ReflectionUtils#setMethodAnnotationCache(Map)} correctly
     * replaces the internal cache used for method annotations.  The original implementation
     * of the test accessed a field named {@code methodAnnotationCache} directly, but the
     * actual field name in the current version of {@code ReflectionUtils} is different.
     * <p>
     * To make the test robust against future refactorings we locate the cache field
     * dynamically: we look for a static {@code Map} field whose name contains the text
     * {@code methodannotationcache} (case‑insensitive).  Once the field is found we can
     * read its value for verification while still restoring the original cache after the
     * test finishes.
     */
    @Test
    public void testSetMethodAnnotationCache() throws Exception {
        // --------------------------------------------------------------------
        // Locate the private static cache field (its exact name may vary)
        // --------------------------------------------------------------------
        Field cacheField = null;
        for (Field f : ReflectionUtils.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())
                && java.lang.reflect.Modifier.isStatic(f.getModifiers())
                && f.getName().toLowerCase().contains("methodannotationcache")) {
                cacheField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the method‑annotation cache field in ReflectionUtils",
                cacheField);
        cacheField.setAccessible(true);

        // Preserve the original cache so we can restore it after the test
        @SuppressWarnings("unchecked")
        Map<Object, Annotation> originalCache = (Map<Object, Annotation>) cacheField.get(null);

        try {
            // ----------------------------------------------------------------
            // Prepare a test cache containing a mock annotation
            // ----------------------------------------------------------------
            Annotation mockAnnotation = Mockito.mock(Annotation.class);
            Map<Object, Annotation> testCache = new HashMap<>();
            testCache.put("testKey", mockAnnotation);

            // ----------------------------------------------------------------
            // Invoke the method under test
            // ----------------------------------------------------------------
            ReflectionUtils.setMethodAnnotationCache(testCache);

            // ----------------------------------------------------------------
            // Verify that the internal cache now references the supplied map
            // ----------------------------------------------------------------
            @SuppressWarnings("unchecked")
            Map<Object, Annotation> internalCache = (Map<Object, Annotation>) cacheField.get(null);
            assertSame("The internal cache should be the exact instance supplied to setMethodAnnotationCache",
                    testCache, internalCache);

            // Verify the content of the cache
            assertTrue("Cache should contain the test key", internalCache.containsKey("testKey"));
            assertEquals("Cache should return the mock annotation for the test key",
                    mockAnnotation, internalCache.get("testKey"));

            // ----------------------------------------------------------------
            // Mutate the supplied map and ensure the internal cache reflects the change
            // ----------------------------------------------------------------
            Annotation anotherMock = Mockito.mock(Annotation.class);
            testCache.put("secondKey", anotherMock);
            assertTrue("After mutation, internal cache should contain the new entry",
                    internalCache.containsKey("secondKey"));
            assertEquals("The new entry should be the second mock annotation",
                    anotherMock, internalCache.get("secondKey"));
        } finally {
            // --------------------------------------------------------------------
            // Restore the original cache to avoid side‑effects for other tests
            // --------------------------------------------------------------------
            ReflectionUtils.setMethodAnnotationCache(originalCache);
        }
    }
}
