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
 * supplied map instance.
 */
public class ReflectionUtils_setMethodAnnotationCache_5_SDTest {

    @Test
    public void testSetMethodAnnotationCache() throws Exception {
        // Create a mock Map that will act as the custom cache.
        @SuppressWarnings("unchecked")
        Map<Object, java.lang.annotation.Annotation> mockCache = Mockito.mock(Map.class);

        // Invoke the method under test.
        ReflectionUtils.setMethodAnnotationCache(mockCache);

        // Use reflection to obtain the private static field that holds the cache.
        Field cacheField = ReflectionUtils.class.getDeclaredField("methodAnnotationCache");
        cacheField.setAccessible(true);

        // Retrieve the current value of the field.
        Object actualCache = cacheField.get(null); // static field, so instance is null

        // Verify that the field now references the mock we supplied.
        assertSame("The method annotation cache should be replaced with the supplied map",
                mockCache, actualCache);
    }
}
