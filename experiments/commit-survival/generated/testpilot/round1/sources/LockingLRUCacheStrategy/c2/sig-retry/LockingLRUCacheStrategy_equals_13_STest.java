package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_equals_13_STest {

    @Test
    public void testEquals() {
        // Both strategies are created with the same capacity (default value for the test)
        LockingLRUCacheStrategy<?, ?> strategy1 = new LockingLRUCacheStrategy<>(10);
        LockingLRUCacheStrategy<?, ?> strategy2 = new LockingLRUCacheStrategy<>(10);

        // Reflexive: object must equal itself
        assertTrue("Object should be equal to itself", strategy1.equals(strategy1));

        // Symmetric & consistent: two default‑constructed strategies with the same capacity should be equal
        assertTrue("Two instances with the same configuration should be equal", strategy1.equals(strategy2));
        assertTrue("Equality should be symmetric", strategy2.equals(strategy1));

        // Null comparison must return false
        assertFalse("Object should not be equal to null", strategy1.equals(null));

        // Comparison with an unrelated type must return false
        assertFalse("Object should not be equal to an instance of a different class",
                strategy1.equals("some string"));
    }
}
