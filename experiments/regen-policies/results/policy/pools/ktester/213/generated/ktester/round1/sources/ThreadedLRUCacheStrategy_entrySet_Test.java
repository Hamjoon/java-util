package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import java.util.stream.Stream;
import java.util.function.Consumer;

import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;

/**
 * Tests for {@link ThreadedLRUCacheStrategy#entrySet()}.
 */
class ThreadedLRUCacheStrategy_entrySet_Test {

    /**
     * Cache instance used by the tests.
     */
    private ThreadedLRUCacheStrategy<Integer, String> cache;

    /**
     * Creates a fresh cache before each test and populates it with a few entries.
     * The capacity and cleanup delay are deliberately small to keep the test fast.
     */
    @BeforeEach
    void setupBeforeEach() {
        // capacity = 5, cleanupDelayMillis = 50 (both satisfy constructor validation)
        cache = new ThreadedLRUCacheStrategy<>(5, 50);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
    }

    /**
     * No per‑test teardown is required – the cache instance will be discarded
     * when the test method finishes.
     */
    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear to help the shared scheduler (if any) finish its work.
        cache.clear();
    }

    private static Stream<Arguments> provideCacheStates() {
        return Stream.of(
                // Empty cache
                Arguments.of(
                        "Empty cache",
                        (Consumer<ThreadedLRUCacheStrategy<Integer, String>>) c -> {
                        },
                        Collections.<Map.Entry<Integer, String>>emptySet()
                ),
                // Single entry
                Arguments.of(
                        "Single entry (1 -> 'one')",
                        (Consumer<ThreadedLRUCacheStrategy<Integer, String>>) c -> c.put(1, "one"),
                        Collections.singleton(new AbstractMap.SimpleEntry<>(1, "one"))
                ),
                // Three entries (matches the default @BeforeEach setup)
                Arguments.of(
                        "Three entries (1->'one',2->'two',3->'three')",
                        (Consumer<ThreadedLRUCacheStrategy<Integer, String>>) c -> {
                            c.put(1, "one");
                            c.put(2, "two");
                            c.put(3, "three");
                        },
                        new HashSet<>(Arrays.asList(
                                new AbstractMap.SimpleEntry<>(1, "one"),
                                new AbstractMap.SimpleEntry<>(2, "two"),
                                new AbstractMap.SimpleEntry<>(3, "three")
                        ))
                )
        );
    }

    /**
     * Verifies that {@code entrySet()} returns a set containing exactly the
     * entries that are currently stored in the cache.
     */
    @Test
    void entrySetContainsAllCurrentEntries() {
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertEquals(3, entrySet.size(), "entrySet should contain three entries");
        // SimpleEntry implements equals based on key and value, so we can compare directly.
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(1, "one")));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(2, "two")));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(3, "three")));
    }

    /**
     * Ensures that the set returned by {@code entrySet()} is unmodifiable.
     */
    @Test
    void entrySetIsUnmodifiable() {
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertThrows(UnsupportedOperationException.class,
                () -> entrySet.add(new AbstractMap.SimpleEntry<>(4, "four")),
                "entrySet should be unmodifiable");
    }

    /**
     * Confirms that the set returned by {@code entrySet()} is a snapshot of the
     * cache at the time of the call – subsequent modifications to the cache do
     * not affect the previously obtained set.
     */
    @Test
    void entrySetIsSnapshotIndependentOfLaterModifications() {
        Set<Map.Entry<Integer, String>> firstSnapshot = cache.entrySet();
        // Modify the cache after the snapshot was taken.
        cache.put(4, "four");
        // The first snapshot must remain unchanged.
        assertEquals(3, firstSnapshot.size(),
                "First snapshot should still contain the original three entries");
        // A new call to entrySet() should reflect the updated cache.
        Set<Map.Entry<Integer, String>> secondSnapshot = cache.entrySet();
        assertEquals(4, secondSnapshot.size(),
                "Second snapshot should contain the newly added entry");
        assertTrue(secondSnapshot.contains(new AbstractMap.SimpleEntry<>(4, "four")));
    }

    /**
     * When the cache is empty, {@code entrySet()} must return an empty,
     * unmodifiable {@code Set}.
     */
    @Test
    void entrySetOnEmptyCacheReturnsEmptyUnmodifiableSet() {
        // ensure the cache is empty
        cache.clear();
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertTrue(entrySet.isEmpty(), "entrySet should be empty for an empty cache");
        assertThrows(UnsupportedOperationException.class,
                () -> entrySet.add(new AbstractMap.SimpleEntry<>(1, "one")),
                "entrySet must be unmodifiable even when empty");
    }

    /**
     * After inserting a single mapping, {@code entrySet()} must contain exactly
     * that entry.
     */
    @Test
    void entrySetWithSingleEntry() {
        cache.clear();
        cache.put(1, "one");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertEquals(1, entrySet.size(), "entrySet should contain exactly one entry");
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(1, "one")),
                "entrySet must contain the inserted mapping");
    }

    /**
     * Verify that the {@code Map.Entry} objects returned are copies.
     * Changing the value associated with a key in the cache after the set is obtained
     * must not affect the value stored inside the previously retrieved entries.
     */
    @Test
    void entrySetEntriesAreCopiesAndDoNotReflectLaterValueChanges() {
        // Capture the snapshot.
        Set<Map.Entry<Integer, String>> snapshot = cache.entrySet();
        // Change a value in the underlying cache.
        cache.put(1, "uno");
        // The entry inside the previously captured set must still hold the old value.
        Optional<Map.Entry<Integer, String>> entryOptional = snapshot.stream()
                .filter(e -> e.getKey().equals(1))
                .findFirst();
        assertTrue(entryOptional.isPresent(), "Snapshot must contain entry for key 1");
        assertEquals("one", entryOptional.get().getValue(),
                "Entry value should remain as the original value ('one') after cache mutation");
    }

    /**
     * The set returned by {@code entrySet()} must be a true snapshot:
     * its size must not change after further modifications to the cache.
     */
    @Test
    void entrySetSizeRemainsConstantAfterCacheMutation() {
        Set<Map.Entry<Integer, String>> snapshot = cache.entrySet();
        // Mutate the cache.
        cache.put(4, "four");
        cache.remove(2);
        // clear everything
        cache.clear();
        // The snapshot must still have the original size (3) and content.
        assertEquals(3, snapshot.size(),
                "Snapshot size must remain unchanged after cache mutations");
        assertTrue(snapshot.contains(new AbstractMap.SimpleEntry<>(1, "one")));
        assertTrue(snapshot.contains(new AbstractMap.SimpleEntry<>(2, "two")));
        assertTrue(snapshot.contains(new AbstractMap.SimpleEntry<>(3, "three")));
    }

    @Test
    void entrySetRemoveOperationIsUnsupported() {
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertThrows(UnsupportedOperationException.class,
                () -> entrySet.remove(new AbstractMap.SimpleEntry<>(1, "one")),
                "remove(Object) must be unsupported");
    }

    @Test
    void entrySetClearOperationIsUnsupported() {
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertThrows(UnsupportedOperationException.class, entrySet::clear,
                "clear() must be unsupported");
    }

    @Test
    void entrySetIteratorRemoveIsUnsupported() {
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        Iterator<Map.Entry<Integer, String>> it = entrySet.iterator();
        assertTrue(it.hasNext(), "Iterator should have at least one element");
        // advance to first element
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove,
                "Iterator.remove() must be unsupported");
    }

    @Test
    void entrySetAddAllIsUnsupported() {
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        Collection<Map.Entry<Integer, String>> toAdd = Collections.singleton(
                new AbstractMap.SimpleEntry<>(4, "four"));
        assertThrows(UnsupportedOperationException.class,
                () -> entrySet.addAll(toAdd),
                "addAll(Collection) must be unsupported");
    }

    @Test
    void entrySetRemoveAllIsUnsupported() {
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        Collection<Map.Entry<Integer, String>> toRemove = Collections.singleton(
                new AbstractMap.SimpleEntry<>(1, "one"));
        assertThrows(UnsupportedOperationException.class,
                () -> entrySet.removeAll(toRemove),
                "removeAll(Collection) must be unsupported");
    }

    @Test
    void entrySetRetainAllIsUnsupported() {
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        Collection<Map.Entry<Integer, String>> toRetain = Collections.singleton(
                new AbstractMap.SimpleEntry<>(2, "two"));
        assertThrows(UnsupportedOperationException.class,
                () -> entrySet.retainAll(toRetain),
                "retainAll(Collection) must be unsupported");
    }

    /**
     * Parameterized test that verifies the size and content of {@code entrySet()}
     * for different initial cache states.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideCacheStates")
    void entrySetParameterized(String description,
                              Consumer<ThreadedLRUCacheStrategy<Integer, String>> setup,
                              Set<Map.Entry<Integer, String>> expectedEntries) {
        // Arrange: re‑configure the cache according to the test case.
        cache.clear();
        setup.accept(cache);
        // Act
        Set<Map.Entry<Integer, String>> actual = cache.entrySet();
        // Assert
        assertEquals(expectedEntries.size(), actual.size(),
                "entrySet size does not match expected for case: " + description);
        assertTrue(actual.containsAll(expectedEntries),
                "entrySet does not contain all expected entries for case: " + description);
    }
}