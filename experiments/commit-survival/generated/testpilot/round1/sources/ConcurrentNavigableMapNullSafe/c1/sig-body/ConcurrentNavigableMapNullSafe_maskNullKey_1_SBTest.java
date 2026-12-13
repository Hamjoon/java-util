package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code maskNullKey(K)} method of {@link ConcurrentNavigableMapNullSafe}.
 * The method should return a sentinel object when the supplied key is {@code null},
 * and return the original key otherwise.
 */
public class ConcurrentNavigableMapNullSafe_maskNullKey_1_SBTest {

    /**
     * Simple concrete subclass that allows us to instantiate {@link ConcurrentNavigableMapNullSafe}.
     * No additional behaviour is required for this test.
     */
    private static class TestMap extends ConcurrentNavigableMapNullSafe<Object, Object> {
        public TestMap() {
            super();
        }
    }

    @Test
    public void testMaskNullKey() throws Exception {
        // Arrange: create an instance and obtain reflective access to the protected method.
        TestMap map = new TestMap();
        Method maskNullKey = ConcurrentNavigableMapNullSafe.class
                .getDeclaredMethod("maskNullKey", Object.class);
        maskNullKey.setAccessible(true);

        // Act & Assert: null key should be replaced by the sentinel.
        Object returnedForNull = maskNullKey.invoke(map, (Object) null);
        Field sentinelField = ConcurrentNavigableMapNullSafe.class
                .getDeclaredField("NULL_KEY_SENTINEL");
        sentinelField.setAccessible(true);
        Object expectedSentinel = sentinelField.get(null);
        assertSame("maskNullKey(null) must return the NULL_KEY_SENTINEL", expectedSentinel, returnedForNull);

        // Act & Assert: non‑null key should be returned unchanged.
        String nonNullKey = "myKey";
        Object returnedForNonNull = maskNullKey.invoke(map, nonNullKey);
        assertSame("maskNullKey(non‑null) must return the original key", nonNullKey, returnedForNonNull);
    }
}
