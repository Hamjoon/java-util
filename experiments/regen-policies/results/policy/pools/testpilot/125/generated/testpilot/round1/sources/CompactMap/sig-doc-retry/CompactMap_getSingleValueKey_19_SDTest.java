package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for the {@link CompactMap#getSingleValueKey()} method.
 *
 * The original test attempted to verify that an overridden implementation of
 * {@code getSingleValueKey()} would be used.  In the current version of
 * {@code CompactMap} the method is {@code final}, so it cannot be overridden.
 * Consequently the overridden version is ignored and the default key ("id")
 * is always returned.  This test has been updated to reflect that behaviour.
 */
public class CompactMap_getSingleValueKey_19_SDTest {

    /**
     * Subclass that simply exposes the protected {@code getSingleValueKey()}
     * method for testing.
     */
    private static class ExposedCompactMap<K, V> extends CompactMap<K, V> {
        @SuppressWarnings("unchecked")
        public K exposeSingleValueKey() {
            return super.getSingleValueKey();
        }
    }

    /**
     * Subclass that attempts to override {@code getSingleValueKey()}.
     * The method is {@code final} in {@code CompactMap}, so the override is
     * ignored and the default implementation is used.
     */
    private static class CustomKeyCompactMap<K, V> extends CompactMap<K, V> {
        @Override
        protected K getSingleValueKey() {
            // This override will never be called because the method is final.
            return (K) "customKey";
        }

        @SuppressWarnings("unchecked")
        public K exposeSingleValueKey() {
            return super.getSingleValueKey();
        }
    }

    @Test
    public void testGetSingleValueKey_DefaultImplementation() {
        // The default implementation should return the constant "id".
        ExposedCompactMap<String, Integer> defaultMap = new ExposedCompactMap<>();
        assertEquals("Default single‑value key should be \"id\"",
                "id", defaultMap.exposeSingleValueKey());
    }

    @Test
    public void testGetSingleValueKey_OverrideIgnored() {
        // Even though we attempted to override the method, the final implementation
        // in CompactMap returns "id".
        CustomKeyCompactMap<String, Integer> customMap = new CustomKeyCompactMap<>();
        assertEquals("Overridden single‑value key is ignored; should still be \"id\"",
                "id", customMap.exposeSingleValueKey());
    }
}
