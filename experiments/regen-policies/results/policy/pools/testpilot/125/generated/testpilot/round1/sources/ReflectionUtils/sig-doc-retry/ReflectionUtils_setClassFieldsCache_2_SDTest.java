package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Map;

/**
 * Tests for {@link ReflectionUtils#setClassFieldsCache(Map)}.
 */
public class ReflectionUtils_setClassFieldsCache_2_SDTest {

    /** Simple class used to trigger field‑lookup logic. */
    private static class Dummy {
        private int a;
        protected String b;
        public double c;
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testSetClassFieldsCache() throws Exception {
        // Arrange – create a mock cache that records interactions.
        Map<Object, Collection<Field>> mockCache = (Map<Object, Collection<Field>>) Mockito.mock(Map.class);

        // Act – install the mock cache.
        ReflectionUtils.setClassFieldsCache(mockCache);

        // Assert – the private static cache field inside ReflectionUtils should now reference the mock.
        Field cacheField = ReflectionUtils.class.getDeclaredField("classFieldsCache");
        cacheField.setAccessible(true);
        Object actualCache = cacheField.get(null);
        assertSame("ReflectionUtils should store the supplied cache", mockCache, actualCache);
    }
}
