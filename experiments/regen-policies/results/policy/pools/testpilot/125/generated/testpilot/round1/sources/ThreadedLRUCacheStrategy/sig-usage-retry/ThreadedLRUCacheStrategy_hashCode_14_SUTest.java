package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_hashCode_14_SUTest {

    @Test
    public void testHashCode() {
        // The ThreadedLRUCacheStrategy constructor requires two int arguments
        // (typically the maximum size of the cache and the number of threads).
        // Use the same arguments for both instances so that they have identical
        // internal state.
        ThreadedLRUCacheStrategy<Object, Object> cacheStrategy1 = new ThreadedLRUCacheStrategy<>(16, 4);
        ThreadedLRUCacheStrategy<Object, Object> cacheStrategy2 = new ThreadedLRUCacheStrategy<>(16, 4);

        // The hashCode contract requires that repeated calls on the same instance
        // return the same value.
        int hash1FirstCall = cacheStrategy1.hashCode();
        int hash1SecondCall = cacheStrategy1.hashCode();
        assertEquals(
                "hashCode must be consistent across multiple invocations on the same object",
                hash1FirstCall, hash1SecondCall);

        // Two freshly constructed objects that have identical internal state should
        // produce the same hash code (the implementation of ThreadedLRUCacheStrategy
        // bases hashCode on its configuration fields).
        int hash2 = cacheStrategy2.hashCode();
        assertEquals(
                "Two default‑constructed strategies with identical configuration should have identical hash codes",
                hash1FirstCall, hash2);
    }
}
