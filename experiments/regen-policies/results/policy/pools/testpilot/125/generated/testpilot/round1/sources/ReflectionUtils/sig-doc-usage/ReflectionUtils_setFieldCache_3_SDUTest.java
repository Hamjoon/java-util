package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code ReflectionUtils#setFieldCache(Map<Object, Field>)} method.
 * The test verifies that the supplied cache is used for subsequent field look‑ups.
 */
public class ReflectionUtils_setFieldCache_3_SDUTest {

    /**
     * Verifies that after installing a custom cache, {@code ReflectionUtils}
     * delegates to that cache for field retrieval and stores the discovered
     * {@link Field} in it.
     */
    @Test
    public void testSetFieldCache() {
        // --------------------------------------------------------------------
        // Arrange – create a mock cache and install it
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<Object, Field> mockCache = Mockito.mock(Map.class);
        ReflectionUtils.setFieldCache(mockCache);

        // Simple class with a public field to be reflected upon
        class TestClass {
            public int myField;
        }

        // --------------------------------------------------------------------
        // Act – first lookup (cache miss, then put)
        // --------------------------------------------------------------------
        Field firstField = ReflectionUtils.getField(TestClass.class, "myField");

        // --------------------------------------------------------------------
        // Assert – the mock cache was consulted and the discovered field stored
        // --------------------------------------------------------------------
        // The cache should have been queried for the key
        Mockito.verify(mockCache).get(Mockito.any());
        // The discovered field should have been cached
        Mockito.verify(mockCache).put(Mockito.any(), Mockito.eq(firstField));

        // --------------------------------------------------------------------
        // Act – second lookup (cache hit, no new put)
        // --------------------------------------------------------------------
        Mockito.reset(mockCache); // clear previous interactions
        Field secondField = ReflectionUtils.getField(TestClass.class, "myField");

        // --------------------------------------------------------------------
        // Assert – the same Field instance is returned and only a get() occurs
        // --------------------------------------------------------------------
        assertSame("Field instances must be identical on cache hit", firstField, secondField);
        Mockito.verify(mockCache).get(Mockito.any());
        Mockito.verify(mockCache, Mockito.never()).put(Mockito.any(), Mockito.any());
    }
}
