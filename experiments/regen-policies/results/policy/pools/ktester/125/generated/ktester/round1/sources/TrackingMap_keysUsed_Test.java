package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TrackingMap_keysUsed_Test {

    private TrackingMap<String, String> trackingMap;

    private Map<String, String> backingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Use a plain HashMap as the underlying map – it is sufficient for the
        // behaviour we want to verify (keys are recorded regardless of the map
        // implementation).
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and avoid accidental cross‑test reuse.
        trackingMap = null;
        backingMap = null;
    }

    // Example of a method source – not used currently but kept for future extensions
    static Stream<Arguments> nonReadOperationsProvider() {
        return Stream.of(Arguments.of((Runnable) () -> {
            TrackingMap<String, String> map = new TrackingMap<>(new HashMap<>());
            map.put("k1", "v1");
        }), Arguments.of((Runnable) () -> {
            TrackingMap<String, String> map = new TrackingMap<>(new HashMap<>());
            map.remove("k1");
        }), Arguments.of((Runnable) () -> {
            TrackingMap<String, String> map = new TrackingMap<>(new HashMap<>());
            map.clear();
        }));
    }

    @Test
    void keysUsed_isEmptyOnNewMap() {
        Set<String> used = trackingMap.keysUsed();
        assertNotNull(used, "keysUsed() must never return null");
        assertTrue(used.isEmpty(), "A newly created TrackingMap should have no used keys");
    }

    @Test
    void keysUsed_recordsGetOnExistingKey() {
        backingMap.put("alpha", "A");
        backingMap.put("beta", "B");
        // Access a key via get()
        assertEquals("A", trackingMap.get("alpha"));
        Set<String> used = trackingMap.keysUsed();
        assertEquals(1, used.size());
        assertTrue(used.contains("alpha"));
    }

    @Test
    void keysUsed_recordsContainsKeyOnExistingKey() {
        backingMap.put("x", "X");
        backingMap.put("y", "Y");
        // Access a key via containsKey()
        assertTrue(trackingMap.containsKey("y"));
        Set<String> used = trackingMap.keysUsed();
        assertEquals(1, used.size());
        assertTrue(used.contains("y"));
    }

    @Test
    void keysUsed_recordsGetOnNonExistentKey() {
        backingMap.put("one", "1");
        // get() on a key that is not present – still counts as an access
        assertNull(trackingMap.get("missing"));
        Set<String> used = trackingMap.keysUsed();
        assertEquals(1, used.size());
        assertTrue(used.contains("missing"));
    }

    @Test
    void keysUsed_recordsContainsKeyOnNonExistentKey() {
        backingMap.put("a", "A");
        // containsKey() on a key that does not exist – still counts as an access
        assertFalse(trackingMap.containsKey("absent"));
        Set<String> used = trackingMap.keysUsed();
        assertEquals(1, used.size());
        assertTrue(used.contains("absent"));
    }

    @Test
    void keysUsed_aggregatesMultipleAccessesAndIgnoresDuplicates() {
        backingMap.put("k1", "v1");
        backingMap.put("k2", "v2");
        backingMap.put("k3", "v3");
        // Access a mixture of existing and non‑existing keys
        // existing
        trackingMap.get("k1");
        // non‑existing
        trackingMap.get("missing1");
        // existing
        trackingMap.containsKey("k2");
        // non‑existing
        trackingMap.containsKey("missing2");
        // duplicate – should not create a second entry
        trackingMap.get("k1");
        Set<String> used = trackingMap.keysUsed();
        assertEquals(4, used.size(), "Four distinct keys should have been recorded");
        assertTrue(used.containsAll(Set.of("k1", "k2", "missing1", "missing2")));
    }

    @Test
    void keysUsed_isLiveAndReflectsSubsequentAccesses() {
        backingMap.put("first", "1");
        Set<String> used = trackingMap.keysUsed();
        // Initially empty
        assertTrue(used.isEmpty());
        // Access a key after we already have a reference to the set
        trackingMap.get("first");
        // The same Set instance should now contain the newly accessed key
        assertEquals(1, used.size());
        assertTrue(used.contains("first"));
    }

    @Test
    void keysUsed_doesNotCountContainsValueCalls() {
        backingMap.put("foo", "bar");
        // should not affect keysUsed
        trackingMap.containsValue("bar");
        Set<String> used = trackingMap.keysUsed();
        assertTrue(used.isEmpty(), "containsValue must not be considered a key access");
    }

    @Test
    void keysUsed_modifyReturnedSet_removalIsReflected() {
        // Read a key so that it appears in the tracking set
        trackingMap.get("epsilon");
        Set<String> used = trackingMap.keysUsed();
        assertTrue(used.contains("epsilon"));
        // Remove the key directly from the returned Set
        used.remove("epsilon");
        // A fresh call must see the modification because the same Set instance is stored internally
        Set<String> usedAgain = trackingMap.keysUsed();
        assertFalse(usedAgain.contains("epsilon"));
        assertTrue(usedAgain.isEmpty(), "After removal the set should be empty");
    }

    @Test
    void keysUsed_addToReturnedSet_isLive() {
        // initial read
        trackingMap.get("zeta");
        Set<String> used = trackingMap.keysUsed();
        assertTrue(used.contains("zeta"));
        // Add a new key directly to the Set
        used.add("theta");
        // The map should now report both keys
        Set<String> usedAgain = trackingMap.keysUsed();
        assertEquals(Set.of("zeta", "theta"), usedAgain);
    }

    @Test
    void keysUsed_nonReadMutatingOperationsDoNotAffectTracking() {
        // Perform mutating operations without any reads
        trackingMap.put("k1", "v1");
        trackingMap.put("k2", "v2");
        trackingMap.remove("k1");
        trackingMap.clear();
        Set<String> used = trackingMap.keysUsed();
        assertTrue(used.isEmpty(), "Mutating operations without reads must not populate keysUsed");
    }

    @Test
    void keysUsed_queryOperationsOtherThanGetDoNotAffectTracking() {
        trackingMap.put("a", "1");
        // this *does* count as a read – we want to ensure only get/containsKey count
        trackingMap.containsKey("a");
        trackingMap.containsValue("1");
        trackingMap.keySet();
        trackingMap.values();
        trackingMap.entrySet();
        // Only the containsKey call should have been recorded
        Set<String> used = trackingMap.keysUsed();
        assertEquals(Set.of("a"), used);
    }

    @Test
    void keysUsed_informAdditionalUsage_collectionMergesKeys() {
        // Read a key in the primary map
        trackingMap.get("x");
        // Prepare a collection of additional keys
        Collection<String> extra = List.of("y", "z");
        trackingMap.informAdditionalUsage(extra);
        Set<String> used = trackingMap.keysUsed();
        assertEquals(Set.of("x", "y", "z"), used);
    }

    @Test
    void keysUsed_informAdditionalUsage_otherTrackingMapMergesKeys() {
        // Primary map reads one key
        trackingMap.get("p");
        // Secondary map reads two keys
        TrackingMap<String, String> secondary = new TrackingMap<>(new HashMap<>());
        secondary.get("q");
        secondary.get("r");
        // Merge secondary's usage into primary
        trackingMap.informAdditionalUsage(secondary);
        Set<String> used = trackingMap.keysUsed();
        assertEquals(Set.of("p", "q", "r"), used);
    }

    @Test
    void keysUsed_afterClear_retainsPreviouslyReadKeys() {
        // Read two keys
        trackingMap.get("a");
        trackingMap.get("b");
        // Clear the underlying map – should not affect the tracking set
        trackingMap.clear();
        Set<String> used = trackingMap.keysUsed();
        assertEquals(Set.of("a", "b"), used);
    }

    @Test
    void keysUsed_afterRemove_retainsReadKey() {
        // Read a key
        trackingMap.get("toRemove");
        // Remove it from the underlying map
        trackingMap.remove("toRemove");
        Set<String> used = trackingMap.keysUsed();
        assertEquals(Set.of("toRemove"), used);
    }

    @Test
    void keysUsed_liveReferenceConsistency_multipleGets() {
        // First read
        trackingMap.get("first");
        Set<String> used = trackingMap.keysUsed();
        // Second read after we already hold the Set reference
        trackingMap.get("second");
        // The same Set instance must now contain both keys
        assertEquals(Set.of("first", "second"), used);
    }

    @Test
    void keysUsed_nullReadKeys_throwsNullPointerException() throws Exception {
        // Create a normal instance and then corrupt its internal state via reflection
        TrackingMap<String, String> corrupted = new TrackingMap<>(new HashMap<>());
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        // force the internal set to null
        readKeysField.set(corrupted, null);
        // The contract does not guard against a null field – a NPE is expected
        assertThrows(NullPointerException.class, corrupted::keysUsed, "Calling keysUsed() when internal readKeys is null should throw NPE");
    }
}
