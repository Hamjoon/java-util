package com.cedarsoftware.util;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ReflectionUtils#setFieldCache(Map)}.
 */
public class ReflectionUtils_setFieldCache_3_SDTest {

    /** Simple class with a private field used for reflection look‑ups. */
    static class Sample {
        private String data;
    }

    @Test
    public void testSetFieldCache() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a mock Map that will act as the field‑cache.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<Object, Field> mockCache = Mockito.mock(Map.class);

        // Install the mock cache into ReflectionUtils.
        ReflectionUtils.setFieldCache(mockCache);

        // --------------------------------------------------------------------
        // Act – request a field via ReflectionUtils; this should interact with
        // the cache we just installed.
        // --------------------------------------------------------------------
        Field field = ReflectionUtils.getField(Sample.class, "data");

        // --------------------------------------------------------------------
        // Assert – verify that the cache was consulted and then populated.
        // --------------------------------------------------------------------
        // The cache should have been queried for the lookup key.
        Mockito.verify(mockCache).get(Mockito.any());

        // The resulting Field should have been stored in the cache.
        Mockito.verify(mockCache).put(Mockito.any(), Mockito.eq(field));

        // The returned Field must be the expected one.
        assertNotNull("Field should not be null", field);
        assertEquals("Field name should match", "data", field.getName());
    }
}
