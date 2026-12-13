import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_pollFirstEntry_Test {

    /**
     * The map under test – created fresh for each test method.
     */
//     private ConcurrentNavigableMapNullSafe<String, Integer> map;

    class ExplodingSkipListMap<K, V> extends ConcurrentSkipListMap<K, V> {

        ExplodingSkipListMap(Comparator<? super K> cmp) {
            super(cmp);
        }

        @Override
        public Map.Entry<K, V> pollFirstEntry() {
            // Force a comparator call – this will throw.
            comparator().compare(firstKey(), firstKey());
            return super.pollFirstEntry();
        }
    }

    /**
     * Helper map that forces a comparator call inside {@code pollFirstEntry()}
     * to verify exception propagation.
     */
//     class ExplodingSkipListMap<K, V> extends ConcurrentSkipListMap<K, V> {

        ExplodingSkipListMap(Comparator<? super K> cmp) {
            super(cmp);
        }

        @Override
        public Map.Entry<K, V> pollFirstEntry() {
            // Force a comparator call – this will throw.
            comparator().compare(firstKey(), firstKey());
            return super.pollFirstEntry();
        }
    }

//     class ExplodingSkipListMap<K, V> extends ConcurrentSkipListMap<K, V> {

        ExplodingSkipListMap(Comparator<? super K> cmp) {
            super(cmp);
        }

        @Override
        public Map.Entry<K, V> pollFirstEntry() {
            // Force a comparator call – this will throw.
            comparator().compare(firstKey(), firstKey());
            return super.pollFirstEntry();
        }
    }

    // Force a comparator call – this will throw.
    @BeforeEach
    void setupBeforeEach() {
        // Default constructor uses natural ordering.
//         map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the GC and ensure no cross‑test contamination.
        map.clear();
        map = null;
    }

    @Test
    void pollFirstEntry_onEmptyMap_returnsNull() {
        assertTrue(map.isEmpty(), "Map should be empty before the call");
        assertNull(map.pollFirstEntry(), "pollFirstEntry() must return null for an empty map");
    }

    @Test
    void pollFirstEntry_singleEntry_removesAndReturnsEntry() {
        map.put("alpha", 10);
        Map.Entry<String, Integer> entry = map.pollFirstEntry();
        assertNotNull(entry, "Returned entry must not be null");
        assertEquals("alpha", entry.getKey(), "Key of the returned entry is incorrect");
        assertEquals(10, entry.getValue(), "Value of the returned entry is incorrect");
        assertTrue(map.isEmpty(), "Map should be empty after polling the only entry");
    }

    @Test
    void pollFirstEntry_multipleEntries_respectsNaturalOrdering_andLeavesNullKey() {
        // Natural ordering: "a" < "b" < "c".  Null key is considered last.
        map.put("c", 30);
        map.put(null, 999);
        map.put("a", 10);
        map.put("b", 20);
        Map.Entry<String, Integer> first = map.pollFirstEntry();
        // The smallest non‑null key is "a".
        assertNotNull(first);
        assertEquals("a", first.getKey());
        assertEquals(10, first.getValue());
        // "a" must have been removed, other entries (including the null key) stay.
        assertFalse(map.containsKey("a"));
        assertTrue(map.containsKey("b"));
        assertTrue(map.containsKey("c"));
        assertTrue(map.containsKey(null));
        assertEquals(3, map.size(), "Map should contain the three remaining entries");
    }

//     @Test
//     void pollFirstEntry_withReverseComparator_pollsAccordingToComparator() {
//         // Create a map that orders keys in reverse (descending) order.
//         ConcurrentNavigableMapNullSafe<String, Integer> revMap = new ConcurrentNavigableMapNullSafe<>(Comparator.reverseOrder());
//         // In reverse order this is the *last* key.
//         revMap.put("a", 1);
//         // This becomes the *first* key.
//         revMap.put("c", 3);
//         revMap.put("b", 2);
//         // Null is considered first in the *descending* view,
//         revMap.put(null, 999);
//         // but pollFirstEntry works on the underlying ascending map,
//         // so null is still last.
//         Map.Entry<String, Integer> first = revMap.pollFirstEntry();
//         // With reverse comparator, the “first” entry according to the map’s ordering is the
//         // greatest key, i.e., "c".
//         assertNotNull(first);
//         assertEquals("c", first.getKey());
//         assertEquals(3, first.getValue());
//         // Verify that the entry was removed and the remaining keys are as expected.
//         assertFalse(revMap.containsKey("c"));
//         assertTrue(revMap.containsKey("a"));
//         assertTrue(revMap.containsKey("b"));
//         assertTrue(revMap.containsKey(null));
//         assertEquals(3, revMap.size());
//     }

    /**
     * Verify that a stored {@code null} key is correctly un‑masked and returned.
     */
