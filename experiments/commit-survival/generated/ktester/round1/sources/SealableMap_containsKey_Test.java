package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class SealableMap_containsKey_Test {

    private SealableMap<String, Integer> sealableMap;

    @Mock
    private Map<String, Integer> // mocked delegate map
    backingMap;

    private volatile boolean sealedState;

    private Supplier<Boolean> sealedSupplier;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the mutable sealed‑state flag and its supplier
        sealedState = false;
        sealedSupplier = () -> sealedState;
        // MockitoAnnotations.openMocks(this) is handled by MockitoExtension,
        // but we keep the explicit reset to guarantee a clean mock per test.
        reset(backingMap);
        // Create the SealableMap that delegates to the mocked map
        sealableMap = new SealableMap<>(backingMap, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // No external resources to clean up; resetting the mock is enough
        reset(backingMap);
    }

    @Test
    void containsKeyReturnsTrueWhenKeyIsPresent() {
        // GIVEN
        when(backingMap.containsKey("present")).thenReturn(true);
        // WHEN
        boolean result = sealableMap.containsKey("present");
        // THEN
        assertTrue(result, "containsKey should return true for a key that the backing map reports as present");
        verify(backingMap, times(1)).containsKey("present");
    }

    @Test
    void containsKeyReturnsFalseWhenKeyIsAbsent() {
        // GIVEN
        when(backingMap.containsKey("missing")).thenReturn(false);
        // WHEN
        boolean result = sealableMap.containsKey("missing");
        // THEN
        assertFalse(result, "containsKey should return false for a key that the backing map reports as absent");
        verify(backingMap, times(1)).containsKey("missing");
    }

    @Test
    void containsKeyHandlesNullKey() {
        // GIVEN
        when(backingMap.containsKey(null)).thenReturn(true);
        // WHEN
        boolean result = sealableMap.containsKey(null);
        // THEN
        assertTrue(result, "containsKey should correctly handle a null key");
        verify(backingMap, times(1)).containsKey(null);
    }

    @Test
    void containsKeyWorksWhenMapIsSealed() {
        // GIVEN
        // simulate sealed (read‑only) state
        sealedState = true;
        when(backingMap.containsKey("any")).thenReturn(true);
        // WHEN
        boolean result = sealableMap.containsKey("any");
        // THEN
        assertTrue(result, "containsKey should still work when the map is sealed because it is a read operation");
        verify(backingMap, times(1)).containsKey("any");
    }

    @Test
    void containsKeyHandlesNullKeyWhenUnderlyingMapReturnsTrue() {
        // GIVEN
        when(backingMap.containsKey(null)).thenReturn(true);
        // WHEN
        boolean result = sealableMap.containsKey(null);
        // THEN
        assertTrue(result, "containsKey should correctly propagate true for a null key");
        verify(backingMap, times(1)).containsKey(null);
    }

    @Test
    void containsKeyHandlesNullKeyWhenUnderlyingMapReturnsFalse() {
        // GIVEN
        when(backingMap.containsKey(null)).thenReturn(false);
        // WHEN
        boolean result = sealableMap.containsKey(null);
        // THEN
        assertFalse(result, "containsKey should correctly propagate false for a null key");
        verify(backingMap, times(1)).containsKey(null);
    }

    @Test
    void containsKeyReturnsFalseWhenMapIsEmpty() {
        // GIVEN
        when(backingMap.isEmpty()).thenReturn(true);
        when(backingMap.containsKey("any")).thenReturn(false);
        // WHEN
        boolean result = sealableMap.containsKey("any");
        // THEN
        assertFalse(result, "containsKey should return false for any key when the underlying map is empty");
        verify(backingMap, times(1)).containsKey("any");
    }

    @Test
    void containsKeyConsidersEqualStringInstances() {
        // GIVEN
        // map contains literal "apple"
        when(backingMap.containsKey("apple")).thenReturn(true);
        // WHEN
        String differentInstance = new String("apple");
        boolean result = sealableMap.containsKey(differentInstance);
        // THEN
        assertTrue(result, "containsKey should return true for a different String instance with equal content");
        verify(backingMap, times(1)).containsKey(differentInstance);
    }

    @Test
    void containsKeyReturnsFalseForIncompatibleKeyType() {
        // GIVEN
        // The mock is typed to String keys; any Integer key will simply return false.
        when(backingMap.containsKey(any())).thenReturn(false);
        // WHEN
        // Integer key
        boolean result = sealableMap.containsKey(1);
        // THEN
        assertFalse(result, "containsKey should return false when an incompatible key type is supplied");
        verify(backingMap, times(1)).containsKey(1);
    }

    @Test
    void containsKeyThrowsNullPointerExceptionWhenBackingMapIsNull() {
        // GIVEN
        SealableMap<String, Integer> mapWithNullBacking = new SealableMap<>(null, () -> false);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> mapWithNullBacking.containsKey("anyKey"), "containsKey should throw NullPointerException when the backing map is null");
    }

    @Test
    void containsKeyPropagatesNullPointerExceptionFromUnderlyingMap() {
        // GIVEN
        // does not allow null keys
        Hashtable<String, Integer> hashtable = new Hashtable<>();
        SealableMap<String, Integer> map = new SealableMap<>(hashtable, () -> false);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> map.containsKey(null), "containsKey should propagate NullPointerException thrown by the underlying map for null keys");
    }

    @Test
    void containsKeyPropagatesClassCastExceptionFromTreeMap() {
        // GIVEN
        TreeMap<String, Integer> treeMap = new TreeMap<>();
        treeMap.put("alpha", 1);
        SealableMap<String, Integer> map = new SealableMap<>(treeMap, () -> false);
        // WHEN / THEN
        assertThrows(ClassCastException.class, // Integer key not comparable to String
        () -> map.containsKey(1), "containsKey should propagate ClassCastException from a TreeMap when key type is incompatible");
    }

    @Test
    void containsKeyPropagatesCustomRuntimeException() {
        // GIVEN a Map implementation that always throws IllegalStateException from containsKey
        Map<String, Integer> explodingMap = new Map<>() {

            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
                return true;
            }

            @Override
            public boolean containsKey(Object key) {
                throw new IllegalStateException("boom");
            }

            @Override
            public boolean containsValue(Object value) {
                return false;
            }

            @Override
            public Integer get(Object key) {
                return null;
            }

            @Override
            public Integer put(String key, Integer value) {
                return null;
            }

            @Override
            public Integer remove(Object key) {
                return null;
            }

            @Override
            public void putAll(Map<? extends String, ? extends Integer> m) {
            }

            @Override
            public void clear() {
            }

            @Override
            public Set<String> keySet() {
                return Set.of();
            }

            @Override
            public Collection<Integer> values() {
                return List.of();
            }

            @Override
            public Set<Entry<String, Integer>> entrySet() {
                return Set.of();
            }

            @Override
            public boolean equals(Object o) {
                return false;
            }

            @Override
            public int hashCode() {
                return 0;
            }
        };
        SealableMap<String, Integer> map = new SealableMap<>(explodingMap, () -> false);
        // WHEN / THEN
        assertThrows(IllegalStateException.class, () -> map.containsKey("trigger"), "containsKey should let IllegalStateException from the delegate bubble up");
    }
}
