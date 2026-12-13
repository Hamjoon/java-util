package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_clear_Test {

    private TestConcurrentNullSafeMap<String, Integer> map;

    private ConcurrentMap<Object, Object> backingMap;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static final class TestConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestConcurrentNullSafeMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    /**
     * Subclass that deliberately leaves {@code internalMap} null.
     */
    private static final class NullInternalMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        NullInternalMap() {
            super(null);
        }
    }

    /**
     * Subclass that wraps the provided map with {@link Collections#unmodifiableMap(Object)}.
     * The cast is unchecked but safe for the purpose of the test – the resulting map will
     * throw {@link UnsupportedOperationException} on mutating operations such as {@code clear()}.
     */
    @SuppressWarnings("unchecked")
    private static final class UnmodifiableInternalMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        UnmodifiableInternalMap(ConcurrentMap<Object, Object> delegate) {
            super((ConcurrentMap<Object, Object>) Collections.unmodifiableMap(delegate));
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a real ConcurrentHashMap as the backing store so we can inspect its contents.
        backingMap = new ConcurrentHashMap<>();
        map = new TestConcurrentNullSafeMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a clean map.
        map.clear();
    }

    // Example of a provider for future parameterized tests.
    private static Stream<Arguments> dummyProvider() {
        return Stream.empty();
    }

    @Test
    void clearShouldDelegateToInternalMap() {
        // Arrange: put a few entries directly into the backing map.
        backingMap.put("a", 1);
        backingMap.put("b", 2);
        assertFalse(backingMap.isEmpty(), "Pre‑condition: backing map must contain entries");
        // Act: invoke the method under test.
        map.clear();
        // Assert: the internal map's clear method was called (i.e., it is now empty).
        assertTrue(backingMap.isEmpty(), "Backing map should be empty after clear()");
        // Also verify the public view of the map reports empty.
        assertTrue(map.isEmpty(), "Map should be empty after clear()");
        assertEquals(0, map.size(), "Size should be zero after clear()");
    }

    @Test
    void clearOnAlreadyEmptyMapDoesNotThrow() {
        // Arrange: ensure map is empty.
        assertTrue(map.isEmpty(), "Map should start empty");
        // Act & Assert: clear should be a no‑op and not throw any exception.
        assertDoesNotThrow(() -> map.clear(), "Calling clear on an empty map must not throw");
        assertTrue(map.isEmpty(), "Map should remain empty after clear()");
    }

    @Test
    void clearOnMapPopulatedWithNonNullEntries() {
        // Arrange: put mixed types via the public API.
        // Integer
        map.put("key1", 100);
        // Integer
        map.put("key2", 42);
        // Integer (using a numeric placeholder for the boolean case)
        map.put("key3", 1);
        assertEquals(3, map.size(), "Map should contain three entries before clear()");
        // Act
        map.clear();
        // Assert
        assertTrue(map.isEmpty(), "Map must be empty after clear()");
        assertEquals(0, map.size(), "Size must be zero after clear()");
        assertNull(map.get("key1"));
        assertNull(map.get("key2"));
        assertNull(map.get("key3"));
    }

    @Test
    void clearOnMapContainingMaskedNullKeyAndNullValue() {
        // Arrange: use the public API which internally masks nulls.
        // null key
        // use an Integer value to match the map's type
        map.put(null, 123);
        // null value
        map.put("nullValueKey", null);
        assertEquals(2, map.size(), "Map should contain two entries before clear()");
        // Act
        map.clear();
        // Assert
        assertTrue(map.isEmpty(), "Map must be empty after clear()");
        assertEquals(0, map.size(), "Size must be zero after clear()");
        assertNull(map.get(null));
        assertNull(map.get("nullValueKey"));
    }

    @Test
    void clearCalledMultipleTimesIsIdempotent() {
        // First clear on an empty map.
        map.clear();
        assertTrue(map.isEmpty(), "Map should stay empty after first clear()");
        // Add entries, clear again.
        map.put("x", 1);
        map.put("y", 2);
        assertEquals(2, map.size(), "Map should have two entries before second clear()");
        map.clear();
        assertTrue(map.isEmpty(), "Map should be empty after second clear()");
        assertEquals(0, map.size(), "Size should be zero after second clear()");
        // Third clear on already‑empty map.
        map.clear();
        assertTrue(map.isEmpty(), "Map should remain empty after third clear()");
    }

    @Test
    void clearDoesNotAffectExternalReferenceToInternalMap() throws Exception {
        // Arrange: obtain a direct reference to the protected internalMap via reflection.
        Field field = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> externalRef = (ConcurrentMap<Object, Object>) field.get(map);
        // Populate via public API.
        map.put("a", 10);
        map.put("b", 20);
        assertEquals(2, externalRef.size(), "External reference should see two entries before clear()");
        // Act
        map.clear();
        // Assert
        assertTrue(externalRef.isEmpty(), "External reference must be empty after clear()");
        assertEquals(0, externalRef.size(), "External reference size must be zero after clear()");
    }

    @Test
    void clearEmptiesDerivedCollections() {
        // Arrange
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);
        Set<String> keySet = map.keySet();
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        Collection<Integer> values = map.values();
        assertFalse(keySet.isEmpty(), "keySet should not be empty before clear()");
        assertFalse(entrySet.isEmpty(), "entrySet should not be empty before clear()");
        assertFalse(values.isEmpty(), "values collection should not be empty before clear()");
        // Act
        map.clear();
        // Assert
        assertTrue(keySet.isEmpty(), "keySet must be empty after clear()");
        assertTrue(entrySet.isEmpty(), "entrySet must be empty after clear()");
        assertTrue(values.isEmpty(), "values collection must be empty after clear()");
    }

    @Test
    void clearWithNullInternalMapThrowsNPE() {
        // Arrange
        NullInternalMap<String, Object> nullMap = new NullInternalMap<>();
        // Act & Assert
        assertThrows(NullPointerException.class, nullMap::clear, "clear() should throw NullPointerException when internalMap is null");
    }

    @Test
    void clearOnUnmodifiableInternalMapThrowsUnsupportedOperationException() {
        // Arrange: wrap a mutable map with Collections.unmodifiableMap
        ConcurrentMap<Object, Object> mutable = new ConcurrentHashMap<>();
        mutable.put("x", 1);
        UnmodifiableInternalMap<String, Object> unmodMap = new UnmodifiableInternalMap<>(mutable);
        // Act & Assert
        assertThrows(UnsupportedOperationException.class, unmodMap::clear, "clear() should propagate UnsupportedOperationException from unmodifiable internal map");
    }

    @Test
    void clearWhenInternalMapThrowsCustomRuntimeException() {
        // Arrange: mock a ConcurrentMap whose clear() throws IllegalStateException
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> throwingMap = mock(ConcurrentMap.class);
        doThrow(new IllegalStateException("boom")).when(throwingMap).clear();
        TestConcurrentNullSafeMap<String, Object> mapWithThrowing = new TestConcurrentNullSafeMap<>(throwingMap);
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, mapWithThrowing::clear, "clear() must not swallow IllegalStateException from internal map");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void clearWhenSecurityManagerDeniesOperationThrowsSecurityException() {
        // Arrange: mock a ConcurrentMap whose clear() throws SecurityException
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> secureMap = mock(ConcurrentMap.class);
        doThrow(new SecurityException("no permission")).when(secureMap).clear();
        TestConcurrentNullSafeMap<String, Object> mapWithSecure = new TestConcurrentNullSafeMap<>(secureMap);
        // Act & Assert
        SecurityException ex = assertThrows(SecurityException.class, mapWithSecure::clear, "clear() must propagate SecurityException from internal map");
        assertEquals("no permission", ex.getMessage());
    }
}
