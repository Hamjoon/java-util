package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_equals_13_SUTest {

    @Test
    public void testEquals() {
        // Use the constructor that requires maxSize and concurrencyLevel.
        // The same arguments are supplied to both instances so they should be equal.
        ThreadedLRUCacheStrategy<Object, Object> cacheStrategy1 = new ThreadedLRUCacheStrategy<>(10, 2);
        ThreadedLRUCacheStrategy<Object, Object> cacheStrategy2 = new ThreadedLRUCacheStrategy<>(10, 2);

        // Reflexive
        assertTrue("Object should be equal to itself", cacheStrategy1.equals(cacheStrategy1));

        // Symmetric and consistent for two default‑parameter instances
        assertTrue("Two instances with identical constructor arguments should be equal", cacheStrategy1.equals(cacheStrategy2));
        assertTrue("Equality should be symmetric", cacheStrategy2.equals(cacheStrategy1));

        // Null comparison
        assertFalse("Object should not be equal to null", cacheStrategy1.equals(null));

        // Different type comparison
        assertFalse("Object should not be equal to an instance of a different class", cacheStrategy1.equals("some string"));
    }
}
