package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.util.*;
import java.util.concurrent.ConcurrentModificationException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CompactMapTest {

    /* --------------------------------------------------------------
     *  Public API of CompactMap (extracted for reference)
     * --------------------------------------------------------------
     * public CompactMap()
     * public CompactMap(Map<K,V> other)
     *
     * public boolean isDefaultCompactMap()
     * public int size()
     * public boolean isEmpty()
     * public boolean containsKey(Object key)
     * public boolean containsValue(Object value)
     * public V get(Object key)
     * public V put(K key, V value)
     * public V remove(Object key)
     * public void putAll(Map<? extends K,? extends V> map)
     * public void clear()
     * public int hashCode()
     * public boolean equals(Object obj)
     * public String toString()
     * public Set<K> keySet()
     * public Collection<V> values()
     * public Set<Map.Entry<K,V>> entrySet()
     * public Map<K,V> minus(Object removeMe)          // deprecated – throws UnsupportedOperationException
     * public Map<K,V> plus(Object right)            // deprecated – throws UnsupportedOperationException
     *
     * public Map<String,Object> getConfig()
     * public CompactMap<K,V> withConfig(Map<String,Object> config)
     *
     * public static <K,V> Builder<K,V> builder()
     * public static <K,V> CompactMap<K,V> newMap(Map<String,Object> options)
     * public static void validateAndFinalizeOptions(Map<String,Object> options)
     * public static void determineMapType(Map<String,Object> options, String ordering)
     *
     * public LogicalValueType getLogicalValueType()
     * protected K getSingleValueKey()
     * protected Map<K,V> getNewMap()
     * protected boolean isCaseInsensitive()
     * protected int compactSize()
     * protected String getOrdering()
     *
     * public class CompactMapEntry extends AbstractMap.SimpleEntry<K,V>
     * public class CompactMapComparator implements Comparator<Object>
     * public abstract class CompactIterator { boolean hasNext(); void remove(); }
     * public final class CompactKeyIterator extends CompactIterator implements Iterator<K>
     * public final class CompactValueIterator extends CompactIterator implements Iterator<V>
     * public final class CompactEntryIterator extends CompactIterator implements Iterator<Map.Entry<K,V>>
     */

    private CompactMap<String, Integer> map;

    @Before
    public void setUp() {
        map = new CompactMap<>();
    }

    @After
    public void tearDown() {
        map = null;
    }

    /* --------------------------------------------------------------
     *  Constructor tests
     * -------------------------------------------------------------- */
    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertEquals(CompactMap.LogicalValueType.EMPTY, map.getLogicalValueType());
    }

    @Test(expected = NullPointerException.class)
    public void testCopyConstructorRejectsNull() {
        new CompactMap<String,Integer>(null);
    }

    @Test
    public void testCopyConstructorCopiesEntries() {
        map.put("a", 1);
        map.put("b", 2);
        CompactMap<String,Integer> copy = new CompactMap<>(map);
        assertEquals(2, copy.size());
        assertEquals(Integer.valueOf(1), copy.get("a"));
        assertEquals(Integer.valueOf(2), copy.get("b"));
    }

    /* --------------------------------------------------------------
     *  Basic put/get/contains tests (single entry and array state)
     * -------------------------------------------------------------- */
    @Test
    public void testPutAndGetSingleEntryOptimizedStorage() {
        // The default singleValueKey is "id"
        map.put("id", 42);
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(42), map.get("id"));
        assertEquals(CompactMap.LogicalValueType.OBJECT, map.getLogicalValueType());
    }

    @Test
    public void testPutNonSingleKeyCreatesEntryObject() {
        map.put("foo", 7);
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(7), map.get("foo"));
        assertEquals(CompactMap.LogicalValueType.ENTRY, map.getLogicalValueType());
    }

    @Test
    public void testOverwriteExistingKey() {
        map.put("x", 10);
        Integer old = map.put("x", 20);
        assertEquals(Integer.valueOf(10), old);
        assertEquals(Integer.valueOf(20), map.get("x"));
        assertEquals(1, map.size());
    }

    @Test
    public void testContainsKeyAndValue() {
        map.put("k1", 5);
        map.put("k2", null);
        assertTrue(map.containsKey("k1"));
        assertTrue(map.containsValue(5));
        assertTrue(map.containsKey("k2"));
        assertTrue(map.containsValue(null));
        assertFalse(map.containsKey("missing"));
        assertFalse(map.containsValue(99));
    }

    @Test
    public void testTransitionToCompactArray() {
        // Fill up to 3 entries (compactSize default = 50, so still array)
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertEquals(3, map.size());
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.getLogicalValueType());
        // Verify retrieval
        assertEquals(Integer.valueOf(2), map.get("b"));
    }

    /* --------------------------------------------------------------
     *  Transition to backing map when size exceeds compactSize
     * -------------------------------------------------------------- */
    @Test
    public void testTransitionToBackingMapWhenExceedCompactSize() {
        // Use builder to set a tiny compactSize so we can trigger the transition quickly
        CompactMap<String,Integer> tiny = null;
        try {
            tiny = CompactMap.builder()
                    .compactSize(3)          // after 3 entries we should switch to map storage
                    .build();
        } catch (IllegalStateException e) {
            // If the JDK compiler is unavailable the builder cannot create a template class.
            // In that case we skip this test.
            System.out.println("Skipping testTransitionToBackingMapWhenExceedCompactSize – JavaCompiler not available");
            return;
        }

        // Insert 4 entries – should force a switch to a backing Map
        tiny.put("k1", 1);
        tiny.put("k2", 2);
        tiny.put("k3", 3);
        assertEquals(3, tiny.size());
        assertEquals(CompactMap.LogicalValueType.ARRAY, tiny.getLogicalValueType());

        tiny.put("k4", 4); // triggers transition
        assertEquals(4, tiny.size());
        assertEquals(CompactMap.LogicalValueType.MAP, tiny.getLogicalValueType());

        // Verify all values are present
        assertEquals(Integer.valueOf(1), tiny.get("k1"));
        assertEquals(Integer.valueOf(2), tiny.get("k2"));
        assertEquals(Integer.valueOf(3), tiny.get("k3"));
        assertEquals(Integer.valueOf(4), tiny.get("k4"));
    }

    /* --------------------------------------------------------------
     *  Remove tests (including transition back to smaller states)
     * -------------------------------------------------------------- */
    @Test
    public void testRemoveSingleEntry() {
        map.put("only", 99);
        Integer removed = map.remove("only");
        assertEquals(Integer.valueOf(99), removed);
        assertTrue(map.isEmpty());
        assertEquals(CompactMap.LogicalValueType.EMPTY, map.getLogicalValueType());
    }

    @Test
    public void testRemoveFromArrayAndTransitionBackToSingle() {
        map.put("a", 1);
        map.put("b", 2); // now array state with 2 entries
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.getLogicalValueType());

        Integer removed = map.remove("a");
        assertEquals(Integer.valueOf(1), removed);
        // Should have transitioned back to single entry state
        assertEquals(1, map.size());
        assertEquals(CompactMap.LogicalValueType.ENTRY, map.getLogicalValueType());
        assertEquals(Integer.valueOf(2), map.get("b"));
    }

    @Test
    public void testRemoveFromBackingMapAndTransitionBackToArray() {
        CompactMap<String,Integer> tiny = null;
        try {
            tiny = CompactMap.builder()
                    .compactSize(3)
                    .build();
        } catch (IllegalStateException e) {
            System.out.println("Skipping testRemoveFromBackingMapAndTransitionBackToArray – JavaCompiler not available");
            return;
        }

        // Fill to exceed compactSize => map state
        tiny.put("k1",1);
        tiny.put("k2",2);
        tiny.put("k3",3);
        tiny.put("k4",4); // now in MAP state
        assertEquals(CompactMap.LogicalValueType.MAP, tiny.getLogicalValueType());

        // Remove entries until size equals compactSize (3) – should transition back to ARRAY
        tiny.remove("k4");
        assertEquals(3, tiny.size());
        assertEquals(CompactMap.LogicalValueType.ARRAY, tiny.getLogicalValueType());
    }

    /* --------------------------------------------------------------
     *  keySet, values, entrySet iteration and removal
     * -------------------------------------------------------------- */
    @Test
    public void testKeySetIterationAndRemove() {
        map.put("x", 1);
        map.put("y", 2);
        map.put("z", 3);

        Set<String> keys = map.keySet();
        List<String> collected = new ArrayList<>();
        for (String k : keys) {
            collected.add(k);
        }
        assertThat(collected, containsInAnyOrder("x","y","z"));

        // Remove via iterator
        Iterator<String> it = keys.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if (k.equals("y")) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("y"));
        assertEquals(2, map.size());
    }

    @Test
    public void testValuesIterationAndRemove() {
        map.put("a", 10);
        map.put("b", 20);
        map.put("c", 30);

        Collection<Integer> vals = map.values();
        List<Integer> collected = new ArrayList<>();
        for (Integer v : vals) {
            collected.add(v);
        }
        assertThat(collected, containsInAnyOrder(10,20,30));

        // Remove via iterator
        Iterator<Integer> it = vals.iterator();
        while (it.hasNext()) {
            Integer v = it.next();
            if (v.equals(20)) {
                it.remove();
            }
        }
        assertFalse(map.containsValue(20));
        assertEquals(2, map.size());
    }

    @Test
    public void testEntrySetIterationAndRemove() {
        map.put("k1", 100);
        map.put("k2", 200);
        map.put("k3", 300);

        Set<Map.Entry<String,Integer>> entries = map.entrySet();
        Iterator<Map.Entry<String,Integer>> it = entries.iterator();
        while (it.hasNext()) {
            Map.Entry<String,Integer> e = it.next();
            if (e.getKey().equals("k2")) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("k2"));
        assertEquals(2, map.size());
        assertTrue(map.containsKey("k1"));
        assertTrue(map.containsKey("k3"));
    }

    /* --------------------------------------------------------------
     *  equals and hashCode consistency
     * -------------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCode() {
        CompactMap<String,Integer> m1 = new CompactMap<>();
        CompactMap<String,Integer> m2 = new CompactMap<>();

        m1.put("a",1);
        m1.put("b",2);

        m2.put("b",2);
        m2.put("a",1);

        assertTrue(m1.equals(m2));
        assertTrue(m2.equals(m1));
        assertEquals(m1.hashCode(), m2.hashCode());

        // Different content
        m2.put("c",3);
        assertFalse(m1.equals(m2));
    }

    /* --------------------------------------------------------------
     *  getConfig and withConfig usage
     * -------------------------------------------------------------- */
    @Test
    public void testGetConfigReflectsDefaults() {
        Map<String,Object> cfg = map.getConfig();
        assertEquals(Integer.valueOf(CompactMap.DEFAULT_COMPACT_SIZE), cfg.get(CompactMap.COMPACT_SIZE));
        assertEquals(Boolean.TRUE, cfg.get(CompactMap.CASE_SENSITIVE));
        assertEquals(CompactMap.UNORDERED, cfg.get(CompactMap.ORDERING));
        assertEquals(CompactMap.DEFAULT_SINGLE_KEY, cfg.get(CompactMap.SINGLE_KEY));
        assertEquals(CompactMap.DEFAULT_MAP_TYPE, cfg.get(CompactMap.MAP_TYPE));
    }

    @Test
    public void testWithConfigCreatesNewMapPreservingEntries() {
        map.put("alpha", 1);
        map.put("beta", 2);

        Map<String,Object> newCfg = new HashMap<>();
        newCfg.put(CompactMap.COMPACT_SIZE, 10);
        newCfg.put(CompactMap.CASE_SENSITIVE, false);
        newCfg.put(CompactMap.ORDERING, CompactMap.SORTED);
        newCfg.put(CompactMap.SINGLE_KEY, "uid");
        newCfg.put(CompactMap.MAP_TYPE, LinkedHashMap.class);

        CompactMap<String,Integer> other = map.withConfig(newCfg);
        assertEquals(2, other.size());
        assertEquals(Integer.valueOf(1), other.get("alpha"));
        assertEquals(Integer.valueOf(2), other.get("beta"));

        // Verify that new config is applied
        Map<String,Object> cfg = other.getConfig();
        assertEquals(Integer.valueOf(10), cfg.get(CompactMap.COMPACT_SIZE));
        assertEquals(Boolean.FALSE, cfg.get(CompactMap.CASE_SENSITIVE));
        assertEquals(CompactMap.SORTED, cfg.get(CompactMap.ORDERING));
        assertEquals("uid", cfg.get(CompactMap.SINGLE_KEY));
        assertEquals(LinkedHashMap.class, cfg.get(CompactMap.MAP_TYPE));
    }

    /* --------------------------------------------------------------
     *  Builder specific tests (case sensitivity, ordering)
     * -------------------------------------------------------------- */
    @Test
    public void testBuilderCaseInsensitiveKeyEquality() {
        CompactMap<String,Integer> ciMap = null;
        try {
            ciMap = CompactMap.builder()
                    .caseSensitive(false)
                    .build();
        } catch (IllegalStateException e) {
            System.out.println("Skipping testBuilderCaseInsensitiveKeyEquality – JavaCompiler not available");
            return;
        }

        ciMap.put("Key", 5);
        assertTrue(ciMap.containsKey("key"));
        assertEquals(Integer.valueOf(5), ciMap.get("KEY"));
    }

    @Test
    public void testBuilderSortedOrder() {
        CompactMap<String,Integer> sorted = null;
        try {
            sorted = CompactMap.builder()
                    .sortedOrder()
                    .compactSize(5)      // small size so we stay in array state
                    .build();
        } catch (IllegalStateException e) {
            System.out.println("Skipping testBuilderSortedOrder – JavaCompiler not available");
            return;
        }

        sorted.put("c",3);
        sorted.put("a",1);
        sorted.put("b",2);

        // The iterator of keySet should return keys in natural order
        Iterator<String> it = sorted.keySet().iterator();
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testBuilderReverseOrder() {
        CompactMap<String,Integer> rev = null;
        try {
            rev = CompactMap.builder()
                    .reverseOrder()
                    .compactSize(5)
                    .build();
        } catch (IllegalStateException e) {
            System.out.println("Skipping testBuilderReverseOrder – JavaCompiler not available");
            return;
        }

        rev.put("a",1);
        rev.put("b",2);
        rev.put("c",3);

        Iterator<String> it = rev.keySet().iterator();
        assertEquals("c", it.next());
        assertEquals("b", it.next());
        assertEquals("a", it.next());
        assertFalse(it.hasNext());
    }

    /* --------------------------------------------------------------
     *  CompactMapComparator edge cases
     * -------------------------------------------------------------- */
    @Test
    public void testComparatorNulls() {
        CompactMap.CompactMapComparator comp = new CompactMap.CompactMapComparator(false,false);
        assertEquals(0, comp.compare(null, null));
        assertTrue(comp.compare(null, "a") > 0);
        assertTrue(comp.compare("a", null) < 0);
    }

    @Test
    public void testComparatorCaseInsensitive() {
        CompactMap.CompactMapComparator comp = new CompactMap.CompactMapComparator(true,false);
        assertEquals(0, comp.compare("abc", "ABC"));
        assertTrue(comp.compare("abc","abd") < 0);
    }

    @Test
    public void testComparatorReverseOrdering() {
        CompactMap.CompactMapComparator comp = new CompactMap.CompactMapComparator(false,true);
        assertTrue(comp.compare("a","b") > 0); // reverse of natural order
    }

    /* --------------------------------------------------------------
     *  Iterator concurrent modification detection
     * -------------------------------------------------------------- */
    @Test(expected = ConcurrentModificationException.class)
    public void testConcurrentModificationDetectedInKeyIterator() {
        map.put("one",1);
        map.put("two",2);
        Iterator<String> it = map.keySet().iterator();
        map.put("three",3); // modify after iterator creation
        it.next(); // should throw CME
    }

    @Test(expected = IllegalStateException.class)
    public void testIteratorRemoveWithoutNextThrows() {
        map.put("a",1);
        Iterator<String> it = map.keySet().iterator();
        it.remove(); // illegal state because next() not called yet
    }

    /* --------------------------------------------------------------
     *  Deprecated operations – verify they throw UnsupportedOperationException
     * -------------------------------------------------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testMinusIsUnsupported() {
        map.minus("any");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPlusIsUnsupported() {
        map.plus("any");
    }

    /* --------------------------------------------------------------
     *  isDefaultCompactMap sanity check
     * -------------------------------------------------------------- */
    @Test
    public void testIsDefaultCompactMap() {
        // Fresh map with defaults should be true
        assertTrue(map.isDefaultCompactMap());

        // Change something via builder – the new map should not be default
        CompactMap<String,Integer> custom = null;
        try {
            custom = CompactMap.builder()
                    .caseSensitive(false)
                    .build();
        } catch (IllegalStateException e) {
            System.out.println("Skipping testIsDefaultCompactMap – JavaCompiler not available");
            return;
        }
        assertFalse(custom.isDefaultCompactMap());
    }

    /* --------------------------------------------------------------
     *  CompactMapEntry behavior (equals & hashCode)
     * -------------------------------------------------------------- */
    @Test
    public void testCompactMapEntryEqualsAndHashCode() {
        CompactMap<String,Integer>.CompactMapEntry entry1 = map.new CompactMapEntry("k",10);
        CompactMap<String,Integer>.CompactMapEntry entry2 = map.new CompactMapEntry("k",10);
        CompactMap<String,Integer>.CompactMapEntry entry3 = map.new CompactMapEntry("k",20);

        assertEquals(entry1, entry2);
        assertNotEquals(entry1, entry3);
        assertEquals(entry1.hashCode(), entry2.hashCode());
        assertNotEquals(entry1.hashCode(), entry3.hashCode());
    }

    @Test
    public void testCompactMapEntrySetValueWritesThroughToMap() {
        map.put("orig", 1);
        CompactMap<String,Integer>.CompactMapEntry entry = map.new CompactMapEntry("orig", 1);
        entry.setValue(42);
        assertEquals(Integer.valueOf(42), map.get("orig"));
    }
}
