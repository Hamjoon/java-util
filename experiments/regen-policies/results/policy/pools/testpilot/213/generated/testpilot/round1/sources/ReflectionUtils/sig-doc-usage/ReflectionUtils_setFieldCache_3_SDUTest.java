package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;
import java.lang.reflect.Field;

/**
 * Tests the {@code setFieldCache} method of {@link ReflectionUtils}.
 * The test verifies that after installing a custom cache:
 * <ul>
 *   <li>The cache is populated after a field lookup.</li>
 *   <li>The same {@link Field} instance is returned on subsequent lookups.</li>
 *   <li>The cache size reflects the number of distinct fields cached.</li>
 * </ul>
 */
public class ReflectionUtils_setFieldCache_3_SDUTest {

    // Simple class used for reflection look‑ups
    private static class Dummy {
        public int value;
    }

    @Test
    public void testSetFieldCache() {
        // 1. Create a custom, thread‑safe cache implementation
        ConcurrentHashMap<Object, Field> customCache = new ConcurrentHashMap<>();

        // 2. Install the custom cache in ReflectionUtils
        ReflectionUtils.setFieldCache(customCache);

        // 3. Perform a field lookup – this should populate the cache
        Field firstLookup = ReflectionUtils.getField(Dummy.class, "value");
        assertNotNull("Field should be found", firstLookup);

        // 4. Verify that the cache now contains the discovered field
        assertTrue("Custom cache must contain the discovered field",
                customCache.containsValue(firstLookup));

        // 5. Perform the same lookup again – the same Field instance should be returned
        Field secondLookup = ReflectionUtils.getField(Dummy.class, "value");
        assertSame("Subsequent lookup must return the cached Field instance",
                firstLookup, secondLookup);

        // 6. The cache should hold exactly one entry for this field
        assertEquals("Cache should contain exactly one entry", 1, customCache.size());
    }
}
