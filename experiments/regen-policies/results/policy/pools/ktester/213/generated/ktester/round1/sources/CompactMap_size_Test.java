package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.LinkedHashMap;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Tests for {@link CompactMap#size()} covering all internal storage states:
 * <ul>
 *   <li>empty (sentinel)</li>
 *   <li>single entry (optimized)</li>
 *   <li>compact array (2 … compactSize)</li>
 *   <li>backing map (size &gt; compactSize)</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
class CompactMap_size_Test{

    /** No global resources are required – the map is created per‑test. */
    @BeforeAll
    static void setupBeforeAll() {
        // nothing to do
    }

    @BeforeEach
    void setupBeforeEach() {
        // nothing to do
    }

    @AfterEach
    void teardownAfterEach() {
        // nothing to do
    }

    @AfterAll
    static void teardownAfterAll() {
        // nothing to do
    }

    /**
     * Verify the empty state (val == EMPTY_MAP). Size must be 0 and {@code isEmpty()}
     * must return {@code true}.
     */
    @Test
    void testEmptyState() {
        // compactSize is set to 3 just to keep the test deterministic
        Map<String, Object> map = new CompactMap<>() {
            @Override
            protected String getSingleValueKey() {
                return "value";
            }

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<String, Object> getNewMap() {
                return new LinkedHashMap<>();
            }
        };

        assertEquals(0, map.size(), "Empty map should report size 0");
        assertTrue(((CompactMap<?, ?>) map).isEmpty(), "Empty map should be empty");
    }

    /**
     * Verify the single‑entry optimisation. When the only key stored equals the
     * {@code singleValueKey}, the internal representation is a direct value and
     * {@code size()} must return 1.
     */
    @Test
    void testSingleEntryState() {
        CompactMap<String, Double> map = new CompactMap<>() {
            @Override
            protected String getSingleValueKey() {
                return "value";
            }

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<String, Double> getNewMap() {
                return new LinkedHashMap<>();
            }
        };

        // first entry uses the special single‑value key
        map.put("value", 10.0);
        assertEquals(1, map.size(), "Map with only the single value key must report size 1");
        assertFalse(map.isEmpty(), "Map should not be empty after one insertion");
    }

    /**
     * Verify the compact‑array state (2 … compactSize). Adding a few entries
     * that do not trigger the backing‑map switch should keep the internal storage
     * as an {@code Object[]} and {@code size()} must return the number of pairs.
     */
    @Test
    void testCompactArrayState() {
        final int compactSize = 5; // > number of entries we will add
        CompactMap<String, Integer> map = new CompactMap<>() {
            @Override
            protected String getSingleValueKey() {
                return "value";
            }

            @Override
            protected int compactSize() {
                return compactSize;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }
        };

        // add three distinct keys – size will be 3 (2 … compactSize)
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        assertEquals(3, map.size(), "Compact array state should report the correct size");
        assertFalse(map.isEmpty());

        // remove one entry – still in compact array state
        map.remove("b");
        assertEquals(2, map.size(), "Size after removal should be updated correctly");
    }

    /**
     * Verify the backing‑map state (> compactSize). Adding more entries than the
     * configured {@code compactSize} forces the implementation to switch to a
     * regular {@code Map} and {@code size()} must reflect the total number of entries.
     */
    @Test
    void testBackingMapState() {
        final int compactSize = 4;
        CompactMap<String, Integer> map = new CompactMap<>() {
            @Override
            protected String getSingleValueKey() {
                return "value";
            }

            @Override
            protected int compactSize() {
                return compactSize;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }
        };

        // insert more than compactSize entries to trigger the backing map
        for (int i = 0; i < compactSize + 2; i++) {
            map.put("k" + i, i);
        }

        assertEquals(compactSize + 2, map.size(),
                "When size exceeds compactSize the map should use a backing map and report the correct size");
        assertFalse(map.isEmpty());

        // remove a few entries and verify size updates correctly
        map.remove("k0");
        map.remove("k1");
        assertEquals(compactSize, map.size(),
                "Size after removals should still be correct in the backing‑map state");
    }

    /**
     * Verify that size transitions back to the compact‑array state after removals.
     * We first exceed {@code compactSize} to obtain a backing map, then remove
     * entries until the size falls back within the compact range.
     */
    @Test
    void testTransitionBackToCompactArray() {
        final int compactSize = 3;
        CompactMap<String, Integer> map = new CompactMap<>() {
            @Override
            protected String getSingleValueKey() {
                return "value";
            }

            @Override
            protected int compactSize() {
                return compactSize;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }
        };

        // exceed compactSize → backing map
        for (int i = 0; i < compactSize + 1; i++) {
            map.put("k" + i, i);
        }
        assertEquals(compactSize + 1, map.size());

        // remove one entry → size falls back into compact range (2 … compactSize)
        map.remove("k0");
        assertEquals(compactSize, map.size(),
                "After removal the map should report the reduced size correctly");
        // The internal representation is now an Object[]; size() must still be accurate
    }
}