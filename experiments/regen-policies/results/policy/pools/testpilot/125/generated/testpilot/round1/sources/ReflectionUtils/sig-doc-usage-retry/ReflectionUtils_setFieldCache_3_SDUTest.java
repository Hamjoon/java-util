package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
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
        // Arrange – create a spy cache (real ConcurrentHashMap) and install it
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<Object, Field> spyCache = Mockito.spy(new ConcurrentHashMap<>());

        ReflectionUtils.setFieldCache(spyCache);

        // Simple class with a public field to be reflected upon
        class TestClass {
            public int myField;
        }

        // --------------------------------------------------------------------
        // Act – first lookup (cache miss, then store)
        // --------------------------------------------------------------------
        Field firstField = ReflectionUtils.getField(TestClass.class, "myField");

        // --------------------------------------------------------------------
        // Assert – the cache was consulted via computeIfAbsent and the field stored
        // --------------------------------------------------------------------
        // computeIfAbsent must have been invoked once for the first lookup
        Mockito.verify(spyCache, Mockito.times(1))
               .computeIfAbsent(Mockito.any(), Mockito.any());

        // No direct put() should have been called – computeIfAbsent handles it
        Mockito.verify(spyCache, Mockito.never()).put(Mockito.any(), Mockito.any());

        // --------------------------------------------------------------------
        // Act – second lookup (cache hit, no new mapping function execution)
        // --------------------------------------------------------------------
        Mockito.reset(spyCache); // clear previous interactions
        Field secondField = ReflectionUtils.getField(TestClass.class, "myField");

        // --------------------------------------------------------------------
        // Assert – the same Field instance is returned and only a cache hit occurs
        // --------------------------------------------------------------------
        assertSame("Field instances must be identical on cache hit", firstField, secondField);

        // computeIfAbsent is still used for the lookup, but the underlying map
        // will return the cached value without invoking the mapping function.
        Mockito.verify(spyCache, Mockito.times(1))
               .computeIfAbsent(Mockito.any(), Mockito.any());

        // Still no explicit put() should happen on a cache hit
        Mockito.verify(spyCache, Mockito.never()).put(Mockito.any(), Mockito.any());
    }
}
