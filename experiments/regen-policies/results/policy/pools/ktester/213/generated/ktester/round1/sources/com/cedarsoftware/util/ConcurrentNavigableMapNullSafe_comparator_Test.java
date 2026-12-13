package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Comparator;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_comparator_Test {

    /**
     * Map created with the no‑arg constructor – it should have a {@code null} comparator.
     */
    private ConcurrentNavigableMapNullSafe<String, Integer> mapDefault;

    /**
     * Map created with an explicit comparator – the same instance must be returned by {@code comparator()}.
     */
    private ConcurrentNavigableMapNullSafe<String, Integer> mapWithComparator;

    /**
     * A sample comparator used for the “with comparator” scenario.
     */
    private static final Comparator<String> REVERSE_ORDER = Comparator.<String>naturalOrder().reversed();

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a map without a comparator.
        mapDefault = new ConcurrentNavigableMapNullSafe<>();
        // Initialise a map with a known comparator.
        mapWithComparator = new ConcurrentNavigableMapNullSafe<>(REVERSE_ORDER);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly necessary but keeps the pattern consistent.
        mapDefault = null;
        mapWithComparator = null;
    }

    @Test
    void comparatorReturnsNullWhenNoComparatorProvided() {
        // GIVEN a map created via the default constructor
        // WHEN we query its comparator
        Comparator<? super String> cmp = mapDefault.comparator();
        // THEN the result must be null (the underlying ConcurrentSkipListMap uses natural ordering)
        assertNull(cmp, "Comparator should be null when none is supplied to the constructor");
    }

    @Test
    void comparatorReturnsSuppliedComparator() {
        // GIVEN a map constructed with a specific comparator (reverse order)
        // WHEN we query its comparator
        Comparator<? super String> cmp = mapWithComparator.comparator();
        // THEN the same instance that was supplied must be returned
        assertSame(REVERSE_ORDER, cmp, "Comparator should be the exact instance supplied to the constructor");
    }

    @Test
    void comparatorAffectsKeyOrdering() {
        // GIVEN a map with a reverse‑order comparator
        mapWithComparator.put("a", 1);
        mapWithComparator.put("b", 2);
        mapWithComparator.put("c", 3);
        // null is considered last in ascending view, first in descending
        mapWithComparator.put(null, 99);
        // WHEN we retrieve the first (highest in reverse order) key
        String firstKey = mapWithComparator.firstKey();
        // THEN the first key should be "c" because reverse order makes "c" > "b" > "a"
        assertEquals("c", firstKey, "First key should respect the reverse comparator");
        // AND the last key (according to the map's view) should be the null key,
        // because null keys are placed last in the ascending view and first in the descending view.
        String lastKey = mapWithComparator.lastKey();
        assertNull(lastKey, "Last key should be null according to the null‑key ordering rule");
    }

    @Test
    void comparatorNaturalOrderIsPreserved() {
        // GIVEN a map created with Comparator.naturalOrder() for Integer keys
        Comparator<Integer> natural = Comparator.naturalOrder();
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>(natural);
        // WHEN we retrieve the comparator
        Comparator<? super Integer> cmp = intMap.comparator();
        // THEN it must be the exact instance we supplied
        assertSame(natural, cmp, "Natural order comparator should be returned unchanged");
    }

    @Test
    void comparatorExplicitNullArgumentBehavesLikeDefault() {
        // GIVEN a map constructed with an explicit null comparator argument
        ConcurrentNavigableMapNullSafe<String, Integer> mapExplicitNull = new ConcurrentNavigableMapNullSafe<>(null);
        // WHEN we query its comparator
        Comparator<? super String> cmp = mapExplicitNull.comparator();
        // THEN the result must be null, identical to the no‑arg constructor case
        assertNull(cmp, "Explicit null comparator should result in a null return value");
    }

    @Test
    void comparatorIdentityRemainsAfterMutations() {
        // GIVEN a map with a custom reverse comparator
        Comparator<String> original = REVERSE_ORDER;
        ConcurrentNavigableMapNullSafe<String, Integer> mutableMap = new ConcurrentNavigableMapNullSafe<>(original);
        // Perform a variety of mutating operations
        mutableMap.put("x", 10);
        mutableMap.put("y", 20);
        mutableMap.remove("x");
        // now the map is empty
        mutableMap.clear();
        // WHEN we query the comparator after the mutations
        Comparator<? super String> afterOps = mutableMap.comparator();
        // THEN it must still be the exact same instance supplied at construction time
        assertSame(original, afterOps, "Comparator instance must remain unchanged after map mutations");
    }
}
