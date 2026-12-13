package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code put(K,V)} method of {@link ThreadedLRUCacheStrategy}.
 */
public class ThreadedLRUCacheStrategy_put_3_SBTest {

    /**
     * A thin subclass that records whether {@code scheduleImmediateCleanup()}
     * has been invoked.  The implementation of the cache itself is unchanged.
     */
    private static class TestableThreadedLRUCacheStrategy<K, V> extends ThreadedLRUCacheStrategy<K, V> {
        private boolean cleanupCalled = false;

        public TestableThreadedLRUCacheStrategy() {
            super();               // use the default constructor of the real class
        }

        @Override
        protected void scheduleImmediateCleanup() {
            cleanupCalled = true;  // just remember that we were asked to clean up
        }

        public boolean isCleanupCalled() {
            return cleanupCalled;
        }
    }

    @Test
    public void testPut() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a cache with a tiny capacity (2) so we can trigger
        // cleanup after a few puts.
        // --------------------------------------------------------------------
        TestableThreadedLRUCacheStrategy<String, String> cache = new TestableThreadedLRUCacheStrategy<>();

        // The real class stores its capacity in a private field called "capacity".
        // We set it via reflection because the public API does not expose a setter.
        Field capacityField = ThreadedLRUCacheStrategy.class.getDeclaredField("capacity");
        capacityField.setAccessible(true);
        capacityField.setInt(cache, 2);

        // --------------------------------------------------------------------
        // Act & Assert – first insertion returns null (no previous value)
        // --------------------------------------------------------------------
        assertNull("First put of a new key should return null", cache.put("key1", "value1"));

        // --------------------------------------------------------------------
        // Act & Assert – inserting the same key again returns the old value
        // --------------------------------------------------------------------
        String old = cache.put("key1", "value1b");
        assertEquals("Putting an existing key should return the previous value", "value1", old);

        // No cleanup should have been scheduled yet (size == capacity)
        assertFalse("Cleanup must not be scheduled before capacity is exceeded", cache.isCleanupCalled());

        // --------------------------------------------------------------------
        // Fill the cache to its capacity with a second distinct key
        // --------------------------------------------------------------------
        assertNull("Second distinct key should also return null", cache.put("key2", "value2"));

        // --------------------------------------------------------------------
        // Adding a third distinct key exceeds the capacity → cleanup scheduled
        // --------------------------------------------------------------------
        assertNull("Third distinct key (exceeding capacity) should return null", cache.put("key3", "value3"));
        assertTrue("Cleanup must be scheduled once capacity is exceeded", cache.isCleanupCalled());
    }
}
