package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_comparator_Test {

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        sealed = false;
        sealedSupplier = () -> sealed;
    }

    @Test
    void comparatorReturnsNullWhenUnderlyingMapUsesNaturalOrdering() {
        // TreeMap with natural ordering (no explicit comparator)
        TreeMap<String, Integer> naturalMap = new TreeMap<>();
        naturalMap.put("a", 1);
        naturalMap.put("b", 2);
        sealableMap = new SealableNavigableMap<>(naturalMap, sealedSupplier);
        // The underlying map's comparator is null, so the wrapper should also return null
        assertNull(sealableMap.comparator(), "Comparator should be null when the underlying map uses natural ordering");
    }

    @Test
    void comparatorReturnsCustomComparatorWhenProvided() {
        // Custom comparator that orders strings by length, then natural order
        Comparator<String> lengthThenNatural = (s1, s2) -> {
            int cmp = Integer.compare(s1.length(), s2.length());
            return (cmp != 0) ? cmp : s1.compareTo(s2);
        };
        TreeMap<String, Integer> customMap = new TreeMap<>(lengthThenNatural);
        customMap.put("aa", 1);
        customMap.put("b", 2);
        customMap.put("ccc", 3);
        sealableMap = new SealableNavigableMap<>(customMap, sealedSupplier);
        Comparator<? super String> returned = sealableMap.comparator();
        // The returned comparator should be the same instance we supplied to the underlying map
        assertSame(lengthThenNatural, returned, "Comparator should be the same instance that backs the underlying map");
        // Verify that the comparator actually orders as expected via the SealableNavigableMap
        assertTrue(sealableMap.comparator().compare("b", "aa") > 0, "Comparator should order shorter string after longer string");
        assertTrue(sealableMap.comparator().compare("aa", "ccc") < 0, "Comparator should order based on length first");
    }

    @Test
    void comparatorReturnsReverseOrderComparator() {
        // Comparator.reverseOrder() – descending natural order
        Comparator<String> reverse = Comparator.reverseOrder();
        TreeMap<String, Integer> reverseMap = new TreeMap<>(reverse);
        reverseMap.put("a", 1);
        reverseMap.put("b", 2);
        reverseMap.put("c", 3);
        sealableMap = new SealableNavigableMap<>(reverseMap, sealedSupplier);
        Comparator<? super String> returned = sealableMap.comparator();
        assertSame(reverse, returned, "Should return the same reverseOrder comparator instance");
        // Verify descending order behaviour
        assertTrue(returned.compare("a", "b") > 0, "Reverse comparator should order \"a\" after \"b\"");
        assertTrue(returned.compare("c", "b") < 0, "Reverse comparator should order \"c\" before \"b\"");
    }

    @Test
    void comparatorReturnsCaseInsensitiveComparator() {
        // Case‑insensitive comparator provided by String.CASE_INSENSITIVE_ORDER
        Comparator<String> ci = String.CASE_INSENSITIVE_ORDER;
        TreeMap<String, Integer> ciMap = new TreeMap<>(ci);
        ciMap.put("Apple", 1);
        ciMap.put("banana", 2);
        ciMap.put("Cherry", 3);
        sealableMap = new SealableNavigableMap<>(ciMap, sealedSupplier);
        Comparator<? super String> returned = sealableMap.comparator();
        assertSame(ci, returned, "Should return the exact case‑insensitive comparator instance");
        // Verify case‑insensitive ordering
        assertEquals(0, returned.compare("Apple", "apple"), "Comparator should treat different cases as equal");
        assertTrue(returned.compare("banana", "Apple") > 0, "Comparator should order \"banana\" after \"Apple\" ignoring case");
    }

    @Test
    void comparatorIdentityRemainsAfterModifications() {
        // Underlying map with a custom comparator
        Comparator<String> lengthThenNatural = (s1, s2) -> {
            int cmp = Integer.compare(s1.length(), s2.length());
            return (cmp != 0) ? cmp : s1.compareTo(s2);
        };
        TreeMap<String, Integer> map = new TreeMap<>(lengthThenNatural);
        map.put("aa", 1);
        map.put("b", 2);
        sealableMap = new SealableNavigableMap<>(map, sealedSupplier);
        Comparator<? super String> before = sealableMap.comparator();
        // Perform modifications on the underlying map
        map.put("ccc", 3);
        map.remove("b");
        Comparator<? super String> after = sealableMap.comparator();
        // The comparator instance must stay identical
        assertSame(before, after, "Comparator instance should remain the same after map modifications");
    }

    @Test
    void comparatorReturnsNullForConcurrentSkipListMapNaturalOrdering() {
        ConcurrentSkipListMap<String, Integer> skipMap = new ConcurrentSkipListMap<>();
        skipMap.put("x", 10);
        skipMap.put("y", 20);
        sealableMap = new SealableNavigableMap<>(skipMap, sealedSupplier);
        assertNull(sealableMap.comparator(), "Comparator should be null for ConcurrentSkipListMap with natural ordering");
    }

    @Test
    void comparatorPreservesLengthBasedComparatorInConcurrentSkipListMap() {
        Comparator<String> byLength = Comparator.comparingInt(String::length);
        ConcurrentSkipListMap<String, Integer> skipMap = new ConcurrentSkipListMap<>(byLength);
        skipMap.put("aa", 1);
        skipMap.put("b", 2);
        skipMap.put("ccc", 3);
        sealableMap = new SealableNavigableMap<>(skipMap, sealedSupplier);
        Comparator<? super String> returned = sealableMap.comparator();
        assertSame(byLength, returned, "Should return the same length‑based comparator instance");
        assertTrue(returned.compare("b", "aa") > 0, "Shorter string should be ordered after longer one");
    }

    @Test
    void comparatorHandlesAbsoluteValueComparatorForIntegers() {
        Comparator<Integer> absComparator = (a, b) -> Integer.compare(Math.abs(a), Math.abs(b));
        TreeMap<Integer, String> intMap = new TreeMap<>(absComparator);
        intMap.put(-2, "minus two");
        intMap.put(1, "one");
        intMap.put(-1, "minus one");
        intMap.put(3, "three");
        // Note: SealableNavigableMap is generic, we need a <Integer,String> instance here.
        SealableNavigableMap<Integer, String> intSealableMap = new SealableNavigableMap<>(intMap, sealedSupplier);
        Comparator<? super Integer> returned = intSealableMap.comparator();
        assertSame(absComparator, returned, "Should return the absolute‑value comparator instance");
        // Verify ordering: |-2| (2) > |1| (1)
        assertTrue(returned.compare(-2, 1) > 0, "Absolute value comparator should order -2 after 1");
        assertTrue(returned.compare(-1, 1) == 0, "Absolute value comparator should consider -1 and 1 equal");
    }

