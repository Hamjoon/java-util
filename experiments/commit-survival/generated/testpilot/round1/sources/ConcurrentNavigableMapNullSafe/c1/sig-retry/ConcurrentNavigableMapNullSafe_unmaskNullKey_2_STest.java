package com.cedarsoftware.util;

import org.junit.Test;
import java.util.Comparator;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_unmaskNullKey_2_STest {

    /**
     * Helper subclass that exposes the protected mask/unmask methods for testing.
     * The original {@code ConcurrentNavigableMapNullSafe} class only provides a
     * constructor that accepts a {@link Comparator}.  For the purpose of these
     * unit‑tests we do not need any underlying map – we only need to be able to
     * call the protected {@code maskNullKey} and {@code unmaskNullKey} methods.
     */
    private static class TestMap extends ConcurrentNavigableMapNullSafe<Object, Object> {
        TestMap() {
            // The superclass expects a Comparator; passing {@code null} means natural ordering.
            super((Comparator<? super Object>) null);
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
        // Create the test wrapper – no delegate map is required for mask/unmask testing.
        TestMap map = new TestMap();

        // 1. Non‑null key should round‑trip unchanged.
        String originalKey = "nonNullKey";
        Object masked = map.publicMaskNullKey(originalKey);
        Object unmasked = map.publicUnmaskNullKey(masked);
        assertEquals("Non‑null key should be returned unchanged after unmasking",
                     originalKey, unmasked);

        // 2. Null key should be masked to a sentinel and unmasked back to null.
        Object maskedNull = map.publicMaskNullKey(null);
        Object unmaskedNull = map.publicUnmaskNullKey(maskedNull);
        assertNull("Masked null key should be unmasked back to null", unmaskedNull);

        // 3. Passing a value that was never masked should be returned as‑is.
        Object randomObject = new Object();
        Object result = map.publicUnmaskNullKey(randomObject);
        assertSame("Unmasking an unrelated object should return the same instance",
                   randomObject, result);
    }
}
