package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_hashCode_15_SUTest {

    @Test
    public void testHashCode() {
        // The strategy requires a capacity argument; use the same capacity for both instances.
        // Use raw types (or explicit generic parameters) – the hashCode contract does not depend on the key/value types.
        LockingLRUCacheStrategy<Object, Object> cacheStrategy1 = new LockingLRUCacheStrategy<>(10);
        LockingLRUCacheStrategy<Object, Object> cacheStrategy2 = new LockingLRUCacheStrategy<>(10);

        // The hashCode contract requires that equal objects have the same hash code.
        // Two freshly‑created strategies with identical configuration must therefore produce identical hash codes.
        assertEquals(
                "Two default‑constructed strategies with the same capacity should have identical hash codes",
                cacheStrategy1.hashCode(),
                cacheStrategy2.hashCode()
        );

        // hashCode must be consistent: repeated invocations on the same instance must return the same value.
        int firstCall = cacheStrategy1.hashCode();
        int secondCall = cacheStrategy1.hashCode();
        assertEquals(
                "hashCode must be consistent across multiple calls on the same instance",
                firstCall,
                secondCall
        );
    }
}
