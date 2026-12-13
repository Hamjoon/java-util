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
        // Create an instance using the no‑arg constructor (if available). If the class only
        // provides other constructors, the compiler will surface the issue, prompting a
        // change to the appropriate constructor signature.
        ThreadedLRUCacheStrategy<Object, Object> cache = new ThreadedLRUCacheStrategy<>();

        // Invoke the method under test.
        String result = cache.toString();

        // Basic sanity checks – the result must not be null or empty.
        assertNotNull("toString() should not return null", result);
        assertFalse("toString() should not return an empty string", result.isEmpty());

        // The string representation should contain the simple class name, which is a
        // reasonable contract for most toString implementations.
        assertThat("toString() should contain the class name",
                result, Matchers.containsString(ThreadedLRUCacheStrategy.class.getSimpleName()));
    }
}
