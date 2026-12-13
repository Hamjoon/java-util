package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_hashCode_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    // -----------------------------------------------------------------
    private static class UnsupportedHashCodeMap<K, V> extends TreeMap<K, V> {

        @Override
        public int hashCode() {
            throw new UnsupportedOperationException("unsupported");
        }
    }

    private static class IllegalStateHashCodeMap<K, V> extends TreeMap<K, V> {

        @Override
        public int hashCode() {
            throw new IllegalStateException("illegal state");
        }
    }

    private static class ConcurrentModificationHashCodeMap<K, V> extends TreeMap<K, V> {

        @Override
        public int hashCode() {
            throw new ConcurrentModificationException("concurrent modification");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // start unsealed for each test
        sealed = false;
        sealedSupplier = () -> sealed;
        // use the same concrete implementation that the library provides
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        // default entries used by many tests; individual tests may clear or replace them
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        // the map permits a null key/value
        backingMap.put(null, null);
        // construct the SealableNavigableMap that delegates to the backing map
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @Test
    void hashCodeDelegatesToUnderlyingMapWhenUnsealed() {
        assertFalse(sealedSupplier.get(), "Map should start unsealed.");
        assertEquals(backingMap.hashCode(), sealableMap.hashCode(), "hashCode() must return the backing map's hashCode when unsealed.");
    }

    @Test
    void hashCodeDelegatesToUnderlyingMapWhenSealed() {
        // switch to sealed mode
        sealed = true;
        assertTrue(sealedSupplier.get(), "Map should be sealed.");
        assertEquals(backingMap.hashCode(), sealableMap.hashCode(), "hashCode() must return the backing map's hashCode even when sealed.");
    }

    @Test
    void hashCodeReflectsMutations() {
        // initial hashCode
        int initial = sealableMap.hashCode();
        // add an entry
        backingMap.put("four", 4);
        assertEquals(backingMap.hashCode(), sealableMap.hashCode(), "hashCode() must reflect additions to the underlying map.");
        // remove an entry
        backingMap.remove("two");
        assertEquals(backingMap.hashCode(), sealableMap.hashCode(), "hashCode() must reflect removals from the underlying map.");
        // ensure the value actually changed
        assertNotEquals(initial, sealableMap.hashCode(), "hashCode() should change after the map content changes.");
    }

    @Test
    void hashCodeIsConsistentAcrossCalls() {
        int first = sealableMap.hashCode();
        int second = sealableMap.hashCode();
        int third = sealableMap.hashCode();
        assertEquals(first, second, "hashCode() must be consistent across multiple invocations.");
        assertEquals(second, third, "hashCode() must be consistent across multiple invocations.");
    }

    @Test
    void hashCodeMatchesWhenCreatedWithEmptyMap() {
        // create an empty backing map
        NavigableMap<String, Integer> emptyMap = new ConcurrentNavigableMapNullSafe<>();
        SealableNavigableMap<String, Integer> emptySealable = new SealableNavigableMap<>(emptyMap, sealedSupplier);
        assertEquals(emptyMap.hashCode(), emptySealable.hashCode(), "hashCode() of an empty SealableNavigableMap must match the empty backing map.");
    }

    @Test
    void hashCodeEmptyUnderlyingMap() {
        // ensure truly empty
        backingMap.clear();
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
        assertEquals(0, sealableMap.hashCode(), "Empty underlying NavigableMap – hashCode() should return 0.");
    }

    @Test
    void hashCodeSingleEntry() {
        backingMap.clear();
        backingMap.put("a", 1);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
        // ("a".hashCode() ^ 1) = 96 according to the test description
        assertEquals(96, sealableMap.hashCode(), "Single entry (\"a\"→1) should produce hashCode 96.");
    }

    @Test
    void hashCodeTwoEntries() {
        backingMap.clear();
        backingMap.put("a", 1);
        backingMap.put("b", 2);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
        assertEquals(192, sealableMap.hashCode(), "Two entries (\"a\"→1, \"b\"→2) should produce hashCode 192.");
    }

    @Test
    void hashCodeThreeEntries() {
        backingMap.clear();
        backingMap.put("a", 1);
        backingMap.put("b", 2);
        backingMap.put("c", 3);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
        assertEquals(288, sealableMap.hashCode(), "Three entries (\"a\"→1, \"b\"→2, \"c\"→3) should produce hashCode 288.");
    }

    @Test
    void hashCodeAfterRemoval() {
        backingMap.clear();
        backingMap.put("a", 1);
        backingMap.put("b", 2);
        backingMap.put("c", 3);
        // remove "a"
        backingMap.remove("a");
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
        assertEquals(192, sealableMap.hashCode(), "After removing entry \"a\" from three‑entry map, hashCode should be 192.");
    }

    @Test
    void hashCodeDeterministicWhenUnmodified() {
        backingMap.clear();
        backingMap.put("a", 1);
        backingMap.put("b", 2);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
        int first = sealableMap.hashCode();
        int second = sealableMap.hashCode();
        assertEquals(first, second, "hashCode() must be deterministic for an unchanged map.");
    }

    @Test
    void hashCodeNullKeyNonNullValue() {
        backingMap.clear();
        backingMap.put(null, 5);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
        assertEquals(5, sealableMap.hashCode(), "Entry (null→5) should produce hashCode 5.");
    }

    @Test
    void hashCodeNullKeyNullValue() {
        backingMap.clear();
        backingMap.put(null, null);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
        assertEquals(0, sealableMap.hashCode(), "Entry (null→null) should produce hashCode 0.");
    }

    @Test
    void hashCodeTwoEntriesSameValue() {
        backingMap.clear();
        backingMap.put("x", 10);
        backingMap.put("y", 10);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
        // "x".hashCode() = 120, "y".hashCode() = 121
        // entry hashes: 120 ^ 10 = 114, 121 ^ 10 = 115, sum = 229
        assertEquals(229, sealableMap.hashCode(), "Two entries (\"x\"→10, \"y\"→10) should produce hashCode 229.");
    }

    @Test
    void hashCodeAfterClear() {
        // start with default map (has entries)
        backingMap.clear();
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
        assertEquals(0, sealableMap.hashCode(), "Cleared map should have hashCode 0.");
    }

    @Test
    void hashCodeReplaceValue() {
        backingMap.clear();
        backingMap.put("a", 1);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
        // initial hash = 96
        assertEquals(96, sealableMap.hashCode(), "Initial hash should be 96.");
        // replace value with 2
        backingMap.put("a", 2);
        // new entry hash: "a".hashCode() = 97, 97 ^ 2 = 99
        assertEquals(99, sealableMap.hashCode(), "After replacing value, hashCode should be 99.");
    }

    @Test
    void hashCodeNegativeValue() {
        backingMap.clear();
        backingMap.put("neg", -1);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
        // "neg".hashCode() = 108944, 108944 ^ (-1) = -108945
        assertEquals(-108945, sealableMap.hashCode(), "Entry (\"neg\"→-1) should produce hashCode -108945.");
    }

    @Test
    void hashCodeOrderIndependence() {
        // Map 1: insert b then a
        NavigableMap<String, Integer> map1 = new ConcurrentNavigableMapNullSafe<>();
        map1.put("b", 2);
        map1.put("a", 1);
        SealableNavigableMap<String, Integer> sealable1 = new SealableNavigableMap<>(map1, sealedSupplier);
        // Map 2: insert a then b
        NavigableMap<String, Integer> map2 = new ConcurrentNavigableMapNullSafe<>();
        map2.put("a", 1);
        map2.put("b", 2);
        SealableNavigableMap<String, Integer> sealable2 = new SealableNavigableMap<>(map2, sealedSupplier);
        int hash1First = sealable1.hashCode();
        int hash1Second = sealable1.hashCode();
        int hash2First = sealable2.hashCode();
        int hash2Second = sealable2.hashCode();
        assertEquals(hash1First, hash1Second, "First map hashCode must be consistent.");
        assertEquals(hash2First, hash2Second, "Second map hashCode must be consistent.");
        assertEquals(hash1First, hash2First, "Hash codes must be identical regardless of insertion order.");
    }

    @Test
    void hashCodeThrowsNullPointerExceptionWhenNavMapIsNull() throws Exception {
        // Construct a normal instance then replace the private navMap field with null via reflection
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(backingMap, sealedSupplier);
        Field navMapField = SealableNavigableMap.class.getDeclaredField("navMap");
        navMapField.setAccessible(true);
        navMapField.set(map, null);
        assertThrows(NullPointerException.class, map::hashCode, "Calling hashCode() when internal navMap is null should throw NullPointerException.");
    }

    @Test
    void hashCodePropagatesUnsupportedOperationException() {
        NavigableMap<String, Integer> throwingMap = new UnsupportedHashCodeMap<>();
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(throwingMap, sealedSupplier);
        assertThrows(UnsupportedOperationException.class, map::hashCode, "UnsupportedOperationException from underlying map must propagate.");
    }

    @Test
    void hashCodePropagatesIllegalStateException() {
        NavigableMap<String, Integer> throwingMap = new IllegalStateHashCodeMap<>();
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(throwingMap, sealedSupplier);
        assertThrows(IllegalStateException.class, map::hashCode, "IllegalStateException from underlying map must propagate.");
    }

    @Test
    void hashCodePropagatesConcurrentModificationException() {
        NavigableMap<String, Integer> throwingMap = new ConcurrentModificationHashCodeMap<>();
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(throwingMap, sealedSupplier);
        assertThrows(ConcurrentModificationException.class, map::hashCode, "ConcurrentModificationException from underlying map must propagate.");
    }
}