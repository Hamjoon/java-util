package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.annotation.Annotation;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link ReflectionUtils#setClassAnnotationCache(Map)}.
 */
public class ReflectionUtils_setClassAnnotationCache_4_SBTest {

    // -------------------------------------------------------------------------
    // Dummy annotation and annotated class used for the test
    // -------------------------------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    private @interface Dummy {}

    @Dummy
    private static class DummyAnnotated {}

    @Test
    public void testSetClassAnnotationCache() throws Exception {
        // ---- 1. Capture the original cache so we can restore it later ----
        Field cacheField = ReflectionUtils.class.getDeclaredField("CLASS_ANNOTATION_CACHE");
        cacheField.setAccessible(true);
        Object originalCache = cacheField.get(null);

        try {
            // ---- 2. Prepare a non‑thread‑safe map with a known entry ----
            Map<Object, Annotation> rawMap = new HashMap<>();
            Annotation dummyAnno = DummyAnnotated.class.getAnnotation(Dummy.class);
            rawMap.put(DummyAnnotated.class, dummyAnno);

            // ---- 3. Invoke the method under test ----
            ReflectionUtils.setClassAnnotationCache(rawMap);

            // ---- 4. Retrieve the new cache via reflection ----
            @SuppressWarnings("unchecked")
            Map<Object, Annotation> newCache = (Map<Object, Annotation>) cacheField.get(null);

            // ---- 5. Verify that the cache was replaced (different instance) ----
            assertNotSame("Cache instance should be replaced", originalCache, newCache);

            // ---- 6. Verify that the new cache is thread‑safe (ConcurrentMap) ----
            assertTrue("Cache should be a ConcurrentMap",
                    newCache instanceof ConcurrentMap);

            // ---- 7. Verify that the entry we supplied is present and unchanged ----
            assertTrue("Cache must contain the key we added", newCache.containsKey(DummyAnnotated.class));
            assertEquals("Cache must contain the exact annotation instance we supplied",
                    dummyAnno, newCache.get(DummyAnnotated.class));

            // ---- 8. Verify that the implementation is a ConcurrentHashMap (the typical thread‑safe wrapper) ----
            assertTrue("Cache implementation should be ConcurrentHashMap",
                    newCache instanceof ConcurrentHashMap);
        } finally {
            // ---- 9. Restore the original cache to avoid side effects for other tests ----
            cacheField.set(null, originalCache);
        }
    }
}
