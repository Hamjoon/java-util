package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_getSingleValueKey_20_SBDTest {

    /**
     * A concrete subclass that exposes the protected {@code getSingleValueKey}
     * method as public for testing the default behavior.
     */
    private static class DefaultKeyMap extends CompactMap<Object, Object> {
        @Override
        public Object getSingleValueKey() {
            // expose the protected method
            return super.getSingleValueKey();
        }
    }

    /**
     * A concrete subclass that overrides {@code getSingleValueKey}
     * to return a custom key and makes the method public for testing.
     */
    private static class CustomKeyMap extends CompactMap<Object, Object> {
        private static final String CUSTOM_KEY = "customKey";

        @Override
        public Object getSingleValueKey() {
            return CUSTOM_KEY;
        }
    }

    @Test
    public void testGetSingleValueKey() {
        // Verify the default implementation returns the constant "id"
        DefaultKeyMap defaultMap = new DefaultKeyMap();
        Object defaultKey = defaultMap.getSingleValueKey();
        assertEquals("The default single‑value key should be \"id\"", "id", defaultKey);

        // Verify that a subclass can override the key
        CustomKeyMap customMap = new CustomKeyMap();
        Object customKey = customMap.getSingleValueKey();
        assertEquals("The overridden single‑value key should be \"customKey\"",
                     "customKey", customKey);
    }
}
