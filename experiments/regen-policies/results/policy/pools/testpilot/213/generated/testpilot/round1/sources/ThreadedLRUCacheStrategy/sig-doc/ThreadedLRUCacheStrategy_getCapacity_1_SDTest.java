package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ThreadedLRUCacheStrategy#getCapacity()}.
 */
public class ThreadedLRUCacheStrategy_getCapacity_1_SDTest {

    @Test
    public void testGetCapacity() throws Exception {
        // The capacity we expect the cache strategy to report.
        final int expectedCapacity = 42;

        ThreadedLRUCacheStrategy strategy;

        // Try to instantiate the strategy using a constructor that accepts an int capacity.
        // If such a constructor does not exist, fall back to the no‑arg constructor and
        // set the internal capacity field via reflection.
        try {
            java.lang.reflect.Constructor<ThreadedLRUCacheStrategy> ctor =
                    ThreadedLRUCacheStrategy.class.getConstructor(int.class);
            strategy = ctor.newInstance(expectedCapacity);
        } catch (NoSuchMethodException e) {
            // No int‑arg constructor – use the default constructor.
            strategy = ThreadedLRUCacheStrategy.class.getDeclaredConstructor().newInstance();

            // Locate a private int field that likely stores the capacity.
            java.lang.reflect.Field capacityField = null;
            for (java.lang.reflect.Field f : ThreadedLRUCacheStrategy.class.getDeclaredFields()) {
                if (f.getType() == int.class &&
                        (f.getName().toLowerCase().contains("capacity") ||
                         f.getName().toLowerCase().contains("max") ||
                         f.getName().toLowerCase().contains("size"))) {
                    capacityField = f;
                    break;
                }
            }

            if (capacityField == null) {
                throw new IllegalStateException("Unable to locate a capacity field in ThreadedLRUCacheStrategy");
            }

            capacityField.setAccessible(true);
            capacityField.setInt(strategy, expectedCapacity);
        }

        // Verify that getCapacity() returns the value we set.
        assertEquals("The reported capacity should match the value supplied at construction",
                expectedCapacity, strategy.getCapacity());
    }
}
