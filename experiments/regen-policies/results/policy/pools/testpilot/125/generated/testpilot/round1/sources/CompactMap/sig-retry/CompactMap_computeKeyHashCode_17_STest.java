package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;

/**
 * Tests for the protected {@code computeKeyHashCode(Object)} method of {@link CompactMap}.
 * The test accesses the method via a package‑private subclass that exposes it publicly.
 */
public class CompactMap_computeKeyHashCode_17_STest {

    /** Simple subclass that makes the protected method accessible for testing. */
    static class TestableCompactMap extends CompactMap<Object, Object> {
        /** Exposes the protected method. */
        public int computeHash(Object key) {
            return super.computeKeyHashCode(key);
        }
    }

    /** Replicates the hash mixing algorithm used inside {@link CompactMap#computeKeyHashCode}. */
    private static int expectedHash(Object key) {
        int h = (key == null) ? 0 : key.hashCode();
        // The algorithm mirrors the one used in CompactMap (derived from older JDK HashMap implementations)
        h ^= (h >>> 20) ^ (h >>> 12);
        return h ^ (h >>> 7) ^ (h >>> 4);
    }

    @Test
    public void testComputeKeyHashCode() {
        TestableCompactMap map = new TestableCompactMap();

        // 1. Null key should yield 0
        assertEquals("Null key must produce hash 0", 0, map.computeHash(null));

        // 2. Verify that the hash matches the algorithm used by CompactMap
        Object[] keys = {
                "simpleString",
                "",
                "AnotherStringWithDifferentLength",
                Integer.valueOf(12345),
                Long.valueOf(9876543210L),
                new Object() {
                    @Override public int hashCode() { return 0xABCDEF01; }
                }
        };

        for (Object key : keys) {
            int expected = expectedHash(key);
            int actual   = map.computeHash(key);
            assertEquals("Hash mismatch for key: " + key, expected, actual);
        }

        // 3. Two distinct but equal objects must produce the same hash
        String a = new String("equal");
        String b = new String("equal");
        assertEquals("Equal objects must have identical computed hash",
                map.computeHash(a), map.computeHash(b));
    }
}
