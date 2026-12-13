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

    @Test
    public void testComputeKeyHashCode() {
        TestableCompactMap map = new TestableCompactMap();

        // 1. Null key should yield 0
        assertEquals("Null key must produce hash 0", 0, map.computeHash(null));

        // 2. Verify that the hash is the key's hashCode mixed with its upper bits
        //    (the implementation mirrors java.util.HashMap's spread function)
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
            int raw = Objects.hashCode(key);               // key == null ? 0 : key.hashCode()
            int expected = raw ^ (raw >>> 16);            // the mixing performed by CompactMap
            int actual = map.computeHash(key);
            assertEquals("Hash mismatch for key: " + key, expected, actual);
        }

        // 3. Two distinct but equal objects must produce the same hash
        String a = new String("equal");
        String b = new String("equal");
        assertEquals("Equal objects must have identical computed hash",
                map.computeHash(a), map.computeHash(b));
    }
}
