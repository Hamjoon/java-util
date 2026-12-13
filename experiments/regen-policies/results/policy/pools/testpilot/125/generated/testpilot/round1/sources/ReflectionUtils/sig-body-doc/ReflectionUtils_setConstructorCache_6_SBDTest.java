package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link ReflectionUtils#setConstructorCache(Map)}.
 */
public class ReflectionUtils_setConstructorCache_6_SBDTest {

    /**
     * Verifies that {@code setConstructorCache} replaces the internal constructor cache
     * with the supplied map and that subsequent constructor look‑ups delegate to that map.
     */
    @Test
    public void testSetConstructorCache() throws Exception {
        // ----- arrange -------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<Object, Constructor<?>> mockCache = Mockito.mock(Map.class);
        // The cache should behave as empty for the first lookup.
        Mockito.when(mockCache.get(Mockito.any())).thenReturn(null);

        // ----- act -----------------------------------------------------------
        // Replace the internal cache with our mock.
        ReflectionUtils.setConstructorCache(mockCache);
        // Trigger a constructor lookup that uses the cache.
        Constructor<?> ctor = ReflectionUtils.getConstructor(Sample.class);

        // ----- assert ---------------------------------------------------------
        assertNotNull("ReflectionUtils.getConstructor should return a non‑null Constructor", ctor);
        // Verify that the cache was consulted and then populated.
        Mockito.verify(mockCache).get(Sample.class);
        Mockito.verify(mockCache).put(Sample.class, ctor);

        // ----- cleanup -------------------------------------------------------
        // Restore a simple, thread‑safe map so other tests are not affected.
        ReflectionUtils.setConstructorCache(new HashMap<>());
    }

    /** Simple class used for constructor lookup. */
    private static class Sample {
        public Sample() { }
    }
}
