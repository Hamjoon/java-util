package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Map;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

/**
 * Tests for {@link ReflectionUtils#setClassFieldsCache(Map)}.
 */
public class ReflectionUtils_setClassFieldsCache_2_SDUTest {

    /** Simple class used for reflection. */
    static class Sample {
        private int a;
        public String b;
    }

    @Test
    public void testSetClassFieldsCache() {
        // Create a mock cache that pretends to be empty (returns null on get)
        @SuppressWarnings("unchecked")
        Map<Object, Collection<Field>> mockCache = (Map<Object, Collection<Field>>) Mockito.mock(Map.class);
        Mockito.when(mockCache.get(Mockito.any())).thenReturn(null);

        // Install the mock cache
        ReflectionUtils.setClassFieldsCache(mockCache);

        // Trigger a cache‑using operation
        List<Field> fields = ReflectionUtils.getDeclaredFields(Sample.class);
        assertNotNull("ReflectionUtils.getDeclaredFields should not return null", fields);
        assertFalse("Field list should contain at least one element", fields.isEmpty());

        // Verify that the cache was consulted
        Mockito.verify(mockCache).get(Sample.class);

        // Verify that the result was stored in the cache
        Mockito.verify(mockCache).put(Mockito.eq(Sample.class), Mockito.anyCollection());

        // Additional sanity check: the returned fields match the actual declared fields
        Set<String> names = new HashSet<>();
        for (Field f : fields) {
            names.add(f.getName());
        }
        assertTrue("Cache should contain field 'a'", names.contains("a"));
        assertTrue("Cache should contain field 'b'", names.contains("b"));
    }
}
