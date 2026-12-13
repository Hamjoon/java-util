package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentNavigableMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_tailMap_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
        // Populate the map with a deterministic ordering.
        // The natural ordering of strings is used (lexicographic).
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // added for tests that expect a "d" entry
        map.put("d", 4);
        // null is treated as the greatest key.
        map.put(null, 100);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid cross‑test contamination.
        map.clear();
    }

    /**
     * Creates a {@link ConcurrentNavigableMapNullSafe} that wraps a {@link ConcurrentSkipListMap}
     * using the supplied comparator. The constructor that takes an internal map and a comparator
     * is package‑private; we therefore use reflection to instantiate it.
     */
    private ConcurrentNavigableMapNullSafe<String, Integer> createMapWithComparator(Comparator<String> comparator) {
        try {
            ConcurrentSkipListMap<String, Integer> internal = new ConcurrentSkipListMap<>(comparator);
            // Find the (ConcurrentNavigableMap, Comparator) constructor via reflection.
            var ctor = ConcurrentNavigableMapNullSafe.class.getDeclaredConstructor(ConcurrentNavigableMap.class, Comparator.class);
            ctor.setAccessible(true);
            @SuppressWarnings("unchecked")
            ConcurrentNavigableMapNullSafe<String, Integer> wrapper = (ConcurrentNavigableMapNullSafe<String, Integer>) ctor.newInstance(internal, comparator);
            return wrapper;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create map with custom comparator", e);
        }
    }

    /**
     * Sets the {@code internalMap} field of a {@link ConcurrentNavigableMapNullSafe} instance
     * via reflection.
     */
    private void setInternalMap(ConcurrentNavigableMapNullSafe<?, ?> target, Object value) throws Exception {
        Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    void tailMap_InclusiveTrue_FromNonNullKey() {
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("b", true);
        // Expected keys: "b", "c", "d", null
        assertEquals(4, tail.size(), "Tail map should contain four entries");
        assertTrue(tail.containsKey("b"));
        assertTrue(tail.containsKey("c"));
        assertTrue(tail.containsKey("d"));
        assertTrue(tail.containsKey(null));
        // Verify values are correct.
        assertEquals(2, tail.get("b"));
        assertEquals(3, tail.get("c"));
        assertEquals(4, tail.get("d"));
        assertEquals(100, tail.get(null));
        // The returned view should be a ConcurrentNavigableMapNullSafe instance.
        assertTrue(tail instanceof ConcurrentNavigableMapNullSafe, "Returned tail map should be a ConcurrentNavigableMapNullSafe");
    }

    @Test
    void tailMap_InclusiveFalse_FromNonNullKey() {
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("b", false);
        // Expected keys: "c", "d", null (since "b" is excluded)
        assertEquals(3, tail.size(), "Tail map should contain three entries");
        assertFalse(tail.containsKey("b"));
        assertTrue(tail.containsKey("c"));
        assertTrue(tail.containsKey("d"));
        assertTrue(tail.containsKey(null));
        assertEquals(3, tail.get("c"));
        assertEquals(4, tail.get("d"));
        assertEquals(100, tail.get(null));
    }

    @Test
    void tailMap_InclusiveTrue_FromNullKey() {
        // Null is the greatest key; inclusive true should return a map that contains only the null entry.
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap(null, true);
        assertEquals(1, tail.size(), "Tail map from null (inclusive) should contain only the null entry");
        assertTrue(tail.containsKey(null));
        assertEquals(100, tail.get(null));
    }

    @Test
    void tailMap_InclusiveFalse_FromNullKey() {
        // Null is the greatest key; exclusive false should return an empty map.
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap(null, false);
        assertTrue(tail.isEmpty(), "Tail map from null (exclusive) should be empty");
    }

    @Test
    void tailMap_MutationReflectedInOriginalMap() {
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("b", true);
        // Remove an entry via the tail view.
        tail.remove("c");
        assertNull(tail.get("c"));
        assertNull(map.get("c"), "Removal through the tail view must affect the original map");
        // Add a new entry via the tail view.
        tail.put("e", 5);
        assertEquals(5, tail.get("e"));
        assertEquals(5, map.get("e"), "Insertion through the tail view must affect the original map");
    }

    /* -------------------------------------------------------------
     *  Simple inclusive / exclusive scenarios (existing keys)
     * ------------------------------------------------------------- */
    @Test
    void tailMap_InclusiveTrue_FromExistingKey() {
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("b", true);
        assertEquals(Arrays.asList("b", "c", "d", null), new ArrayList<>(tail.keySet()));
        assertEquals(2, tail.get("b"));
        assertEquals(3, tail.get("c"));
        assertEquals(4, tail.get("d"));
        assertEquals(100, tail.get(null));
        assertTrue(tail instanceof ConcurrentNavigableMapNullSafe);
    }

    @Test
    void tailMap_InclusiveFalse_FromExistingKey() {
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("b", false);
        assertEquals(Arrays.asList("c", "d", null), new ArrayList<>(tail.keySet()));
        assertFalse(tail.containsKey("b"));
        assertEquals(3, tail.get("c"));
        assertEquals(4, tail.get("d"));
        assertEquals(100, tail.get(null));
    }

    @Test
    void tailMap_InclusiveFalse_FromNonExistingKey() {
        // "b2" is not present – the view should start at the least key greater than "b2" ("c")
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("b2", false);
        assertEquals(Arrays.asList("c", "d", null), new ArrayList<>(tail.keySet()));
    }

    /* -------------------------------------------------------------
     *  Null‑key handling
     * ------------------------------------------------------------- */
    @Test
    void tailMap_FromNull_InclusiveTrue() {
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap(null, true);
        // only the null entry is returned because null is the greatest key
        assertEquals(Collections.singletonList(null), new ArrayList<>(tail.keySet()));
        assertEquals(100, tail.get(null));
    }

    @Test
    void tailMap_FromNull_InclusiveFalse() {
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap(null, false);
        assertTrue(tail.isEmpty(), "Exclusive null should yield an empty map");
    }

    /* -------------------------------------------------------------
     *  Bounds beyond existing keys
     * ------------------------------------------------------------- */
    @Test
    void tailMap_FromGreaterThanMax_InclusiveTrue() {
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("z", true);
        // Because null is considered the greatest key, the tail should contain the null entry.
        assertEquals(1, tail.size());
        assertTrue(tail.containsKey(null));
        assertEquals(100, tail.get(null));
    }

    @Test
    void tailMap_FromGreaterThanMax_InclusiveFalse() {
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("z", false);
        // Same reasoning as the inclusive case.
        assertEquals(1, tail.size());
        assertTrue(tail.containsKey(null));
        assertEquals(100, tail.get(null));
    }

    @Test
    void tailMap_FromLessThanMin_InclusiveTrue() {
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("0", true);
        assertEquals(Arrays.asList("a", "b", "c", "d", null), new ArrayList<>(tail.keySet()));
    }

    @Test
    void tailMap_FromLessThanMin_InclusiveFalse() {
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("0", false);
        assertEquals(Arrays.asList("a", "b", "c", "d", null), new ArrayList<>(tail.keySet()));
    }

    /* -------------------------------------------------------------
     *  Custom comparator – reverse order
     * ------------------------------------------------------------- */
    @Test
    void tailMap_ReverseComparator_InclusiveTrue() {
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> revMap = createMapWithComparator(reverse);
        revMap.putAll(Map.of("a", 1, "b", 2, "c", 3, "d", 4));
        // In reverse order the "greater" keys are those that appear earlier in natural order.
        ConcurrentNavigableMap<String, Integer> tail = revMap.tailMap("c", true);
        // Expected order: c, b, a
        assertEquals(List.of("c", "b", "a"), new ArrayList<>(tail.keySet()));
    }

    @Test
    void tailMap_ReverseComparator_InclusiveFalse() {
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> revMap = createMapWithComparator(reverse);
        revMap.putAll(Map.of("a", 1, "b", 2, "c", 3, "d", 4));
        ConcurrentNavigableMap<String, Integer> tail = revMap.tailMap("c", false);
        // Expected order: b, a
        assertEquals(List.of("b", "a"), new ArrayList<>(tail.keySet()));
    }

    /* -------------------------------------------------------------
     *  Error handling – incompatible key type
     * ------------------------------------------------------------- */
    @Test
    void tailMap_IncompatibleKeyType_ThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> map.tailMap((String) (Object) 5, true));
    }

    @Test
    void tailMap_NonComparableKey_ThrowsClassCastException() {
        Object nonComparable = new Object();
        assertThrows(ClassCastException.class, () -> map.tailMap((String) nonComparable, false));
    }

    /* -------------------------------------------------------------
     *  Error handling – internal map is null
     * ------------------------------------------------------------- */
    @Test
    void tailMap_InternalMapNull_ThrowsNullPointerException() throws Exception {
        // Create an instance via default constructor and then nullify the internalMap field.
        ConcurrentNavigableMapNullSafe<String, Integer> broken = new ConcurrentNavigableMapNullSafe<>();
        setInternalMap(broken, null);
        assertThrows(NullPointerException.class, () -> broken.tailMap("a", true));
    }

    /* -------------------------------------------------------------
     *  Comparator that throws an exception
     * ------------------------------------------------------------- */
    @Test
    void tailMap_ComparatorThrowsException_Propagates() {
        Comparator<String> exploding = (o1, o2) -> {
            if ("bad".equals(o1) || "bad".equals(o2)) {
                throw new IllegalStateException("bad key");
            }
            return o1.compareTo(o2);
        };
        ConcurrentNavigableMapNullSafe<String, Integer> explodingMap = createMapWithComparator(exploding);
        // Insert a safe entry first.
        explodingMap.put("good", 1);
        // The call to tailMap with the bad key should trigger the exception from the comparator.
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> explodingMap.tailMap("bad", true));
        assertEquals("bad key", ex.getMessage());
    }

    /* -------------------------------------------------------------
     *  Null key with a comparator that does not accept null (sentinel)
     * ------------------------------------------------------------- */
    @Test
    void tailMap_NullKey_WithNonNullSafeComparator_ThrowsNullPointerException() throws Exception {
        // Natural order comparator does not accept null; we will bypass the maskNullKey by
        // directly setting a sentinel that the comparator cannot compare.
        Comparator<String> natural = Comparator.naturalOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> unsafeMap = createMapWithComparator(natural);
        // Populate with a normal entry; the internal map is a ConcurrentSkipListMap that will
        // reject the sentinel when the comparator receives it.
        unsafeMap.put("a", 1);
        // The maskNullKey method creates a sentinel object (a UUID string). That sentinel is
        // not comparable with the natural order comparator, causing NPE.
        assertThrows(NullPointerException.class, () -> unsafeMap.tailMap(null, true));
    }
}
