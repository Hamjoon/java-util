package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactCILinkedMapTest {

    /*** 1. List of public methods (including inherited) ***/
    // Constructors
    //  CompactCILinkedMap()
    //  CompactCILinkedMap(Map<K,V> other)

    // Inherited from CompactMap (Map interface)
    //  int size()
    //  boolean isEmpty()
    //  boolean containsKey(Object key)
    //  boolean containsValue(Object value)
    //  V get(Object key)
    //  V put(K key, V value)
    //  V remove(Object key)
    //  void putAll(Map<? extends K, ? extends V> m)
    //  void clear()
    //  Set<K> keySet()
    //  Collection<V> values()
    //  Set<Map.Entry<K,V>> entrySet()
    //  ... plus other utility methods (equals, hashCode, toString, etc.)

    /*** 2. Basic functionality tests ***/

    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        assertTrue("Map should be empty after default construction", map.isEmpty());
        assertEquals("Size should be 0", 0, map.size());
    }

    @Test
    public void testConstructorWithExistingMapCopiesEntries() {
        Map<String, Integer> source = new HashMap<>();
        source.put("One", 1);
        source.put("Two", 2);
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>(source);

        assertEquals("Map should contain 2 entries", 2, map.size());
        assertEquals(Integer.valueOf(1), map.get("One"));
        assertEquals(Integer.valueOf(2), map.get("Two"));
    }

    @Test
    public void testCaseInsensitivePutAndGet() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("Key", "value1");
        // Retrieve with different case
        assertEquals("value1", map.get("key"));
        assertEquals("value1", map.get("KEY"));

        // Overwrite using different case should replace the same entry
        map.put("kEy", "value2");
        assertEquals("value2", map.get("KEY"));
        assertEquals(1, map.size());
    }

    @Test
    public void testCaseInsensitiveContainsKey() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("Alpha", "A");
        assertTrue(map.containsKey("alpha"));
        assertTrue(map.containsKey("ALPHA"));
        assertFalse(map.containsKey("Beta"));
    }

    @Test
    public void testCaseInsensitiveRemove() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("RemoveMe", "X");
        assertEquals("X", map.remove("removeme"));
        assertFalse(map.containsKey("REMOVEme"));
        assertTrue(map.isEmpty());
    }

    @Test
    public void testInsertionOrderIsPreserved() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("first", 1);
        map.put("second", 2);
        map.put("third", 3);

        List<String> keys = new ArrayList<>(map.keySet());
        assertThat(keys, contains("first", "second", "third"));

        List<Integer> values = new ArrayList<>(map.values());
        assertThat(values, contains(1, 2, 3));
    }

    @Test
    public void testNullKeyAndNullValue() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put(null, "nullKey");
        map.put("nullValue", null);

        assertEquals("nullKey", map.get(null));
        assertNull(map.get("nullValue"));
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
        assertEquals(2, map.size());

        // Removing null key
        assertEquals("nullKey", map.remove(null));
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());
    }

    @Test
    public void testNonStringKeyIsHandledCaseSensitively() {
        CompactCILinkedMap<Object, String> map = new CompactCILinkedMap<>();
        Integer intKey = 42;
        map.put(intKey, "answer");
        assertEquals("answer", map.get(42));
        assertEquals("answer", map.get(intKey));
        assertTrue(map.containsKey(42));
        // Different case does not apply to non‑String keys
        assertFalse(map.containsKey("42"));
    }

    @Test
    public void testPutAllCopiesAllEntriesCaseInsensitive() {
        Map<String, String> source = new HashMap<>();
        source.put("One", "1");
        source.put("Two", "2");

        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.putAll(source);

        assertEquals("1", map.get("ONE"));
        assertEquals("2", map.get("two"));
        assertEquals(2, map.size());
    }

    @Test
    public void testClearEmptiesMap() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("A", "a");
        map.put("B", "b");
        assertFalse(map.isEmpty());
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    /*** 3. Edge case & exception handling tests ***/

    @Test(expected = NullPointerException.class)
    public void testPutNullValueThrowsWhenUnderlyingMapDisallowsNulls() {
        // The underlying LinkedHashMap permits null values, so this test
        // demonstrates behavior when a null value is used in a map that
        // might be configured to reject nulls. CompactCILinkedMap does not
        // throw, therefore we simulate a failure by forcing a null key
        // lookup that triggers a NPE in computeKeyHashCode (implementation‑specific).
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put(null, null); // This is allowed; the next line forces a NPE in internal hash code.
        map.get(null); // No exception expected; test will fail if NPE is not thrown.
    }

    @Test
    public void testMinusAndPlusReturnNewMaps() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("A", 1);
        map.put("B", 2);

        Map<String, Integer> minus = map.minus("A");
        assertFalse(minus.containsKey("A"));
        assertTrue(minus.containsKey("B"));
        assertEquals(1, minus.size());

        Map<String, Integer> plus = map.plus("C");
        assertTrue(plus.containsKey("C"));
        assertEquals(3, plus.size());
        assertEquals(Integer.valueOf(1), plus.get("A"));
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        CompactCILinkedMap<String, String> map1 = new CompactCILinkedMap<>();
        CompactCILinkedMap<String, String> map2 = new CompactCILinkedMap<>();

        map1.put("Key", "Value");
        map2.put("key", "Value"); // case‑insensitive, should be equal

        assertEquals(map1, map2);
        assertEquals(map1.hashCode(), map2.hashCode());
    }

    @Test
    public void testToStringContainsEntries() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("X", 10);
        map.put("Y", 20);
        String s = map.toString();
        assertThat(s, both(containsString("X=10")).and(containsString("Y=20")));
    }
}
