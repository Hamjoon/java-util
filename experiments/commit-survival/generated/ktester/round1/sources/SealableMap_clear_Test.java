package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class SealableMap_clear_Test {

    private SealableMap<String, Integer> map;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test and populate it with sample data
        map = new SealableMap<>(sealedSupplier);
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        map.put(null, null);
        // Ensure the map starts in the unsealed state
        sealedState = false;
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required
        map = null;
    }

    @Test
    void testClearWhenUnsealed() {
        // Pre‑condition: map contains entries
        assertFalse(map.isEmpty(), "Map should not be empty before clear");
        assertEquals(4, map.size(), "Map should contain four entries before clear");
        // Action: clear the map while it is unsealed
        map.clear();
        // Post‑condition: map is empty and all view collections are empty
        assertTrue(map.isEmpty(), "Map should be empty after clear");
        assertEquals(0, map.size(), "Size should be zero after clear");
        assertTrue(map.keySet().isEmpty(), "Key set should be empty after clear");
        assertTrue(map.values().isEmpty(), "Values collection should be empty after clear");
        assertTrue(map.entrySet().isEmpty(), "Entry set should be empty after clear");
    }

    @Test
    void testClearWhenSealed() {
        // Seal the map
        sealedState = true;
        // Attempting to clear should throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> map.clear(), "clear() must throw when the map is sealed");
        // Verify that the map remains unchanged
        assertFalse(map.isEmpty(), "Map should remain unchanged after failed clear");
        assertEquals(4, map.size(), "Map size should stay the same after failed clear");
    }

    @Test
    void testClearIdempotentWhenUnsealed() {
        // First clear empties the map
        map.clear();
        assertTrue(map.isEmpty(), "Map should be empty after first clear");
        // Second clear on an already empty map must be a no‑op and must not throw
        assertDoesNotThrow(() -> map.clear(), "Calling clear() on an empty map should not throw");
        assertTrue(map.isEmpty(), "Map should still be empty after second clear");
    }

    @Test
    void testClearDoesNotAffectSealedState() {
        // Seal the map, then attempt clear (which should fail)
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, () -> map.clear());
        // Unseal and clear successfully
        sealedState = false;
        assertDoesNotThrow(() -> map.clear());
        assertTrue(map.isEmpty(), "Map should be empty after successful clear when unsealed");
    }

    @Test
    void testClearWhenSealed_throwsIllegalStateException() {
        // Seal the map
        sealedState = true;
        // clear() must delegate to throwIfSealed() which throws IllegalStateException
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.clear(), "clear() must throw IllegalStateException when the map is sealed");
        // Verify that the exception message mentions sealing (implementation detail)
        assertTrue(ex.getMessage().toLowerCase().contains("sealed"), "Exception message should contain the word 'sealed'");
        // Verify that the map remains unchanged
        assertFalse(map.isEmpty(), "Map should remain unchanged after failed clear");
        assertEquals(4, map.size(), "Map size should stay the same after failed clear");
    }

    @Test
    void testClearOnAlreadyEmptyMap() {
        // Empty the map first
        map.clear();
        assertTrue(map.isEmpty(), "Pre‑condition: map must be empty");
        // clear() on an already empty, unsealed map should be a harmless no‑op
        assertDoesNotThrow(() -> map.clear(), "clear() on an empty, unsealed map must not throw");
        assertTrue(map.isEmpty(), "Map should remain empty after clear");
        assertEquals(0, map.size(), "Size must stay zero");
    }

    @Test
    void testClearWhenUnderlyingMapIsNull() throws Exception {
        // Replace the private 'map' field with null via reflection
        Field mapField = SealableMap.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(map, null);
        // clear() should propagate NullPointerException from the underlying map
        assertThrows(NullPointerException.class, () -> map.clear(), "clear() should throw NullPointerException when internal map is null");
    }

    @Test
    void testClearWhenUnderlyingMapIsUnmodifiable() throws Exception {
        // Build a modifiable map with data
        Map<String, Integer> mutable = new HashMap<>();
        mutable.put("a", 1);
        mutable.put("b", 2);
        // Wrap it with Collections.unmodifiableMap
        Map<String, Integer> unmodifiable = Collections.unmodifiableMap(mutable);
        // Inject the unmodifiable map into the SealableMap instance
        Field mapField = SealableMap.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(map, unmodifiable);
        // Ensure the map is unsealed so we reach the delegate clear()
        sealedState = false;
        // clear() should propagate the UnsupportedOperationException thrown by the delegate
        assertThrows(UnsupportedOperationException.class, () -> map.clear(), "clear() must propagate UnsupportedOperationException from an unmodifiable underlying map");
    }
}
