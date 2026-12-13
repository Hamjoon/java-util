package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactCIHashMap_isCaseInsensitive_2_SBTest {

    /**
     * Subclass that exposes the protected {@code isCaseInsensitive()} method as public.
     */
    private static class ExposedCompactCIHashMap<K, V> extends CompactCIHashMap<K, V> {
        public boolean exposeIsCaseInsensitive() {
            return super.isCaseInsensitive();
        }
    }

    @Test
    public void testIsCaseInsensitive() {
        // Arrange: create an instance of the subclass.
        ExposedCompactCIHashMap<String, String> map = new ExposedCompactCIHashMap<>();

        // Act: invoke the exposed method.
        boolean result = map.exposeIsCaseInsensitive();

        // Assert: the map should report that it is case‑insensitive.
        assertTrue("CompactCIHashMap should be case‑insensitive", result);
    }
}
