package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

@ExtendWith(MockitoExtension.class)
class LockingLRUCacheStrategy_entrySet_Test {

    private static final int CAPACITY = 5;

    private LockingLRUCacheStrategy<String, Integer> cache;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for each test to guarantee isolation.
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the cache (not strictly required because a new instance
        // is created for each test, but it demonstrates good cleanup practice).
        cache.clear();
    }

    /* --------------------------------------------------------------
     *  Helper method to obtain the private ReentrantLock via reflection.
     * -------------------------------------------------------------- */
    private static ReentrantLock getLockViaReflection(LockingLRUCacheStrategy<?, ?> cache) throws Exception {
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        return (ReentrantLock) lockField.get(cache);
    }

    @Test
    void entrySet_ShouldBeEmpty_WhenCacheIsEmpty() {
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
        assertNotNull(entrySet, "entrySet() must never return null");
        assertTrue(entrySet.isEmpty(), "Entry set should be empty for a newly created cache");
    }

    @Test
    void entrySet_ShouldContainAllEntries_AfterMultiplePuts() {
        // Populate the cache with a known set of entries.
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
        assertEquals(3, entrySet.size(), "Entry set size must match number of inserted entries");
        // Verify that each expected key/value pair is present.
        assertTrue(entrySet.contains(Map.entry("one", 1)));
        assertTrue(entrySet.contains(Map.entry("two", 2)));
        assertTrue(entrySet.contains(Map.entry("three", 3)));
        // Verify iteration order reflects LRU order (oldest first, newest last).
        // After the puts above, the order should be: one, two, three.
        String[] expectedOrder = { "one", "two", "three" };
        int idx = 0;
        for (Map.Entry<String, Integer> e : entrySet) {
            assertEquals(expectedOrder[idx], e.getKey(), "Entry set iteration order should follow internal LRU ordering");
            idx++;
        }
    }

    @Test
    void entrySet_ShouldReturnSnapshot_AndNotReflectSubsequentModifications() {
        cache.put("alpha", 10);
        cache.put("beta", 20);
        Set<Map.Entry<String, Integer>> snapshot = cache.entrySet();
        // Mutate the cache after taking the snapshot.
        cache.put("gamma", 30);
        cache.remove("alpha");
        // The snapshot must remain unchanged.
        assertEquals(2, snapshot.size(), "Snapshot size must remain as it was when captured");
        assertTrue(snapshot.contains(Map.entry("alpha", 10)));
        assertTrue(snapshot.contains(Map.entry("beta", 20)));
        assertFalse(snapshot.contains(Map.entry("gamma", 30)));
        // Also verify that attempts to modify the snapshot do not affect the cache.
        // The set returned by entrySet() is backed by a newly created LinkedHashMap,
        // so it supports removal. Removing from the snapshot should not impact the cache.
        snapshot.removeIf(entry -> entry.getKey().equals("beta"));
        assertEquals(1, snapshot.size(), "Snapshot should reflect its own removal");
        assertEquals(2, cache.size(), "Cache size must be unchanged after modifying the snapshot");
        assertTrue(cache.containsKey("beta"), "Cache must still contain 'beta' after snapshot modification");
    }

    @Test
    void entrySet_ShouldHandleNullKeyAndValue() {
        cache.put(null, null);
        cache.put("key", null);
        cache.put(null, 42);
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
        assertEquals(3, entrySet.size(), "All three entries (including nulls) should be present");
        // Verify each combination is present.
        assertTrue(entrySet.contains(Map.entry(null, null)));
        assertTrue(entrySet.contains(Map.entry("key", null)));
        assertTrue(entrySet.contains(Map.entry(null, 42)));
    }

    /**
     * Verify that after a normal call to {@code entrySet()} the internal lock is released.
     */
    @Test
    void entrySet_ShouldReleaseLock_OnNormalExecution() throws Exception {
        ReentrantLock lock = getLockViaReflection(cache);
        assertFalse(lock.isLocked(), "Lock should be free before call");
        // normal execution
        cache.entrySet();
        assertFalse(lock.isLocked(), "Lock must be released after entrySet() returns");
    }

    /**
     * Force a NullPointerException inside the iteration loop and ensure the lock is still released.
     */
    @Test
    void entrySet_ShouldReleaseLock_OnException() throws Exception {
        // Populate with a single node so the loop will be entered.
        cache.put("a", 1);
        // Corrupt the first real node's key to cause NPE when accessed.
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object head = headField.get(cache);
        Field nextField = head.getClass().getDeclaredField("next");
        nextField.setAccessible(true);
        Object firstNode = nextField.get(head);
        // Set the key field of the node to null (it is already allowed) but we will
        // replace the whole node with a mock that throws NPE on getKey().
        // Simpler: set the 'next' of the node to null so the loop will try to read node.key on a null node.
        // Instead we set the node itself to null.
        // head.next == null -> node becomes null -> NPE on node.key
        nextField.set(head, null);
        ReentrantLock lock = getLockViaReflection(cache);
        assertFalse(lock.isLocked(), "Lock should be free before call");
        assertThrows(NullPointerException.class, () -> cache.entrySet(), "Corrupted internal structure must cause NPE");
        assertFalse(lock.isLocked(), "Lock must be released even when entrySet() throws");
    }

