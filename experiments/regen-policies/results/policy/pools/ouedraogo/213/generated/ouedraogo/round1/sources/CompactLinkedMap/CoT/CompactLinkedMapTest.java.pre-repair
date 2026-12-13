package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;

public class CompactLinkedMapTest {

    /** -----------------------------------------------------------------------
     *  List of public methods (including inherited) for CompactLinkedMap
     *  -----------------------------------------------------------------------
     *  Constructors
     *      CompactLinkedMap()
     *      CompactLinkedMap(Map<K,V> other)
     *
     *  Inherited from CompactMap / Map
     *      int size()
     *      boolean isEmpty()
     *      boolean containsKey(Object key)
     *      boolean containsValue(Object value)
     *      V get(Object key)
     *      V put(K key, V value)
     *      V remove(Object key)
     *      void putAll(Map<? extends K, ? extends V> m)
     *      void clear()
     *      Set<K> keySet()
     *      Collection<V> values()
     *      Set<Map.Entry<K,V>> entrySet()
     *      int hashCode()
     *      boolean equals(Object o)
     *      String toString()
     *      Map<K,V> minus(Object removeMe)
     *      Map<K,V> plus(Object right)
     *      CompactMap.LogicalValueType getLogicalValueType()
     *      Map<String,Object> getConfig()
     *      CompactMap<K,V> withConfig(Map<String,Object> config)
     *      static <K,V> CompactMap.Builder<K,V> builder()
     * ----------------------------------------------------------------------- */

