package com.cedarsoftware.util;

import java.util.NavigableMap;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Comparator;
import java.util.TreeMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_remove_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        // start each test un‑sealed
        sealed = false;
        sealedSupplier = () -> sealed;
        // use the same concrete map implementation the library provides
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        // also add a null key/value pair to verify null handling
        backingMap.put(null, null);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // help GC – not strictly required
        backingMap = null;
        sealableMap = null;
        sealedSupplier = null;
    }

    private static Stream<Arguments> provideUnsealedRemoveCases() {
        return Stream.of(// existing key
        Arguments.of("apple", "red"), // non‑existent key
        Arguments.of("banana", null), // null key not allowed by TreeMap → NullPointerException
        Arguments.of(null, NullPointerException.class));
    }

    @Test
    void removeWhenUnsealedRemovesEntryAndReturnsValue() {
        assertFalse(sealedSupplier.get(), "Map should start unsealed");
        assertEquals(4, sealableMap.size());
        Integer removed = sealableMap.remove("two");
        assertEquals(Integer.valueOf(2), removed, "remove should return the previous value");
        assertEquals(3, sealableMap.size(), "size should decrease after removal");
        assertFalse(sealableMap.containsKey("two"), "Key should no longer be present");
    }

    @Test
    void removeWhenSealedThrowsUnsupportedOperationException() {
        sealed = true;
        assertTrue(sealedSupplier.get(), "Map should be sealed");
        assertThrows(UnsupportedOperationException.class, () -> sealableMap.remove("one"), "remove must fail when the map is sealed");
    }

    @Test
    void removeNonExistingKeyReturnsNullAndLeavesMapUnchanged() {
        assertFalse(sealedSupplier.get(), "Map should be unsealed");
        int originalSize = sealableMap.size();
        Integer result = sealableMap.remove("non‑existent");
        assertNull(result, "Removing a missing key should return null");
        assertEquals(originalSize, sealableMap.size(), "Size must stay the same after removing a missing key");
    }

    @Test
    void removeNullKeyWhenAllowed() {
        // The backing map was populated with a null key/value pair in setUp
        assertTrue(sealableMap.containsKey(null), "Map should contain a null key before removal");
        assertEquals(4, sealableMap.size());
        Integer removed = sealableMap.remove(null);
        assertNull(removed, "Removing the null key should return its associated null value");
        assertEquals(3, sealableMap.size(), "Size should decrease after removing the null key");
        assertFalse(sealableMap.containsKey(null), "Null key should no longer be present");
    }

    @ParameterizedTest(name = "{index}: remove({0}) → {1}")
    @MethodSource("provideUnsealedRemoveCases")
    void removeWhenUnsealedVariousScenarios(Object key, Object expected) {
        // Use a plain TreeMap for this group because we need to test NPE on null keys
        TreeMap<String, String> map = new TreeMap<>();
        map.put("apple", "red");
        map.put("cherry", null);
        SealableNavigableMap<String, String> mapUnderTest = new SealableNavigableMap<>(map, sealedSupplier);
        if (expected instanceof Class) {
            // Expected an exception
            assertThrows((Class<? extends Throwable>) expected, () -> mapUnderTest.remove(key), "Expected exception when removing key: " + key);
        } else {
            // Expected a normal return value
            Object result = mapUnderTest.remove(key);
            assertEquals(expected, result, "Unexpected return value for key: " + key);
        }
    }

    @Test
    void removeWhenSealedThrowsIllegalStateException() {
        sealed = true;
        assertTrue(sealedSupplier.get(), "Map should be sealed");
        // The implementation throws IllegalStateException (as per API contract)
        assertThrows(IllegalStateException.class, () -> sealableMap.remove("apple"), "remove must throw IllegalStateException when the map is sealed");
    }

    @Test
    void removeWithIncompatibleKeyTypeThrowsClassCastException() {
        // Underlying map is a TreeMap<String,Integer> which expects String keys
        TreeMap<String, Integer> map = new TreeMap<>();
        map.put("one", 1);
        SealableNavigableMap<String, Integer> mapUnderTest = new SealableNavigableMap<>(map, sealedSupplier);
        assertThrows(ClassCastException.class, () -> mapUnderTest.remove(123), "Removing with an Integer key should cause ClassCastException");
    }

    @Test
    void removeKeyWithNullValueReturnsNullAndRemovesEntry() {
        TreeMap<String, String> map = new TreeMap<>();
        map.put("cherry", null);
        SealableNavigableMap<String, String> mapUnderTest = new SealableNavigableMap<>(map, sealedSupplier);
        String removed = mapUnderTest.remove("cherry");
        assertNull(removed, "Removing a key with null value should return null");
        assertFalse(mapUnderTest.containsKey("cherry"), "Key should be removed from the map");
    }

    @Test
    void removeFromEmptyMapReturnsNull() {
        TreeMap<String, String> emptyMap = new TreeMap<>();
        SealableNavigableMap<String, String> mapUnderTest = new SealableNavigableMap<>(emptyMap, sealedSupplier);
        String result = mapUnderTest.remove("nonexistent");
        assertNull(result, "Removing any key from an empty map should return null");
    }

    @Test
    void removeAfterClearReturnsNull() {
        // Populate map, then clear it
        TreeMap<String, String> map = new TreeMap<>();
        map.put("apple", "red");
        SealableNavigableMap<String, String> mapUnderTest = new SealableNavigableMap<>(map, sealedSupplier);
        mapUnderTest.clear();
        String result = mapUnderTest.remove("apple");
        assertNull(result, "After clear, removing any key should return null");
    }

    @Test
    void removeWithCustomComparatorOrdersCharSequence() {
        Comparator<CharSequence> comparator = Comparator.comparing(CharSequence::toString);
        TreeMap<CharSequence, String> map = new TreeMap<>(comparator);
        map.put("beta", "valueBeta");
        SealableNavigableMap<CharSequence, String> mapUnderTest = new SealableNavigableMap<>(map, sealedSupplier);
        String removed = mapUnderTest.remove("beta");
        assertEquals("valueBeta", removed, "Custom comparator should allow removal using a String key");
        assertFalse(mapUnderTest.containsKey("beta"), "Key should be removed");
    }

    @Test
    void removeWhenUnderlyingMapUnmodifiableThrowsUnsupportedOperationException() {
        TreeMap<String, String> mutable = new TreeMap<>();
        mutable.put("anyKey", "anyValue");
        NavigableMap<String, String> unmodifiable = Collections.unmodifiableNavigableMap(mutable);
        SealableNavigableMap<String, String> mapUnderTest = new SealableNavigableMap<>(unmodifiable, sealedSupplier);
        assertThrows(UnsupportedOperationException.class, () -> mapUnderTest.remove("anyKey"), "Removing from an unmodifiable underlying map should throw UnsupportedOperationException");
    }

    @Test
    void removeWhenUnderlyingMapThrowsIllegalArgumentException() {
        @SuppressWarnings("unchecked")
        NavigableMap<String, String> mockMap = mock(NavigableMap.class);
        when(mockMap.remove("illegalKey")).thenThrow(new IllegalArgumentException("illegal key"));
        // For any other key, return null
        when(mockMap.remove(anyString())).thenReturn(null);
        SealableNavigableMap<String, String> mapUnderTest = new SealableNavigableMap<>(mockMap, sealedSupplier);
        assertThrows(IllegalArgumentException.class, () -> mapUnderTest.remove("illegalKey"), "Underlying map should propagate IllegalArgumentException");
    }
}
