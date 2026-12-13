package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_equals_14_STest {

    @Test
    public void testEquals() {
        // Create two distinct instances of the class under test with the same capacity
        LockingLRUCacheStrategy<Object, Object> strategy1 = new LockingLRUCacheStrategy<>(10);
        LockingLRUCacheStrategy<Object, Object> strategy2 = new LockingLRUCacheStrategy<>(10);

        // Reflexivity: an object must be equal to itself
        assertTrue("Object should be equal to itself", strategy1.equals(strategy1));

        // Consistency: repeated calls should return the same result
        assertTrue("Repeated equality check should be consistent", strategy1.equals(strategy1));
        assertTrue("Repeated equality check should be consistent", strategy1.equals(strategy1));

        // Null comparison: must return false
        assertFalse("Object should not be equal to null", strategy1.equals(null));

        // Different type comparison: must return false
        assertFalse("Object should not be equal to an instance of a different class",
                strategy1.equals("some string"));
        assertFalse("Object should not be equal to a generic Object instance",
                strategy1.equals(new Object()));

        // Two distinct instances: verify symmetry (and consistency) of equals
        boolean firstComparison = strategy1.equals(strategy2);
        boolean secondComparison = strategy2.equals(strategy1);
        assertEquals("Equality should be symmetric", firstComparison, secondComparison);
    }
}
