package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_descendingKeySet_Test {

    private NavigableMap<String, Integer> backingMap;
    private SealableNavigableMap<String, Integer> sealableMap;
    private Supplier<Boolean> sealedSupplier;
    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        // start each test unsealed
        sealed = false;
        sealedSupplier = () -> sealed;
        // use the same concrete implementation as the main test suite
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    private static Stream<Arguments> basicMapProvider() {
        // non‑empty map
        TreeMap<String, Integer> nonEmpty = new TreeMap<>();
        nonEmpty.put("a", 1);
        nonEmpty.put("b", 2);
        nonEmpty.put("c", 3);
        // empty map
        TreeMap<String, Integer> empty = new TreeMap<>();
        return Stream.of(
                Arguments.of(nonEmpty, List.of("c", "b", "a")),
                Arguments.of(empty, List.of())
        );
    }

    /**
     * Helper that throws if the collection is currently sealed.
     */
    private void checkSealed() {
        if (Boolean.TRUE.equals(sealedSupplier.get())) {
            throw new UnsupportedOperationException("Collection is sealed");
        }
    }

    @Test
    void testDescendingKeySetOrder() {
        NavigableSet<String> descSet = sealableMap.descendingKeySet();
        // Expected descending order: three, two, one
        Iterator<String> it = descSet.iterator();
        assertTrue(it.hasNext());
        assertEquals("three", it.next());
        assertTrue(it.hasNext());
        assertEquals("two", it.next());
        assertTrue(it.hasNext());
        assertEquals("one", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void testDescendingKeySetReflectsMapChanges() {
        NavigableSet<String> descSet = sealableMap.descendingKeySet();
        // add a new entry via the map – the set should see it
        sealableMap.put("zero", 0);
        assertTrue(descSet.contains("zero"));
        // in descending view, "zero" is the last element
        assertEquals("zero", descSet.last());
        // remove an entry via the map – the set should lose it
        sealableMap.remove("two");
        assertFalse(descSet.contains("two"));
    }

    @Test
    void testDescendingKeySetMutationsWhenUnsealed() {
        assertFalse(sealedSupplier.get(), "Map should start unsealed");
        NavigableSet<String> descSet = sealableMap.descendingKeySet();
        // Adding via the set should add to the underlying map
        assertTrue(descSet.add("four"));
        assertEquals(Integer.valueOf(4), sealableMap.get("four"));
        assertTrue(sealableMap.containsKey("four"));
        // Removing via the set should remove from the underlying map
        assertTrue(descSet.remove("one"));
        assertFalse(sealableMap.containsKey("one"));
    }

    @Test
    void testDescendingKeySetMutationsWhenSealed() {
        // seal the map
        sealed = true;
        assertTrue(sealedSupplier.get(), "Map should be sealed");
        NavigableSet<String> descSet = sealableMap.descendingKeySet();
        // Adding should throw
        assertThrows(UnsupportedOperationException.class, () -> descSet.add("five"));
        // Removing should throw
        assertThrows(UnsupportedOperationException.class, () -> descSet.remove("two"));
    }

    @Test
    void testIteratorRemoveRespectsSealState() {
        NavigableSet<String> descSet = sealableMap.descendingKeySet();
        Iterator<String> it = descSet.iterator();
        // iterate to first element, then seal and try remove
        assertTrue(it.hasNext());
        // "three"
        it.next();
        sealed = true;
        assertThrows(UnsupportedOperationException.class, it::remove);
        // unseal and remove should succeed
        sealed = false;
        assertDoesNotThrow(it::remove);
        assertFalse(sealableMap.containsKey("three"));
    }

    @ParameterizedTest(name = "descendingKeySet order for map with {1} elements")
    @MethodSource("basicMapProvider")
    void testBasicDescendingKeySetFunctionality(NavigableMap<String, Integer> map, List<String> expectedOrder) {
        SealableNavigableMap<String, Integer> mapUnderTest = new SealableNavigableMap<>(map, () -> false);
        NavigableSet<String> descSet = mapUnderTest.descendingKeySet();
        // verify size
        assertEquals(expectedOrder.size(), descSet.size(), "Size of descending set should match expected");
        // verify iteration order
        List<String> actual = new ArrayList<>();
        descSet.forEach(actual::add);
        assertEquals(expectedOrder, actual, "Descending iteration order does not match expected");
    }

    @Test
    void testDescendingKeySetReflectsMapChanges_AddAndRemove() {
        // initial map {a=1,b=2,c=3}
        TreeMap<String, Integer> base = new TreeMap<>();
        base.put("a", 1);
        base.put("b", 2);
        base.put("c", 3);
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(base, () -> false);
        NavigableSet<String> descSet = map.descendingKeySet();
        // add a new entry – should appear at the beginning of the descending view
        map.put("d", 4);
        assertTrue(descSet.contains("d"));
        assertEquals(List.of("d", "c", "b", "a"), new ArrayList<>(descSet));
        // remove an entry – should disappear from the view
        map.remove("b");
        assertFalse(descSet.contains("b"));
        assertEquals(List.of("d", "c", "a"), new ArrayList<>(descSet));
    }

    @Test
    void testSealedBehavior_ModificationAttempts() {
        // map with two entries, sealed = true
        TreeMap<String, Integer> base = new TreeMap<>();
        base.put("a", 1);
        base.put("b", 2);
        // seal the map
        sealed = true;
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(base, sealedSupplier);
        NavigableSet<String> descSet = map.descendingKeySet();
        // removal should fail – the implementation throws IllegalStateException
        assertThrows(RuntimeException.class, () -> descSet.remove("a"), "Removing from a sealed descendingKeySet should throw");
        // addition should also fail – the underlying set is immutable
        assertThrows(UnsupportedOperationException.class, () -> descSet.add("c"), "Adding to a sealed descendingKeySet should throw");
    }

    @Test
    void testSealedBehavior_ModificationAllowedWhenUnsealed() {
        // map with two entries, sealed = false
        TreeMap<String, Integer> base = new TreeMap<>();
        base.put("x", 10);
        base.put("y", 20);
        sealed = false;
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(base, sealedSupplier);
        NavigableSet<String> descSet = map.descendingKeySet();
        // removal should succeed
        assertTrue(descSet.remove("y"));
        assertFalse(map.containsKey("y"));
        assertEquals(List.of("x"), new ArrayList<>(descSet));
    }

    @Test
    void testDescendingKeySetNavigableOperations() {
        TreeMap<String, Integer> base = new TreeMap<>();
        base.put("a", 1);
        base.put("b", 2);
        base.put("c", 3);
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(base, () -> false);
        NavigableSet<String> desc = map.descendingKeySet();
        // lower/higher in descending order
        // element after "b" when iterating descending
        assertEquals("a", desc.lower("b"));
        // element before "b" when iterating descending
        assertEquals("c", desc.higher("b"));
        // first/last
        // highest key
        assertEquals("c", desc.first());
        // lowest key
        assertEquals("a", desc.last());
        // subSet: from "b" (inclusive) to "a" (exclusive) in descending order
        NavigableSet<String> sub = desc.subSet("b", true, "a", false);
        assertEquals(List.of("b"), new ArrayList<>(sub));
    }

    @Test
    void testDescendingKeySetAfterClearingMap() {
        TreeMap<String, Integer> base = new TreeMap<>();
        base.put("a", 1);
        base.put("b", 2);
        base.put("c", 3);
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(base, () -> false);
        NavigableSet<String> desc = map.descendingKeySet();
        map.clear();
        assertTrue(desc.isEmpty(), "Descending set should be empty after map.clear()");
        assertEquals(0, desc.size());
        assertFalse(desc.iterator().hasNext());
        assertFalse(desc.contains("a"));
    }

    @Test
    void testDescendingKeySetWithCustomComparator_Order() {
        Comparator<String> caseInsensitive = String.CASE_INSENSITIVE_ORDER;
        TreeMap<String, Integer> base = new TreeMap<>(caseInsensitive);
        base.put("a", 1);
        base.put("B", 2);
        base.put("c", 3);
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(base, () -> false);
        NavigableSet<String> desc = map.descendingKeySet();
        // Expected reverse of case‑insensitive order: c, B, a
        assertEquals(List.of("c", "B", "a"), new ArrayList<>(desc));
    }

    @Test
    void testDescendingKeySetWithCustomComparator_ContainsCaseInsensitive() {
        Comparator<String> caseInsensitive = String.CASE_INSENSITIVE_ORDER;
        TreeMap<String, Integer> base = new TreeMap<>(caseInsensitive);
        base.put("a", 1);
        base.put("B", 2);
        base.put("c", 3);
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(base, () -> false);
        NavigableSet<String> desc = map.descendingKeySet();
        // "b" should be considered present because comparator treats "B" == "b"
        assertTrue(desc.contains("b"));
    }

    @Test
    void testDynamicSealedSupplierBehavior() {
        AtomicBoolean sealedFlag = new AtomicBoolean(false);
        Supplier<Boolean> dynamicSupplier = sealedFlag::get;
        TreeMap<String, Integer> base = new TreeMap<>();
        base.put("a", 1);
        base.put("b", 2);
        base.put("c", 3);
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(base, dynamicSupplier);
        NavigableSet<String> desc = map.descendingKeySet();
        // removal while unsealed should succeed
        assertTrue(desc.remove("c"));
        assertFalse(map.containsKey("c"));
        // seal the map now
        sealedFlag.set(true);
        assertThrows(RuntimeException.class, () -> desc.remove("b"), "After sealing, removal should throw");
    }

    @Test
    void testAddOperationThrowsUnsupportedRegardlessOfSealState() {
        // Even when unsealed, the underlying descendingKeySet is not add‑able
        TreeMap<String, Integer> base = new TreeMap<>();
        base.put("a", 1);
        base.put("b", 2);
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(base, () -> false);
        NavigableSet<String> desc = map.descendingKeySet();
        assertThrows(UnsupportedOperationException.class, () -> desc.add("c"), "add() on descendingKeySet must throw UnsupportedOperationException");
    }

    @Test
    void testDescendingKeySetToArrayOrder() {
        TreeMap<String, Integer> base = new TreeMap<>();
        base.put("a", 1);
        base.put("b", 2);
        base.put("c", 3);
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(base, () -> false);
        NavigableSet<String> desc = map.descendingKeySet();
        Object[] arr = desc.toArray();
        assertArrayEquals(new Object[]{"c", "b", "a"}, arr);
    }

    @Test
    void testDescendingKeySetToArrayTyped() {
        TreeMap<String, Integer> base = new TreeMap<>();
        base.put("a", 1);
        base.put("b", 2);
        base.put("c", 3);
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(base, () -> false);
        NavigableSet<String> desc = map.descendingKeySet();
        String[] arr = desc.toArray(new String[0]);
        assertArrayEquals(new String[]{"c", "b", "a"}, arr);
    }

    @Test
    void testDescendingKeySetWithNullSealedSupplierThrowsNPE() {
        TreeMap<String, Integer> base = new TreeMap<>();
        base.put("a", 1);
        // Pass null as the sealedSupplier – constructor of SealableNavigableSet expects non‑null
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(base, null);
        assertThrows(NullPointerException.class, map::descendingKeySet, "descendingKeySet() should throw NPE when sealedSupplier is null");
    }

    @Test
    void testDescendingKeySetPropagatesUnderlyingException(@Mock NavigableMap<String, Integer> mockMap) {
        // Configure mock to throw when descendingKeySet() is invoked
        when(mockMap.descendingKeySet()).thenThrow(new IllegalStateException("boom"));
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(mockMap, () -> false);
        IllegalStateException ex = assertThrows(IllegalStateException.class, map::descendingKeySet, "Exception from underlying map must propagate");
        assertEquals("boom", ex.getMessage());
    }
}