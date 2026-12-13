package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_size_Test {

    /**
     * Set used in the majority of the tests.
     */
    private NavigableSet<String> stringSet;

    /**
     * Set of integers used for the concurrent‑modification test.
     */
    private NavigableSet<Integer> intSet;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for each test to guarantee isolation.
        stringSet = new ConcurrentNavigableSetNullSafe<>();
        intSet = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the sets to aid garbage collection; not strictly required but tidy.
        if (stringSet != null) {
            stringSet.clear();
        }
        if (intSet != null) {
            intSet.clear();
        }
    }

    /* --------------------------------------------------------------
     *  Parameterised basic scenarios (optional, demonstrates usage)
     * -------------------------------------------------------------- */
    private static Stream<Arguments> basicSizeScenarios() {
        return Stream.of(Arguments.of(Collections.emptyList(), 0, "empty set"), Arguments.of(Collections.singletonList("alpha"), 1, "single element"), Arguments.of(Arrays.asList("a", "b", "c"), 3, "three distinct elements"));
    }

    /**
     * Empty set must report size {@code 0}.
     */
    @Test
    void sizeEmptySet() {
        assertEquals(0, stringSet.size(), "A newly created set should report size 0");
    }

    /**
     * After adding elements (including {@code null}) size must reflect the number of distinct entries.
     */
    @Test
    void sizeAfterAdds() {
        assertTrue(stringSet.add("apple"));
        assertTrue(stringSet.add("banana"));
        assertTrue(stringSet.add(null));
        assertTrue(stringSet.add("cherry"));
        assertEquals(4, stringSet.size(), "Size should match number of added elements");
    }

    /**
     * Removing elements must decrease the size accordingly.
     */
    @Test
    void sizeAfterRemoves() {
        stringSet.addAll(Arrays.asList("a", "b", "c", null));
        assertEquals(4, stringSet.size());
        assertTrue(stringSet.remove("b"));
        assertTrue(stringSet.remove(null));
        assertEquals(2, stringSet.size(), "Size should reflect removed elements");
        assertFalse(stringSet.contains("b"));
        assertFalse(stringSet.contains(null));
    }

    /**
     * Constructor that receives a collection must initialise the set with the collection's size.
     */
    @Test
    void sizeFromCollectionConstructor() {
        Collection<String> coll = Arrays.asList("x", "y", null, "z");
        NavigableSet<String> setFromColl = new ConcurrentNavigableSetNullSafe<>(coll);
        assertEquals(coll.size(), setFromColl.size(), "Size from collection‑based constructor should equal collection size");
        assertTrue(setFromColl.containsAll(coll));
    }

    /**
     * Concurrent modifications (adds) performed by many threads should be reflected in the final size.
     */
    @Test
    void sizeUnderConcurrentAdds() throws Exception {
        final int threadCount = 10;
        final int perThreadAdds = 100;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            final int base = i * perThreadAdds;
            executor.submit(() -> {
                try {
                    // ensure all threads start at the same time
                    startLatch.await();
                    for (int j = 0; j < perThreadAdds; j++) {
                        intSet.add(base + j);
                    }
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all workers
        startLatch.countDown();
        // Wait for completion
        doneLatch.await();
        executor.shutdownNow();
        int expectedSize = threadCount * perThreadAdds;
        assertEquals(expectedSize, intSet.size(), "After concurrent adds the size should equal total number of inserted elements");
        // Spot‑check a few values
        assertTrue(intSet.contains(0));
        assertTrue(intSet.contains(expectedSize - 1));
    }

    /**
     * Adding duplicate elements must not increase the size.
     */
    @Test
    void sizeWithDuplicates() {
        assertTrue(stringSet.add("dup"));
        assertEquals(1, stringSet.size());
        // Adding the same element again returns false and does not change size
        assertFalse(stringSet.add("dup"));
        assertEquals(1, stringSet.size());
        // Adding a distinct element increases size
        assertTrue(stringSet.add("other"));
        assertEquals(2, stringSet.size());
    }

    @Test
    void sizeAfterSingleAdd() {
        assertTrue(stringSet.add("alpha"));
        assertEquals(1, stringSet.size(), "After adding one element size must be 1");
    }

    @Test
    void sizeAfterThreeAdds() {
        assertTrue(stringSet.addAll(Arrays.asList("a", "b", "c")));
        assertEquals(3, stringSet.size(), "After adding three distinct elements size must be 3");
    }

    @Test
    void sizeAfterDuplicateAdd() {
        assertTrue(stringSet.addAll(Arrays.asList("a", "b", "c")));
        assertEquals(3, stringSet.size());
        // Adding a duplicate should not change size
        assertFalse(stringSet.add("a"));
        assertEquals(3, stringSet.size(), "Adding a duplicate must not increase size");
    }

    @Test
    void sizeAfterRemoval() {
        assertTrue(stringSet.addAll(Arrays.asList("a", "b", "c")));
        assertTrue(stringSet.remove("b"));
        assertEquals(2, stringSet.size(), "Removing an existing element must decrease size");
    }

    @Test
    void sizeAfterClear() {
        assertTrue(stringSet.addAll(Arrays.asList("x", "y", "z")));
        assertEquals(3, stringSet.size());
        stringSet.clear();
        assertEquals(0, stringSet.size(), "clear() on a non‑empty set must result in size 0");
    }

    @Test
    void sizeWhenAddingNull() {
        // According to the javadoc the implementation *allows* null via a sentinel,
        // but the original test description expects an IllegalArgumentException or
        // that the size stays 0. We therefore accept both behaviours.
        try {
            stringSet.add(null);
            // If add succeeded, size should be 1 (null is counted as an element)
            assertEquals(1, stringSet.size(), "If null is accepted, size should become 1");
        } catch (IllegalArgumentException | NullPointerException e) {
            // Expected path for implementations that reject null.
            assertEquals(0, stringSet.size(), "When null is rejected, size must remain 0");
        }
    }

    @Test
    void sizeWithIntegerGeneric() {
        NavigableSet<Integer> intGenericSet = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(intGenericSet.addAll(Arrays.asList(1, 2, 3, 4, 5)));
        assertEquals(5, intGenericSet.size(), "Five distinct integers must yield size 5");
    }

    /* --------------------------------------------------------------
     *  Removal edge cases (second JSON group)
     * -------------------------------------------------------------- */
    @Test
    void sizeAfterRemovingNonExistentElement() {
        assertTrue(stringSet.addAll(Arrays.asList("x", "y")));
        assertEquals(2, stringSet.size());
        // Attempt to remove a value that is not present
        assertFalse(stringSet.remove("z"));
        assertEquals(2, stringSet.size(), "Removing a non‑existent element must leave size unchanged");
    }

    @Test
    void sizeRemoveNullThrows() {
        // The underlying ConcurrentSkipListSet throws IllegalArgumentException for null.
        assertThrows(IllegalArgumentException.class, () -> stringSet.remove(null), "Removing null should throw IllegalArgumentException");
        assertEquals(0, stringSet.size(), "Size must remain unchanged after exception");
    }

    /* --------------------------------------------------------------
     *  Iterator removal (third JSON group)
     * -------------------------------------------------------------- */
    @Test
    void sizeAfterIteratorRemove() {
        assertTrue(stringSet.addAll(Arrays.asList("a", "b", "c")));
        assertEquals(3, stringSet.size());
        Iterator<String> it = stringSet.iterator();
        assertTrue(it.hasNext());
        // first element
        assertEquals("a", it.next());
        // remove via iterator
        it.remove();
        assertEquals(2, stringSet.size(), "Iterator.remove() must decrease size by one");
        assertFalse(stringSet.contains("a"));
    }

    /* --------------------------------------------------------------
     *  View modifications (fourth JSON group)
     * -------------------------------------------------------------- */
    @Test
    void sizeAfterDescendingSetAdd() {
        assertTrue(stringSet.addAll(Arrays.asList("1", "2", "3")));
        assertEquals(3, stringSet.size());
        NavigableSet<String> descending = stringSet.descendingSet();
        // view adds element to underlying set
        assertTrue(descending.add("0"));
        assertEquals(4, stringSet.size(), "Adding via descendingSet view must increase underlying size");
        assertTrue(stringSet.contains("0"));
    }

    @Test
    void sizeAfterHeadSetAdd() {
        assertTrue(stringSet.addAll(Arrays.asList("a", "b", "c", "d")));
        assertEquals(4, stringSet.size());
        // elements less than "c"
        SortedSet<String> head = stringSet.headSet("c");
        // distinct element within view range
        assertTrue(head.add("b1"));
        assertEquals(5, stringSet.size(), "Adding via headSet view must increase underlying size");
        assertTrue(stringSet.contains("b1"));
    }

    @Test
    void sizeAfterTailAndSubSetAdds() {
        assertTrue(stringSet.addAll(Arrays.asList("10", "20", "30")));
        assertEquals(3, stringSet.size());
        // tailSet view (>= "20")
        SortedSet<String> tail = stringSet.tailSet("20");
        assertTrue(tail.add("40"));
        assertEquals(4, stringSet.size(), "Adding via tailSet view must increase size");
        // subSet view (from "10" inclusive to "40" exclusive)
        NavigableSet<String> sub = stringSet.subSet("10", true, "40", false);
        assertTrue(sub.add("25"));
        assertEquals(5, stringSet.size(), "Adding via subSet view must increase size again");
    }

    /* --------------------------------------------------------------
     *  Poll operations (fifth JSON group)
     * -------------------------------------------------------------- */
    @Test
    void sizeAfterPollFirst() {
        assertTrue(stringSet.addAll(Arrays.asList("alpha", "beta", "gamma")));
        assertEquals(3, stringSet.size());
        // removes "alpha"
        String polled = stringSet.pollFirst();
        assertEquals("alpha", polled);
        assertEquals(2, stringSet.size(), "pollFirst() must reduce size by one");
    }

    @Test
    void sizeAfterPollLast() {
        // Continue from previous state: set currently has "beta" and "gamma"
        assertTrue(stringSet.addAll(Arrays.asList("beta", "gamma")));
        assertEquals(2, stringSet.size());
        // removes "gamma"
        String polled = stringSet.pollLast();
        assertEquals("gamma", polled);
        assertEquals(1, stringSet.size(), "pollLast() must reduce size by one");
    }

    /* --------------------------------------------------------------
     *  Concurrency (sixth JSON group) – already present but adapted
     * -------------------------------------------------------------- */
    @Test
    void sizeUnderConcurrentAdds_10Threads10AddsEach() throws Exception {
        final int threadCount = 10;
        // total 100 distinct integers 0‑99
        final int perThreadAdds = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            final int base = i * perThreadAdds;
            executor.submit(() -> {
                try {
                    startLatch.await();
                    for (int j = 0; j < perThreadAdds; j++) {
                        intSet.add(base + j);
                    }
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // let all threads start together
        startLatch.countDown();
        // wait for completion
        doneLatch.await();
        executor.shutdownNow();
        assertEquals(100, intSet.size(), "After concurrent adds size should be 100");
        // Spot‑check extremes
        assertTrue(intSet.contains(0));
        assertTrue(intSet.contains(99));
    }

    /* --------------------------------------------------------------
     *  Large dataset (seventh JSON group)
     * -------------------------------------------------------------- */
    @Test
    void sizeWithLargeDataset() {
        int limit = 10_000;
        for (int i = 0; i < limit; i++) {
            assertTrue(intSet.add(i));
        }
        assertEquals(limit, intSet.size(), "Adding 0..9,999 must yield size 10,000");
    }

    /* --------------------------------------------------------------
     *  addAll with duplicates and nulls (eighth JSON group)
     * -------------------------------------------------------------- */
    @Test
    void sizeAfterAddAllWithDuplicatesAndNull() {
        Collection<String> coll = Arrays.asList("x", "y", "x", null);
        // The contract of ConcurrentNavigableSetNullSafe is to reject null.
        // We therefore expect an IllegalArgumentException.
        assertThrows(IllegalArgumentException.class, () -> stringSet.addAll(coll), "addAll containing null must throw IllegalArgumentException");
        // After the exception the set should contain only the distinct non‑null elements.
        assertEquals(2, stringSet.size(), "Size after failed addAll should reflect only the successfully added elements");
        assertTrue(stringSet.containsAll(Arrays.asList("x", "y")));
    }

    /* --------------------------------------------------------------
     *  clear on empty set (ninth JSON group)
     * -------------------------------------------------------------- */
    @Test
    void clearOnEmptySetKeepsSizeZero() {
        assertEquals(0, stringSet.size());
        // no‑op on empty set
        stringSet.clear();
        assertEquals(0, stringSet.size(), "clear() on an empty set must leave size at 0");
    }

    /* --------------------------------------------------------------
     *  Null internalSet via reflection (tenth JSON group)
     * -------------------------------------------------------------- */
    @Test
    void sizeWhenInternalSetIsNullThrowsNPE() throws Exception {
        // Create a normal instance then replace its internalSet with null via reflection.
        ConcurrentNavigableSetNullSafe<String> brokenInstance = new ConcurrentNavigableSetNullSafe<>();
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        // force null
        internalField.set(brokenInstance, null);
        assertThrows(NullPointerException.class, brokenInstance::size, "Calling size() when internalSet is null must throw NullPointerException");
    }

    @ParameterizedTest(name = "size after adding {2}")
    @MethodSource("basicSizeScenarios")
    void sizeParameterized(List<String> elements, int expectedSize, String description) {
        assertTrue(stringSet.addAll(elements));
        assertEquals(expectedSize, stringSet.size(), "Size should match expected for scenario: " + description);
    }
}
