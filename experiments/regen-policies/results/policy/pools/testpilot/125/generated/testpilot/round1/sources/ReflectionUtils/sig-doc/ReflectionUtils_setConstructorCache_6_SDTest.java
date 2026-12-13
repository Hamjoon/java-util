package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

/**
 * Tests for {@link ReflectionUtils#setConstructorCache(Map)}.
 */
public class ReflectionUtils_setConstructorCache_6_SDTest {

    @Test
    public void testSetConstructorCache() throws Exception {
        // Arrange: create a mock cache map
        @SuppressWarnings("unchecked")
        Map<Object, Constructor<?>> mockCache = Mockito.mock(Map.class);

        // Act: set the mock cache as the constructor cache
        ReflectionUtils.setConstructorCache(mockCache);

        // Use reflection to obtain the private static field that holds the cache
        Field cacheField;
        try {
            cacheField = ReflectionUtils.class.getDeclaredField("constructorCache");
        } catch (NoSuchFieldException e) {
            // If the field name is different, the test cannot proceed
            fail("ReflectionUtils does not have a field named 'constructorCache': " + e.getMessage());
            return; // unreachable, but keeps the compiler happy
        }

        cacheField.setAccessible(true);
        Object actualCache = cacheField.get(null);

        // Assert: the internal cache reference should be the same instance we supplied
        assertSame("Constructor cache should be set to the provided map", mockCache, actualCache);
    }
}
