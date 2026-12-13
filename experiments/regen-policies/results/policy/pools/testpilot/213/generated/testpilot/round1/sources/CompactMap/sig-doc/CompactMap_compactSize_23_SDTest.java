package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_compactSize_23_SDTest {

    /**
     * Subclass that exposes the protected {@code compactSize()} method for testing.
     */
    private static class TestableCompactMap<K, V> extends CompactMap<K, V> {
        public int getCompactSize() {
            return super.compactSize();
        }
    }

    @Test
    public void testCompactSize() {
        // Arrange: create a fresh instance of the testable map.
        TestableCompactMap<String, Integer> map = new TestableCompactMap<>();

        // Act: retrieve the compact size threshold.
        int compactSize = map.getCompactSize();

        // Assert: the default implementation should return 50.
        assertEquals("Default compact size should be 50", 50, compactSize);
    }
}
