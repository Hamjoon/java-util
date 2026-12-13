package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_hashCode_16_SUTest {

    @Test
    public void testHashCode() throws Exception {
        // Create two fresh instances – they should be logically equal and therefore have the same hash code
        LockingLRUCacheStrategy cacheStrategy1 = new LockingLRUCacheStrategy();
        LockingLRUCacheStrategy cacheStrategy2 = new LockingLRUCacheStrategy();

        int hash1 = cacheStrategy1.hashCode();
        int hash2 = cacheStrategy2.hashCode();

        // hashCode must be deterministic
        assertEquals("First call to hashCode should be repeatable", hash1, cacheStrategy1.hashCode());

        // Two default‑constructed strategies should produce identical hash codes
        assertEquals("Two default instances should have the same hashCode", hash1, hash2);

        // Change an internal field that participates in hashCode calculation and verify the hash changes.
        // The field name is based on the current implementation of LockingLRUCacheStrategy (maxSize).
        // If the field name changes in a future version, this test will fail, which is appropriate
        // because the contract of hashCode would have changed.
        Field maxSizeField = LockingLRUCacheStrategy.class.getDeclaredField("maxSize");
        maxSizeField.setAccessible(true);
        int originalMaxSize = (int) maxSizeField.get(cacheStrategy2);
        int alteredMaxSize = originalMaxSize + 1; // ensure a different value
        maxSizeField.setInt(cacheStrategy2, alteredMaxSize);

        int alteredHash = cacheStrategy2.hashCode();

        // The altered instance must now have a different hash code
        assertNotEquals("Altering a field that contributes to hashCode must change the result",
                hash1, alteredHash);
    }
}
