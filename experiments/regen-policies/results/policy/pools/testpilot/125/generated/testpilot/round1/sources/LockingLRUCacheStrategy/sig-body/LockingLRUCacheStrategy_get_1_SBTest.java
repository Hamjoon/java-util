package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Tests the {@code get(Object)} method of {@link LockingLRUCacheStrategy}.
 * The test covers:
 * <ul>
 *   <li>Returning the stored value when the key exists.</li>
 *   <li>Moving the accessed node to the head of the LRU list when the lock is acquired.</li>
 *   <li>Returning {@code null} when the key is not present.</li>
 * </ul>
 */
public class LockingLRUCacheStrategy_get_1_SBTest {

    @Test
    public void testGet() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a cache strategy instance (capacity 2 is arbitrary.
        // -----------------------------------------------------------------
        LockingLRUCacheStrategy<String, Integer> strategy = new LockingLRUCacheStrategy<>(2);

        // -----------------------------------------------------------------
        // 2. Replace the internal lock with a Mockito mock that pretends to
        //    acquire the lock successfully.
        // -----------------------------------------------------------------
        ReentrantLock mockLock = Mockito.mock(ReentrantLock.class);
        Mockito.when(mockLock.tryLock()).thenReturn(true);
        // unlock() is a void method – do nothing.
        Mockito.doNothing().when(mockLock).unlock();

        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        lockField.set(strategy, mockLock);

        // -----------------------------------------------------------------
        // 3. Insert a node directly into the internal cache map.
        // -----------------------------------------------------------------
        // Obtain the internal cache map.
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<String, Object> internalCache =
                (ConcurrentHashMapNullSafe<String, Object>) cacheField.get(strategy);

        // Create a Node instance via reflection.
        Class<?> nodeClass = Class.forName("com.cedarsoftware.util.cache.LockingLRUCacheStrategy$Node");
        // The Node constructor is (K key, V value). Use raw types for simplicity.
        Object node = nodeClass.getDeclaredConstructor(Object.class, Object.class)
                               .newInstance("key1", Integer.valueOf(42));

        // Put the node into the cache map.
        internalCache.put("key1", node);

        // -----------------------------------------------------------------
        // 4. Call get() for an existing key and verify the result.
        // -----------------------------------------------------------------
        Integer result = strategy.get("key1");
        assertEquals(Integer.valueOf(42), result);

        // Verify that the lock was actually tried and unlocked.
        Mockito.verify(mockLock).tryLock();
        Mockito.verify(mockLock).unlock();

        // -----------------------------------------------------------------
        // 5. Verify that the accessed node became the head of the LRU list.
        // -----------------------------------------------------------------
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object headNode = headField.get(strategy);
        assertSame("The accessed node should be moved to the head of the list", node, headNode);

        // -----------------------------------------------------------------
        // 6. Call get() for a missing key and verify that null is returned.
        // -----------------------------------------------------------------
        assertNull("Missing keys must return null", strategy.get("non‑existent"));
    }
}
