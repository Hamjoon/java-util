package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class TrackingMap_keysUsed_Test {

    private TrackingMap<String, Integer> trackingMap;

    private Map<String, Integer> backingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a simple backing map with a few entries; each test can add more entries as required.
        backingMap = new HashMap<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        // Create the TrackingMap instance under test.
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        trackingMap = null;
        backingMap = null;
    }

    @Test
    void keysUsed_isInitiallyEmpty() {
        Set<String> usedKeys = trackingMap.keysUsed();
        assertNotNull(usedKeys, "keysUsed() should never return null");
        assertTrue(usedKeys.isEmpty(), "keysUsed() should be empty before any reads");
    }

    @Test
    void keysUsed_collectsKeysWhenAccessed() {
        // Access a key that exists
        Integer value = trackingMap.get("two");
        assertEquals(2, value, "The value returned by get should match the backing map");
        // Access a key that does not exist (should return null)
        Integer missing = trackingMap.get("missing");
        assertNull(missing, "Getting a non‑existent key should return null");
        Set<String> usedKeys = trackingMap.keysUsed();
        // The set should contain the keys that were read, regardless of whether they existed
        assertTrue(usedKeys.contains("two"), "keysUsed() should contain a key that was successfully read");
        assertTrue(usedKeys.contains("missing"), "keysUsed() should contain a key that was attempted to be read");
        // No other keys should be present
        assertEquals(2, usedKeys.size(), "keysUsed() should contain exactly the keys that were accessed");
    }

    @Test
    void keysUsed_returnsSameInstanceOnMultipleCalls() {
        Set<String> firstCall = trackingMap.keysUsed();
        Set<String> secondCall = trackingMap.keysUsed();
        assertSame(firstCall, secondCall, "Multiple calls to keysUsed() should return the same Set instance");
    }

    @Test
    void keysUsed_afterSuccessfulGet_recordsKey() {
        // Add a new entry to the backing map for this test
        trackingMap.put("alpha", 1);
        // Perform the read operation
        Integer val = trackingMap.get("alpha");
        assertEquals(1, val, "Value returned by get should match the inserted value");
        Set<String> used = trackingMap.keysUsed();
        assertEquals(Set.of("alpha"), used, "keysUsed() should contain only the accessed key \"alpha\"");
    }

    @Test
    void keysUsed_afterGetOfMissingKey_recordsKey() {
        // No entry for "missing" exists in the map
        Integer val = trackingMap.get("missing");
        assertNull(val, "Getting a missing key should return null");
        Set<String> used = trackingMap.keysUsed();
        assertEquals(Set.of("missing"), used, "keysUsed() should contain the missing key after get");
    }

    @Test
    void keysUsed_afterContainsKey_recordsKey() {
        // Ensure the key is not present to also verify that presence does not matter
        boolean contains = trackingMap.containsKey("beta");
        assertFalse(contains, "containsKey should return false for a non‑existent key");
        Set<String> used = trackingMap.keysUsed();
        assertEquals(Set.of("beta"), used, "keysUsed() should contain the key queried via containsKey");
    }

    @ParameterizedTest(name = "keysUsed accumulates reads for key \"{0}\"")
    @CsvSource({ "x", "y", "z" })
    void keysUsed_accumulatesMultipleReads(String key) {
        // Perform a read operation for each key; we use get() for simplicity.
        // ensure the key exists
        trackingMap.put(key, key.length());
        trackingMap.get(key);
        // also call containsKey to verify duplicate handling
        trackingMap.containsKey(key);
        Set<String> used = trackingMap.keysUsed();
        // After each iteration we expect the set to contain all keys seen so far.
        // Since the test is parameterized, we assert that the current key is present.
        assertTrue(used.contains(key), "keysUsed() should contain the key \"" + key + "\" after read");
    }

    @Test
    void keysUsed_accumulatesMultipleDistinctReads_withoutDuplication() {
        // Distinct keys to read
        List<String> keys = List.of("x", "y", "z");
        for (String k : keys) {
            trackingMap.put(k, k.length());
            trackingMap.get(k);
        }
        Set<String> used = trackingMap.keysUsed();
        assertEquals(new HashSet<>(keys), used, "keysUsed() should contain all distinct accessed keys");
        assertEquals(3, used.size(), "keysUsed() size should match number of distinct reads");
    }

    @Test
    void keysUsed_afterExpungeUnused_removesAbsentKeys() {
        // Prepare a map with only "p" and "q"
        Map<String, Integer> customBacking = new HashMap<>();
        customBacking.put("p", 10);
        customBacking.put("q", 20);
        TrackingMap<String, Integer> customMap = new TrackingMap<>(customBacking);
        // Simulate reads: existing keys "p","q" and a missing key "r"
        customMap.get("p");
        customMap.get("q");
        // r does not exist
        customMap.get("r");
        // Verify initial state of read keys
        Set<String> beforeExpunge = customMap.keysUsed();
        assertTrue(beforeExpunge.containsAll(Set.of("p", "q", "r")), "Before expunge, read set should contain p, q, r");
        // Call expungeUnused() which should drop "r"
        customMap.expungeUnused();
        Set<String> afterExpunge = customMap.keysUsed();
        assertTrue(afterExpunge.containsAll(Set.of("p", "q")), "After expunge, read set should still contain existing keys");
        assertFalse(afterExpunge.contains("r"), "After expunge, missing key \"r\" should be removed from read set");
        assertEquals(2, afterExpunge.size(), "Read set size after expunge should be 2");
    }

    @Test
    void keysUsed_afterClear_resetsReadSet() {
        // Perform some reads to populate the read set
        trackingMap.get("one");
        trackingMap.containsKey("two");
        assertFalse(trackingMap.keysUsed().isEmpty(), "Read set should not be empty before clear");
        // Clear the map; according to specification, this should also reset the read set
        trackingMap.clear();
        Set<String> usedAfterClear = trackingMap.keysUsed();
        assertNotNull(usedAfterClear, "keysUsed() should never return null even after clear");
        assertTrue(usedAfterClear.isEmpty(), "Read set should be empty after clear");
    }

    @Test
    void informAdditionalUsage_addsKeysDirectly() {
        // This test verifies the helper method used by some callers.
        Collection<String> extra = List.of("extra1", "extra2");
        trackingMap.informAdditionalUsage(extra);
        Set<String> used = trackingMap.keysUsed();
        assertTrue(used.containsAll(extra), "informAdditionalUsage should add provided keys to the read set");
        assertEquals(2, used.size(), "Read set size should match number of added keys");
    }
}
