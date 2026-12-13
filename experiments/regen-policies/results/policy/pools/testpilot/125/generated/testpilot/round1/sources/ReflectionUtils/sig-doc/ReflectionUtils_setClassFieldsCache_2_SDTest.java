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
    public void testSetClassFieldsCache() {
        // Arrange – create a mock cache that records interactions.
        Map<Object, Collection<Field>> mockCache = (Map<Object, Collection<Field>>) Mockito.mock(Map.class);

        // Act – install the mock cache and invoke a method that uses the cache.
        ReflectionUtils.setClassFieldsCache(mockCache);
        Collection<Field> fields = ReflectionUtils.getClassFields(Dummy.class);

        // Assert – the cache should have been consulted for the class key.
        Mockito.verify(mockCache).get(Dummy.class);
        // The cache should have been populated with the discovered fields.
        Mockito.verify(mockCache).put(Mockito.eq(Dummy.class), Mockito.anyCollection());

        // The returned collection must not be null and must contain the expected fields.
        assertNotNull("Returned field collection must not be null", fields);
        assertThat("Field collection should contain at least the three declared fields",
                fields, Matchers.hasSize(Matchers.greaterThanOrEqualTo(3)));
    }
}
