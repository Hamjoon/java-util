package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableMap_putAll_Test {

    /**
     * The map under test.
     */
    private SealableMap<String, Integer> map;

    /**
     * Controls the sealed state supplied to the {@link SealableMap}.
     */
    private volatile boolean sealedState = false;

    /**
     * Supplier used by {@link SealableMap} to query the current sealed state.
     */
    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // By default we use a plain HashMap backing store.
        map = new SealableMap<>(sealedSupplier);
        // Populate with a few entries that many tests rely on.
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        map.put(null, null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no test leaks state.
        map = null;
        sealedState = false;
    }

    @Test
    void testPutAllWhenUnsealedAddsAllEntries() {
        // GIVEN: a source map with new entries and an entry that overwrites an existing key.
        Map<String, Integer> source = new HashMap<>();
        source.put("four", 4);
        source.put("five", 5);
        // overwrite existing key
        source.put("two", 22);
        // replace null key's value
        source.put(null, 99);
        // WHEN
        map.putAll(source);
        // THEN: all entries are present and the overwrite took effect.
        assertEquals(4, map.get("four"));
        assertEquals(5, map.get("five"));
        assertEquals(22, map.get("two"));
        assertEquals(99, map.get(null));
        // original entries that were not overwritten remain unchanged.
        assertEquals(1, map.get("one"));
        assertEquals(3, map.get("three"));
    }

    @Test
    void testPutAllWhenSealedThrowsUnsupportedOperationException() {
        // GIVEN
        // seal the map
        sealedState = true;
        Map<String, Integer> source = Map.of("six", 6);
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> map.putAll(source));
    }

    @Test
    void testPutAllDoesNotModifyMapWhenSealed() {
        // GIVEN
        // seal the map
        sealedState = true;
        Map<String, Integer> source = new HashMap<>();
        source.put("seven", 7);
        // attempt to overwrite an existing key
        source.put("one", 100);
        // WHEN
        try {
            map.putAll(source);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
        // THEN: the original map is unchanged.
        assertEquals(1, map.get("one"));
        assertNull(map.get("seven"));
        assertEquals(2, map.get("two"));
        assertEquals(3, map.get("three"));
        assertNull(map.get(null));
    }

    @Test
    void testPutAllWithNullKeyAndNullValue() {
        // GIVEN: source map containing a null key and a null value for a new key.
        Map<String, Integer> source = new HashMap<>();
        source.put(null, 42);
        source.put("eight", null);
        // WHEN
        map.putAll(source);
        // THEN
        // null key value updated
        assertEquals(42, map.get(null));
        assertTrue(map.containsKey("eight"));
        // null value stored correctly
        assertNull(map.get("eight"));
    }

    @Test
    void testPutAllDoesNotAffectSealedStateOfTarget() {
        // GIVEN: map is unsealed, source map is sealed (irrelevant for putAll)
        Map<String, Integer> source = Map.of("nine", 9);
        // WHEN
        map.putAll(source);
        // THEN: map remains unsealed (i.e., further modifications are allowed)
        assertDoesNotThrow(() -> map.put("ten", 10));
    }

    /**
     * Replaces the private {@code map} field of a {@link SealableMap} instance
     * with a user‑provided backing map. Used for tests that need a specific
     * implementation (e.g., {@link ConcurrentHashMap}, {@link TreeMap}, etc.).
     */
    @SuppressWarnings("unchecked")
    private void injectBackingMap(SealableMap<String, Integer> sealableMap, Map<String, Integer> backing) {
        try {
            Field f = SealableMap.class.getDeclaredField("map");
            f.setAccessible(true);
            f.set(sealableMap, backing);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testPutAllWithEmptyMapLeavesTargetUnchanged() {
        // GIVEN: an empty source map and a fresh (empty) SealableMap.
        SealableMap<String, Integer> emptyTarget = new SealableMap<>(sealedSupplier);
        Map<String, Integer> emptySource = Collections.emptyMap();
        // WHEN
        emptyTarget.putAll(emptySource);
        // THEN: the target remains empty.
        assertTrue(emptyTarget.isEmpty(), "Target map should stay empty after putAll with empty source");
    }

    @Test
    void testPutAllAddsTwoDistinctEntries() {
        // GIVEN
        Map<String, Integer> source = new HashMap<>();
        source.put("alpha", 10);
        source.put("beta", 20);
        // WHEN
        map.putAll(source);
        // THEN
        assertEquals(10, map.get("alpha"));
        assertEquals(20, map.get("beta"));
        // original entries must still be present
        assertEquals(1, map.get("one"));
        assertEquals(2, map.get("two"));
        assertEquals(3, map.get("three"));
    }

    @Test
    void testPutAllOverwritesExistingKey() {
        // GIVEN a source map with a key that already exists in the target.
        Map<String, Integer> source = new HashMap<>();
        // overwrite
        source.put("two", 22);
        // WHEN
        map.putAll(source);
        // THEN
        assertEquals(22, map.get("two"));
        // other entries unchanged
        assertEquals(1, map.get("one"));
        assertEquals(3, map.get("three"));
    }

    @Test
    void testPutAllHandlesNullKeyAndNullValue() {
        // GIVEN a source map containing a null key and a null value for a new key.
        Map<String, Integer> source = new HashMap<>();
        // replace existing null entry
        source.put(null, 42);
        // new entry with null value
        source.put("newKey", null);
        // WHEN
        map.putAll(source);
        // THEN
        assertEquals(42, map.get(null));
        assertTrue(map.containsKey("newKey"));
        assertNull(map.get("newKey"));
    }

    @Test
    void testPutAllWhenSealedThrowsIllegalStateException() {
        // seal the map
        sealedState = true;
        Map<String, Integer> source = Map.of("x", 1);
        assertThrows(IllegalStateException.class, () -> map.putAll(source), "Sealed map must reject putAll with IllegalStateException");
    }

    @Test
    void testPutAllWhenSealedWithEmptyMapThrowsIllegalStateException() {
        sealedState = true;
        Map<String, Integer> emptySource = Collections.emptyMap();
        assertThrows(IllegalStateException.class, () -> map.putAll(emptySource), "Even an empty putAll must fail on a sealed map");
    }

    @Test
    void testPutAllWhenSealedDoesNotModifyTarget() {
        sealedState = true;
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 99);
        source.put("new", 5);
        try {
            map.putAll(source);
            fail("Expected IllegalStateException");
        } catch (IllegalStateException ignored) {
            // expected
        }
        // Verify original content unchanged.
        assertEquals(1, map.get("one"));
        assertNull(map.get("new"));
    }

    @Test
    void testPutAllWithNullArgumentThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> map.putAll(null), "Map.putAll(null) must throw NullPointerException per Map contract");
    }

    @Test
    void testPutAllSelfIsNoOp() {
        // Capture snapshot before self‑putAll.
        Map<String, Integer> before = new HashMap<>(map);
        // SELF putAll
        map.putAll(map);
        // Verify that nothing changed.
        assertEquals(before, map, "Self putAll should leave the map unchanged");
    }

    @Test
    void testPutAllPropagatesRuntimeExceptionFromSource(@Mock Map<String, Integer> badMap) {
        // Configure mock to throw when putAll is invoked.
        doThrow(new RuntimeException("source failure")).when(badMap).putAll(anyMap());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> map.putAll(badMap), "Exception from source map should propagate");
        assertEquals("source failure", ex.getMessage());
    }

    @Test
    void testPutAllConcurrentHashMapRejectsNullKey() {
        // Backing ConcurrentHashMap (does not allow null keys)
        Map<String, Integer> concurrent = new ConcurrentHashMap<>();
        SealableMap<String, Integer> chMap = new SealableMap<>(sealedSupplier);
        injectBackingMap(chMap, concurrent);
        Map<String, Integer> source = new HashMap<>();
        // null key
        source.put(null, 1);
        assertThrows(NullPointerException.class, () -> chMap.putAll(source), "ConcurrentHashMap should reject null keys with NPE");
    }

    @Test
    void testPutAllTreeMapRejectsNonComparableKey() {
        // TreeMap requires keys to be mutually comparable.
        Map<String, Integer> tree = new TreeMap<>();
        SealableMap<String, Integer> treeMap = new SealableMap<>(sealedSupplier);
        injectBackingMap(treeMap, tree);
        // source map contains a key of a different type (Integer) which is not comparable to String.
        Map rawSource = new HashMap<>();
        // raw types to bypass compile‑time checks
        rawSource.put(123, 456);
        assertThrows(ClassCastException.class, () -> treeMap.putAll(rawSource), "TreeMap should throw ClassCastException for non‑comparable keys");
    }

    @Test
    void testPutAllCopiesEntriesAtCallTime() {
        Map<String, Integer> mutable = new HashMap<>();
        mutable.put("a", 1);
        mutable.put("b", 2);
        // Perform putAll
        map.putAll(mutable);
        // Mutate source after the call
        mutable.put("c", 3);
        mutable.remove("a");
        // Verify that the target reflects only the snapshot taken at call time.
        assertEquals(1, map.get("a"));
        assertEquals(2, map.get("b"));
        assertNull(map.get("c"));
    }

    @Test
    void testPutAllWithUnmodifiableBackingMapThrowsUnsupportedOperationException() {
        Map<String, Integer> unmod = Collections.unmodifiableMap(new HashMap<>());
        SealableMap<String, Integer> target = new SealableMap<>(sealedSupplier);
        injectBackingMap(target, unmod);
        Map<String, Integer> source = Map.of("x", 10);
        assertThrows(UnsupportedOperationException.class, () -> target.putAll(source), "Underlying unmodifiable map should cause UnsupportedOperationException");
    }

    @Test
    void testPutAllConcurrentHashMapRejectsNullValue() {
        Map<String, Integer> concurrent = new ConcurrentHashMap<>();
        SealableMap<String, Integer> target = new SealableMap<>(sealedSupplier);
        injectBackingMap(target, concurrent);
        Map<String, Integer> source = new HashMap<>();
        // null value
        source.put("validKey", null);
        assertThrows(NullPointerException.class, () -> target.putAll(source), "ConcurrentHashMap should reject null values with NPE");
    }

//     @Test
//     void testPutAllEnumMapRejectsIncompatibleKeyType() {
//         // EnumMap that only accepts Color keys.
//         Map<Color, Integer> enumMap = new EnumMap<>(Color.class);
//         // Populate with a legitimate entry to make the map non‑empty.
//         enumMap.put(Color.RED, 1);
//         // SealableMap with EnumMap backing (need raw types to bypass generics).
//         @SuppressWarnings("unchecked")
//         SealableMap<String, Integer> target = new SealableMap<>(sealedSupplier);
//         injectBackingMap(target, (Map) enumMap);
//         // Source map contains a key of a different enum type (or plain String).
//         Map<String, Integer> source = new HashMap<>();
//         source.put("notAnEnum", 99);
//         assertThrows(ClassCastException.class, () -> target.putAll(source), "EnumMap should throw ClassCastException for incompatible key types");
//     }
}