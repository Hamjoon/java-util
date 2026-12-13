package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_size_Test {

    /**
     * Instance used by most tests – created fresh before each test method.
     */
    private ConcurrentSet<Integer> set;

    /**
     * Simple data holder for the JSON‑derived test cases.
     */
    private static class SizeCase {

        final int expected;

        final String description;

        SizeCase(int expected, String description) {
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // A new, empty set for every test ensures isolation.
        set = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC; not strictly required but keeps the pattern symmetrical.
        set = null;
    }

    /**
     * ------------------------------------------------------------------
     */
    static Stream<SizeCase> basicSizeCases() {
        return Stream.of(new SizeCase(0, "When a newly created ConcurrentSet is empty, size() should return 0."), new SizeCase(1, "After adding a single distinct element, size() should return 1."), new SizeCase(3, "After adding three distinct elements, size() should return 3."), new SizeCase(2, "Adding a duplicate element does not increase the set size; after adding two distinct elements and then a duplicate of one, size() should remain 2."), new SizeCase(1, "After removing one element from a set that originally contained two distinct elements, size() should reflect the new count (1)."), new SizeCase(0, "Calling clear() empties the set; subsequent size() should return 0."), new SizeCase(1, "If the set permits null values, adding a null element should be counted; after adding null to an empty set, size() should return 1."));
    }

    /**
     * ------------------------------------------------------------------
     */
    static Stream<SizeCase> addAllDistinctCases() {
        return Stream.of(new SizeCase(5, "Create a ConcurrentSet, then call addAll with a collection containing five distinct elements. size() should return 5."));
    }

    /**
     * ------------------------------------------------------------------
     */
    static Stream<SizeCase> addAllWithDuplicatesCases() {
        return Stream.of(new SizeCase(3, "Create a ConcurrentSet, then call addAll with a collection that contains three distinct elements plus several duplicates of those elements. size() should reflect only the distinct count (3)."));
    }

    /**
     * ------------------------------------------------------------------
     */
    static Stream<SizeCase> removeAllCases() {
        return Stream.of(new SizeCase(2, "Populate the set with four distinct elements, then call removeAll with a collection containing two of those elements. size() should return the remaining count (2)."));
    }

    /**
     * ------------------------------------------------------------------
     */
    static Stream<SizeCase> retainAllCases() {
        return Stream.of(new SizeCase(2, "Populate the set with five distinct elements, then call retainAll with a collection containing only two of those elements. size() should return 2."));
    }

    /**
     * ------------------------------------------------------------------
     */
    static Stream<SizeCase> iteratorRemoveCases() {
        return Stream.of(new SizeCase(2, "Add three distinct elements to the set, obtain an iterator, call next() once and then iterator.remove(). size() should be reduced to 2."));
    }

    /**
     * ------------------------------------------------------------------
     */
    static Stream<SizeCase> nullAddThenRemoveCases() {
        return Stream.of(new SizeCase(0, "Add a null element to an empty set (size becomes 1), then remove null. size() should return to 0."));
    }

    /**
     * ------------------------------------------------------------------
     */
    static Stream<SizeCase> clearThenAddCases() {
        return Stream.of(new SizeCase(1, "Add two elements, call clear(), then add a new distinct element. size() should be 1."));
    }

    /**
     * ------------------------------------------------------------------
     */
    static Stream<SizeCase> largeNumberCases() {
        return Stream.of(new SizeCase(10_000, "Add 10,000 distinct integer elements to the set. size() should return 10,000, confirming scalability."));
    }

    /**
     * ------------------------------------------------------------------
     */
    static Stream<SizeCase> concurrentAddsCases() {
        return Stream.of(new SizeCase(200, "Start 4 threads; each thread adds 50 distinct elements (no overlap between threads). After all threads complete, size() should be 200."));
    }

    @Test
    void sizeEmptySet() {
        assertEquals(0, set.size(), "A newly created set must have size 0");
        assertTrue(set.isEmpty(), "A newly created set must be empty");
    }

    @Test
    void sizeAfterAddAndRemove() {
        assertTrue(set.add(10), "Adding a new element should return true");
        assertEquals(1, set.size(), "Size should be 1 after one addition");
        assertTrue(set.add(20), "Adding another new element should return true");
        assertEquals(2, set.size(), "Size should be 2 after two additions");
        assertFalse(set.add(10), "Adding a duplicate element should return false");
        assertEquals(2, set.size(), "Size must stay unchanged after duplicate add");
        assertTrue(set.remove(10), "Removing an existing element should return true");
        assertEquals(1, set.size(), "Size should decrease after removal");
        assertFalse(set.remove(999), "Removing a non‑existent element should return false");
        assertEquals(1, set.size(), "Size must stay unchanged after failed removal");
    }

    @Test
    void sizeAfterClear() {
        set.addAll(Arrays.asList(1, 2, 3, 4));
        assertEquals(4, set.size(), "Pre‑condition: set should contain 4 elements");
        set.clear();
        assertEquals(0, set.size(), "Size must be 0 after clear");
        assertTrue(set.isEmpty(), "Set must be empty after clear");
    }

    @Test
    void sizeWithCollectionConstructor() {
        List<Integer> source = Arrays.asList(5, 6, 7);
        ConcurrentSet<Integer> fromCollection = new ConcurrentSet<>(source);
        assertEquals(3, fromCollection.size(), "Size must reflect the number of distinct elements supplied via the collection constructor");
        assertTrue(fromCollection.containsAll(source), "All supplied elements must be present");
    }

    @Test
    void sizeWithSetConstructor() {
        Set<String> source = new HashSet<>(Arrays.asList("a", "b", "c"));
        ConcurrentSet<String> fromSet = new ConcurrentSet<>(source);
        assertEquals(3, fromSet.size(), "Size must reflect the number of distinct elements supplied via the set constructor");
        assertTrue(fromSet.containsAll(source), "All supplied elements must be present");
    }

    @Test
    void sizeConcurrentAddAndRemove() throws InterruptedException {
        final int threadCount = 4;
        final int opsPerThread = 5_000;
        // add + remove per thread
        CountDownLatch latch = new CountDownLatch(threadCount * 2);
        for (int i = 0; i < threadCount; i++) {
            new Thread(() -> {
                for (int j = 0; j < opsPerThread; j++) {
                    set.add(j);
                }
                latch.countDown();
            }).start();
            new Thread(() -> {
                for (int j = 0; j < opsPerThread; j++) {
                    set.remove(j);
                }
                latch.countDown();
            }).start();
        }
        // Wait for all worker threads to finish.
        latch.await();
        // The size cannot be negative and cannot exceed the number of distinct keys added.
        int size = set.size();
        assertTrue(size >= 0 && size <= opsPerThread, "After concurrent adds/removes, size should be between 0 and " + opsPerThread + " (actual: " + size + ")");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicSizeCases")
    void sizeBasicScenarios(SizeCase tc) {
        // Re‑initialise a fresh set for each case to guarantee isolation.
        ConcurrentSet<Integer> local = new ConcurrentSet<>();
        String d = tc.description;
        if (d.startsWith("When")) {
            // No action needed; empty set.
        } else if (d.startsWith("After adding a single")) {
            local.add(42);
        } else if (d.startsWith("After adding three distinct")) {
            local.addAll(Arrays.asList(1, 2, 3));
        } else if (d.startsWith("Adding a duplicate")) {
            local.addAll(Arrays.asList(1, 2));
            // duplicate
            local.add(1);
        } else if (d.startsWith("After removing one")) {
            local.addAll(Arrays.asList(10, 20));
            local.remove(10);
        } else if (d.startsWith("Calling clear")) {
            local.addAll(Arrays.asList(5, 6));
            local.clear();
        } else if (d.startsWith("If the set permits null")) {
            local.add(null);
        }
        assertEquals(tc.expected, local.size(), tc.description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("addAllDistinctCases")
    void sizeAddAllDistinct(SizeCase tc) {
        List<Integer> five = Arrays.asList(1, 2, 3, 4, 5);
        set.addAll(five);
        assertEquals(tc.expected, set.size(), tc.description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("addAllWithDuplicatesCases")
    void sizeAddAllWithDuplicates(SizeCase tc) {
        List<Integer> dup = Arrays.asList(1, 2, 3, 1, 2, 3, 3, 2);
        set.addAll(dup);
        assertEquals(tc.expected, set.size(), tc.description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("removeAllCases")
    void sizeRemoveAll(SizeCase tc) {
        set.addAll(Arrays.asList(10, 20, 30, 40));
        set.removeAll(Arrays.asList(10, 30));
        assertEquals(tc.expected, set.size(), tc.description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("retainAllCases")
    void sizeRetainAll(SizeCase tc) {
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));
        set.retainAll(Arrays.asList(2, 5));
        assertEquals(tc.expected, set.size(), tc.description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("iteratorRemoveCases")
    void sizeIteratorRemove(SizeCase tc) {
        set.addAll(Arrays.asList(100, 200, 300));
        Iterator<Integer> it = set.iterator();
        assertTrue(it.hasNext(), "Iterator should have at least one element");
        // advance to first element
        it.next();
        // remove that element via iterator
        it.remove();
        assertEquals(tc.expected, set.size(), tc.description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullAddThenRemoveCases")
    void sizeNullAddThenRemove(SizeCase tc) {
        set.add(null);
        assertEquals(1, set.size(), "Size after adding null must be 1");
        set.remove(null);
        assertEquals(tc.expected, set.size(), tc.description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("clearThenAddCases")
    void sizeClearThenAdd(SizeCase tc) {
        set.addAll(Arrays.asList(1, 2));
        set.clear();
        set.add(99);
        assertEquals(tc.expected, set.size(), tc.description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("largeNumberCases")
    void sizeLargeNumberOfElements(SizeCase tc) {
        for (int i = 0; i < tc.expected; i++) {
            set.add(i);
        }
        assertEquals(tc.expected, set.size(), tc.description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("concurrentAddsCases")
    void sizeConcurrentAdds(SizeCase tc) throws InterruptedException {
        final int threads = 4;
        final int perThread = 50;
        CountDownLatch latch = new CountDownLatch(threads);
        for (int t = 0; t < threads; t++) {
            final int offset = t * perThread;
            new Thread(() -> {
                for (int i = 0; i < perThread; i++) {
                    set.add(offset + i);
                }
                latch.countDown();
            }).start();
        }
        // wait for all adders
        latch.await();
        assertEquals(tc.expected, set.size(), tc.description);
    }
}
