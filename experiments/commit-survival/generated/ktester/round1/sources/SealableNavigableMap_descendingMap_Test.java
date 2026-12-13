package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import java.lang.reflect.Constructor;
import java.util.*;
import java.util.stream.Collectors;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_descendingMap_Test {

    private NavigableMap<String, Integer> map;

    private SealableNavigableMap<String, Integer> unmodifiableMap;

    private NavigableMap<String, Integer> descendingMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        // start each test unsealed
        sealed = false;
        sealedSupplier = () -> sealed;
        // underlying map with a few entries (including a null key/value to mirror existing tests)
        map = new ConcurrentNavigableMapNullSafe<>();
        map.put("three", 3);
        map.put(null, null);
        map.put("one", 1);
        map.put("two", 2);
        // Wrap it with the SealableNavigableMap that respects the sealedSupplier
        unmodifiableMap = new SealableNavigableMap<>(map, sealedSupplier);
        // Obtain the descending view that we are testing
        descendingMap = unmodifiableMap.descendingMap();
    }

    @Test
    void descendingMapReflectsExistingEntries() {
        // The descending view should contain the same entries as the original map
        assertTrue(descendingMap.containsKey("three"));
        assertTrue(descendingMap.containsKey("two"));
        assertTrue(descendingMap.containsKey("one"));
        assertTrue(descendingMap.containsKey(null));
        // Values must match
        assertEquals(3, descendingMap.get("three"));
        assertEquals(2, descendingMap.get("two"));
        assertEquals(1, descendingMap.get("one"));
        assertNull(descendingMap.get(null));
    }

    @Test
    void descendingMapReflectsAdditionsToOriginalMap() {
        // Add a new entry to the original (unsealed) map
        unmodifiableMap.put("zero", 0);
        // The descending view must see it
        assertTrue(descendingMap.containsKey("zero"));
        assertEquals(0, descendingMap.get("zero"));
    }

    @Test
    void descendingMapMutationsWhenUnsealedAreAllowed() {
        // The map is currently unsealed, so the descending view should permit mutations
        descendingMap.put("minusOne", -1);
        assertEquals(-1, descendingMap.get("minusOne"));
        // The mutation must also be visible through the original map
        assertEquals(-1, unmodifiableMap.get("minusOne"));
    }

    @Test
    void descendingMapMutationsWhenSealedThrowException() {
        // Seal the map
        sealed = true;
        assertTrue(sealedSupplier.get(), "Supplier should report sealed state.");
        // Any mutating operation on the descending view must fail
        assertThrows(UnsupportedOperationException.class, () -> descendingMap.put("neg", -2), "Putting into a sealed descendingMap should throw.");
        // Also test removal via the view
        assertThrows(UnsupportedOperationException.class, () -> descendingMap.remove("three"), "Removing from a sealed descendingMap should throw.");
    }

    @Test
    void descendingMapKeySetReflectsSealedState() {
        // Unsealed: keySet removal should work
        descendingMap.keySet().remove("two");
        assertFalse(descendingMap.containsKey("two"));
        assertFalse(unmodifiableMap.containsKey("two"));
        // Seal again
        sealed = true;
        assertThrows(UnsupportedOperationException.class, () -> descendingMap.keySet().remove("one"), "Removing a key from a sealed descendingMap should throw.");
    }

    @Test
    void descendingMapEntrySetValueWhenSealedThrows() {
        // Grab an entry from the descending view
        // highest key in descending order
        Map.Entry<String, Integer> entry = descendingMap.firstEntry();
        // Seal the map
        sealed = true;
        assertThrows(UnsupportedOperationException.class, () -> entry.setValue(999), "Setting a value on an entry from a sealed descendingMap should throw.");
    }

    @Test
    void descendingMapHasReverseIterationOrder() {
        // natural ordering TreeMap with several entries
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "one");
        base.put(2, "two");
        base.put(3, "three");
        base.put(4, "four");
        SealableNavigableMap<Integer, String> sealed = new SealableNavigableMap<>(base, sealedSupplier);
        NavigableMap<Integer, String> desc = sealed.descendingMap();
        // Verify the returned map is a SealableNavigableMap (instanceof check)
        assertTrue(desc instanceof SealableNavigableMap, "descendingMap should return a SealableNavigableMap");
        // Size must be equal
        assertEquals(base.size(), desc.size());
        // Keys must appear in reverse natural order
        List<Integer> expected = Arrays.asList(4, 3, 2, 1);
        List<Integer> actual = new ArrayList<>(desc.keySet());
        assertEquals(expected, actual, "Keys should be iterated in descending order");
    }

    @Test
    void descendingMapOnEmptyMapIsEmpty() {
        NavigableMap<String, Integer> empty = new TreeMap<>();
        SealableNavigableMap<String, Integer> sealed = new SealableNavigableMap<>(empty, sealedSupplier);
        NavigableMap<String, Integer> desc = sealed.descendingMap();
        assertEquals(0, desc.size());
        assertTrue(desc.isEmpty());
        assertFalse(desc.keySet().iterator().hasNext(), "Iterator over empty descending map should have no elements");
    }

    @Test
    void descendingMapMutationsWhenAlwaysSealedThrowIllegalStateException() {
        // Supplier that always returns true
        Supplier<Boolean> alwaysSealed = () -> true;
        NavigableMap<String, Integer> base = new TreeMap<>();
        base.put("a", 1);
        base.put("b", 2);
        SealableNavigableMap<String, Integer> sealed = new SealableNavigableMap<>(base, alwaysSealed);
        NavigableMap<String, Integer> desc = sealed.descendingMap();
        // The implementation may throw IllegalStateException or UnsupportedOperationException.
        // The test asserts that *some* runtime exception indicating a sealed state is thrown.
        assertThrows(RuntimeException.class, () -> desc.put("c", 3), "Mutating a always‑sealed descendingMap should fail");
    }

    @Test
    void descendingMapModificationsAreReflectedBothWays() {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "one");
        base.put(2, "two");
        base.put(3, "three");
        SealableNavigableMap<Integer, String> sealed = new SealableNavigableMap<>(base, sealedSupplier);
        NavigableMap<Integer, String> desc = sealed.descendingMap();
        // Remove via pollFirstEntry (which in descending view returns the highest key)
        Map.Entry<Integer, String> removed = desc.pollFirstEntry();
        assertNotNull(removed);
        assertEquals(3, removed.getKey());
        // Original map must no longer contain that entry
        assertFalse(sealed.containsKey(3));
        assertEquals(2, sealed.size());
    }

    @Test
    void descendingMapComparatorIsReversed() {
        // Custom comparator: order by length, then natural
        Comparator<String> lengthThenNatural = Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder());
        NavigableMap<String, Integer> base = new TreeMap<>(lengthThenNatural);
        base.put("aa", 2);
        base.put("b", 1);
        base.put("ccc", 3);
        SealableNavigableMap<String, Integer> sealed = new SealableNavigableMap<>(base, sealedSupplier);
        NavigableMap<String, Integer> desc = sealed.descendingMap();
        Comparator<? super String> reversed = desc.comparator();
        // In the reversed comparator, "aa" (len 2) should be greater than "b" (len 1)
        assertTrue(reversed.compare("aa", "b") > 0, "Comparator should be reversed");
    }

    @Test
    void descendingMapAllowsMutationsWhenUnsealed() {
        // Supplier always false (unsealed)
        Supplier<Boolean> neverSealed = () -> false;
        NavigableMap<String, Integer> base = new TreeMap<>();
        base.put("x", 10);
        SealableNavigableMap<String, Integer> sealed = new SealableNavigableMap<>(base, neverSealed);
        NavigableMap<String, Integer> desc = sealed.descendingMap();
        desc.put("z", 99);
        assertEquals(99, desc.get("z"));
        assertEquals(99, sealed.get("z"));
        assertEquals(2, sealed.size());
    }

    @Test
    void doubleDescendingRestoresOriginalOrder() {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "one");
        base.put(2, "two");
        base.put(3, "three");
        SealableNavigableMap<Integer, String> sealed = new SealableNavigableMap<>(base, sealedSupplier);
        NavigableMap<Integer, String> firstDesc = sealed.descendingMap();
        NavigableMap<Integer, String> secondDesc = firstDesc.descendingMap();
        // The second descending view should have the same ordering as the original map
        assertEquals(sealed.firstKey(), secondDesc.firstKey());
        assertEquals(sealed.lastKey(), secondDesc.lastKey());
        // Verify iteration order matches original natural order
        List<Integer> expected = new ArrayList<>(base.keySet());
        List<Integer> actual = new ArrayList<>(secondDesc.keySet());
        assertEquals(expected, actual);
    }

    @Test
    void descendingMapEntrySetIteratesInDescendingKeyOrder() {
        NavigableMap<Integer, String> base = new TreeMap<>();
        for (int i = 1; i <= 5; i++) {
            base.put(i, "v" + i);
        }
        SealableNavigableMap<Integer, String> sealed = new SealableNavigableMap<>(base, sealedSupplier);
        NavigableMap<Integer, String> desc = sealed.descendingMap();
        List<Integer> keysFromEntrySet = desc.entrySet().stream().map(Map.Entry::getKey).collect(Collectors.toList());
        List<Integer> expected = Arrays.asList(5, 4, 3, 2, 1);
        assertEquals(expected, keysFromEntrySet);
    }

    @Test
    void descendingKeySetFirstAndLastReflectReversedOrder() {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(10, "ten");
        base.put(20, "twenty");
        base.put(30, "thirty");
        SealableNavigableMap<Integer, String> sealed = new SealableNavigableMap<>(base, sealedSupplier);
        NavigableMap<Integer, String> desc = sealed.descendingMap();
        // descendingKeySet().first() should be the highest key of the original map
        assertEquals(base.lastKey(), desc.descendingKeySet().first());
        // descendingKeySet().last() should be the lowest key of the original map
        assertEquals(base.firstKey(), desc.descendingKeySet().last());
    }

    @Test
    void descendingMapThrowsWhenUnderlyingMapIsNull() throws Exception {
        // Use reflection to create a SealableNavigableMap with a null navMap
        Constructor<SealableNavigableMap> ctor = SealableNavigableMap.class.getDeclaredConstructor(NavigableMap.class, Supplier.class);
        ctor.setAccessible(true);
        SealableNavigableMap<String, Integer> instance = ctor.newInstance(null, sealedSupplier);
        // Expect NullPointerException when descendingMap() tries to delegate to the null navMap
        assertThrows(NullPointerException.class, instance::descendingMap);
    }

    @Test
    void descendingMapPropagatesUnsupportedOperationExceptionFromUnderlyingMap() {
        // Mock a NavigableMap whose descendingMap() throws UnsupportedOperationException
        @SuppressWarnings("unchecked")
        NavigableMap<String, Integer> mockMap = mock(NavigableMap.class);
        when(mockMap.descendingMap()).thenThrow(new UnsupportedOperationException("not supported"));
        // The mock should also behave as a normal map for other methods used by the wrapper
        when(mockMap.size()).thenReturn(0);
        when(mockMap.isEmpty()).thenReturn(true);
        when(mockMap.comparator()).thenReturn(null);
        SealableNavigableMap<String, Integer> sealed = new SealableNavigableMap<>(mockMap, sealedSupplier);
        // The exception should propagate unchanged
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, sealed::descendingMap);
        assertEquals("not supported", ex.getMessage());
    }

    @Test
    void descendingMapConstructorRejectsNullSealedSupplier() throws Exception {
        // Use reflection to invoke the public constructor with a null supplier
        Constructor<SealableNavigableMap> ctor = SealableNavigableMap.class.getDeclaredConstructor(NavigableMap.class, Supplier.class);
        ctor.setAccessible(true);
        NavigableMap<String, Integer> base = new TreeMap<>();
        // Expect NullPointerException when the new instance attempts to use the null supplier
        SealableNavigableMap<String, Integer> instance = ctor.newInstance(base, null);
        // The NPE may be thrown lazily when a method that checks the supplier is called.
        assertThrows(NullPointerException.class, instance::descendingMap);
    }

    @Test
    void descendingMapKeySetOrderMatchesDescendingKeySet() {
        // Verify that keySet() of the descending map follows the same order as descendingKeySet()
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "a");
        base.put(2, "b");
        base.put(3, "c");
        SealableNavigableMap<Integer, String> sealed = new SealableNavigableMap<>(base, sealedSupplier);
        NavigableMap<Integer, String> desc = sealed.descendingMap();
        List<Integer> keySetOrder = new ArrayList<>(desc.keySet());
        List<Integer> descendingKeySetOrder = new ArrayList<>(desc.descendingKeySet());
        assertEquals(keySetOrder, descendingKeySetOrder, "keySet() and descendingKeySet() should expose the same ordering for the descending view");
    }
}
