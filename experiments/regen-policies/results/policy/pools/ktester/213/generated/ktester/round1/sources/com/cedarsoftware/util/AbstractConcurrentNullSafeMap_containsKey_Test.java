package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.concurrent.ConcurrentHashMap;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_containsKey_Test {

    /**
     * Mocked backing map used by the concrete test implementation.
     */
    @Mock
    private ConcurrentMap<Object, Object> mockInternalMap;

    /**
     * Instance of a concrete subclass of {@link AbstractConcurrentNullSafeMap} under test.
     */
    private TestMap<String, String> mapUnderTest;

    /**
     * Simple concrete subclass that only forwards the internal map to the abstract super‑class.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }
    }

    /**
     * Subclass that deliberately passes a {@code null} internal map to trigger NPE.
     */
    private static class NullInternalMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        NullInternalMap() {
            super(null);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito creates the mock for us (annotated with @Mock).
        // Initialise the concrete map with the mocked internal map.
        mapUnderTest = new TestMap<>(mockInternalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep each test isolated.
        reset(mockInternalMap);
    }

    /**
     * Helper to create a map backed by a real ConcurrentHashMap.
     */
    private TestMap<String, String> createRealMap() {
        return new TestMap<>(new ConcurrentHashMap<>());
    }

    @Test
    void containsKey_NullKey_DelegatesToInternalMapWithMaskedKey_ReturnsTrue() {
        // Arrange
        when(mockInternalMap.containsKey(any())).thenReturn(true);
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        // Act
        boolean result = mapUnderTest.containsKey(null);
        // Assert
        assertTrue(result, "containsKey should return true when internal map reports true");
        verify(mockInternalMap, times(1)).containsKey(captor.capture());
        Object passedKey = captor.getValue();
        assertNotNull(passedKey, "Null key must be masked to a non‑null sentinel");
        // The sentinel class is internal; we only assert it's not the original null.
        // No further type checks are needed for this unit test.
    }

    @Test
    void containsKey_NullKey_DelegatesToInternalMapWithMaskedKey_ReturnsFalse() {
        // Arrange
        when(mockInternalMap.containsKey(any())).thenReturn(false);
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        // Act
        boolean result = mapUnderTest.containsKey(null);
        // Assert
        assertFalse(result, "containsKey should return false when internal map reports false");
        verify(mockInternalMap, times(1)).containsKey(captor.capture());
        Object passedKey = captor.getValue();
        assertNotNull(passedKey, "Null key must be masked to a non‑null sentinel");
    }

    @Test
    void containsKey_NonNullKey_DelegatesToInternalMapWithOriginalKey_ReturnsTrue() {
        // Arrange
        String key = "testKey";
        when(mockInternalMap.containsKey(key)).thenReturn(true);
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        // Act
        boolean result = mapUnderTest.containsKey(key);
        // Assert
        assertTrue(result, "containsKey should return true when internal map reports true");
        verify(mockInternalMap, times(1)).containsKey(captor.capture());
        Object passedKey = captor.getValue();
        assertEquals(key, passedKey, "Non‑null key must be passed unchanged to internal map");
    }

    @Test
    void containsKey_NonNullKey_DelegatesToInternalMapWithOriginalKey_ReturnsFalse() {
        // Arrange
        String key = "anotherKey";
        when(mockInternalMap.containsKey(key)).thenReturn(false);
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        // Act
        boolean result = mapUnderTest.containsKey(key);
        // Assert
        assertFalse(result, "containsKey should return false when internal map reports false");
        verify(mockInternalMap, times(1)).containsKey(captor.capture());
        Object passedKey = captor.getValue();
        assertEquals(key, passedKey, "Non‑null key must be passed unchanged to internal map");
    }

    @Test
    void containsKey_KeyPresent_ReturnsTrue() {
        TestMap<String, String> map = createRealMap();
        map.put("alpha", "value");
        assertTrue(map.containsKey("alpha"), "Key \"alpha\" is present; containsKey should return true");
    }

    @Test
    void containsKey_KeyAbsent_ReturnsFalse() {
        TestMap<String, String> map = createRealMap();
        map.put("someOther", "value");
        assertFalse(map.containsKey("beta"), "Key \"beta\" is not present; containsKey should return false");
    }

    @Test
    void containsKey_NullKeyPresent_ReturnsTrue() {
        TestMap<String, String> map = createRealMap();
        map.put(null, "nullKeyValue");
        assertTrue(map.containsKey(null), "Null key has been put; containsKey(null) should return true");
    }

    @Test
    void containsKey_NullKeyAbsent_ReturnsFalse() {
        TestMap<String, String> map = createRealMap();
        map.put("x", "y");
        assertFalse(map.containsKey(null), "No entry for null key; containsKey(null) should return false");
    }

    @Test
    void containsKey_KeyRemoved_ReturnsFalse() {
        TestMap<String, String> map = createRealMap();
        map.put("delta", "v");
        map.remove("delta");
        assertFalse(map.containsKey("delta"), "Key \"delta\" was removed; containsKey should return false");
    }

    @Test
    void containsKey_AfterClear_ReturnsFalse() {
        TestMap<String, String> map = createRealMap();
        map.put("epsilon", "v");
        map.clear();
        assertFalse(map.containsKey("epsilon"), "Map cleared; containsKey should return false for any key");
    }

    @Test
    void containsKey_PutIfAbsent_ExistingKey_StaysTrue() {
        TestMap<String, String> map = createRealMap();
        map.put("zeta", "first");
        map.putIfAbsent("zeta", "second");
        assertTrue(map.containsKey("zeta"), "Key \"zeta\" existed before putIfAbsent; containsKey should remain true");
    }

    @Test
    void containsKey_PutIfAbsent_NewKey_ReturnsTrue() {
        TestMap<String, String> map = createRealMap();
        map.putIfAbsent("eta", "new");
        assertTrue(map.containsKey("eta"), "putIfAbsent added \"eta\"; containsKey should return true");
    }

    @Test
    void containsKey_KeyWithNullValue_ReturnsTrue() {
        TestMap<String, String> map = createRealMap();
        map.put("theta", null);
        assertTrue(map.containsKey("theta"), "Key \"theta\" present with null value; containsKey should return true");
    }

    @Test
    void containsKey_EmptyMap_ReturnsFalse() {
        TestMap<String, String> map = createRealMap();
        assertFalse(map.containsKey("iota"), "Fresh empty map; containsKey should return false for any key");
    }

    @Test
    void containsKey_WrongKeyType_ThrowsClassCastException() {
        // The map is typed with String keys; passing an Integer should cause a ClassCastException.
        assertThrows(ClassCastException.class, () -> mapUnderTest.containsKey(123), "Passing an Integer key to a String‑typed map should throw ClassCastException");
    }

    @Test
    void containsKey_InternalMapIsNull_ThrowsNullPointerException() {
        NullInternalMap<String, String> map = new NullInternalMap<>();
        assertThrows(NullPointerException.class, () -> map.containsKey("anyKey"), "When internalMap is null, containsKey should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] key=''{0}'' expected={1}")
    @CsvSource({ "'alpha', true", "'beta', false", // we will treat the literal string "null" as a non‑null key here
    "'null', false" })
    void containsKey_Parameterized(String key, boolean expected) {
        TestMap<String, String> map = createRealMap();
        // Prepare map state according to the CSV row
        if (expected) {
            // For the rows where we expect true, ensure the key exists.
            map.put(key, "val");
        }
        // For the false case we leave the map empty (or without that key).
        boolean result = map.containsKey(key);
        assertEquals(expected, result, () -> "containsKey(\"" + key + "\") should return " + expected);
    }
}
