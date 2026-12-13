package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_hashCode_14_STest {

    @SuppressWarnings("unchecked")
    @Test
    public void testHashCode() {
        // Create a TTLCache instance and populate it with a few entries.
        // TTLCache is not a generic class in this version, so we use the raw type.
        TTLCache cache = new TTLCache();
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);

        // Compute the hash code twice and verify that it is deterministic
        // (i.e., the same value is returned on successive calls for the same state).
        int firstHash = cache.hashCode();
        int secondHash = cache.hashCode();

        assertEquals(
                "hashCode should be consistent across multiple invocations for the same cache state",
                firstHash,
                secondHash
        );
    }
}
