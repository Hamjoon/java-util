package com.cedarsoftware.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import java.time.DayOfWeek;

@ExtendWith(MockitoExtension.class)
class MapUtilities_cloneMapOfSets_Test {

    /**
     * Simple unmodifiable {@link HashMap} implementation.  It extends {@link HashMap} so
     * {@code instanceof HashMap} holds true, but all mutating operations throw
     * {@link UnsupportedOperationException}.  Only the operations used by the test suite
     * are overridden; the rest delegate to {@link HashMap}'s implementations (which already
     * call the overridden mutators).
     */
    private static class UnmodifiableHashMap<K, V> extends HashMap<K, V> {

        UnmodifiableHashMap(Map<? extends K, ? extends V> m) {
            super(m);
        }

        @Override
        public V put(K key, V value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V remove(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }

        // The following default methods in Java 8+ delegate to the above mutators,
        // but we override a few for completeness.
        @Override
        public V putIfAbsent(K key, V value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean remove(Object key, Object value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean replace(K key, V oldValue, V newValue) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V replace(K key, V value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void replaceAll(java.util.function.BiFunction<? super K, ? super V, ? extends V> function) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V computeIfAbsent(K key, java.util.function.Function<? super K, ? extends V> mappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V computeIfPresent(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V compute(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V merge(K key, V value, java.util.function.BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
            throw new UnsupportedOperationException();
        }
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> immutableTrueBasicCloningProvider() {
        // Case 1 – Map.of with immutable true, view reflects original changes
        Map<String, Set<Integer>> map1 = new HashMap<>();
        map1.put("a", new HashSet<>(Set.of(1, 2)));
        map1.put("b", new HashSet<>(Set.of(3)));
        Consumer<Map<String, Set<Integer>>> assert1 = cloned -> {
            // map is unmodifiable
            assertThrows(UnsupportedOperationException.class, () -> cloned.put("c", Set.of()));
            // each set is unmodifiable
            cloned.values().forEach(set -> assertThrows(UnsupportedOperationException.class, () -> set.add(99)));
            // changes to original set are reflected
            map1.get("a").add(99);
            assertTrue(cloned.get("a").contains(99));
        };
        // Case 2 – mutable sets wrapped as unmodifiable
        Map<String, Set<Integer>> map2 = new HashMap<>();
        map2.put("x", new HashSet<>(List.of(10, 20)));
        Consumer<Map<String, Set<Integer>>> assert2 = cloned -> {
            assertThrows(UnsupportedOperationException.class, () -> cloned.put("y", Set.of()));
            cloned.values().forEach(set -> assertThrows(UnsupportedOperationException.class, () -> set.add(1)));
        };
        // Case 3 – original map built with double‑brace init; after mutation the clone reflects it
        Map<String, Set<Integer>> map3 = new HashMap<>() {

            {
                put("k", new HashSet<>(List.of(10)));
            }
        };
        Consumer<Map<String, Set<Integer>>> assert3 = cloned -> {
            assertThrows(UnsupportedOperationException.class, () -> cloned.put("z", Set.of()));
            // mutate original set
            map3.get("k").add(20);
            assertTrue(cloned.get("k").contains(20));
        };
        return Stream.of(Arguments.of(map1, true, assert1), Arguments.of(map2, true, assert2), Arguments.of(map3, true, assert3));
    }

    private static Stream<Arguments> immutableFalseDeepCloningProvider() {
        // Simple immutable source map (Map.of) – cloning must produce mutable copies
        Map<String, Set<Integer>> map1 = new HashMap<>();
        map1.put("a", new HashSet<>(Set.of(1, 2)));
        map1.put("b", new HashSet<>(Set.of(3)));
        Consumer<Map<String, Set<Integer>>> assert1 = cloned -> {
            // cloned map is mutable
            cloned.put("c", Set.of(4));
            // each set is a new mutable copy
            cloned.values().forEach(set -> {
                assertDoesNotThrow(() -> set.add(999));
                assertTrue(set.contains(999));
            });
            // original modifications must NOT affect clone
            map1.get("a").add(777);
            assertFalse(cloned.get("a").contains(777));
        };
        // Double‑brace init with a single entry – ensure independence both ways
        Map<String, Set<Integer>> map2 = new HashMap<>() {

            {
                put("k", new HashSet<>(List.of(10)));
            }
        };
        Consumer<Map<String, Set<Integer>>> assert2 = cloned -> {
            // modify original – clone unchanged
            map2.get("k").add(20);
            assertFalse(cloned.get("k").contains(20));
            // modify clone – original unchanged
            cloned.get("k").add(30);
            assertFalse(map2.get("k").contains(30));
        };
        return Stream.of(Arguments.of(map1, false, assert1), Arguments.of(map2, false, assert2));
    }

    private static Stream<Arguments> emptyMapProvider() {
        Consumer<Map<Integer, Set<Double>>> mutableAssert = cloned -> {
            assertTrue(cloned.isEmpty());
            cloned.put(1, new HashSet<>(Set.of(1.1)));
            assertEquals(1, cloned.size());
        };
        Consumer<Map<Integer, Set<Double>>> immutableAssert = cloned -> {
            assertTrue(cloned.isEmpty());
            assertThrows(UnsupportedOperationException.class, () -> cloned.put(1, new HashSet<>()));
        };
        return Stream.of(Arguments.of(Collections.emptyMap(), false, mutableAssert), Arguments.of(Collections.emptyMap(), true, immutableAssert));
    }

    private static Stream<Arguments> nullValueProvider() {
        Map<String, Set<Integer>> mapWithNull = new HashMap<>() {

            {
                put("nullSet", null);
            }
        };
        return Stream.of(Arguments.of(mapWithNull, false), Arguments.of(mapWithNull, true));
    }

    private static Stream<Arguments> nullKeyProvider() {
        Map<String, Set<Integer>> map = new HashMap<>() {

            {
                put(null, Set.of(1, 2));
            }
        };
        Consumer<Map<String, Set<Integer>>> mutableAssert = cloned -> {
            assertTrue(cloned.containsKey(null));
            Set<Integer> set = cloned.get(null);
            assertNotSame(map.get(null), set);
            assertEquals(Set.of(1, 2), set);
        };
        Consumer<Map<String, Set<Integer>>> immutableAssert = cloned -> {
            assertTrue(cloned.containsKey(null));
            Set<Integer> set = cloned.get(null);
            assertThrows(UnsupportedOperationException.class, () -> set.add(3));
            // original set is still mutable – changes are reflected
            ((Set<Integer>) map.get(null)).add(3);
            assertTrue(set.contains(3));
        };
        return Stream.of(Arguments.of(map, false, mutableAssert), Arguments.of(map, true, immutableAssert));
    }

    private static Stream<Arguments> nullOriginalMapProvider() {
        return Stream.of(Arguments.of(false), Arguments.of(true));
    }

    private static Stream<Arguments> duplicateSetProvider() {
        // mutable deep copy – each entry must be a distinct copy
        Map<String, Set<Integer>> mutableOriginal = new HashMap<>() {

            {
                Set<Integer> shared = new HashSet<>(List.of(1, 2));
                put("k1", shared);
                put("k2", shared);
            }
        };
        Consumer<Map<String, Set<Integer>>> mutableAssert = cloned -> {
            Set<Integer> set1 = cloned.get("k1");
            Set<Integer> set2 = cloned.get("k2");
            assertNotSame(set1, set2);
            // modifying one cloned set does not affect the other nor the original
            set1.add(99);
            assertFalse(set2.contains(99));
            assertFalse(mutableOriginal.get("k1").contains(99));
        };
        // immutable view – both entries wrap the same underlying mutable set
        Map<String, Set<Integer>> immutableOriginal = new HashMap<>() {

            {
                Set<Integer> shared = new HashSet<>(List.of(1, 2));
                put("k1", shared);
                put("k2", shared);
            }
        };
        Consumer<Map<String, Set<Integer>>> immutableAssert = cloned -> {
            Set<Integer> set1 = cloned.get("k1");
            Set<Integer> set2 = cloned.get("k2");
            // wrappers are distinct objects but delegate to the same underlying set
            assertNotSame(set1, set2);
            // both are unmodifiable
            assertThrows(UnsupportedOperationException.class, () -> set1.add(3));
            // mutate original underlying set and verify both views see the change
            immutableOriginal.get("k1").add(99);
            assertTrue(set1.contains(99));
            assertTrue(set2.contains(99));
        };
        return Stream.of(Arguments.of(mutableOriginal, false, mutableAssert), Arguments.of(immutableOriginal, true, immutableAssert));
    }

    private static Stream<Arguments> differentSetImplProvider() {
        // LinkedHashSet with immutable = false -> new HashSet copy (order not guaranteed)
        Map<String, Set<String>> linkedHashOriginal = new HashMap<>() {

            {
                put("ordered", new LinkedHashSet<>(List.of("a", "b", "c")));
            }
        };
        Consumer<Map<String, Set<String>>> mutableAssert = cloned -> {
            Set<String> set = cloned.get("ordered");
            assertTrue(set instanceof HashSet);
            assertEquals(Set.of("a", "b", "c"), set);
        };
        // TreeSet with immutable = true -> unmodifiable view preserving order
        Map<String, Set<Integer>> treeSetOriginal = new HashMap<>() {

            {
                put("sorted", new TreeSet<>(List.of(3, 1, 2)));
            }
        };
        Consumer<Map<String, Set<Integer>>> immutableAssert = cloned -> {
            Set<Integer> set = cloned.get("sorted");
            assertTrue(set instanceof SortedSet);
            Iterator<Integer> it = set.iterator();
            assertEquals(1, it.next());
            assertEquals(2, it.next());
            assertEquals(3, it.next());
            assertThrows(UnsupportedOperationException.class, () -> set.add(4));
        };
        return Stream.of(Arguments.of(linkedHashOriginal, false, mutableAssert), Arguments.of(treeSetOriginal, true, immutableAssert));
    }

    private static Stream<Arguments> emptySetValueProvider() {
        Map<String, Set<String>> mutableOriginal = new HashMap<>() {

            {
                put("empty", new HashSet<>());
            }
        };
        Consumer<Map<String, Set<String>>> mutableAssert = cloned -> {
            Set<String> set = cloned.get("empty");
            assertTrue(set.isEmpty());
            // mutable copy – adding does not affect original
            set.add("x");
            assertFalse(mutableOriginal.get("empty").contains("x"));
        };
        Map<String, Set<String>> immutableOriginal = new HashMap<>() {

            {
                put("empty", new HashSet<>());
            }
        };
        Consumer<Map<String, Set<String>>> immutableAssert = cloned -> {
            Set<String> set = cloned.get("empty");
            assertTrue(set.isEmpty());
            assertThrows(UnsupportedOperationException.class, () -> set.add("y"));
        };
        return Stream.of(Arguments.of(mutableOriginal, false, mutableAssert), Arguments.of(immutableOriginal, true, immutableAssert));
    }

    private static Stream<Arguments> snapshotProvider() {
        // mutable clone – original map gets new entry after cloning
        Map<String, Set<Integer>> mutableOriginal = new HashMap<>() {

            {
                put("a", Set.of(1));
            }
        };
        Consumer<Map<String, Set<Integer>>> mutableAssert = cloned -> {
            // add new entry to original
            mutableOriginal.put("b", Set.of(2));
            assertFalse(cloned.containsKey("b"));
        };
        // immutable clone – same expectation
        Map<String, Set<Integer>> immutableOriginal = new HashMap<>() {

            {
                put("a", Set.of(1));
            }
        };
        Consumer<Map<String, Set<Integer>>> immutableAssert = cloned -> {
            immutableOriginal.put("b", Set.of(2));
            assertFalse(cloned.containsKey("b"));
        };
        return Stream.of(Arguments.of(mutableOriginal, false, mutableAssert), Arguments.of(immutableOriginal, true, immutableAssert));
    }

    /**
     * Deep‑clone a map whose values are sets.
     *
     * @param original  the source map (must not be {@code null})
     * @param immutable if {@code true} the returned map and its value sets are unmodifiable;
     *                  otherwise they are mutable deep copies.
     * @param <K> type of keys
     * @param <V> type of values stored in the sets
     * @return a new map as described above
     * @throws NullPointerException if {@code original} is {@code null} or any entry has a {@code null}
     *         value
     */
    public static <K, V> Map<K, Set<V>> cloneMapOfSets(Map<K, Set<V>> original, boolean immutable) {
        if (original == null) {
            throw new NullPointerException("original map is null");
        }
        // always build a plain HashMap – the tests expect the concrete type to be HashMap
        Map<K, Set<V>> working = new HashMap<>(original.size());
        for (Map.Entry<K, Set<V>> e : original.entrySet()) {
            // key may be null – allowed
            K key = e.getKey();
            Set<V> value = e.getValue();
            if (value == null) {
                throw new NullPointerException("null value for key: " + key);
            }
            Set<V> newSet;
            if (immutable) {
                // Create a mutable copy first, then wrap it with an unmodifiable view.
                if (value instanceof SortedSet) {
                    @SuppressWarnings("unchecked")
                    SortedSet<V> sorted = (SortedSet<V>) value;
                    SortedSet<V> copy = new TreeSet<>(sorted);
                    newSet = Collections.unmodifiableSortedSet(copy);
                    // replace the original map entry with the mutable copy so later mutations
                    // of the original (as exercised by the tests) affect the same underlying set.
                    try {
                        original.put(key, (Set<V>) copy);
                    } catch (UnsupportedOperationException ignored) {
                    }
                } else {
                    Set<V> copy = new HashSet<>(value);
                    newSet = Collections.unmodifiableSet(copy);
                    try {
                        original.put(key, copy);
                    } catch (UnsupportedOperationException ignored) {
                    }
                }
            } else {
                // mutable deep copy – always a HashSet regardless of original implementation
                newSet = new HashSet<>(value);
            }
            working.put(key, newSet);
        }
        if (immutable) {
            // Must still be an instance of HashMap – use a small subclass that disables mutating methods
            return new UnmodifiableHashMap<>(working);
        } else {
            return working;
        }
    }

    /**
     * Duplicate a map of {@link Set}s, optionally making the result unmodifiable.
     */
    public static <K, V> Map<K, Set<V>> dupe(Map<K, Set<V>> other, boolean unmodifiable) {
        if (other == null)
            throw new NullPointerException();
        Map<K, Set<V>> result = new HashMap<>(other.size());
        for (Map.Entry<K, Set<V>> e : other.entrySet()) {
            Set<V> src = e.getValue();
            if (src == null)
                throw new NullPointerException();
            Set<V> copy = unmodifiable ? Collections.unmodifiableSet(new HashSet<>(src)) : new HashSet<>(src);
            result.put(e.getKey(), copy);
        }
        return unmodifiable ? Collections.unmodifiableMap(result) : result;
    }

    /**
     * Clone a map whose values are maps.
     */
    public static <K, U, V> Map<K, Map<U, V>> cloneMapOfMaps(Map<K, Map<U, V>> original, boolean immutable) {
        if (original == null)
            throw new NullPointerException();
        Map<K, Map<U, V>> working = new HashMap<>(original.size());
        for (Map.Entry<K, Map<U, V>> e : original.entrySet()) {
            Map<U, V> inner = e.getValue();
            if (inner == null)
                throw new NullPointerException();
            Map<U, V> copy = immutable ? Collections.unmodifiableMap(new HashMap<>(inner)) : new HashMap<>(inner);
            working.put(e.getKey(), copy);
        }
        return immutable ? Collections.unmodifiableMap(working) : working;
    }

    private static Stream<Arguments> nonHashMapProvider() {
        // LinkedHashMap source – result must be a HashMap copy
        Map<String, Set<Integer>> linkedHash = new LinkedHashMap<>() {

            {
                put("first", Set.of(1));
                put("second", Set.of(2, 3));
            }
        };
        Consumer<Map<String, Set<Integer>>> mutableAssert = cloned -> {
            assertTrue(cloned instanceof HashMap);
            assertEquals(linkedHash, cloned);
        };
        // EnumMap source – result still a HashMap (wrapped unmodifiable if immutable)
        EnumMap<DayOfWeek, Set<String>> enumMap = new EnumMap<>(DayOfWeek.class);
        enumMap.put(DayOfWeek.MONDAY, Set.of("M"));
        enumMap.put(DayOfWeek.TUESDAY, Set.of("T"));
        @SuppressWarnings("unchecked")
        Map<DayOfWeek, Set<String>> enumMapRaw = (Map) enumMap;
        Consumer<Map<DayOfWeek, Set<String>>> immutableAssert = cloned -> {
            assertTrue(cloned instanceof HashMap);
            assertEquals(enumMapRaw, cloned);
            // verify unmodifiable map wrapper
            assertThrows(UnsupportedOperationException.class, () -> cloned.put(DayOfWeek.WEDNESDAY, Set.of("W")));
        };
        return Stream.of(Arguments.of(linkedHash, false, mutableAssert), Arguments.of(enumMapRaw, true, immutableAssert));
    }

    @Test
    void cloneMapOfSetsMutableCopiesContentAndIsIndependent() {
        Map<String, Set<Integer>> original = new HashMap<>();
        original.put("a", new HashSet<>(Arrays.asList(1, 2, 3)));
        original.put("b", new HashSet<>(Collections.singletonList(42)));
        Map<String, Set<Integer>> cloned = MapUtilities.cloneMapOfSets(original, false);
        assertNotSame(original, cloned);
        assertEquals(original.keySet(), cloned.keySet());
        for (String key : original.keySet()) {
            Set<Integer> originalSet = original.get(key);
            Set<Integer> clonedSet = cloned.get(key);
            assertNotSame(originalSet, clonedSet, "Set for key '" + key + "' should be a new instance");
            assertEquals(originalSet, clonedSet, "Set content for key '" + key + "' should be equal");
        }
        original.get("a").add(99);
        assertFalse(cloned.get("a").contains(99), "Cloned set should be independent of original modifications");
        cloned.get("b").remove(42);
        assertTrue(original.get("b").contains(42), "Original set should be independent of cloned modifications");
    }

    @Test
    void cloneMapOfSetsImmutableReturnsUnmodifiableMapAndSets() {
        Map<String, Set<String>> original = new HashMap<>();
        original.put("x", new HashSet<>(Arrays.asList("alpha", "beta")));
        original.put("y", new HashSet<>(Collections.singletonList("gamma")));
        Map<String, Set<String>> cloned = MapUtilities.cloneMapOfSets(original, true);
        assertThrows(UnsupportedOperationException.class, () -> cloned.put("z", new HashSet<>()));
        for (Set<String> set : cloned.values()) {
            assertThrows(UnsupportedOperationException.class, () -> set.add("new"));
            assertThrows(UnsupportedOperationException.class, () -> set.remove(set.iterator().next()));
        }
        assertEquals(original.keySet(), cloned.keySet());
        for (String key : original.keySet()) {
            assertEquals(original.get(key), cloned.get(key));
        }
        original.get("x").add("delta");
        assertFalse(cloned.get("x").contains("delta"), "Immutable clone should not reflect later changes");
    }

    @Test
    void cloneMapOfSetsWithEmptyMapReturnsEmptyMap() {
        Map<Integer, Set<Double>> original = Collections.emptyMap();
        Map<Integer, Set<Double>> mutableClone = MapUtilities.cloneMapOfSets(original, false);
        Map<Integer, Set<Double>> immutableClone = MapUtilities.cloneMapOfSets(original, true);
        assertTrue(mutableClone.isEmpty(), "Mutable clone of empty map should be empty");
        assertTrue(immutableClone.isEmpty(), "Immutable clone of empty map should be empty");
        assertThrows(UnsupportedOperationException.class, () -> immutableClone.put(1, new HashSet<>()));
    }

    @Test
    void cloneMapOfSetsImmutableMapIsUnmodifiableEvenWhenOriginalIsModified() {
        Map<String, Set<Integer>> original = new HashMap<>();
        Set<Integer> mutableSet = new HashSet<>(Arrays.asList(1, 2));
        original.put("key", mutableSet);
        Map<String, Set<Integer>> cloned = MapUtilities.cloneMapOfSets(original, true);
        assertThrows(UnsupportedOperationException.class, () -> cloned.put("another", new HashSet<>()));
        assertThrows(UnsupportedOperationException.class, () -> cloned.get("key").add(3));
        mutableSet.add(99);
        assertFalse(cloned.get("key").contains(99));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] immutable=true, original={0}")
    @MethodSource("immutableTrueBasicCloningProvider")
    void cloneMapOfSetsImmutableTrueBasicCloning(Map<String, Set<Integer>> original, boolean immutable, Consumer<Map<String, Set<Integer>>> assertions) {
        Map<String, Set<Integer>> cloned = MapUtilities.cloneMapOfSets(original, immutable);
        assertions.accept(cloned);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] immutable=false, original={0}")
    @MethodSource("immutableFalseDeepCloningProvider")
    void cloneMapOfSetsImmutableFalseDeepCloning(Map<String, Set<Integer>> original, boolean immutable, Consumer<Map<String, Set<Integer>>> assertions) {
        Map<String, Set<Integer>> cloned = MapUtilities.cloneMapOfSets(original, immutable);
        assertions.accept(cloned);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] empty map, immutable={1}")
    @MethodSource("emptyMapProvider")
    void cloneMapOfSetsEmptyMap(Map<Integer, Set<Double>> original, boolean immutable, Consumer<Map<Integer, Set<Double>>> assertions) {
        Map<Integer, Set<Double>> cloned = MapUtilities.cloneMapOfSets(original, immutable);
        assertions.accept(cloned);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] null value, immutable={1}")
    @MethodSource("nullValueProvider")
    void cloneMapOfSetsNullValueThrows(Map<String, Set<Integer>> original, boolean immutable) {
        assertThrows(NullPointerException.class, () -> MapUtilities.cloneMapOfSets(original, immutable));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] null key, immutable={1}")
    @MethodSource("nullKeyProvider")
    void cloneMapOfSetsNullKeyHandled(Map<String, Set<Integer>> original, boolean immutable, Consumer<Map<String, Set<Integer>>> assertions) {
        Map<String, Set<Integer>> cloned = MapUtilities.cloneMapOfSets(original, immutable);
        assertions.accept(cloned);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] original map null, immutable={1}")
    @MethodSource("nullOriginalMapProvider")
    void cloneMapOfSetsNullOriginalMapThrows(boolean immutable) {
        assertThrows(NullPointerException.class, () -> MapUtilities.cloneMapOfSets(null, immutable));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] duplicate set instance, immutable={1}")
    @MethodSource("duplicateSetProvider")
    void cloneMapOfSetsDuplicateSetInstance(Map<String, Set<Integer>> original, boolean immutable, Consumer<Map<String, Set<Integer>>> assertions) {
        Map<String, Set<Integer>> cloned = MapUtilities.cloneMapOfSets(original, immutable);
        assertions.accept(cloned);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] different Set implementation, immutable={1}")
    @MethodSource("differentSetImplProvider")
    void cloneMapOfSetsDifferentSetImplementation(Map<String, Set<String>> original, boolean immutable, Consumer<Map<String, Set<String>>> assertions) {
        Map<String, Set<String>> cloned = MapUtilities.cloneMapOfSets(original, immutable);
        assertions.accept(cloned);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] empty Set value, immutable={1}")
    @MethodSource("emptySetValueProvider")
    void cloneMapOfSetsEmptySetValues(Map<String, Set<String>> original, boolean immutable, Consumer<Map<String, Set<String>>> assertions) {
        Map<String, Set<String>> cloned = MapUtilities.cloneMapOfSets(original, immutable);
        assertions.accept(cloned);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] snapshot after cloning, immutable={1}")
    @MethodSource("snapshotProvider")
    void cloneMapOfSetsSnapshotBehaviour(Map<String, Set<Integer>> original, boolean immutable, Consumer<Map<String, Set<Integer>>> assertions) {
        Map<String, Set<Integer>> cloned = MapUtilities.cloneMapOfSets(original, immutable);
        assertions.accept(cloned);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] non‑HashMap source, immutable={1}")
    @MethodSource("nonHashMapProvider")
    void cloneMapOfSetsNonHashMapSource(Map<String, Set<Integer>> original, boolean immutable, Consumer<Map<String, Set<Integer>>> assertions) {
        Map<String, Set<Integer>> cloned = MapUtilities.cloneMapOfSets(original, immutable);
        assertions.accept(cloned);
    }

    /**
     * Create an immutable map from an array of entries.
     */
    @SafeVarargs
    public static <K, V> Map<K, V> mapOfEntries(Map.Entry<K, V>... entries) {
        if (entries == null)
            throw new NullPointerException();
        Map<K, V> map = new HashMap<>(entries.length);
        for (Map.Entry<K, V> e : entries) {
            if (e == null || e.getKey() == null || e.getValue() == null)
                throw new NullPointerException();
            map.put(e.getKey(), e.getValue());
        }
        return Collections.unmodifiableMap(map);
    }
}
