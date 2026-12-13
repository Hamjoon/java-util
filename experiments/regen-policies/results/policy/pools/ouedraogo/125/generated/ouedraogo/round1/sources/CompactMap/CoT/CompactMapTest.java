package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CompactMapTest {

    // -------------------------------------------------------------------------
    // Helper to expose protected methods for testing via reflection
    // -------------------------------------------------------------------------
    private static Object getInternalVal(CompactMap<?,?> map) throws Exception {
        java.lang.reflect.Field f = CompactMap.class.getDeclaredField("val");
        f.setAccessible(true);
        return f.get(map);
    }

    // -------------------------------------------------------------------------
    // 1. Public method signatures (for reference)
    // -------------------------------------------------------------------------
    // CompactMap()
    // CompactMap(Map<K,V> other)
    // int size()
    // boolean isEmpty()
    // boolean containsKey(Object key)
    // boolean containsValue(Object value)
    // V get(Object key)
    // V put(K key, V value)
    // V remove(Object key)
    // void putAll(Map<? extends K,? extends V> map)
    // void clear()
    // int hashCode()
    // boolean equals(Object obj)
    // String toString()
    // Set<K> keySet()
    // Collection<V> values()
    // Set<Map.Entry<K,V>> entrySet()
    // static <K,V> CompactMap<K,V> newMap(Map<String,Object> options)
    // static void validateAndFinalizeOptions(Map<String,Object> options)
    // static <K,V> Builder<K,V> builder()
    // -------------------------------------------------------------------------

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    // -------------------------------------------------------------------------
    // 2. Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testEmptyMapBehavior() {
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertFalse(map.containsKey("any"));
        assertFalse(map.containsValue(1));
        assertNull(map.get("any"));
        assertNull(map.remove("any"));
        assertEquals("{}", map.toString());
    }

    @Test
    public void testSingleEntryAndSingleValueKeyOptimization() throws Exception {
        CompactMap<String, String> map = new CompactMap<>();
        // default singleValueKey is "id"
        map.put("id", "12345");
        assertEquals(1, map.size());
        assertEquals("12345", map.get("id"));
        // internal storage should be the raw value, not a CompactMapEntry
        Object internal = getInternalVal(map);
        assertTrue(internal instanceof String);
        // Adding a second key forces transition to array storage
        map.put("name", "Bob");
        assertEquals(2, map.size());
        assertEquals("Bob", map.get("name"));
        // internal should now be an Object[]
        internal = getInternalVal(map);
        assertTrue(internal instanceof Object[]);
    }

    @Test
    public void testPutAndGetMultipleEntriesArrayStorage() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertEquals(3, map.size());
        assertTrue(map.containsKey("b"));
        assertTrue(map.containsValue(3));
        assertEquals(Integer.valueOf(2), map.get("b"));
        // Overwrite existing key
        Integer old = map.put("b", 20);
        assertEquals(Integer.valueOf(2), old);
        assertEquals(Integer.valueOf(20), map.get("b"));
        // Remove a key
        Integer removed = map.remove("a");
        assertEquals(Integer.valueOf(1), removed);
        assertFalse(map.containsKey("a"));
        assertEquals(2, map.size());
    }

    @Test
    public void testPutAllAndClear() {
        CompactMap<String, String> map = new CompactMap<>();
        Map<String, String> source = new HashMap<>();
        source.put("x", "X");
        source.put("y", "Y");
        map.putAll(source);
        assertEquals(2, map.size());
        assertEquals("X", map.get("x"));
        assertEquals("Y", map.get("y"));
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testEqualsAndHashCode() {
        CompactMap<String, Integer> m1 = new CompactMap<>();
        CompactMap<String, Integer> m2 = new CompactMap<>();
        m1.put("k1", 10);
        m1.put("k2", 20);
        m2.put("k2", 20);
        m2.put("k1", 10);
        assertEquals(m1, m2);
        assertEquals(m1.hashCode(), m2.hashCode());

        // Different content
        m2.put("k3", 30);
        assertNotEquals(m1, m2);
    }

    @Test
    public void testKeySetValuesAndEntrySetIterators() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        Set<String> keys = map.keySet();
        Collection<Integer> values = map.values();
        Set<Map.Entry<String,Integer>> entries = map.entrySet();

        assertThat(keys, containsInAnyOrder("one","two","three"));
        assertThat(values, containsInAnyOrder(1,2,3));
        assertThat(entries, hasSize(3));

        // Remove via iterator
        Iterator<String> kit = keys.iterator();
        while (kit.hasNext()) {
            if ("two".equals(kit.next())) {
                kit.remove();
            }
        }
        assertFalse(map.containsKey("two"));
        assertEquals(2, map.size());

        // Concurrent modification detection
        Iterator<Integer> vit = map.values().iterator();
        map.put("four", 4);
        thrown.expect(ConcurrentModificationException.class);
        vit.next(); // should throw
    }

    @Test
    public void testRemoveViaEntryIterator() {
        CompactMap<String, String> map = new CompactMap<>();
        map.put("a","A");
        map.put("b","B");
        map.put("c","C");

        Iterator<Map.Entry<String,String>> it = map.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String,String> e = it.next();
            if ("b".equals(e.getKey())) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("b"));
        assertEquals(2, map.size());
    }

    // -------------------------------------------------------------------------
    // 3. Edge case and exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void testNullKeyAndNullValue() {
        CompactMap<String, String> map = new CompactMap<>();
        map.put(null, "nullKey");
        map.put("nullValue", null);
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
        assertEquals("nullKey", map.get(null));
        assertNull(map.get("nullValue"));
        map.remove(null);
        assertFalse(map.containsKey(null));
    }

    @Test
    public void testPutAllWithNullMapThrowsException() {
        CompactMap<String, Integer> map = new CompactMap<>();
        thrown.expect(NullPointerException.class);
        map.putAll(null);
    }

    @Test
    public void testBuilderInvalidCompactSizeThrowsException() {
        thrown.expect(IllegalArgumentException.class);
        CompactMap.builder().compactSize(1).build(); // compactSize must be >=2
    }

    @Test
    public void testCaseInsensitiveKeyComparison() {
        CompactMap<String, String> map = CompactMap.builder()
                .caseSensitive(false)
                .compactSize(5) // small to stay in array storage
                .build();
        map.put("Key", "value1");
        assertTrue(map.containsKey("key"));
        assertTrue(map.containsKey("KEY"));
        assertEquals("value1", map.get("kEy"));
        // Overwrite with different case
        map.put("kEy", "value2");
        assertEquals("value2", map.get("KEY"));
    }

    @Test
    public void testTransitionFromArrayToMapWhenExceedingCompactSize() {
        // Set compactSize to 2 so that third insertion triggers map storage
        CompactMap<String, Integer> map = CompactMap.builder()
                .compactSize(2)
                .build();
        map.put("one", 1);
        map.put("two", 2);
        // still array storage (size 2)
        assertEquals(2, map.size());
        // third entry -> transition to backing map
        map.put("three", 3);
        assertEquals(3, map.size());

        // internal storage should now be a Map
        try {
            Object internal = getInternalVal(map);
            assertTrue(internal instanceof Map);
        } catch (Exception e) {
            fail("Reflection error: " + e);
        }
    }

    @Test
    public void testCompactMapComparatorOrdering() {
        CompactMap.CompactMapComparator comp = new CompactMap.CompactMapComparator(false, false);
        assertEquals(0, comp.compare("a","a"));
        assertTrue(comp.compare("a","b") < 0);
        assertTrue(comp.compare("b","a") > 0);

        CompactMap.CompactMapComparator revComp = new CompactMap.CompactMapComparator(false, true);
        assertTrue(revComp.compare("a","b") > 0);
    }

    @Test
    public void testCompactMapEntryEqualsAndHashCode() {
        CompactMap<String, Integer> map = new CompactMap<>();
        CompactMap.CompactMapEntry entry1 = map.new CompactMapEntry("k", 1);
        CompactMap.CompactMapEntry entry2 = map.new CompactMapEntry("k", 1);
        CompactMap.CompactMapEntry entry3 = map.new CompactMapEntry("k", 2);

        assertEquals(entry1, entry2);
        assertNotEquals(entry1, entry3);
        assertEquals(entry1.hashCode(), entry2.hashCode());
    }

    @Test
    public void testIteratorRemoveWhenMapInBackingState() {
        // Build a map that will use a backing HashMap (compactSize 2)
        CompactMap<String, Integer> map = CompactMap.builder()
                .compactSize(2)
                .build();
        map.put("a",1);
        map.put("b",2);
        map.put("c",3); // now backing map

        Iterator<String> it = map.keySet().iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("b".equals(k)) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("b"));
        assertEquals(2, map.size());
    }

    // -------------------------------------------------------------------------
    // 4. Builder and newMap static method tests
    // -------------------------------------------------------------------------

    @Test
    public void testBuilderCreatesMapWithSpecifiedOrdering() {
        CompactMap<String, Integer> map = CompactMap.builder()
                .insertionOrder()
                .build();
        map.put("first",1);
        map.put("second",2);
        map.put("third",3);
        List<String> keyOrder = new ArrayList<>(map.keySet());
        assertEquals(Arrays.asList("first","second","third"), keyOrder);
    }

    @Test
    public void testNewMapWithSourceMapOption() {
        Map<String,Integer> source = new HashMap<>();
        source.put("x", 10);
        source.put("y", 20);
        Map<String,Object> options = new HashMap<>();
        options.put(CompactMap.SOURCE_MAP, source);
        CompactMap<String,Integer> map = CompactMap.newMap(options);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(10), map.get("x"));
        assertEquals(Integer.valueOf(20), map.get("y"));
    }

    @Test
    public void testValidateAndFinalizeOptionsRejectsInvalidMapType() {
        Map<String,Object> options = new HashMap<>();
        options.put(CompactMap.MAP_TYPE, IdentityHashMap.class);
        thrown.expect(IllegalArgumentException.class);
        CompactMap.validateAndFinalizeOptions(options);
    }
}
