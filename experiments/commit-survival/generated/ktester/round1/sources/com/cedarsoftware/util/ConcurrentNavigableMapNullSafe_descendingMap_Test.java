import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Comparator;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_descendingMap_Test {

    /**
     * The map under test – created fresh for each test method.
     */
//     private ConcurrentNavigableMapNullSafe<String, Integer> map;

    class ThrowingMap extends ConcurrentSkipListMap<Object, Object> {

        @Override
        public ConcurrentNavigableMap<Object, Object> descendingMap() {
            throw new UnsupportedOperationException("descendingMap not supported");
        }
    }

    class NullReturningMap extends ConcurrentSkipListMap<Object, Object> {

        @Override
        public ConcurrentNavigableMap<Object, Object> descendingMap() {
            return null;
        }
    }

//     class ThrowingMap extends ConcurrentSkipListMap<Object, Object> {

        @Override
        public ConcurrentNavigableMap<Object, Object> descendingMap() {
            throw new UnsupportedOperationException("descendingMap not supported");
        }
    }

//     class NullReturningMap extends ConcurrentSkipListMap<Object, Object> {

        @Override
        public ConcurrentNavigableMap<Object, Object> descendingMap() {
            return null;
        }
    }

//     class ThrowingMap extends ConcurrentSkipListMap<Object, Object> {

        @Override
        public ConcurrentNavigableMap<Object, Object> descendingMap() {
            throw new UnsupportedOperationException("descendingMap not supported");
        }
    }

//     class NullReturningMap extends ConcurrentSkipListMap<Object, Object> {

        @Override
        public ConcurrentNavigableMap<Object, Object> descendingMap() {
            return null;
        }
    }

    /**
     * Runs before each test method – creates a map with a few entries,
     *  including a {@code null} key to verify the special ordering rules.
     */
    @BeforeEach
    void setupBeforeEach() {
//         map = new ConcurrentNavigableMapNullSafe<>();
        map.put("apple", 1);
        map.put("banana", 2);
        map.put("cherry", 3);
        // null key – should be last in ascending order,
        map.put(null, 99);
        // first in descending order.
    }

    /**
     * Runs after each test method – clears the map reference.
     */
    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    /**
     * Uses reflection to replace the {@code internalMap} field of the given
     * {@link ConcurrentNavigableMapNullSafe} instance.
     *
     * @param target
     * 		the map whose internalMap should be replaced
     * @param newMap
     * 		the new map to set (may be null)
     */
//     private static void setInternalMap(ConcurrentNavigableMapNullSafe<?, ?> target, Object newMap) throws Exception {
//         Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
//         f.setAccessible(true);
//         f.set(target, newMap);
//     }

    /**
     * Creates a {@link ConcurrentNavigableMapNullSafe} that uses a custom comparator.
     * The constructor that accepts a comparator is package‑private/protected, so we
     * instantiate the class normally and then inject the comparator via reflection.
     *
     * @param comparator
     * 		the comparator to use for ordering
     * @return a map instance that respects the supplied comparator
     */
//     private static ConcurrentNavigableMapNullSafe<String, Integer> createMapWithComparator(Comparator<String> comparator) {
//         // Start with a regular map (uses natural ordering) and then replace its comparator.
//         ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
//         try {
//             Field compField = ConcurrentNavigableMapNullSafe.class.getDeclaredField("originalComparator");
//             compField.setAccessible(true);
//             compField.set(map, comparator);
//         } catch (Exception e) {
//             throw new RuntimeException("Failed to inject custom comparator via reflection", e);
//         }
//         return map;
//     }

    /**
     * Verifies that {@code descendingMap()} returns a view whose ordering is the reverse
     * of the original map and that the special handling of {@code null} keys is honoured
     * (null appears first in the descending view).
     */
    @Test
    void testDescendingMapOrderingAndNullKeyPlacement() {
        // Obtain the descending view.
        ConcurrentNavigableMap<String, Integer> descending = map.descendingMap();
        // The descending map should contain the same size as the original.
        assertEquals(map.size(), descending.size(), "Descending map should have the same number of entries as the original.");
        // In the descending view, the first key must be {@code null}
        // because the implementation treats null as the greatest element in ascending order.
        assertNull(descending.firstKey(), "In the descending view the null key should be the first key.");
        // The last key in the descending view should be the smallest (lexicographically) key.
        assertEquals("apple", descending.lastKey(), "The last key of the descending map should be the smallest key of the original map.");
        // Verify the full ordering of keys in the descending view.
        List<String> expectedOrder = Arrays.asList(null, "cherry", "banana", "apple");
        List<String> actualOrder = new ArrayList<>(descending.keySet());
        assertEquals(expectedOrder, actualOrder, "Descending map key order does not match the expected reverse order.");
        // Verify that values are correctly associated.
        assertEquals(99, descending.get(null));
        assertEquals(3, descending.get("cherry"));
        assertEquals(2, descending.get("banana"));
        assertEquals(1, descending.get("apple"));
    }

    /**
     * Checks that the descending view is *live*: modifications performed on the view are
     * reflected in the original map and vice‑versa.
     */
    @Test
    void testDescendingMapIsLiveView() {
        ConcurrentNavigableMap<String, Integer> descending = map.descendingMap();
        // Remove an entry via the descending view.
        Integer removed = descending.remove("banana");
        assertEquals(2, removed);
        assertFalse(descending.containsKey("banana"));
        assertFalse(map.containsKey("banana"));
        assertEquals(3, map.size());
        // Add a new entry via the descending view.
        descending.put("date", 4);
        assertTrue(descending.containsKey("date"));
        assertTrue(map.containsKey("date"));
        assertEquals(4, map.get("date"));
        assertEquals(4, descending.size());
        // Ensure ordering still respects the descending semantics.
        List<String> expectedOrder = Arrays.asList(null, "date", "cherry", "apple");
        List<String> actualOrder = new ArrayList<>(descending.keySet());
        assertEquals(expectedOrder, actualOrder, "After modifications, descending map ordering is incorrect.");
    }

    /**
     * descendingMap on an empty map should return another empty map.
     */
