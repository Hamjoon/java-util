package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TrackingMap_get_Test {

    private Map<String, Integer> backingMap;

    private TrackingMap<String, Integer> trackingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a simple backing map with a few entries.
        backingMap = new HashMap<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        // Create the TrackingMap instance under test.
        trackingMap = new TrackingMap<>(backingMap);
        // a default non‑empty backing map – individual tests can replace it via reflection.
        backingMap = new HashMap<>();
        backingMap.put("alpha", 10);
        // explicit null value
        backingMap.put("beta", null);
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        backingMap = null;
        trackingMap = null;
        backingMap = null;
        trackingMap = null;
    }

    private static Stream<Arguments> standardRetrievalProvider() {
        return Stream.of(// key, expectedValue, description
        Arguments.of("alpha", 10, "Key \"alpha\" exists with non‑null value"), Arguments.of("beta", null, "Key \"beta\" exists but maps to null"));
    }

    private static Stream<Arguments> missingKeyProvider() {
        return Stream.of(Arguments.of("gamma", null, "Key not present in the map"));
    }

    /**
     * Replaces the {@code internalMap} field of the supplied {@link TrackingMap}
     * instance via reflection.
     *
     * @param map   the TrackingMap under test
     * @param value the new internal map (may be {@code null})
     */
    private static void setInternalMap(TrackingMap<?, ?> map, Map<?, ?> value) throws Exception {
        Field f = TrackingMap.class.getDeclaredField("internalMap");
        f.setAccessible(true);
        f.set(map, value);
    }

    /**
     * Replaces the {@code readKeys} field of the supplied {@link TrackingMap}
     * instance via reflection.
     *
     * @param map   the TrackingMap under test
     * @param value the new readKeys set (may be {@code null})
     */
    private static void setReadKeys(TrackingMap<?, ?> map, Set<?> value) throws Exception {
        Field f = TrackingMap.class.getDeclaredField("readKeys");
        f.setAccessible(true);
        f.set(map, value);
    }

    @Test
    void get_existingKey_returnsValueAndTracksKey() {
        // GIVEN
        String key = "two";
        // WHEN
        Integer result = trackingMap.get(key);
        // THEN
        assertEquals(2, result, "The value returned by get() should match the backing map.");
        Set<String> usedKeys = trackingMap.keysUsed();
        assertTrue(usedKeys.contains(key), "The accessed key should be recorded in keysUsed().");
    }

    @Test
    void get_missingKey_returnsNullAndTracksKey() {
        // GIVEN
        String missingKey = "absent";
        // WHEN
        Integer result = trackingMap.get(missingKey);
        // THEN
        assertNull(result, "get() should return null for a key that is not present in the backing map.");
        Set<String> usedKeys = trackingMap.keysUsed();
        assertTrue(usedKeys.contains(missingKey), "Even when the key is missing, it should still be recorded in keysUsed().");
    }

    @Test
    void get_multipleCalls_accumulatesAllAccessedKeys() {
        // GIVEN
        String[] keys = { "one", "three", "unknown" };
        // Populate the backing map with only the first two keys (already done in setup).
        // WHEN
        for (String k : keys) {
            trackingMap.get(k);
        }
        // THEN
        Set<String> usedKeys = trackingMap.keysUsed();
        for (String k : keys) {
            assertTrue(usedKeys.contains(k), "Key '" + k + "' should be present in keysUsed() after get().");
        }
        // Ensure no extra keys are present.
        assertEquals(keys.length, usedKeys.size(), "keysUsed() should contain exactly the keys that were accessed.");
    }

    @ParameterizedTest(name = "[Standard Retrieval] get({0}) → {1}")
    @MethodSource("standardRetrievalProvider")
    void get_standardRetrieval(String key, Integer expected) {
        // WHEN
        Integer result = trackingMap.get(key);
        // THEN
        assertEquals(expected, result, "Returned value should match the value stored in the backing map.");
        Set<String> used = trackingMap.keysUsed();
        assertTrue(used.contains(key), "The accessed key must be recorded in keysUsed().");
    }

    @ParameterizedTest(name = "[Missing Key] get({0}) → null")
    @MethodSource("missingKeyProvider")
    void get_missingKey(String missingKey, Integer ignored, String description) {
        // WHEN
        Integer result = trackingMap.get(missingKey);
        // THEN
        assertNull(result, "Missing keys should return null.");
        Set<String> used = trackingMap.keysUsed();
        assertTrue(used.contains(missingKey), "Even missing keys must be recorded in keysUsed().");
    }

    @Test
    void get_nullKey_behaviourDependsOnBackingMap() {
        // Backing map does not contain a null key → should return null and record null.
        Integer result = trackingMap.get(null);
        assertNull(result, "Null key on a HashMap should return null.");
        Set<String> used = trackingMap.keysUsed();
        assertTrue(used.contains(null), "Null key must be recorded in keysUsed().");
    }

    @Test
    void get_invalidTypeKey_throwsClassCastException_andDoesNotTrack() throws Exception {
        // The map is declared with String keys; passing an Integer should cause a cast failure.
        Integer badKey = 123;
        // Capture the current readKeys set for later comparison.
        Set<String> before = new HashSet<>(trackingMap.keysUsed());
        assertThrows(ClassCastException.class, () -> trackingMap.get(badKey), "Passing a key of the wrong type must throw ClassCastException.");
        // Ensure the readKeys set has not been modified.
        Set<String> after = trackingMap.keysUsed();
        assertEquals(before, after, "keysUsed() must remain unchanged after a ClassCastException.");
    }

    @Test
    void get_duplicateReadTracking_setRemainsUnique() {
        // First call – records the key.
        trackingMap.get("alpha");
        // Second call – should not create a duplicate entry.
        trackingMap.get("alpha");
        Set<String> used = trackingMap.keysUsed();
        assertEquals(1, used.size(), "keysUsed() should contain only one instance of the duplicated key.");
        assertTrue(used.contains("alpha"));
    }

    @Test
    void get_emptyMap_returnsNullAndTracksKey() {
        // Replace internal map with an empty one via reflection.
        Map<String, Integer> empty = new HashMap<>();
        setInternalMap(trackingMap, empty);
        Integer result = trackingMap.get("anyKey");
        assertNull(result, "Lookup on an empty map must return null.");
        Set<String> used = trackingMap.keysUsed();
        assertTrue(used.contains("anyKey"), "Even on empty map the key must be recorded.");
    }

    @Test
    void get_nullInternalMap_throwsNullPointerException() throws Exception {
        // Force internalMap to null.
        setInternalMap(trackingMap, null);
        assertThrows(NullPointerException.class, () -> trackingMap.get("any"), "Calling get when internalMap is null must throw NPE.");
    }

    @Test
    void get_nullReadKeysSet_throwsNullPointerException() throws Exception {
        // Force readKeys to null.
        setReadKeys(trackingMap, null);
        // The method attempts to add the key before returning, leading to NPE.
        assertThrows(NullPointerException.class, () -> trackingMap.get("any"), "Calling get when readKeys is null must throw NPE.");
    }

    @Test
    void get_treeMap_nullKey_throwsNullPointerException() {
        // TreeMap does not allow null keys – use it as the backing map.
        TreeMap<String, Integer> treeMap = new TreeMap<>();
        treeMap.put("a", 1);
        setInternalMap(trackingMap, treeMap);
        assertThrows(NullPointerException.class, () -> trackingMap.get(null), "TreeMap.get(null) must throw NPE before the key is recorded.");
    }

    @Test
    void get_unmodifiableReadKeys_throwsUnsupportedOperationException() throws Exception {
        // Replace readKeys with an unmodifiable view.
        Set<String> modifiable = new HashSet<>();
        Set<String> unmodifiable = Collections.unmodifiableSet(modifiable);
        setReadKeys(trackingMap, unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> trackingMap.get("alpha"), "Adding to an unmodifiable readKeys set must throw UOE.");
    }

//     @Test
//     void get_enumSet_nullKey_throwsNullPointerException() throws Exception {
//         // Use EnumSet as readKeys – it rejects null elements.
//         Set<SampleEnum> enumSet = EnumSet.noneOf(SampleEnum.class);
//         // The TrackingMap instance is typed with String, but we can still inject the EnumSet via reflection.
//         @SuppressWarnings("unchecked")
//         Set<String> rawEnumSet = (Set<String>) (Set<?>) enumSet;
//         setReadKeys(trackingMap, rawEnumSet);
//         assertThrows(NullPointerException.class, () -> trackingMap.get(null), "EnumSet does not permit null elements; adding null must throw NPE.");
//     }
}