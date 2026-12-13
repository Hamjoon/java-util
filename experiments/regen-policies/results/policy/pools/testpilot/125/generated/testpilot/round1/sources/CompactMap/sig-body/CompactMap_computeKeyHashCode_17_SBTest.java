package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_computeKeyHashCode_17_SBTest {

    /**
     * Subclass of CompactMap that allows us to control the case‑insensitivity flag
     * and expose the protected {@code computeKeyHashCode} method for testing.
     */
    private static class TestCompactMap extends CompactMap {
        private final boolean caseInsensitive;

        TestCompactMap(boolean caseInsensitive) {
            this.caseInsensitive = caseInsensitive;
        }

        @Override
        protected boolean isCaseInsensitive() {
            return caseInsensitive;
        }

        /** Expose the protected method so the test can call it directly. */
        public int computeKeyHashCodePublic(Object key) {
            return super.computeKeyHashCode(key);
        }
    }

    @Test
    public void testComputeKeyHashCode() {
        // 1. String key, case‑sensitive (default)
        TestCompactMap mapSensitive = new TestCompactMap(false);
        String key = "TeStKeY";
        int expectedSensitive = key.hashCode();
        int actualSensitive = mapSensitive.computeKeyHashCodePublic(key);
        assertEquals("Case‑sensitive string should use normal hashCode()", expectedSensitive, actualSensitive);

        // 2. String key, case‑insensitive
        TestCompactMap mapInsensitive = new TestCompactMap(true);
        int expectedInsensitive = StringUtilities.hashCodeIgnoreCase(key);
        int actualInsensitive = mapInsensitive.computeKeyHashCodePublic(key);
        assertEquals("Case‑insensitive string should use hashCodeIgnoreCase()", expectedInsensitive, actualInsensitive);

        // 3. Null key
        int expectedNull = 0;
        int actualNull = mapSensitive.computeKeyHashCodePublic(null);
        assertEquals("Null key should return 0", expectedNull, actualNull);

        // 4. Key is the map itself
        int expectedSelf = 37;
        int actualSelf = mapSensitive.computeKeyHashCodePublic(mapSensitive);
        assertEquals("Key equal to the map itself should return 37", expectedSelf, actualSelf);

        // 5. Non‑String, non‑null, non‑self key (e.g., Integer)
        Integer intKey = 42;
        int expectedInt = intKey.hashCode();
        int actualInt = mapSensitive.computeKeyHashCodePublic(intKey);
        assertEquals("Non‑String key should use its own hashCode()", expectedInt, actualInt);
    }
}
