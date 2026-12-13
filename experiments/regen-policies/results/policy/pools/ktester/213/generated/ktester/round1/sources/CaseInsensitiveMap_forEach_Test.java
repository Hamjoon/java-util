package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.BiConsumer;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_forEach_Test {

    private CaseInsensitiveMap<Object, Object> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test
        map = new CaseInsensitiveMap<>();
        // String keys – different casings, the first insertion defines the original case
        map.put("One", "First");
        // should replace the value but keep original key "One"
        map.put("ONE", "Second");
        // Another distinct string key
        map.put("two", "2");
        // Non‑String key – should be passed through unchanged
        map.put(3, "three");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map reference; helps GC and isolates tests
        map = null;
    }

    @Test
    void forEachInvokesConsumerWithOriginalStringKeyAndValue() {
        @SuppressWarnings("unchecked")
        BiConsumer<Object, Object> consumer = mock(BiConsumer.class);
        // Act
        map.forEach(consumer);
        // Verify that the consumer was called for each entry with the *original* key
        // original key preserved, latest value
        verify(consumer).accept("One", "Second");
        verify(consumer).accept("two", "2");
        verify(consumer).accept(3, "three");
        // Ensure no extra interactions
        verifyNoMoreInteractions(consumer);
    }

    @Test
    void forEachThrowsNPEWhenConsumerIsNull() {
        assertThrows(NullPointerException.class, () -> map.forEach(null));
    }

    /**
     * Test that a BiConsumer which throws an unchecked exception during iteration
     * propagates that exception unchanged.
     */
    @Test
    void testForEach_ActionThrowsException() {
        @SuppressWarnings("unchecked")
        BiConsumer<Object, Object> consumer = mock(BiConsumer.class);
        // Configure the mock to throw an IllegalStateException on the first call
        doThrow(new IllegalStateException("action failure")).when(consumer).accept(any(), any());
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.forEach(consumer));
        assertEquals("action failure", ex.getMessage());
        // Verify that the consumer was indeed invoked (the exception stops further iteration)
        verify(consumer).accept(any(), any());
    }

    /**
     * Simulate a corrupted internal state where the backing map is {@code null}.
     * The implementation should throw a NullPointerException when attempting to
     * iterate over the null map.
     */
    @Test
    void testForEach_InternalMapNull() throws Exception {
        // Use reflection to set the private 'map' field to null
        Field mapField = CaseInsensitiveMap.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(map, null);
        BiConsumer<Object, Object> consumer = mock(BiConsumer.class);
        assertThrows(NullPointerException.class, () -> map.forEach(consumer));
        // No interaction should have happened because iteration never started
        verifyNoInteractions(consumer);
    }

    /**
     * Verify that a {@code ClassCastException} is thrown when the internal
     * representation contains a {@code CaseInsensitiveString} but the generic
     * key type of the map is incompatible (e.g., {@code Integer}).
     */
    @Test
    void testForEach_KeyTypeMismatch() throws Exception {
        // Create a map whose generic type is Integer for keys
        CaseInsensitiveMap<Integer, String> intKeyMap = new CaseInsensitiveMap<>();
        // Build a backing map that contains a CaseInsensitiveString key
        Map<Object, Object> corruptedBacking = new HashMap<>();
        // Use the factory to obtain a CaseInsensitiveString instance
        CaseInsensitiveMap.CaseInsensitiveString cisKey = CaseInsensitiveMap.CaseInsensitiveString.of("MISMATCH");
        corruptedBacking.put(cisKey, "value");
        // Inject the corrupted backing map via reflection
        Field mapField = CaseInsensitiveMap.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(intKeyMap, corruptedBacking);
        // Consumer that simply records calls (no exception)
        BiConsumer<Integer, String> consumer = mock(BiConsumer.class);
        // The forEach implementation will attempt to cast the original key (a String)
        // to Integer, causing a ClassCastException.
        assertThrows(ClassCastException.class, () -> intKeyMap.forEach(consumer));
    }
}