    /**
     * Verify eviction behaviour: when capacity is exceeded only most‑recent entries remain.
     */
    @Test
    void entrySet_ShouldReflectEviction_WhenCapacityExceeded() {
        // Create a cache with tiny capacity.
        LockingLRUCacheStrategy<String, Integer> tinyCache = new LockingLRUCacheStrategy<>(2);
        tinyCache.put("first", 1);
        tinyCache.put("second", 2);
        // should evict "first"
        tinyCache.put("third", 3);
        Set<Map.Entry<String, Integer>> entrySet = tinyCache.entrySet();
        assertEquals(2, entrySet.size(), "Only two entries should remain after eviction");
        assertFalse(entrySet.contains(Map.entry("first", 1)), "'first' must have been evicted");
        assertTrue(entrySet.contains(Map.entry("second", 2)));
        assertTrue(entrySet.contains(Map.entry("third", 3)));
        // Order must be LRU: second (older) then third (newer)
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        assertEquals("second", it.next().getKey());
        assertEquals("third", it.next().getKey());
    }

    /**
     * Ensure {@code putAll()} inserts all entries and they appear in {@code entrySet()}.
     */
    @Test
    void entrySet_ShouldContainAllEntries_AfterPutAll() {
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("k1", 10);
        source.put("k2", 20);
        source.put("k3", 30);
        cache.putAll(source);
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
        assertEquals(3, entrySet.size());
        assertTrue(entrySet.containsAll(source.entrySet()));
    }

    /**
     * Verify that a removed key disappears from the entry set.
     */
    @Test
    void entrySet_ShouldNotContainRemovedKey() {
        cache.put("p", 100);
        cache.put("q", 200);
        cache.remove("p");
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
        assertEquals(1, entrySet.size());
        assertFalse(entrySet.contains(Map.entry("p", 100)));
        assertTrue(entrySet.contains(Map.entry("q", 200)));
    }

    /**
     * After {@code clear()}, the entry set must be empty.
     */
    @Test
    void entrySet_ShouldBeEmpty_AfterClear() {
        cache.put("x", 1);
        cache.put("y", 2);
        cache.clear();
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
        assertTrue(entrySet.isEmpty(), "clear() must remove all entries");
    }

    /**
     * Concurrent access: many threads calling {@code entrySet()} while another thread puts entries.
     * No exception should escape and the lock must be free after completion.
     */
    @Test
    void entrySet_ShouldBeThreadSafe_UnderConcurrentAccess() throws Exception {
        final int threadCount = 2;
        final int iterations = 200;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        // Thread A: repeatedly call entrySet()
        Runnable entrySetTask = () -> {
            try {
                startLatch.await();
                for (int i = 0; i < iterations; i++) {
                    Set<Map.Entry<String, Integer>> set = cache.entrySet();
                    // Just iterate to ensure no ConcurrentModificationException
                    for (Map.Entry<String, Integer> e : set) {
                        // no‑op
                    }
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            } finally {
                doneLatch.countDown();
            }
        };
        // Thread B: repeatedly put new entries
        Runnable putTask = () -> {
            try {
                startLatch.await();
                for (int i = 0; i < iterations; i++) {
                    cache.put("t" + i, i);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            } finally {
                doneLatch.countDown();
            }
        };
        exec.submit(entrySetTask);
        exec.submit(putTask);
        // start both threads
        startLatch.countDown();
        // wait for completion
        doneLatch.await();
        exec.shutdownNow();
        // Verify no lock is held
        ReentrantLock lock = getLockViaReflection(cache);
        assertFalse(lock.isLocked(), "Lock must be free after concurrent operations");
        // Verify that all distinct keys are present (capacity may have evicted older ones)
        // At least the last 'CAPACITY' keys must be present.
        for (int i = iterations - CAPACITY; i < iterations; i++) {
            assertTrue(cache.containsKey("t" + i), "Cache should contain recently inserted key t" + i);
        }
    }

    /**
     * Set the private {@code head} field to {@code null} and verify that
     * {@code entrySet()} throws NPE and releases the lock.
     */
    @Test
    void entrySet_ShouldThrowAndUnlock_WhenHeadIsNull() throws Exception {
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        // corrupt internal state
        headField.set(cache, null);
        ReentrantLock lock = getLockViaReflection(cache);
        assertFalse(lock.isLocked());
        assertThrows(NullPointerException.class, () -> cache.entrySet(), "Null head should cause NPE");
        assertFalse(lock.isLocked(), "Lock must be released after exception");
    }

    /**
     * Set the private {@code tail} field to {@code null} after populating the cache.
     * The loop will eventually hit a null reference and throw NPE.
     */
    @Test
    void entrySet_ShouldThrowAndUnlock_WhenTailIsNull() throws Exception {
        cache.put("a", 1);
        cache.put("b", 2);
        Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
        tailField.setAccessible(true);
        // corrupt tail
        tailField.set(cache, null);
        ReentrantLock lock = getLockViaReflection(cache);
        assertFalse(lock.isLocked());
        assertThrows(NullPointerException.class, () -> cache.entrySet(), "Null tail should cause NPE");
        assertFalse(lock.isLocked(), "Lock must be released after exception");
    }

    /**
     * Set {@code head.next} to {@code null} (break the list) and verify NPE + unlock.
     */
    @Test
    void entrySet_ShouldThrowAndUnlock_WhenHeadNextIsNull() throws Exception {
        cache.put("x", 1);
        cache.put("y", 2);
        // Obtain head sentinel.
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object head = headField.get(cache);
        // Set head.next = null
        Field nextField = head.getClass().getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(head, null);
        ReentrantLock lock = getLockViaReflection(cache);
        assertFalse(lock.isLocked());
        assertThrows(NullPointerException.class, () -> cache.entrySet(), "Null head.next should cause NPE");
        assertFalse(lock.isLocked(), "Lock must be released after exception");
    }
}
