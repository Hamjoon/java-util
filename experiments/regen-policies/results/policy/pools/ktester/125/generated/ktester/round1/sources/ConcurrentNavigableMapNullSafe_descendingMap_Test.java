package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_descendingMap_Test {

    /**
     * The map under test – created fresh for each test method.
     */
    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * A comparator used for the map – helps us verify that the comparator is retained.
     */
    private static final Comparator<String> NATURAL = Comparator.naturalOrder();

    /**
     * Map with String keys and Integer values – used by the first group of tests.
     */
    private ConcurrentNavigableMapNullSafe<String, Integer> stringIntMap;

    /**
     * Map with Integer keys and String values – used by the remaining tests.
     */
    private ConcurrentNavigableMapNullSafe<Integer, String> intStringMap;

    /**
     * Comparator for String keys – used by {@code stringIntMap}.
     */
    private static final Comparator<String> NATURAL_STRING = Comparator.naturalOrder();

    /**
     * Comparator for Integer keys – used by {@code intStringMap}.
     */
    private static final Comparator<Integer> NATURAL_INTEGER = Comparator.naturalOrder();

    @BeforeEach
    void setupBeforeEach() {
        /* ---------- stringIntMap (String → Integer) ---------- */
        stringIntMap = new ConcurrentNavigableMapNullSafe<>(NATURAL_STRING);
        stringIntMap.put("apple", 1);
        stringIntMap.put("banana", 2);
        stringIntMap.put("cherry", 3);
        // null key – should be considered last in ascending order
        stringIntMap.put(null, 99);
        /* ---------- intStringMap (Integer → String) ---------- */
        intStringMap = new ConcurrentNavigableMapNullSafe<>(NATURAL_INTEGER);
        intStringMap.put(1, "a");
        intStringMap.put(2, "b");
        intStringMap.put(3, "c");
        // null key – should be considered last in ascending order
        intStringMap.put(null, "nullVal");
    }

    @AfterEach
    void teardownAfterEach() {
        if (stringIntMap != null) {
            stringIntMap.clear();
        }
        if (intStringMap != null) {
            intStringMap.clear();
        }
    }

    /**
     * Sets the {@code internalMap} field (declared in {@link AbstractConcurrentNullSafeMap})
     * of the given {@code ConcurrentNavigableMapNullSafe} instance.
     *
     * @param target the map whose internal map should be replaced
     * @param newMap the new internal map (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static void setInternalMap(ConcurrentNavigableMapNullSafe<?, ?> target, Object newMap) throws Exception {
        // The field is declared in the superclass AbstractConcurrentNullSafeMap
        Class<?> superClass = AbstractConcurrentNullSafeMap.class;
        java.lang.reflect.Field field = superClass.getDeclaredField("internalMap");
        field.setAccessible(true);
        field.set(target, newMap);
    }

    /**
     * Verify that {@code descendingMap()} returns a view with the same entries
     * but in reverse order, and that the null key appears first.
     */
    @Test
    void descendingMapPreservesEntriesAndReversesOrder() {
        NavigableMap<String, Integer> descending = stringIntMap.descendingMap();
        assertTrue(descending instanceof ConcurrentNavigableMapNullSafe, "descendingMap() should return a ConcurrentNavigableMapNullSafe instance");
        assertEquals(stringIntMap.size(), descending.size(), "Descending view should contain the same number of entries as the original map");
        assertEquals(stringIntMap.get("apple"), descending.get("apple"));
        assertEquals(stringIntMap.get("banana"), descending.get("banana"));
        assertEquals(stringIntMap.get("cherry"), descending.get("cherry"));
        assertEquals(stringIntMap.get(null), descending.get(null));
        // Verify ordering: null key first, then keys in reverse natural order.
        NavigableSet<String> keySet = descending.navigableKeySet();
        Iterator<String> iterator = keySet.iterator();
        assertEquals(null, iterator.next(), "Null key should be first in descending order");
        assertEquals("cherry", iterator.next());
        assertEquals("banana", iterator.next());
        assertEquals("apple", iterator.next());
        assertFalse(iterator.hasNext(), "No more keys should be present");
    }

    /**
     * Mutations performed on the descending view must be reflected in the original map.
     */
    @Test
    void modificationsOnDescendingMapAffectOriginal() {
        NavigableMap<String, Integer> descending = stringIntMap.descendingMap();
        descending.put("date", 4);
        assertEquals(4, descending.get("date"));
        assertEquals(4, stringIntMap.get("date"), "Insertion through descending view should affect the original map");
        Integer removed = descending.remove("banana");
        assertEquals(2, removed);
        assertNull(stringIntMap.get("banana"), "Removal through descending view should affect the original map");
        descending.put("apple", 10);
        assertEquals(10, stringIntMap.get("apple"));
    }

    /**
     * The comparator supplied to the original map must be retained by the descending view.
     */
    @Test
    void descendingMapRetainsOriginalComparator() {
        NavigableMap<String, Integer> descending = stringIntMap.descendingMap();
        Iterator<String> it = descending.navigableKeySet().iterator();
        // Skip the null key (always first in a descending view)
        if (it.hasNext())
            it.next();
        String firstKey = it.next();
        String secondKey = it.next();
        // In natural order "cherry" > "banana" > "apple". In descending view the order is reversed.
        assertTrue(NATURAL_STRING.compare(firstKey, secondKey) > 0, "Descending view should order keys opposite to the original comparator");
    }

    /**
     * Ensure that the descending view is a *live* view – i.e., changes to the original map
     * are immediately visible in the descending map.
     */
    @Test
    void descendingMapReflectsChangesFromOriginal() {
        NavigableMap<String, Integer> descending = stringIntMap.descendingMap();
        stringIntMap.put("elderberry", 5);
        assertEquals(5, descending.get("elderberry"));
        stringIntMap.remove("apple");
        assertNull(descending.get("apple"));
    }

    @Test
    @DisplayName("descendingMap() on an empty map returns an empty view")
    void descendingMapEmptyMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> empty = new ConcurrentNavigableMapNullSafe<>(NATURAL_INTEGER);
        NavigableMap<Integer, String> descending = empty.descendingMap();
        assertTrue(descending.isEmpty(), "Descending view of an empty map must be empty");
        assertEquals(0, descending.size(), "Size must be zero");
        // Use entrySet iterator – NavigableMap does not expose a direct iterator()
        assertFalse(descending.entrySet().iterator().hasNext(), "Iterator must have no elements");
    }

    @Test
    @DisplayName("null key is present in the descending view")
    void descendingMapContainsNullKey() {
        NavigableMap<Integer, String> descending = intStringMap.descendingMap();
        assertTrue(descending.containsKey(null), "Descending view must contain the null key");
        assertEquals("nullVal", descending.get(null));
    }

    @Test
    @DisplayName("size() and isEmpty() of descending view reflect the original map")
    void sizeAndEmptinessConsistency() {
        NavigableMap<Integer, String> descending = intStringMap.descendingMap();
        assertEquals(intStringMap.size(), descending.size());
        assertEquals(intStringMap.isEmpty(), descending.isEmpty());
        intStringMap.clear();
        assertEquals(0, descending.size());
        assertTrue(descending.isEmpty());
    }

    @Test
    @DisplayName("firstKey() of descending view equals lastKey() of original")
    void firstKeyRelationship() {
        NavigableMap<Integer, String> descending = intStringMap.descendingMap();
        // original last key (ignoring null) is 3
        assertEquals(3, descending.firstKey());
    }

    @Test
    @DisplayName("lastKey() of descending view equals firstKey() of original")
    void lastKeyRelationship() {
        NavigableMap<Integer, String> descending = intStringMap.descendingMap();
        // original first key (ignoring null) is 1
        assertEquals(1, descending.lastKey());
    }

    @Test
    @DisplayName("double descending returns a map equal (by equals) to the original")
    void doubleDescendingEqualsOriginal() {
        NavigableMap<Integer, String> firstDesc = intStringMap.descendingMap();
        NavigableMap<Integer, String> secondDesc = firstDesc.descendingMap();
        // Logical equality
        assertEquals(intStringMap, secondDesc, "Two successive descendingMap() calls should produce an equal map");
        // The iterator order must match the original ascending order (null last)
        List<Integer> originalOrder = new ArrayList<>(intStringMap.navigableKeySet());
        List<Integer> doubleDescOrder = new ArrayList<>(secondDesc.navigableKeySet());
        assertEquals(originalOrder, doubleDescOrder, "Iteration order must be the same as the original");
        // Reference equality is not required
        assertNotSame(intStringMap, secondDesc, "The double‑descending view should be a distinct wrapper");
    }

    @Test
    @DisplayName("removing a key via original map removes it from descending view")
    void removalViaOriginalPropagates() {
        NavigableMap<Integer, String> descending = intStringMap.descendingMap();
        intStringMap.remove(2);
        assertFalse(descending.containsKey(2), "Removal in original map must be visible in descending view");
    }

    @Test
    @DisplayName("pollFirstEntry on descending view removes highest key from original")
    void pollFirstEntryRemovesHighestKey() {
        NavigableMap<Integer, String> descending = intStringMap.descendingMap();
        // highest key = 3
        Map.Entry<Integer, String> polled = descending.pollFirstEntry();
        assertEquals(3, polled.getKey());
        assertEquals("c", polled.getValue());
        assertNull(intStringMap.get(3), "Original map must no longer contain the highest key");
        assertEquals(2, intStringMap.lastKey(), "New last key of original should be 2");
    }

    @Test
    @DisplayName("pollLastEntry on descending view removes lowest key from original")
    void pollLastEntryRemovesLowestKey() {
        NavigableMap<Integer, String> descending = intStringMap.descendingMap();
        // lowest key = 1
        Map.Entry<Integer, String> polled = descending.pollLastEntry();
        assertEquals(1, polled.getKey());
        assertEquals("a", polled.getValue());
        assertNull(intStringMap.get(1), "Original map must no longer contain the lowest key");
        assertEquals(2, intStringMap.firstKey(), "New first key of original should be 2");
    }

    @Test
    @DisplayName("null values are visible through descending view")
    void nullValuesVisibleInDescending() {
        intStringMap.put(5, null);
        NavigableMap<Integer, String> descending = intStringMap.descendingMap();
        assertTrue(descending.containsKey(5));
        assertNull(descending.get(5));
        assertTrue(descending.containsValue(null));
    }

    @Test
    @DisplayName("inserting a null value via descending view updates original map")
    void insertNullValueThroughDescending() {
        NavigableMap<Integer, String> descending = intStringMap.descendingMap();
        descending.put(6, null);
        assertTrue(intStringMap.containsKey(6));
        assertNull(intStringMap.get(6));
    }

    @Test
    @DisplayName("descending view of a single‑element map")
    void descendingSingleElementMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> single = new ConcurrentNavigableMapNullSafe<>(NATURAL_INTEGER);
        single.put(42, "answer");
        NavigableMap<Integer, String> descending = single.descendingMap();
        assertEquals(1, descending.size());
        Iterator<Integer> it = descending.navigableKeySet().iterator();
        assertEquals(42, it.next());
        assertFalse(it.hasNext());
        assertEquals(42, descending.firstKey());
        assertEquals(42, descending.lastKey());
    }

    @Test
    @DisplayName("removing the sole entry via descending view empties the original map")
    void removeSingleElementThroughDescending() {
        ConcurrentNavigableMapNullSafe<Integer, String> single = new ConcurrentNavigableMapNullSafe<>(NATURAL_INTEGER);
        single.put(42, "answer");
        NavigableMap<Integer, String> descending = single.descendingMap();
        descending.remove(42);
        assertTrue(single.isEmpty(), "Original map must be empty after removal through descending view");
    }

    @Test
    @DisplayName("natural ordering without explicit comparator yields a reversed comparator in descending view")
    void naturalOrderingProducesReversedComparator() {
        // Map with natural ordering (no explicit comparator)
        ConcurrentNavigableMapNullSafe<Integer, String> naturalMap = new ConcurrentNavigableMapNullSafe<>();
        naturalMap.put(1, "a");
        naturalMap.put(2, "b");
        naturalMap.put(3, "c");
        NavigableMap<Integer, String> descending = naturalMap.descendingMap();
        Comparator<? super Integer> descComp = descending.comparator();
        assertNotNull(descComp, "Comparator should be present for descending view even when original uses natural order");
        List<Integer> list = Arrays.asList(1, 3, 2);
        list.sort(descComp);
        assertEquals(Arrays.asList(3, 2, 1), list, "Sorting with descending comparator must produce reverse order");
    }

    @Test
    @DisplayName("descendingMap() throws NullPointerException when internalMap is null")
    void descendingMapWhenInternalMapIsNull() throws Exception {
        setInternalMap(intStringMap, null);
        assertThrows(NullPointerException.class, intStringMap::descendingMap, "When internalMap is null, descendingMap() must throw NPE");
    }

    @Test
    @DisplayName("descendingMap() throws ClassCastException when internalMap is not a ConcurrentNavigableMap")
    void descendingMapWhenInternalMapWrongType() throws Exception {
        ConcurrentHashMap<Object, Object> wrongMap = new ConcurrentHashMap<>();
        setInternalMap(intStringMap, wrongMap);
        assertThrows(ClassCastException.class, intStringMap::descendingMap, "When internalMap does not implement ConcurrentNavigableMap, a ClassCastException should be thrown");
    }

    @Test
    @DisplayName("descendingMap() propagates UnsupportedOperationException from underlying map")
    void descendingMapWhenUnderlyingThrowsUnsupported() throws Exception {
        // Create a ConcurrentNavigableMap that deliberately throws on descendingMap()
        ConcurrentNavigableMap<Integer, String> throwingMap = new ConcurrentSkipListMap<Integer, String>() {

            @Override
            public ConcurrentNavigableMap<Integer, String> descendingMap() {
                throw new UnsupportedOperationException("descendingMap not supported");
            }
        };
        setInternalMap(intStringMap, throwingMap);
        assertThrows(UnsupportedOperationException.class, intStringMap::descendingMap, "Exception from underlying descendingMap() must propagate");
    }
}
