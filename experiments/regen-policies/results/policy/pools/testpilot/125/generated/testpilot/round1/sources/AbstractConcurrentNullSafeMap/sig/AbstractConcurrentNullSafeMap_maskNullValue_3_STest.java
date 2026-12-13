package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the protected {@code maskNullValue(V)} method of {@link AbstractConcurrentNullSafeMap}.
 * The test verifies that a {@code null} value is replaced by a unique sentinel object,
 * while non‑null values are returned unchanged.
 */
public class AbstractConcurrentNullSafeMap_maskNullValue_3_STest {

    /**
     * Minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * required to instantiate the abstract class for testing.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
        private final ConcurrentMap<String, Object> delegate = new ConcurrentHashMap<>();

        @Override
        protected ConcurrentMap<String, Object> createMap() {
            return delegate;
        }
    }

    @Test
    public void testMaskNullValue() {
        TestMap map = new TestMap();

        // mask a null value – should return a non‑null sentinel object
        Object maskedNull1 = map.maskNullValue(null);
        assertNotNull("maskNullValue(null) should not return null", maskedNull1);

        // subsequent calls with null should return the same sentinel instance
        Object maskedNull2 = map.maskNullValue(null);
        assertSame("maskNullValue(null) should return the same sentinel instance", maskedNull1, maskedNull2);

        // mask a non‑null value – should return the original value unchanged
        String original = "testValue";
        Object maskedNonNull = map.maskNullValue(original);
        assertSame("maskNullValue(non‑null) should return the original object", original, maskedNonNull);

        // the sentinel must be distinct from any real value
        assertNotEquals("Sentinel object must not be equal to a real value", original, maskedNull1);
    }
}
