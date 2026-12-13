package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_hashCode_15_SUTest {

    @Test
    public void testHashCode() {
        // Create two independent instances using the default constructor.
        // The class is generic, but we can use raw types for the purpose of this test.
        LockingLRUCacheStrategy cacheStrategy1 = new LockingLRUCacheStrategy();
        LockingLRUCacheStrategy cacheStrategy2 = new LockingLRUCacheStrategy();

        // The hashCode contract requires that equal objects have the same hash code.
        // For two freshly‑created strategies with identical configuration the hash codes must match.
        assertEquals("Two default‑constructed strategies should have identical hash codes",
                     cacheStrategy1.hashCode(),
                     cacheStrategy2.hashCode());

        // hashCode must be consistent: repeated invocations on the same instance must return the same value.
        int firstCall = cacheStrategy1.hashCode();
        int secondCall = cacheStrategy1.hashCode();
        assertEquals("hashCode must be consistent across multiple calls on the same instance",
                     firstCall,
                     secondCall);
    }
}