//     @Test
//     void descendingMap_empty() {
//         ConcurrentNavigableMapNullSafe<String, Integer> empty = new ConcurrentNavigableMapNullSafe<>();
//         ConcurrentNavigableMap<String, Integer> descending = empty.descendingMap();
//         assertTrue(descending.isEmpty(), "Descending map of an empty map must be empty.");
//         assertEquals(0, descending.size());
//         assertTrue(descending.entrySet().isEmpty(), "Iterating over entrySet of descending empty map should yield no elements.");
//         assertTrue(descending instanceof ConcurrentNavigableMapNullSafe, "Returned map should still be an instance of ConcurrentNavigableMapNullSafe.");
//     }

    /**
     * Non‑empty map – verify reverse ordering and swapped first/last keys.
     */
//     @Test
//     void descendingMap_nonEmpty() {
//         ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
//         intMap.put(1, "one");
//         intMap.put(2, "two");
//         intMap.put(3, "three");
//         ConcurrentNavigableMap<Integer, String> descending = intMap.descendingMap();
//         assertTrue(descending instanceof ConcurrentNavigableMapNullSafe, "Returned map should be a ConcurrentNavigableMapNullSafe.");
//         // Expected order: 3,2,1
//         List<Integer> expected = Arrays.asList(3, 2, 1);
//         List<Integer> actual = new ArrayList<>(descending.keySet());
//         assertEquals(expected, actual, "Keys must be in reverse order.");
//         assertEquals(intMap.lastKey(), descending.firstKey(), "firstKey of descending view must equal original lastKey.");
//         assertEquals(intMap.firstKey(), descending.lastKey(), "lastKey of descending view must equal original firstKey.");
//     }

    /**
     * Single element map – firstKey and lastKey must be equal.
     */
//     @Test
//     void descendingMap_singleElement() {
//         ConcurrentNavigableMapNullSafe<String, Integer> single = new ConcurrentNavigableMapNullSafe<>();
//         single.put("A", 100);
//         ConcurrentNavigableMap<String, Integer> descending = single.descendingMap();
//         assertEquals(1, descending.size());
//         assertEquals("A", descending.firstKey());
//         assertEquals("A", descending.lastKey());
//         assertEquals(100, descending.get("A"));
//     }

    /**
     * Verify that mutations on either side are reflected in the other.
     */
//     @Test
//     void descendingMap_reflectsMutations() {
//         ConcurrentNavigableMapNullSafe<Integer, String> base = new ConcurrentNavigableMapNullSafe<>();
//         base.put(10, "ten");
//         base.put(20, "twenty");
//         base.put(30, "thirty");
//         ConcurrentNavigableMap<Integer, String> descending = base.descendingMap();
//         // Add via descending view.
//         descending.put(40, "forty");
//         assertTrue(base.containsKey(40));
//         assertEquals("forty", base.get(40));
//         // Remove via original map.
//         base.remove(10);
//         assertFalse(descending.containsKey(10));
//     }

    /**
     * Null key handling – ensure the null key appears according to the library contract.
     */
