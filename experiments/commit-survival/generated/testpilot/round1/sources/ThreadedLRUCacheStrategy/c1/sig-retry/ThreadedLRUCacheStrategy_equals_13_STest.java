package com.cedarsoftware.util.cache;

import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_equals_13_STest {

    /**
     * Helper that creates a {@link ThreadedLRUCacheStrategy} instance using the
     * two‑int constructor that the class currently provides. If the constructor
     * signature changes the test will fail, which is appropriate because the
     * equality contract depends on the configuration supplied to the constructor.
     */
    private ThreadedLRUCacheStrategy createStrategy(int size, int concurrency) throws Exception {
        Constructor<ThreadedLRUCacheStrategy> ctor =
                ThreadedLRUCacheStrategy.class.getDeclaredConstructor(int.class, int.class);
        ctor.setAccessible(true);
        return ctor.newInstance(size, concurrency);
    }

    @Test
    public void testEquals() throws Exception {
        // Create two instances with identical configuration – they should be equal
        ThreadedLRUCacheStrategy strategy1 = createStrategy(16, 4);
        ThreadedLRUCacheStrategy strategy2 = createStrategy(16, 4);

        // Reflexive
        assertTrue("Object should be equal to itself", strategy1.equals(strategy1));

        // Symmetric and consistent for two identically‑configured objects
        assertTrue("Two default‑configured instances should be equal", strategy1.equals(strategy2));
        assertTrue("Equality should be symmetric", strategy2.equals(strategy1));

        // Comparison with null must return false
        assertFalse("Object should not be equal to null", strategy1.equals(null));

        // Comparison with an object of a different type must return false
        assertFalse("Object should not be equal to an instance of a different class",
                strategy1.equals("some string"));

        // Instances with different configuration should not be equal.
        ThreadedLRUCacheStrategy differentSize = createStrategy(42, 4);
        assertFalse("Instances with different configuration should not be equal",
                strategy1.equals(differentSize));
    }
}
