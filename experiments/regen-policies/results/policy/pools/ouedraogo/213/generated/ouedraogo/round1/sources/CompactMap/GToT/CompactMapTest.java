package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.junit.Assume;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;

public class CompactMapTest {

    private CompactMap<String, Integer> map;

    @Before
    public void setUp() {
        map = new CompactMap<>();
    }

    @After
    public void tearDown() {
        map = null;
    }

    /* ----------------------------------------------------------------------
     *  Public method list (for reference)
     * ----------------------------------------------------------------------
     *  int size()
     *  boolean isEmpty()
     *  boolean containsKey(Object key)
     *  boolean containsValue(Object value)
     *  V get(Object key)
     *  V put(K key, V value)
     *  V remove(Object key)
     *  void putAll(Map<? extends K, ? extends V> map)
     *  void clear()
     *  int hashCode()
     *  boolean equals(Object obj)
     *  String toString()
     *  Set<K> keySet()
     *  Collection<V> values()
     *  Set<Map.Entry<K,V>> entrySet()
     *  Map<String,Object> getConfig()
     *  LogicalValueType getLogicalValueType()
     *  CompactMap<K,V> withConfig(Map<String,Object> config)
     *  static <K,V> Builder<K,V> builder()
     * ---------------------------------------------------------------------- */

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testEmptyMap() {
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertFalse(map.containsKey("any"));
        assertFalse(map.containsValue(1));
        assertNull(map.get("any"));
    }

