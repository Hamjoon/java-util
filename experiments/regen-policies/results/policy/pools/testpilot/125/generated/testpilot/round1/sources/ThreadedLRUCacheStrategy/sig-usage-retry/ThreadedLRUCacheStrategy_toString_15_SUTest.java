package com.cedarsoftware.util.cache;

import org.junit.Test;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_toString_15_SUTest {

    @Test
    public void testToString() throws Exception {
        // --------------------------------------------------------------------
        // Create an instance of ThreadedLRUCacheStrategy.
        // Prefer the (int maxSize, int concurrency) constructor because it
        // guarantees a deterministic, non‑zero configuration.  If that
        // constructor is not present, fall back to the no‑arg constructor.
        // --------------------------------------------------------------------
        ThreadedLRUCacheStrategy<?, ?> cache;
        try {
            // Most recent versions expose a (int, int) public constructor.
            cache = ThreadedLRUCacheStrategy.class
                    .getConstructor(int.class, int.class)
                    .newInstance(16, 4);               // safe, small values
        } catch (NoSuchMethodException nsme) {
            // Older versions may only have a no‑arg constructor.
            cache = new ThreadedLRUCacheStrategy<>();
        }

        // --------------------------------------------------------------------
        // Verify the toString contract:
        //   1. never null
        //   2. not empty / not just whitespace
        //   3. contains the simple class name
        //   4. deterministic (same result on repeated calls)
        // --------------------------------------------------------------------
        String first = cache.toString();
        assertNotNull("toString() returned null", first);
        assertFalse("toString() returned an empty string", first.trim().isEmpty());
        assertTrue("toString() should contain the class simple name",
                first.contains(ThreadedLRUCacheStrategy.class.getSimpleName()));

        String second = cache.toString();
        assertEquals("toString() should be deterministic and return the same value on repeated calls",
                first, second);
    }
}
