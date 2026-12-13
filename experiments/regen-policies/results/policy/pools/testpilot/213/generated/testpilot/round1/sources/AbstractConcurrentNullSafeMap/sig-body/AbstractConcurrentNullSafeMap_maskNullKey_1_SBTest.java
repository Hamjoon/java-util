package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.NullSentinel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_maskNullKey_1_SBTest {

    /**
     * Concrete subclass that simply exposes the protected maskNullKey method for testing.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
        // No additional behavior needed; just expose the protected method.
        Object maskNullKeyPublic(String key) {
            return maskNullKey(key);
        }
    }

    @Test
    public void testMaskNullKey() {
        TestMap map = new TestMap();

        // When the key is null we expect the NullSentinel.NULL_KEY sentinel.
        Object maskedNull = map.maskNullKeyPublic(null);
        assertSame("Null key should be masked with NullSentinel.NULL_KEY", NullSentinel.NULL_KEY, maskedNull);

        // When the key is non‑null we expect the original key back unchanged.
        String realKey = "realKey";
        Object maskedReal = map.maskNullKeyPublic(realKey);
        assertSame("Non‑null key should be returned unchanged", realKey, maskedReal);
    }
}