    @Test
    public void testPutAndGetSingleEntry() {
        Integer prev = map.put("id", 42);
        assertNull(prev);
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());
        assertTrue(map.containsKey("id"));
        assertTrue(map.containsValue(42));
        assertEquals(Integer.valueOf(42), map.get("id"));
        // internal logical type should be OBJECT because key equals singleValueKey
        assertEquals(CompactMap.LogicalValueType.OBJECT, map.getLogicalValueType());
    }

    @Test
    public void testOverwriteSingleEntry() {
        map.put("id", 1);
        Integer old = map.put("id", 2);
        assertEquals(Integer.valueOf(1), old);
        assertEquals(Integer.valueOf(2), map.get("id"));
    }

    @Test
    public void testCompactArrayTransition() {
        // default compactSize = 50, we only need 2 entries to be in ARRAY state
        map.put("a", 1);
        map.put("b", 2);
        assertEquals(2, map.size());
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.getLogicalValueType());
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsKey("b"));
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
    }

    @Test
    public void testBackingMapTransition() {
        // Use a small compactSize to force transition quickly
        CompactMap<String,Integer> small = CompactMap.builder()
                .compactSize(2)                // after 2 entries we switch to map storage
                .build();
        small.put("x", 10);
        small.put("y", 20);
        assertEquals(CompactMap.LogicalValueType.ARRAY, small.getLogicalValueType());

        // third entry triggers map storage
        small.put("z", 30);
        assertEquals(CompactMap.LogicalValueType.MAP, small.getLogicalValueType());
        assertEquals(3, small.size());
        assertTrue(small.containsKey("z"));
        assertEquals(Integer.valueOf(30), small.get("z"));
    }

    @Test
    public void testRemoveAndTransitionBackToSingle() {
        CompactMap<String,Integer> small = CompactMap.builder()
                .compactSize(2)
                .build();
        small.put("a", 1);
        small.put("b", 2); // now ARRAY
        small.remove("b"); // should go back to single entry
        assertEquals(1, small.size());
        assertEquals(CompactMap.LogicalValueType.OBJECT, small.getLogicalValueType());
        assertTrue(small.containsKey("a"));
        assertEquals(Integer.valueOf(1), small.get("a"));
    }

    @Test
    public void testClear() {
        map.put("id", 5);
        map.put("x", 10);
        assertFalse(map.isEmpty());
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertFalse(map.containsKey("id"));
        assertNull(map.get("id"));
    }

    @Test
    public void testPutAll() {
        Map<String,Integer> src = new HashMap<>();
        src.put("one", 1);
        src.put("two", 2);
        map.putAll(src);
        assertEquals(2, map.size());
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsKey("two"));
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
    }

    @Test
    public void testEqualsAndHashCode() {
        CompactMap<String,Integer> m1 = new CompactMap<>();
        CompactMap<String,Integer> m2 = new CompactMap<>();
        m1.put("a", 1);
        m1.put("b", 2);
        m2.put("a", 1);
        m2.put("b", 2);
        assertTrue(m1.equals(m2));
        assertEquals(m1.hashCode(), m2.hashCode());

        // change one map
        m2.put("c", 3);
        assertFalse(m1.equals(m2));
    }

    @Test
    public void testToStringContainsEntries() {
        map.put("x", 10);
        map.put("y", 20);
        String s = map.toString();
        assertThat(s, allOf(containsString("x=10"), containsString("y=20")));
        assertTrue(s.startsWith("{") && s.endsWith("}"));
    }

    @Test
    public void testKeySetOperations() {
        map.put("k1", 1);
        map.put("k2", 2);
        Set<String> ks = map.keySet();
        assertEquals(2, ks.size());
        assertTrue(ks.contains("k1"));
        assertTrue(ks.remove("k1"));
        assertFalse(ks.contains("k1"));
        assertEquals(1, map.size());
    }

    @Test
    public void testValuesCollection() {
        map.put("a", 5);
        map.put("b", 6);
        Collection<Integer> vals = map.values();
        assertEquals(2, vals.size());
        assertTrue(vals.contains(5));
        assertTrue(vals.remove(5));
        assertFalse(vals.contains(5));
        assertEquals(1, map.size());
    }

    @Test
    public void testEntrySetOperations() {
        map.put("p", 100);
        map.put("q", 200);
        Set<Map.Entry<String,Integer>> entries = map.entrySet();
        assertEquals(2, entries.size());

        // remove via iterator
        Iterator<Map.Entry<String,Integer>> it = entries.iterator();
        while (it.hasNext()) {
            Map.Entry<String,Integer> e = it.next();
            if (e.getKey().equals("p")) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("p"));
        assertEquals(1, map.size());
    }

    @Test
    public void testIteratorsConcurrentModification() {
        map.put("a", 1);
        map.put("b", 2);
        Iterator<String> keyIter = map.keySet().iterator();
        assertTrue(keyIter.hasNext());
        map.put("c", 3); // modify after iterator creation
        try {
            keyIter.next();
            fail("Expected ConcurrentModificationException");
        } catch (ConcurrentModificationException e) {
            // expected
        }
    }

    /* ----------------------------------------------------------------------
     *  Edge case tests (nulls, case‑insensitivity, ordering)
     * ---------------------------------------------------------------------- */

    @Test
    public void testNullKeyAndValue() {
        map.put(null, null);
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
        assertNull(map.get(null));
        assertEquals(1, map.size());

        // replace null value
        map.put(null, 99);
        assertEquals(Integer.valueOf(99), map.get(null));
    }

    @Test
    public void testCaseInsensitiveBuilder() {
        // builder requires JDK compiler – skip test if not available
        Assume.assumeTrue(isJavaCompilerAvailable());

        CompactMap<String,Integer> ci = CompactMap.builder()
                .caseSensitive(false)
                .sortedOrder()
                .build();

        ci.put("Key", 1);
        assertTrue(ci.containsKey("key"));
        assertTrue(ci.containsKey("KEY"));
        assertEquals(Integer.valueOf(1), ci.get("kEy"));
        // internal type should be OBJECT because key matches singleValueKey? No, singleValueKey is "id"
        // So we expect ARRAY after two entries
        ci.put("another", 2);
        assertEquals(CompactMap.LogicalValueType.ARRAY, ci.getLogicalValueType());
        // verify ordering (sorted)
        Iterator<String> it = ci.keySet().iterator();
        assertEquals("Key", it.next());      // "Key" < "another" lexicographically ignoring case
        assertEquals("another", it.next());
    }

    @Test
    public void testGetConfigReflectsBuilderSettings() {
        Assume.assumeTrue(isJavaCompilerAvailable());

        CompactMap<String,Integer> custom = CompactMap.builder()
                .caseSensitive(false)
                .compactSize(10)
                .mapType(LinkedHashMap.class)
                .singleValueKey("uid")
                .insertionOrder()
                .build();

        Map<String,Object> cfg = custom.getConfig();

        assertEquals(10, cfg.get(CompactMap.COMPACT_SIZE));
        assertEquals(Boolean.FALSE, cfg.get(CompactMap.CASE_SENSITIVE));
        assertEquals(CompactMap.INSERTION, cfg.get(CompactMap.ORDERING));
        assertEquals("uid", cfg.get(CompactMap.SINGLE_KEY));
        assertEquals(LinkedHashMap.class, cfg.get(CompactMap.MAP_TYPE));
    }

    @Test
    public void testWithConfigCreatesNewMapWithSameEntries() {
        Assume.assumeTrue(isJavaCompilerAvailable());

        CompactMap<String,Integer> original = CompactMap.builder()
                .compactSize(5)
                .sortedOrder()
                .build();
        original.put("a", 1);
        original.put("b", 2);

        Map<String,Object> cfg = new HashMap<>();
        cfg.put(CompactMap.COMPACT_SIZE, 3);
        cfg.put(CompactMap.ORDERING, CompactMap.REVERSE);

        CompactMap<String,Integer> copy = original.withConfig(cfg);
        assertEquals(2, copy.size());
        assertTrue(copy.containsKey("a"));
        assertTrue(copy.containsKey("b"));
        // ordering reverse – iterator should return keys in reverse natural order
        Iterator<String> it = copy.keySet().iterator();
        assertEquals("b", it.next());
        assertEquals("a", it.next());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuilderRejectsInvalidCompactSize() {
        CompactMap.builder().compactSize(1).build(); // must be >=2
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuilderRejectsUnsupportedMapType() {
        CompactMap.builder().mapType(IdentityHashMap.class).build();
    }

    /* ----------------------------------------------------------------------
     *  Helper to detect presence of JavaCompiler (builder needs it)
     * ---------------------------------------------------------------------- */
    private static boolean isJavaCompilerAvailable() {
        try {
            return javax.tools.ToolProvider.getSystemJavaCompiler() != null;
        } catch (Throwable t) {
            return false;
        }
    }
}
