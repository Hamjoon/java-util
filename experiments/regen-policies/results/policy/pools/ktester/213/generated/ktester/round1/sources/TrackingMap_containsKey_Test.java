package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class TrackingMap_containsKey_Test {

    private TrackingMap<String, String> trackingMap;

    private Map<String, String> backingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Use the same CaseInsensitiveMap implementation that the original test suite uses.
        backingMap = new CaseInsensitiveMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid cross‑test contamination.
        trackingMap.clear();
    }

    @Test
    void containsKeyExistingKey_returnsTrue_andRecordsAccess() {
        trackingMap.put("alpha", "A");
        boolean result = trackingMap.containsKey("alpha");
        assertTrue(result, "containsKey should return true for an existing key");
        assertEquals(1, trackingMap.keysUsed().size(), "Exactly one key should be recorded as used");
        assertTrue(trackingMap.keysUsed().contains("alpha"), "The accessed key must be present in keysUsed()");
    }

    @Test
    void containsKeyNonExistingKey_returnsFalse_andRecordsAccess() {
        trackingMap.put("beta", "B");
        boolean result = trackingMap.containsKey("gamma");
        assertFalse(result, "containsKey should return false for a missing key");
        assertEquals(1, trackingMap.keysUsed().size(), "A missing key is still considered an access and must be recorded");
        assertTrue(trackingMap.keysUsed().contains("gamma"), "The missing key must be present in keysUsed()");
    }

    @Test
    void containsKeyIsCaseInsensitiveWhenBackingMapIsCaseInsensitive() {
        trackingMap.put("First", "value");
        // The backing map (CaseInsensitiveMap) treats keys case‑insensitively.
        boolean result = trackingMap.containsKey("fIrSt");
        assertTrue(result, "containsKey should succeed regardless of case");
        assertEquals(1, trackingMap.keysUsed().size(), "Only one distinct key access should be recorded");
        // The key stored in keysUsed() is the exact argument passed to containsKey.
        assertTrue(trackingMap.keysUsed().contains("fIrSt"), "The key recorded should match the argument supplied to containsKey");
    }

    @Test
    void containsKeyMultipleDistinctKeys_areAllRecorded() {
        trackingMap.put("x", "1");
        trackingMap.put("y", "2");
        trackingMap.containsKey("x");
        trackingMap.containsKey("y");
        // Re‑checking an already recorded key must not create a duplicate entry.
        trackingMap.containsKey("x");
        assertEquals(2, trackingMap.keysUsed().size(), "Both distinct keys should be recorded exactly once");
        assertTrue(trackingMap.keysUsed().containsAll(java.util.Set.of("x", "y")), "Both 'x' and 'y' must be present in keysUsed()");
    }

    @Test
    void containsKeyNullKey_isHandledAndRecorded() {
        // HashMap (the default backing map) permits null keys.
        trackingMap.put(null, "nullValue");
        boolean result = trackingMap.containsKey(null);
        assertTrue(result, "containsKey should return true for a present null key");
        assertEquals(1, trackingMap.keysUsed().size(), "The null key access must be recorded");
        assertTrue(trackingMap.keysUsed().contains(null), "keysUsed() must contain the null key");
    }

    @Test
    void expungeUnusedKeepsOnlyKeysAccessedViaContainsKey() {
        trackingMap.put("keep", "value1");
        trackingMap.put("discard", "value2");
        // Access only "keep" via containsKey.
        trackingMap.containsKey("keep");
        // Do NOT access "discard".
        trackingMap.expungeUnused();
        assertEquals(1, trackingMap.size(), "After expungeUnused only the accessed entry should remain");
        assertTrue(trackingMap.containsKey("keep"), "The accessed key must still be present");
        assertFalse(trackingMap.containsKey("discard"), "The non‑accessed key must have been removed");
    }

    /**
     * {@code null} key is *absent* from the map – the method should return {@code false}
     * but still record the lookup.
     */
    @Test
    void containsKeyNullKeyAbsent_returnsFalse_andRecordsAccess() {
        // No entry for null is added.
        boolean result = trackingMap.containsKey(null);
        assertFalse(result, "containsKey should return false when null key is absent");
        assertEquals(1, trackingMap.keysUsed().size(), "The null key access must still be recorded");
        assertTrue(trackingMap.keysUsed().contains(null), "keysUsed() must contain the null key even though it was not present");
    }

    /**
     * Passing a key of the wrong generic type (e.g., {@code Integer} when the map is
     * {@code <String, Integer>}) should *not* throw, should return {@code false},
     * and should still add the key to the {@code readKeys} set (which is a raw Set at runtime).
     */
    @Test
    void containsKeyWrongTypeKey_returnsFalse_andRecordsKeyWithoutException() {
        // Create a TrackingMap with a different generic signature.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        // The map is empty, so any lookup returns false.
        // integer key
        boolean result = map.containsKey(123);
        assertFalse(result, "containsKey should return false for a key of the wrong type");
        // The internal Set is declared as Set<K> but due to type erasure it accepts any Object.
        assertEquals(1, map.keysUsed().size(), "The wrong‑type key should still be recorded in keysUsed()");
        // The stored element is the raw Integer instance.
        assertTrue(map.keysUsed().contains(123), "keysUsed() must contain the integer key that was looked up");
    }

    /**
     * Repeated calls with the same key must not duplicate entries in {@code keysUsed()}.
     */
    @Test
    void containsKeyMultipleCallsSameKey_recordsOnlyOnce() {
        trackingMap.put("apple", "red");
        // First call – present.
        assertTrue(trackingMap.containsKey("apple"));
        // Second call – same key.
        assertTrue(trackingMap.containsKey("apple"));
        // Third call – same key again.
        assertTrue(trackingMap.containsKey("apple"));
        assertEquals(1, trackingMap.keysUsed().size(), "Repeated lookups of the same key must result in a single entry in keysUsed()");
        assertTrue(trackingMap.keysUsed().contains("apple"));
    }

    /**
     * After a key has been removed, {@code containsKey} should return {@code false}
     * but still record the lookup attempt.
     */
    @Test
    void containsKeyAfterRemoval_returnsFalse_andRecordsAccess() {
        trackingMap.put("apple", "red");
        // remove the entry
        trackingMap.remove("apple");
        boolean result = trackingMap.containsKey("apple");
        assertFalse(result, "containsKey should return false after the key has been removed");
        assertEquals(1, trackingMap.keysUsed().size(), "The lookup after removal must still be recorded");
        assertTrue(trackingMap.keysUsed().contains("apple"));
    }

    /**
     * Lookups on an empty map should always return {@code false}
     * while still recording the attempted key.
     */
    @Test
    void containsKeyEmptyMap_returnsFalse_andRecordsKey() {
        // Ensure the map is empty.
        assertTrue(trackingMap.isEmpty(), "Pre‑condition: map should be empty");
        boolean result = trackingMap.containsKey("anyKey");
        assertFalse(result, "containsKey on an empty map must return false");
        assertEquals(1, trackingMap.keysUsed().size(), "Even a failed lookup must be recorded");
        assertTrue(trackingMap.keysUsed().contains("anyKey"));
    }

    /**
     * Simulate a corrupted {@code TrackingMap} where {@code internalMap} is {@code null}.
     * The method should throw a {@link NullPointerException}.
     */
    @Test
    void containsKeyInternalMapNull_throwsNullPointerException() throws Exception {
        // Use reflection to set the private field 'internalMap' to null.
        Field internalMapField = TrackingMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(trackingMap, null);
        // The call is expected to throw NPE because internalMap is null.
        assertThrows(NullPointerException.class, () -> trackingMap.containsKey("anyKey"), "Calling containsKey when internalMap is null should throw NullPointerException");
    }

    /**
     * Parameterized version that checks both present and absent keys in a single test.
     * Demonstrates usage of {@code @ParameterizedTest} for similar scenarios.
     */
    @ParameterizedTest(name = "[{index}] key={0} present={1}")
    @CsvSource({ "'apple', true", "'banana', false" })
    void containsKeyParameterized(String key, boolean shouldBePresent) {
        // Prepare map: only "apple" is present.
        trackingMap.put("apple", "A");
        boolean result = trackingMap.containsKey(key);
        assertEquals(shouldBePresent, result, () -> "containsKey should return " + shouldBePresent + " for key '" + key + "'");
        assertEquals(1, trackingMap.keysUsed().size(), "Each lookup must be recorded exactly once");
        assertTrue(trackingMap.keysUsed().contains(key), "keysUsed() must contain the looked‑up key");
    }
}