    // -----------------------------------------------------------------------
    // Basic functionality tests for each public method
    // -----------------------------------------------------------------------

    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        assertEquals("New map should be empty", 0, map.size());
        assertTrue("New map should report isEmpty()", map.isEmpty());
    }

    @Test
    public void testConstructorWithExistingMapCopiesEntries() {
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>(source);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullMapThrowsException() {
        new CompactLinkedMap<String, Integer>(null);
    }

    @Test
    public void testPutAndGetMaintainInsertionOrder() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("a", "alpha");
        map.put("b", "bravo");
        map.put("c", "charlie");

        // Verify values
        assertEquals("alpha", map.get("a"));
        assertEquals("bravo", map.get("b"));
        assertEquals("charlie", map.get("c"));

        // Verify iteration order (LinkedHashMap semantics)
        Iterator<String> keyIter = map.keySet().iterator();
        assertEquals("a", keyIter.next());
        assertEquals("b", keyIter.next());
        assertEquals("c", keyIter.next());
        assertFalse(keyIter.hasNext());

        Iterator<String> valueIter = map.values().iterator();
        assertEquals("alpha", valueIter.next());
        assertEquals("bravo", valueIter.next());
        assertEquals("charlie", valueIter.next());
        assertFalse(valueIter.hasNext());
    }

    @Test
    public void testOverwriteExistingKey() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("key", 1);
        assertEquals(Integer.valueOf(1), map.put("key", 2)); // previous value returned
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(2), map.get("key"));
    }

    @Test
    public void testRemoveExistingAndNonExistingKey() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("x", "ex");
        map.put("y", "why");

        assertEquals("ex", map.remove("x"));
        assertNull("Removed key should no longer be present", map.get("x"));
        assertEquals(1, map.size());

        assertNull("Removing non‑existing key should return null", map.remove("nonexistent"));
        assertEquals(1, map.size());
    }

    @Test
    public void testClearEmptiesMap() {
        CompactLinkedMap<Integer, String> map = new CompactLinkedMap<>();
        map.put(1, "one");
        map.put(2, "two");
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testPutAllCopiesAllEntries() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        Map<String, Integer> other = new HashMap<>();
        other.put("a", 10);
        other.put("b", 20);
        map.putAll(other);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(10), map.get("a"));
        assertEquals(Integer.valueOf(20), map.get("b"));
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("k1", "v1");
        assertTrue(map.containsKey("k1"));
        assertFalse(map.containsKey("k2"));
        assertTrue(map.containsValue("v1"));
        assertFalse(map.containsValue("v2"));
    }

    @Test
    public void testMinusRemovesKeyInReturnedMap() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("keep", 1);
        map.put("remove", 2);
        Map<String, Integer> result = map.minus("remove");
        assertFalse(result.containsKey("remove"));
        assertTrue(result.containsKey("keep"));
        // original map must stay unchanged
        assertTrue(map.containsKey("remove"));
        assertEquals(2, map.size());
    }

    @Test
    public void testMinusWithAbsentKeyReturnsSameContent() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("a", 1);
        Map<String, Integer> result = map.minus("nonexistent");
        assertEquals(map, result);
    }

    @Test
    public void testPlusAddsOrReplacesEntryInReturnedMap() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("first", "1");
        Map<String, String> result = map.plus(Collections.singletonMap("second", "2"));
        assertEquals(2, result.size());
        assertEquals("1", result.get("first"));
        assertEquals("2", result.get("second"));
        // original map unchanged
        assertEquals(1, map.size());
        assertNull(map.get("second"));
    }

    @Test
    public void testPlusReplacesExistingKey() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("dup", "old");
        Map<String, String> result = map.plus(Collections.singletonMap("dup", "new"));
        assertEquals(1, result.size());
        assertEquals("new", result.get("dup"));
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        CompactLinkedMap<String, Integer> map1 = new CompactLinkedMap<>();
        CompactLinkedMap<String, Integer> map2 = new CompactLinkedMap<>();
        map1.put("x", 100);
        map2.put("x", 100);
        assertEquals(map1, map2);
        assertEquals(map1.hashCode(), map2.hashCode());

        map2.put("y", 200);
        assertNotEquals(map1, map2);
    }

    @Test
    public void testToStringContainsEntries() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("one", 1);
        map.put("two", 2);
        String s = map.toString();
        assertTrue(s.contains("one=1"));
        assertTrue(s.contains("two=2"));
    }

    @Test
    public void testWithConfigReturnsSameMapInstance() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        Map<String, Object> cfg = new HashMap<>();
        cfg.put(CompactMap.CASE_SENSITIVE, Boolean.TRUE);
        CompactMap<String, String> result = map.withConfig(cfg);
        // According to CompactMap contract, withConfig returns a map (may be same instance)
        assertNotNull(result);
        // The result should still contain the same entries (none at this point)
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetConfigReturnsNonNullMap() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        Map<String, Object> cfg = map.getConfig();
        assertNotNull(cfg);
        // The config map should contain known default keys
        assertTrue(cfg.containsKey(CompactMap.COMPACT_SIZE));
        assertTrue(cfg.containsKey(CompactMap.CASE_SENSITIVE));
    }

    // -----------------------------------------------------------------------
    // Edge‑case / exception handling tests
    // -----------------------------------------------------------------------

    @Test
    public void testPutNullKeyAndNullValue() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put(null, "nullKey");
        map.put("nullValue", null);
        assertEquals("nullKey", map.get(null));
        assertNull(map.get("nullValue"));
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
    }

    @Test
    public void testPutAllWithNullMapThrowsException() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        try {
            map.putAll(null);
            fail("putAll(null) should throw NullPointerException");
        } catch (NullPointerException ignored) {
            // expected
        }
    }

    @Test
    public void testMinusWithNullKeyReturnsSameMap() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("a", 1);
        Map<String, Integer> result = map.minus(null);
        // Behaviour of CompactMap.minus(null) is to ignore null and return a copy without change
        assertEquals(map, result);
    }

    @Test
    public void testPlusWithNullMapThrowsException() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        try {
            map.plus(null);
            fail("plus(null) should throw NullPointerException");
        } catch (NullPointerException ignored) {
            // expected
        }
    }

    @Test
    public void testKeySetIterationAfterModifications() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("first", 1);
        map.put("second", 2);
        map.remove("first");
        map.put("third", 3);

        List<String> expected = Arrays.asList("second", "third");
        List<String> actual = new ArrayList<>(map.keySet());
        assertEquals(expected, actual);
    }

    @Test
    public void testEntrySetReflectsUpdates() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("k", 10);
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            e.setValue(20);
        }
        assertEquals(Integer.valueOf(20), map.get("k"));
    }

    // -----------------------------------------------------------------------
    // Helper test to verify that internal map is a LinkedHashMap (ordering)
    // -----------------------------------------------------------------------
    @Test
    public void testUnderlyingMapIsLinkedHashMap() throws Exception {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Use reflection to access the protected getNewMap() indirectly via the superclass method that creates it.
        // The easiest verification is that iteration order matches insertion order, which we already tested.
        // Here we also verify that the class of the internal map is LinkedHashMap.
        java.lang.reflect.Field internalField = CompactMap.class.getDeclaredField("map");
        internalField.setAccessible(true);
        Object internalMap = internalField.get(map);
        assertThat(internalMap, instanceOf(LinkedHashMap.class));
    }
}
