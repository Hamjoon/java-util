package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code isEmpty()} method of {@link LockingLRUCacheStrategy}.
 * The method simply delegates to {@code size()} and returns {@code true}
 * when the size is zero.  By spying on a real instance we can stub the
 * {@code size()} method to verify both the {@code true} and {@code false}
 * outcomes without needing to manipulate the internal cache state.
 */
public class LockingLRUCacheStrategy_isEmpty_8_SBTest {

    @Test
    public void testIsEmpty() {
        // Create a real strategy instance with a modest capacity.
        // The generic types are irrelevant for this test, so we use Object.
        LockingLRUCacheStrategy<Object, Object> realStrategy = new LockingLRUCacheStrategy<>(10);

        // Spy on the real instance so we can stub the size() method.
        LockingLRUCacheStrategy<Object, Object> spyStrategy = Mockito.spy(realStrategy);

        // Stub size() to return 0 and verify isEmpty() reports true.
        Mockito.doReturn(0).when(spyStrategy).size();
        assertTrue("Cache should be reported as empty when size() returns 0", spyStrategy.isEmpty());

        // Stub size() to return a positive number and verify isEmpty() reports false.
        Mockito.doReturn(5).when(spyStrategy).size();
        assertFalse("Cache should be reported as non‑empty when size() returns a positive value", spyStrategy.isEmpty());
    }
}
