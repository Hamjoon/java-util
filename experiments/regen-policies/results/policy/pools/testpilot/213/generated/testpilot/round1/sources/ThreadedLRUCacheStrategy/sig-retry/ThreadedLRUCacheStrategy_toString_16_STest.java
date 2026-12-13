package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link ThreadedLRUCacheStrategy#toString()}.
 */
public class ThreadedLRUCacheStrategy_toString_16_STest {

    @Test
    public void testToString() {
        // ThreadedLRUCacheStrategy does not have a no‑arg constructor.
        // Use the constructor that accepts a maximum cache size (the exact value is not
        // important for the toString test – any positive integer is acceptable).
        ThreadedLRUCacheStrategy<Object, Object> cache = new ThreadedLRUCacheStrategy<>(128);

        // Invoke the method under test.
        String result = cache.toString();

        // Basic sanity checks – the result must not be null or empty.
        assertNotNull("toString() should not return null", result);
        assertFalse("toString() should not return an empty string", result.isEmpty());

        // The string representation should contain the simple class name.
        assertThat("toString() should contain the class name",
                result, Matchers.containsString(ThreadedLRUCacheStrategy.class.getSimpleName()));
    }
}
