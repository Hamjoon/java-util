package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for the protected {@code unmaskNullKey(Object)} method of
 * {@link ConcurrentNavigableMapNullSafe}.  A concrete subclass is used to expose the
 * method for testing.
 */
public class ConcurrentNavigableMapNullSafe_unmaskNullKey_2_STest {

    /** Simple concrete subclass that exposes the protected mask/unmask methods. */
    private static class TestMap extends ConcurrentNavigableMapNullSafe<Object, Object> {
        /**
         * The {@code ConcurrentNavigableMapNullSafe} class does not expose a constructor
         * that accepts a delegate map; instead it expects a {@code Comparator} (as it
         * extends {@code ConcurrentSkipListMap}).  For the purpose of these tests we
         * only need the masking logic, so we invoke the protected constructor with a
         * {@code null} comparator, which yields the natural ordering.
         */
        TestMap() {
            super((java.util.Comparator<? super Object>) null);
        }

        /** Expose the protected {@code unmaskNullKey} as public for the test. */
        public Object publicUnmaskNullKey(Object maskedKey) {
            return unmaskNullKey(maskedKey);
        }

        /** Expose the protected {@code maskNullKey} as public for the test. */
        public Object publicMaskNullKey(Object key) {
            return maskNullKey(key);
        }
    }

    @Test
    public void testUnmaskNullKey() {
        // Create a concrete instance (the underlying map is not needed for mask/unmask).
        TestMap map = new TestMap();

        // 1. When the original key is null, maskNullKey should return the internal
        //    placeholder object, and unmaskNullKey should convert it back to null.
        Object maskedNull = map.publicMaskNullKey(null);
        assertNotNull("maskNullKey(null) must return a non‑null placeholder", maskedNull);
        Object unmaskedNull = map.publicUnmaskNullKey(maskedNull);
        assertNull("unmaskNullKey should return null for the placeholder", unmaskedNull);

        // 2. For a non‑null key, maskNullKey should return the key itself (or an
        //    equivalent representation) and unmaskNullKey should return the original key.
        String originalKey = "testKey";
        Object maskedKey = map.publicMaskNullKey(originalKey);
        // The mask may return the same instance for non‑null keys.
        // In any case, unmask must give back the original key.
        Object unmaskedKey = map.publicUnmaskNullKey(maskedKey);
        assertSame("unmaskNullKey should return the original non‑null key", originalKey, unmaskedKey);

        // 3. Passing an object that was never masked should simply be returned unchanged.
        Object randomObj = new Object();
        Object result = map.publicUnmaskNullKey(randomObj);
        assertSame("unmaskNullKey should return the argument unchanged when it is not the placeholder",
                randomObj, result);
    }
}
