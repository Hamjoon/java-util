package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class TrackingMap_containsKey_Test {

    // Mocked internal map and the TrackingMap under test
    @Mock
    private Map<String, Integer> mockInternalMap;

    private TrackingMap<String, Integer> trackingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Mockito will inject the mock into this field because of @Mock annotation
        // Create the TrackingMap instance with the mocked internal map
        trackingMap = new TrackingMap<>(mockInternalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test to avoid cross‑test contamination
        reset(mockInternalMap);
    }

    /**
     * Sets a private field of the given object via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static List<Arguments> presentKeyProvider() {
        return List.of(Arguments.of("alpha"));
    }

    private static List<Arguments> absentKeyProvider() {
        return List.of(Arguments.of("beta"));
    }

    @Test
    void containsKey_returnsTrueAndRecordsKey_whenKeyExists() {
        // GIVEN
        String key = "existingKey";
        when(mockInternalMap.containsKey(key)).thenReturn(true);
        // WHEN
        boolean result = trackingMap.containsKey(key);
        // THEN
        assertTrue(result, "containsKey should return true for an existing key");
        // Verify that the underlying map was queried exactly once
        verify(mockInternalMap, times(1)).containsKey(key);
        // The key should be recorded in the read‑keys set
        Set<String> usedKeys = trackingMap.keysUsed();
        assertEquals(1, usedKeys.size(), "Exactly one key should be recorded");
        assertTrue(usedKeys.contains(key), "The used keys set should contain the queried key");
    }

    @Test
    void containsKey_returnsFalseAndRecordsKey_whenKeyDoesNotExist() {
        // GIVEN
        String key = "missingKey";
        when(mockInternalMap.containsKey(key)).thenReturn(false);
        // WHEN
        boolean result = trackingMap.containsKey(key);
        // THEN
        assertFalse(result, "containsKey should return false for a missing key");
        verify(mockInternalMap, times(1)).containsKey(key);
        Set<String> usedKeys = trackingMap.keysUsed();
        assertEquals(1, usedKeys.size(), "Exactly one key should be recorded even when not present");
        assertTrue(usedKeys.contains(key), "The used keys set should contain the queried key");
    }

    @Test
    void containsKey_recordsNullKey() {
        // GIVEN
        when(mockInternalMap.containsKey(null)).thenReturn(false);
        // WHEN
        boolean result = trackingMap.containsKey(null);
        // THEN
        assertFalse(result, "containsKey should return false for null when underlying map returns false");
        verify(mockInternalMap, times(1)).containsKey(null);
        Set<String> usedKeys = trackingMap.keysUsed();
        assertEquals(1, usedKeys.size(), "Null key should still be recorded");
        assertTrue(usedKeys.contains(null), "The used keys set should contain null");
    }

    /**
     * Retrieves the private {@code readKeys} set from a TrackingMap instance.
     */
    @SuppressWarnings("unchecked")
    private static <K> Set<K> getReadKeys(TrackingMap<K, ?> map) {
        try {
            Field f = TrackingMap.class.getDeclaredField("readKeys");
            f.setAccessible(true);
            return (Set<K>) f.get(map);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @ParameterizedTest(name = "[{index}] key={0}")
    @MethodSource("presentKeyProvider")
    void containsKey_keyPresent_recordsKey(String key) {
        // GIVEN
        when(mockInternalMap.containsKey(key)).thenReturn(true);
        // WHEN
        boolean result = trackingMap.containsKey(key);
        // THEN
        assertTrue(result, "containsKey should return true when the key exists");
        verify(mockInternalMap, times(1)).containsKey(key);
        Set<String> used = trackingMap.keysUsed();
        assertEquals(1, used.size(), "Exactly one key should be recorded");
        assertTrue(used.contains(key), "Recorded keys must contain the queried key");
    }

    @ParameterizedTest(name = "[{index}] key={0}")
    @MethodSource("absentKeyProvider")
    void containsKey_keyAbsent_recordsKey(String key) {
        // GIVEN
        when(mockInternalMap.containsKey(key)).thenReturn(false);
        // WHEN
        boolean result = trackingMap.containsKey(key);
        // THEN
        assertFalse(result, "containsKey should return false when the key does not exist");
        verify(mockInternalMap, times(1)).containsKey(key);
        Set<String> used = trackingMap.keysUsed();
        assertEquals(1, used.size(), "Key must be recorded even when absent");
        assertTrue(used.contains(key), "Recorded keys must contain the queried key");
    }

    @Test
    void containsKey_nullKey_present() {
        // internal map that accepts null keys and contains one
        Map<String, Integer> realMap = new HashMap<>();
        realMap.put(null, 42);
        TrackingMap<String, Integer> tm = new TrackingMap<>(realMap);
        boolean result = tm.containsKey(null);
        assertTrue(result, "containsKey(null) should return true when the wrapped map contains null");
        Set<String> used = tm.keysUsed();
        assertEquals(1, used.size(), "Null key must be recorded");
        assertTrue(used.contains(null), "Recorded set must contain null");
    }

    @Test
    void containsKey_nullKey_absent() {
        // internal map that does NOT contain null
        Map<String, Integer> realMap = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(realMap);
        boolean result = tm.containsKey(null);
        assertFalse(result, "containsKey(null) should return false when the wrapped map lacks null");
        Set<String> used = tm.keysUsed();
        assertEquals(1, used.size(), "Null key must be recorded even when absent");
        assertTrue(used.contains(null), "Recorded set must contain null");
    }

    @Test
    void containsKey_wrongTypeKey_throwsClassCastException() {
        // TrackingMap is declared with K = String
        // stub to avoid NPE
        when(mockInternalMap.containsKey(any())).thenReturn(false);
        // Passing an Integer should cause the cast ((K)key) to fail
        assertThrows(ClassCastException.class, () -> trackingMap.containsKey(123), "Passing a non‑String key to a TrackingMap<String,?> must throw ClassCastException");
    }

    @Test
    void containsKey_equalButDifferentInstance_recordsNewInstance() {
        String keyInMap = "alpha";
        when(mockInternalMap.containsKey(keyInMap)).thenReturn(true);
        String differentInstance = new String("alpha");
        boolean result = trackingMap.containsKey(differentInstance);
        assertTrue(result, "containsKey should return true for equal string content");
        Set<String> used = trackingMap.keysUsed();
        assertEquals(1, used.size(), "Only one entry should be stored in the set");
        assertTrue(used.contains(differentInstance), "Set must contain the queried instance");
    }

    @Test
    void containsKey_emptyMap_returnsFalseAndRecordsKey() {
        Map<String, Integer> empty = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(empty);
        boolean result = tm.containsKey("anyKey");
        assertFalse(result, "Empty map should always return false");
        Set<String> used = tm.keysUsed();
        assertEquals(1, used.size(), "Queried key must be recorded");
        assertTrue(used.contains("anyKey"));
    }

    @Test
    void containsKey_multipleCalls_accumulateReadKeys() {
        // first call – absent
        when(mockInternalMap.containsKey("first")).thenReturn(false);
        // second call – present
        when(mockInternalMap.containsKey("second")).thenReturn(true);
        boolean first = trackingMap.containsKey("first");
        boolean second = trackingMap.containsKey("second");
        assertFalse(first);
        assertTrue(second);
        Set<String> used = trackingMap.keysUsed();
        assertEquals(2, used.size(), "Both keys must be present after two calls");
        assertTrue(used.containsAll(Set.of("first", "second")));
    }

    @Test
    void containsKey_subclassKeyType_recordsKey() {
        // K = Number, internal map contains an Integer key
        Map<Number, Integer> map = new HashMap<>();
        map.put(123, 999);
        TrackingMap<Number, Integer> tm = new TrackingMap<>(map);
        // Integer is a subclass of Number
        boolean result = tm.containsKey(123);
        assertTrue(result, "containsKey should succeed for subclass key");
        Set<Number> used = tm.keysUsed();
        assertEquals(1, used.size());
        assertTrue(used.contains(123));
    }

    @Test
    void containsKey_duplicateKeyDoesNotCreateDuplicateInReadKeys() {
        when(mockInternalMap.containsKey("gamma")).thenReturn(true);
        // first call
        assertTrue(trackingMap.containsKey("gamma"));
        // second call with same key
        assertTrue(trackingMap.containsKey("gamma"));
        Set<String> used = trackingMap.keysUsed();
        assertEquals(1, used.size(), "Set must not contain duplicate entries");
        assertTrue(used.contains("gamma"));
    }

    @Test
    void containsKey_hashtableNullKey_throwsNullPointerException() {
        Hashtable<String, Integer> ht = new Hashtable<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(ht);
        assertThrows(NullPointerException.class, () -> tm.containsKey(null), "Hashtable.containsKey(null) should throw NPE before key is recorded");
    }

    @Test
    void containsKey_treeMapWrongKeyType_throwsClassCastException() {
        TreeMap<String, Integer> tree = new TreeMap<>();
        tree.put("a", 1);
        TrackingMap<String, Integer> tm = new TrackingMap<>(tree);
        // TreeMap will attempt to cast the key to String and fail
        assertThrows(ClassCastException.class, () -> tm.containsKey(123), "TreeMap.containsKey with wrong key type must throw ClassCastException");
    }

    @Test
    void containsKey_internalMapNull_throwsNullPointerException() throws Exception {
        // Construct a normal instance then null out the internalMap via reflection
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        setPrivateField(tm, "internalMap", null);
        assertThrows(NullPointerException.class, () -> tm.containsKey("anyKey"), "Calling containsKey when internalMap is null must throw NPE");
    }

    @Test
    void containsKey_readKeysNull_throwsNullPointerException() throws Exception {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        // Null out the readKeys set
        setPrivateField(tm, "readKeys", null);
        // The underlying map will return false, but the subsequent add will NPE
        assertThrows(NullPointerException.class, () -> tm.containsKey("anyKey"), "If readKeys is null, add() should throw NPE after delegation");
    }

    @Test
    void containsKey_readKeysUnmodifiable_throwsUnsupportedOperationException() throws Exception {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        // Replace readKeys with an unmodifiable view
        Set<String> unmod = Collections.unmodifiableSet(new HashSet<>());
        setPrivateField(tm, "readKeys", unmod);
        // underlying map returns false; the add will throw UOE
        assertThrows(UnsupportedOperationException.class, () -> tm.containsKey("anyKey"), "Adding to an unmodifiable readKeys set must throw UnsupportedOperationException");
    }
}