//     @Test
//     void descendingMap_nullKey() {
//         ConcurrentNavigableMapNullSafe<String, String> nullMap = new ConcurrentNavigableMapNullSafe<>();
//         nullMap.put(null, "nullVal");
//         nullMap.put("b", "B");
//         nullMap.put("c", "C");
//         ConcurrentNavigableMap<String, String> descending = nullMap.descendingMap();
//         // According to the implementation, null is considered the greatest element in ascending order,
//         // therefore it appears *first* in the descending view.
//         Iterator<Map.Entry<String, String>> it = descending.entrySet().iterator();
//         Map.Entry<String, String> first = it.next();
//         assertNull(first.getKey(), "Null key must be the first entry in the descending view.");
//         assertEquals("nullVal", first.getValue());
//         // The remaining entries should follow descending natural order.
//         List<String> remaining = new ArrayList<>();
//         while (it.hasNext()) {
//             remaining.add(it.next().getKey());
//         }
//         assertEquals(Arrays.asList("c", "b"), remaining, "After the null key, entries must be in descending natural order.");
//     }

    /**
     * Custom comparator – descending view must preserve the original comparator.
     */
//     @Test
//     void descendingMap_customComparator() {
//         Comparator<String> lengthComparator = Comparator.comparingInt(String::length);
//         // The map constructor that accepts a comparator is protected; we can use reflection.
//         ConcurrentNavigableMapNullSafe<String, Integer> custom = createMapWithComparator(lengthComparator);
//         custom.put("aa", 2);
//         custom.put("bbb", 3);
//         custom.put("c", 1);
//         ConcurrentNavigableMap<String, Integer> descending = custom.descendingMap();
//         // The comparator of the descending view should be the same instance as the original.
//         assertSame(lengthComparator, descending.comparator(), "Comparator of descending view must be the original comparator.");
//         // Expected order: longest to shortest (reverse of original comparator)
//         List<String> expected = Arrays.asList("bbb", "aa", "c");
//         List<String> actual = new ArrayList<>(descending.keySet());
//         assertEquals(expected, actual, "Descending map must iterate keys in reverse of the custom comparator order.");
//     }

    /**
     * Internal map set to {@code null} via reflection – should throw NPE.
     */
//     @Test
//     void descendingMap_nullInternalMap() throws Exception {
//         ConcurrentNavigableMapNullSafe<String, Integer> victim = new ConcurrentNavigableMapNullSafe<>();
//         setInternalMap(victim, null);
//         assertThrows(NullPointerException.class, victim::descendingMap, "Calling descendingMap() when internalMap is null must throw NullPointerException.");
//     }

    /**
     * Internal map of wrong type (HashMap) – casting should cause ClassCastException.
     */
//     @Test
//     void descendingMap_wrongInternalMapType() throws Exception {
//         ConcurrentNavigableMapNullSafe<String, Integer> victim = new ConcurrentNavigableMapNullSafe<>();
//         // Replace internalMap with a plain HashMap (not a ConcurrentNavigableMap)
//         setInternalMap(victim, new HashMap<>());
//         assertThrows(ClassCastException.class, victim::descendingMap, "Casting a non‑ConcurrentNavigableMap internalMap should result in ClassCastException.");
//     }

    /**
     * Underlying map throws UnsupportedOperationException from descendingMap().
     */
//     @Test
//     void descendingMap_unsupportedOperation() throws Exception {
//         // Simple subclass of ConcurrentSkipListMap that throws from descendingMap()
//         class ThrowingMap extends ConcurrentSkipListMap<Object, Object> {
// 
//             @Override
//             public ConcurrentNavigableMap<Object, Object> descendingMap() {
//                 throw new UnsupportedOperationException("descendingMap not supported");
//             }
//         }
//         ConcurrentNavigableMap<Object, Object> throwingMap = new ThrowingMap();
//         // Inject the throwing map into a ConcurrentNavigableMapNullSafe instance.
//         ConcurrentNavigableMapNullSafe<Object, Object> wrapper = new ConcurrentNavigableMapNullSafe<>();
//         setInternalMap(wrapper, throwingMap);
//         assertThrows(UnsupportedOperationException.class, wrapper::descendingMap, "descendingMap() should propagate UnsupportedOperationException from the underlying map.");
//     }

    /**
     * Underlying map returns null from descendingMap() – wrapper should reject it.
     */
//     @Test
//     void descendingMap_descendingReturnsNull() throws Exception {
//         // Subclass of ConcurrentSkipListMap that returns null from descendingMap()
//         class NullReturningMap extends ConcurrentSkipListMap<Object, Object> {
// 
//             @Override
//             public ConcurrentNavigableMap<Object, Object> descendingMap() {
//                 return null;
//             }
//         }
//         ConcurrentNavigableMap<Object, Object> nullReturningMap = new NullReturningMap();
//         ConcurrentNavigableMapNullSafe<Object, Object> wrapper = new ConcurrentNavigableMapNullSafe<>();
//         setInternalMap(wrapper, nullReturningMap);
//         // The constructor used inside descendingMap() checks the result for null,
//         // therefore we expect an IllegalArgumentException (or NPE) when the underlying
//         // descendingMap returns null.
//         assertThrows(IllegalArgumentException.class, wrapper::descendingMap, "A null descending view should cause IllegalArgumentException.");
//     }
}