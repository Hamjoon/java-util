package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_equals_14_STest {

    @Test
    public void testEquals() {
        // Create two distinct instances of the class under test
        LockingLRUCacheStrategy strategy1 = new LockingLRUCacheStrategy();
        LockingLRUCacheStrategy strategy2 = new LockingLRUCacheStrategy();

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

        // Two distinct instances: we do not assume they are equal (depends on implementation),
        // but we can at least verify that the result is consistent and respects symmetry if they are equal.
        boolean firstComparison = strategy1.equals(strategy2);
        boolean secondComparison = strategy2.equals(strategy1);
        assertEquals("Equality should be symmetric", firstComparison, secondComparison);
    }
}
