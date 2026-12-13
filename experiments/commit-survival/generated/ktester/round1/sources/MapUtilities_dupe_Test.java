package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MapUtilities_dupe_Test {

    /**
     * The map used as input for the dupe method.
     */
    private Map<Class<?>, Set<String>> sourceMap;

    /**
     * A second map that will be created by the dupe method in each test.
     */
    private Map<Class<?>, Set<String>> resultMap;

    /**
     * Helper map that mutates itself during iteration over {@code entrySet()}.
     * The first call to {@code iterator().next()} adds a new entry,
     * which should trigger a {@link ConcurrentModificationException}
     * in the calling code.
     */
    private static class ModifyingMap<K, V> extends LinkedHashMap<K, V> {

        private final boolean addDuringFirstNext;

        ModifyingMap(boolean addDuringFirstNext) {
            this.addDuringFirstNext = addDuringFirstNext;
        }

        @Override
        public Set<Map.Entry<K, V>> entrySet() {
            Set<Map.Entry<K, V>> original = super.entrySet();
            return new AbstractSet<>() {

                @Override
                public Iterator<Map.Entry<K, V>> iterator() {
                    Iterator<Map.Entry<K, V>> it = original.iterator();
                    return new Iterator<>() {

                        private boolean first = true;

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public Map.Entry<K, V> next() {
                            if (first && addDuringFirstNext) {
                                // mutate the map before returning the first entry
                                ModifyingMap.this.put((K) Double.class, (V) new LinkedHashSet<>(Set.of("added")));
                                first = false;
                            }
                            return it.next();
                        }

                        @Override
                        public void remove() {
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return original.size();
                }
            };
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a reproducible source map containing two different classes as keys.
        sourceMap = new LinkedHashMap<>();
        Set<String> stringSet = new LinkedHashSet<>(Arrays.asList("alpha", "beta"));
        Set<String> integerSet = new LinkedHashSet<>(Arrays.asList("one", "two", "three"));
        sourceMap.put(String.class, stringSet);
        sourceMap.put(Integer.class, integerSet);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid cross‑test contamination.
        sourceMap = null;
        resultMap = null;
    }

    @Test
    @DisplayName("dupe returns a mutable copy when unmodifiable = false")
    void dupeReturnsMutableCopy() {
        // GIVEN – sourceMap is prepared in @BeforeEach
        // WHEN
        resultMap = MapUtilities.dupe(sourceMap, false);
        // THEN – the returned map has the same content but is a different instance
        assertNotSame(sourceMap, resultMap, "Result map should be a new instance");
        assertEquals(sourceMap.size(), resultMap.size(), "Result map should contain the same number of keys");
        // each entry should be equal but not the same Set instance
        sourceMap.forEach((key, originalSet) -> {
            Set<String> copiedSet = resultMap.get(key);
            assertNotNull(copiedSet, "Copied set should exist for key " + key);
            assertNotSame(originalSet, copiedSet, "Each set should be a new instance");
            assertEquals(originalSet, copiedSet, "Contents of the set should be equal");
        });
        // Mutating the result map or its sets must not affect the source map
        resultMap.put(Double.class, new HashSet<>(Collections.singletonList("pi")));
        assertFalse(sourceMap.containsKey(Double.class), "Source map must stay unchanged after mutating result map");
        resultMap.get(String.class).add("gamma");
        assertFalse(sourceMap.get(String.class).contains("gamma"), "Source set must stay unchanged after mutating result set");
    }

    @Test
    @DisplayName("dupe returns an unmodifiable map and sets when unmodifiable = true")
    void dupeReturnsUnmodifiableCopy() {
        // GIVEN – sourceMap is prepared in @BeforeEach
        // WHEN
        resultMap = MapUtilities.dupe(sourceMap, true);
        // THEN – the map itself is unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> resultMap.put(Double.class, Set.of("pi")), "Result map should be unmodifiable");
        // Each set inside the map should also be unmodifiable
        resultMap.forEach((key, set) -> {
            assertThrows(UnsupportedOperationException.class, () -> set.add("newValue"), "Set for key " + key + " should be unmodifiable");
        });
        // The returned map must contain the same data as the source map
        assertEquals(sourceMap.size(), resultMap.size(), "Result map should contain the same number of keys");
        sourceMap.forEach((key, originalSet) -> {
            Set<String> copiedSet = resultMap.get(key);
            assertNotNull(copiedSet, "Copied set should exist for key " + key);
            assertEquals(originalSet, copiedSet, "Contents of the set should be equal");
        });
        // Modifying the original after dupe must not affect the unmodifiable result
        sourceMap.get(String.class).add("delta");
        assertFalse(resultMap.get(String.class).contains("delta"), "Result set must stay unchanged after source set is mutated");
    }

    /**
     * Empty map scenarios – parameterized to test both flag values.
     */
    @ParameterizedTest(name = "empty map with unmodifiable={0}")
    @CsvSource({ "false", "true" })
    @DisplayName("dupe returns appropriate empty map for empty source")
    void dupeEmptyMapScenarios(boolean unmodifiable) {
        // GIVEN an empty source map
        Map<Class<?>, Set<Object>> emptyMap = new LinkedHashMap<>();
        // WHEN
        Map<Class<?>, Set<Object>> result = MapUtilities.dupe(emptyMap, unmodifiable);
        // THEN
        assertTrue(result.isEmpty(), "Result map should be empty");
        if (unmodifiable) {
            assertThrows(UnsupportedOperationException.class, () -> result.put(String.class, Set.of("x")), "Empty unmodifiable map must reject put()");
        } else {
            // mutable empty map should allow put without exception
            assertDoesNotThrow(() -> result.put(String.class, new HashSet<>(Set.of("x"))));
        }
    }

    @Test
    @DisplayName("Mutable duplicate with single entry")
    void dupeSingleEntryMutable() {
        // GIVEN a map with a single entry
        Map<Class<?>, Set<String>> single = new LinkedHashMap<>();
        single.put(String.class, new LinkedHashSet<>(Set.of("a", "b")));
        // WHEN
        Map<Class<?>, Set<String>> dup = MapUtilities.dupe(single, false);
        // THEN – map and inner set are distinct mutable objects
        assertNotSame(single, dup);
        assertEquals(1, dup.size());
        Set<String> originalSet = single.get(String.class);
        Set<String> dupSet = dup.get(String.class);
        assertNotSame(originalSet, dupSet);
        assertEquals(originalSet, dupSet);
        // Mutate dup – should not affect original
        dupSet.add("c");
        assertFalse(originalSet.contains("c"));
        dup.put(Integer.class, new HashSet<>(Set.of("x")));
        assertFalse(single.containsKey(Integer.class));
    }

    @Test
    @DisplayName("Mutable duplicate with multiple entries and duplicate elements")
    void dupeMultipleEntriesWithDuplicates() {
        // GIVEN a map with duplicate elements inside the sets
        Map<Class<?>, Set<Integer>> source = new LinkedHashMap<>();
        source.put(Number.class, new LinkedHashSet<>(Arrays.asList(1, 2, 2, 3)));
        source.put(Object.class, new LinkedHashSet<>(Arrays.asList(5, 5)));
        // WHEN
        Map<Class<?>, Set<Integer>> dup = MapUtilities.dupe(source, false);
        // THEN – insertion order of keys is preserved
        Iterator<Class<?>> keyIter = dup.keySet().iterator();
        assertEquals(Number.class, keyIter.next());
        assertEquals(Object.class, keyIter.next());
        // Duplicate elements are eliminated by the LinkedHashSet constructor
        assertEquals(Set.of(1, 2, 3), dup.get(Number.class));
        assertEquals(Set.of(5), dup.get(Object.class));
        // Ensure mutability
        dup.get(Number.class).add(4);
        assertFalse(source.get(Number.class).contains(4));
    }

    @Test
    @DisplayName("Unmodifiable duplicate with multiple entries")
    void dupeMultipleEntriesUnmodifiable() {
        // GIVEN a map with two entries
        Map<Class<?>, Set<Double>> source = new LinkedHashMap<>();
        source.put(Double.class, new LinkedHashSet<>(Set.of(1.1, 2.2)));
        source.put(Float.class, new LinkedHashSet<>(Set.of(3.3d)));
        // WHEN
        Map<Class<?>, Set<Double>> dup = MapUtilities.dupe(source, true);
        // THEN – outer map is unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> dup.put(Long.class, Set.of(4.4)), "Outer map must be unmodifiable");
        // AND each inner set is unmodifiable
        dup.forEach((k, v) -> assertThrows(UnsupportedOperationException.class, () -> v.add(99.9), "Inner set for key " + k + " must be unmodifiable"));
        // Content equality
        assertEquals(source, dup);
    }

    @Test
    @DisplayName("Isolation from original map modifications after dupe")
    void dupeIsolationFromMapChanges() {
        // GIVEN a source map with one entry
        Map<Class<?>, Set<String>> source = new LinkedHashMap<>();
        source.put(String.class, new LinkedHashSet<>(Set.of("x")));
        // WHEN
        Map<Class<?>, Set<String>> dup = MapUtilities.dupe(source, false);
        // THEN modify the original map
        source.put(Integer.class, new LinkedHashSet<>(Set.of("y")));
        // The duplicated map must remain unchanged
        assertEquals(1, dup.size());
        assertFalse(dup.containsKey(Integer.class));
        assertEquals(Set.of("x"), dup.get(String.class));
    }

    @Test
    @DisplayName("Isolation from original set modifications after dupe")
    void dupeIsolationFromSetChanges() {
        // GIVEN a source map with a set containing two elements
        Map<Class<?>, Set<String>> source = new LinkedHashMap<>();
        source.put(String.class, new LinkedHashSet<>(Arrays.asList("alpha", "beta")));
        // WHEN
        Map<Class<?>, Set<String>> dup = MapUtilities.dupe(source, false);
        // THEN modify the original set
        source.get(String.class).add("gamma");
        // The duplicated set must stay unchanged
        assertEquals(Set.of("alpha", "beta"), dup.get(String.class));
        assertTrue(source.get(String.class).contains("gamma"));
    }

    @Test
    @DisplayName("dupe throws NullPointerException when source map is null")
    void dupeNullSourceMap() {
        // GIVEN a null source map
        Map<Class<?>, Set<String>> nullMap = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MapUtilities.dupe(nullMap, false), "Passing null as source map should throw NPE");
    }

    @Test
    @DisplayName("dupe throws NullPointerException when a value set in source map is null")
    void dupeNullValueSet() {
        // GIVEN a map with a null value set
        Map<Class<?>, Set<String>> source = new LinkedHashMap<>();
        source.put(String.class, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MapUtilities.dupe(source, false), "Null value set should cause NPE when constructing LinkedHashSet");
    }

    @Test
    @DisplayName("dupe copies empty inner set and respects unmodifiable flag")
    void dupeEmptyInnerSetUnmodifiable() {
        // GIVEN a map with an empty set
        Map<Class<?>, Set<Integer>> source = new LinkedHashMap<>();
        source.put(Integer.class, new LinkedHashSet<>());
        // WHEN
        Map<Class<?>, Set<Integer>> dup = MapUtilities.dupe(source, true);
        // THEN – the key exists and the set is unmodifiable
        assertTrue(dup.containsKey(Integer.class));
        Set<Integer> inner = dup.get(Integer.class);
        assertTrue(inner.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> inner.add(1), "Empty inner set must be unmodifiable when flag is true");
    }

    @Test
    @DisplayName("dupe throws ConcurrentModificationException when source map is mutated during iteration (unmodifiable=false)")
    void dupeConcurrentModificationMutable() {
        // GIVEN a map that adds a new entry during iteration
        ModifyingMap<Class<?>, Set<String>> source = new ModifyingMap<>(true);
        source.put(String.class, new LinkedHashSet<>(Set.of("a")));
        // WHEN / THEN
        assertThrows(ConcurrentModificationException.class, () -> MapUtilities.dupe(source, false), "Modifying source map during dupe iteration should cause CME");
    }

    @Test
    @DisplayName("dupe throws ConcurrentModificationException when source map is mutated during iteration (unmodifiable=true)")
    void dupeConcurrentModificationUnmodifiable() {
        // GIVEN a map that adds a new entry during iteration
        ModifyingMap<Class<?>, Set<String>> source = new ModifyingMap<>(true);
        source.put(String.class, new LinkedHashSet<>(Set.of("a")));
        // WHEN / THEN
        assertThrows(ConcurrentModificationException.class, () -> MapUtilities.dupe(source, true), "Even with unmodifiable flag, CME should be thrown if source is mutated during iteration");
    }
}
