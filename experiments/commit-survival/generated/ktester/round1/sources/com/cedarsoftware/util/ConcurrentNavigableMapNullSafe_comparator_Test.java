import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_comparator_Test {

    /**
     * Map created with the no‑arg constructor – it should use natural ordering.
     */
//     private ConcurrentNavigableMapNullSafe<String, Integer> defaultMap;

    /**
     * Map created with an explicit comparator – the same comparator must be returned.
     */
//     private ConcurrentNavigableMapNullSafe<String, Integer> customMap;

    /**
     * A simple comparator that orders strings by length, then alphabetically.
     */
    private static final Comparator<String> LENGTH_THEN_NATURAL = (a, b) -> {
        if ((a == null) && (b == null))
            return 0;
        // nulls are considered greater (as per class contract)
        if (a == null)
            return 1;
        if (b == null)
            return -1;
        int lenDiff = Integer.compare(a.length(), b.length());
        return lenDiff != 0 ? lenDiff : a.compareTo(b);
    };

    class CustomKey {

        final int id;

        CustomKey(int id) {
            this.id = id;
        }
    }

//     class CustomKey {

        final int id;

        CustomKey(int id) {
            this.id = id;
        }
    }

//     class CustomKey {

        final int id;

        CustomKey(int id) {
            this.id = id;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default map – uses natural ordering (comparator() should return null)
//         defaultMap = new ConcurrentNavigableMapNullSafe<>();
        // Custom map – passes the comparator to the constructor
//         customMap = new ConcurrentNavigableMapNullSafe<>(LENGTH_THEN_NATURAL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the maps to avoid cross‑test contamination.
        if (defaultMap != null) {
            defaultMap.clear();
        }
        if (customMap != null) {
            customMap.clear();
        }
    }

    /**
     * Supplies various comparator instances for the parameterized test above.
     */
    private static Stream<Comparator<Integer>> comparatorProvider() {
        // 1. Built‑in reverse order comparator
        Comparator<Integer> reverse = Comparator.reverseOrder();
        // 2. Anonymous class that orders by parity (even before odd)
        Comparator<Integer> parity = new Comparator<Integer>() {

            @Override
            public int compare(Integer a, Integer b) {
                // nulls are considered greater (consistent with map contract)
                if ((a == null) && (b == null))
                    return 0;
                if (a == null)
                    return 1;
                if (b == null)
                    return -1;
                return Integer.compare(a % 2, b % 2);
            }
        };
        // 3. Lambda that uses natural ordering (identical to Comparator.naturalOrder())
        Comparator<Integer> lambdaNatural = (a, b) -> {
            if ((a == null) && (b == null))
                return 0;
            if (a == null)
                return 1;
            if (b == null)
                return -1;
            return a.compareTo(b);
        };
        // 4. Custom null‑handling comparator (null considered less than any non‑null)
        Comparator<Integer> nullFirst = new Comparator<Integer>() {

            @Override
            public int compare(Integer a, Integer b) {
                if ((a == null) && (b == null))
                    return 0;
                if (a == null)
                    return -1;
                if (b == null)
                    return 1;
                return a.compareTo(b);
            }
        };
        return Stream.of(reverse, parity, lambdaNatural, nullFirst);
    }

    @Test
    @DisplayName("comparator() returns null when map is created with the default constructor")
    void testComparatorDefaultIsNull() {
        // GIVEN – a map constructed via the no‑arg constructor (already set up)
        // WHEN
        Comparator<? super String> returned = defaultMap.comparator();
        // THEN
        assertNull(returned, "Comparator should be null for a map that relies on natural ordering");
    }

    @Test
    @DisplayName("comparator() returns the exact comparator instance supplied at construction")
    void testComparatorReturnsSuppliedInstance() {
        // GIVEN – a map constructed with a user‑provided comparator (already set up)
        // WHEN
        Comparator<? super String> returned = customMap.comparator();
        // THEN
        assertNotNull(returned, "Comparator should not be null when a custom comparator is supplied");
        assertSame(LENGTH_THEN_NATURAL, returned, "comparator() must return the same instance that was passed to the constructor");
    }

    @Test
    @DisplayName("Map respects the supplied comparator for ordering")
    void testMapOrderingRespectsComparator() {
        // GIVEN
        // length 1
        customMap.put("a", 1);
        // length 2
        customMap.put("bb", 2);
        // length 1, same length as "a"
        customMap.put("c", 3);
        // null is considered greater than any non‑null key
        customMap.put(null, 4);
        // WHEN – retrieve the first (lowest) key according to the comparator
        String firstKey = customMap.firstKey();
        // THEN – "a" should be the first because it is the shortest and alphabetically first
        assertEquals("a", firstKey, "firstKey() should reflect ordering defined by the supplied comparator");
        // AND – the last key should be the null key (nulls are ordered last in the ascending view)
        String lastKey = customMap.lastKey();
        assertNull(lastKey, "null key should be considered the greatest element in the ascending view");
    }

    /**
     * Group: Comparator returns null when original comparator is not set.
     */
//     @Test
//     @DisplayName("Comparator returns null when constructed with explicit null")
//     void testComparatorExplicitNull() {
//         // Explicitly pass null to the constructor.
//         ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>(null);
//         assertNull(map.comparator(), "When a null comparator is supplied, comparator() should return null (natural ordering).");
//     }

    /**
     * Group: Comparator returns the supplied comparator instance.
     * This parameterized test covers several comparator implementations.
     */
