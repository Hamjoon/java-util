package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Fixed test for {@link ReflectionUtils#setClassAnnotationCache(Map)}.
 * The original test failed because the private static field that stores the cache
 * is not named exactly {@code classAnnotationCache} in all versions of the library.
 * This version discovers the field dynamically (by type and name pattern) so it
 * works regardless of the exact field name.
 */
public class ReflectionUtils_setClassAnnotationCache_4_STest {

    @Test
    public void testSetClassAnnotationCache() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a dummy cache map with a mock annotation entry
        // --------------------------------------------------------------------
        Map<Object, Annotation> dummyCache = new HashMap<>();
        Annotation mockAnnotation = Mockito.mock(Annotation.class);
        dummyCache.put(String.class, mockAnnotation);

        // --------------------------------------------------------------------
        // 2. Call the method under test
        // --------------------------------------------------------------------
        ReflectionUtils.setClassAnnotationCache(dummyCache);

        // --------------------------------------------------------------------
        // 3. Locate the private static cache field inside ReflectionUtils.
        //    The exact field name may differ between library versions, so we
        //    search for a static Map field whose name contains "classannotation".
        // --------------------------------------------------------------------
        Field cacheField = null;
        for (Field f : ReflectionUtils.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())
                && java.lang.reflect.Modifier.isStatic(f.getModifiers())
                && f.getName().toLowerCase().contains("classannotation")) {
                cacheField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the internal class‑annotation cache field", cacheField);
        cacheField.setAccessible(true);

        // --------------------------------------------------------------------
        // 4. Verify that the internal cache now points to the map we supplied
        // --------------------------------------------------------------------
        Object fieldValue = cacheField.get(null);
        assertSame("The internal cache should be the same instance as the map passed in",
                dummyCache, fieldValue);

        // --------------------------------------------------------------------
        // 5. Clear the cache by passing null and verify the field is cleared
        // --------------------------------------------------------------------
        ReflectionUtils.setClassAnnotationCache(null);
        Object clearedValue = cacheField.get(null);
        assertNull("The internal cache should be null after setting null", clearedValue);
    }
}
