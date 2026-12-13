package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_entrySet_Test {

    private ThreadedLRUCacheStrategy<Integer, String> cache;

    /**
     * Create a fresh cache before each test and populate it with a known
     * set of entries. The constructor arguments are deliberately small
     * to keep the test fast while still satisfying the validation rules.
     */
    @BeforeEach
    void setupBeforeEach() {
        cache = new ThreadedLRUCacheStrategy<>(10, 50);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
    }

    /**
     * Clear the cache after each test to avoid cross‑test contamination.
     */
    @AfterEach
    void teardownAfterEach() {
        cache.clear();
    }

    /**
     * Shut down the shared scheduler used by all cache instances.
     */
    @AfterAll
    static void teardownAfterAll() {
        ThreadedLRUCacheStrategy.shutdown();
    }

    private static Stream<String> unmodifiableOperations() {
        return Stream.of("add", "remove");
    }

    @Test
    void entrySetContainsAllInsertedEntries() {
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        // Verify the set is unmodifiable by checking its class name contains
        // "Unmodifiable". The actual inner class is package‑private, so we cannot
        // reference it directly.
        assertTrue(entrySet.getClass().getName().contains("Unmodifiable"), "entrySet should be wrapped as an unmodifiable set");
        // Verify size matches the number of inserted entries
        assertEquals(3, entrySet.size(), "entrySet size should reflect the number of entries in the cache");
        // Verify each expected entry is present
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(1, "one")));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(2, "two")));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(3, "three")));
        // Verify that the entries are independent copies (modifying the returned entry
        // does not affect the cache)
        for (Map.Entry<Integer, String> e : entrySet) {
            e.setValue(e.getValue() + "-modified");
        }
        // Cache values must remain unchanged
        assertEquals("one", cache.get(1));
        assertEquals("two", cache.get(2));
        assertEquals("three", cache.get(3));
    }

    @Test
    void entrySetIsUnmodifiable() {
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        // Attempt to add a new entry – should throw UnsupportedOperationException
        AbstractMap.SimpleEntry<Integer, String> newEntry = new AbstractMap.SimpleEntry<>(4, "four");
        assertThrows(UnsupportedOperationException.class, () -> entrySet.add(newEntry));
        // Attempt to remove an existing entry – should also throw UnsupportedOperationException
        AbstractMap.SimpleEntry<Integer, String> existingEntry = new AbstractMap.SimpleEntry<>(1, "one");
        assertThrows(UnsupportedOperationException.class, () -> entrySet.remove(existingEntry));
    }

    @Test
    void entrySetEmptyCacheReturnsEmptyUnmodifiableSet() {
        // Arrange: clear the pre‑populated cache
        cache.clear();
        // Act
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        // Assert: set is empty
        assertTrue(entrySet.isEmpty(), "entrySet should be empty for a newly cleared cache");
        assertEquals(0, entrySet.size());
        // Assert: set is unmodifiable (class name check)
        assertTrue(entrySet.getClass().getName().contains("Unmodifiable"), "entrySet should be wrapped as an unmodifiable set");
        assertThrows(UnsupportedOperationException.class, () -> entrySet.add(new AbstractMap.SimpleEntry<>(1, "one")));
        assertThrows(UnsupportedOperationException.class, () -> entrySet.remove(new AbstractMap.SimpleEntry<>(1, "one")));
    }

    @Test
    void entrySetSingleEntryBehaviour() {
        // Arrange: start from a cleared cache and put a single mapping
        cache.clear();
        cache.put(42, "answer");
        // Act
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        // Assert: size is 1 and contains the expected entry
        assertEquals(1, entrySet.size(), "entrySet should contain exactly one entry");
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(42, "answer")));
        // Assert: unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> entrySet.add(new AbstractMap.SimpleEntry<>(1, "one")));
    }

    @Test
    void entrySetSnapshotIsImmutableAfterSubsequentPuts() {
        // Obtain a snapshot of the current entries
        Set<Map.Entry<Integer, String>> snapshot = cache.entrySet();
        // Modify the cache after the snapshot was taken
        cache.put(4, "four");
        cache.put(5, "five");
        // The snapshot must remain unchanged
        assertEquals(3, snapshot.size(), "Snapshot size should reflect the cache state at the time of the call");
        assertFalse(snapshot.contains(new AbstractMap.SimpleEntry<>(4, "four")));
        assertFalse(snapshot.contains(new AbstractMap.SimpleEntry<>(5, "five")));
    }

    @Test
    void entrySetIteratorProvidesCorrectEntriesAndIsUnmodifiable() {
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        Iterator<Map.Entry<Integer, String>> it = entrySet.iterator();
        // Collect entries via iterator
        List<Map.Entry<Integer, String>> iterated = new ArrayList<>();
        while (it.hasNext()) {
            Map.Entry<Integer, String> e = it.next();
            iterated.add(e);
        }
        // Verify we saw exactly the three expected entries (order is not guaranteed)
        assertEquals(3, iterated.size(), "Iterator should yield three entries");
        assertTrue(iterated.contains(new AbstractMap.SimpleEntry<>(1, "one")));
        assertTrue(iterated.contains(new AbstractMap.SimpleEntry<>(2, "two")));
        assertTrue(iterated.contains(new AbstractMap.SimpleEntry<>(3, "three")));
        // The iterator of an unmodifiable set must throw on remove()
        Iterator<Map.Entry<Integer, String>> it2 = entrySet.iterator();
        assertThrows(UnsupportedOperationException.class, it2::remove);
    }

    @Test
    void entrySetReflectsOverwriteOfExistingKey() {
        // Arrange: put a key, then overwrite it with a new value
        cache.clear();
        cache.put(99, "first");
        // overwrite
        cache.put(99, "second");
        // Act
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        // Assert: only one entry exists and its value is the latest one
        assertEquals(1, entrySet.size(), "Cache should contain a single entry after overwriting the same key");
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(99, "second")), "EntrySet must contain the latest value for the overwritten key");
        assertFalse(entrySet.contains(new AbstractMap.SimpleEntry<>(99, "first")), "Old value should no longer be present after overwrite");
    }

    @ParameterizedTest
    @MethodSource("unmodifiableOperations")
    void entrySetUnmodifiableOperationsThrow(String operation) {
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        switch(operation) {
            case "add" ->
                assertThrows(UnsupportedOperationException.class, () -> entrySet.add(new AbstractMap.SimpleEntry<>(10, "ten")), "add() must throw UnsupportedOperationException");
            case "remove" ->
                assertThrows(UnsupportedOperationException.class, () -> entrySet.remove(new AbstractMap.SimpleEntry<>(1, "one")), "remove() must throw UnsupportedOperationException");
            default ->
                fail("Unsupported operation: " + operation);
        }
    }
}
