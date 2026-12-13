package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import java.util.ConcurrentModificationException;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CompactMap_containsKey_Test {

    /**
     * Map under test – created as an anonymous subclass so we can control the configuration.
     */
    private CompactMap<String, Object> map;

    /**
     * The compact size is deliberately small so we can easily force the map to transition
     * from the compact array representation to a backing {@link java.util.Map}.
     */
    private static final int COMPACT_SIZE = 3;

    /**
     * A key object whose {@code equals} method always throws.
     */
    private static final class BadEquals {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("Intentional exception from equals");
        }

        @Override
        public int hashCode() {
            return 1;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a CompactMap with the desired compact size and the special single‑value key.
        map = CompactMap.<String, Object>builder().compactSize(COMPACT_SIZE).singleValueKey("value").build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a fresh map.
        map.clear();
    }

    /**
     * Sets the private {@code val} field of {@link CompactMap} via reflection.
     */
    private void setInternalVal(Object newVal) {
        try {
            Field f = CompactMap.class.getDeclaredField("val");
            f.setAccessible(true);
            f.set(map, newVal);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> arrayStorageSmallProvider() {
        return Stream.of(Arguments.of(new Object[] { "alpha", 1, "beta", 2 }, "alpha", true, "CompactMap.val is an Object[] holding two entries [\"alpha\",1,\"beta\",2]; key \"alpha\" matches."), Arguments.of(new Object[] { "alpha", 1, "beta", 2 }, "gamma", false, "Key \"gamma\" does not exist in the array."), Arguments.of(new Object[] { "alpha", 1, "beta", 2 }, null, false, "Null key must not match any non‑null stored key."));
    }

    /**
     * Helper to set internal val on a different instance (used for case‑insensitive test).
     */
    private void setInternalValFor(CompactMap<String, Object> target, Object newVal) {
        try {
            Field f = CompactMap.class.getDeclaredField("val");
            f.setAccessible(true);
            f.set(target, newVal);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> mapStorageProvider() {
        return Stream.of(Arguments.of(42, true, "Underlying map contains key 42."), Arguments.of(99, false, "Underlying map does not contain key 99."), Arguments.of(null, false, "Underlying map does not contain null key."));
    }

    /* -----------------------------------------------------------------------
     *  Empty map tests
     * ----------------------------------------------------------------------- */
    @Test
    void containsKey_ShouldReturnFalse_WhenMapIsEmpty() {
        assertTrue(map.isEmpty(), "Map must be empty before the test");
        assertFalse(map.containsKey("anyKey"));
        assertFalse(map.containsKey(null));
    }

    /* -----------------------------------------------------------------------
     *  Single‑entry representation tests
     * ----------------------------------------------------------------------- */
    @Test
    void containsKey_ShouldDetectKey_InSingleEntryState() {
        // Put a single entry – this forces the map into the single‑value state.
        map.put("value", 42);
        assertEquals(1, map.size());
        // The stored key is the "single value key" defined above.
        assertTrue(map.containsKey("value"));
        assertFalse(map.containsKey("other"));
        assertFalse(map.containsKey(null));
    }

    /* -----------------------------------------------------------------------
     *  Compact array representation tests (size 2 … compactSize)
     * ----------------------------------------------------------------------- */
    @Test
    void containsKey_ShouldWorkInCompactArrayState() {
        // Fill the map up to the configured compact size (3 entries).
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertEquals(3, map.size());
        // All inserted keys must be found.
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsKey("b"));
        assertTrue(map.containsKey("c"));
        // A key that was never added must not be found.
        assertFalse(map.containsKey("missing"));
    }

    /* -----------------------------------------------------------------------
     *  Backing map representation tests (size > compactSize)
     * ----------------------------------------------------------------------- */
    @Test
    void containsKey_ShouldDelegateToBackingMap_WhenSizeExceedsCompactSize() {
        // Insert one more element than the compact size to trigger the transition.
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // size now 4 > COMPACT_SIZE
        map.put("d", 4);
        assertEquals(4, map.size());
        // The internal representation should now be a Map; containsKey must still work.
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsKey("b"));
        assertTrue(map.containsKey("c"));
        assertTrue(map.containsKey("d"));
        assertFalse(map.containsKey("missing"));
    }

    /* -----------------------------------------------------------------------
     *  Null‑key handling – CompactMap does not allow null keys in the backing
     *  map (HashMap does), but the contract of Map#containsKey permits a null
     *  argument. The implementation should simply return false when the map
     *  is empty or when the key is not present.
     * ----------------------------------------------------------------------- */
    @Test
    void containsKey_ShouldReturnFalse_ForNullKeyWhenNotPresent() {
        map.put("x", 10);
        assertFalse(map.containsKey(null));
    }

    /**
     * Returns the current value of the private {@code val} field (useful for debugging).
     */
    @SuppressWarnings("unused")
    private Object getInternalVal() {
        try {
            Field f = CompactMap.class.getDeclaredField("val");
            f.setAccessible(true);
            return f.get(map);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("arrayStorageSmallProvider")
    void containsKey_ArrayStorage_Small(Object[] internalArray, String key, boolean expected, String _desc) {
        setInternalVal(internalArray);
        assertEquals(expected, map.containsKey(key));
    }

    @Test
    void containsKey_ArrayStorage_WithNullKey_ShouldMatchNull() {
        // [null, "value1", "alpha", 2]
        setInternalVal(new Object[] { null, "value1", "alpha", 2 });
        assertTrue(map.containsKey(null), "Null key should be found as first logical key.");
        assertFalse(map.containsKey("beta"), "Non‑existent key must return false.");
    }

    @Test
    void containsKey_ArrayStorage_CaseInsensitive_ShouldMatchIgnoringCase() {
        // Build a case‑insensitive map.
        CompactMap<String, Object> ciMap = CompactMap.<String, Object>builder().compactSize(COMPACT_SIZE).singleValueKey("value").caseSensitive(false).build();
        // Force the internal array representation.
        setInternalValFor(ciMap, new Object[] { "alpha", 1, "beta", 2 });
        assertTrue(ciMap.containsKey("ALPHA"), "Case‑insensitive lookup should succeed.");
        assertFalse(ciMap.containsKey("Gamma"), "Missing key should still return false.");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("mapStorageProvider")
    void containsKey_MapStorage(Integer key, boolean expected, String _desc) {
        Map<Integer, String> backing = new HashMap<>();
        backing.put(42, "answer");
        setInternalVal(backing);
        assertEquals(expected, map.containsKey(key));
    }

    @Test
    void containsKey_MapStorage_WithNullKey_ShouldReturnTrue() {
        Map<String, String> backing = new HashMap<>();
        backing.put(null, "nil");
        setInternalVal(backing);
        assertTrue(map.containsKey(null));
        assertFalse(map.containsKey("missing"));
    }

    @Test
    void containsKey_SingleEntry_NullKey_ShouldReturnTrue() {
        // Put a single null key – HashMap permits null, and CompactMap stays in single‑entry state.
        map.put(null, "v");
        assertEquals(1, map.size());
        assertTrue(map.containsKey(null));
        assertFalse(map.containsKey("any"));
    }

    @Test
    void containsKey_ArrayStorage_MultipleEntries_ShouldFindCorrectKey() {
        // ["alpha",1,"beta",2,"delta",3]
        setInternalVal(new Object[] { "alpha", 1, "beta", 2, "delta", 3 });
        assertTrue(map.containsKey("delta"));
        assertFalse(map.containsKey("epsilon"));
    }

    @Test
    void containsKey_ArrayStorage_KeyTypeMismatch_IntegerShouldNotMatch() {
        // ["one",1,"two",2]
        setInternalVal(new Object[] { "one", 1, "two", 2 });
        assertFalse(map.containsKey(42), "Integer key must not match String stored keys.");
    }

    @Test
    void containsKey_ArrayStorage_KeyTypeMismatch_NewStringInstanceShouldMatch() {
        // ["one",1,"two",2]
        setInternalVal(new Object[] { "one", 1, "two", 2 });
        String key = new String("one");
        assertTrue(map.containsKey(key), "Content‑equal String must match stored key.");
    }

    @Test
    void containsKey_NullInternalVal_ShouldThrowNullPointerException() {
        setInternalVal(null);
        assertThrows(NullPointerException.class, () -> map.containsKey("any"));
    }

    @Test
    void containsKey_TreeMap_IncompatibleKey_ShouldPropagateClassCastException() {
        TreeMap<String, String> tree = new TreeMap<>();
        tree.put("a", "b");
        setInternalVal(tree);
        assertThrows(ClassCastException.class, () -> map.containsKey(42));
    }

    @Test
    void containsKey_MapThrowsConcurrentModificationException_ShouldPropagate() {
        @SuppressWarnings("unchecked")
        Map<Object, Object> mockMap = mock(Map.class);
        when(mockMap.containsKey(any())).thenThrow(new ConcurrentModificationException());
        setInternalVal(mockMap);
        assertThrows(ConcurrentModificationException.class, () -> map.containsKey("any"));
    }

    @Test
    void containsKey_ArrayStorage_KeyComparisonThrowsRuntimeException_ShouldPropagate() {
        BadEquals badKey = new BadEquals();
        // [badKey, "value"]
        setInternalVal(new Object[] { badKey, "value" });
        // The call will invoke Objects.equals(badKey, badKey) which triggers badKey.equals(badKey)
        assertThrows(RuntimeException.class, () -> map.containsKey(badKey));
    }
}
