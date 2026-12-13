package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

// Mockito not required for these tests but kept per template
@ExtendWith(MockitoExtension.class)
class TrackingMap_expungeUnused_Test {

    private TrackingMap<String, String> trackingMap;

    private Map<String, String> backingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Use a plain HashMap as the wrapped map – it is simple and well‑known.
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references – helps the GC and makes sure each test starts fresh.
        trackingMap = null;
        backingMap = null;
    }

    /**
     * Reflectively replace a private field on {@code trackingMap}.
     */
    private static void setPrivateField(TrackingMap<?, ?> map, String fieldName, Object value) {
        try {
            Field f = TrackingMap.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(map, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(// 1. No keys marked as used → map becomes empty
        Arguments.of(Map.of("A", "a", "B", "b", "C", "c"), Collections.emptySet(), Collections.emptySet(), "When no keys have been marked as used (readKeys is empty), expungeUnused() should remove all entries."), // 2. All keys marked as used → map unchanged
        Arguments.of(Map.of("A", "a", "B", "b", "C", "c"), Set.of("A", "B", "C"), Set.of("A", "B", "C"), "When every key present in the internal map has been marked as used, expungeUnused() must retain all entries."), // 3. Subset of keys used → only those remain
        Arguments.of(Map.of("A", "a", "B", "b", "C", "c"), Set.of("B"), Set.of("B"), "When only a subset of the keys are marked as used (key \"B\"), expungeUnused() should keep only those entries."), // 4. readKeys contains a non‑existent key → ignore it
        Arguments.of(Map.of("A", "a", "B", "b"), Set.of("Z", "A", "B"), Set.of("A", "B"), "If readKeys contains a key that does not exist in the internal map (key \"Z\"), expungeUnused() must ignore it."), // 5. internal map already empty → stays empty
        Arguments.of(Collections.emptyMap(), Set.of("A", "B"), Collections.emptySet(), "When the internal map is already empty, expungeUnused() should leave it empty."));
    }

    private static Stream<Arguments> additionalCasesProvider() {
        return Stream.of(// 1. Null key present and readKeys contains null → retain null key
        Arguments.of(Map.of(null, "nullValue", "A", "a"), Set.of((String) null), Set.of((String) null, "A"), "Map contains a null key with a non‑null value and readKeys also contains null. After expungeUnused() the null key must be retained."), // 2. Null key present but readKeys does NOT contain null → remove null key
        Arguments.of(Map.of(null, "nullValue", "A", "a"), Collections.emptySet(), Set.of("A"), "Map contains a null key but readKeys does not contain null. expungeUnused() should remove the null entry."), // 3. readKeys is a superset of map keys → all map entries retained
        Arguments.of(Map.of("A", "a", "B", "b", "C", "c"), Set.of("A", "B", "C", "X", "Y"), Set.of("A", "B", "C"), "readKeys is a superset of the internal map keys. Extra keys must be ignored and all original entries retained."), // 4. Idempotence – second call does not change map
        Arguments.of(Map.of("B", "b", "D", "d"), Set.of("B"), Set.of("B"), "Idempotence test: after the first call the map is reduced to only key B; a second immediate call must leave the map unchanged."), // 5. readKeys unchanged after expungeUnused
        Arguments.of(Map.of("A", "a", "B", "b"), Set.of("A", "B", "Z"), Set.of("A", "B"), "readKeys contains a key that does not exist in the map (Z) together with existing keys A and B. expungeUnused() must retain A and B, ignore Z, and must not modify the readKeys set itself."));
    }

    @Test
    void expungeUnused_RemovesAllWhenNoKeyWasAccessed() {
        // given
        trackingMap.put("a", "alpha");
        trackingMap.put("b", "beta");
        assertEquals(2, trackingMap.size());
        // when
        trackingMap.expungeUnused();
        // then
        assertEquals(0, trackingMap.size(), "All entries should be removed because no key was accessed");
        assertTrue(trackingMap.isEmpty());
        assertTrue(trackingMap.getWrappedMap().isEmpty(), "Wrapped map must also be empty");
    }

    @Test
    void expungeUnused_KeepsKeyAccessedViaGet() {
        // given
        trackingMap.put("first", "one");
        trackingMap.put("second", "two");
        // access only "first"
        assertEquals("one", trackingMap.get("first"));
        assertEquals(2, trackingMap.size());
        // when
        trackingMap.expungeUnused();
        // then
        assertEquals(1, trackingMap.size(), "Only the accessed key should remain");
        assertTrue(trackingMap.containsKey("first"));
        assertFalse(trackingMap.containsKey("second"));
        assertEquals("one", trackingMap.get("first"));
    }

    @Test
    void expungeUnused_KeepsKeyAccessedViaContainsKey() {
        // given
        trackingMap.put("x", "ex");
        trackingMap.put("y", "why");
        // call containsKey on "y"
        assertTrue(trackingMap.containsKey("y"));
        assertEquals(2, trackingMap.size());
        // when
        trackingMap.expungeUnused();
        // then
        assertEquals(1, trackingMap.size(), "Only the key used in containsKey should survive");
        assertTrue(trackingMap.containsKey("y"));
        assertFalse(trackingMap.containsKey("x"));
    }

    @Test
    void expungeUnused_MultipleCallsPreservePreviouslyAccessedKeys() {
        // given – first round
        trackingMap.put("k1", "v1");
        trackingMap.put("k2", "v2");
        trackingMap.put("k3", "v3");
        // access k1
        trackingMap.get("k1");
        // access k2
        trackingMap.containsKey("k2");
        // k3 is never accessed
        // when – first expunge
        trackingMap.expungeUnused();
        // then – after first expunge
        assertEquals(2, trackingMap.size());
        assertTrue(trackingMap.containsKey("k1"));
        assertTrue(trackingMap.containsKey("k2"));
        assertFalse(trackingMap.containsKey("k3"));
        // add a new entry that is never accessed
        trackingMap.put("k4", "v4");
        assertEquals(3, trackingMap.size());
        // when – second expunge (no new accesses)
        trackingMap.expungeUnused();
        // then – after second expunge
        assertEquals(2, trackingMap.size(), "Only the keys that were accessed before the first expunge should remain");
        assertTrue(trackingMap.containsKey("k1"));
        assertTrue(trackingMap.containsKey("k2"));
        assertFalse(trackingMap.containsKey("k4"));
    }

    @Test
    void expungeUnused_DoesNotAffectKeysUsedSet() {
        // given
        trackingMap.put("alpha", "A");
        trackingMap.put("beta", "B");
        // record usage
        trackingMap.get("alpha");
        // when
        trackingMap.expungeUnused();
        // then
        assertEquals(1, trackingMap.keysUsed().size(), "keysUsed should still contain only the accessed key");
        assertTrue(trackingMap.keysUsed().contains("alpha"));
    }

    /**
     * Retrieve a private field value via reflection (used for assertions).
     */
    @SuppressWarnings("unchecked")
    private static <T> T getPrivateField(TrackingMap<?, ?> map, String fieldName) {
        try {
            Field f = TrackingMap.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            return (T) f.get(map);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("normalCasesProvider")
    void expungeUnused_normalBehaviour(Map<String, String> initialMap, Set<String> readKeys, Set<String> expectedRemainingKeys, String description) {
        // Populate the backing map
        backingMap.putAll(initialMap);
        // Inject the readKeys set directly (simulating prior accesses)
        setPrivateField(trackingMap, "readKeys", new HashSet<>(readKeys));
        // Pre‑condition checks
        assertEquals(initialMap.size(), trackingMap.size(), "Pre‑condition: map size must match the supplied initial map.");
        // Act
        trackingMap.expungeUnused();
        // Verify that only the expected keys remain
        Set<String> actualKeys = trackingMap.keySet();
        assertEquals(expectedRemainingKeys, actualKeys, "After expungeUnused the key set does not match the expected set.");
        // The underlying wrapped map must reflect the same state
        assertEquals(expectedRemainingKeys, trackingMap.getWrappedMap().keySet(), "Wrapped map key set should be identical to TrackingMap key set.");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("additionalCasesProvider")
    void expungeUnused_additionalEdgeCases(Map<String, String> initialMap, Set<String> readKeys, Set<String> expectedRemainingKeys, String description) {
        // Populate the backing map (allow null keys)
        backingMap.putAll(initialMap);
        // Directly inject the readKeys set
        setPrivateField(trackingMap, "readKeys", new HashSet<>(readKeys));
        // First call
        trackingMap.expungeUnused();
        // Verify map content after first call
        assertEquals(expectedRemainingKeys, trackingMap.keySet(), "After first expungeUnused the key set is not as expected.");
        // For the idempotence case we call a second time and verify no change
        trackingMap.expungeUnused();
        assertEquals(expectedRemainingKeys, trackingMap.keySet(), "Second expungeUnused should not modify the map (idempotence).");
        // Verify that readKeys itself was not altered (except for possible removal of non‑existent keys)
        Set<String> actualReadKeys = getPrivateField(trackingMap, "readKeys");
        // The contract says readKeys should stay unchanged; we assert equality with the original set
        assertEquals(new HashSet<>(readKeys), actualReadKeys, "readKeys set must remain unchanged after expungeUnused.");
    }

    @Test
    void expungeUnused_throwsWhenInternalMapIsNull() throws Exception {
        // Simulate a TrackingMap whose internalMap field is null
        setPrivateField(trackingMap, "internalMap", null);
        // readKeys can be any non‑null set
        setPrivateField(trackingMap, "readKeys", new HashSet<>());
        assertThrows(NullPointerException.class, trackingMap::expungeUnused, "Calling expungeUnused() with a null internalMap should throw NullPointerException.");
    }

    @Test
    void expungeUnused_throwsWhenReadKeysIsNull() throws Exception {
        // internalMap is a normal mutable map
        setPrivateField(trackingMap, "readKeys", null);
        // Populate map to ensure internalMap is non‑null
        backingMap.put("A", "a");
        assertThrows(NullPointerException.class, trackingMap::expungeUnused, "Calling expungeUnused() with a null readKeys should throw NullPointerException.");
    }

    @Test
    void expungeUnused_throwsWhenInternalMapIsUnmodifiable() {
        // Create an unmodifiable map with some entries
        Map<String, String> unmodifiable = Collections.unmodifiableMap(new HashMap<>(Map.of("U", "u")));
        // Construct a new TrackingMap wrapping the unmodifiable map
        TrackingMap<String, String> map = new TrackingMap<>(unmodifiable);
        // Simulate that the key "U" has been used
        setPrivateField(map, "readKeys", new HashSet<>(Set.of("U")));
        assertThrows(UnsupportedOperationException.class, map::expungeUnused, "expungeUnused() on an unmodifiable map should throw UnsupportedOperationException.");
    }

    @Test
    void expungeUnused_throwsWhenInternalMapIsImmutableEmptyMap() {
        // Collections.emptyMap() returns an immutable empty map
        TrackingMap<String, String> map = new TrackingMap<>(Collections.emptyMap());
        // readKeys can be any set; it does not matter because the map is empty
        setPrivateField(map, "readKeys", new HashSet<>(Set.of("any")));
        assertThrows(UnsupportedOperationException.class, map::expungeUnused, "expungeUnused() on an immutable empty map should throw UnsupportedOperationException.");
    }
}