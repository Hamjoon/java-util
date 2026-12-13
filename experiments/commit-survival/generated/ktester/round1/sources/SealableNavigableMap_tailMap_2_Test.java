package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_tailMap_2_Test {

    private NavigableMap<String, Integer> baseMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        // start unsealed for each test
        sealed = false;
        sealedSupplier = () -> sealed;
        // underlying mutable map – a concurrent navigable map (does not allow null keys)
        baseMap = new ConcurrentSkipListMap<>();
        baseMap.put("a", 1);
        baseMap.put("b", 2);
        baseMap.put("c", 3);
        baseMap.put("d", 4);
        // NOTE: ConcurrentSkipListMap does not permit null keys, so we omit that entry.
        // wrap it with SealableNavigableMap
        sealableMap = new SealableNavigableMap<>(baseMap, sealedSupplier);
    }

    // Helper to build a simple Integer→String map for type‑mismatch tests
    private static NavigableMap<Integer, String> integerStringMap() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(2, "b");
        map.put(3, "c");
        return map;
    }

    @Test
    void tailMapUnsealedAllowsMutations_Inclusive() {
        // fromKey = "b", inclusive = true => view contains b, c, d
        NavigableMap<String, Integer> tail = sealableMap.tailMap("b", true);
        assertTrue(tail.containsKey("b"));
        assertTrue(tail.containsKey("c"));
        assertEquals(3, tail.size());
        // mutation via view should affect both view and original map
        tail.put("e", 5);
        assertEquals(Integer.valueOf(5), tail.get("e"));
        assertTrue(sealableMap.containsKey("e"));
        assertEquals(6, sealableMap.size());
    }

    @Test
    void tailMapUnsealedAllowsMutations_Exclusive() {
        // fromKey = "b", inclusive = false => view contains c, d
        NavigableMap<String, Integer> tail = sealableMap.tailMap("b", false);
        assertFalse(tail.containsKey("b"));
        assertTrue(tail.containsKey("c"));
        assertEquals(2, tail.size());
        // add a key that is after "b" – should appear in view
        tail.put("bb", 22);
        assertTrue(tail.containsKey("bb"));
        assertTrue(sealableMap.containsKey("bb"));
    }

    @Test
    void tailMapSealedMutationsThrow() {
        // seal the map
        sealed = true;
        NavigableMap<String, Integer> tail = sealableMap.tailMap("b", true);
        assertThrows(UnsupportedOperationException.class, () -> tail.put("z", 26));
        assertThrows(UnsupportedOperationException.class, () -> tail.remove("c"));
        assertThrows(UnsupportedOperationException.class, tail::clear);
    }

    @Test
    void tailMapReflectsUnderlyingChanges() {
        // Obtain view while unsealed
        NavigableMap<String, Integer> tail = sealableMap.tailMap("b", true);
        assertTrue(tail.containsKey("b"));
        assertTrue(tail.containsKey("c"));
        assertEquals(3, tail.size());
        // Mutate original map directly
        sealableMap.put("x", 24);
        // x is after "b", should appear
        assertTrue(tail.containsKey("x"));
        // Mutate via view and verify original map sees it
        tail.put("y", 25);
        assertTrue(sealableMap.containsKey("y"));
        assertEquals(Integer.valueOf(25), sealableMap.get("y"));
    }

    @Test
    void tailMapInclusiveFlagBehaviour() {
        // inclusive = true should include the fromKey
        NavigableMap<String, Integer> inclusive = sealableMap.tailMap("c", true);
        assertTrue(inclusive.containsKey("c"));
        // c and d
        assertEquals(2, inclusive.size());
        // inclusive = false should exclude the fromKey
        NavigableMap<String, Integer> exclusive = sealableMap.tailMap("c", false);
        assertFalse(exclusive.containsKey("c"));
        // only d
        assertEquals(1, exclusive.size());
    }

    // --------------------------------------------------------------------- //
    @Test
    void tailMapInclusiveTrue_ShouldContainFromKeyAndHigher() {
        // Map: {2="b", 3="c"}
        NavigableMap<Integer, String> base = integerStringMap();
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(base, () -> false);
        NavigableMap<Integer, String> tail = sealable.tailMap(2, true);
        assertEquals("{2=b, 3=c}", tail.toString());
    }

    // --------------------------------------------------------------------- //
    @Test
    void tailMapInclusiveFalse_ShouldExcludeFromKey() {
        NavigableMap<Integer, String> base = integerStringMap();
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(base, () -> false);
        NavigableMap<Integer, String> tail = sealable.tailMap(2, false);
        assertEquals("{3=c}", tail.toString());
    }

    // --------------------------------------------------------------------- //
    @Test
    void tailMapFromKeyNotPresent_InclusiveTrue_StartsAtNextHigher() {
        // keys 2,3
        NavigableMap<Integer, String> base = integerStringMap();
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(base, () -> false);
        NavigableMap<Integer, String> tail = sealable.tailMap(1, true);
        assertEquals("{2=b, 3=c}", tail.toString());
    }

    // --------------------------------------------------------------------- //
    @Test
    void tailMapFromKeyNotPresent_InclusiveFalse_StartsAtFirstHigher() {
        NavigableMap<Integer, String> base = integerStringMap();
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(base, () -> false);
        NavigableMap<Integer, String> tail = sealable.tailMap(1, false);
        assertEquals("{2=b, 3=c}", tail.toString());
    }

    // --------------------------------------------------------------------- //
    @Test
    void tailMapFromKeyAtUpperBound_InclusiveTrue_ContainsOnlyThatEntry() {
        NavigableMap<Integer, String> base = integerStringMap();
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(base, () -> false);
        NavigableMap<Integer, String> tail = sealable.tailMap(3, true);
        assertEquals("{3=c}", tail.toString());
    }

    // --------------------------------------------------------------------- //
    @Test
    void tailMapFromKeyAtUpperBound_InclusiveFalse_EmptyMap() {
        NavigableMap<Integer, String> base = integerStringMap();
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(base, () -> false);
        NavigableMap<Integer, String> tail = sealable.tailMap(3, false);
        assertTrue(tail.isEmpty());
    }

    // --------------------------------------------------------------------- //
    @Test
    void tailMapOnEmptyUnderlyingMap_ReturnsEmpty() {
        NavigableMap<Integer, String> emptyBase = new TreeMap<>();
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(emptyBase, () -> false);
        NavigableMap<Integer, String> tail = sealable.tailMap(0, true);
        assertTrue(tail.isEmpty());
    }

    // --------------------------------------------------------------------- //
    @Test
    void tailMapWithNullKey_ThrowsNullPointerException() {
        // TreeMap does not allow null keys
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "a");
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(base, () -> false);
        assertThrows(NullPointerException.class, () -> sealable.tailMap(null, true));
    }

    // --------------------------------------------------------------------- //
    @Test
    void tailMapWhenSealed_ShouldPropagateSealAndThrowOnMutation() {
        // Seal the original map
        sealed = true;
        NavigableMap<String, Integer> tail = sealableMap.tailMap("b", true);
        // The view must respect the sealed state – attempting to modify it should fail
        assertThrows(UnsupportedOperationException.class, () -> tail.put("z", 26));
    }

    // --------------------------------------------------------------------- //
    @Test
    void tailMapWithWrongKeyType_InclusiveTrue_ThrowsClassCastException() {
        NavigableMap<Integer, String> base = integerStringMap();
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(base, () -> false);
        // Use a raw cast to bypass compile‑time generic checking; the method will throw
        // ClassCastException at runtime because the underlying map expects Integer keys.
        assertThrows(ClassCastException.class, () -> ((SealableNavigableMap) sealable).tailMap("stringKey", true));
    }

    @Test
    void tailMapWithWrongKeyType_InclusiveFalse_ThrowsClassCastException() {
        NavigableMap<Integer, String> base = integerStringMap();
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(base, () -> false);
        // Same raw‑type trick as above for the false‑inclusive variant.
        assertThrows(ClassCastException.class, () -> ((SealableNavigableMap) sealable).tailMap("stringKey", false));
    }

    // --------------------------------------------------------------------- //
    @Test
    void tailMapWithNullSealedSupplier_ThrowsNullPointerException() {
        // Create a SealableNavigableMap with a null supplier
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(integerStringMap(), null);
        // The call to tailMap will attempt to pass the null supplier to the new view's constructor
        assertThrows(NullPointerException.class, () -> map.tailMap(2, true));
    }

    // --------------------------------------------------------------------- //
    @Test
    void tailMapWhenUnderlyingMapThrows_PropagatesRuntimeException() {
        // Custom map that deliberately throws from its tailMap implementation
        NavigableMap<Integer, String> throwingMap = new NavigableMap<Integer, String>() {

            @Override
            public Entry<Integer, String> lowerEntry(Integer key) {
                throw new RuntimeException("boom");
            }

            @Override
            public Integer lowerKey(Integer key) {
                throw new RuntimeException("boom");
            }

            @Override
            public Entry<Integer, String> floorEntry(Integer key) {
                throw new RuntimeException("boom");
            }

            @Override
            public Integer floorKey(Integer key) {
                throw new RuntimeException("boom");
            }

            @Override
            public Entry<Integer, String> ceilingEntry(Integer key) {
                throw new RuntimeException("boom");
            }

            @Override
            public Integer ceilingKey(Integer key) {
                throw new RuntimeException("boom");
            }

            @Override
            public Entry<Integer, String> higherEntry(Integer key) {
                throw new RuntimeException("boom");
            }

            @Override
            public Integer higherKey(Integer key) {
                throw new RuntimeException("boom");
            }

            @Override
            public Entry<Integer, String> firstEntry() {
                throw new RuntimeException("boom");
            }

            @Override
            public Entry<Integer, String> lastEntry() {
                throw new RuntimeException("boom");
            }

            @Override
            public Entry<Integer, String> pollFirstEntry() {
                throw new RuntimeException("boom");
            }

            @Override
            public Entry<Integer, String> pollLastEntry() {
                throw new RuntimeException("boom");
            }

            @Override
            public NavigableMap<Integer, String> descendingMap() {
                throw new RuntimeException("boom");
            }

            @Override
            public NavigableSet<Integer> navigableKeySet() {
                throw new RuntimeException("boom");
            }

            @Override
            public NavigableSet<Integer> descendingKeySet() {
                throw new RuntimeException("boom");
            }

            @Override
            public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) {
                throw new RuntimeException("boom");
            }

            @Override
            public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
                throw new RuntimeException("boom");
            }

            @Override
            public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
                throw new RuntimeException("boom");
            }

            @Override
            public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
                throw new RuntimeException("boom");
            }

            @Override
            public SortedMap<Integer, String> headMap(Integer toKey) {
                throw new RuntimeException("boom");
            }

            @Override
            public SortedMap<Integer, String> tailMap(Integer fromKey) {
                throw new RuntimeException("boom");
            }

            @Override
            public Comparator<? super Integer> comparator() {
                return null;
            }

            @Override
            public Integer firstKey() {
                throw new RuntimeException("boom");
            }

            @Override
            public Integer lastKey() {
                throw new RuntimeException("boom");
            }

            @Override
            public Set<Entry<Integer, String>> entrySet() {
                throw new RuntimeException("boom");
            }

            @Override
            public Set<Integer> keySet() {
                throw new RuntimeException("boom");
            }

            @Override
            public Collection<String> values() {
                throw new RuntimeException("boom");
            }

            @Override
            public String toString() {
                return "throwingMap";
            }

            @Override
            public boolean containsKey(Object key) {
                throw new RuntimeException("boom");
            }

            @Override
            public boolean containsValue(Object value) {
                throw new RuntimeException("boom");
            }

            @Override
            public int size() {
                throw new RuntimeException("boom");
            }

            @Override
            public boolean isEmpty() {
                throw new RuntimeException("boom");
            }

            @Override
            public String get(Object key) {
                throw new RuntimeException("boom");
            }

            @Override
            public String put(Integer key, String value) {
                throw new RuntimeException("boom");
            }

            @Override
            public String remove(Object key) {
                throw new RuntimeException("boom");
            }

            @Override
            public void putAll(Map<? extends Integer, ? extends String> m) {
                throw new RuntimeException("boom");
            }

            @Override
            public void clear() {
                throw new RuntimeException("boom");
            }
        };
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(throwingMap, () -> false);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> sealable.tailMap(2, true));
        assertEquals("boom", ex.getMessage());
    }
}
