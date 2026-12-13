package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_getSingleValueKey_21_SBDTest {

    /**
     * Subclass that exposes the protected getSingleValueKey() method for testing.
     */
    private static class TestableCompactMap<K, V> extends CompactMap<K, V> {
        public K getSingleValueKeyPublic() {
            return super.getSingleValueKey();
        }
    }

    @Test
    public void testGetSingleValueKey() {
        // Empty map – should return null
        TestableCompactMap<String, Integer> emptyMap = new TestableCompactMap<>();
        assertNull("Empty CompactMap should return null for getSingleValueKey()", emptyMap.getSingleValueKeyPublic());

        // Single entry – should return the sole key
        TestableCompactMap<String, Integer> singleMap = new TestableCompactMap<>();
        singleMap.put("onlyKey", 42);
        assertEquals("CompactMap with one entry should return its key",
                "onlyKey", singleMap.getSingleValueKeyPublic());

        // Multiple entries – should return null again
        singleMap.put("secondKey", 99);
        assertNull("CompactMap with more than one entry should return null for getSingleValueKey()",
                singleMap.getSingleValueKeyPublic());
    }
}
