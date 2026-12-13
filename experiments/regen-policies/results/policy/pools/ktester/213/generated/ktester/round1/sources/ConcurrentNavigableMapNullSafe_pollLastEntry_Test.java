package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.Map.Entry;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_pollLastEntry_Test {

    /**
     * Instance under test
     */
    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test case
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no stray state leaks between tests
        map = null;
    }

    @Test
    void pollLastEntryReturnsHighestKeyWhenNoNullKey() {
        // given
        map.put("a", 1);
        map.put("c", 3);
        // natural ordering: a < b < c
        map.put("b", 2);
        // when
        Entry<String, Integer> last = map.pollLastEntry();
        // then
        assertNotNull(last, "pollLastEntry should return the last entry");
        assertEquals("c", last.getKey(), "The highest key should be returned");
        assertEquals(3, last.getValue());
        // the entry must have been removed from the map
        assertNull(map.get("c"));
        assertEquals(2, map.size());
    }

    @Test
    void pollLastEntryReturnsNullKeyWhenPresent() {
        // given
        map.put("a", 1);
        // null is considered *last* in the ascending view
        map.put(null, 99);
        map.put("b", 2);
        // when
        Entry<String, Integer> last = map.pollLastEntry();
        // then
        assertNotNull(last, "pollLastEntry should return an entry");
        assertNull(last.getKey(), "When a null key exists it is the last entry");
        assertEquals(99, last.getValue());
        // null key must be removed
        assertNull(map.get(null));
        // remaining entries are the non‑null ones
        assertEquals(2, map.size());
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsKey("b"));
    }

    @Test
    void pollLastEntryOnEmptyMapReturnsNull() {
        // given an empty map
        // when
        Entry<String, Integer> last = map.pollLastEntry();
        // then
        assertNull(last, "pollLastEntry on an empty map should return null");
    }

    @Test
    void pollLastEntryRemovesOnlyEntry() {
        // given a map with a single entry (non‑null key)
        map.put("only", 42);
        // when
        Entry<String, Integer> entry = map.pollLastEntry();
        // then
        assertNotNull(entry);
        assertEquals("only", entry.getKey());
        assertEquals(42, entry.getValue());
        // map must now be empty
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    void pollLastEntryRemovesOnlyNullKeyEntry() {
        // given a map with a single null‑key entry
        map.put(null, 7);
        // when
        Entry<String, Integer> entry = map.pollLastEntry();
        // then
        assertNotNull(entry);
        assertNull(entry.getKey());
        assertEquals(7, entry.getValue());
        // map must now be empty
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    void pollLastEntryReturnsEntryWithNullValue() {
        // given a map containing a single entry whose value is null
        map.put("x", null);
        // when
        Entry<String, Integer> entry = map.pollLastEntry();
        // then
        assertNotNull(entry, "Entry should not be null");
        assertEquals("x", entry.getKey(), "Key must be preserved");
        assertNull(entry.getValue(), "Value should be null as stored");
        assertTrue(map.isEmpty(), "Map should be empty after polling the only entry");
    }

    @Test
    void pollLastEntryConcurrentModificationSafety() throws Exception {
        // given initial entries a→1, z→99
        map.put("a", 1);
        map.put("z", 99);
        // a separate thread will add m→50 concurrently
        ExecutorService executor = Executors.newSingleThreadExecutor();
        CountDownLatch startLatch = new CountDownLatch(1);
        Future<?> adder = executor.submit(() -> {
            try {
                // wait until poll is about to start
                startLatch.await();
                map.put("m", 50);
            } catch (InterruptedException ignored) {
            }
        });
        // when
        // allow the adder thread to run
        startLatch.countDown();
        Entry<String, Integer> last = map.pollLastEntry();
        // then
        assertNotNull(last);
        assertEquals("z", last.getKey());
        assertEquals(99, last.getValue());
        // z must be gone, but m may be present (added concurrently)
        assertNull(map.get("z"));
        // a and possibly m
        assertEquals(2, map.size());
        assertTrue(map.containsKey("a"));
        // m may or may not be present depending on timing, but map must stay consistent
        executor.shutdownNow();
    }

    @Test
    void pollLastEntryRespectsCustomReverseComparator() throws Exception {
        // Build a map with a reverse order comparator via reflection
        ConcurrentNavigableMapNullSafe<String, Integer> reverseMap = new ConcurrentNavigableMapNullSafe<>();
        // replace the protected internalMap with a ConcurrentSkipListMap using reverse order
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        // String implements Comparable, so reverseOrder() works fine
        ConcurrentSkipListMap<String, Integer> reverseInternal = new ConcurrentSkipListMap<>(Comparator.reverseOrder());
        internalMapField.set(reverseMap, reverseInternal);
        // insert entries a→1, b→2, c→3 (natural order)
        reverseMap.put("a", 1);
        reverseMap.put("b", 2);
        reverseMap.put("c", 3);
        // when
        Entry<String, Integer> last = reverseMap.pollLastEntry();
        // then
        // In reverse order the "last" entry is the smallest key i.e., "a"
        assertNotNull(last);
        assertEquals("a", last.getKey());
        assertEquals(1, last.getValue());
    }

    @Test
    void pollLastEntryAfterRemovalMapState() {
        // given two entries a→1, b→2
        map.put("a", 1);
        map.put("b", 2);
        // when
        Entry<String, Integer> removed = map.pollLastEntry();
        // then
        assertNotNull(removed);
        assertEquals("b", removed.getKey());
        assertEquals(2, removed.getValue());
        // map state verification
        assertEquals(1, map.size());
        assertEquals("a", map.firstKey(), "After removal the first (and only) key should be 'a'");
        assertTrue(map.containsKey("a"));
        assertFalse(map.containsKey("b"));
    }

    @Test
    void pollLastEntrySequentialConcurrentPolls() throws Exception {
        // given a map with three entries
        map.put("a", 1);
        map.put("m", 50);
        map.put("z", 99);
        // two threads will each call pollLastEntry()
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<Entry<String, Integer>>> futures = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            futures.add(executor.submit(() -> {
                // synchronize start
                startLatch.await();
                return map.pollLastEntry();
            }));
        }
        // trigger both threads
        startLatch.countDown();
        // collect results
        Entry<String, Integer> first = futures.get(0).get();
        Entry<String, Integer> second = futures.get(1).get();
        // both entries must be non‑null and distinct
        assertNotNull(first);
        assertNotNull(second);
        assertNotEquals(first.getKey(), second.getKey(), "Both polls should return different keys");
        // after two polls the map should contain exactly one entry (the remaining one)
        assertEquals(1, map.size());
        // the remaining key must be the smallest of the original three
        assertTrue(map.containsKey("a") || map.containsKey("m"));
        executor.shutdownNow();
    }

    @Test
    void pollLastEntryLargeMapBoundary() {
        // using Integer keys to avoid string parsing
        ConcurrentNavigableMapNullSafe<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe<>();
        // fill 0..1000 inclusive
        for (int i = 0; i <= 1000; i++) {
            intMap.put(i, i);
        }
        // when
        Entry<Integer, Integer> last = intMap.pollLastEntry();
        // then
        assertNotNull(last);
        assertEquals(1000, last.getKey());
        assertEquals(1000, last.getValue());
        assertEquals(1000, intMap.size());
        assertFalse(intMap.containsKey(1000));
    }

    @Test
    void pollLastEntryInternalMapIsNullThrowsNPE() throws Exception {
        // use reflection to set protected internalMap to null
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, null);
        // when / then
        assertThrows(NullPointerException.class, () -> map.pollLastEntry(), "Calling pollLastEntry when internalMap is null should throw NPE");
    }

    @Test
    void pollLastEntryInternalMapWrongTypeThrowsClassCastException() throws Exception {
        // replace internalMap with a plain HashMap (not a ConcurrentSkipListMap)
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, new HashMap<>());
        // when / then
        assertThrows(ClassCastException.class, () -> map.pollLastEntry(), "Calling pollLastEntry when internalMap is not a ConcurrentSkipListMap should throw CCE");
    }
}
