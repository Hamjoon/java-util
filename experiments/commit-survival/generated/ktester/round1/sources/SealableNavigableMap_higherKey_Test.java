package com.cedarsoftware.util;

import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.ConcurrentNavigableMap;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_higherKey_Test {

    private static final String KEY_ONE = "one";

    private static final String KEY_TWO = "two";

    private static final String KEY_THREE = "three";

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        // start each test un‑sealed
        sealed = false;
        sealedSupplier = () -> sealed;
        // a simple backing map – ConcurrentNavigableMapNullSafe is the concrete
        // implementation used by the library
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put(KEY_ONE, 1);
        backingMap.put(KEY_TWO, 2);
        backingMap.put(KEY_THREE, 3);
        // also add a null key to verify behaviour with nulls
        backingMap.put(null, null);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @Test
    void higherKeyReturnsNextKeyInOrder() {
        // "one" < "two" < "three" lexicographically
        assertEquals(KEY_TWO, sealableMap.higherKey(KEY_ONE), "higherKey should return the immediate successor");
        assertEquals(KEY_THREE, sealableMap.higherKey(KEY_TWO), "higherKey should return the immediate successor");
    }

    @Test
    void higherKeyReturnsNullWhenNoHigherKeyExists() {
        // There is no key greater than "three"
        assertNull(sealableMap.higherKey(KEY_THREE), "higherKey should return null when no greater key exists");
        // Also test a key that is not present and greater than any existing key
        assertNull(sealableMap.higherKey("zulu"), "higherKey should return null for keys beyond the map's range");
    }

    @Test
    void higherKeyHandlesNullKey() {
        // The map contains a null key; the next key after null should be the
        // smallest non‑null key according to natural ordering.
        // In our data set that is "one".
        assertEquals(KEY_ONE, sealableMap.higherKey(null), "higherKey(null) should return the first non‑null key");
    }

    @Test
    void higherKeyWorksWhenMapIsSealed() {
        // Seal the map – queries must still be allowed
        sealed = true;
        assertTrue(sealedSupplier.get(), "Map should be sealed for this test");
        // Querying higherKey must not throw and must return the correct value
        assertEquals(KEY_TWO, sealableMap.higherKey(KEY_ONE), "higherKey must work even when the map is sealed");
        assertNull(sealableMap.higherKey(KEY_THREE), "higherKey must still return null when no higher key exists, even if sealed");
    }

    // ---------- Group: higherKey(K) - SealableNavigableMap ----------
    @Test
    void higherKeyIntegerStandardScenarios() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "a");
        map.put(3, "b");
        map.put(5, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedSupplier);
        // key 2 -> 3
        assertEquals(3, sm.higherKey(2));
        // key 3 (exact match) -> 5
        assertEquals(5, sm.higherKey(3));
        // key 6 (greater than any) -> null
        assertNull(sm.higherKey(6));
    }

    @Test
    void higherKeyIntegerNullKeyThrowsNPE() {
        // TreeMap does not allow null keys – expect NPE
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "a");
        map.put(3, "b");
        map.put(5, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedSupplier);
        assertThrows(NullPointerException.class, () -> sm.higherKey(null));
    }

    @Test
    void higherKeyEmptyMapReturnsNull() {
        NavigableMap<Integer, String> empty = new TreeMap<>();
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(empty, sealedSupplier);
        assertNull(sm.higherKey(10));
    }

    @Test
    void higherKeyWithReverseComparator() {
        // Comparator orders keys descending, so "higher" means next smaller number.
        Comparator<Integer> reverse = Comparator.reverseOrder();
        NavigableMap<Integer, String> map = new TreeMap<>(reverse);
        map.put(5, "five");
        map.put(3, "three");
        map.put(1, "one");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedSupplier);
        // In reverse order, higherKey(4) should return 3
        assertEquals(3, sm.higherKey(4));
    }

    // ---------- Group: higherKey(K) - SealableNavigableMap Additional ----------
    @Test
    void higherKeySmallestKeyScenarios() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(10, "a");
        map.put(20, "b");
        map.put(30, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedSupplier);
        // below smallest
        assertEquals(10, sm.higherKey(5));
        // exact smallest
        assertEquals(20, sm.higherKey(10));
        // greatest key
        assertNull(sm.higherKey(30));
    }

    @Test
    void higherKeyCaseInsensitiveStringComparator() {
        NavigableMap<String, Integer> map = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        map.put("Apple", 1);
        map.put("banana", 2);
        map.put("Cherry", 3);
        SealableNavigableMap<String, Integer> sm = new SealableNavigableMap<>(map, sealedSupplier);
        // "apricot" falls between "Apple" and "banana" (case‑insensitive)
        assertEquals("banana", sm.higherKey("apricot"));
    }

    @Test
    void higherKeyWithNullValuesOnlyAffectsKeys() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, null);
        map.put(2, "val");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedSupplier);
        // key 1 should return 2, regardless of the null value stored at 1
        assertEquals(2, sm.higherKey(1));
    }

    @Test
    void higherKeyClassCastExceptionForIncompatibleKeyType() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "a");
        map.put(2, "b");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedSupplier);
        // Supplying a String to an Integer‑keyed map must throw ClassCastException.
        // Use a raw type cast to bypass compile‑time generic checking.
        assertThrows(ClassCastException.class, () -> ((SealableNavigableMap) sm).higherKey("stringKey"));
    }

    @Test
    void higherKeyLengthBasedComparator() {
        Comparator<String> byLength = Comparator.comparingInt(String::length);
        NavigableMap<String, Integer> map = new TreeMap<>(byLength);
        // length 1
        map.put("c", 1);
        // length 2
        map.put("aa", 2);
        // length 4
        map.put("bbbb", 3);
        SealableNavigableMap<String, Integer> sm = new SealableNavigableMap<>(map, sealedSupplier);
        // "abc" (length 3) is greater than "aa" (2) but less than "bbbb" (4)
        assertEquals("bbbb", sm.higherKey("abc"));
    }

    // ---------- Group: higherKey(K) - Exception Scenarios ----------
    @Test
    void higherKeyComparatorThrowsIllegalArgumentException() {
        Comparator<Integer> throwingComparator = (a, b) -> {
            if (a == 5 || b == 5) {
                throw new IllegalArgumentException("Invalid key 5");
            }
            return Integer.compare(a, b);
        };
        NavigableMap<Integer, String> map = new TreeMap<>(throwingComparator);
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedSupplier);
        assertThrows(IllegalArgumentException.class, () -> sm.higherKey(5));
    }

    @Test
    void higherKeyUnsupportedOperationExceptionFromBackingMap() {
        @SuppressWarnings("unchecked")
        NavigableMap<Integer, String> mockMap = mock(NavigableMap.class);
        when(mockMap.higherKey(anyInt())).thenThrow(new UnsupportedOperationException("higherKey not supported"));
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(mockMap, sealedSupplier);
        assertThrows(UnsupportedOperationException.class, () -> sm.higherKey(10));
    }

    @Test
    void higherKeyNullsFirstComparatorAllowsNullKey() {
        NavigableMap<Integer, String> map = new TreeMap<>(Comparator.nullsFirst(Integer::compareTo));
        map.put(null, "null");
        map.put(1, "one");
        map.put(2, "two");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedSupplier);
        // higherKey(null) should return the smallest non‑null key, i.e., 1
        assertEquals(1, sm.higherKey(null));
    }
}
