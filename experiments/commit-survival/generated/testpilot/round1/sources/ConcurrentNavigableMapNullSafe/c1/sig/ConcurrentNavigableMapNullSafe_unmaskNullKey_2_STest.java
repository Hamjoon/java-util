package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_unmaskNullKey_2_STest {

    /**
     * Helper subclass that exposes the protected mask/unmask methods for testing.
     */
    private static class TestMap extends ConcurrentNavigableMapNullSafe<Object, Object> {
        TestMap(ConcurrentNavigableMap<Object, Object> delegate) {
            super(delegate);
        }

        Object publicMaskNullKey(Object key) {
            return super.maskNullKey(key);
        }

        Object publicUnmaskNullKey(Object maskedKey) {
            return super.unmaskNullKey(maskedKey);
        }
    }

    @Test
    public void testUnmaskNullKey() {
        // create a concrete delegate map
        ConcurrentNavigableMap<Object, Object> delegate = new ConcurrentSkipListMap<>();
        TestMap map = new TestMap(delegate);

        // 1. Non‑null key should round‑trip unchanged
        String originalKey = "nonNullKey";
        Object masked = map.publicMaskNullKey(originalKey);
        Object unmasked = map.publicUnmaskNullKey(masked);
        assertEquals("Non‑null key should be returned unchanged after unmasking", originalKey, unmasked);

        // 2. Null key should be masked to a sentinel and unmasked back to null
        Object maskedNull = map.publicMaskNullKey(null);
        Object unmaskedNull = map.publicUnmaskNullKey(maskedNull);
        assertNull("Masked null key should be unmasked back to null", unmaskedNull);

        // 3. Passing a value that was never masked should be returned as‑is
        Object randomObject = new Object();
        Object result = map.publicUnmaskNullKey(randomObject);
        assertSame("Unmasking an unrelated object should return the same instance", randomObject, result);
    }
}
