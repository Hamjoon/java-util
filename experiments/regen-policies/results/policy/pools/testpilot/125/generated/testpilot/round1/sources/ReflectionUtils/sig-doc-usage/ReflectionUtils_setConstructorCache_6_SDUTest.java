package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ReflectionUtils#setConstructorCache(Map)}.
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

        // Assert: the private static field inside ReflectionUtils must now reference the same map instance.
        java.lang.reflect.Field cacheField = ReflectionUtils.class.getDeclaredField("constructorCache");
        cacheField.setAccessible(true);
        Object fieldValue = cacheField.get(null); // static field, so instance is null

        assertSame("ReflectionUtils should store the exact map instance supplied to setConstructorCache",
                spyCache, fieldValue);
    }
}
