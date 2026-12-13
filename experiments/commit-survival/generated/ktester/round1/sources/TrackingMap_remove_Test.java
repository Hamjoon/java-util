package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@ExtendWith(MockitoExtension.class)
class TrackingMap_remove_Test {

    @Mock
    private Map<String, Integer> mockInternalMap;

    private TrackingMap<String, Integer> trackingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test, using the mocked internal map
        trackingMap = new TrackingMap<>(mockInternalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests
        reset(mockInternalMap);
    }

    @Test
    void remove_existingKey_keyRemovedFromReadKeysAndReturned() {
        // GIVEN
        String key = "alpha";
        Integer expectedValue = 42;
        // Simulate that the key has been "read" already – keysUsed() returns the mutable set
        Set<String> usedKeys = trackingMap.keysUsed();
        usedKeys.add(key);
        assertTrue(usedKeys.contains(key), "Pre‑condition: key must be present in readKeys");
        // Mock the internal map's behaviour
        when(mockInternalMap.remove(key)).thenReturn(expectedValue);
        // WHEN
        Integer actual = trackingMap.remove(key);
        // THEN
        assertEquals(expectedValue, actual, "remove should return the value from the wrapped map");
        assertFalse(usedKeys.contains(key), "Key should have been removed from readKeys");
        verify(mockInternalMap, times(1)).remove(key);
    }

    @Test
    void remove_nonExistingKey_keyNotInReadKeysAndNullReturned() {
        // GIVEN
        String key = "beta";
        // Ensure the key is not in the read‑keys set
        Set<String> usedKeys = trackingMap.keysUsed();
        assertFalse(usedKeys.contains(key), "Pre‑condition: key must not be present in readKeys");
        // Mock the internal map to return null for a missing key
        when(mockInternalMap.remove(key)).thenReturn(null);
        // WHEN
        Integer actual = trackingMap.remove(key);
        // THEN
        assertNull(actual, "remove should return null when the wrapped map has no such key");
        // readKeys should remain unchanged (still not contain the key)
        assertFalse(usedKeys.contains(key), "readKeys should still not contain the key");
        verify(mockInternalMap, times(1)).remove(key);
    }

