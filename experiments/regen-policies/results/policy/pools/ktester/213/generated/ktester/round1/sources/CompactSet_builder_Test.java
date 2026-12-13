package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.IntStream;

@ExtendWith(MockitoExtension.class)
class CompactSet_builder_Test {

    /* --------------------------------------------------------------------- *
     *  Test the default builder – it should produce an empty, mutable set   *
     * --------------------------------------------------------------------- */
    @Test
    void defaultBuilderCreatesEmptySet() {
        CompactSet<String> set = CompactSet.<String>builder().build();
        assertNotNull(set, "Builder should never return null");
        assertTrue(set.isEmpty(), "Newly built set must be empty");
        assertEquals(0, set.size(), "Size of a new set must be 0");
        assertTrue(set.add("foo"), "Adding a new element should succeed");
        assertFalse(set.add("foo"), "Adding a duplicate element must return false");
        assertEquals(1, set.size(), "Set size must reflect the added element");
    }

    /* --------------------------------------------------------------------- *
     *  Case‑insensitive builder – two strings that differ only by case      *
     *  must be considered equal                                            *
     * --------------------------------------------------------------------- */
    @Test
    void caseInsensitiveBuilderWorks() {
        CompactSet<String> set = CompactSet.<String>builder().caseSensitive(false).build();
        assertTrue(set.add("Apple"));
        // second add differs only by case – should be ignored
        assertFalse(set.add("apple"));
        assertEquals(1, set.size(), "Case‑insensitive set must treat 'Apple' and 'apple' as the same element");
        assertTrue(set.contains("APPLE"));
    }

    /* --------------------------------------------------------------------- *
     *  Sorted order builder – iterator must return elements in natural    *
     *  order (String implements Comparable)                              *
     * --------------------------------------------------------------------- */
    @Test
    void sortedOrderBuilderIteratesInSortedOrder() {
        CompactSet<String> set = CompactSet.<String>builder().sortedOrder().build();
        set.add("delta");
        set.add("alpha");
        set.add("charlie");
        set.add("bravo");
        List<String> iterated = new ArrayList<>();
        for (Iterator<String> it = set.iterator(); it.hasNext(); ) {
            iterated.add(it.next());
        }
        List<String> expected = List.of("alpha", "bravo", "charlie", "delta");
        assertEquals(expected, iterated, "Elements must be iterated in sorted (natural) order");
    }

    /* --------------------------------------------------------------------- *
     *  Insertion‑order builder – iterator must preserve the order of adds   *
     * --------------------------------------------------------------------- */
    @Test
    void insertionOrderBuilderPreservesInsertionOrder() {
        CompactSet<String> set = CompactSet.<String>builder().insertionOrder().build();
        set.add("first");
        set.add("second");
        set.add("third");
        List<String> iterated = new ArrayList<>();
        for (String s : set) {
            iterated.add(s);
        }
        List<String> expected = List.of("first", "second", "third");
        assertEquals(expected, iterated, "Insertion order must be preserved by the iterator");
    }

