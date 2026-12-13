package com.cedarsoftware.util;

import java.util.Collection;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableMap_toString_Test {

    private SealableMap<String, Integer> sealableMap;
    private Supplier<Boolean> sealedSupplier;
    private Map<String, Integer> innerMap;

    @BeforeEach
    void setupBeforeEach() {
        // Mock the sealed‑state supplier – its value does not affect toString()
        sealedSupplier = mock(Supplier.class);
        when(sealedSupplier.get()).thenReturn(false);
        // Use a real HashMap wrapped in a spy so we can verify that toString() is delegated.
        innerMap = spy(new HashMap<>());
        // Populate with a few entries to make the toString() output deterministic.
        innerMap.put("one", 1);
        innerMap.put("two", 2);
        innerMap.put(null, null);
        // Construct the SealableMap with the spied map and the mocked supplier.
        sealableMap = new SealableMap<>(innerMap, sealedSupplier);
    }

    /**
     * Supplies simple map configurations together with the expected string
     * representation (or a fragment when order is not guaranteed).
     */
    private static Stream<Arguments> simpleMapProvider() {
        return Stream.of(
                // empty map
                Arguments.of(Collections.emptyMap(), "{}"),
                // single entry
                Arguments.of(Map.of("key1", "value1"), "{key1=value1}"),
                // multiple entries – order is unspecified, so we only check fragments
                Arguments.of(Map.of("key1", "value1", "key2", "value2"),
                        Set.of("key1=value1", "key2=value2")),
                // null key/value
                Arguments.of(Collections.singletonMap(null, null), "{null=null}")
        );
    }

    /**
     * Helper that throws {@link IllegalStateException} if the map is not mutable.
     */
    private void ensureMutable() {
        // According to the javadoc: when sealed → mutable, when unsealed → immutable.
        if (!Boolean.TRUE.equals(sealedSupplier.get())) {
            throw new IllegalStateException("Map is unsealed (read‑only)");
        }
    }

    @Test
    @DisplayName("toString() should return the underlying map's toString() value")
    void testToStringDelegatesToInnerMap() {
        // Act
        String result = sealableMap.toString();
        // Assert that the result matches the inner map's toString()
        assertEquals(innerMap.toString(), result,
                "SealableMap.toString() must delegate to the wrapped map's toString()");
        // Verify that the inner map's toString() was invoked exactly once.
        verify(innerMap, times(1)).toString();
    }

    @Test
    @DisplayName("toString() works correctly with an empty underlying map")
    void testToStringWithEmptyMap() {
        // Arrange: replace the inner map with an empty one
        innerMap = spy(new HashMap<>());
        sealableMap = new SealableMap<>(innerMap, sealedSupplier);
        // Act
        String result = sealableMap.toString();
        // Assert
        assertEquals("{}", result, "Empty map should be represented as {}");
        verify(innerMap, times(1)).toString();
    }

    @Test
    @DisplayName("toString() reflects changes made to the underlying map")
    void testToStringReflectsMapMutations() {
        // Mutate the underlying map after construction
        innerMap.put("three", 3);
        innerMap.remove("one");
        // Act
        String result = sealableMap.toString();
        // The expected string is whatever the inner map now reports.
        assertEquals(innerMap.toString(), result,
                "SealableMap.toString() must reflect the current state of the wrapped map");
        verify(innerMap, times(1)).toString();
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("simpleMapProvider")
    @DisplayName("toString() returns correct representation for various map contents")
    void testToStringVariousContents(Map<String, String> sourceMap, Object expected) {
        // Build a fresh SealableMap wrapping a spy of the supplied source map.
        @SuppressWarnings("unchecked")
        Map<String, String> spyMap = spy(new HashMap<>(sourceMap));
        SealableMap<String, String> map = new SealableMap<>(spyMap, sealedSupplier);
        String result = map.toString();

        if (expected instanceof String) {
            // Exact match expected (empty, single entry, null entry)
            assertEquals(expected, result);
        } else if (expected instanceof Set) {
            // Order‑independent verification for multiple entries
            @SuppressWarnings("unchecked")
            Set<String> fragments = (Set<String>) expected;
            assertTrue(result.startsWith("{") && result.endsWith("}"),
                    "Result should be enclosed in braces");
            fragments.forEach(fragment ->
                    assertTrue(result.contains(fragment),
                            "Result should contain fragment: " + fragment));
        } else {
            fail("Unexpected expected value type");
        }

        // Verify delegation
        verify(spyMap, times(1)).toString();
    }

    @Test
    @DisplayName("toString() handles Integer key and String value")
    void testToStringIntegerKey() {
        Map<Integer, String> map = spy(new HashMap<>());
        map.put(1, "one");
        SealableMap<Integer, String> sm = new SealableMap<>(map, sealedSupplier);
        String result = sm.toString();
        assertEquals("{1=one}", result);
        verify(map, times(1)).toString();
    }

    @Test
    @DisplayName("toString() handles Boolean key and String value")
    void testToStringBooleanKey() {
        Map<Boolean, String> map = spy(new HashMap<>());
        map.put(true, "TRUE");
        map.put(false, "FALSE");
        SealableMap<Boolean, String> sm = new SealableMap<>(map, sealedSupplier);
        String result = sm.toString();
        // Order not guaranteed; verify both fragments are present.
        assertTrue(result.startsWith("{") && result.endsWith("}"));
        assertTrue(result.contains("true=TRUE"));
        assertTrue(result.contains("false=FALSE"));
        verify(map, times(1)).toString();
    }

    @Test
    @DisplayName("toString() propagates exception thrown by underlying map")
    void testToStringPropagatesUnderlyingException() {
        Map<String, String> badMap = mock(Map.class);
        when(badMap.toString()).thenThrow(new IllegalStateException("boom"));
        SealableMap<String, String> sm = new SealableMap<>(badMap, sealedSupplier);
        IllegalStateException ex = assertThrows(IllegalStateException.class, sm::toString,
                "Exception from inner map should propagate unchanged");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    @DisplayName("toString() propagates ConcurrentModificationException")
    void testToStringPropagatesConcurrentModification() {
        // Custom map that throws CME when toString() is invoked.
        Map<String, String> cmap = new HashMap<>() {
            @Override
            public String toString() {
                throw new ConcurrentModificationException("concurrent");
            }
        };
        SealableMap<String, String> sm = new SealableMap<>(cmap, sealedSupplier);
        ConcurrentModificationException ex = assertThrows(ConcurrentModificationException.class, sm::toString,
                "ConcurrentModificationException should propagate");
        assertEquals("concurrent", ex.getMessage());
    }

    @Test
    @DisplayName("toString() throws NullPointerException when underlying map is null")
    void testToStringWithNullUnderlyingMap() {
        // Construct SealableMap with a null map reference.
        SealableMap<String, String> sm = new SealableMap<>(null, sealedSupplier);
        assertThrows(NullPointerException.class, sm::toString,
                "Calling toString() on a SealableMap with null delegate should NPE");
    }

    @Test
    @DisplayName("toString() reflects add‑remove‑readd sequence correctly")
    void testAddRemoveReadd() {
        Map<String, String> map = spy(new HashMap<>());
        SealableMap<String, String> sm = new SealableMap<>(map, sealedSupplier);
        // Initially empty
        assertEquals("{}", sm.toString());
        // Add entry
        map.put("key1", "value1");
        assertEquals("{key1=value1}", sm.toString());
        // Remove entry – back to empty
        map.remove("key1");
        assertEquals("{}", sm.toString());
        // Re‑add entry
        map.put("key1", "value1");
        assertEquals("{key1=value1}", sm.toString());
        // Verify that toString() was delegated each time.
        verify(map, atLeast(4)).toString();
    }
}