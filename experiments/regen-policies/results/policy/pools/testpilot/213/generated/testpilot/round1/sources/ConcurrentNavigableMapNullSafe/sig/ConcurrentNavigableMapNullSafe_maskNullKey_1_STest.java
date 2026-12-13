package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests the protected {@code maskNullKey(K)} method of {@link ConcurrentNavigableMapNullSafe}.
 * The method is exercised via a small concrete subclass that exposes the functionality.
 */
public class ConcurrentNavigableMapNullSafe_maskNullKey_1_STest {

    /**
     * Simple concrete subclass that forwards the protected {@code maskNullKey} method
     * through a public wrapper so it can be invoked from the test.
     */
    private static class TestableMap<K, V> extends ConcurrentNavigableMapNullSafe<K, V> {
        TestableMap(ConcurrentNavigableMap<K, V> delegate) {
            super(delegate);
        }

        /** Exposes the protected {@code maskNullKey} method for testing. */
        Object mask(Object key) {
            // The generic type is erased at runtime, so we can safely pass Object.
            return super.maskNullKey(key);
        }
    }

    @Test
    public void testMaskNullKey() {
        // Create a delegate map – any ConcurrentNavigableMap will do.
        ConcurrentNavigableMap<String, String> delegate = new ConcurrentSkipListMap<>();
        TestableMap<String, String> map = new TestableMap<>(delegate);

        // 1. Masking a null key should return a non‑null sentinel object.
        Object maskedNull1 = map.mask(null);
        assertNotNull("maskNullKey(null) should not return null", maskedNull1);

        // 2. Re‑masking another null should return the *same* sentinel instance.
        Object maskedNull2 = map.mask(null);
        assertSame("maskNullKey(null) should return the same sentinel instance each time",
                maskedNull1, maskedNull2);

        // 3. Masking a non‑null key should return the original key instance unchanged.
        String key = "someKey";
        Object maskedKey = map.mask(key);
        assertSame("maskNullKey(non‑null) should return the original key instance",
                key, maskedKey);

        // 4. The sentinel must not be equal to any legitimate key.
        assertNotEquals("Sentinel object must not be equal to a real key", maskedNull1, key);
    }
}
