package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code put(K,V)} method of {@link ThreadedLRUCacheStrategy}.
 * <p>
 * The test verifies three behaviours:
 * <ul>
 *   <li>Inserting a new key returns {@code null} and stores the value.</li>
 *   <li>Inserting a key that already exists returns the previous value and updates the stored value.</li>
 *   <li>When the cache size exceeds the configured capacity an immediate cleanup is scheduled.</li>
 * </ul>
 */
public class ThreadedLRUCacheStrategy_put_2_SBTest {

    @Test
    public void testPut() {
        // Create a spy so we can verify that the protected cleanup method is invoked.
        ThreadedLRUCacheStrategy<String, Integer> cache = Mockito.spy(new ThreadedLRUCacheStrategy<>(2));

        // 1. Insert a new entry – should return null and the entry must be retrievable.
        assertNull("First insertion of a new key must return null", cache.put("a", 1));
        assertEquals("Value for key 'a' must be 1 after first put", Integer.valueOf(1), cache.get("a"));

        // 2. Insert the same key again – should return the previous value and update the stored value.
        Integer oldValue = cache.put("a", 2);
        assertEquals("Old value for key 'a' must be 1", Integer.valueOf(1), oldValue);
        assertEquals("Value for key 'a' must be updated to 2", Integer.valueOf(2), cache.get("a"));

        // 3. Fill the cache to its capacity.
        assertNull("Inserting a second distinct key must return null", cache.put("b", 3));
        assertEquals(Integer.valueOf(3), cache.get("b"));
        assertEquals("Cache size should be equal to capacity (2)", 2, cache.size());

        // 4. Insert a third key – this exceeds the capacity and should trigger immediate cleanup.
        assertNull("Inserting a third key (exceeding capacity) must return null", cache.put("c", 4));
        // Verify that the protected method scheduleImmediateCleanup() was called exactly once.
        Mockito.verify(cache, Mockito.times(1)).scheduleImmediateCleanup();
    }
}
