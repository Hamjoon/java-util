package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.NullSentinel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_maskNullKey_1_SBTest {

    /**
     * Concrete subclass that makes the protected maskNullKey method visible for testing.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        // expose the protected method as public for the test
        public Object maskNullKeyPublic(String key) {
            return super.maskNullKey(key);
        }
    }

    @Test
    public void testMaskNullKey() {
        TestMap map = new TestMap();

        // 1. When the key is null we expect the NullSentinel.NULL_KEY sentinel.
        Object maskedNull = map.maskNullKeyPublic(null);
        assertNotNull("maskNullKey should never return null", maskedNull);
        assertSame("Null key should be replaced by NullSentinel.NULL_KEY",
                NullSentinel.NULL_KEY, maskedNull);

        // 2. When the key is a non‑null value we expect the same instance back.
        String key = "myKey";
        Object maskedKey = map.maskNullKeyPublic(key);
        assertSame("Non‑null key should be returned unchanged", key, maskedKey);
    }
}
