package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_setSortedConstructorsCache_7_SDTest {

    /**
     * Finds the static {@code Map} field inside {@link ReflectionUtils} that stores the
     * sorted constructors cache.  The original source code of {@code ReflectionUtils}
     * has changed the field name a few times (e.g. {@code sortedConstructorsCache},
     * {@code sortedConstructorCache}, etc.).  This helper makes the test robust against
     * those name changes by locating the first static field of type {@code Map}.
     *
     * @return the {@code Field} representing the cache
     * @throws NoSuchFieldException if no suitable field can be found
     */
    private static Field locateSortedConstructorsCacheField() throws NoSuchFieldException {
        for (Field f : ReflectionUtils.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return f;
            }
        }
        throw new NoSuchFieldException("Unable to locate the static Map field used for the sorted constructors cache");
    }

    @Test
    public void testSetSortedConstructorsCache() throws Exception {
        // Arrange: create a mock cache that will be injected
        @SuppressWarnings("unchecked")
        Map<Object, Constructor<?>[]> mockCache = (Map<Object, Constructor<?>[]>) Mockito.mock(Map.class);

        // Locate the (possibly renamed) cache field via reflection
        Field cacheField = locateSortedConstructorsCacheField();

        // Capture the original cache so we can restore it after the test
        @SuppressWarnings("unchecked")
        Map<Object, Constructor<?>[]> originalCache =
                (Map<Object, Constructor<?>[]>) cacheField.get(null);

        try {
            // Act: set the custom cache
            ReflectionUtils.setSortedConstructorsCache(mockCache);

            // Assert: the internal static field now references the mock cache
            @SuppressWarnings("unchecked")
            Map<Object, Constructor<?>[]> currentCache =
                    (Map<Object, Constructor<?>[]>) cacheField.get(null);
            assertSame("The sorted constructors cache should be replaced by the supplied map",
                    mockCache, currentCache);
        } finally {
            // Cleanup: restore the original cache to avoid side‑effects for other tests
            cacheField.set(null, originalCache);
        }
    }
}
