package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_maskNullKey_1_SBTest {

    /**
     * Concrete subclass that simply exposes the protected maskNullKey method for testing.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
        TestMap() {
            super(new ConcurrentHashMap<>());
        }

        // Expose the protected method for the test.
        Object maskNullKeyPublic(String key) {
            return maskNullKey(key);
        }
    }

    @Test
    public void testMaskNullKey() {
        TestMap map = new TestMap();

        // When the key is null we expect a non‑null sentinel object.
        Object maskedNull = map.maskNullKeyPublic(null);
        assertNotNull("Null key should be masked with a non‑null sentinel", maskedNull);

        // The sentinel should be consistent across calls.
        Object maskedNullAgain = map.maskNullKeyPublic(null);
        assertSame("Masking null repeatedly should return the same sentinel instance",
                maskedNull, maskedNullAgain);

        // When the key is non‑null we expect the original key back unchanged.
        String realKey = "realKey";
        Object maskedReal = map.maskNullKeyPublic(realKey);
        assertSame("Non‑null key should be returned unchanged", realKey, maskedReal);
    }
}
