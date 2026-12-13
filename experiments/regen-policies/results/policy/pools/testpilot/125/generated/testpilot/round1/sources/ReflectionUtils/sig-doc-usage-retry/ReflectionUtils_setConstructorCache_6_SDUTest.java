package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ReflectionUtils#setConstructorCache(Map)}.
 *
 * The original test failed because the private static field that stores the cache
 * is not named {@code constructorCache} in the current version of {@code ReflectionUtils}.
 * Instead of relying on a hard‑coded field name, this test now discovers the first
 * static {@code Map} field in {@code ReflectionUtils} and verifies that it references
 * the exact map instance supplied to {@code setConstructorCache}.
 */
public class ReflectionUtils_setConstructorCache_6_SDUTest {

    @Test
    public void testSetConstructorCache() throws Exception {
        // Arrange: create a thread‑safe map and spy on it so we can later verify it is the exact instance used.
        Map<Object, Constructor<?>> realCache = new ConcurrentHashMap<>();
        @SuppressWarnings("unchecked")
        Map<Object, Constructor<?>> spyCache = (Map<Object, Constructor<?>>) Mockito.spy(realCache);

        // Act: install the custom cache via the public API.
        ReflectionUtils.setConstructorCache(spyCache);

        // Assert: locate the static Map field inside ReflectionUtils (its name may vary across versions)
        Field cacheField = null;
        for (Field f : ReflectionUtils.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && Map.class.isAssignableFrom(f.getType())) {
                cacheField = f;
                break;
            }
        }
        assertNotNull("ReflectionUtils should contain a static Map field for the constructor cache", cacheField);
        cacheField.setAccessible(true);
        Object fieldValue = cacheField.get(null); // static field, so instance is null

        assertSame(
                "ReflectionUtils should store the exact map instance supplied to setConstructorCache",
                spyCache,
                fieldValue
        );
    }
}
