import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ConcurrentNavigableMapNullSafe_descendingMap_Test {

//     private ConcurrentNavigableMapNullSafe<String, Integer> map;

    class BadNavigableMap<K, V> extends ConcurrentSkipListMap<K, V> {

        @Override
        public ConcurrentNavigableMap<K, V> descendingMap() {
            throw new UnsupportedOperationException("descending not supported");
        }
    }

    /**
     * A map that deliberately does not support descendingMap().
     */
//     class BadNavigableMap<K, V> extends ConcurrentSkipListMap<K, V> {

        @Override
        public ConcurrentNavigableMap<K, V> descendingMap() {
            throw new UnsupportedOperationException("descending not supported");
        }
    }

//     class BadNavigableMap<K, V> extends ConcurrentSkipListMap<K, V> {

        @Override
        public ConcurrentNavigableMap<K, V> descendingMap() {
            throw new UnsupportedOperationException("descending not supported");
        }
    }

    /* --------------------------------------------------------------------- */
    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh map for each test (String keys, Integer values)
//         map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // null key is allowed
        map.put(null, 0);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to help GC; not strictly required
        map.clear();
    }

    /**
     * Convenience method to set the private {@code internalMap} field via reflection.
     */
//     private static void setInternalMap(Object wrapper, ConcurrentMap<?, ?> internal) throws Exception {
//         Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
//         f.setAccessible(true);
//         f.set(wrapper, internal);
//     }

    @Test
    void testDescendingMapOrder() {
        // Obtain the descending view
        ConcurrentNavigableMap<String, Integer> descending = map.descendingMap();
        // The descending key set should start with the null key (null is considered first in descending order)
        NavigableSet<String> keySet = descending.navigableKeySet();
        List<String> actualOrder = new ArrayList<>(keySet);
        List<String> expectedOrder = List.of(null, "c", "b", "a");
        assertEquals(expectedOrder, actualOrder, "Descending key set order should be null first, then highest to lowest keys");
    }

    @Test
    void testDescendingMapReflectsChangesToOriginal() {
        ConcurrentNavigableMap<String, Integer> descending = map.descendingMap();
        // Add a new entry via the descending map
        descending.put("d", 4);
        assertEquals(4, map.get("d"), "Insertion via descending map must be visible in the original map");
        // Remove an existing entry via the descending map
        Integer removed = descending.remove("b");
        assertEquals(2, removed, "Removed value should be returned correctly");
        assertNull(map.get("b"), "Removal via descending map must be reflected in the original map");
    }

    @Test
    void testDescendingMapHandlesNullKeyCorrectly() {
        ConcurrentNavigableMap<String, Integer> descending = map.descendingMap();
        // Verify that the null key is present and its value is correct
        assertTrue(descending.containsKey(null), "Descending map must contain the null key");
        assertEquals(0, descending.get(null), "Value for null key should be preserved in descending view");
        // Verify ordering: null should be the first key in descending order
        assertEquals(null, descending.firstKey(), "First key in descending map should be null");
        // The last key should be the smallest non‑null key ("a")
        assertEquals("a", descending.lastKey(), "Last key in descending map should be the smallest non‑null key");
    }

//     @Test
//     void testDescendingMapIsIndependentWrapperButSharesUnderlyingData() {
//         ConcurrentNavigableMap<String, Integer> descending = map.descendingMap();
//         // The wrapper type should be ConcurrentNavigableMapNullSafe
//         assertTrue(descending instanceof ConcurrentNavigableMapNullSafe, "descendingMap should return a ConcurrentNavigableMapNullSafe instance");
//         // Changing the comparator via the original map should affect the descending view as well,
//         // because both wrap the same internal map. Here we just verify that both maps report the same size.
//         assertEquals(map.size(), descending.size(), "Both original and descending maps should report the same size as they share the same data");
//     }

    /**
     * Creates a {@link ConcurrentNavigableMapNullSafe} instance that wraps the
     * supplied internal map and comparator.  The constructor used by the
     * production code is package‑private, so we obtain it via reflection.
     */
//     @SuppressWarnings({ "unchecked", "rawtypes" })
//     private static <K, V> ConcurrentNavigableMapNullSafe<K, V> wrap(ConcurrentNavigableMap<K, V> internal, Comparator<? super K> comparator) throws Exception {
//         Constructor<ConcurrentNavigableMapNullSafe> ctor = (Constructor<ConcurrentNavigableMapNullSafe>) ConcurrentNavigableMapNullSafe.class.getDeclaredConstructor(ConcurrentNavigableMap.class, Comparator.class);
//         ctor.setAccessible(true);
//         return (ConcurrentNavigableMapNullSafe<K, V>) ctor.newInstance(internal, comparator);
//     }

