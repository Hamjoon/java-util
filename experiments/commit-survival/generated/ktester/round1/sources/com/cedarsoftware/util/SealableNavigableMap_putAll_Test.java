package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_putAll_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    @Mock
    private Supplier<Boolean> // mock to control sealed state
    sealedSupplier;

    // mutable flag used by the mock
    private boolean sealed;

    /**
     * Helper class – a simple {@link NavigableMap} implementation that permits null keys.
     * The standard {@link TreeMap} rejects null keys, so we provide a comparator that
     * treats {@code null} as less than any non‑null key.
     */
    private static class ConcurrentNavigableMapNullSafe<K, V> extends TreeMap<K, V> {

        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe() {
            super((Comparator<? super K>) (k1, k2) -> {
                if (k1 == null && k2 == null)
                    return 0;
                if (k1 == null)
                    return -1;
                if (k2 == null)
                    return 1;
                // Both are non‑null – they must be Comparable
                if (k1 instanceof Comparable && k2 instanceof Comparable) {
                    return ((Comparable) k1).compareTo(k2);
                }
                throw new ClassCastException("Keys must be Comparable");
            });
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // reset mutable flag and configure the mock to return its current value
        sealed = false;
        when(sealedSupplier.get()).thenAnswer(invocation -> sealed);
        // a simple NavigableMap implementation that permits null keys/values
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        // ensure null handling works for other tests
        backingMap.put(null, null);
        // construct the SealableNavigableMap using the mocked supplier
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @Test
    void putAllAddsAllEntriesWhenUnsealed() {
        assertFalse(sealedSupplier.get(), "Map should start unsealed");
        Map<String, Integer> newEntries = new HashMap<>();
        newEntries.put("three", 3);
        newEntries.put("four", 4);
        newEntries.put("nullKey", null);
        // overriding the existing null key
        newEntries.put(null, 999);
        sealableMap.putAll(newEntries);
        // original entries should still be present
        assertEquals(1, sealableMap.get("one"));
        assertEquals(2, sealableMap.get("two"));
        // new entries must be present
        assertEquals(3, sealableMap.get("three"));
        assertEquals(4, sealableMap.get("four"));
        assertNull(sealableMap.get("nullKey"));
        assertEquals(999, sealableMap.get(null));
        // total size reflects both original and added entries (null key counted once)
        assertEquals(5, sealableMap.size());
    }

    @Test
    void putAllThrowsWhenSealed() {
        // switch to sealed state
        sealed = true;
        assertTrue(sealedSupplier.get(), "Map should be sealed");
        Map<String, Integer> extra = new HashMap<>();
        extra.put("five", 5);
        extra.put("six", 6);
        assertThrows(UnsupportedOperationException.class, () -> sealableMap.putAll(extra), "putAll must reject modifications while sealed");
    }

    @Test
    void putAllDoesNotModifyWhenExceptionThrown() {
        // Populate a map that will be used for the failing putAll
        Map<String, Integer> badMap = new HashMap<>();
        badMap.put("seven", 7);
        // Seal the map to provoke the exception
        sealed = true;
        assertThrows(UnsupportedOperationException.class, () -> sealableMap.putAll(badMap));
        // Verify that none of the entries from badMap were added
        assertNull(sealableMap.get("seven"));
        // only the three entries from setUp
        assertEquals(3, sealableMap.size());
    }

    @Test
    void putAllWithEmptyMapLeavesStateUnchanged() {
        Map<String, Integer> empty = new HashMap<>();
        // should be a no‑op but also not throw
        sealableMap.putAll(empty);
        // state should be exactly as after setUp
        assertEquals(3, sealableMap.size());
        assertEquals(1, sealableMap.get("one"));
        assertEquals(2, sealableMap.get("two"));
        assertNull(sealableMap.get(null));
    }

    @Test
    void putAllReplacesDuplicateKeysWithinSuppliedMap() {
        // LinkedHashMap preserves insertion order, allowing us to insert the same key repeatedly
        LinkedHashMap<String, Integer> dupMap = new LinkedHashMap<>();
        dupMap.put("dup", 1);
        dupMap.put("dup", 2);
        // last value should win
        dupMap.put("dup", 3);
        sealableMap.putAll(dupMap);
        assertEquals(3, sealableMap.get("dup"));
        // size should be original 3 + 1 new key = 4
        assertEquals(4, sealableMap.size());
    }

    @Test
    void putAllAcceptsNullValues() {
        Map<String, Integer> mapWithNull = Collections.singletonMap("k", null);
        sealableMap.putAll(mapWithNull);
        assertTrue(sealableMap.containsKey("k"));
        assertNull(sealableMap.get("k"));
        // original 3 + new entry
        assertEquals(4, sealableMap.size());
    }

    @Test
    void putAllLargeMapInsertion() {
        // generate 1,000 distinct entries
        Map<String, Integer> largeMap = IntStream.rangeClosed(1, 1000).boxed().collect(Collectors.toMap(i -> "key" + i, i -> i));
        sealableMap.putAll(largeMap);
        // size should be original 3 + 1000 new entries
        assertEquals(1003, sealableMap.size());
        // spot‑check a few entries
        assertEquals(1, sealableMap.get("key1"));
        assertEquals(500, sealableMap.get("key500"));
        assertEquals(1000, sealableMap.get("key1000"));
    }

    @Test
    void putAllWithEmptyMapWhenSealedThrows() {
        sealed = true;
        assertTrue(sealedSupplier.get(), "Map should be sealed");
        Map<String, Integer> empty = Collections.emptyMap();
        assertThrows(UnsupportedOperationException.class, () -> sealableMap.putAll(empty), "Even an empty putAll must be rejected when sealed");
    }

    @Test
    void putAllNullArgumentThrowsNPE() {
        assertThrows(NullPointerException.class, () -> sealableMap.putAll(null), "Passing null to putAll must result in NullPointerException");
    }

    @Test
    void putAllNullKeyThrowsNPEWithTreeMapBacking() {
        // TreeMap does not allow null keys – we replace the backing map for this test
        NavigableMap<String, Integer> treeMap = new TreeMap<>();
        SealableNavigableMap<String, Integer> mapWithTree = new SealableNavigableMap<>(treeMap, sealedSupplier);
        Map<String, Integer> nullKeyMap = Collections.singletonMap(null, 1);
        assertThrows(NullPointerException.class, () -> mapWithTree.putAll(nullKeyMap), "TreeMap should reject a null key, propagating NPE");
    }
}
