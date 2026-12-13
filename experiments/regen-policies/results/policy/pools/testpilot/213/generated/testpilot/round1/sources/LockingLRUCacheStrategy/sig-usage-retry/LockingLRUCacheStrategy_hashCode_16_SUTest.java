package com.cedarsoftware.util.cache;

import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_hashCode_16_SUTest {

    @Test
    public void testHashCode() {
        // Two strategies constructed with the same maxSize must be equal and therefore have the same hash code
        LockingLRUCacheStrategy cacheStrategy1 = new LockingLRUCacheStrategy(16);
        LockingLRUCacheStrategy cacheStrategy2 = new LockingLRUCacheStrategy(16);

        int hash1 = cacheStrategy1.hashCode();
        int hash2 = cacheStrategy2.hashCode();

        // hashCode must be deterministic
        assertEquals("First call to hashCode should be repeatable", hash1, cacheStrategy1.hashCode());

        // Two default‑constructed strategies (with the same maxSize) should produce identical hash codes
        assertEquals("Two instances with the same maxSize should have the same hashCode", hash1, hash2);

        // A strategy with a different maxSize must produce a different hash code
        LockingLRUCacheStrategy cacheStrategy3 = new LockingLRUCacheStrategy(17);
        int alteredHash = cacheStrategy3.hashCode();

        assertNotEquals("Changing a field that contributes to hashCode must change the result",
                hash1, alteredHash);
    }
}
