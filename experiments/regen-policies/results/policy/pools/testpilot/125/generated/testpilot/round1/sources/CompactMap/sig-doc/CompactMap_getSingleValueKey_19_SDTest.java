package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_getSingleValueKey_19_SDTest {

    /**
     * Subclass that exposes the protected getSingleValueKey() method.
     */
    private static class ExposedCompactMap<K, V> extends CompactMap<K, V> {
        @SuppressWarnings("unchecked")
        public K exposeSingleValueKey() {
            return super.getSingleValueKey();
        }
    }

    /**
     * Subclass that overrides getSingleValueKey() to return a custom key.
     */
    private static class CustomKeyCompactMap<K, V> extends CompactMap<K, V> {
        @Override
        protected K getSingleValueKey() {
            // Return a custom key different from the default "id"
            return (K) "customKey";
        }

        @SuppressWarnings("unchecked")
        public K exposeSingleValueKey() {
            return super.getSingleValueKey();
        }
    }

    @Test
    public void testGetSingleValueKey() {
        // Test the default implementation – should return "id"
        ExposedCompactMap<String, Integer> defaultMap = new ExposedCompactMap<>();
        assertEquals("Default single‑value key should be \"id\"", "id", defaultMap.exposeSingleValueKey());

        // Test an overridden implementation – should return the custom key
        CustomKeyCompactMap<String, Integer> customMap = new CustomKeyCompactMap<>();
        assertEquals("Overridden single‑value key should be \"customKey\"",
                "customKey", customMap.exposeSingleValueKey());
    }
}
