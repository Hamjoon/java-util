package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_equals_13_SUTest {

    @Test
    public void testEquals() {
        // Create two default instances
        ThreadedLRUCacheStrategy cacheStrategy1 = new ThreadedLRUCacheStrategy();
        ThreadedLRUCacheStrategy cacheStrategy2 = new ThreadedLRUCacheStrategy();

        // Reflexive
        assertTrue("Object should be equal to itself", cacheStrategy1.equals(cacheStrategy1));

        // Symmetric and consistent for two default instances
        assertTrue("Two default instances should be equal", cacheStrategy1.equals(cacheStrategy2));
        assertTrue("Equality should be symmetric", cacheStrategy2.equals(cacheStrategy1));

        // Null comparison
        assertFalse("Object should not be equal to null", cacheStrategy1.equals(null));

        // Different type comparison
        assertFalse("Object should not be equal to an instance of a different class", cacheStrategy1.equals("some string"));
    }
}
