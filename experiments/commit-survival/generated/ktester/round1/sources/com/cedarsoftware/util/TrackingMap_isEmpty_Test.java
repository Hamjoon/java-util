package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;

class TrackingMap_isEmpty_Test {

    /**
     * The TrackingMap instance under test.
     */
    private TrackingMap<String, Integer> trackingMap;

    /**
     * The backing map supplied to the TrackingMap constructor.
     */
    private Map<String, Integer> backingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh backing map for each test to avoid cross‑test contamination.
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release references; helps the GC in long test suites.
        trackingMap = null;
        backingMap = null;
    }

    @Test
    @DisplayName("isEmpty() returns true when the underlying map is empty")
    void testIsEmptyWhenMapIsEmpty() {
        // Given: a freshly created TrackingMap with an empty backing map (setup in @BeforeEach)
        // When
        boolean result = trackingMap.isEmpty();
        // Then
        assertTrue(result, "TrackingMap should report empty when its internal map is empty");
    }

    @Test
    @DisplayName("isEmpty() returns false when the underlying map contains entries")
    void testIsEmptyWhenMapIsNotEmpty() {
        // Given: a TrackingMap whose backing map has at least one entry
        backingMap.put("one", 1);
        // No need to call any TrackingMap method to sync; the internal map reference is the same.
        // When
        boolean result = trackingMap.isEmpty();
        // Then
        assertFalse(result, "TrackingMap should report non‑empty when its internal map has entries");
    }

    @Test
    @DisplayName("isEmpty() returns false after a single put")
    void testIsEmptyAfterPut() {
        trackingMap.put("key", 42);
        assertFalse(trackingMap.isEmpty(), "After put, map must be non‑empty");
    }

    @Test
    @DisplayName("isEmpty() returns true after clear() on a non‑empty map")
    void testIsEmptyAfterClear() {
        trackingMap.put("a", 1);
        trackingMap.put("b", 2);
        trackingMap.clear();
        assertTrue(trackingMap.isEmpty(), "clear() should leave the map empty");
    }

    @Test
    @DisplayName("isEmpty() returns true after removing the only entry")
    void testIsEmptyAfterRemoveOnlyEntry() {
        trackingMap.put("only", 99);
        trackingMap.remove("only");
        assertTrue(trackingMap.isEmpty(), "Removing the sole entry should make the map empty");
    }

    @Test
    @DisplayName("putAll(emptyMap) does not change emptiness")
    void testIsEmptyAfterPutAllEmpty() {
        Map<String, Integer> empty = Collections.emptyMap();
        trackingMap.putAll(empty);
        assertTrue(trackingMap.isEmpty(), "putAll with an empty source must keep map empty");
    }

    @Test
    @DisplayName("putAll(nonEmptyMap) populates the map")
    void testIsEmptyAfterPutAllNonEmpty() {
        Map<String, Integer> src = new HashMap<>();
        src.put("x", 10);
        src.put("y", 20);
        trackingMap.putAll(src);
        assertFalse(trackingMap.isEmpty(), "putAll with entries must make map non‑empty");
    }

    @Test
    @DisplayName("duplicate key insertion does not affect emptiness")
    void testIsEmptyAfterDuplicateKeyPut() {
        trackingMap.put("dup", 1);
        // replace value
        trackingMap.put("dup", 2);
        assertFalse(trackingMap.isEmpty(), "Replacing an existing key must keep map non‑empty");
    }

    @Test
    @DisplayName("remove(non‑existent key) on empty map leaves it empty")
    void testIsEmptyRemoveNonExistentOnEmpty() {
        trackingMap.remove("missing");
        assertTrue(trackingMap.isEmpty(), "Removing a missing key from empty map stays empty");
    }

    @Test
    @DisplayName("remove(non‑existent key) on non‑empty map keeps it non‑empty")
    void testIsEmptyRemoveNonExistentOnNonEmpty() {
        trackingMap.put("present", 1);
        trackingMap.remove("absent");
        assertFalse(trackingMap.isEmpty(), "Removing a missing key must not affect non‑empty map");
    }

    @Test
    @DisplayName("null key handling – map is non‑empty after put(null, value)")
    void testIsEmptyAfterNullKeyPut() {
        trackingMap.put(null, 123);
        assertFalse(trackingMap.isEmpty(), "Map with null key must be non‑empty");
    }

    @Test
    @DisplayName("null key removal restores emptiness")
    void testIsEmptyAfterNullKeyRemove() {
        trackingMap.put(null, 123);
        trackingMap.remove(null);
        assertTrue(trackingMap.isEmpty(), "Removing the null key should make map empty again");
    }

    @Test
    @DisplayName("null value handling – map is non‑empty after put(key, null)")
    void testIsEmptyAfterNullValuePut() {
        trackingMap.put("k", null);
        assertFalse(trackingMap.isEmpty(), "Map with null value must be non‑empty");
    }

    @Test
    @DisplayName("entrySet().clear() empties the map")
    void testIsEmptyAfterEntrySetClear() {
        trackingMap.put("a", 1);
        trackingMap.put("b", 2);
        trackingMap.entrySet().clear();
        assertTrue(trackingMap.isEmpty(), "Clearing entrySet must empty the underlying map");
    }

    @Test
    @DisplayName("values().remove(value) removes the entry and empties the map")
    void testIsEmptyAfterValuesRemove() {
        trackingMap.put("k", 777);
        boolean removed = trackingMap.values().remove(777);
        assertTrue(removed, "values().remove should succeed");
        assertTrue(trackingMap.isEmpty(), "Map must be empty after removing the sole value");
    }

    @Test
    @DisplayName("informAdditionalUsage(Collection) does not add entries")
    void testIsEmptyAfterInformAdditionalUsageCollection() {
        Collection<String> keys = Arrays.asList("a", "b");
        trackingMap.informAdditionalUsage(keys);
        assertTrue(trackingMap.isEmpty(), "informAdditionalUsage should not affect emptiness");
    }

    @Test
    @DisplayName("clear() on already empty map leaves it empty")
    void testIsEmptyClearOnEmpty() {
        // already empty
        trackingMap.clear();
        assertTrue(trackingMap.isEmpty(), "clear() on empty map must keep it empty");
    }

    @Test
    @DisplayName("External put via getWrappedMap() is reflected by isEmpty()")
    void testIsEmptyAfterExternalPut() {
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();
        wrapped.put("external", 5);
        assertFalse(trackingMap.isEmpty(), "Direct mutation of wrapped map must be visible");
    }

    @Test
    @DisplayName("External clear via getWrappedMap() is reflected by isEmpty()")
    void testIsEmptyAfterExternalClear() {
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();
        wrapped.put("x", 1);
        wrapped.clear();
        assertTrue(trackingMap.isEmpty(), "Direct clear of wrapped map must be reflected");
    }

    @Test
    @DisplayName("isEmpty() throws NullPointerException when internalMap is null")
    void testIsEmptyThrowsWhenInternalMapNull() throws Exception {
        // Use reflection to inject a null internalMap
        Field field = TrackingMap.class.getDeclaredField("internalMap");
        field.setAccessible(true);
        field.set(trackingMap, null);
        Executable call = () -> trackingMap.isEmpty();
        assertThrows(NullPointerException.class, call, "Calling isEmpty() with a null internalMap should throw NPE");
    }

    @Test
    @DisplayName("isEmpty() propagates UnsupportedOperationException from underlying map")
    void testIsEmptyPropagatesUnsupportedOperationException() {
        @SuppressWarnings("unchecked")
        Map<String, Integer> mockMap = Mockito.mock(Map.class);
        Mockito.when(mockMap.isEmpty()).thenThrow(new UnsupportedOperationException("mock"));
        TrackingMap<String, Integer> tm = new TrackingMap<>(mockMap);
        Executable call = tm::isEmpty;
        assertThrows(UnsupportedOperationException.class, call, "UnsupportedOperationException from wrapped map must propagate");
    }

    @Test
    @DisplayName("isEmpty() propagates generic RuntimeException from underlying map")
    void testIsEmptyPropagatesRuntimeException() {
        @SuppressWarnings("unchecked")
        Map<String, Integer> mockMap = Mockito.mock(Map.class);
        Mockito.when(mockMap.isEmpty()).thenThrow(new RuntimeException("generic failure"));
        TrackingMap<String, Integer> tm = new TrackingMap<>(mockMap);
        Executable call = tm::isEmpty;
        assertThrows(RuntimeException.class, call, "RuntimeException from wrapped map must propagate");
    }
}
