package com.cedarsoftware.util;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.ReflectionUtils;
import org.junit.After;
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

    /**
     * After each test we restore the original cache to avoid side‑effects on other tests.
     */
    @After
    public void tearDown() {
        // Reset the cache to its default (null) so other tests are not polluted.
        ReflectionUtils.setFieldCache(null);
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
        // Assert – verify that the cache was consulted via computeIfAbsent.
        // --------------------------------------------------------------------
        // The cache should have been queried using computeIfAbsent.
        Mockito.verify(mockCache).computeIfAbsent(Mockito.any(), Mockito.any());

        // The returned Field must be the expected one.
        assertNotNull("Field should not be null", field);
        assertEquals("Field name should match", "data", field.getName());
    }
}
