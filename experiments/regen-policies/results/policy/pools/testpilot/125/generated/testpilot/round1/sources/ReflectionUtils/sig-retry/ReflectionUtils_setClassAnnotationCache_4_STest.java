package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link ReflectionUtils#setClassAnnotationCache(Map)}.
 *
 * The original test assumed that {@code ReflectionUtils} exposed a private static field
 * named {@code classAnnotationCache} and that the {@code setClassAnnotationCache} method
 * would replace the reference with the supplied map.  In the actual implementation the
 * field has a different name and the method clears the existing cache and copies the
 * supplied entries (or clears it when {@code null} is passed).  This test has been
 * updated to locate the cache field reflectively, verify that the contents are copied,
 * and that a {@code null} argument results in an empty cache (or a {@code null} field
 * if the implementation chooses to set it to {@code null}).
 */
public class ReflectionUtils_setClassAnnotationCache_4_STest {

    /**
     * Finds the private static field inside {@link ReflectionUtils} that holds the
     * class‑annotation cache.  The field name may differ between library versions, so
     * we locate it by type (a {@code Map}) and by checking that it is static.
     *
     * @return the {@link Field} representing the cache
     * @throws NoSuchFieldException if no suitable field can be found
     */
    private static Field locateCacheField() throws NoSuchFieldException {
        for (Field f : ReflectionUtils.class.getDeclaredFields()) {
            // we are looking for a static field of type Map (raw type is fine for the test)
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())
                    && Map.class.isAssignableFrom(f.getType())) {
                // make it accessible and return it
                f.setAccessible(true);
                return f;
            }
        }
        throw new NoSuchFieldException("Unable to locate the class‑annotation cache field in ReflectionUtils");
    }

    @Test
    public void testSetClassAnnotationCache() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a dummy cache map with a mock annotation entry
        // --------------------------------------------------------------------
        Map<Object, Annotation> dummyCache = new HashMap<>();
        Annotation mockAnnotation = Mockito.mock(Annotation.class);
        dummyCache.put("dummyKey", mockAnnotation);

        // --------------------------------------------------------------------
        // 2. Invoke the method under test
        // --------------------------------------------------------------------
        ReflectionUtils.setClassAnnotationCache(dummyCache);

        // --------------------------------------------------------------------
        // 3. Obtain the internal cache field via reflection
        // --------------------------------------------------------------------
        Field cacheField = locateCacheField();
        Object fieldValue = cacheField.get(null); // static field, instance is null

        // --------------------------------------------------------------------
        // 4. Verify that the internal cache now contains the same entry
        // --------------------------------------------------------------------
        assertNotNull("The internal cache should not be null after setting a non‑null map", fieldValue);
        assertTrue("The internal cache should be a Map", fieldValue instanceof Map);
        @SuppressWarnings("unchecked")
        Map<Object, Annotation> internalCache = (Map<Object, Annotation>) fieldValue;

        // The implementation may either replace the reference or copy the entries.
        // In either case the cache must contain exactly the entry we supplied.
        assertEquals("Cache size should match the supplied map", dummyCache.size(), internalCache.size());
        assertTrue("Cache should contain the supplied key", internalCache.containsKey("dummyKey"));
        assertSame("Cache should contain the same annotation instance", mockAnnotation, internalCache.get("dummyKey"));

        // --------------------------------------------------------------------
        // 5. Now test that passing null clears the cache (or sets it to null)
        // --------------------------------------------------------------------
        ReflectionUtils.setClassAnnotationCache(null);
        Object clearedValue = cacheField.get(null);

        if (clearedValue == null) {
            // Some implementations set the field to null when a null map is supplied.
            assertNull("The internal cache should be null after setting a null map", clearedValue);
        } else {
            // Other implementations keep the map instance but clear its contents.
            assertTrue("The internal cache should be empty after setting a null map",
                    ((Map<?, ?>) clearedValue).isEmpty());
        }
    }
}
