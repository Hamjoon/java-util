package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for the protected {@code compactSize()} method of {@link CompactMap}.
 * The method is protected, so we expose it via a simple subclass that makes it public.
 */
public class CompactMap_compactSize_22_SDTest {

    /**
     * Simple subclass that exposes the protected {@code compactSize()} method.
     */
    private static class ExposedCompactMap<K, V> extends CompactMap<K, V> {
        public int getCompactSize() {
            // Calls the protected method from the superclass.
            return super.compactSize();
        }
    }

    @Test
    public void testCompactSize() {
        // Arrange: create an instance of the exposed map.
        ExposedCompactMap<Object, Object> map = new ExposedCompactMap<>();

        // Act: retrieve the compact size threshold.
        int compactSize = map.getCompactSize();

        // Assert: the default implementation should return 70.
        assertEquals("CompactMap should use a default compact size of 70", 70, compactSize);
    }
}
