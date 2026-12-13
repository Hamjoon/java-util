package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class TrackingMap_clear_Test {

    private TrackingMap<String, Integer> trackingMap;

    private Map<String, Integer> backingMap;

    /**
     * A Map implementation whose clear() method always throws a RuntimeException.
     */
    private static class BadMap<K, V> extends HashMap<K, V> {

        @Override
        public void clear() {
            throw new RuntimeException("bad map clear");
        }
    }

    /**
     * A Set implementation whose clear() method always throws a RuntimeException.
     */
    private static class BadSet<E> extends HashSet<E> {

        @Override
        public void clear() {
            throw new RuntimeException("bad set clear");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a plain HashMap as the backing map – the behaviour of clear()
        // does not depend on any special Map implementation.
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no cross‑test contamination.
        trackingMap = null;
        backingMap = null;
    }

    /**
     * Uses reflection to set a private field on the given object.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the private field
     * @param value     the new value to assign
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    void clearOnEmptyMap() {
        // Preconditions: map is empty and no keys have been accessed.
        assertTrue(trackingMap.isEmpty(), "Map should start empty");
        assertEquals(0, trackingMap.keysUsed().size(), "No keys should be recorded");
        // Exercise
        trackingMap.clear();
        // Verify that both the internal map and the read‑key set are empty.
        assertTrue(trackingMap.isEmpty(), "Map should remain empty after clear()");
        assertEquals(0, trackingMap.size(), "Size must be zero after clear()");
        assertEquals(0, trackingMap.keysUsed().size(), "Read‑key set must be cleared");
    }

    @Test
    void clearAfterPutAndAccess() {
        // Populate the map and access some keys.
        trackingMap.put("a", 1);
        trackingMap.put("b", 2);
        trackingMap.put("c", 3);
        // Access two of the keys – this should register them in readKeys.
        trackingMap.get("a");
        trackingMap.containsKey("b");
        Set<String> usedBeforeClear = trackingMap.keysUsed();
        assertEquals(2, usedBeforeClear.size(), "Two keys should be recorded as used");
        // Exercise
        trackingMap.clear();
        // Verify that the map is empty and the usage set has been cleared.
        assertTrue(trackingMap.isEmpty(), "Map must be empty after clear()");
        assertEquals(0, trackingMap.size(), "Size must be zero after clear()");
        assertEquals(0, trackingMap.keysUsed().size(), "Read‑key set must be cleared after clear()");
        // Ensure the backing map reference is still the same instance.
        assertSame(backingMap, trackingMap.getWrappedMap(), "The wrapped map should remain the original backing map");
    }

    @Test
    void clearAfterPutNoAccess() {
        // Populate the map but do not read any keys.
        trackingMap.put("x", 10);
        trackingMap.put("y", 20);
        trackingMap.put("z", 30);
        assertEquals(0, trackingMap.keysUsed().size(), "No keys should be recorded when none have been accessed");
        // Exercise
        trackingMap.clear();
        // Verify that everything is cleared.
        assertTrue(trackingMap.isEmpty(), "Map must be empty after clear()");
        assertEquals(0, trackingMap.size(), "Size must be zero after clear()");
        assertEquals(0, trackingMap.keysUsed().size(), "Read‑key set must be cleared");
    }

    @Test
    void clearResetsReadKeysForSubsequentOperations() {
        // First round: put and access.
        trackingMap.put("k1", 100);
        // registers "k1"
        trackingMap.get("k1");
        trackingMap.clear();
        // After clear, the usage set should be empty.
        assertEquals(0, trackingMap.keysUsed().size(), "Read‑key set should be empty after clear()");
        // Second round: put new entries and access a different key.
        trackingMap.put("k2", 200);
        trackingMap.put("k3", 300);
        // registers "k3"
        trackingMap.containsKey("k3");
        Set<String> usedNow = trackingMap.keysUsed();
        assertEquals(1, usedNow.size(), "Only one key should be recorded after second access");
        assertTrue(usedNow.contains("k3"), "The recorded key must be 'k3'");
    }

    @Test
    void clearAfterPutAll() {
        // Bulk putAll operation.
        Map<String, Integer> bulk = new HashMap<>();
        bulk.put("p", 5);
        bulk.put("q", 6);
        bulk.put("r", 7);
        trackingMap.putAll(bulk);
        // Access one key to have a read‑key entry.
        trackingMap.get("p");
        // Verify pre‑conditions.
        assertEquals(3, trackingMap.size());
        assertEquals(1, trackingMap.keysUsed().size());
        // Exercise
        trackingMap.clear();
        // Verify complete emptiness.
        assertTrue(trackingMap.isEmpty(), "Map must be empty after clear()");
        assertEquals(0, trackingMap.size(), "Size must be zero after clear()");
        assertEquals(0, trackingMap.keysUsed().size(), "Read‑key set must be cleared");
        assertTrue(trackingMap.keySet().isEmpty(), "keySet must be empty after clear()");
        assertTrue(trackingMap.values().isEmpty(), "values collection must be empty after clear()");
    }

    @Test
    void clearWithNullKeyAndValue() {
        // Populate with a null key/value pair.
        trackingMap.put(null, null);
        // Access the null key – this should be recorded.
        trackingMap.get(null);
        assertEquals(1, trackingMap.keysUsed().size(), "Null key should be recorded as used");
        // Exercise
        trackingMap.clear();
        // Verify that map behaves as empty.
        assertTrue(trackingMap.isEmpty(), "Map must be empty after clear()");
        assertEquals(0, trackingMap.size());
        assertFalse(trackingMap.containsKey(null), "containsKey(null) must be false after clear()");
        assertNull(trackingMap.get(null), "get(null) must return null after clear()");
        assertEquals(0, trackingMap.keysUsed().size(), "Read‑key set must be cleared");
    }

    @Test
    void doubleClearIsIdempotent() {
        // Populate map.
        trackingMap.put("a", 1);
        trackingMap.put("b", 2);
        trackingMap.get("a");
        // First clear.
        trackingMap.clear();
        // Verify first clear.
        assertTrue(trackingMap.isEmpty());
        assertEquals(0, trackingMap.keysUsed().size());
        // Second clear – should not throw and leave state unchanged.
        assertDoesNotThrow(() -> trackingMap.clear(), "Second clear() should not throw");
        assertTrue(trackingMap.isEmpty());
        assertEquals(0, trackingMap.keysUsed().size());
    }

    @Test
    void clearAfterInformAdditionalUsageCollection() {
        // No entries, but we inform additional usage.
        Collection<String> extra = Arrays.asList("extra1", "extra2");
        trackingMap.informAdditionalUsage(extra);
        assertEquals(2, trackingMap.keysUsed().size(), "keysUsed should contain the additional keys before clear()");
        // Exercise
        trackingMap.clear();
        // Verify both map and read‑keys are empty.
        assertTrue(trackingMap.isEmpty(), "Map must be empty after clear()");
        assertEquals(0, trackingMap.keysUsed().size(), "Read‑key set must be cleared");
    }

    @Test
    void clearReflectsInWrappedMap() {
        // Populate via TrackingMap.
        trackingMap.put("x", 42);
        trackingMap.put("y", 84);
        assertFalse(trackingMap.getWrappedMap().isEmpty(), "Wrapped map should contain entries before clear()");
        // Exercise
        trackingMap.clear();
        // The external reference must now see an empty map.
        assertTrue(trackingMap.getWrappedMap().isEmpty(), "Wrapped map must be empty after clear()");
    }

    @Test
    void clearPropagatesUnsupportedOperationExceptionFromUnmodifiableMap() {
        // Wrap the backing map as unmodifiable.
        Map<String, Integer> unmodifiable = Collections.unmodifiableMap(backingMap);
        TrackingMap<String, Integer> tm = new TrackingMap<>(unmodifiable);
        // this will throw, so we add via backing map directly.
        tm.put("a", 1);
        backingMap.put("a", 1);
        // Exercise & Verify
        assertThrows(UnsupportedOperationException.class, tm::clear, "clear() should propagate UnsupportedOperationException from unmodifiable internal map");
    }

    @Test
    void clearPropagatesUnsupportedOperationExceptionFromUnmodifiableReadKeys() throws Exception {
        // Replace the private readKeys set with an unmodifiable view.
        Set<String> unmodifiableSet = Collections.unmodifiableSet(new HashSet<>());
        setPrivateField(trackingMap, "readKeys", unmodifiableSet);
        // Exercise & Verify
        assertThrows(UnsupportedOperationException.class, trackingMap::clear, "clear() should propagate UnsupportedOperationException from unmodifiable readKeys set");
    }

    @Test
    void clearThrowsNullPointerExceptionWhenInternalMapIsNull() throws Exception {
        // Nullify the internalMap field via reflection.
        setPrivateField(trackingMap, "internalMap", null);
        // Exercise & Verify
        assertThrows(NullPointerException.class, trackingMap::clear, "clear() should throw NullPointerException when internalMap is null");
    }

    @Test
    void clearThrowsNullPointerExceptionWhenReadKeysIsNull() throws Exception {
        // Nullify the readKeys field via reflection.
        setPrivateField(trackingMap, "readKeys", null);
        // Exercise & Verify
        assertThrows(NullPointerException.class, trackingMap::clear, "clear() should throw NullPointerException when readKeys is null");
    }

    @Test
    void clearPropagatesRuntimeExceptionFromBadMapImplementation() {
        // Custom map whose clear() throws RuntimeException.
        Map<String, Integer> badMap = new BadMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(badMap);
        // Populate via the underlying map directly to avoid clear() being called during put().
        badMap.put("x", 1);
        // Exercise & Verify
        RuntimeException ex = assertThrows(RuntimeException.class, tm::clear, "clear() should propagate RuntimeException from the underlying map");
        assertEquals("bad map clear", ex.getMessage());
    }

    @Test
    void clearPropagatesRuntimeExceptionFromBadSetImplementation() throws Exception {
        // Replace readKeys with a Set that throws on clear().
        Set<String> badSet = new BadSet<>();
        setPrivateField(trackingMap, "readKeys", badSet);
        // Exercise & Verify
        RuntimeException ex = assertThrows(RuntimeException.class, trackingMap::clear, "clear() should propagate RuntimeException from the readKeys set");
        assertEquals("bad set clear", ex.getMessage());
    }
}
