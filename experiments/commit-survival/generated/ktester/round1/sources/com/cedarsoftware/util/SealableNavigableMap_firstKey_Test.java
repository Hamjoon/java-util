package com.cedarsoftware.util;

import java.util.NoSuchElementException;
import java.util.NavigableMap;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.Comparator;
import java.util.TreeMap;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_firstKey_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        // The map starts unsealed
        sealed = false;
        sealedSupplier = () -> sealed;
        // Use the same concrete implementation that the library uses internally
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("three", 3);
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        // Create the SealableNavigableMap that wraps the backing map
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test tidy
        backingMap.clear();
        sealed = false;
    }

    @Test
    void firstKeyReturnsLowestKeyWhenUnsealed() {
        // given – map contains "one", "two", "three"
        // when
        String first = sealableMap.firstKey();
        // then
        assertEquals("one", first, "firstKey() should return the smallest key according to natural order");
    }

    @Test
    void firstKeyReturnsLowestKeyWhenSealed() {
        // given – map is sealed but read‑only operations must still work
        sealed = true;
        assertTrue(sealedSupplier.get(), "Map should be sealed for this test");
        // when
        String first = sealableMap.firstKey();
        // then
        assertEquals("one", first, "firstKey() must work regardless of the sealed state");
    }

    @Test
    void firstKeyThrowsNoSuchElementExceptionWhenMapIsEmpty() {
        // given – an empty SealableNavigableMap
        // empty the underlying map
        backingMap.clear();
        // When/Then – firstKey() should throw NoSuchElementException
        assertThrows(NoSuchElementException.class, sealableMap::firstKey, "firstKey() on an empty map must throw NoSuchElementException");
    }

    @Test
    void firstKeyReflectsChangesMadeBeforeCall() {
        // given – add a new smallest key before calling firstKey
        sealableMap.put("zero", 0);
        // when
        String first = sealableMap.firstKey();
        // then
        assertEquals("zero", first, "firstKey() should reflect the most recent state of the map");
    }

    @Test
    void firstKeyReturnsSmallestKeyFromNaturalOrder_A_B_C() {
        // Map with keys ["A", "B", "C"]; natural ordering => "A"
        backingMap.clear();
        backingMap.put("C", 3);
        backingMap.put("B", 2);
        backingMap.put("A", 1);
        // Re‑create sealableMap to use the new backing map
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
        assertEquals("A", sealableMap.firstKey(), "firstKey() should return the smallest key 'A' for natural ordering");
    }

    @Test
    void firstKeyThrowsNoSuchElementExceptionWhenUnderlyingMapIsEmpty() {
        // Empty underlying map – expect the same exception as the delegate.
        backingMap.clear();
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
        assertThrows(NoSuchElementException.class, sealableMap::firstKey, "firstKey() must propagate NoSuchElementException from an empty delegate");
    }

    @Test
    void firstKeyWithReverseOrderComparator() {
        // TreeMap with reverse order comparator: keys "a","b","c" => logical first is "c"
        TreeMap<String, Integer> reverseMap = new TreeMap<>(Comparator.reverseOrder());
        reverseMap.put("a", 1);
        reverseMap.put("b", 2);
        reverseMap.put("c", 3);
        sealableMap = new SealableNavigableMap<>(reverseMap, sealedSupplier);
        assertEquals("c", sealableMap.firstKey(), "With a reverse order comparator the firstKey() should be the greatest element 'c'");
    }

    @Test
    void firstKeyWithSingleEntry() {
        // Map containing exactly one entry.
        NavigableMap<String, Integer> singleMap = new TreeMap<>();
        singleMap.put("onlyKey", 42);
        sealableMap = new SealableNavigableMap<>(singleMap, sealedSupplier);
        assertEquals("onlyKey", sealableMap.firstKey(), "firstKey() must return the sole key when the map has a single entry");
    }

    @Test
    void firstKeyWithNullKeyUsingNullsFirstComparator() {
        // Comparator that treats null as the smallest key.
        Comparator<String> nullsFirst = Comparator.nullsFirst(String::compareTo);
        TreeMap<String, Integer> map = new TreeMap<>(nullsFirst);
        map.put(null, 0);
        map.put("x", 1);
        sealableMap = new SealableNavigableMap<>(map, sealedSupplier);
        assertNull(sealableMap.firstKey(), "When Comparator.nullsFirst is used, firstKey() should return null as the smallest key");
    }

    @Test
    void firstKeyWithIntegerKeys() {
        // Integer keys with natural ordering: 5,10,15 => first is 5
        NavigableMap<Integer, Integer> intMap = new TreeMap<>();
        intMap.put(15, 150);
        intMap.put(10, 100);
        intMap.put(5, 50);
        // Need a SealableNavigableMap<Integer,Integer>; use raw types for brevity.
        @SuppressWarnings("unchecked")
        SealableNavigableMap<Integer, Integer> intSealable = new SealableNavigableMap<>(intMap, sealedSupplier);
        assertEquals(5, intSealable.firstKey(), "firstKey() should return the smallest integer key (5) using natural ordering");
    }

    @Test
    void firstKeyOnUnmodifiableNavigableMapWrapper() {
        // Regular TreeMap wrapped with Collections.unmodifiableNavigableMap
        TreeMap<String, Integer> mutable = new TreeMap<>();
        mutable.put("beta", 2);
        mutable.put("alpha", 1);
        NavigableMap<String, Integer> unmodifiable = Collections.unmodifiableNavigableMap(mutable);
        sealableMap = new SealableNavigableMap<>(unmodifiable, sealedSupplier);
        assertEquals("alpha", sealableMap.firstKey(), "firstKey() must delegate correctly through an unmodifiableNavigableMap wrapper");
    }

    @Test
    void firstKeyPropagatesRuntimeExceptionFromDelegate() {
        // Mock a NavigableMap that throws IllegalStateException on firstKey()
        @SuppressWarnings("unchecked")
        NavigableMap<String, Integer> mockMap = mock(NavigableMap.class);
        when(mockMap.firstKey()).thenThrow(new IllegalStateException("delegate failure"));
        sealableMap = new SealableNavigableMap<>(mockMap, sealedSupplier);
        IllegalStateException ex = assertThrows(IllegalStateException.class, sealableMap::firstKey, "firstKey() should propagate IllegalStateException from the delegate");
        assertEquals("delegate failure", ex.getMessage(), "Exception message should be unchanged");
    }

    @Test
    void firstKeyWithNullUnderlyingMapThrowsNullPointerException() {
        // Construct SealableNavigableMap with a null delegate.
        sealableMap = new SealableNavigableMap<>(null, sealedSupplier);
        assertThrows(NullPointerException.class, sealableMap::firstKey, "Calling firstKey() when the underlying navMap is null must throw NullPointerException");
    }
}
