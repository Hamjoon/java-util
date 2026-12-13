package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_hashCode_14_STest {

    @Test
    public void testHashCode() {
        // Create two fresh instances of the strategy.
        ThreadedLRUCacheStrategy strategy1 = new ThreadedLRUCacheStrategy();
        ThreadedLRUCacheStrategy strategy2 = new ThreadedLRUCacheStrategy();

        // Verify that repeated calls on the same instance return the same value (hashCode contract).
        int firstCall = strategy1.hashCode();
        int secondCall = strategy1.hashCode();
        assertEquals("hashCode must be consistent across multiple invocations on the same object",
                     firstCall, secondCall);

        // If the class overrides equals, then equal objects must have equal hash codes.
        // Guard the check with a runtime test to avoid false failures if equals is not overridden.
        if (strategy1.equals(strategy2)) {
            assertEquals("Equal objects must have identical hash codes",
                         strategy1.hashCode(), strategy2.hashCode());
        }

        // As a sanity check, ensure that the hash code is an int (always true) and not a constant like 0 for all instances.
        // This is not a strict requirement but helps catch trivial implementations.
        assertNotEquals("Hash code should not be a constant that masks all instances (e.g., 0)",
                        0, firstCall);
    }
}
