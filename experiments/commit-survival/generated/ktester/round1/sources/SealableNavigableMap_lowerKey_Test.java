package com.cedarsoftware.util;

import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_lowerKey_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        // start un‑sealed for each test
        sealed = false;
        sealedSupplier = () -> sealed;
        // use the same concrete implementation that the production code expects
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        // a null entry is allowed by the underlying map – it does not affect lowerKey logic
        backingMap.put(null, null);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    private static Stream<Arguments> numericLowerKeyScenarios() {
        return Stream.of(// empty map
        Arguments.of(Collections.emptyNavigableMap(), 5, null, "Empty backing map: lowerKey should return null for any key because there are no entries."), // single‑element map (key 20)
        Arguments.of(mapOf(20, "v"), 10, null, "Single‑element map with key=20: lowerKey(10) returns null because there is no key less than 10."), Arguments.of(mapOf(20, "v"), 25, 20, "Single‑element map with key=20: lowerKey(25) returns 20 (greater key)."), Arguments.of(mapOf(20, "v"), 20, null, "Single‑element map with key=20: lowerKey(20) returns null because keys are equal."), // multiple keys 10,20,30
        Arguments.of(mapOf(10, "a", 20, "b", 30, "c"), 30, 20, "lowerKey(30) should return 20."), Arguments.of(mapOf(10, "a", 20, "b", 30, "c"), 25, 20, "lowerKey(25) should return 20."), Arguments.of(mapOf(10, "a", 20, "b", 30, "c"), 5, null, "lowerKey(5) returns null because all keys are greater."), Arguments.of(mapOf(10, "a", 20, "b", 30, "c"), 40, 30, "Key greater than maximum returns greatest key (30)."), Arguments.of(mapOf(10, "a", 20, "b", 30, "c"), 15, 10, "Key between first two keys returns 10."), // negative keys
        Arguments.of(mapOf(-30, "n", -20, "m", -10, "l"), -15, -20, "Negative keys: lowerKey(-15) returns -20."));
    }

    private static Stream<Arguments> stringLowerKeyScenarios() {
        return Stream.of(Arguments.of(mapOfStringInteger("a", 1, "b", 2, "c", 3), "b", "a", "lowerKey(\"b\") returns \"a\"."), Arguments.of(mapOfStringInteger("a", 1, "b", 2, "c", 3), "a", null, "lowerKey(\"a\") returns null because there is no smaller key."));
    }

    @Test
    void lowerKeyReturnsGreatestKeyLessThanGivenKey() {
        assertEquals("one", sealableMap.lowerKey("two"), "lowerKey should return the greatest key strictly less than the argument");
        assertEquals("two", sealableMap.lowerKey("three"));
        assertNull(sealableMap.lowerKey("one"), "lowerKey should return null when there is no smaller key");
        assertNull(sealableMap.lowerKey("0"), "lowerKey should return null when the argument is smaller than the smallest key");
    }

    @Test
    void lowerKeyReflectsNewlyAddedEntries() {
        // add a key that becomes the new lower bound for "one"
        sealableMap.put("zero", 0);
        assertEquals("zero", sealableMap.lowerKey("one"), "After inserting a smaller key, lowerKey should reflect the change");
        // add a key between existing ones
        sealableMap.put("one-and-a-half", 15);
        assertEquals("one", sealableMap.lowerKey("one-and-a-half"), "lowerKey should correctly locate the predecessor after intermediate insertions");
    }

    @Test
    void lowerKeyWorksWhenMapIsSealed() {
        // seal the map – read‑only operations must still succeed
        sealed = true;
        assertTrue(sealedSupplier.get(), "sanity check – supplier reflects the sealed flag");
        assertEquals("one", sealableMap.lowerKey("two"), "lowerKey must remain functional even when the map is sealed");
    }

    @Test
    void lowerKeyWithNullArgumentThrowsNullPointerException() {
        // The underlying NavigableMap implementation throws NPE for a null key;
        // we verify that the wrapper propagates the same behaviour.
        assertThrows(NullPointerException.class, () -> sealableMap.lowerKey(null));
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("numericLowerKeyScenarios")
    void lowerKeyNumericScenarios(NavigableMap<Integer, String> map, Integer key, Integer expected, String description) {
        // Build a SealableNavigableMap wrapping the supplied map.
        Supplier<Boolean> dummySealSupplier = () -> false;
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, dummySealSupplier);
        if (expected == null) {
            assertNull(sm.lowerKey(key), description);
        } else {
            assertEquals(expected, sm.lowerKey(key), description);
        }
        // Verify that the map size is unchanged (method must be read‑only)
        assertEquals(map.size(), sm.size(), "lowerKey must not modify the map");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("stringLowerKeyScenarios")
    void lowerKeyStringScenarios(NavigableMap<String, Integer> map, String key, String expected, String description) {
        Supplier<Boolean> dummySealSupplier = () -> false;
        SealableNavigableMap<String, Integer> sm = new SealableNavigableMap<>(map, dummySealSupplier);
        if (expected == null) {
            assertNull(sm.lowerKey(key), description);
        } else {
            assertEquals(expected, sm.lowerKey(key), description);
        }
    }

    @Test
    void lowerKeyWithCustomReverseComparator() {
        // natural order keys: 10,20,30 but comparator reverses order
        Comparator<Integer> reverse = Comparator.reverseOrder();
        NavigableMap<Integer, String> reverseMap = new TreeMap<>(reverse);
        reverseMap.put(10, "a");
        reverseMap.put(20, "b");
        reverseMap.put(30, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(reverseMap, () -> false);
        // In reverse order, 30 < 20 < 10, so lowerKey(20) should be 30
        assertEquals(30, sm.lowerKey(20), "Reverse comparator: lowerKey(20) should return 30");
    }

    @Test
    void lowerKeyPropagatesUnsupportedOperationException() {
        // Mock a NavigableMap whose lowerKey throws UnsupportedOperationException
        @SuppressWarnings("unchecked")
        NavigableMap<Integer, String> mockMap = mock(NavigableMap.class);
        when(mockMap.lowerKey(anyInt())).thenThrow(new UnsupportedOperationException("not supported"));
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(mockMap, () -> false);
        assertThrows(UnsupportedOperationException.class, () -> sm.lowerKey(10), "lowerKey should propagate UnsupportedOperationException from the backing map");
    }

    @Test
    void lowerKeyPropagatesIllegalArgumentExceptionFromComparator() {
        // Comparator that rejects negative keys by throwing IllegalArgumentException
        Comparator<Integer> strictPositive = (a, b) -> {
            if (a < 0 || b < 0)
                throw new IllegalArgumentException("negative keys not allowed");
            return Integer.compare(a, b);
        };
        NavigableMap<Integer, String> map = new TreeMap<>(strictPositive);
        map.put(10, "a");
        map.put(20, "b");
        map.put(30, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        assertThrows(IllegalArgumentException.class, () -> sm.lowerKey(-5), "lowerKey should bubble up IllegalArgumentException thrown by the comparator");
    }

    @Test
    void lowerKeyWithIncomparableKeyTypeThrowsClassCastException() {
        // Map expects Integer keys; we pass a String.
        NavigableMap<Integer, String> intMap = new TreeMap<>();
        intMap.put(10, "a");
        intMap.put(20, "b");
        intMap.put(30, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(intMap, () -> false);
        assertThrows(ClassCastException.class, () -> sm.lowerKey((Integer) (Object) "stringKey"), "Supplying a key of incompatible type must result in ClassCastException");
    }

    @Test
    void lowerKeyWhenLowerKeyMapsToNullValue() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(10, "a");
        // null value
        map.put(20, null);
        map.put(30, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        // The value being null does not affect the key returned.
        assertEquals(20, sm.lowerKey(25), "lowerKey should return the key even if its associated value is null");
    }

    /**
     * Convenience var‑args builder for Integer→String maps used in tests.
     */
    @SafeVarargs
    private static NavigableMap<Integer, String> mapOf(Object... entries) {
        NavigableMap<Integer, String> map = new TreeMap<>();
        for (int i = 0; i < entries.length; i += 2) {
            Integer k = (Integer) entries[i];
            String v = (String) entries[i + 1];
            map.put(k, v);
        }
        return map;
    }

    /**
     * Convenience var‑args builder for String→Integer maps used in tests.
     */
//     @SafeVarargs
//     private static NavigableMap<String, Integer> mapOf(Object... entries) {
//         NavigableMap<String, Integer> map = new TreeMap<>();
//         for (int i = 0; i < entries.length; i += 2) {
//             String k = (String) entries[i];
//             Integer v = (Integer) entries[i + 1];
//             map.put(k, v);
//         }
//         return map;
//     }

    /**
     * Convenience var‑args builder for String→Integer maps used in tests.
     */
    @SafeVarargs
    private static NavigableMap<String, Integer> mapOfStringInteger(Object... entries) {
        NavigableMap<String, Integer> map = new TreeMap<>();
        for (int i = 0; i < entries.length; i += 2) {
            String k = (String) entries[i];
            Integer v = (Integer) entries[i + 1];
            map.put(k, v);
        }
        return map;
    }
}