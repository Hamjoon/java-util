package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_unmaskNullKey_2_STest {

    /**
     * Subclass that makes the protected mask/unmask methods visible for testing.
     */
    private static class TestMap extends ConcurrentNavigableMapNullSafe<Object, Object> {
        TestMap() {
            super();
        }

        /** expose the protected maskNullKey method */
        Object mask(Object key) {
            return super.maskNullKey(key);
        }

        /** expose the protected unmaskNullKey method */
        Object unmask(Object maskedKey) {
            return super.unmaskNullKey(maskedKey);
        }
    }

    @Test
    public void testUnmaskNullKey() {
        TestMap map = new TestMap();

        // 1. Non‑null key should be returned unchanged.
        String original = "nonNullKey";
        Object maskedNonNull = map.mask(original);
        // the mask operation should return the original object for non‑null keys
        assertSame("Masking a non‑null key must return the same instance", original, maskedNonNull);
        // unmasking must give back the original key
        assertSame("Unmasking a non‑null masked key must return the original key",
                original, map.unmask(maskedNonNull));

        // 2. Null key should be masked to a special sentinel and unmasked back to null.
        Object maskedNull = map.mask(null);
        assertNotNull("Masking a null key must return a sentinel object, not null", maskedNull);
        assertNull("Unmasking the sentinel must yield null", map.unmask(maskedNull));
    }
}
