package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests the {@code setMethodAnnotationCache} method of {@link ReflectionUtils}.
 * The test verifies that the internal static cache field is replaced with the
 * supplied map instance.  The implementation of {@code ReflectionUtils} may
 * rename the cache field, therefore the test discovers the field dynamically
 * instead of relying on a hard‑coded name.
 */
public class ReflectionUtils_setMethodAnnotationCache_5_SDTest {

    @Test
    public void testSetMethodAnnotationCache() throws Exception {
        // Create a mock Map that will act as the custom cache.
        @SuppressWarnings("unchecked")
        Map<Object, java.lang.annotation.Annotation> mockCache = Mockito.mock(Map.class);

        // Invoke the method under test.
        ReflectionUtils.setMethodAnnotationCache(mockCache);

        // Dynamically locate the static field that holds the method‑annotation cache.
        Field cacheField = findMethodAnnotationCacheField();
        assertNotNull("Could not locate the method‑annotation cache field in ReflectionUtils", cacheField);
        cacheField.setAccessible(true);

        // Retrieve the current value of the field (static field → null instance).
        Object actualCache = cacheField.get(null);

        // Verify that the field now references the mock we supplied.
        assertSame("The method annotation cache should be replaced with the supplied map",
                mockCache, actualCache);
    }

    /**
     * Searches {@link ReflectionUtils} for a static field that is a {@link Map}
     * (or a subclass) and whose name contains the words “method” and “cache”.
     * This makes the test robust against future refactorings of the field name.
     *
     * @return the discovered {@link Field} or {@code null} if none matches.
     */
    private static Field findMethodAnnotationCacheField() {
        for (Field f : ReflectionUtils.class.getDeclaredFields()) {
            // must be static
            if ((f.getModifiers() & java.lang.reflect.Modifier.STATIC) == 0) {
                continue;
            }
            // type must be a Map (or subclass)
            if (!Map.class.isAssignableFrom(f.getType())) {
                continue;
            }
            // name heuristic – contains “method” and “cache” (case‑insensitive)
            String name = f.getName().toLowerCase();
            if (name.contains("method") && name.contains("cache")) {
                return f;
            }
        }
        return null;
    }
}
