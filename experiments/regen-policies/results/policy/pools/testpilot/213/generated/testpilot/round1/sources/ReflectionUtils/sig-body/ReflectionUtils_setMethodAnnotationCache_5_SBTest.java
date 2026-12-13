package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.annotation.Annotation;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class ReflectionUtils_setMethodAnnotationCache_5_SBTest {

    // Simple runtime‑retained annotation used only for the test
    @Retention(RetentionPolicy.RUNTIME)
    private @interface TestAnno { }

    // A method annotated with TestAnno so we can obtain an instance of the annotation
    @TestAnno
    private void dummyAnnotatedMethod() { }

    @Test
    public void testSetMethodAnnotationCache() throws Exception {
        // Obtain an instance of the TestAnno annotation from the dummy method
        Annotation testAnnotation = this.getClass()
                .getDeclaredMethod("dummyAnnotatedMethod")
                .getAnnotation(TestAnno.class);
        assertNotNull("Failed to obtain TestAnno instance", testAnnotation);

        // Prepare a map with a known entry
        Map<Object, Annotation> originalMap = new HashMap<>();
        originalMap.put("myKey", testAnnotation);

        // Call the method under test
        ReflectionUtils.setMethodAnnotationCache(originalMap);

        // Use reflection to read the private static field METHOD_ANNOTATION_CACHE
        Field cacheField = ReflectionUtils.class.getDeclaredField("METHOD_ANNOTATION_CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Annotation> cachedMap = (Map<Object, Annotation>) cacheField.get(null);

        // Verify that the cache now contains the entry we put in
        assertNotNull("CACHE field should not be null after setMethodAnnotationCache", cachedMap);
        assertTrue("CACHE should contain the key we inserted", cachedMap.containsKey("myKey"));
        assertEquals("CACHE should contain the same annotation instance", testAnnotation, cachedMap.get("myKey"));

        // Optional: ensure the map is a thread‑safe wrapper (Collections$SynchronizedMap)
        // This is implementation‑specific but commonly used by ensureThreadSafe()
        assertTrue("CACHE should be a synchronized map",
                cachedMap.getClass().getName().contains("SynchronizedMap"));
    }
}
