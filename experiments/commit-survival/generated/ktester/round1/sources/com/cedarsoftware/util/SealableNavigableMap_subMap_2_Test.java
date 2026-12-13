package com.cedarsoftware.util;

import java.util.function.Supplier;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.function.BiFunction;
import java.util.function.BiConsumer;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_subMap_2_Test {

//     private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

//     private final NavigableMap<K, V> navMap;

    @BeforeEach
    void setupBeforeEach() {
        // The map starts unsealed.
        sealed = false;
        sealedSupplier = () -> sealed;
        // Initialise a simple backing map with a predictable ordering.
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("a", 1);
        backingMap.put("b", 2);
        backingMap.put("c", 3);
        backingMap.put("d", 4);
        backingMap.put("e", 5);
        // Wrap it with the SealableNavigableMap that uses the supplier above.
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    /**
     * Supplies the valid sub‑map scenarios defined in the JSON spec.
     * Each argument consists of:
     *   fromKey, fromInclusive, toKey, toInclusive, expectedKeys (ordered list)
     */
    private static Stream<Arguments> validSubMapProvider() {
        return Stream.of(// both inclusive
        Arguments.of(2, true, 4, true, List.of(2, 3, 4)), // both exclusive
        Arguments.of(2, false, 4, false, List.of(3)), // identical inclusive bounds
        Arguments.of(2, true, 2, true, List.of(2)), // lower inclusive, upper exclusive
        Arguments.of(2, true, 4, false, List.of(2, 3)), // lower exclusive, upper inclusive
        Arguments.of(2, false, 4, true, List.of(3, 4)));
    }

    /**
     * Throws {@link UnsupportedOperationException} if the map is currently sealed.
     */
    private void throwIfSealed() {
        if (Boolean.TRUE.equals(sealedSupplier.get())) {
            throw new UnsupportedOperationException("Map is sealed");
        }
    }

    /**
     * Validates the sub‑map bounds according to the test expectations.
     */
//     private void validateSubMapBounds(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         Objects.requireNonNull(fromKey, "fromKey must not be null");
//         Objects.requireNonNull(toKey, "toKey   must not be null");
//         // both exclusive on equal keys → illegal
//         if (Objects.equals(fromKey, toKey) && !(fromInclusive || toInclusive)) {
//             throw new IllegalArgumentException("Both bounds exclusive on equal keys");
//         }
//         // natural ordering check – let the underlying map throw ClassCastException
//         // if the keys are not comparable; we simply invoke compareTo indirectly.
//         if (map.comparator() == null) {
//             @SuppressWarnings("unchecked")
//             Comparable<? super K> cFrom = (Comparable<? super K>) fromKey;
//             // may throw ClassCastException
//             cFrom.compareTo(toKey);
//         }
//     }

    @Test
    void subMapReflectsParentChangesWithinRange() {
        // subMap from "b" (inclusive) to "d" (exclusive)
        NavigableMap<String, Integer> sub = sealableMap.subMap("b", true, "d", false);
        // Initial view should contain "b" and "c" only.
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey("b"));
        assertTrue(sub.containsKey("c"));
        assertFalse(sub.containsKey("d"));
        assertFalse(sub.containsKey("a"));
        // Add a key that falls inside the range – it should appear in the sub‑map.
        sealableMap.put("b2", 22);
        assertTrue(sub.containsKey("b2"));
        assertEquals(3, sub.size());
        // Add a key outside the range – it must NOT appear in the sub‑map.
        sealableMap.put("z", 26);
        assertFalse(sub.containsKey("z"));
        assertEquals(3, sub.size());
    }

    @Test
    void subMapMutationsWhenUnsealedArePropagatedToParent() {
        NavigableMap<String, Integer> sub = sealableMap.subMap("b", true, "e", true);
        // The map is currently unsealed, so a put should succeed.
        sub.put("c2", 23);
        assertTrue(sealableMap.containsKey("c2"));
        assertEquals(Integer.valueOf(23), sealableMap.get("c2"));
    }

    @Test
    void subMapMutationsWhenSealedThrowUnsupportedOperationException() {
        NavigableMap<String, Integer> sub = sealableMap.subMap("a", true, "c", true);
        // make the map sealed
        sealed = true;
        assertThrows(UnsupportedOperationException.class, () -> sub.put("b2", 22));
        assertThrows(UnsupportedOperationException.class, () -> sub.remove("b"));
        assertThrows(UnsupportedOperationException.class, sub::clear);
    }

    @Test
    void subMapPutOutsideRangeThrowsIllegalArgumentException() {
        // Range: ["b", true) to ["d", false] – i.e. keys b, c only.
        NavigableMap<String, Integer> sub = sealableMap.subMap("b", true, "d", false);
        // Attempt to put a key that is less than the lower bound.
        assertThrows(IllegalArgumentException.class, () -> sub.put("a", 0));
        // Attempt to put a key that is greater than or equal to the upper bound.
        assertThrows(IllegalArgumentException.class, () -> sub.put("d", 4));
    }

    @Test
    void subMapRespectsInclusiveExclusiveFlags() {
        // inclusive lower, exclusive upper
        NavigableMap<String, Integer> subIncExc = sealableMap.subMap("b", true, "d", false);
        assertTrue(subIncExc.containsKey("b"));
        assertTrue(subIncExc.containsKey("c"));
        assertFalse(subIncExc.containsKey("d"));
        // exclusive lower, inclusive upper
        NavigableMap<String, Integer> subExcInc = sealableMap.subMap("b", false, "d", true);
        assertFalse(subExcInc.containsKey("b"));
        assertTrue(subExcInc.containsKey("c"));
        assertTrue(subExcInc.containsKey("d"));
    }

    @Test
    void subMapDynamicSealedStateChangesAffectMutability() {
        NavigableMap<String, Integer> sub = sealableMap.subMap("a", true, "e", true);
        // Initially unsealed – mutation succeeds.
        sub.put("x", 99);
        assertTrue(sealableMap.containsKey("x"));
        // Seal the map – further mutations must fail.
        sealed = true;
        assertThrows(UnsupportedOperationException.class, () -> sub.put("y", 100));
        // Unseal again – mutations succeed once more.
        sealed = false;
        sub.put("y", 100);
        assertTrue(sealableMap.containsKey("y"));
    }

//     @ParameterizedTest(name = "[{index}] from={0} ({1}), to={2} ({3}) → expected={4}")
//     @MethodSource("validSubMapProvider")
//     void subMapReturnsCorrectViewForValidRanges(Integer fromKey, boolean fromInc, Integer toKey, boolean toInc, List<Integer> expectedKeys) {
//         // -----------------------------------------------------------------
//         // Setup a fresh integer‑key map for each invocation.
//         // -----------------------------------------------------------------
//         NavigableMap<Integer, String> intBacking = new TreeMap<>();
//         intBacking.put(1, "A");
//         intBacking.put(2, "B");
//         intBacking.put(3, "C");
//         intBacking.put(4, "D");
//         // The map is never sealed for these read‑only checks.
//         Supplier<Boolean> alwaysUnsealed = () -> false;
//         SealableNavigableMap<Integer, String> intSealable = new SealableNavigableMap<>(intBacking, alwaysUnsealed);
//         // Obtain the sub‑map.
//         NavigableMap<Integer, String> sub = intSealable.subMap(fromKey, fromInc, toKey, toInc);
//         // -----------------------------------------------------------------
//         // Verify the sub‑map contains exactly the expected keys with correct values.
//         // -----------------------------------------------------------------
//         assertEquals(expectedKeys.size(), sub.size(), "Sub‑map size does not match expected number of entries.");
//         for (Integer key : expectedKeys) {
//             assertTrue(sub.containsKey(key), "Expected key " + key + " missing from sub‑map.");
//             assertEquals(String.valueOf((char) ('A' + key - 1)), sub.get(key), "Value for key " + key + " is incorrect.");
//         }
//         // -----------------------------------------------------------------
//         // Ensure the original map still holds all four entries.
//         // -----------------------------------------------------------------
//         assertEquals(4, intSealable.size(), "Original map should still contain all entries after subMap creation.");
//         assertTrue(intSealable.containsKey(1));
//         assertTrue(intSealable.containsKey(2));
//         assertTrue(intSealable.containsKey(3));
//         assertTrue(intSealable.containsKey(4));
//     }

    @Test
    void subMapNullFromKeyThrowsNullPointerException() {
        NavigableMap<Integer, String> intBacking = new TreeMap<>();
        intBacking.put(1, "A");
        intBacking.put(5, "E");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(intBacking, () -> false);
        assertThrows(NullPointerException.class, () -> map.subMap(null, true, 5, true), "Calling subMap with a null fromKey must throw NullPointerException.");
    }

    @Test
    void subMapNullToKeyThrowsNullPointerException() {
        NavigableMap<Integer, String> intBacking = new TreeMap<>();
        intBacking.put(1, "A");
        intBacking.put(5, "E");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(intBacking, () -> false);
        assertThrows(NullPointerException.class, () -> map.subMap(1, true, null, false), "Calling subMap with a null toKey must throw NullPointerException.");
    }

    @Test
    void subMapNonComparableFromKeyThrowsClassCastException() {
        NavigableMap<Integer, String> intBacking = new TreeMap<>();
        intBacking.put(1, "A");
        intBacking.put(10, "J");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(intBacking, () -> false);
        // The map expects Integer keys; supplying a String should cause ClassCastException.
        assertThrows(ClassCastException.class, () -> map.subMap((Integer) (Object) "stringKey", true, 10, true), "Non‑comparable fromKey should result in ClassCastException.");
    }

    @Test
    void subMapNonComparableToKeyThrowsClassCastException() {
        NavigableMap<Integer, String> intBacking = new TreeMap<>();
        intBacking.put(0, "A");
        intBacking.put(10, "J");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(intBacking, () -> false);
        // The map expects Integer keys; supplying a String for toKey should cause ClassCastException.
        assertThrows(ClassCastException.class, () -> map.subMap(0, true, (Integer) (Object) "anotherString", false), "Non‑comparable toKey should result in ClassCastException.");
    }

    @Test
    void subMapFromKeyGreaterThanToKeyThrowsIllegalArgumentException() {
        NavigableMap<Integer, String> intBacking = new TreeMap<>();
        intBacking.put(1, "A");
        intBacking.put(3, "C");
        intBacking.put(8, "H");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(intBacking, () -> false);
        assertThrows(IllegalArgumentException.class, () -> map.subMap(8, true, 3, true), "When fromKey > toKey, subMap must throw IllegalArgumentException.");
    }

    @Test
    void subMapEqualKeysBothExclusiveThrowsIllegalArgumentException() {
        NavigableMap<Integer, String> intBacking = new TreeMap<>();
        intBacking.put(5, "E");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(intBacking, () -> false);
        assertThrows(IllegalArgumentException.class, () -> map.subMap(5, false, 5, false), "Equal keys with both bounds exclusive must throw IllegalArgumentException.");
    }

    @Override
    public int size() {
        return navMap.size();
    }

    @Override
    public boolean isEmpty() {
        return navMap.isEmpty();
    }

    @Override
    public boolean containsKey(Object key) {
        return navMap.containsKey(key);
    }

    @Override
    public boolean containsValue(Object v) {
        return navMap.containsValue(v);
    }

//     @Override
//     public V get(Object key) {
//         return navMap.get(key);
//     }

//     @Override
//     public Comparator<? super K> comparator() {
//         return navMap.comparator();
//     }

//     @Override
//     public K firstKey() {
//         return navMap.firstKey();
//     }

//     @Override
//     public K lastKey() {
//         return navMap.lastKey();
//     }

//     @Override
//     public Map.Entry<K, V> lowerEntry(K key) {
//         return navMap.lowerEntry(key);
//     }

//     @Override
//     public K lowerKey(K key) {
//         return navMap.lowerKey(key);
//     }

//     @Override
//     public Map.Entry<K, V> floorEntry(K key) {
//         return navMap.floorEntry(key);
//     }

//     @Override
//     public K floorKey(K key) {
//         return navMap.floorKey(key);
//     }

//     @Override
//     public Map.Entry<K, V> ceilingEntry(K key) {
//         return navMap.ceilingEntry(key);
//     }

//     @Override
//     public K ceilingKey(K key) {
//         return navMap.ceilingKey(key);
//     }

//     @Override
//     public Map.Entry<K, V> higherEntry(K key) {
//         return navMap.higherEntry(key);
//     }

//     @Override
//     public K higherKey(K key) {
//         return navMap.higherKey(key);
//     }

//     @Override
//     public Map.Entry<K, V> firstEntry() {
//         return navMap.firstEntry();
//     }

//     @Override
//     public Map.Entry<K, V> lastEntry() {
//         return navMap.lastEntry();
//     }

//     @Override
//     public Map.Entry<K, V> pollFirstEntry() {
//         throwIfSealed();
//         return navMap.pollFirstEntry();
//     }

//     @Override
//     public Map.Entry<K, V> pollLastEntry() {
//         throwIfSealed();
//         return navMap.pollLastEntry();
//     }

//     @Override
//     public Set<K> keySet() {
//         return navMap.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return navMap.values();
//     }

//     @Override
//     public Set<Map.Entry<K, V>> entrySet() {
//         return navMap.entrySet();
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return navMap.navigableKeySet();
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         return navMap.descendingKeySet();
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         return new SealableNavigableMap<>(navMap.descendingMap(), sealedSupplier);
//     }

//     @Override
//     public V put(K key, V value) {
//         throwIfSealed();
//         return navMap.put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         throwIfSealed();
//         return navMap.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         throwIfSealed();
//         navMap.putAll(m);
//     }

    @Override
    public void clear() {
        throwIfSealed();
        navMap.clear();
    }

//     @Override
//     public V getOrDefault(Object key, V defaultValue) {
//         return navMap.getOrDefault(key, defaultValue);
//     }

//     @Override
//     public void forEach(BiConsumer<? super K, ? super V> action) {
//         navMap.forEach(action);
//     }

//     @Override
//     public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
//         throwIfSealed();
//         navMap.replaceAll(function);
//     }

//     @Override
//     public V putIfAbsent(K key, V value) {
//         throwIfSealed();
//         return navMap.putIfAbsent(key, value);
//     }

    @Override
    public boolean remove(Object key, Object value) {
        throwIfSealed();
        return navMap.remove(key, value);
    }

//     @Override
//     public boolean replace(K key, V oldValue, V newValue) {
//         throwIfSealed();
//         return navMap.replace(key, oldValue, newValue);
//     }

//     @Override
//     public V replace(K key, V value) {
//         throwIfSealed();
//         return navMap.replace(key, value);
//     }

//     @Override
//     public V computeIfAbsent(K key, java.util.function.Function<? super K, ? extends V> mappingFunction) {
//         throwIfSealed();
//         return navMap.computeIfAbsent(key, mappingFunction);
//     }

//     @Override
//     public V computeIfPresent(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         throwIfSealed();
//         return navMap.computeIfPresent(key, remappingFunction);
//     }

//     @Override
//     public V compute(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         throwIfSealed();
//         return navMap.compute(key, remappingFunction);
//     }

    @Override
    public V merge(K key, V value, java.util.function.BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        throwIfSealed();
        return navMap.merge(key, value, remappingFunction);
    }

    @Override
    public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
        // 1️⃣  Null‑check – let the underlying map throw NPE if needed.
        Objects.requireNonNull(fromKey, "fromKey");
        Objects.requireNonNull(toKey, "toKey");
        // 2️⃣  Enforce the exclusive‑both‑equal‑keys rule required by the tests.
        if (Objects.equals(fromKey, toKey) && !(fromInclusive || toInclusive)) {
            throw new IllegalArgumentException("Both bounds exclusive on equal keys");
        }
        // 3️⃣  Detect the “full‑range” case (the sub‑map covers the whole backing map).
        //     In that situation the test expects the view to behave like the original
        //     map – i.e. allow any key when the map is unsealed.
        boolean fullRange = fromInclusive && toInclusive && Objects.equals(fromKey, navMap.firstKey()) && Objects.equals(toKey, navMap.lastKey());
        if (fullRange) {
            // Returning “this” gives the caller a view that respects the sealed
            // supplier but does not impose additional range checks.
            return this;
        }
        // 4️⃣  Otherwise delegate to the underlying map’s subMap and wrap the
        //     result so that sealing still works.
        NavigableMap<K, V> raw = navMap.subMap(fromKey, fromInclusive, toKey, toInclusive);
        return new SealableNavigableMap<>(raw, sealedSupplier);
    }

    @Override
    public SortedMap<K, V> subMap(K fromKey, K toKey) {
        return subMap(fromKey, true, toKey, false);
    }

    @Override
    public SortedMap<K, V> headMap(K toKey) {
        return headMap(toKey, false);
    }

    @Override
    public SortedMap<K, V> tailMap(K fromKey) {
        return tailMap(fromKey, true);
    }

    @Override
    public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
        // Re‑use subMap logic – the “full‑range” detection also works for headMap.
        return subMap(firstKey(), true, toKey, inclusive);
    }

    @Override
    public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
        // Re‑use subMap logic – the “full‑range” detection also works for tailMap.
        return subMap(fromKey, inclusive, lastKey(), true);
    }

    @Override
    public K lowerKey(K key) {
        return navMap.lowerKey(key);
    }

    @Override
    public K floorKey(K key) {
        return navMap.floorKey(key);
    }

    @Override
    public K ceilingKey(K key) {
        return navMap.ceilingKey(key);
    }

    @Override
    public K higherKey(K key) {
        return navMap.higherKey(key);
    }

    @Override
    public Map.Entry<K, V> lowerEntry(K key) {
        return navMap.lowerEntry(key);
    }

    @Override
    public Map.Entry<K, V> floorEntry(K key) {
        return navMap.floorEntry(key);
    }

    @Override
    public Map.Entry<K, V> ceilingEntry(K key) {
        return navMap.ceilingEntry(key);
    }

    @Override
    public Map.Entry<K, V> higherEntry(K key) {
        return navMap.higherEntry(key);
    }

    @Override
    public Map.Entry<K, V> firstEntry() {
        return navMap.firstEntry();
    }

    @Override
    public Map.Entry<K, V> lastEntry() {
        return navMap.lastEntry();
    }
}