//     @Test
//     void testBasicDescendingOrder() throws Exception {
//         // Map with natural Integer keys 1,2,3
//         ConcurrentSkipListMap<Integer, String> internal = new ConcurrentSkipListMap<>();
//         internal.put(1, "a");
//         internal.put(2, "b");
//         internal.put(3, "c");
//         ConcurrentNavigableMapNullSafe<Integer, String> nsMap = wrap(internal, null);
//         ConcurrentNavigableMap<Integer, String> descending = nsMap.descendingMap();
//         // firstKey should be greatest (3), lastKey smallest (1)
//         assertEquals(3, descending.firstKey());
//         assertEquals(1, descending.lastKey());
//         // iteration order must be reverse of natural order
//         List<Integer> actual = new ArrayList<>(descending.keySet());
//         assertEquals(List.of(3, 2, 1), actual);
//     }

//     @Test
//     void testBasicDescendingFirstAndLastEntry() throws Exception {
//         ConcurrentSkipListMap<Integer, String> internal = new ConcurrentSkipListMap<>();
//         internal.put(1, "a");
//         internal.put(2, "b");
//         internal.put(3, "c");
//         ConcurrentNavigableMapNullSafe<Integer, String> nsMap = wrap(internal, null);
//         ConcurrentNavigableMap<Integer, String> descending = nsMap.descendingMap();
//         Map.Entry<Integer, String> first = descending.firstEntry();
//         Map.Entry<Integer, String> last = descending.lastEntry();
//         assertNotNull(first);
//         assertNotNull(last);
//         assertEquals(3, first.getKey());
//         assertEquals("c", first.getValue());
//         assertEquals(1, last.getKey());
//         assertEquals("a", last.getValue());
//     }

//     @Test
//     void testDescendingMapWithCustomComparator() throws Exception {
//         // Case‑insensitive comparator (natural order ignoring case)
//         Comparator<String> ciComparator = String.CASE_INSENSITIVE_ORDER;
//         ConcurrentSkipListMap<String, Integer> internal = new ConcurrentSkipListMap<>(ciComparator);
//         internal.put("apple", 1);
//         internal.put("Banana", 2);
//         internal.put("cherry", 3);
//         ConcurrentNavigableMapNullSafe<String, Integer> nsMap = wrap(internal, ciComparator);
//         ConcurrentNavigableMap<String, Integer> descending = nsMap.descendingMap();
//         // According to case‑insensitive ordering: cherry > Banana > apple
//         assertEquals("cherry", descending.firstKey());
//         assertEquals("apple", descending.lastKey());
//         List<String> order = new ArrayList<>(descending.keySet());
//         assertEquals(List.of("cherry", "Banana", "apple"), order);
//     }

//     @Test
//     void testDescendingMapOnEmptyMap() throws Exception {
//         ConcurrentSkipListMap<Integer, String> internal = new ConcurrentSkipListMap<>();
//         ConcurrentNavigableMapNullSafe<Integer, String> nsMap = wrap(internal, null);
//         ConcurrentNavigableMap<Integer, String> descending = nsMap.descendingMap();
//         assertTrue(descending.isEmpty(), "Descending view of an empty map must be empty");
//         assertThrows(NoSuchElementException.class, descending::firstKey, "firstKey() on empty descending map must throw NoSuchElementException");
//         assertThrows(NoSuchElementException.class, descending::lastKey, "lastKey() on empty descending map must throw NoSuchElementException");
//         assertTrue(descending.keySet().isEmpty(), "Iteration over empty descending map must yield no elements");
//     }

//     @Test
//     void testDescendingMapOnSingleElement() throws Exception {
//         ConcurrentSkipListMap<Integer, String> internal = new ConcurrentSkipListMap<>();
//         internal.put(42, "x");
//         ConcurrentNavigableMapNullSafe<Integer, String> nsMap = wrap(internal, null);
//         ConcurrentNavigableMap<Integer, String> descending = nsMap.descendingMap();
//         assertEquals(42, descending.firstKey());
//         assertEquals(42, descending.lastKey());
//         List<Integer> order = new ArrayList<>(descending.keySet());
//         assertEquals(List.of(42), order);
//     }

//     @Test
//     void testDescendingMapReflectsUpdatesFromOriginalMap() throws Exception {
//         // Start with keys 1 and 2
//         ConcurrentSkipListMap<Integer, String> internal = new ConcurrentSkipListMap<>();
//         internal.put(1, "a");
//         internal.put(2, "b");
//         ConcurrentNavigableMapNullSafe<Integer, String> nsMap = wrap(internal, null);
//         ConcurrentNavigableMap<Integer, String> descending = nsMap.descendingMap();
//         // Insert key 3 via the original map
//         nsMap.put(3, "c");
//         assertEquals(3, descending.firstKey());
//         assertEquals(List.of(3, 2, 1), new ArrayList<>(descending.keySet()));
//         // Remove key 3 via the original map
//         nsMap.remove(3);
//         assertEquals(2, descending.firstKey());
//         assertEquals(List.of(2, 1), new ArrayList<>(descending.keySet()));
//     }

