package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_toString_16_SBUTest {

    @Test
    public void testToString() {
        // Create an instance of the strategy using the no‑arg constructor.
        // The generic types are irrelevant for the toString test.
        ThreadedLRUCacheStrategy<Object, Object> strategy = new ThreadedLRUCacheStrategy<>();

        // The implementation of toString delegates to MapUtilities.mapToString(this).
        // Compute the expected value directly via MapUtilities and compare.
        String expected = MapUtilities.mapToString(strategy);
        String actual   = strategy.toString();

        assertEquals("ThreadedLRUCacheStrategy.toString() should delegate to MapUtilities.mapToString(this)",
                     expected, actual);
    }
}
