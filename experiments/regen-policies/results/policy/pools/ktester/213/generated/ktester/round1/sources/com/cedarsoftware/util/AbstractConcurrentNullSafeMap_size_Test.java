package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.BiFunction;
import java.util.function.Function;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_size_Test {

    /**
     * Real map instance used for integration‑style assertions.
     */
    private TestMap<String, Integer> realMap;

    /**
     * Mocked backing map used for interaction verification.
     */
    @Mock
    private ConcurrentMap<Object, Object> mockInternalMap;

    /**
     * Instance that wraps the mocked internal map.
     */
    private TestMap<String, Integer> mockWrappedMap;

    /**
     * A minimal concrete subclass used for exercising the abstract class.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }
    }

    /**
     * Subclass that deliberately leaves {@code internalMap} null (for NPE test).
     */
    private static class NullInternalMapTestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        NullInternalMapTestMap() {
            // internalMap will be null
            super(null);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a real map backed by a ConcurrentHashMap.
        ConcurrentMap<Object, Object> backing = new ConcurrentHashMap<>();
        realMap = new TestMap<>(backing);
        // Initialise the wrapper that uses the Mockito mock.
        mockWrappedMap = new TestMap<>(mockInternalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the real map to avoid cross‑test contamination.
        if (realMap != null) {
            realMap.clear();
        }
    }

    @Test
    void sizeReturnsZeroWhenMapIsEmpty() {
        int size = realMap.size();
        assertEquals(0, size, "Size of an empty map should be 0");
    }

    @Test
    void sizeReflectsNumberOfEntriesAdded() {
        realMap.put("one", 1);
        realMap.put("two", 2);
        realMap.put("three", 3);
        int size = realMap.size();
        assertEquals(3, size, "Size should match the number of inserted entries");
    }

    @Test
    void sizeDelegatesToInternalMap() {
        when(mockInternalMap.size()).thenReturn(42);
        int size = mockWrappedMap.size();
        assertEquals(42, size, "Size should be delegated to the internal map");
        verify(mockInternalMap, times(1)).size();
    }

    @Test
    void sizeUpdatesAfterRemoval() {
        realMap.put("a", 10);
        realMap.put("b", 20);
        assertEquals(2, realMap.size(), "Pre‑condition: map should contain two entries");
        realMap.remove("a");
        assertEquals(1, realMap.size(), "Size should decrement after removal");
    }

    @Test
    void sizeReturnsZeroAfterClear() {
        realMap.put("x", 1);
        realMap.put("y", 2);
        assertEquals(2, realMap.size(), "Pre‑condition: map should contain two entries");
        realMap.clear();
        assertEquals(0, realMap.size(), "Size must be 0 after clear()");
    }

    @Test
    void sizeCountsNullKey() {
        realMap.put(null, 99);
        assertEquals(1, realMap.size(), "A null key should be counted as a regular entry");
    }

    @Test
    void sizeCountsNullValueAndAdditionalEntry() {
        realMap.put("k1", null);
        realMap.put("k2", 2);
        assertEquals(2, realMap.size(), "Entries with null values are still counted");
    }

    @Test
    void sizeZeroAfterRemovingNullKey() {
        realMap.put(null, 1);
        assertEquals(1, realMap.size(), "Pre‑condition: map contains the null‑key entry");
        realMap.remove(null);
        assertEquals(0, realMap.size(), "Map should be empty after removing the null key");
    }

    @Test
    void sizeUnchangedAfterReplacingExistingKey() {
        realMap.put("a", 1);
        realMap.put("b", 2);
        assertEquals(2, realMap.size(), "Pre‑condition: two distinct entries");
        realMap.put("a", 10);
        assertEquals(2, realMap.size(), "Size must remain unchanged after replacing a value");
    }

    @Test
    void sizeUnchangedAfterPutIfAbsentWithExistingKey() {
        realMap.put("a", 1);
        assertEquals(1, realMap.size(), "Pre‑condition: one entry");
        realMap.putIfAbsent("a", 2);
        assertEquals(1, realMap.size(), "Size stays 1 because key already existed");
    }

    @Test
    void sizeZeroAfterComputeThatRemovesEntry() {
        realMap.put("a", 1);
        assertEquals(1, realMap.size(), "Pre‑condition: one entry");
        // returning null removes mapping
        realMap.compute("a", (k, v) -> null);
        assertEquals(0, realMap.size(), "Size should become 0 after compute removes the entry");
    }

    @Test
    void sizeOneAfterComputeAddsNullKeyEntry() {
        // map is initially empty; compute creates an entry for a null key
        realMap.compute(null, (k, v) -> 42);
        assertEquals(1, realMap.size(), "Compute with null key that returns non‑null creates an entry");
    }

    @Test
    void sizeRemainsOneAfterMergeUpdatesExistingEntry() {
        realMap.put("k", 1);
        assertEquals(1, realMap.size(), "Pre‑condition: one entry");
        // merge adds the two integers
        realMap.merge("k", 2, (oldV, newV) -> oldV + newV);
        assertEquals(1, realMap.size(), "Size stays 1 after merge updates existing entry");
        assertEquals(3, realMap.get("k"));
    }

    @Test
    void sizeIncreasesWhenMergeAddsNewEntry() {
        realMap.put("k1", 1);
        assertEquals(1, realMap.size(), "Pre‑condition: one entry");
        realMap.merge("k2", 2, (oldV, newV) -> oldV + newV);
        assertEquals(2, realMap.size(), "Size becomes 2 after merge adds a new key");
        assertEquals(2, realMap.get("k2"));
    }

    @Test
    void sizeAfterPutAllWithOverlappingAndNewKeys() {
        realMap.put("1", 1);
        realMap.put("2", 2);
        Map<String, Integer> other = new HashMap<>();
        // overlapping key, will be overwritten
        other.put("2", 20);
        other.put("3", 3);
        other.put("4", 4);
        realMap.putAll(other);
        assertEquals(4, realMap.size(), "Final size should be 4 (original 2 + 2 new distinct keys)");
    }

    @Test
    void sizeReflectsConcurrentPuts() throws Exception {
        final int THREAD_COUNT = 10;
        final int ENTRIES_PER_THREAD = 100;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(THREAD_COUNT);
        for (int t = 0; t < THREAD_COUNT; t++) {
            final int threadId = t;
            executor.submit(() -> {
                try {
                    startLatch.await();
                    for (int i = 0; i < ENTRIES_PER_THREAD; i++) {
                        String key = "t" + threadId + "_k" + i;
                        realMap.put(key, i);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        startLatch.countDown();
        doneLatch.await();
        executor.shutdownNow();
        assertEquals(THREAD_COUNT * ENTRIES_PER_THREAD, realMap.size(), "Size must reflect all concurrent insertions");
    }

    @Test
    void sizeThrowsNullPointerExceptionWhenInternalMapIsNull() {
        NullInternalMapTestMap<String, Integer> mapWithNullInternal = new NullInternalMapTestMap<>();
        assertThrows(NullPointerException.class, mapWithNullInternal::size, "Calling size() when internalMap is null should throw NPE");
    }
}
