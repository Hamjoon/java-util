package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
// added any matcher
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class TrackingMap_containsKey_Test {

    private TrackingMap<String, String> trackingMap;

    private Map<String, String> backingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Use a plain HashMap as the underlying map – it is sufficient for the contract of TrackingMap
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no cross‑test contamination
        trackingMap = null;
        backingMap = null;
    }

    @Test
    @DisplayName("containsKey returns true for an existing key and records the access")
    void testContainsKeyExistingKey() {
        // given
        trackingMap.put("alpha", "A");
        trackingMap.put("beta", "B");
        // when
        boolean result = trackingMap.containsKey("alpha");
        // then
        assertTrue(result, "containsKey should return true for a present key");
        Set<String> used = trackingMap.keysUsed();
        assertEquals(1, used.size(), "Exactly one key should be recorded as used");
        assertTrue(used.contains("alpha"), "The accessed key must be present in keysUsed");
        // map content must stay unchanged
        assertEquals(2, trackingMap.size(), "Map size should remain unchanged after containsKey");
    }

    @Test
    @DisplayName("containsKey returns false for a missing key but still records the access")
    void testContainsKeyMissingKey() {
        // given
        trackingMap.put("x", "X");
        trackingMap.put("y", "Y");
        // when
        boolean result = trackingMap.containsKey("z");
        // then
        assertFalse(result, "containsKey should return false for a non‑existent key");
        Set<String> used = trackingMap.keysUsed();
        assertEquals(1, used.size(), "Missing key should still be recorded");
        assertTrue(used.contains("z"), "The missing key must be present in keysUsed");
        // map content must stay unchanged
        assertEquals(2, trackingMap.size(), "Map size should remain unchanged after containsKey");
    }

    @Test
    @DisplayName("containsKey with null key works with HashMap backing and records null")
    void testContainsKeyNullKey() {
        // given
        trackingMap.put(null, "nullValue");
        trackingMap.put("present", "value");
        // when
        boolean result = trackingMap.containsKey(null);
        // then
        assertTrue(result, "containsKey should return true when null key is present");
        Set<String> used = trackingMap.keysUsed();
        assertEquals(1, used.size(), "Null key access should be recorded");
        assertTrue(used.contains(null), "keysUsed must contain the null key");
        // map size unchanged
        assertEquals(2, trackingMap.size(), "Map size should remain unchanged after null key access");
    }

    @Test
    @DisplayName("multiple containsKey calls record each distinct key")
    void testContainsKeyMultipleDistinctCalls() {
        // given
        trackingMap.put("one", "1");
        trackingMap.put("two", "2");
        trackingMap.put("three", "3");
        // when
        trackingMap.containsKey("one");
        trackingMap.containsKey("two");
        trackingMap.containsKey("missing");
        // then
        Set<String> used = trackingMap.keysUsed();
        assertEquals(3, used.size(), "All accessed keys (including missing) must be recorded");
        assertTrue(used.containsAll(Set.of("one", "two", "missing")));
        // map size unchanged
        assertEquals(3, trackingMap.size(), "Map size should stay the same after accesses");
    }

    @Test
    @DisplayName("containsKey does not affect previously recorded keys")
    void testContainsKeyDoesNotOverwritePreviousUsage() {
        // given
        trackingMap.put("a", "A");
        trackingMap.put("b", "B");
        // first access
        trackingMap.containsKey("a");
        // when
        // second access
        trackingMap.containsKey("b");
        // then
        Set<String> used = trackingMap.keysUsed();
        assertEquals(2, used.size(), "Both accessed keys should be present");
        assertTrue(used.containsAll(Set.of("a", "b")));
    }

    @Test
    @DisplayName("containsKey with wrong key type throws ClassCastException")
    void testContainsKeyWrongKeyType() {
        // given a TrackingMap<String, String>
        trackingMap.put("valid", "value");
        // when / then
        assertThrows(ClassCastException.class, () -> trackingMap.containsKey(123), "Passing an Integer to a TrackingMap<String, ?> should cause a ClassCastException");
    }

    @Test
    @DisplayName("duplicate containsKey calls record the key only once")
    void testContainsKeyDuplicateCalls() {
        // given
        trackingMap.put("apple", "red");
        // when
        boolean first = trackingMap.containsKey("apple");
        boolean second = trackingMap.containsKey("apple");
        // then
        assertTrue(first);
        assertTrue(second);
        Set<String> used = trackingMap.keysUsed();
        assertEquals(1, used.size(), "Key should appear only once in the readKeys set");
        assertTrue(used.contains("apple"));
    }

    @Test
    @DisplayName("containsKey returns true for a key mapped to null value")
    void testContainsKeyKeyWithNullValue() {
        // given
        trackingMap.put("pear", null);
        // when
        boolean result = trackingMap.containsKey("pear");
        // then
        assertTrue(result, "containsKey must return true even if the associated value is null");
        Set<String> used = trackingMap.keysUsed();
        assertEquals(1, used.size());
        assertTrue(used.contains("pear"));
    }

    @Test
    @DisplayName("containsKey on an empty map returns false and records the key")
    void testContainsKeyEmptyMap() {
        // map is empty by default
        // when
        boolean result = trackingMap.containsKey("anyKey");
        // then
        assertFalse(result);
        Set<String> used = trackingMap.keysUsed();
        assertEquals(1, used.size());
        assertTrue(used.contains("anyKey"));
    }

    @Test
    @DisplayName("containsKey throws NullPointerException when internalMap is null")
    void testContainsKeyInternalMapNull() {
        // Construct a TrackingMap with a null backing map – this is allowed by the constructor signature
        TrackingMap<String, String> mapWithNullInternal = new TrackingMap<>(null);
        // when / then
        assertThrows(NullPointerException.class, () -> mapWithNullInternal.containsKey("anyKey"), "Calling containsKey on a TrackingMap with a null internalMap should throw NPE");
    }

    @Test
    @DisplayName("containsKey throws NullPointerException when readKeys set is null")
    void testContainsKeyReadKeysNull() throws Exception {
        // given a normal map
        trackingMap.put("test", "value");
        // Use reflection to set the private readKeys field to null
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        readKeysField.set(trackingMap, null);
        // when / then
        assertThrows(NullPointerException.class, () -> trackingMap.containsKey("test"), "If readKeys is null, adding to it should cause NPE");
    }

    @Test
    @DisplayName("containsKey propagates ClassCastException thrown by internalMap")
    void testContainsKeyInternalMapThrowsClassCastException() {
        // Mock a Map that throws ClassCastException on containsKey
        @SuppressWarnings("unchecked")
        Map<String, String> mockMap = Mockito.mock(Map.class);
        Mockito.when(mockMap.containsKey(any())).thenThrow(ClassCastException.class);
        // The readKeys set can be a real HashSet – we only care about the exception path
        TrackingMap<String, String> map = new TrackingMap<>(mockMap);
        // when / then
        assertThrows(ClassCastException.class, () -> map.containsKey(42), "Exception from internalMap.containsKey should propagate");
    }

    @Test
    @DisplayName("containsKey propagates UnsupportedOperationException from unmodifiable map")
    void testContainsKeyInternalMapThrowsUnsupportedOperationException() {
        // Create an unmodifiable map – its containsKey works, but we force an exception by wrapping a mock
        Map<String, String> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        // Spy to make containsKey throw the exception
        Map<String, String> spy = Mockito.spy(unmodifiable);
        Mockito.doThrow(UnsupportedOperationException.class).when(spy).containsKey(any());
        TrackingMap<String, String> map = new TrackingMap<>(spy);
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> map.containsKey("any"), "UnsupportedOperationException from internalMap should propagate");
    }

    @Test
    @DisplayName("TreeMap does not allow null keys – containsKey(null) throws NullPointerException")
    void testContainsKeyTreeMapNullKeyNotAllowed() {
        // TreeMap forbids null keys
        Map<String, String> treeMap = new TreeMap<>();
        TrackingMap<String, String> map = new TrackingMap<>(treeMap);
        // when / then
        assertThrows(NullPointerException.class, () -> map.containsKey(null), "TreeMap.containsKey(null) should throw NPE which propagates");
    }

    @ParameterizedTest(name = "{index} => key={0}, present={1}")
    @CsvSource({ "'apple', true", "'banana', false" })
    @DisplayName("Parameterized present/absent key tests")
    void testContainsKeyParameterized(String key, boolean expectedPresent) {
        // Arrange
        // only "apple" is present
        trackingMap.put("apple", "red");
        // Act
        boolean result = trackingMap.containsKey(key);
        // Assert
        assertEquals(expectedPresent, result, "Unexpected containment result for key: " + key);
        Set<String> used = trackingMap.keysUsed();
        assertTrue(used.contains(key), "Key should be recorded in readKeys regardless of presence");
    }
}
