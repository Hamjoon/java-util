package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code maskNullKey(K)} method of {@link ConcurrentNavigableMapNullSafe}.
 */
public class ConcurrentNavigableMapNullSafe_maskNullKey_1_SBTest {

    /**
     * Simple concrete subclass that exposes the protected {@code maskNullKey} method for testing.
     */
    private static class TestMap extends ConcurrentNavigableMapNullSafe<String, String> {
        /** Exposes the protected method as public for the test. */
        public Object mask(Object key) {
            // The cast is safe for the purposes of this test.
            @SuppressWarnings("unchecked")
            String k = (String) key;
            return super.maskNullKey(k);
        }
    }

    @Test
    public void testMaskNullKey() throws Exception {
        // Arrange – create a test map instance.
        TestMap map = new TestMap();

        // Obtain the sentinel object that the implementation uses for null keys.
        Field sentinelField = ConcurrentNavigableMapNullSafe.class.getDeclaredField("NULL_KEY_SENTINEL");
        sentinelField.setAccessible(true);
        Object nullSentinel = sentinelField.get(null); // static field, instance argument ignored

        // Act & Assert – when the key is null the sentinel should be returned.
        Object resultForNull = map.mask(null);
        assertSame("maskNullKey(null) should return the NULL_KEY_SENTINEL", nullSentinel, resultForNull);

        // Act & Assert – when the key is non‑null the same key instance should be returned.
        String nonNullKey = "testKey";
        Object resultForNonNull = map.mask(nonNullKey);
        assertSame("maskNullKey(non‑null) should return the original key", nonNullKey, resultForNonNull);
    }
}
