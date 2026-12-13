package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_headMap_2_Test {

    private NavigableMap<String, Integer> map;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        sealed = false;
        sealedSupplier = () -> sealed;
        // Use the same underlying map implementation as the production tests
        map = new ConcurrentNavigableMapNullSafe<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        map.put("four", 4);
        // null key is allowed by the underlying map
        map.put(null, null);
        sealableMap = new SealableNavigableMap<>(map, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the pattern consistent
        map = null;
        sealableMap = null;
        sealedSupplier = null;
    }

    @Test
    void headMapExclusiveDoesNotContainToKey() {
        // toKey = "two", inclusive = false → keys strictly less than "two"
        NavigableMap<String, Integer> head = sealableMap.headMap("two", false);
        assertTrue(head.containsKey("one"), "Head map should contain key \"one\"");
        assertFalse(head.containsKey("two"), "Head map should NOT contain the exclusive toKey \"two\"");
        assertFalse(head.containsKey("three"), "Head map should not contain keys beyond the toKey");
        // The null key is considered less than any non‑null key in the underlying map
        assertTrue(head.containsKey(null), "Head map should contain the null key");
    }

    @Test
    void headMapInclusiveContainsToKey() {
        // toKey = "two", inclusive = true → keys less than or equal to "two"
        NavigableMap<String, Integer> head = sealableMap.headMap("two", true);
        assertTrue(head.containsKey("one"), "Head map should contain key \"one\"");
        assertTrue(head.containsKey("two"), "Head map should contain the inclusive toKey \"two\"");
        assertFalse(head.containsKey("three"), "Head map should not contain keys beyond the toKey");
    }

    @Test
    void headMapReflectsUnderlyingChangesWithinRange() {
        NavigableMap<String, Integer> head = sealableMap.headMap("three", false);
        // Initially contains "one" and "two"
        assertEquals(2, head.size());
        // Add a new key that falls within the range
        sealableMap.put("two-and-a-half", 25);
        assertTrue(head.containsKey("two-and-a-half"));
        assertEquals(3, head.size());
        // Add a key outside the range – should not appear in the view
        sealableMap.put("four", 4);
        assertFalse(head.containsKey("four"));
        assertEquals(3, head.size());
    }

    @Test
    void headMapIsImmutableWhenSealed() {
        // Obtain a view before sealing
        NavigableMap<String, Integer> head = sealableMap.headMap("three", true);
        // Seal the map
        sealed = true;
        assertTrue(sealedSupplier.get(), "Supplier should now report sealed");
        // Mutating through the view must throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> head.put("zero", 0));
        assertThrows(UnsupportedOperationException.class, () -> head.remove("one"));
        assertThrows(UnsupportedOperationException.class, head::clear);
    }

    @Test
    void headMapAllowsMutationsWhenUnsealed() {
        // Obtain a view while unsealed
        NavigableMap<String, Integer> head = sealableMap.headMap("three", true);
        // Mutate through the view
        head.put("zero", 0);
        assertTrue(sealableMap.containsKey("zero"));
        assertEquals(Integer.valueOf(0), sealableMap.get("zero"));
        // Remove through the view
        head.remove("one");
        assertFalse(sealableMap.containsKey("one"));
    }

    /**
     * Parameterised test for the basic inclusive / exclusive behaviour
     * using an Integer→String map (keys 1‑4, values A‑D).
     */
    @ParameterizedTest(name = "headMap(toKey={0}, inclusive={1}) → size={2}")
    @CsvSource({ // toKey, inclusive, expectedSize, expectedEntries (comma‑separated)
    "3, true, 3, 1=A;2=B;3=C", "3, false, 2, 1=A;2=B", "0, true, 0, ", "5, false, 4, 1=A;2=B;3=C;4=D" })
    void headMapBasicFunctionality(int toKey, boolean inclusive, int expectedSize, String expectedEntries) {
        // Arrange: map with natural ordering of Integer keys
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "A");
        base.put(2, "B");
        base.put(3, "C");
        base.put(4, "D");
        Supplier<Boolean> alwaysUnsealed = () -> false;
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(base, alwaysUnsealed);
        // Act
        NavigableMap<Integer, String> head = sm.headMap(toKey, inclusive);
        // Assert size
        assertEquals(expectedSize, head.size(), () -> "Expected size " + expectedSize + " for headMap(" + toKey + ", " + inclusive + ")");
        // Assert content
        Map<Integer, String> expectedMap = new LinkedHashMap<>();
        if (!expectedEntries.isBlank()) {
            for (String pair : expectedEntries.split(";")) {
                String[] kv = pair.split("=");
                expectedMap.put(Integer.valueOf(kv[0]), kv[1]);
            }
        }
        assertEquals(expectedMap, head, "Content of headMap does not match expectation");
    }

    @Test
    void headMapNullToKeyThrowsNPE() {
        // Underlying map with natural ordering of Integer keys
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "A");
        Supplier<Boolean> alwaysUnsealed = () -> false;
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(base, alwaysUnsealed);
        // NullPointerException is mandated by NavigableMap contract
        assertThrows(NullPointerException.class, () -> sm.headMap(null, true));
    }

    @Test
    void headMapModificationReflectedInUnderlyingMap() {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "A");
        base.put(2, "B");
        base.put(3, "C");
        base.put(4, "D");
        Supplier<Boolean> alwaysUnsealed = () -> false;
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(base, alwaysUnsealed);
        NavigableMap<Integer, String> head = sm.headMap(3, true);
        // Mutate through the view
        head.put(2, "Z");
        // Verify underlying map sees the change
        assertEquals("Z", sm.get(2));
        assertEquals("Z", base.get(2));
    }

    @Test
    void headMapModificationWhenSealedThrowsIllegalStateException() {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "A");
        base.put(2, "B");
        base.put(3, "C");
        base.put(4, "D");
        // Use an AtomicBoolean so we can flip the sealed state after view creation
        AtomicBoolean sealedFlag = new AtomicBoolean(false);
        Supplier<Boolean> supplier = sealedFlag::get;
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(base, supplier);
        NavigableMap<Integer, String> head = sm.headMap(3, true);
        // Seal the map now
        sealedFlag.set(true);
        assertTrue(supplier.get());
        // Any mutating operation on the view must fail
        assertThrows(IllegalStateException.class, () -> head.put(2, "Z"));
        assertThrows(IllegalStateException.class, () -> head.remove(1));
        assertThrows(IllegalStateException.class, head::clear);
    }

    @ParameterizedTest(name = "edge case: toKey={0}, inclusive={1} → expected size={2}")
    @CsvSource({ // toKey, inclusive, expectedSize, expectedEntries
    "1, true, 1, 1=A", "1, false, 0, ", "4, true, 4, 1=A;2=B;3=C;4=D", "4, false, 3, 1=A;2=B;3=C", "2, false, 1, 1=A", "2, true, 2, 1=A;2=B" })
    void headMapEdgeCases(int toKey, boolean inclusive, int expectedSize, String expectedEntries) {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "A");
        base.put(2, "B");
        base.put(3, "C");
        base.put(4, "D");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(base, () -> false);
        NavigableMap<Integer, String> head = sm.headMap(toKey, inclusive);
        assertEquals(expectedSize, head.size());
        Map<Integer, String> expected = new LinkedHashMap<>();
        if (!expectedEntries.isBlank()) {
            for (String pair : expectedEntries.split(";")) {
                String[] kv = pair.split("=");
                expected.put(Integer.valueOf(kv[0]), kv[1]);
            }
        }
        assertEquals(expected, head);
    }

    @Test
    void headMapOnEmptyOriginalMapReturnsEmptyView() {
        NavigableMap<Integer, String> emptyBase = new TreeMap<>();
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(emptyBase, () -> false);
        NavigableMap<Integer, String> head = sm.headMap(10, true);
        assertTrue(head.isEmpty(), "Head map of an empty underlying map must be empty");
        assertEquals(0, head.size());
    }

    @Test
    void headMapWithReverseComparator() {
        // Reverse order comparator (largest key first)
        Comparator<Integer> reverse = Comparator.reverseOrder();
        NavigableMap<Integer, String> base = new TreeMap<>(reverse);
        base.put(1, "A");
        base.put(2, "B");
        base.put(3, "C");
        base.put(4, "D");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(base, () -> false);
        // In reverse order, headMap(3, true) returns keys >=3 (i.e., 4 and 3)
        NavigableMap<Integer, String> head = sm.headMap(3, true);
        // Expected order: 4 then 3
        List<Integer> expectedOrder = List.of(4, 3);
        assertEquals(expectedOrder, new ArrayList<>(head.keySet()), "Reverse comparator should preserve descending order in the view");
        assertEquals(2, head.size());
        assertEquals("D", head.get(4));
        assertEquals("C", head.get(3));
    }

    @Test
    void headMapNestedViewIntersection() {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "A");
        base.put(2, "B");
        base.put(3, "C");
        base.put(4, "D");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(base, () -> false);
        // First view: up to 3 inclusive → {1,2,3}
        NavigableMap<Integer, String> first = sm.headMap(3, true);
        // Second view on the first: up to 2 exclusive → should leave only {1}
        NavigableMap<Integer, String> second = first.headMap(2, false);
        assertEquals(1, second.size());
        assertTrue(second.containsKey(1));
        assertFalse(second.containsKey(2));
        assertFalse(second.containsKey(3));
    }

    @Test
    void headMapSealedBehaviorAfterViewCreation() {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "A");
        base.put(2, "B");
        base.put(3, "C");
        base.put(4, "D");
        AtomicBoolean sealedFlag = new AtomicBoolean(false);
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(base, sealedFlag::get);
        // Create view while unsealed
        NavigableMap<Integer, String> view = sm.headMap(3, true);
        // Seal after creation
        sealedFlag.set(true);
        assertTrue(sealedFlag.get());
        // Mutating the view must now fail
        assertThrows(IllegalStateException.class, () -> view.put(2, "Z"));
    }

    @Test
    void headMapClassCastExceptionWhenKeyTypeMismatch() {
        // Underlying map expects String keys (natural order)
        NavigableMap<String, Integer> base = new TreeMap<>();
        base.put("one", 1);
        base.put("two", 2);
        SealableNavigableMap<String, Integer> sm = new SealableNavigableMap<>(base, () -> false);
        // Supplying an Integer should cause ClassCastException per NavigableMap contract
        assertThrows(ClassCastException.class, () -> ((SealableNavigableMap) sm).headMap((Integer) 1, true));
    }

    @Test
    void headMapClassCastExceptionWithCustomComparator() {
        // Comparator that expects Integer keys only
        Comparator<Integer> intComparator = Comparator.naturalOrder();
        NavigableMap<Integer, String> base = new TreeMap<>(intComparator);
        base.put(1, "A");
        base.put(2, "B");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(base, () -> false);
        // Passing a String key violates the comparator's expectations
        assertThrows(ClassCastException.class, () -> ((SealableNavigableMap) sm).headMap((Object) "key", false));
    }

    @Test
    void headMapComparatorRuntimeExceptionPropagation() {
        // Comparator that throws RuntimeException when comparing value 3
        Comparator<Integer> exploding = (a, b) -> {
            if (a == 3 || b == 3) {
                throw new RuntimeException("Comparator failure for key 3");
            }
            return Integer.compare(a, b);
        };
        NavigableMap<Integer, String> base = new TreeMap<>(exploding);
        base.put(1, "A");
        base.put(2, "B");
        base.put(3, "C");
        base.put(4, "D");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(base, () -> false);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> sm.headMap(3, true));
        assertEquals("Comparator failure for key 3", ex.getMessage());
    }

    @Test
    void headMapViewCreationWhenSealedSucceeds() {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "A");
        base.put(2, "B");
        base.put(3, "C");
        Supplier<Boolean> alwaysSealed = () -> true;
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(base, alwaysSealed);
        // Creating a view must not throw even though the map is sealed
        assertDoesNotThrow(() -> sm.headMap(2, true));
        NavigableMap<Integer, String> head = sm.headMap(2, true);
        assertEquals(2, head.size());
        assertTrue(head.containsKey(1));
        assertTrue(head.containsKey(2));
    }
}
