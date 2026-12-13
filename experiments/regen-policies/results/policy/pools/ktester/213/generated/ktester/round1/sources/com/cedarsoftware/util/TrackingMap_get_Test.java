package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TrackingMap_get_Test {

    /**
     * The map under test – created fresh for each test method.
     */
    private TrackingMap<String, String> trackingMap;

    /**
     * A simple backing map that preserves insertion order – useful for deterministic assertions.
     */
    private Map<String, String> backingMap;

    /* --------------------------------------------------------------------- */
    private static final class CustomKey {

        private final String id;

        CustomKey(String id) {
            this.id = Objects.requireNonNull(id);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomKey))
                return false;
            CustomKey that = (CustomKey) o;
            return id.equals(that.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return "CustomKey{" + "id='" + id + '\'' + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a regular HashMap as the backing map.  The TrackingMap constructor validates non‑null.
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and make sure no test leaks state.
        trackingMap = null;
        backingMap = null;
    }

    private static Stream<Arguments> sizeUnchangedProvider() {
        return Stream.of(// present key
        Arguments.of("a"), // absent key
        Arguments.of("missing"), // null key
        Arguments.of(null));
    }

    /**
     * Simple happy‑path: get an existing key returns the stored value and records the key.
     */
    @Test
    void getExistingKeyReturnsValueAndMarksKeyAsUsed() {
        backingMap.put("alpha", "A");
        backingMap.put("beta", "B");
        String result = trackingMap.get("alpha");
        assertEquals("A", result, "The value returned by get() must match the stored value.");
        assertTrue(trackingMap.keysUsed().contains("alpha"), "The accessed key must appear in keysUsed() after a successful get().");
        assertEquals(2, trackingMap.size(), "Calling get() must not alter the map size; expungeUnused() is responsible for that.");
    }

    /**
     * Accessing a key that does not exist should still be recorded as used.
     */
    @Test
    void getMissingKeyIsRecordedButReturnsNull() {
        backingMap.put("x", "X");
        String result = trackingMap.get("nonexistent");
        assertNull(result, "Getting a missing key should return null.");
        assertTrue(trackingMap.keysUsed().contains("nonexistent"), "Even a missing key must be recorded as used.");
        assertEquals(1, trackingMap.size(), "The underlying map size should stay unchanged after a get() on a missing key.");
    }

    /**
     * A null value stored in the map must still be counted as an access.
     */
    @Test
    void getKeyWithNullValueCountsAsAccess() {
        backingMap.put("nullKey", null);
        String result = trackingMap.get("nullKey");
        assertNull(result, "The stored null value must be returned as null.");
        assertTrue(trackingMap.keysUsed().contains("nullKey"), "A key whose value is null must still be recorded as accessed.");
    }

    /**
     * Verify that a case‑insensitive backing map treats keys without regard to case.
     */
    @Test
    void getWithCaseInsensitiveBackingMap() {
        // CaseInsensitiveMap is part of the library; we use it directly.
        Map<String, String> caseMap = new CaseInsensitiveMap<>();
        caseMap.put("First", "ONE");
        caseMap.put("Second", "TWO");
        TrackingMap<String, String> caseTrackingMap = new TrackingMap<>(caseMap);
        // Access using a different case
        String value = caseTrackingMap.get("fIrSt");
        assertEquals("ONE", value, "CaseInsensitiveMap should resolve keys irrespective of case.");
        assertTrue(caseTrackingMap.keysUsed().contains("fIrSt"), "The key used in the get() call (original case) must be recorded.");
    }

    /**
     * After calling {@code expungeUnused()}, only keys that were accessed via get() remain.
     */
    @Test
    void expungeUnusedKeepsOnlyAccessedEntries() {
        backingMap.put("keep", "value1");
        backingMap.put("discard", "value2");
        backingMap.put("alsoDiscard", "value3");
        // Access only "keep"
        trackingMap.get("keep");
        // Remove unused entries
        trackingMap.expungeUnused();
        assertEquals(1, trackingMap.size(), "Only the accessed entry should remain after expungeUnused().");
        assertTrue(trackingMap.containsKey("keep"), "The accessed key must still be present.");
        assertFalse(trackingMap.containsKey("discard"), "The unaccessed key must have been removed.");
        assertFalse(trackingMap.containsKey("alsoDiscard"), "The unaccessed key must have been removed.");
    }

    /**
     * Repeated calls to get() for the same key must not duplicate entries in keysUsed().
     */
    @Test
    void repeatedGetsDoNotDuplicateKeyInKeysUsed() {
        backingMap.put("dup", "value");
        trackingMap.get("dup");
        trackingMap.get("dup");
        trackingMap.get("dup");
        assertEquals(1, trackingMap.keysUsed().size(), "Repeated accesses of the same key must not create duplicate entries in keysUsed().");
        assertTrue(trackingMap.keysUsed().contains("dup"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getWithWrongGenericKeyThrowsClassCastException() {
        backingMap.put("one", "1");
        // The map is declared as TrackingMap<String, String>. Supplying an Integer
        // forces the cast ((K)key) inside get() to fail.
        assertThrows(ClassCastException.class, () -> trackingMap.get(123), "Supplying a key of the wrong generic type must raise ClassCastException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNullKeyWhenPresentReturnsValueAndTracksKey() {
        backingMap.put(null, "zero");
        String result = trackingMap.get(null);
        assertEquals("zero", result, "A null key that exists must return its associated value");
        assertTrue(trackingMap.keysUsed().contains(null), "The null key must be recorded in the read‑keys set after get(null)");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getCustomObjectKeyReturnsValueAndRecordsExactKey() {
        // Use a TrackingMap with a custom key type.
        Map<CustomKey, String> customBacking = new HashMap<>();
        CustomKey ck = new CustomKey("id-123");
        customBacking.put(ck, "customValue");
        TrackingMap<CustomKey, String> customTrackingMap = new TrackingMap<>(customBacking);
        // a different instance but equal
        String value = customTrackingMap.get(new CustomKey("id-123"));
        assertEquals("customValue", value, "The value associated with the custom key must be returned");
        // The read‑keys set should contain the *instance* that was passed to get()
        assertTrue(customTrackingMap.keysUsed().contains(new CustomKey("id-123")), "The key used in the get() call must be present in keysUsed()");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: get({0}) does not change size")
    @MethodSource("sizeUnchangedProvider")
    void getDoesNotChangeMapSize(Object key) {
        // Populate the map with three entries.
        backingMap.put("a", "A");
        backingMap.put("b", "B");
        backingMap.put("c", "C");
        int sizeBefore = trackingMap.size();
        // Perform the get operation (key may be present, absent or null).
        trackingMap.get(key);
        assertEquals(sizeBefore, trackingMap.size(), "Calling get() must not modify the map size");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getWhenInternalMapIsNullThrowsNullPointerException() throws Exception {
        // Create a normal TrackingMap first.
        TrackingMap<String, String> map = new TrackingMap<>(backingMap);
        // Use reflection to set the private final field 'internalMap' to null.
        Field internalMapField = TrackingMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, null);
        assertThrows(NullPointerException.class, () -> map.get("anyKey"), "If internalMap is null, get() must throw NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getAbsentKeyIsRecordedInReadKeys() {
        // No entry for "orange" in the backing map.
        trackingMap.get("orange");
        assertTrue(trackingMap.keysUsed().contains("orange"), "Even when the key is absent, it must be recorded in keysUsed()");
    }
}
