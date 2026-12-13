package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_getSingleValueKey_20_SDTest {

    /**
     * Subclass that exposes the protected {@code getSingleValueKey()} method for testing.
     */
    private static class ExposedCompactMap<K, V> extends CompactMap<K, V> {
        /**
         * Calls the protected method from the superclass.
         *
         * @return the single‑value key defined by the implementation
         */
        Object exposeSingleValueKey() {
            return super.getSingleValueKey();
        }
    }

    @Test
    public void testGetSingleValueKey() {
        // Arrange: create an instance of the subclass that exposes the protected method.
        ExposedCompactMap<Object, Object> map = new ExposedCompactMap<>();

        // Act: retrieve the single‑value key.
        Object key = map.exposeSingleValueKey();

        // Assert: the default implementation should return the literal "id".
        assertEquals("The default single‑value key should be \"id\"", "id", key);
    }
}
