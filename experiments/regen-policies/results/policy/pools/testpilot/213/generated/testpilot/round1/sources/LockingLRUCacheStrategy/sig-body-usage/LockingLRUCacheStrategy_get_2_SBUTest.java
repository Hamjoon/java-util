package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.concurrent.locks.ReentrantLock;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LockingLRUCacheStrategy_get_2_SBUTest {

    @Test
    public void testGet() throws Exception {
        // ---------- Scenario 1: normal lock acquisition ----------
        // capacity 2, insert two entries
        LockingLRUCacheStrategy<String, String> strategy = new LockingLRUCacheStrategy<>(2);
        strategy.put("a", "A");
        strategy.put("b", "B");

        // get 'a' – lock should be acquired and node moved to head
        assertEquals("A", strategy.get("a"));

        // add third entry, causing eviction of the LRU entry
        strategy.put("c", "C");

        // because 'a' was moved to head, 'b' should be evicted
        assertNull("Entry 'b' should have been evicted", strategy.get("b"));
        assertEquals("A", strategy.get("a"));
        assertEquals("C", strategy.get("c"));

        // ---------- Scenario 2: lock.tryLock() returns false ----------
        // new strategy instance with same capacity
        LockingLRUCacheStrategy<String, String> strategyNoLock = new LockingLRUCacheStrategy<>(2);
        strategyNoLock.put("x", "X");
        strategyNoLock.put("y", "Y");

        // replace the private lock with a mock that refuses the lock
        ReentrantLock mockLock = mock(ReentrantLock.class);
        when(mockLock.tryLock()).thenReturn(false);
        // unlock should be a no‑op (it will never be called, but stub it anyway)
        doNothing().when(mockLock).unlock();

        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        lockField.set(strategyNoLock, mockLock);

        // get 'x' – lock not acquired, node should NOT be moved to head
        assertEquals("X", strategyNoLock.get("x"));

        // add third entry, causing eviction based on original order (tail = 'x')
        strategyNoLock.put("z", "Z");

        // because the node was NOT moved, 'x' (the tail) should be evicted
        assertNull("Entry 'x' should have been evicted when lock was not acquired", strategyNoLock.get("x"));
        assertEquals("Y", strategyNoLock.get("y"));
        assertEquals("Z", strategyNoLock.get("z"));
    }
}
