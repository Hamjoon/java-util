package com.cedarsoftware.util;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link TrackingMap#equals(Object)}.
 */
@ExtendWith(MockitoExtension.class)
class TrackingMapEqualsTest {

    // Shared fixtures
    private Map<String, Integer> mapA;
    private Map<String, Integer> mapB;
    private TrackingMap<String, Integer> trackingMapA;
    private TrackingMap<String, Integer> trackingMapB;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise two independent backing maps with identical content.
        mapA = new HashMap<>();
        mapA.put("one", 1);
        mapA.put("two", 2);
        mapB = new HashMap<>();
        mapB.put("one", 1);
        mapB.put("two", 2);
        trackingMapA = new TrackingMap<>(mapA);
        trackingMapB = new TrackingMap<>(mapB);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental reuse.
        mapA = null;
        mapB = null;
        trackingMapA = null;
        trackingMapB = null;
    }

    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(
                // null -> false
                Arguments.of(null, false),
                // non‑map (String) -> false
                Arguments.of("just a string", false),
                // map with different content -> false
                Arguments.of(Map.of("different", 99), false),
                // empty map vs non‑empty internal map -> false
                Arguments.of(Collections.emptyMap(), false),
                // same entries, different order -> true
                Arguments.of(Map.of("two", 2, "one", 1), true),
                // same entries, different value for a key -> false
                Arguments.of(Map.of("one", 1, "two", 3), false),
                // different concrete Map implementation (TreeMap) with same entries -> true
                Arguments.of(new TreeMap<>(Map.of("one", 1, "two", 2)), true)
        );
    }

    private static Stream<Arguments> additionalCasesProvider() {
        return Stream.of(
                // extra entry in other -> false
                Arguments.of(Map.of("key1", "value1", "key2", 2, "extra", "x"), false),
                // null key (actual null) with matching value -> true
                Arguments.of(mapWithNullKey("nullKeyValue", "v"), true),
                // null key with different value -> false
                Arguments.of(mapWithNullKey("differentValue", "v"), false),
                // null value matching -> true
                Arguments.of(Map.of("k", null), true),
                // other is another TrackingMap with same entries -> true
                Arguments.of(new TrackingMap<>(Map.of("a", 1, "b", 2)), true),
                // other is another TrackingMap with different value -> false
                Arguments.of(new TrackingMap<>(Map.of("a", 1, "b", 99)), false),
                // internal empty, other non‑empty -> false
                Arguments.of(Collections.unmodifiableMap(Map.of("a", 1, "b", 2)), true),
                Arguments.of(Map.of("onlyKey", "onlyValue"), false)
        );
    }

    /**
     * Helper to create a map that contains a *null* key.
     */
    private static Map<String, Object> mapWithNullKey(Object nullKeyValue, Object otherValue) {
        Map<String, Object> m = new HashMap<>();
        m.put(null, nullKeyValue);
        m.put("k", otherValue);
        return m;
    }

    @Test
    void equalsIsReflexive() {
        assertTrue(trackingMapA.equals(trackingMapA), "TrackingMap should be equal to itself (reflexivity).");
    }

    @Test
    void equalsWithSameBackingMapReference() {
        // Both TrackingMap instances share the exact same backing map instance.
        TrackingMap<String, Integer> other = new TrackingMap<>(mapA);
        assertTrue(trackingMapA.equals(other), "Two TrackingMap instances wrapping the same backing map should be equal.");
    }

    @Test
    void equalsWithDifferentBackingMapSameContent() {
        // Backing maps are distinct objects but contain identical entries.
        assertTrue(trackingMapA.equals(trackingMapB), "TrackingMap instances with different backing maps but identical entries should be equal.");
    }

    @Test
    void notEqualsWhenContentDiffers() {
        // Modify one backing map so the content diverges.
        mapB.put("three", 3);
        TrackingMap<String, Integer> changed = new TrackingMap<>(mapB);
        assertFalse(trackingMapA.equals(changed), "TrackingMap instances with differing entries must not be equal.");
    }

    @Test
    void notEqualsWhenOtherIsNotMap() {
        Object notAMap = "I am not a map";
        assertFalse(trackingMapA.equals(notAMap), "equals(Object) must return false when the argument is not a Map.");
    }

    @Test
    void notEqualsWhenOtherIsNull() {
        assertFalse(trackingMapA.equals(null), "equals(Object) must return false when the argument is null.");
    }

    @Test
    void symmetricEquality() {
        // A equals B implies B equals A.
        assertTrue(trackingMapA.equals(trackingMapB), "A should equal B");
        assertTrue(trackingMapB.equals(trackingMapA), "B should equal A");
    }

    @Test
    void transitiveEquality() {
        // A equals B and B equals C => A equals C
        TrackingMap<String, Integer> mapC = new TrackingMap<>(new HashMap<>(mapA));
        assertTrue(trackingMapA.equals(trackingMapB), "A equals B");
        assertTrue(trackingMapB.equals(mapC), "B equals C");
        assertTrue(trackingMapA.equals(mapC), "A equals C (transitivity)");
    }

    /* --------------------------------------------------------------
     *  Branch‑coverage tests (parameterised)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: other={0}, expected={1}")
    @MethodSource("branchCoverageProvider")
    void equalsBranchCoverage(Object other, Boolean expected) {
        // The tracking map under test already contains {"one":1,"two":2}
        boolean result = trackingMapA.equals(other);
        assertEquals(expected, result);
    }

    @Test
    void equalsBranchCoverage_EmptyInternalMap() {
        // Special case where both internal map and other are empty.
        TrackingMap<String, Integer> emptyTrackingMap = new TrackingMap<>(new HashMap<>());
        assertTrue(emptyTrackingMap.equals(Collections.emptyMap()), "Both maps empty should be equal.");
    }

    /* --------------------------------------------------------------
     *  Additional cases (parameterised)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: other={0}, expected={1}")
    @MethodSource("additionalCasesProvider")
    void equalsAdditionalCases(Object other, Boolean expected) {
        // Prepare internal map for the specific scenario
        Map<String, Object> internal = new HashMap<>();
        internal.put("key1", "value1");
        internal.put("key2", 2);
        TrackingMap<String, Object> tm = new TrackingMap<>(internal);
        boolean result = tm.equals(other);
        assertEquals(expected, result);
    }

    @Test
    void equalsAdditionalCases_InternalEmptyMap() {
        // internal map empty, other has one entry -> false
        TrackingMap<String, Integer> emptyTM = new TrackingMap<>(new HashMap<>());
        assertFalse(emptyTM.equals(Map.of("onlyKey", "onlyValue")), "Empty internal map should not equal a non‑empty other map.");
    }

    /* --------------------------------------------------------------
     *  internalMap == null → NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void equalsWhenInternalMapIsNull_throwsNPE() throws Exception {
        // Use reflection to nullify the private internalMap field
        Field f = TrackingMap.class.getDeclaredField("internalMap");
        f.setAccessible(true);
        f.set(trackingMapA, null);
        // Any non‑null map argument should now cause NPE
        Map<String, Integer> other = Map.of("x", 1);
        assertThrows(NullPointerException.class, () -> trackingMapA.equals(other),
                "Calling equals when internalMap is null must throw NullPointerException.");
    }

    @Test
    void equalsWhenOtherMapThrowsRuntimeException_propagates() {
        RuntimeExceptionMap badMap = new RuntimeExceptionMap();
        assertThrows(RuntimeException.class, () -> trackingMapA.equals(badMap),
                "RuntimeException from other.map.equals should propagate.");
    }

    @Test
    void equalsWhenOtherMapThrowsClassCastException_propagates() {
        ClassCastExceptionMap badMap = new ClassCastExceptionMap();
        assertThrows(ClassCastException.class, () -> trackingMapA.equals(badMap),
                "ClassCastException from other.map.equals should propagate.");
    }

    @Test
    void equalsWhenOtherMapThrowsError_propagates() {
        ErrorThrowingMap badMap = new ErrorThrowingMap();
        assertThrows(AssertionError.class, () -> trackingMapA.equals(badMap),
                "Error from other.map.equals should propagate unchanged.");
    }

    /* --------------------------------------------------------------
     *  Helper Map implementations used in tests
     * -------------------------------------------------------------- */
    private static class RuntimeExceptionMap implements Map<Object, Object> {
        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("boom");
        }
        @Override public int size() { return 0; }
        @Override public boolean isEmpty() { return true; }
        @Override public boolean containsKey(Object key) { return false; }
        @Override public boolean containsValue(Object value) { return false; }
        @Override public Object get(Object key) { return null; }
        @Override public Object put(Object key, Object value) { return null; }
        @Override public Object remove(Object key) { return null; }
        @Override public void putAll(Map<?, ?> m) {}
        @Override public void clear() {}
        @Override public Set<Object> keySet() { return Set.of(); }
        @Override public Collection<Object> values() { return List.of(); }
        @Override public Set<Entry<Object, Object>> entrySet() { return Set.of(); }
    }

    private static class ClassCastExceptionMap implements Map<Object, Object> {
        @Override
        public boolean equals(Object o) {
            throw new ClassCastException("bad cast");
        }
        @Override public int size() { return 0; }
        @Override public boolean isEmpty() { return true; }
        @Override public boolean containsKey(Object key) { return false; }
        @Override public boolean containsValue(Object value) { return false; }
        @Override public Object get(Object key) { return null; }
        @Override public Object put(Object key, Object value) { return null; }
        @Override public Object remove(Object key) { return null; }
        @Override public void putAll(Map<?, ?> m) {}
        @Override public void clear() {}
        @Override public Set<Object> keySet() { return Set.of(); }
        @Override public Collection<Object> values() { return List.of(); }
        @Override public Set<Entry<Object, Object>> entrySet() { return Set.of(); }
    }

    private static class ErrorThrowingMap implements Map<Object, Object> {
        @Override
        public boolean equals(Object o) {
            throw new AssertionError("assertion error");
        }
        @Override public int size() { return 0; }
        @Override public boolean isEmpty() { return true; }
        @Override public boolean containsKey(Object key) { return false; }
        @Override public boolean containsValue(Object value) { return false; }
        @Override public Object get(Object key) { return null; }
        @Override public Object put(Object key, Object value) { return null; }
        @Override public Object remove(Object key) { return null; }
        @Override public void putAll(Map<?, ?> m) {}
        @Override public void clear() {}
        @Override public Set<Object> keySet() { return Set.of(); }
        @Override public Collection<Object> values() { return List.of(); }
        @Override public Set<Entry<Object, Object>> entrySet() { return Set.of(); }
    }
}