//     @Test
//     void comparatorReturnsNewInstanceEachCallWhenUnderlyingMapProvidesNewComparator() {
//         // Mock a NavigableMap whose comparator() creates a fresh instance each call
//         @SuppressWarnings("unchecked")
//         NavigableMap<String, Integer> mockMap = mock(NavigableMap.class);
//         when(mockMap.comparator()).thenAnswer(invocation -> (Comparator<String>) (a, b) -> a.compareTo(b));
//         sealableMap = new SealableNavigableMap<>(mockMap, sealedSupplier);
//         Comparator<? super String> first = sealableMap.comparator();
//         Comparator<? super String> second = sealableMap.comparator();
//         assertNotSame(first, second, "Each call should return a different Comparator instance");
//     }

    @Test
    void comparatorReturnsComparatorThatThrowsOnCompareWithoutThrowingDuringRetrieval() {
        Comparator<String> throwingComparator = (a, b) -> {
            throw new RuntimeException("Comparator compare invoked");
        };
        TreeMap<String, Integer> map = new TreeMap<>(throwingComparator);
        map.put("a", 1);
        map.put("b", 2);
        sealableMap = new SealableNavigableMap<>(map, sealedSupplier);
        // Retrieval must not invoke compare(), therefore no exception should be thrown here
        Comparator<? super String> returned = sealableMap.comparator();
        assertSame(throwingComparator, returned, "Should return the throwing comparator instance");
        // Verify that invoking compare does indeed throw (optional sanity check)
        assertThrows(RuntimeException.class, () -> returned.compare("a", "b"));
    }

    @Test
    void comparatorThrowsNullPointerExceptionWhenUnderlyingMapIsNull() {
        SealableNavigableMap<String, Integer> nullMapWrapper = new SealableNavigableMap<>(null, sealedSupplier);
        assertThrows(NullPointerException.class, nullMapWrapper::comparator, "Calling comparator() on a wrapper with null underlying map should throw NPE");
    }

//     @Test
//     void comparatorPropagatesRuntimeExceptionFromUnderlyingMap() {
//         @SuppressWarnings("unchecked")
//         NavigableMap<String, Integer> mockMap = mock(NavigableMap.class);
//         when(mockMap.comparator()).thenThrow(new RuntimeException("Underlying map failure"));
//         sealableMap = new SealableNavigableMap<>(mockMap, sealedSupplier);
//         RuntimeException ex = assertThrows(RuntimeException.class, sealableMap::comparator);
//         assertEquals("Underlying map failure", ex.getMessage(), "RuntimeException from underlying map must be propagated unchanged");
//     }

//     @Test
//     void comparatorPropagatesIllegalStateExceptionFromUnderlyingMap() {
//         @SuppressWarnings("unchecked")
//         NavigableMap<String, Integer> mockMap = mock(NavigableMap.class);
//         when(mockMap.comparator()).thenThrow(new IllegalStateException("Illegal state"));
//         sealableMap = new SealableNavigableMap<>(mockMap, sealedSupplier);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, sealableMap::comparator);
//         assertEquals("Illegal state", ex.getMessage(), "IllegalStateException must be propagated unchanged");
//     }

//     @Test
//     void comparatorPropagatesUnsupportedOperationExceptionFromUnderlyingMap() {
//         @SuppressWarnings("unchecked")
//         NavigableMap<String, Integer> mockMap = mock(NavigableMap.class);
//         when(mockMap.comparator()).thenThrow(new UnsupportedOperationException("Not supported"));
//         sealableMap = new SealableNavigableMap<>(mockMap, sealedSupplier);
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, sealableMap::comparator);
//         assertEquals("Not supported", ex.getMessage(), "UnsupportedOperationException must be propagated unchanged");
//     }
}