package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_equals_13_STest {

    @Test
    public void testEquals() {
        // Create two default instances – they should be equal
        ThreadedLRUCacheStrategy strategy1 = new ThreadedLRUCacheStrategy();
        ThreadedLRUCacheStrategy strategy2 = new ThreadedLRUCacheStrategy();

        // Reflexive
        assertTrue("Object should be equal to itself", strategy1.equals(strategy1));

        // Symmetric and consistent for two default‑constructed objects
        assertTrue("Two default instances should be equal", strategy1.equals(strategy2));
        assertTrue("Equality should be symmetric", strategy2.equals(strategy1));

        // Comparison with null must return false
        assertFalse("Object should not be equal to null", strategy1.equals(null));

        // Comparison with an object of a different type must return false
        assertFalse("Object should not be equal to an instance of a different class",
                strategy1.equals("some string"));

        // If the implementation supports a constructor with a size argument,
        // a different size should make the objects unequal.
        // Use reflection to attempt to create a differently‑sized instance if such a constructor exists.
        try {
            java.lang.reflect.Constructor<ThreadedLRUCacheStrategy> ctor =
                    ThreadedLRUCacheStrategy.class.getDeclaredConstructor(int.class);
            ctor.setAccessible(true);
            ThreadedLRUCacheStrategy differentSize = ctor.newInstance(42);
            assertFalse("Instances with different configuration should not be equal",
                    strategy1.equals(differentSize));
        } catch (NoSuchMethodException ignored) {
            // No size‑based constructor – nothing more to test here.
        } catch (Exception e) {
            // Any other reflection problem should cause the test to fail.
            fail("Unexpected exception while testing unequal configurations: " + e);
        }
    }
}
