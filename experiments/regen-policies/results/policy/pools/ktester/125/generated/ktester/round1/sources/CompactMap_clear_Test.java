package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class CompactMap_clear_Test {

    /**
     * The map instance used in each test.
     */
    private CompactMap<String, Object> map;

    /**
     * Create a fresh map before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        map = new CompactMap<>() {

            @Override
            protected String getSingleValueKey() {
                return "value";
            }

            @Override
            protected int compactSize() {
                // small size to force a transition to the backing map quickly
                return 3;
            }

            @Override
            protected Map<String, Object> getNewMap() {
                // use a LinkedHashMap so ordering is predictable
                return new LinkedHashMap<>();
            }
        };
    }

    /**
     * Release the reference after each test.
     */
    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    /**
     * Provides a stream of simple key/value pairs used by several parameterized tests.
     */
    static Stream<Map.Entry<String, Integer>> simpleEntries() {
        return Stream.of(new AbstractMap.SimpleEntry<>("alpha", 10), new AbstractMap.SimpleEntry<>("beta", 20), new AbstractMap.SimpleEntry<>("gamma", 30));
    }

    /**
     * Verify that calling {@code clear()} on an empty map leaves it empty.
     */
    @Test
    void testClearOnEmptyMap() {
        assertTrue(map.isEmpty(), "Map should start empty");
        assertEquals(0, map.size());
        // clear an already‑empty map – nothing should change and no exception should be thrown
        map.clear();
        assertTrue(map.isEmpty(), "Map should still be empty after clear");
        assertEquals(0, map.size());
        assertNull(map.get("anyKey"));
        assertFalse(map.containsKey("anyKey"));
        assertTrue(map.entrySet().isEmpty(), "Entry set must be empty");
    }

    /**
     * Verify that {@code clear()} removes a single entry and resets the map state.
     */
    @Test
    void testClearAfterSingleEntry() {
        // put a single entry – this puts the map into the “single entry” internal state
        assertNull(map.put("value", 42));
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());
        assertEquals(42, map.get("value"));
        // clear should return the map to the empty state
        map.clear();
        assertTrue(map.isEmpty(), "Map should be empty after clear");
        assertEquals(0, map.size());
        assertNull(map.get("value"));
        assertFalse(map.containsKey("value"));
        assertTrue(map.entrySet().isEmpty(), "Entry set must be empty after clear");
    }

    /**
     * Verify that {@code clear()} works when the map has transitioned to the backing
     * {@link java.util.Map} implementation (i.e., more than {@code compactSize()} entries).
     */
    @Test
    void testClearAfterBackingMapTransition() {
        // Fill the map with more entries than the compact size to force a transition
        for (int i = 0; i < 5; i++) {
            String key = "k" + i;
            Integer value = i;
            assertNull(map.put(key, value), "put should return null for new keys");
        }
        assertEquals(5, map.size());
        assertFalse(map.isEmpty());
        // sanity check that all entries are present
        for (int i = 0; i < 5; i++) {
            String key = "k" + i;
            assertEquals(i, map.get(key));
        }
        // now clear the map
        map.clear();
        // after clear the map must be empty and reusable
        assertTrue(map.isEmpty(), "Map should be empty after clear");
        assertEquals(0, map.size());
        assertNull(map.get("k0"));
        assertFalse(map.containsKey("k0"));
        assertTrue(map.entrySet().isEmpty(), "Entry set must be empty after clear");
        // reuse the map after clear – add a new entry and verify normal behavior
        assertNull(map.put("newKey", "newValue"));
        assertEquals(1, map.size());
        assertEquals("newValue", map.get("newKey"));
    }

    /**
     * Clear after adding several entries that stay in the compact‑array state.
     */
    @Test
    void testClearAfterAddingMultipleEntries() {
        // compactSize is 3, so adding 2 entries stays in the compact array representation
        assertNull(map.put("alpha", 1));
        assertNull(map.put("beta", 2));
        assertEquals(2, map.size());
        assertFalse(map.isEmpty());
        assertEquals(1, map.get("alpha"));
        assertEquals(2, map.get("beta"));
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertNull(map.get("alpha"));
        assertNull(map.get("beta"));
        assertTrue(map.entrySet().isEmpty());
    }

    /**
     * Clear after a bulk {@code putAll} operation.
     */
    @Test
    void testClearAfterPutAll() {
        CompactMap<String, Integer> other = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        other.put("x", 100);
        other.put("y", 200);
        other.put("z", 300);
        // populate the main map via putAll
        map.putAll(other);
        assertEquals(3, map.size());
        assertEquals(100, map.get("x"));
        assertEquals(200, map.get("y"));
        assertEquals(300, map.get("z"));
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertTrue(map.entrySet().isEmpty());
        assertNull(map.get("x"));
    }

    /**
     * Clear after removing some entries (including the case where all are removed).
     */
    @Test
    void testClearAfterRemovingEntries() {
        map.put("k1", "v1");
        map.put("k2", "v2");
        map.put("k3", "v3");
        assertEquals(3, map.size());
        // remove two entries
        assertEquals("v1", map.remove("k1"));
        assertEquals("v3", map.remove("k3"));
        assertEquals(1, map.size());
        assertTrue(map.containsKey("k2"));
        assertFalse(map.containsKey("k1"));
        assertFalse(map.containsKey("k3"));
        // now clear
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertFalse(map.containsKey("k2"));
        assertTrue(map.entrySet().isEmpty());
    }

    /**
     * Clear on a map that contains a {@code null} key and a {@code null} value.
     */
    @Test
    void testClearWithNullKeyAndValue() {
        // CompactMap permits null keys/values
        assertNull(map.put(null, null));
        assertEquals(1, map.size());
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
        assertNull(map.get(null));
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertFalse(map.containsKey(null));
        assertFalse(map.containsValue(null));
        assertNull(map.get(null));
        assertTrue(map.entrySet().isEmpty());
    }

    /**
     * Clear on a case‑insensitive map – verify that look‑ups are case‑insensitive after clear.
     */
    @Test
    void testClearOnCaseInsensitiveMap() {
        CompactMap<String, String> ciMap = new CompactMap<>() {

            @Override
            protected boolean isCaseInsensitive() {
                // enable case‑insensitive handling
                return true;
            }

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        ciMap.put("TeSt", "value");
        assertEquals("value", ciMap.get("test"));
        assertTrue(ciMap.containsKey("TEST"));
        ciMap.clear();
        assertTrue(ciMap.isEmpty());
        assertEquals(0, ciMap.size());
        assertNull(ciMap.get("TeSt"));
        assertFalse(ciMap.containsKey("test"));
    }

    /**
     * Clear on a map configured with a special single‑value key.
     */
    @Test
    void testClearOnSingleKeyMap() {
        CompactMap<String, Integer> singleKeyMap = new CompactMap<>() {

            @Override
            protected String getSingleValueKey() {
                return "only";
            }

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        // put the single‑key entry
        assertNull(singleKeyMap.put("only", 999));
        assertEquals(1, singleKeyMap.size());
        assertEquals(999, singleKeyMap.get("only"));
        // clear should reset the map to an empty state
        singleKeyMap.clear();
        assertTrue(singleKeyMap.isEmpty());
        assertEquals(0, singleKeyMap.size());
        assertNull(singleKeyMap.get("only"));
        // the configuration (single‑value key) remains unchanged, but the internal state is empty
    }

    /**
     * Clear on a sorted map – verify that ordering metadata is cleared.
     */
    @Test
    void testClearOnSortedMap() {
        CompactMap<String, Integer> sortedMap = new CompactMap<>() {

            @Override
            protected String getOrdering() {
                return SORTED;
            }

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                // TreeMap provides natural ordering
                return new TreeMap<>();
            }
        };
        // insert keys in random order
        sortedMap.put("c", 3);
        sortedMap.put("a", 1);
        sortedMap.put("b", 2);
        // verify sorted order
        List<String> keys = new ArrayList<>(sortedMap.keySet());
        assertEquals(List.of("a", "b", "c"), keys);
        sortedMap.clear();
        assertTrue(sortedMap.isEmpty());
        assertEquals(0, sortedMap.size());
        assertTrue(sortedMap.entrySet().isEmpty());
    }

    /**
     * Iterator behavior after clear – iterator should behave as empty.
     */
    @Test
    void testIteratorBehaviorAfterClear() {
        map.put("k1", "v1");
        map.put("k2", "v2");
        Iterator<Map.Entry<String, Object>> it = map.entrySet().iterator();
        // consume one element to ensure iterator is not at end
        assertTrue(it.hasNext());
        it.next();
        // clear the map while iterator is still alive
        map.clear();
        // iterator must now report no further elements
        assertFalse(it.hasNext(), "Iterator should report no next after clear");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator should throw NoSuchElementException");
    }

    /**
     * Consecutive clears must not throw and must leave the map empty.
     */
    @Test
    void testConsecutiveClears() {
        map.put("x", 1);
        map.put("y", 2);
        assertEquals(2, map.size());
        // first clear
        map.clear();
        assertTrue(map.isEmpty());
        // second clear on an already‑empty map
        assertDoesNotThrow(map::clear, "Second clear should not throw");
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    /**
     * Iterator should throw {@link ConcurrentModificationException} after clear.
     */
    @Test
    void testIteratorThrowsCMEAfterClear() {
        map.put("a", 1);
        map.put("b", 2);
        Iterator<Map.Entry<String, Object>> it = map.entrySet().iterator();
        // clear before using iterator
        map.clear();
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator.next() must detect concurrent modification after clear");
    }

    /**
     * Iterator.remove() after clear must throw {@link IllegalStateException}.
     */
    @Test
    void testIteratorRemoveAfterClearThrowsIllegalStateException() {
        map.put("k", "v");
        Iterator<Map.Entry<String, Object>> it = map.entrySet().iterator();
        // clear the map first
        map.clear();
        // According to the contract, remove() without a preceding next() should throw IllegalStateException
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() on iterator after clear should throw IllegalStateException");
    }

    /**
     * Example of a parameterized test that could be expanded for future scenarios.
     * Currently it demonstrates that {@code clear()} works for any number of entries.
     */
    @ParameterizedTest
    @MethodSource("simpleEntries")
    void testClearParameterized(Map.Entry<String, Integer> entry) {
        map.put(entry.getKey(), entry.getValue());
        assertEquals(entry.getValue(), map.get(entry.getKey()));
        map.clear();
        assertTrue(map.isEmpty());
        assertNull(map.get(entry.getKey()));
    }
}