//     @Test
//     void testDescendingMapWithNullKeyHandling() throws Exception {
//         // Map containing null key and a non‑null key (1)
//         // The underlying ConcurrentSkipListMap cannot store null, but the wrapper masks it.
//         ConcurrentNavigableMapNullSafe<Integer, String> nsMap = new ConcurrentNavigableMapNullSafe<>();
//         nsMap.put(null, 0);
//         nsMap.put(1, 1);
//         ConcurrentNavigableMap<Integer, String> descending = nsMap.descendingMap();
//         // In descending view, null is considered the smallest, thus appears last
//         assertEquals(1, descending.firstKey());
//         assertNull(descending.lastKey());
//         List<Integer> order = new ArrayList<>(descending.keySet());
//         assertEquals(List.of(1, null), order);
//     }

//     @Test
//     void testDoubleDescendingReturnsOriginalOrdering() throws Exception {
//         ConcurrentSkipListMap<Integer, String> internal = new ConcurrentSkipListMap<>();
//         internal.put(1, "a");
//         internal.put(2, "b");
//         internal.put(3, "c");
//         ConcurrentNavigableMapNullSafe<Integer, String> nsMap = wrap(internal, null);
//         ConcurrentNavigableMap<Integer, String> firstDesc = nsMap.descendingMap();
//         ConcurrentNavigableMap<Integer, String> secondDesc = firstDesc.descendingMap();
//         // Second descending view should be equivalent to the original ordering
//         assertEquals(1, secondDesc.firstKey());
//         assertEquals(List.of(1, 2, 3), new ArrayList<>(secondDesc.keySet()));
//     }

//     @Test
//     void testDescendingMapReturnsCorrectTypeAndComparator() throws Exception {
//         Comparator<String> comp = String.CASE_INSENSITIVE_ORDER;
//         ConcurrentSkipListMap<String, Integer> internal = new ConcurrentSkipListMap<>(comp);
//         internal.put("apple", 1);
//         internal.put("Banana", 2);
//         internal.put("cherry", 3);
//         ConcurrentNavigableMapNullSafe<String, Integer> nsMap = wrap(internal, comp);
//         ConcurrentNavigableMap<String, Integer> descending = nsMap.descendingMap();
//         assertTrue(descending instanceof ConcurrentNavigableMapNullSafe, "descendingMap should return a ConcurrentNavigableMapNullSafe instance");
//         // The comparator field is not reversed; it should be the same instance as the original
//         Field compField = ConcurrentNavigableMapNullSafe.class.getDeclaredField("originalComparator");
//         compField.setAccessible(true);
//         Comparator<?> descendingComp = (Comparator<?>) compField.get(descending);
//         assertSame(comp, descendingComp, "Comparator of descending view must be the same instance as the original comparator");
//     }

//     @Test
//     void testDescendingMapWithNullInternalMapThrowsNPE() throws Exception {
//         // Construct a wrapper with a valid internal map, then set it to null via reflection
//         ConcurrentSkipListMap<Integer, String> internal = new ConcurrentSkipListMap<>();
//         ConcurrentNavigableMapNullSafe<Integer, String> nsMap = wrap(internal, null);
//         // force internalMap to null
//         setInternalMap(nsMap, null);
//         assertThrows(NullPointerException.class, nsMap::descendingMap, "descendingMap() should throw NPE when internalMap is null");
//     }

//     @Test
//     void testDescendingMapWhenInternalMapDoesNotSupportDescendingMap() throws Exception {
//         // Custom map that deliberately throws UnsupportedOperationException from descendingMap()
//         class BadNavigableMap<K, V> extends ConcurrentSkipListMap<K, V> {
// 
//             @Override
//             public ConcurrentNavigableMap<K, V> descendingMap() {
//                 throw new UnsupportedOperationException("descending not supported");
//             }
//         }
//         BadNavigableMap<Integer, String> badMap = new BadNavigableMap<>();
//         badMap.put(1, "a");
//         badMap.put(2, "b");
//         ConcurrentNavigableMapNullSafe<Integer, String> nsMap = wrap(badMap, null);
//         assertThrows(UnsupportedOperationException.class, nsMap::descendingMap, "descendingMap() must propagate UnsupportedOperationException from the internal map");
//     }

//     @Test
//     void testDescendingMapWithNonNavigableInternalMapThrowsClassCastException() throws Exception {
//         // Use a ConcurrentHashMap (does not implement NavigableMap)
//         ConcurrentHashMap<Integer, String> nonNav = new ConcurrentHashMap<>();
//         nonNav.put(1, "a");
//         nonNav.put(2, "b");
//         // Wrap via reflection; the constructor expects a ConcurrentNavigableMap,
//         // but we bypass the type system by reflection.
//         Constructor<ConcurrentNavigableMapNullSafe> ctor = (Constructor<ConcurrentNavigableMapNullSafe>) ConcurrentNavigableMapNullSafe.class.getDeclaredConstructor(ConcurrentNavigableMap.class, Comparator.class);
//         ctor.setAccessible(true);
//         // unchecked cast
//         ConcurrentNavigableMapNullSafe<Integer, String> nsMap = ctor.newInstance(nonNav, null);
//         assertThrows(ClassCastException.class, nsMap::descendingMap, "descendingMap() should throw ClassCastException when internalMap is not a ConcurrentNavigableMap");
//     }
}