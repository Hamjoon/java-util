package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompactMap_isEmpty_Test {

    /**
     * Supplies the arguments for {@link #isEmptyWithDirectValManipulation(Object, boolean, String)}.
     */
    private static Stream<Arguments> basicBehaviorProvider() {
        // The sentinel constant used by CompactMap
        Object sentinel = getSentinel();
        return Stream.of(// case: newly constructed map – already covered elsewhere, but kept for completeness
        Arguments.of(sentinel, true, "sentinel EMPTY_MAP (default)"), // case: val replaced by a real HashMap instance
        Arguments.of(new HashMap<>(), false, "new HashMap<>"), // case: val set to null
        Arguments.of(null, false, "null"), // case: a new String with same characters (different reference)
        Arguments.of(new String("_\uFEFF_\u03C8_\u263C"), false, "new String with same content"));
    }

    /**
     * Helper that obtains the private static EMPTY_MAP constant via reflection.
     */
    private static Object getSentinel() {
        try {
            Field sentinelField = CompactMap.class.getDeclaredField("EMPTY_MAP");
            sentinelField.setAccessible(true);
            return sentinelField.get(null);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access EMPTY_MAP sentinel", e);
        }
    }

    /**
     * Verify that a freshly constructed {@code CompactMap} reports {@code true}
     * for {@code isEmpty()}.
     */
    @Test
    void isEmptyOnNewMap() {
        CompactMap<String, Object> map = new CompactMap<>();
        assertTrue(map.isEmpty(), "Newly created CompactMap should be empty");
        assertEquals(0, map.size(), "Size of a new CompactMap must be 0");
    }

    /**
     * Verify the transition from empty → single entry → backing map and back to empty.
     * The anonymous subclass forces a compact size of 3 and a {@link LinkedHashMap}
     * as the backing map.
     */
    @Test
    void isEmptyThroughStateTransitions() {
        @SuppressWarnings("unchecked")
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected String getSingleValueKey() {
                return "value";
            }

            @Override
            protected int compactSize() {
                // trigger backing map after 3 entries
                return 3;
            }

            @Override
            protected Map<String, Object> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        // ---- empty state -------------------------------------------------
        assertTrue(map.isEmpty(), "Map should start empty");
        assertEquals(0, map.size());
        // ---- single‑entry state -----------------------------------------
        assertNull(map.put("value", 10.0d), "First put should return null");
        assertFalse(map.isEmpty(), "Map with one entry must not be empty");
        assertEquals(1, map.size());
        // ---- compact array state (2 entries) ---------------------------
        assertNull(map.put("alpha", "beta"));
        assertFalse(map.isEmpty(), "Map with two entries must not be empty");
        assertEquals(2, map.size());
        // ---- backing map state (4 entries, exceeds compactSize) -------
        assertNull(map.put("gamma", "delta"));
        assertNull(map.put("epsilon", "zeta"));
        assertFalse(map.isEmpty(), "Map with > compactSize entries must not be empty");
        assertEquals(4, map.size());
        // ---- remove entries back to empty --------------------------------
        assertEquals("beta", map.remove("alpha"));
        assertEquals(3, map.size());
        assertFalse(map.isEmpty());
        assertEquals("delta", map.remove("gamma"));
        assertEquals(2, map.size());
        assertFalse(map.isEmpty());
        assertEquals("zeta", map.remove("epsilon"));
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());
        assertEquals(10.0d, map.remove("value"));
        assertEquals(0, map.size());
        assertTrue(map.isEmpty(), "Map should be empty after removing the last entry");
    }

    /**
     * Verify that a {@code CompactMap} built via the builder API respects
     * {@code isEmpty()} semantics.
     */
    @Test
    void isEmptyUsingBuilder() {
        CompactMap<String, Object> map = CompactMap.<String, Object>builder().compactSize(5).caseSensitive(true).insertionOrder().build();
        assertTrue(map.isEmpty(), "Builder‑created map should be empty initially");
        map.put("k1", "v1");
        assertFalse(map.isEmpty(), "Map with one entry must not be empty");
        map.clear();
        assertTrue(map.isEmpty(), "Map must be empty after clear()");
    }

    /**
     * Verify that a map constructed from an existing source map is not empty.
     */
    @Test
    void isEmptyWhenCreatedFromSourceMap() {
        Map<String, Integer> source = Map.of("a", 1, "b", 2);
        CompactMap<String, Integer> map = new CompactMap<>(source);
        assertFalse(map.isEmpty(), "Map created from a non‑empty source must not be empty");
        assertEquals(2, map.size());
    }

    /**
     * Parameterised test that manipulates the private {@code val} field directly.
     * It verifies that {@code isEmpty()} only returns {@code true} when the
     * sentinel instance is used; any other object (including {@code null} or a
     * different {@code String} with the same characters) yields {@code false}.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("basicBehaviorProvider")
    void isEmptyWithDirectValManipulation(Object newVal, boolean expected, String description) throws Exception {
        CompactMap<String, Object> map = new CompactMap<>();
        // Use reflection to replace the private 'val' field.
        Field valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);
        valField.set(map, newVal);
        assertEquals(expected, map.isEmpty(), () -> "isEmpty() should return " + expected + " when val is set to " + description);
    }

    /**
     * After inserting a single entry via {@code put}, the map should no longer be empty.
     */
    @Test
    void isEmptyAfterSinglePut() {
        CompactMap<String, String> map = new CompactMap<>();
        map.put("key", "value");
        assertFalse(map.isEmpty(), "Map must report not empty after a put operation");
    }

    /**
     * After inserting an entry and then clearing the map, {@code isEmpty()} must return {@code true}.
     */
    @Test
    void isEmptyAfterPutAndClear() {
        CompactMap<String, String> map = new CompactMap<>();
        map.put("k", "v");
        assertFalse(map.isEmpty(), "Map must not be empty after put");
        map.clear();
        assertTrue(map.isEmpty(), "Map must be empty after clear");
    }

    /**
     * Insert a single entry and then remove it. The internal storage becomes an empty
     * backing {@link java.util.Map} (not the sentinel), therefore {@code isEmpty()}
     * should return {@code false}.
     */
    @Test
    void isEmptyAfterPutAndRemoveSoleEntry() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("only", 42);
        assertFalse(map.isEmpty(), "Map should not be empty after the put");
        map.remove("only");
        // At this point the map holds an empty backing map, not the sentinel.
        assertFalse(map.isEmpty(), "Map should still report false after removing the sole entry");
    }

    /**
     * Builder with a custom {@code mapType} of {@link TreeMap}. No entries are added,
     * so the map must remain empty.
     */
    @Test
    void isEmptyWithCustomMapTypeTreeMap() {
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder().mapType(TreeMap.class).build();
        assertTrue(map.isEmpty(), "Map built with TreeMap type should be empty initially");
        assertEquals(0, map.size());
    }

    /**
     * Builder without any modifications – the default map should be empty.
     */
    @Test
    void isEmptyUsingDefaultBuilder() {
        CompactMap<String, Object> map = CompactMap.<String, Object>builder().build();
        assertTrue(map.isEmpty(), "Default builder‑created map should be empty");
    }
}
