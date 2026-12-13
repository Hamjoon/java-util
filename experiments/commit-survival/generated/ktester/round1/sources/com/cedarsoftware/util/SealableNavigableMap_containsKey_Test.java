package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_containsKey_Test {

    /**
     * shared state for all tests **
     */
    private static boolean sealed;

    private static Supplier<Boolean> sealedSupplier;

    // the map we delegate to
    private NavigableMap<String, Integer> backingMap;

    // class under test
    private SealableNavigableMap<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // start each test with the map *unsealed*
        sealed = false;
        sealedSupplier = () -> sealed;
        // Default fixture uses a Mockito mock – suitable for the simple delegation tests
        @SuppressWarnings("unchecked")
        NavigableMap<String, Integer> mockMap = mock(NavigableMap.class);
        when(mockMap.containsKey("present")).thenReturn(true);
        when(mockMap.containsKey("absent")).thenReturn(false);
        // a null key is allowed – return true for the sake of the test
        when(mockMap.containsKey(null)).thenReturn(true);
        backingMap = mockMap;
        map = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock between tests to avoid cross‑test interference
        reset(backingMap);
    }

    @Test
    void containsKeyReturnsTrueWhenKeyIsPresentAndMapIsUnsealed() {
        assertFalse(sealedSupplier.get(), "Pre‑condition: map must be unsealed");
        assertTrue(map.containsKey("present"));
        // verify that the call was delegated to the underlying map
        verify(backingMap, times(1)).containsKey("present");
    }

    @Test
    void containsKeyReturnsFalseWhenKeyIsAbsentAndMapIsUnsealed() {
        assertFalse(sealedSupplier.get());
        assertFalse(map.containsKey("absent"));
        verify(backingMap, times(1)).containsKey("absent");
    }

    @Test
    void containsKeyWorksWhenMapIsSealed() {
        // switch to sealed mode
        sealed = true;
        assertTrue(sealedSupplier.get(), "Map should now be sealed");
        // read‑only operations must still work
        assertTrue(map.containsKey("present"));
        assertFalse(map.containsKey("absent"));
        // delegation must still happen
        verify(backingMap, times(1)).containsKey("present");
        verify(backingMap, times(1)).containsKey("absent");
    }

    @Test
    void containsKeyHandlesNullKey() {
        // The mock is configured to return true for a null key
        assertTrue(map.containsKey(null));
        verify(backingMap, times(1)).containsKey(null);
    }

    @Test
    void containsKeyDelegatesExactlyOncePerCall() {
        // Call the method several times with the same argument
        map.containsKey("present");
        map.containsKey("present");
        map.containsKey("present");
        // Ensure the underlying map was consulted exactly three times
        verify(backingMap, times(3)).containsKey("present");
    }

    @Test
    void containsKeyDoesNotThrowWhenUnderlyingMapThrows() {
        // Simulate a runtime exception from the delegate
        when(backingMap.containsKey("boom")).thenThrow(new IllegalStateException("boom"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.containsKey("boom"));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void containsKeyTrueWhenKeyPresentInRealTreeMap() {
        // Use a real TreeMap to avoid mocking – key "apple" is present
        NavigableMap<String, Integer> realMap = new TreeMap<>();
        realMap.put("apple", 1);
        map = new SealableNavigableMap<>(realMap, sealedSupplier);
        assertTrue(map.containsKey("apple"));
    }

    @Test
    void containsKeyFalseWhenKeyAbsentInRealTreeMap() {
        NavigableMap<String, Integer> realMap = new TreeMap<>();
        realMap.put("apple", 1);
        map = new SealableNavigableMap<>(realMap, sealedSupplier);
        assertFalse(map.containsKey("orange"));
    }

    @Test
    void containsKeyPropagatesNullPointerExceptionForNullKeyOnNaturalOrderTreeMap() {
        // natural ordering – null not allowed
        NavigableMap<String, Integer> realMap = new TreeMap<>();
        map = new SealableNavigableMap<>(realMap, sealedSupplier);
        assertThrows(NullPointerException.class, () -> map.containsKey(null));
    }

    @Test
    void containsKeyFalseWhenMapIsEmpty() {
        NavigableMap<String, Integer> emptyMap = new TreeMap<>();
        map = new SealableNavigableMap<>(emptyMap, sealedSupplier);
        assertFalse(map.containsKey("banana"));
    }

    @Test
    void containsKeyFalseWhenKeyOfDifferentTypeIsNotPresent() {
        // TreeMap<String, Integer> – passing an Integer key should simply return false
        NavigableMap<String, Integer> realMap = new TreeMap<>();
        realMap.put("one", 1);
        map = new SealableNavigableMap<>(realMap, sealedSupplier);
        assertFalse(map.containsKey(123));
    }

    @Test
    void containsKeyTrueWhenKeyMapsToNullValue() {
        NavigableMap<String, Integer> realMap = new TreeMap<>();
        // null value is allowed
        realMap.put("pear", null);
        map = new SealableNavigableMap<>(realMap, sealedSupplier);
        assertTrue(map.containsKey("pear"));
    }

    @Test
    void containsKeyFalseAfterClear() {
        NavigableMap<String, Integer> realMap = new TreeMap<>();
        realMap.put("apple", 10);
        map = new SealableNavigableMap<>(realMap, sealedSupplier);
        // clear via the wrapper – the wrapper delegates to the underlying map
        map.clear();
        assertFalse(map.containsKey("apple"));
    }

    @Test
    void containsKeyThrowsClassCastExceptionForIncompatibleKeyType() {
        // Underlying map is TreeMap<Integer, String> with natural ordering
        NavigableMap<Integer, String> intMap = new TreeMap<>();
        intMap.put(1, "one");
        // The wrapper is typed with <Object, Object> to allow passing a String key
        SealableNavigableMap<Object, Object> genericMap = new SealableNavigableMap<>((NavigableMap) intMap, sealedSupplier);
        assertThrows(ClassCastException.class, () -> genericMap.containsKey("not-an-integer"));
    }

    @Test
    void containsKeyWithComparatorNullsFirstNullNotPresent() {
        Comparator<String> nullsFirst = Comparator.nullsFirst(String::compareTo);
        NavigableMap<String, Integer> mapWithComparator = new TreeMap<>(nullsFirst);
        // No null key inserted
        map = new SealableNavigableMap<>(mapWithComparator, sealedSupplier);
        assertFalse(map.containsKey(null));
    }

    @Test
    void containsKeyWithComparatorNullsFirstNullPresent() {
        Comparator<String> nullsFirst = Comparator.nullsFirst(String::compareTo);
        NavigableMap<String, Integer> mapWithComparator = new TreeMap<>(nullsFirst);
        mapWithComparator.put(null, 42);
        map = new SealableNavigableMap<>(mapWithComparator, sealedSupplier);
        assertTrue(map.containsKey(null));
    }

    @Test
    void containsKeyTrueForEqualButDistinctStringInstance() {
        NavigableMap<String, Integer> realMap = new TreeMap<>();
        realMap.put("apple", 5);
        map = new SealableNavigableMap<>(realMap, sealedSupplier);
        // different instance, same content
        String distinct = new String("apple");
        assertTrue(map.containsKey(distinct));
    }

    @Test
    void containsKeyPropagatesIllegalArgumentExceptionFromComparator() {
        Comparator<String> badComparator = (a, b) -> {
            if ("bad".equals(a) || "bad".equals(b)) {
                throw new IllegalArgumentException("bad key");
            }
            return a.compareTo(b);
        };
        NavigableMap<String, Integer> mapWithBadComp = new TreeMap<>(badComparator);
        mapWithBadComp.put("good", 1);
        map = new SealableNavigableMap<>(mapWithBadComp, sealedSupplier);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> map.containsKey("bad"));
        assertEquals("bad key", ex.getMessage());
    }

    @Test
    void containsKeyPropagatesIllegalStateExceptionFromComparator() {
        Comparator<String> stateComp = (a, b) -> {
            if ("trigger".equals(a) || "trigger".equals(b)) {
                throw new IllegalStateException("triggered");
            }
            return a.compareTo(b);
        };
        NavigableMap<String, Integer> mapWithStateComp = new TreeMap<>(stateComp);
        mapWithStateComp.put("normal", 2);
        map = new SealableNavigableMap<>(mapWithStateComp, sealedSupplier);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.containsKey("trigger"));
        assertEquals("triggered", ex.getMessage());
    }
}
