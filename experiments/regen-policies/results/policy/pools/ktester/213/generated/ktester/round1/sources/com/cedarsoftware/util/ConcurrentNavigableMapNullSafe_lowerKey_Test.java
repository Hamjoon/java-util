import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Comparator;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_lowerKey_Test {

//     private ConcurrentNavigableMapNullSafe<String, Integer> map;

    // -----------------------------------------------------------------
    @Nested
    class EmptyMapScenarios {

        @ParameterizedTest(name = "{index}: lowerKey({0}) → null")
        @MethodSource("emptyMapProvider")
        void lowerKeyOnEmptyMap(String key) {
            // map is freshly created and empty
            assertNull(map.lowerKey(key));
        }

        static Stream<Arguments> emptyMapProvider() {
            return Stream.of(Arguments.of("anyKey"), Arguments.of((String) null));
        }
    }

    // -----------------------------------------------------------------
    @Nested
    class StandardMapScenarios {

//         private ConcurrentNavigableMapNullSafe<Integer, String> intMap;

        @BeforeEach
        void init() {
//             intMap = new ConcurrentNavigableMapNullSafe<>();
            intMap.put(1, "one");
            intMap.put(2, "two");
            intMap.put(3, "three");
        }

        @ParameterizedTest(name = "lowerKey({0}) → {1}")
        @MethodSource("standardCases")
        void lowerKeyStandard(Integer key, Integer expected) {
            assertEquals(expected, intMap.lowerKey(key));
        }

        static Stream<Arguments> standardCases() {
            // predecessor, no predecessor, greater than max, less than min
            return Stream.of(Arguments.of(2, 1), Arguments.of(1, null), Arguments.of(4, 3), Arguments.of(0, null));
        }
    }

    // -----------------------------------------------------------------
    @Nested
    class NullKeyHandling {

        @Test
        void lowerKeyWhenOnlyRealKeysPresent() {
            map.put("10", 10);
            map.put("20", 20);
            // null key is not present, but lowerKey(null) should still return the greatest real key
            assertEquals("20", map.lowerKey(null));
        }

        @Test
        void lowerKeyWhenNullKeyIsPresentAlongsideRealKeys() {
            map.put("30", 30);
            map.put(null, 999);
            // The greatest real key is "30"
            assertEquals("30", map.lowerKey(null));
        }

        @Test
        void lowerKeyWhenOnlyNullKeyExists() {
            map.put(null, 1);
            assertNull(map.lowerKey(null));
        }
    }

    // -----------------------------------------------------------------
    @Nested
    class CustomComparatorOrdering {

//         @Test
//         void descendingIntegerComparator() {
//             // Comparator that orders integers in descending order
//             Comparator<Integer> desc = Comparator.reverseOrder();
//             ConcurrentNavigableMapNullSafe<Integer, String> descMap = new ConcurrentNavigableMapNullSafe<>(desc);
//             descMap.put(5, "five");
//             descMap.put(3, "three");
//             descMap.put(1, "one");
//             // In descending order, the "lower" key of 4 is 5 (because 5 > 4 in natural order)
//             assertEquals(5, descMap.lowerKey(4));
//         }

//         @Test
//         void lengthThenNaturalStringComparator() {
//             Comparator<String> cmp = (a, b) -> {
//                 // descending length
//                 int lenDiff = Integer.compare(b.length(), a.length());
//                 // natural order as tie‑breaker
//                 return lenDiff != 0 ? lenDiff : a.compareTo(b);
//             };
//             ConcurrentNavigableMapNullSafe<String, Integer> mapWithCmp = new ConcurrentNavigableMapNullSafe<>(cmp);
//             mapWithCmp.put("a", 1);
//             mapWithCmp.put("bb", 2);
//             mapWithCmp.put("ccc", 3);
//             // According to the comparator, "ccc" (length 3) is lower than "bb" (length 2)
//             assertEquals("ccc", mapWithCmp.lowerKey("bb"));
//         }
    }

    // -----------------------------------------------------------------
    @Nested
    class InvalidKeyTypeHandling {

//         private ConcurrentNavigableMapNullSafe<Integer, String> intMap;

        @BeforeEach
        void init() {
//             intMap = new ConcurrentNavigableMapNullSafe<>();
            intMap.put(1, "one");
            intMap.put(2, "two");
            intMap.put(3, "three");
        }

        @Test
        void lowerKeyWithWrongTypeThrowsClassCastException() {
            // The map expects Integer keys; passing a String should cause a ClassCastException
            assertThrows(ClassCastException.class, () -> intMap.lowerKey("stringKey"));
        }
    }

    // -----------------------------------------------------------------
    @Nested
    class NullInternalMapScenario {

//         private ConcurrentNavigableMapNullSafe<String, Integer> brokenMap;

        @BeforeEach
        void makeInternalMapNull() throws Exception {
//             brokenMap = new ConcurrentNavigableMapNullSafe<>();
            // Use reflection to nullify the protected field defined in AbstractConcurrentNullSafeMap
//             Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
            f.setAccessible(true);
            f.set(brokenMap, null);
        }

        @Test
        void lowerKeyWhenInternalMapIsNullThrowsNPE() {
            assertThrows(NullPointerException.class, () -> brokenMap.lowerKey("1"));
        }
    }

    // -----------------------------------------------------------------
    @Nested
    class ComparatorThrowsRuntimeException {

//         @Test
//         void lowerKeyPropagatesComparatorException() {
//             Comparator<Integer> badComparator = (a, b) -> {
//                 throw new IllegalArgumentException("Comparator broken");
//             };
//             ConcurrentNavigableMapNullSafe<Integer, String> mapWithBadCmp = new ConcurrentNavigableMapNullSafe<>(badComparator);
//             // Populate with a single entry so the map is not empty
//             mapWithBadCmp.put(1, "one");
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> mapWithBadCmp.lowerKey(5));
//             assertEquals("Comparator broken", ex.getMessage());
//         }
    }

    // -----------------------------------------------------------------
    @Nested
    class MixedKeyTypesScenario {

        // raw to bypass generic checks
//         private ConcurrentNavigableMapNullSafe rawMap;

        @BeforeEach
        void populateMixedTypes() throws Exception {
//             rawMap = new ConcurrentNavigableMapNullSafe<>();
            // Directly access the internal ConcurrentSkipListMap to insert heterogeneous keys
//             Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
            f.setAccessible(true);
            ConcurrentSkipListMap<Object, Object> internal = new ConcurrentSkipListMap<>();
            internal.put(1, "integer");
            internal.put("a", "string");
            f.set(rawMap, internal);
        }

        @Test
        void lowerKeyWithMixedTypesThrowsClassCastException() {
            // The map now contains both Integer and String keys; calling lowerKey(2) forces a comparison
            assertThrows(ClassCastException.class, () -> rawMap.lowerKey(2));
        }
    }

    // -----------------------------------------------------------------
    @Nested
    class FaultyMaskNullKeySubclass {

        /**
         * Subclass that deliberately breaks the contract of {@code maskNullKey}
         * by returning {@code null} for a null argument.
         */
//         static class BrokenMaskMap<K, V> extends ConcurrentNavigableMapNullSafe<K, V> {

//             @Override
//             protected Object maskNullKey(K key) {
//                 // Wrong: should return a sentinel, not null
//                 return null;
//             }
        }