//     @Test
//     void pollFirstEntry_nullKey_returnsEntryWithNullKey() {
//         // Use a map that can hold Object values so we can store a String value.
//         ConcurrentNavigableMapNullSafe<String, Object> nullKeyMap = new ConcurrentNavigableMapNullSafe<>();
//         nullKeyMap.put(null, "nullKeyValue");
//         Map.Entry<String, Object> entry = nullKeyMap.pollFirstEntry();
//         assertNotNull(entry, "Entry must not be null");
//         assertNull(entry.getKey(), "Key should be null after un‑masking");
//         assertEquals("nullKeyValue", entry.getValue(), "Value does not match the stored one");
//         assertTrue(nullKeyMap.isEmpty(), "Map should be empty after polling the only entry");
//     }

    /**
     * Simulate a corrupted internal state where the underlying map reference is {@code null}.
     * The method should throw a {@link NullPointerException}.
     */
//     @Test
//     void pollFirstEntry_internalMapNull_throwsNullPointerException() throws Exception {
//         // Create a fresh map and then null‑out its internal map via reflection.
//         ConcurrentNavigableMapNullSafe<String, Integer> corruptedMap = new ConcurrentNavigableMapNullSafe<>();
//         Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
//         internalMapField.setAccessible(true);
//         internalMapField.set(corruptedMap, null);
//         assertThrows(NullPointerException.class, corruptedMap::pollFirstEntry, "pollFirstEntry should throw NPE when internalMap is null");
//     }

    /**
     * Force the internal map to be a {@link HashMap} (which does not implement
     * {@link ConcurrentSkipListMap}).  The cast performed inside {@code pollFirstEntry}
     * must therefore fail with a {@link ClassCastException}.
     */
//     @Test
//     void pollFirstEntry_internalMapWrongType_throwsClassCastException() throws Exception {
//         ConcurrentNavigableMapNullSafe<String, Integer> badMap = new ConcurrentNavigableMapNullSafe<>();
//         Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
//         internalMapField.setAccessible(true);
//         // replace with a non‑ConcurrentSkipListMap
//         internalMapField.set(badMap, new HashMap<>());
//         assertThrows(ClassCastException.class, badMap::pollFirstEntry, "pollFirstEntry should throw CCE when internalMap is not a ConcurrentSkipListMap");
//     }

    /**
     * Insert keys of incomparable types (e.g., {@code Integer} and {@code String})
     * into the underlying {@link ConcurrentSkipListMap}.  The natural ordering
     * cannot compare them, so a {@link ClassCastException} is expected when
     * {@code pollFirstEntry} attempts to determine the smallest key.
     */
//     @Test
//     void pollFirstEntry_incomparableKeys_throwsClassCastException() throws Exception {
//         // Use a map with raw Object keys to bypass compile‑time type checking.
//         ConcurrentNavigableMapNullSafe<Object, Integer> mixedMap = new ConcurrentNavigableMapNullSafe<>();
//         // Populate via reflection so that the comparator is not invoked on put().
//         Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
//         internalMapField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         ConcurrentSkipListMap<Object, Object> internal = (ConcurrentSkipListMap<Object, Object>) internalMapField.get(mixedMap);
//         // Integer key
//         internal.put(1, 100);
//         // String key
//         internal.put("a", 200);
//         assertThrows(ClassCastException.class, mixedMap::pollFirstEntry, "pollFirstEntry should throw CCE when keys are not mutually comparable");
//     }

    /**
     * Provide a comparator that deliberately throws a {@link RuntimeException}
     * during comparison.  By installing a custom {@link ConcurrentSkipListMap}
     * that invokes the comparator inside {@code pollFirstEntry}, we can verify
     * that the exception propagates out of the method.
     */
//     @Test
//     void pollFirstEntry_comparatorThrowsRuntimeException_propagatesException() throws Exception {
//         // Comparator that always throws.
//         Comparator<String> explodingComparator = (o1, o2) -> {
//             throw new RuntimeException("bad comparator");
//         };
//         // Custom map that calls the comparator inside pollFirstEntry().
//         class ExplodingSkipListMap<K, V> extends ConcurrentSkipListMap<K, V> {
// 
//             ExplodingSkipListMap(Comparator<? super K> cmp) {
//                 super(cmp);
//             }
// 
//             @Override
//             public Map.Entry<K, V> pollFirstEntry() {
//                 // Force a comparator call – this will throw.
//                 comparator().compare(firstKey(), firstKey());
//                 return super.pollFirstEntry();
//             }
//         }
//         ConcurrentNavigableMapNullSafe<String, Integer> mapWithBadComparator = new ConcurrentNavigableMapNullSafe<>(explodingComparator);
//         Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
//         internalMapField.setAccessible(true);
//         internalMapField.set(mapWithBadComparator, new ExplodingSkipListMap<>(explodingComparator));
//         // Populate the underlying map directly (bypassing the wrapper's put()).
//         @SuppressWarnings("unchecked")
//         ConcurrentSkipListMap<String, Integer> raw = (ConcurrentSkipListMap<String, Integer>) internalMapField.get(mapWithBadComparator);
//         raw.put("x", 1);
//         raw.put("y", 2);
//         // The call to pollFirstEntry should now trigger the RuntimeException.
//         RuntimeException thrown = assertThrows(RuntimeException.class, mapWithBadComparator::pollFirstEntry, "pollFirstEntry should propagate RuntimeException from comparator");
//         assertEquals("bad comparator", thrown.getMessage());
//     }
}