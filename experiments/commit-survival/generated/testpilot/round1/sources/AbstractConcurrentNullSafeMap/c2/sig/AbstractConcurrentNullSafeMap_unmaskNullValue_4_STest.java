package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for the protected {@code unmaskNullValue(Object)} method of
 * {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_unmaskNullValue_4_STest {

    /**
     * Concrete implementation of the abstract class so we can invoke the
     * protected methods for testing.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
        @Override
        protected java.util.concurrent.ConcurrentMap<String, String> createMap() {
            return new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testUnmaskNullValue() {
        TestMap map = new TestMap();

        // 1. Mask a null value and verify that unmaskNullValue returns null.
        Object maskedNull = map.maskNullValue(null);
        assertNull("unmaskNullValue should return null when given the masked null object",
                map.unmaskNullValue(maskedNull));

        // 2. Mask a non‑null value and verify that unmaskNullValue returns the original value.
        String original = "test-value";
        Object maskedValue = map.maskNullValue(original);
        assertEquals("unmaskNullValue should return the original non‑null value",
                original, map.unmaskNullValue(maskedValue));

        // 3. Pass a raw non‑masked value directly to unmaskNullValue.
        assertEquals("unmaskNullValue should return the argument unchanged when it is not the mask",
                original, map.unmaskNullValue(original));
    }
}