//         @Test
//         void lowerKeyWhenMaskReturnsNullThrowsNPE() {
//             BrokenMaskMap<String, Integer> broken = new BrokenMaskMap<>();
//             // this will be stored using the broken mask (i.e., real null)
//             broken.put(null, 1);
//             // The underlying ConcurrentSkipListMap does not allow null keys → NPE
//             assertThrows(NullPointerException.class, () -> broken.lowerKey(null));
//         }
    }

    /**
     * Subclass that deliberately breaks the contract of {@code maskNullKey}
     * by returning {@code null} for a null argument.
     */
//     static class BrokenMaskMap<K, V> extends ConcurrentNavigableMapNullSafe<K, V> {

//         @Override
//         protected Object maskNullKey(K key) {
//             // Wrong: should return a sentinel, not null
//             return null;
//         }
    }

    /**
     * Subclass that deliberately breaks the contract of {@code maskNullKey}
     * by returning {@code null} for a null argument.
     */
//     static class BrokenMaskMap<K, V> extends ConcurrentNavigableMapNullSafe<K, V> {

        @Override
        protected Object maskNullKey(K key) {
            // Wrong: should return a sentinel, not null
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test to guarantee isolation
//         map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        map = null;
    }

    /**
     * Verify lowerKey returns the greatest key that is strictly less than the supplied key.
     */
    @Test
    void testLowerKeyNormalOrdering() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // key in the middle
        assertEquals("a", map.lowerKey("b"));
        // smallest key → no lower key
        assertNull(map.lowerKey("a"));
        // key greater than any present key
        assertEquals("c", map.lowerKey("d"));
        // key lower than any present key
        assertNull(map.lowerKey("0"));
    }

    /**
     * Verify that a null key is treated as the greatest possible key.
     * Therefore lowerKey(null) should return the highest non‑null key.
     */
    @Test
    void testLowerKeyWithNullKey() {
        map.put("x", 10);
        map.put("y", 20);
        map.put("z", 30);
        // null key is allowed
        map.put(null, 99);
        // The highest non‑null key is "z"
        assertEquals("z", map.lowerKey(null));
        // lowerKey on a regular key should still work as usual
        assertEquals("y", map.lowerKey("z"));
    }

    /**
     * Verify that lowerKey works correctly when the map contains only a null key.
     * Since null is considered the last element, there is no key lower than it.
     */
    @Test
    void testLowerKeyOnlyNullKey() {
        map.put(null, 1);
        assertNull(map.lowerKey(null));
        assertNull(map.lowerKey("any"));
    }

    /**
     * Verify that lowerKey returns null when the supplied key is not present
     * but would be positioned before the first entry.
     */
    @Test
    void testLowerKeyBeforeFirstEntry() {
        map.put("m", 100);
        map.put("n", 200);
        // "a" would be before the first entry ("m")
        assertNull(map.lowerKey("a"));
    }

    /**
     * Verify that lowerKey works with a custom comparator that reverses natural order.
     * In a reversed order, null is still considered last, but the notion of “lower”
     * follows the comparator semantics.
     */
//     @Test
//     void testLowerKeyWithCustomComparator() {
//         // Comparator that orders strings in reverse order
//         ConcurrentNavigableMapNullSafe<String, Integer> revMap = new ConcurrentNavigableMapNullSafe<>((a, b) -> b.compareTo(a));
//         revMap.put("a", 1);
//         revMap.put("b", 2);
//         revMap.put("c", 3);
//         revMap.put(null, 99);
//         // In reverse order, "b" is lower than "a"
//         assertEquals("b", revMap.lowerKey("a"));
//         // Highest key according to reverse order is "a", so lowerKey(null) should be "a"
//         assertEquals("a", revMap.lowerKey(null));
//     }
}