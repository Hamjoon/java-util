package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ReflectionUtils#setClassAnnotationCache(Map)}.
 */
public class ReflectionUtils_setClassAnnotationCache_4_SBDTest {

    @Test
    public void testSetClassAnnotationCache() throws Exception {
        // Obtain the private static field that holds the cache.
        Field cacheField = ReflectionUtils.class.getDeclaredField("CLASS_ANNOTATION_CACHE");
        cacheField.setAccessible(true);

        // First cache instance
        Map<Object, Annotation> firstCache = new HashMap<>();
        ReflectionUtils.setClassAnnotationCache(firstCache);
        Object fieldValueAfterFirstSet = cacheField.get(null);
        assertThat("The cache field should reference the first map after first set",
                fieldValueAfterFirstSet, sameInstance(firstCache));

        // Second cache instance – replace the first one
        Map<Object, Annotation> secondCache = new HashMap<>();
        ReflectionUtils.setClassAnnotationCache(secondCache);
        Object fieldValueAfterSecondSet = cacheField.get(null);
        assertThat("The cache field should reference the second map after second set",
                fieldValueAfterSecondSet, sameInstance(secondCache));

        // Ensure the two instances are different
        assertNotSame("First and second cache instances must be different objects",
                firstCache, secondCache);
    }
}
