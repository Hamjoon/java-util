package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link LockingLRUCacheStrategy#toString()}.
 */
public class LockingLRUCacheStrategy_toString_14_STest {

    @Test
    public void testToString() {
        // Arrange – create a strategy with a known max size.
        // The default constructor creates an empty backing map internally.
        int maxSize = 7;
        LockingLRUCacheStrategy<String, String> strategy = new LockingLRUCacheStrategy<>(maxSize);

        // Act – obtain the string representation
        String result = strategy.toString();

        // Assert – basic sanity checks on the representation
        assertNotNull("toString() should never return null", result);
        // The class name should appear
        assertThat(result, Matchers.containsString(LockingLRUCacheStrategy.class.getSimpleName()));
        // The maxSize we supplied should be part of the output
        assertThat(result, Matchers.containsString(String.valueOf(maxSize)));
        // The underlying map is empty, so its toString() (i.e., "{}") should be present
        assertThat(result, Matchers.containsString("{}"));
    }
}
