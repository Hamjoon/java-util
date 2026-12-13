package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import org.mockito.Mockito;

public class ReflectionUtils_setClassAnnotationCache_4_STest {

    @Test
    public void testSetClassAnnotationCache() throws Exception {
        // Create a dummy cache map with a mock annotation entry
        Map<Object, Annotation> dummyCache = new HashMap<>();
        Annotation mockAnnotation = Mockito.mock(Annotation.class);
        dummyCache.put(String.class, mockAnnotation);

        // Invoke the method under test
        ReflectionUtils.setClassAnnotationCache(dummyCache);

        // Use reflection to obtain the private static cache field inside ReflectionUtils
        Field cacheField = ReflectionUtils.class.getDeclaredField("classAnnotationCache");
        cacheField.setAccessible(true);
        Object fieldValue = cacheField.get(null);

        // Verify that the internal cache now points to the map we supplied
        assertSame("The internal cache should be the same instance as the map passed in",
                dummyCache, fieldValue);

        // Now clear the cache by passing null and verify the field is cleared
        ReflectionUtils.setClassAnnotationCache(null);
        Object clearedValue = cacheField.get(null);
        assertNull("The internal cache should be null after setting null", clearedValue);
    }
}