    @Test
    void remove_nullKey_throwsNullPointerExceptionFromInternalMap() {
        // GIVEN
        // Mockito will throw NPE when null is passed if the mock is not stubbed;
        // we explicitly stub to throw to verify propagation.
        when(mockInternalMap.remove(null)).thenThrow(new NullPointerException("null key"));
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> trackingMap.remove(null), "remove should propagate NullPointerException from the wrapped map");
        assertEquals("null key", ex.getMessage());
        verify(mockInternalMap, times(1)).remove(null);
    }

    @Test
    void remove_keyOnlyInReadKeys_keyRemovedFromReadKeysAndReturnsNull() {
        // GIVEN
        String key = "beta";
        Set<String> usedKeys = trackingMap.keysUsed();
        // key is tracked as read
        usedKeys.add(key);
        assertTrue(usedKeys.contains(key));
        // internal map does not contain the key → mock returns null
        when(mockInternalMap.remove(key)).thenReturn(null);
        // WHEN
        Integer result = trackingMap.remove(key);
        // THEN
        assertNull(result, "Expected null because the internal map has no entry");
        assertFalse(usedKeys.contains(key), "Key must be removed from readKeys even if not present in map");
        verify(mockInternalMap, times(1)).remove(key);
    }

    @Test
    void remove_keyAbsentFromBoth_readKeysUnchangedAndReturnsNull() {
        // GIVEN
        String key = "gamma";
        // empty set
        Set<String> usedKeys = trackingMap.keysUsed();
        assertFalse(usedKeys.contains(key));
        when(mockInternalMap.remove(key)).thenReturn(null);
        // WHEN
        Integer result = trackingMap.remove(key);
        // THEN
        assertNull(result);
        assertFalse(usedKeys.contains(key), "readKeys should stay unchanged");
        verify(mockInternalMap, times(1)).remove(key);
    }

    @Test
    void remove_keyPresentOnlyInInternalMap_returnsValueAndLeavesReadKeysUntouched() {
        // GIVEN
        String key = "epsilon";
        Integer value = 5;
        // readKeys does NOT contain the key
        Set<String> usedKeys = trackingMap.keysUsed();
        assertFalse(usedKeys.contains(key));
        // internal map contains the key
        when(mockInternalMap.remove(key)).thenReturn(value);
        // WHEN
        Integer result = trackingMap.remove(key);
        // THEN
        assertEquals(value, result);
        assertFalse(usedKeys.contains(key), "readKeys must stay untouched");
        verify(mockInternalMap, times(1)).remove(key);
    }

    @Test
    void remove_repeatedRemoval_firstCallRemoves_thenSecondCallReturnsNull() {
        // GIVEN
        String key = "delta";
        Integer value = 7;
        Set<String> usedKeys = trackingMap.keysUsed();
        usedKeys.add(key);
        assertTrue(usedKeys.contains(key));
        // First removal returns a value
        when(mockInternalMap.remove(key)).thenReturn(value).thenReturn(null);
        // WHEN – first removal
        Integer first = trackingMap.remove(key);
        // THEN
        assertEquals(value, first);
        assertFalse(usedKeys.contains(key), "Key must be removed from readKeys after first removal");
        // WHEN – second removal
        Integer second = trackingMap.remove(key);
        // THEN
        assertNull(second, "Second removal should return null because the entry no longer exists");
        verify(mockInternalMap, times(2)).remove(key);
    }

    @Test
    void remove_internalMapIsNull_throwsNullPointerException() throws Exception {
        // GIVEN – construct a TrackingMap with a mock, then replace the internal map with null via reflection
        Field internalMapField = TrackingMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(trackingMap, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> trackingMap.remove("anyKey"), "Calling remove when internalMap is null must throw NPE");
    }

    @Test
    void remove_readKeysIsNull_throwsNullPointerException() throws Exception {
        // GIVEN – make the private readKeys field null
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        readKeysField.set(trackingMap, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> trackingMap.remove("anyKey"), "Calling remove when readKeys is null must throw NPE");
    }

    @Test
    void remove_unmodifiableReadKeys_throwsUnsupportedOperationException() throws Exception {
        // GIVEN – replace readKeys with an unmodifiable set
        Set<String> unmodifiable = Collections.unmodifiableSet(new HashSet<>());
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        readKeysField.set(trackingMap, unmodifiable);
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> trackingMap.remove("someKey"), "Attempting to remove from an unmodifiable readKeys set must throw UOE");
    }

    @Test
    void remove_unmodifiableInternalMap_throwsUnsupportedOperationException() throws Exception {
        // GIVEN – replace internalMap with an unmodifiable map that contains an entry
        Map<String, Integer> backing = new HashMap<>();
        backing.put("someKey", 1);
        Map<String, Integer> unmodifiable = Collections.unmodifiableMap(backing);
        Field internalMapField = TrackingMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(trackingMap, unmodifiable);
        // readKeys removal will succeed (empty set)
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> trackingMap.remove("someKey"), "remove should propagate UOE from the underlying unmodifiable map");
    }

    @Test
    void remove_incompatibleKeyType_throwsClassCastException() {
        // GIVEN – a TrackingMap backed by a TreeMap<Integer,String> (requires Integer keys)
        TreeMap<Integer, String> treeMap = new TreeMap<>();
        treeMap.put(1, "one");
        TrackingMap<Integer, String> intStringMap = new TrackingMap<>(treeMap);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> intStringMap.remove("stringKey"), "TreeMap.remove with an incompatible key type must throw CCE");
    }

    @Test
    void remove_nullKeyOnMapDisallowingNull_throwsNullPointerException() throws Exception {
        // GIVEN – use a real ConcurrentHashMap (disallows null keys)
        ConcurrentMap<String, Integer> concurrentMap = new ConcurrentHashMap<>();
        concurrentMap.put("existing", 10);
        TrackingMap<String, Integer> map = new TrackingMap<>(concurrentMap);
        // Ensure readKeys is mutable (default) – no special setup needed
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> map.remove(null), "ConcurrentHashMap.remove(null) must throw NPE after readKeys.remove(null) succeeds");
    }
}