//     @ParameterizedTest(name = "{index} => comparator={0}")
//     @MethodSource("comparatorProvider")
//     @DisplayName("Comparator returns the exact supplied comparator instance")
//     void testComparatorSuppliedInstance(Comparator<Integer> supplied) {
//         ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>(supplied);
//         Comparator<? super Integer> returned = map.comparator();
//         assertNotNull(returned, "Returned comparator must not be null");
//         assertSame(supplied, returned, "Returned comparator must be the same instance supplied at construction");
//     }

    /**
     * Additional verification for the parity comparator (behavioural check).
     */
    @Test
    @DisplayName("Parity comparator behaves as defined")
    void testParityComparatorBehavior() {
        Comparator<Integer> parity = new Comparator<Integer>() {

            @Override
            public int compare(Integer a, Integer b) {
                if ((a == null) && (b == null))
                    return 0;
                if (a == null)
                    return 1;
                if (b == null)
                    return -1;
                return Integer.compare(a % 2, b % 2);
            }
        };
        // even (2) < odd (3)
        assertTrue(parity.compare(2, 3) < 0);
        // both even (4,6) => equal
        assertEquals(0, parity.compare(4, 6));
        // odd (5) > even (2)
        assertTrue(parity.compare(5, 2) > 0);
    }

    /**
     * Group: Comparator immutability check.
     */
//     @Test
//     @DisplayName("Comparator instance remains unchanged and functional after retrieval")
//     void testComparatorImmutability() {
//         Comparator<String> natural = Comparator.naturalOrder();
//         ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>(natural);
//         Comparator<? super String> returned = map.comparator();
//         assertSame(natural, returned, "Returned comparator must be the exact same instance");
//         // Verify functional behaviour
//         assertTrue(returned.compare("b", "a") > 0, "Comparator should order \"b\" after \"a\" (positive result)");
//     }

    /**
     * Group: Comparator returns lambda instance.
     */
//     @Test
//     @DisplayName("Lambda comparator is returned as the same instance")
//     void testLambdaComparatorInstance() {
//         Comparator<String> lambda = (k1, k2) -> k1.compareTo(k2);
//         ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>(lambda);
//         Comparator<? super String> returned = map.comparator();
//         assertSame(lambda, returned, "Lambda comparator instance must be returned unchanged");
//     }

    /**
     * Group: Comparator returns custom null‑handling comparator.
     */
//     @Test
//     @DisplayName("Custom null‑handling comparator is stored unchanged")
//     void testCustomNullHandlingComparator() {
//         Comparator<Integer> nullHandling = new Comparator<Integer>() {
// 
//             @Override
//             public int compare(Integer a, Integer b) {
//                 if ((a == null) && (b == null))
//                     return 0;
//                 // null is less than any non‑null
//                 if (a == null)
//                     return -1;
//                 if (b == null)
//                     return 1;
//                 return a.compareTo(b);
//             }
//         };
//         ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>(nullHandling);
//         assertSame(nullHandling, map.comparator(), "The map must retain the exact custom null‑handling comparator instance");
//     }

    /**
     * Group: Comparator remains unchanged after map mutations.
     */
//     @Test
//     @DisplayName("Comparator reference stays the same after put/remove operations")
//     void testComparatorUnchangedAfterMutations() {
//         Comparator<Integer> natural = Comparator.naturalOrder();
//         ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>(natural);
//         // Perform a series of mutations
//         map.put(1, "a");
//         map.put(2, "b");
//         map.remove(1);
//         map.put(3, "c");
//         // Verify comparator reference
//         assertSame(natural, map.comparator(), "Comparator instance must remain unchanged after map mutations");
//     }

    /**
     * Group: Multiple maps share same comparator instance.
     */
//     @Test
//     @DisplayName("Several maps constructed with the same comparator share the exact reference")
//     void testMultipleMapsShareComparatorInstance() {
//         Comparator<Integer> shared = Collections.reverseOrder();
//         List<ConcurrentNavigableMapNullSafe<Integer, String>> maps = new ArrayList<>();
//         for (int i = 0; i < 3; i++) {
//             maps.add(new ConcurrentNavigableMapNullSafe<>(shared));
//         }
//         for (ConcurrentNavigableMapNullSafe<Integer, String> map : maps) {
//             assertSame(shared, map.comparator(), "Each map must return the identical comparator instance supplied during construction");
//         }
//     }

    /**
     * Group: Comparator works with non‑Comparable key type.
     */
//     @Test
//     @DisplayName("Map accepts a non‑Comparable key type when a comparator is supplied")
//     void testComparatorWithNonComparableKey() {
//         // Define a simple key class that does NOT implement Comparable
//         class CustomKey {
// 
//             final int id;
// 
//             CustomKey(int id) {
//                 this.id = id;
//             }
//         }
//         Comparator<CustomKey> byId = (a, b) -> Integer.compare(a.id, b.id);
//         ConcurrentNavigableMapNullSafe<CustomKey, String> map = new ConcurrentNavigableMapNullSafe<>(byId);
//         // Verify that the comparator stored is the exact instance we passed
//         assertSame(byId, map.comparator(), "Comparator for CustomKey must be the same instance supplied to the constructor");
//         // Populate the map and ensure ordering works (firstKey should be the smallest id)
//         map.put(new CustomKey(10), "ten");
//         map.put(new CustomKey(5), "five");
//         map.put(new CustomKey(20), "twenty");
//         CustomKey firstKey = map.firstKey();
//         assertEquals(5, firstKey.id, "firstKey() should reflect ordering defined by the supplied comparator");
//     }
}