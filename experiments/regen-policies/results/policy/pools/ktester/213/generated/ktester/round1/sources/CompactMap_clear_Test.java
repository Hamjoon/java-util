package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class CompactMap_clear_Test {

    /**
     * Returns the current value of the private {@code val} field.
     */
    private static Object getValField(CompactMap<?, ?> map) throws Exception {
        Field f = CompactMap.class.getDeclaredField("val");
        f.setAccessible(true);
        return f.get(map);
    }

    /**
     * Returns the constant EMPTY_MAP sentinel used by CompactMap.
     */
    private static String getEmptyMapSentinel() throws Exception {
        Field f = CompactMap.class.getDeclaredField("EMPTY_MAP");
        f.setAccessible(true);
        return (String) f.get(null);
    }

    /**
     * Verify that calling {@code clear()} on an already empty map leaves it empty.
     */
    @Test
    void testClearOnEmptyMap() {
        CompactMap<String, Object> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                // any value ≥ 2
                return 3;
            }

            @Override
            protected Map<String, Object> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "value";
            }
        };
        assertTrue(map.isEmpty(), "Map should start empty");
        assertEquals(0, map.size());
        map.clear();
        assertTrue(map.isEmpty(), "Map should remain empty after clear()");
        assertEquals(0, map.size());
    }

    /**
     * Verify that a map containing a single entry becomes empty after {@code clear()}.
     */
    @Test
    void testClearAfterSingleEntry() {
        CompactMap<String, Double> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<String, Double> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "value";
            }
        };
        // put a single entry (uses the “single entry” internal state)
        assertNull(map.put("value", 10.0));
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());
        assertEquals(10.0, map.get("value"));
        map.clear();
        assertTrue(map.isEmpty(), "Map should be empty after clear()");
        assertEquals(0, map.size());
        assertNull(map.get("value"));
    }

    /**
     * Verify that a map stored in the compact‑array state (size ≤ compactSize) is cleared correctly.
     */
    @Test
    void testClearAfterCompactArrayState() {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                // allow up to 5 entries before switching to a backing map
                return 5;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "value";
            }
        };
        // Fill the map with three entries – still within compactSize, so compact‑array storage is used.
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertEquals(3, map.size());
        assertFalse(map.isEmpty());
        map.clear();
        assertTrue(map.isEmpty(), "Map should be empty after clear()");
        assertEquals(0, map.size());
        assertNull(map.get("a"));
        assertNull(map.get("b"));
        assertNull(map.get("c"));
    }

    /**
     * Verify that a map that has transitioned to a backing {@link java.util.Map}
     * (size &gt; compactSize) is cleared correctly.
     */
    @Test
    void testClearAfterBackingMapState() {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                // small compact size to force backing map quickly
                return 2;
            }

            @Override
            protected Map<String, String> getNewMap() {
                // Use a HashMap as the backing implementation.
                return new HashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "value";
            }
        };
        // Add three entries – this exceeds compactSize, causing a transition to a backing map.
        map.put("one", "1");
        map.put("two", "2");
        map.put("three", "3");
        assertEquals(3, map.size());
        assertFalse(map.isEmpty());
        map.clear();
        assertTrue(map.isEmpty(), "Map should be empty after clear()");
        assertEquals(0, map.size());
        assertNull(map.get("one"));
        assertNull(map.get("two"));
        assertNull(map.get("three"));
    }

    /**
     * Verify that a freshly created map has its internal {@code val}
     * field set to the EMPTY_MAP sentinel after {@code clear()}.
     */
    @Test
    void testClearResetsInternalValField() throws Exception {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 4;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "value";
            }
        };
        // map is newly created → internal state should already be EMPTY_MAP
        assertEquals(getEmptyMapSentinel(), getValField(map));
        // clear should leave it unchanged but we still assert
        map.clear();
        assertEquals(getEmptyMapSentinel(), getValField(map), "After clear() the internal val field must be the EMPTY_MAP sentinel");
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    /**
     * Populate the map with several entries, including a {@code null} value,
     * then clear. All queries must reflect an empty map.
     */
    @Test
    void testClearAfterMultipleEntriesIncludingNullValue() throws Exception {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "value";
            }
        };
        map.put("a", "alpha");
        // null value
        map.put("b", null);
        map.put("c", "charlie");
        assertEquals(3, map.size());
        assertTrue(map.containsKey("b"));
        assertTrue(map.containsValue(null));
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertFalse(map.containsKey("a"));
        assertFalse(map.containsKey("b"));
        assertFalse(map.containsValue(null));
        assertNull(getValField(map));
    }

    /**
     * Calling {@code clear()} twice must be idempotent – the map stays empty
     * and the internal {@code val} field stays equal to {@code EMPTY_MAP}.
     */
    @Test
    void testClearIdempotent() throws Exception {
        CompactMap<Integer, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<Integer, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected Integer getSingleValueKey() {
                // any Integer key works; use 0
                return 0;
            }
        };
        // first clear on an empty map
        map.clear();
        Object afterFirst = getValField(map);
        // second clear
        map.clear();
        Object afterSecond = getValField(map);
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertEquals(afterFirst, afterSecond, "Internal val field must be unchanged after successive clear() calls");
        assertEquals(getEmptyMapSentinel(), afterSecond);
    }

    /**
     * Verify that a custom configuration (case‑insensitive) is preserved
     * after {@code clear()}. The configuration map instance must stay the same.
     */
    @Test
    void testClearPreservesConfiguration() throws Exception {
        CompactMap<String, String> map = CompactMap.<String, String>builder().caseSensitive(false).build();
        Map<String, Object> configBefore = map.getConfig();
        assertNotNull(configBefore);
        assertFalse((Boolean) configBefore.get(CompactMap.CASE_SENSITIVE));
        map.clear();
        Map<String, Object> configAfter = map.getConfig();
        assertSame(configBefore, configAfter, "Configuration map instance must be unchanged");
        assertFalse((Boolean) configAfter.get(CompactMap.CASE_SENSITIVE));
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertEquals(getEmptyMapSentinel(), getValField(map));
    }

    /**
     * Ensure that an iterator obtained before {@code clear()} detects the
     * structural modification and throws {@link ConcurrentModificationException}.
     */
    @Test
    void testClearIteratorConcurrency() {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 4;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "value";
            }
        };
        map.put("x", 1);
        map.put("y", 2);
        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        // structural change
        map.clear();
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator must throw CME after map is cleared");
    }

    /**
     * Populate the map using {@code putAll()} (including a null value) and
     * verify that {@code clear()} empties the map and resets {@code val}.
     */
    @Test
    void testClearAfterPutAll() throws Exception {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "value";
            }
        };
        Map<String, String> source = new HashMap<>();
        source.put("k1", "v1");
        // null value
        source.put("k2", null);
        source.put("k3", "v3");
        map.putAll(source);
        assertEquals(3, map.size());
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertFalse(map.containsKey("k1"));
        assertFalse(map.containsValue(null));
        assertEquals(getEmptyMapSentinel(), getValField(map));
    }

    /**
     * Create a CompactMap with a custom {@code MAP_TYPE} (LinkedHashMap) and
     * verify that {@code clear()} does not affect the configuration.
     */
    @Test
    void testClearWithCustomMapType() throws Exception {
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder().mapType(LinkedHashMap.class).build();
        // sanity‑check that the backing map type is indeed LinkedHashMap
        map.put("a", 1);
        map.put("b", 2);
        assertEquals(2, map.size());
        Map<String, Object> configBefore = map.getConfig();
        map.clear();
        Map<String, Object> configAfter = map.getConfig();
        assertSame(configBefore, configAfter, "Configuration map must stay the same instance");
        // verify that the MAP_TYPE entry points to LinkedHashMap.class
        assertEquals(LinkedHashMap.class, configAfter.get(CompactMap.MAP_TYPE));
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertEquals(getEmptyMapSentinel(), getValField(map));
    }

    /**
     * Verify that the configuration object returned by {@code getConfig()}
     * is the exact same instance before and after {@code clear()}.
     */
    @Test
    void testClearPreservesConfigObjectIdentity() throws Exception {
        CompactMap<String, String> map = CompactMap.<String, String>builder().caseSensitive(false).build();
        Map<String, Object> configRef = map.getConfig();
        assertNotNull(configRef);
        map.clear();
        assertSame(configRef, map.getConfig(), "Config object identity must be preserved after clear()");
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertEquals(getEmptyMapSentinel(), getValField(map));
    }

    /**
     * Insert a mapping where both key and value are {@code null},
     * then clear. The map must no longer contain the null key/value.
     */
    @Test
    void testClearAfterNullKeyAndNullValue() throws Exception {
        CompactMap<Object, Object> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<Object, Object> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "value";
            }
        };
        map.put(null, null);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertFalse(map.containsKey(null));
        assertFalse(map.containsValue(null));
        assertEquals(getEmptyMapSentinel(), getValField(map));
    }
}
