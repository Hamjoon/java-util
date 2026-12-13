package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class TrackingMap_informAdditionalUsage_Test {

    private TrackingMap<String, Integer> trackingMap;

    private Map<String, Integer> backingMap;

    /**
     * Collection whose iterator throws a RuntimeException on the first call to next().
     */
    static class ThrowingCollection implements Collection<String> {

        @Override
        public int size() {
            return 1;
        }

        @Override
        public boolean isEmpty() {
            return false;
        }

        @Override
        public boolean contains(Object o) {
            return false;
        }

        @Override
        public Iterator<String> iterator() {
            return new Iterator<>() {

                boolean first = true;

                @Override
                public boolean hasNext() {
                    return true;
                }

                @Override
                public String next() {
                    if (first) {
                        first = false;
                        throw new RuntimeException("Intentional failure");
                    }
                    return "unused";
                }
            };
        }

        @Override
        public Object[] toArray() {
            return new Object[0];
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return a;
        }

        @Override
        public boolean add(String s) {
            return false;
        }

        @Override
        public boolean remove(Object o) {
            return false;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean addAll(Collection<? extends String> c) {
            return false;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return false;
        }

        @Override
        public void clear() {
        }
    }

    /**
     * Collection whose iterator throws ConcurrentModificationException on next().
     */
    static class ConcurrentModifyingCollection implements Collection<Integer> {

        @Override
        public int size() {
            return 1;
        }

        @Override
        public boolean isEmpty() {
            return false;
        }

        @Override
        public boolean contains(Object o) {
            return false;
        }

        @Override
        public Iterator<Integer> iterator() {
            return new Iterator<>() {

                @Override
                public boolean hasNext() {
                    return true;
                }

                @Override
                public Integer next() {
                    throw new ConcurrentModificationException("Concurrent modification");
                }
            };
        }

        @Override
        public Object[] toArray() {
            return new Object[0];
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return a;
        }

        @Override
        public boolean add(Integer integer) {
            return false;
        }

        @Override
        public boolean remove(Object o) {
            return false;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean addAll(Collection<? extends Integer> c) {
            return false;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return false;
        }

        @Override
        public void clear() {
        }
    }

    /**
     * Element whose hashCode throws a RuntimeException.
     */
    static class FaultyKey {

        private final String name;

        FaultyKey(String name) {
            this.name = name;
        }

        @Override
        public int hashCode() {
            throw new RuntimeException("Faulty hashCode for key: " + name);
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh backing map and populate it with known entries
        backingMap = new HashMap<>();
        backingMap.put("a", 1);
        backingMap.put("b", 2);
        backingMap.put("c", 3);
        // Wrap the backing map with TrackingMap
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – helps GC when many tests run
        trackingMap = null;
        backingMap = null;
    }

    /**
     * Supplies the basic test data.  Each entry is a three‑element array:
     * <ul>
     *   <li>the collection to pass to {@code informAdditionalUsage}</li>
     *   <li>the expected content of {@code keysUsed()} after the call</li>
     *   <li>a description for the test (used only for readability)</li>
     * </ul>
     */
    static Stream<Arguments> basicBehaviorProvider() {
        return Stream.of(// null collection – already covered by a dedicated test, but kept for completeness
        Arguments.of(null, null, "null collection → NPE"), // empty collection
        Arguments.of(Collections.emptyList(), Collections.emptySet(), "empty collection → no keys used"), // distinct keys
        Arguments.of(List.of("alpha", "beta", "gamma"), Set.of("alpha", "beta", "gamma"), "distinct keys are added"), // duplicate entries
        Arguments.of(List.of("delta", "delta", "epsilon"), Set.of("delta", "epsilon"), "duplicates are deduplicated by the Set"), // collection containing null
        Arguments.of(Arrays.asList(null, "zeta"), new HashSet<>(Arrays.asList(null, "zeta")), "null element is allowed"));
    }

    @Test
    void informAdditionalUsageAddsSpecifiedKeysToReadSet() {
        // GIVEN – a collection containing a subset of keys
        Collection<String> additional = Arrays.asList("a", "c");
        // WHEN – we inform the map about additional usage
        trackingMap.informAdditionalUsage(additional);
        trackingMap.expungeUnused();
        // THEN – only the informed keys remain in the map
        assertEquals(2, trackingMap.size(), "Map should contain only the keys that were marked as used");
        assertTrue(trackingMap.containsKey("a"));
        assertTrue(trackingMap.containsKey("c"));
        assertFalse(trackingMap.containsKey("b"));
        // AND – the keys are reported by keysUsed()
        Set<String> used = trackingMap.keysUsed();
        assertEquals(Set.of("a", "c"), used, "keysUsed() should reflect the collection passed to informAdditionalUsage");
    }

    @Test
    void informAdditionalUsageWithEmptyCollectionLeavesMapEmptyAfterExpunge() {
        // GIVEN – an empty collection
        Collection<String> empty = Collections.emptyList();
        // WHEN – we inform the map about no additional usage and expunge
        trackingMap.informAdditionalUsage(empty);
        trackingMap.expungeUnused();
        // THEN – the map should be empty because no keys were marked as used
        assertEquals(0, trackingMap.size());
        assertTrue(trackingMap.isEmpty());
        assertTrue(trackingMap.keysUsed().isEmpty(), "No keys should be recorded as used");
    }

    @Test
    void informAdditionalUsageWithNullCollectionThrowsNullPointerException() {
        // GIVEN – a null collection reference
        Collection<String> nullCollection = null;
        // WHEN / THEN – calling the method should throw NPE
        assertThrows(NullPointerException.class, () -> trackingMap.informAdditionalUsage((Collection<String>) nullCollection));
    }

    @Test
    void informAdditionalUsageDoesNotAffectAlreadyAccessedKeys() {
        // GIVEN – we have already accessed key "b" via get()
        trackingMap.get("b");
        // AND – a collection that marks "a" as used
        Collection<String> additional = List.of("a");
        // WHEN – we inform additional usage and expunge
        trackingMap.informAdditionalUsage(additional);
        trackingMap.expungeUnused();
        // THEN – both "a" and "b" should survive
        assertEquals(2, trackingMap.size());
        assertTrue(trackingMap.containsKey("a"));
        assertTrue(trackingMap.containsKey("b"));
        assertFalse(trackingMap.containsKey("c"));
        // AND – keysUsed() should contain both accessed and additionally informed keys
        Set<String> used = trackingMap.keysUsed();
        assertEquals(Set.of("a", "b"), used);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("basicBehaviorProvider")
    void informAdditionalUsage_basicBehavior(Collection<String> additional, Set<String> expectedKeysUsed, String _description) {
        if (additional == null) {
            // Cast null to the Collection overload to avoid ambiguity
            assertThrows(NullPointerException.class, () -> trackingMap.informAdditionalUsage((Collection<String>) null));
            return;
        }
        // Act
        trackingMap.informAdditionalUsage(additional);
        // Assert – the internal set must match the expectation
        Set<String> actual = trackingMap.keysUsed();
        assertEquals(expectedKeysUsed, actual, "keysUsed() after informAdditionalUsage does not match expectation");
    }

    @Test
    void informAdditionalUsage_withUnmodifiableCollection_behavesNormally() {
        Collection<String> unmodifiable = Collections.unmodifiableList(List.of("a1", "a2", "a3"));
        trackingMap.informAdditionalUsage(unmodifiable);
        assertEquals(Set.of("a1", "a2", "a3"), trackingMap.keysUsed(), "Unmodifiable collection should be processed like any other");
    }

    @Test
    void informAdditionalUsage_multipleCalls_unionOfKeys() {
        // first call adds "theta"
        trackingMap.informAdditionalUsage(List.of("theta"));
        // second call adds "eta"
        trackingMap.informAdditionalUsage(List.of("eta"));
        assertEquals(Set.of("theta", "eta"), trackingMap.keysUsed(), "Second call should union with existing set");
    }

    @Test
    void informAdditionalUsage_idempotentWhenKeysAlreadyPresent() {
        // prime the map with three keys
        trackingMap.informAdditionalUsage(List.of("alpha", "beta", "gamma"));
        // call again with a subset that is already present
        trackingMap.informAdditionalUsage(List.of("alpha", "beta"));
        assertEquals(Set.of("alpha", "beta", "gamma"), trackingMap.keysUsed(), "Adding already‑present keys must not change the set");
    }

    @Test
    void informAdditionalUsage_largeCollection_allElementsAdded() {
        List<Integer> large = new ArrayList<>();
        for (int i = 0; i < 100; i++) large.add(i);
        // TrackingMap is generic; we need a TrackingMap<Integer, Integer>
        TrackingMap<Integer, Integer> intMap = new TrackingMap<>(new HashMap<>());
        intMap.informAdditionalUsage(large);
        assertEquals(100, intMap.keysUsed().size(), "All 0‑99 keys should be present after adding a large collection");
        for (int i = 0; i < 100; i++) {
            assertTrue(intMap.keysUsed().contains(i), "Missing key: " + i);
        }
    }

    @Test
    void informAdditionalUsage_passOwnKeysUsedView_isNoOp() {
        // Populate with some keys first
        trackingMap.informAdditionalUsage(List.of("x", "y"));
        // view of the internal set
        Set<String> view = trackingMap.keysUsed();
        trackingMap.informAdditionalUsage(view);
        // The set must remain unchanged
        assertEquals(Set.of("x", "y"), trackingMap.keysUsed(), "Passing the internal set should not modify it");
    }

    @Test
    void informAdditionalUsage_doesNotModifyPassedCollection() {
        List<String> original = new ArrayList<>(List.of("x", "y"));
        // keep a copy for later comparison
        Collection<String> copy = new ArrayList<>(original);
        trackingMap.informAdditionalUsage(original);
        // Verify that the original collection still has its original size and elements
        assertEquals(2, original.size(), "Original collection size must stay unchanged");
        assertEquals(copy, original, "Original collection content must stay unchanged");
    }

    @Test
    void informAdditionalUsage_collectionThatThrowsRuntimeException_propagates() {
        Collection<String> throwing = new ThrowingCollection();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> trackingMap.informAdditionalUsage(throwing));
        assertEquals("Intentional failure", ex.getMessage());
    }

    @Test
    void informAdditionalUsage_collectionThatThrowsConcurrentModificationException_propagates() {
        Collection<Integer> coll = new ConcurrentModifyingCollection();
        assertThrows(ConcurrentModificationException.class, () -> trackingMap.informAdditionalUsage((Collection) coll));
    }

    @Test
    void informAdditionalUsage_elementWithFaultyHashCode_propagatesException() {
        FaultyKey bad = new FaultyKey("FaultyKey");
        Collection<FaultyKey> coll = List.of(bad);
        // Need a TrackingMap<FaultyKey, ?> – value type is irrelevant
        TrackingMap<FaultyKey, Integer> map = new TrackingMap<>(new HashMap<>());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> map.informAdditionalUsage(coll));
        assertTrue(ex.getMessage().contains("Faulty hashCode"));
    }

    @Test
    void informAdditionalUsage_whenReadKeysIsNull_throwsNullPointerException() throws Exception {
        // Use reflection to set the private readKeys field to null
        Field f = TrackingMap.class.getDeclaredField("readKeys");
        f.setAccessible(true);
        f.set(trackingMap, null);
        // The method should now throw NPE because it dereferences readKeys
        assertThrows(NullPointerException.class, () -> trackingMap.informAdditionalUsage(List.of("anything")));
    }
}
