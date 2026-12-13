package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LockingLRUCacheStrategy_isEmpty_7_SBTest {

    @Test
    public void testIsEmpty() {
        // Case 1: size() returns 0 → isEmpty() should be true
        LockingLRUCacheStrategy emptyCache = Mockito.mock(LockingLRUCacheStrategy.class,
                                                          Mockito.CALLS_REAL_METHODS);
        Mockito.when(emptyCache.size()).thenReturn(0);
        assertTrue("Cache should be reported as empty when size() == 0", emptyCache.isEmpty());

        // Case 2: size() returns a positive number → isEmpty() should be false
        LockingLRUCacheStrategy nonEmptyCache = Mockito.mock(LockingLRUCacheStrategy.class,
                                                             Mockito.CALLS_REAL_METHODS);
        Mockito.when(nonEmptyCache.size()).thenReturn(5);
        assertFalse("Cache should be reported as non‑empty when size() > 0", nonEmptyCache.isEmpty());
    }
}
