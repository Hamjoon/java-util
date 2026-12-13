package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.LinkedHashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CompactMap_isEmpty_Test {

    private CompactMap<String, Object> map;

    /**
     * Create a fresh map before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Anonymous subclass supplies the required configuration.
        map = new CompactMap<>() {

            @Override
            protected String getSingleValueKey() {
                // Use a dummy key – the value is irrelevant for the isEmpty tests.
                return "value";
            }

            @Override
            protected int compactSize() {
                // Small size keeps the test fast and still exercises the compact array state.
                return 3;
            }

            @Override
            protected Map<String, Object> getNewMap() {
                // Backing map used once the compact size is exceeded.
                return new LinkedHashMap<>();
            }
        };
    }

    /**
     * No special teardown required for this simple test class.
     */
    @AfterEach
    void teardownAfterEach() {
        // Explicitly nullify the reference to help the GC in long test suites.
        map = null;
    }

    /**
     * Verify that a newly created map reports empty.
     */
    @Test
    void testIsEmptyOnFreshMap() {
        assertTrue(map.isEmpty(), "A newly constructed CompactMap must be empty");
        assertEquals(0, map.size(), "Size CompactMap_isEmpty_Testa fresh map must be zero");
    }

    /**
     * Verify that isEmpty() changes after put/remove/clear operations.
     */
    @Test
    void testIsEmptyAfterMutations() {
        // ---- after first insertion -------------------------------------------------
        Object previous = map.put("value", 10.0d);
        assertNull(previous, "First insertion should return null");
        assertFalse(map.isEmpty(), "Map should not be empty after one put");
        assertEquals(1, map.size());
        // ---- after second insertion ------------------------------------------------
        previous = map.put("alpha", "beta");
        assertNull(previous, "Second insertion should also return null");
        assertFalse(map.isEmpty(), "Map should still be non‑empty after two puts");
        assertEquals(2, map.size());
        // ---- after removing one entry ------------------------------------------------
        Object removed = map.remove("alpha");
        assertEquals("beta", removed, "Removed value must match the inserted one");
        assertFalse(map.isEmpty(), "Map should remain non‑empty after removing only one CompactMap_isEmpty_Testtwo entries");
        assertEquals(1, map.size());
        // ---- after removing the last entry -----------------------------------------
        removed = map.remove("value");
        assertEquals(10.0d, removed, "Removed value must match the inserted double");
        assertTrue(map.isEmpty(), "Map must be empty after the last entry is removed");
        assertEquals(0, map.size());
        // ---- after clear() on a non‑empty map ---------------------------------------
        map.put("x", 1);
        map.put("y", 2);
        assertFalse(map.isEmpty(), "Map should be non‑empty before clear()");
        map.clear();
        assertTrue(map.isEmpty(), "Map must be empty after clear()");
        assertEquals(0, map.size());
    }

    /**
     * Verify that a map constructed via the builder also respects isEmpty().
     */
    @Test
    void testIsEmptyWithBuilder() {
        CompactMap<String, Object> builtMap = CompactMap.<String, Object>builder().compactSize(// small size for quick transition
        5).caseSensitive(true).insertionOrder().build();
        assertTrue(builtMap.isEmpty(), "Builder‑created map should start empty");
        builtMap.put("k", "v");
        assertFalse(builtMap.isEmpty(), "Map should be non‑empty after a put");
        builtMap.clear();
        assertTrue(builtMap.isEmpty(), "Map should be empty after clear()");
    }

    /**
     * Verify that inserting a {@code null} key makes the map non‑empty.
     */
    @Test
    void testIsEmptyWithNullKey() {
        // CompactMap supports null keys – after putting a null key the map must be non‑empty.
        map.put(null, "nullValue");
        assertFalse(map.isEmpty(), "Map should be non‑empty after inserting a null key");
        assertEquals(1, map.size());
        // Removing the null key should bring the map back to the empty sentinel state.
        Object removed = map.remove(null);
        assertEquals("nullValue", removed, "Removed value must match the one stored under null key");
        assertTrue(map.isEmpty(), "Map should be empty after removing the only entry (null key)");
        assertEquals(0, map.size());
    }
}
