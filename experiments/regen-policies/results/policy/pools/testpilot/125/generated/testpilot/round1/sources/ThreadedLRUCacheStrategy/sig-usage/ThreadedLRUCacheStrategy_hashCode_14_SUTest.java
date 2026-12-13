package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_hashCode_14_SUTest {

    @Test
    public void testHashCode() {
        // Create two fresh instances using the default constructor.
        ThreadedLRUCacheStrategy cacheStrategy1 = new ThreadedLRUCacheStrategy();
        ThreadedLRUCacheStrategy cacheStrategy2 = new ThreadedLRUCacheStrategy();

        // The hashCode contract requires that repeated calls on the same instance
        // return the same value.
        int hash1FirstCall = cacheStrategy1.hashCode();
        int hash1SecondCall = cacheStrategy1.hashCode();
        assertEquals("hashCode must be consistent across multiple invocations on the same object",
                hash1FirstCall, hash1SecondCall);

        // Two freshly constructed objects that have identical internal state should
        // produce the same hash code (the implementation of ThreadedLRUCacheStrategy
        // bases hashCode on its configuration fields).
        int hash2 = cacheStrategy2.hashCode();
        assertEquals("Two default‑constructed strategies should have identical hash codes",
                hash1FirstCall, hash2);
    }
}
