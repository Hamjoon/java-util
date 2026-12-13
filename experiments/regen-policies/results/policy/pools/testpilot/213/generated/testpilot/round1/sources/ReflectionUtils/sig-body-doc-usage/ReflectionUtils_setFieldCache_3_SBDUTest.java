package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code ReflectionUtils#setFieldCache(Map<Object, Field>)} method.
 * The test replaces the internal field cache with a Mockito mock and verifies
 * that the cache is used when {@code ReflectionUtils#getField(Class, String)} is invoked.
 */
public class ReflectionUtils_setFieldCache_3_SBDUTest {

    /** Simple class used for reflection look‑ups. */
    private static class TestClass {
        private int value;
    }

    @Test
    public void testSetFieldCache() {
        // -----------------------------------------------------------------
        // Arrange – create a mock cache and install it via setFieldCache(...)
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<Object, Field> mockCache = Mockito.mock(Map.class);
        ReflectionUtils.setFieldCache(mockCache);

        // -----------------------------------------------------------------
        // Act – request a field; this should cause the cache to be populated.
        // -----------------------------------------------------------------
        Field field = ReflectionUtils.getField(TestClass.class, "value");
        assertNotNull("ReflectionUtils should locate the field", field);

        // -----------------------------------------------------------------
        // Assert – verify that the mock cache received a put() call with the
        //           field that was just looked up.
        // -----------------------------------------------------------------
        Mockito.verify(mockCache).put(Mockito.any(), Mockito.eq(field));

        // -----------------------------------------------------------------
        // Additional sanity check: a second lookup should hit the cache,
        // i.e. the cache's get() method must be invoked.
        // -----------------------------------------------------------------
        Mockito.reset(mockCache); // clear previous interactions
        Field secondLookup = ReflectionUtils.getField(TestClass.class, "value");
        assertSame("Second lookup should return the same Field instance", field, secondLookup);
        Mockito.verify(mockCache).get(Mockito.any());
    }
}
