package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_toString_16_SBUTest {

    @Test
    public void testToString() {
        // Explicitly specify the generic type arguments when invoking the constructor.
        // This avoids the type‑inference problem that caused the original compilation error.
        ThreadedLRUCacheStrategy<Object, Object> strategy = new ThreadedLRUCacheStrategy<Object, Object>();

        // The implementation of toString delegates to MapUtilities.mapToString(this).
        // Compute the expected value directly via MapUtilities and compare.
        String expected = MapUtilities.mapToString(strategy);
        String actual   = strategy.toString();

        assertEquals(
                "ThreadedLRUCacheStrategy.toString() should delegate to MapUtilities.mapToString(this)",
                expected,
                actual
        );
    }
}
