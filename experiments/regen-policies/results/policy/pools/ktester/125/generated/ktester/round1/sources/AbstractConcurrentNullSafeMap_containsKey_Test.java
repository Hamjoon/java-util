package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_containsKey_Test {

    /**
     * Mocked backing map that the abstract class delegates to.
     */
    @Mock
    private ConcurrentMap<Object, Object> internalMap;

    /**
     * Concrete implementation used only for testing the abstract class.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }
    }

    /**
     * Subclass that deliberately passes {@code null} as the backing map to trigger NPE.
     */
    private static class NullBackingMap extends AbstractConcurrentNullSafeMap<String, String> {

        NullBackingMap() {
            super(null);
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify no unexpected interactions with the mock.
        verifyNoMoreInteractions(internalMap);
    }

    @Test
    void containsKey_delegatesToInternalMap_andReturnsResult() {
        // Arrange
        when(internalMap.containsKey("existingKey")).thenReturn(true);
        when(internalMap.containsKey("missingKey")).thenReturn(false);
        TestMap map = new TestMap(internalMap);
        // Act & Assert
        assertTrue(map.containsKey("existingKey"), "should return true when internal map reports true");
        assertFalse(map.containsKey("missingKey"), "should return false when internal map reports false");
        // Verify delegation
        verify(internalMap).containsKey("existingKey");
        verify(internalMap).containsKey("missingKey");
    }

    @Test
    void containsKey_handlesNullKey_usingMasking() {
        // Arrange
        // The abstract class masks null keys with a sentinel object.
        // We don't know the sentinel class, but we can capture the argument passed to the mock.
        when(internalMap.containsKey(any())).thenReturn(true);
        TestMap map = new TestMap(internalMap);
        // Act
        boolean result = map.containsKey(null);
        // Assert
        assertTrue(result, "containsKey(null) should return the value supplied by the internal map");
        // Capture the argument used when delegating the null key.
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(internalMap).containsKey(captor.capture());
        Object passedKey = captor.getValue();
        assertNotNull(passedKey, "The masked key for a null argument must not be null (sentinel object)");
        // We cannot assert the exact sentinel type without accessing package‑private classes,
        // but we can ensure it is not the original null value.
        assertNotEquals(null, passedKey, "The argument sent to internalMap must be different from the original null");
    }

    @Test
    void containsKey_keyPresent_returnsTrue() {
        // Arrange
        when(internalMap.containsKey("alpha")).thenReturn(true);
        TestMap map = new TestMap(internalMap);
        // Act
        boolean result = map.containsKey("alpha");
        // Assert
        assertTrue(result, "containsKey('alpha') should return true when the internal map reports true");
        verify(internalMap).containsKey("alpha");
    }

    @Test
    void containsKey_keyAbsent_returnsFalse() {
        // Arrange
        when(internalMap.containsKey("beta")).thenReturn(false);
        TestMap map = new TestMap(internalMap);
        // Act
        boolean result = map.containsKey("beta");
        // Assert
        assertFalse(result, "containsKey('beta') should return false when the internal map reports false");
        verify(internalMap).containsKey("beta");
    }

    @Test
    void containsKey_keyPresentWithNullValue_returnsTrue() {
        // Arrange
        // The value associated with the key is irrelevant for containsKey.
        when(internalMap.containsKey("gamma")).thenReturn(true);
        TestMap map = new TestMap(internalMap);
        // Act
        boolean result = map.containsKey("gamma");
        // Assert
        assertTrue(result, "containsKey('gamma') should be true even if the stored value is null");
        verify(internalMap).containsKey("gamma");
    }

    @Test
    void containsKey_nullKeyAbsent_returnsFalse() {
        // Arrange
        when(internalMap.containsKey(any())).thenReturn(false);
        TestMap map = new TestMap(internalMap);
        // Act
        boolean result = map.containsKey(null);
        // Assert
        assertFalse(result, "containsKey(null) should return false when the internal map reports false");
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(internalMap).containsKey(captor.capture());
        Object passedKey = captor.getValue();
        assertNotNull(passedKey, "The masked key for a null argument must not be null (sentinel object)");
        assertNotEquals(null, passedKey, "The argument sent to internalMap must be different from the original null");
    }

    @Test
    void containsKey_nullKeyPresent_returnsTrue() {
        // Arrange
        when(internalMap.containsKey(any())).thenReturn(true);
        TestMap map = new TestMap(internalMap);
        // Act
        boolean result = map.containsKey(null);
        // Assert
        assertTrue(result, "containsKey(null) should return true when the internal map reports true");
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(internalMap).containsKey(captor.capture());
        Object passedKey = captor.getValue();
        assertNotNull(passedKey, "The masked key for a null argument must not be null (sentinel object)");
        assertNotEquals(null, passedKey, "The argument sent to internalMap must be different from the original null");
    }

    @Test
    void containsKey_anyKeyOnEmptyMap_returnsFalse() {
        // Arrange
        when(internalMap.containsKey(any())).thenReturn(false);
        TestMap map = new TestMap(internalMap);
        // Act & Assert for a regular key
        assertFalse(map.containsKey("any"), "When the map is empty, containsKey('any') should return false");
        verify(internalMap).containsKey("any");
        // Reset mock interactions for the null‑key part of the same test
        reset(internalMap);
        when(internalMap.containsKey(any())).thenReturn(false);
        map = new TestMap(internalMap);
        // Act & Assert for a null key
        assertFalse(map.containsKey(null), "When the map is empty, containsKey(null) should return false");
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(internalMap).containsKey(captor.capture());
        assertNotNull(captor.getValue(), "Even for an empty map the sentinel for null must be passed to internalMap");
    }

    @Test
    void containsKey_wrongTypeKey_throwsClassCastException() {
        // Arrange
        TestMap map = new TestMap(internalMap);
        // Act & Assert
        assertThrows(ClassCastException.class, () -> map.containsKey(123), "Passing an Integer key to a map typed for String keys should throw ClassCastException");
        // No interaction with internalMap should have occurred because the cast fails first.
        verifyNoInteractions(internalMap);
    }

    @Test
    void containsKey_internalMapIsNull_throwsNullPointerException() {
        // Arrange
        NullBackingMap map = new NullBackingMap();
        // Act & Assert
        assertThrows(NullPointerException.class, () -> map.containsKey("anyKey"), "If the backing internalMap is null, containsKey should throw NullPointerException");
        // No mock to verify because there is no internalMap.
    }
}
