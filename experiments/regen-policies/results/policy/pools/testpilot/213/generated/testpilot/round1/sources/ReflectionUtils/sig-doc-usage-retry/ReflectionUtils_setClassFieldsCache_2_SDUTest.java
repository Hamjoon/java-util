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
import java.util.HashMap;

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
        // Use a real map and spy on it so we can verify interactions.
        Map<Class<?>, Collection<Field>> realCache = new HashMap<>();
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<Field>> spyCache = (Map<Class<?>, Collection<Field>>) Mockito.spy(realCache);

        // Install the spy cache
        ReflectionUtils.setClassFieldsCache(spyCache);

        // Trigger a cache‑using operation
        List<Field> fields = ReflectionUtils.getDeclaredFields(Sample.class);
        assertNotNull("ReflectionUtils.getDeclaredFields should not return null", fields);
        assertFalse("Field list should contain at least one element", fields.isEmpty());

        // Verify that the cache was consulted
        Mockito.verify(spyCache).get(Sample.class);

        // Verify that the result was stored in the cache
        Mockito.verify(spyCache).put(Mockito.eq(Sample.class), Mockito.anyCollection());

        // Additional sanity check: the returned fields match the actual declared fields
        Set<String> names = new HashSet<>();
        for (Field f : fields) {
            names.add(f.getName());
        }
        assertTrue("Cache should contain field 'a'", names.contains("a"));
        assertTrue("Cache should contain field 'b'", names.contains("b"));
    }
}