    /* --------------------------------------------------------------------- *
     *  Builder must enforce the minimum compactSize (>=2) – constructing    *
     *  a set with an illegal compactSize should throw IllegalStateException *
     * --------------------------------------------------------------------- */
    @Test
    void builderRejectsCompactSizeBelowTwo() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            CompactSet.<String>builder().compactSize(// illegal – CompactSet requires >=2
            1).build();
        });
        assertTrue(ex.getMessage().contains("compactSize() must be >= 2"));
    }

    /* --------------------------------------------------------------------- *
     *  Builder can be used to create a set with a custom compactSize that   *
     *  does not trigger an exception – we verify that the set behaves      *
     *  normally (add / contains)                                          *
     * --------------------------------------------------------------------- */
    @Test
    void builderAcceptsValidCompactSize() {
        CompactSet<String> set = CompactSet.<String>builder().compactSize(// valid value
        10).build();
        assertTrue(set.add("x"));
        assertTrue(set.contains("x"));
        assertEquals(1, set.size());
    }

    /**
     * Verify that calling CompactSet.builder() returns a concrete Builder object rather than null.
     */
    @Test
    void builderReturnsNonNullInstance() {
        CompactSet.Builder<String> builder = CompactSet.<String>builder();
        assertNotNull(builder, "CompactSet.builder() must not return null");
    }

    /**
     * Ensure the returned instance's class name contains "CompactSet$Builder".
     */
    @Test
    void builderClassNameContainsInnerClassMarker() {
        CompactSet.Builder<String> builder = CompactSet.<String>builder();
        String className = builder.getClass().getName();
        assertTrue(className.contains("CompactSet$Builder"), "Builder class name should contain 'CompactSet$Builder', but was: " + className);
    }

    /**
     * Two successive calls to CompactSet.builder() return distinct objects (different references).
     */
    @Test
    void successiveBuilderCallsReturnDistinctInstances() {
        CompactSet.Builder<String> b1 = CompactSet.<String>builder();
        CompactSet.Builder<String> b2 = CompactSet.<String>builder();
        assertNotSame(b1, b2, "Each call to builder() should create a new Builder instance");
    }

    /**
     * The generic type parameter of the Builder matches the expected element type (e.g., String).
     */
    @Test
    void builderRespectsGenericTypeParameter() {
        // Compile‑time check: assigning to Builder<String> must be legal.
        CompactSet.Builder<String> stringBuilder = CompactSet.<String>builder();
        assertNotNull(stringBuilder, "Typed Builder<String> should be instantiated");
        // Runtime check: we can add a String and verify behavior.
        CompactSet<String> set = stringBuilder.build();
        assertTrue(set.add("genericTest"));
        assertTrue(set.contains("genericTest"));
    }

    /**
     * A non‑null CompactSet instance is returned from Builder.build().
     */
    @Test
    void buildReturnsNonNullCompactSet() {
        CompactSet.Builder<String> builder = CompactSet.<String>builder();
        CompactSet<String> set = builder.build();
        assertNotNull(set, "Builder.build() must not return null");
    }

    /**
     * The newly built CompactSet reports size() == 0 and isEmpty() == true.
     */
    @Test
    void newlyBuiltSetIsEmpty() {
        CompactSet<String> set = CompactSet.<String>builder().build();
        assertEquals(0, set.size(), "New set size should be 0");
        assertTrue(set.isEmpty(), "New set should be empty");
    }

    /**
     * The set returned by Builder.build() reports isDefaultCompactSet() == true.
     */
    @Test
    void defaultBuilderMarksSetAsDefaultCompactSet() {
        CompactSet<String> set = CompactSet.<String>builder().build();
        assertTrue(set.isDefaultCompactSet(), "Set built with the default builder should be recognised as the default compact set");
    }

    /**
     * The set's getConfig() returns an empty map (no user‑provided configuration).
     */
    @Test
    void defaultSetHasEmptyConfiguration() {
        CompactSet<String> set = CompactSet.<String>builder().build();
        Map<String, Object> config = set.getConfig();
        assertNotNull(config, "Configuration map should never be null");
        assertTrue(config.isEmpty(), "Default configuration map should be empty");
    }

    /**
     * After adding a single element the set's size() == 1 and contains(element) == true.
     */
    @Test
    void addSingleElementUpdatesSizeAndContains() {
        CompactSet<String> set = CompactSet.<String>builder().build();
        assertTrue(set.add("test"));
        assertEquals(1, set.size(), "Size should be 1 after adding one element");
        assertTrue(set.contains("test"), "Set should contain the added element");
    }

    /**
     * Calling builder() concurrently from multiple threads yields distinct Builder instances for each call.
     */
    @Test
    void builderIsThreadSafeAndReturnsDistinctInstances() throws InterruptedException {
        final int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        Set<CompactSet.Builder<?>> builders = ConcurrentHashMap.newKeySet();
        IntStream.range(0, threadCount).forEach(i -> executor.submit(() -> {
            try {
                // ensure all threads start at the same time
                startLatch.await();
                CompactSet.Builder<?> b = CompactSet.builder();
                builders.add(b);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                doneLatch.countDown();
            }
        }));
        // release all threads
        startLatch.countDown();
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All builder threads should finish quickly");
        executor.shutdownNow();
        assertEquals(threadCount, builders.size(), "Each thread should receive a distinct Builder instance");
        // Additionally verify that no two references are the same (set guarantees uniqueness)
    }
}
