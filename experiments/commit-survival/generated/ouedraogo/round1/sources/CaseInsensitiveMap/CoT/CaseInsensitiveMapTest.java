package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CaseInsensitiveMapTest {

    /* ----------------------------------------------------------------------
     * List of public constructors and methods (signatures)
     * ---------------------------------------------------------------------- */
    // Constructors
    // CaseInsensitiveMap()
    // CaseInsensitiveMap(int initialCapacity)
    // CaseInsensitiveMap(int initialCapacity, float loadFactor)
    // CaseInsensitiveMap(Map<K,V> source, Map<K,V> mapInstance)
    // CaseInsensitiveMap(Map<K,V> m)

    // Methods
    // V get(Object key)
    // boolean containsKey(Object key)
    // V put(K key, V value)
    // Object putObject(Object key, Object value)
    // void putAll(Map<? extends K, ? extends V> m)
    // V remove(Object key)
    // int size()
    // boolean isEmpty()
    // boolean equals(Object other)
    // int hashCode()
    // String toString()
    // void clear()
    // boolean containsValue(Object value)
    // Collection<V> values()
    // Map minus(Object removeMe)               // throws UnsupportedOperationException
    // Map plus(Object right)                   // throws UnsupportedOperationException
    // Map<K,V> getWrappedMap()
    // Set<K> keySet()
    // Set<Entry<K,V>> entrySet()

    /* ----------------------------------------------------------------------
     * Basic constructor tests
     * ---------------------------------------------------------------------- */
    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testConstructorWithInitialCapacityCreatesEmptyMap() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>(10);
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testConstructorWithInitialCapacityAndLoadFactorCreatesEmptyMap() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>(5, 0.75f);
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testCopyConstructorCopiesEntries() {
        Map<String, Integer> source = new HashMap<>();
        source.put("One", 1);
        source.put("Two", 2);
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>(source, new LinkedHashMap<>());
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("ONE"));
        assertEquals(Integer.valueOf(2), map.get("two"));
    }

    @Test
    public void testWrapExistingMapConstructor() {
        Map<String, Integer> src = new TreeMap<>();
        src.put("Alpha", 10);
        src.put("Beta", 20);
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>(src);
        assertEquals(2, map.size());
        assertTrue(map.containsKey("alpha"));
        assertEquals(Integer.valueOf(20), map.get("BETA"));
    }

    /* ----------------------------------------------------------------------
     * Basic functionality tests (put, get, containsKey, remove)
     * ---------------------------------------------------------------------- */
    @Test
    public void testPutAndGetCaseInsensitive() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Hello", 100);
        assertEquals(Integer.valueOf(100), map.get("hello"));
        assertEquals(Integer.valueOf(100), map.get("HELLO"));
        // Original key retained in keySet
        assertTrue(map.keySet().contains("Hello"));
        assertFalse(map.keySet().contains("hello")); // keySet returns original case
    }

    @Test
    public void testPutObjectWithStringKey() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.putObject("World", 200);
        assertEquals(Integer.valueOf(200), map.get("world"));
    }

    @Test
    public void testPutObjectWithNonStringKey() {
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        Integer key = 42;
        map.putObject(key, "Answer");
        assertEquals("Answer", map.get(key));
        assertTrue(map.containsKey(key));
    }

    @Test
    public void testNonStringKeyIsHandledAsIs() {
        CaseInsensitiveMap<Integer, String> map = new CaseInsensitiveMap<>();
        map.put(1, "one");
        assertEquals("one", map.get(1));
        assertTrue(map.containsKey(1));
    }

    @Test
    public void testNullKeyBehaviour() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put(null, "nullValue");
        assertEquals("nullValue", map.get(null));
        assertTrue(map.containsKey(null));
        map.remove(null);
        assertFalse(map.containsKey(null));
    }

    @Test
    public void testRemove() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("RemoveMe", 5);
        Integer removed = map.remove("removeme");
        assertEquals(Integer.valueOf(5), removed);
        assertFalse(map.containsKey("REMOVEme"));
    }

    /* ----------------------------------------------------------------------
     * putAll, clear, containsValue, values
     * ---------------------------------------------------------------------- */
    @Test
    public void testPutAllCopiesAllEntries() {
        Map<String, Integer> src = new HashMap<>();
        src.put("A", 1);
        src.put("b", 2);
        src.put("C", 3);
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.putAll(src);
        assertEquals(3, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("B"));
        assertEquals(Integer.valueOf(3), map.get("c"));
    }

    @Test
    public void testPutAllWithEmptyMapDoesNothing() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("X", 10);
        map.putAll(Collections.emptyMap());
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(10), map.get("x"));
    }

    @Test
    public void testClearEmptiesMap() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("A", 1);
        map.put("B", 2);
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testContainsValue() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("key1", "value");
        assertTrue(map.containsValue("value"));
        assertFalse(map.containsValue("other"));
    }

    @Test
    public void testValuesCollectionReflectsMapChanges() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        Collection<Integer> vals = map.values();
        assertThat(vals, containsInAnyOrder(1, 2));
        map.remove("ONE");
        assertThat(vals, contains(2));
    }

    /* ----------------------------------------------------------------------
     * equals, hashCode, toString
     * ---------------------------------------------------------------------- */
    @Test
    public void testEqualsIgnoresCaseOfStringKeys() {
        CaseInsensitiveMap<String, Integer> map1 = new CaseInsensitiveMap<>();
        map1.put("Key", 10);
        CaseInsensitiveMap<String, Integer> map2 = new CaseInsensitiveMap<>();
        map2.put("kEy", 10);
        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));
    }

    @Test
    public void testEqualsWithDifferentValuesFails() {
        CaseInsensitiveMap<String, Integer> map1 = new CaseInsensitiveMap<>();
        map1.put("Key", 10);
        CaseInsensitiveMap<String, Integer> map2 = new CaseInsensitiveMap<>();
        map2.put("key", 20);
        assertFalse(map1.equals(map2));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        CaseInsensitiveMap<String, Integer> map1 = new CaseInsensitiveMap<>();
        map1.put("Alpha", 1);
        CaseInsensitiveMap<String, Integer> map2 = new CaseInsensitiveMap<>();
        map2.put("ALPHA", 1);
        assertEquals(map1.hashCode(), map2.hashCode());
    }

    @Test
    public void testToStringMatchesUnderlyingMapRepresentation() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("X", 5);
        map.put("Y", 10);
        // The underlying map's toString will show original keys
        String expected = "{X=5, Y=10}";
        assertEquals(expected, map.toString());
    }

    /* ----------------------------------------------------------------------
     * Unsupported operations (minus, plus)
     * ---------------------------------------------------------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testMinusThrowsUnsupportedOperationException() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.minus("any");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPlusThrowsUnsupportedOperationException() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.plus("any");
    }

    /* ----------------------------------------------------------------------
     * keySet behavior tests
     * ---------------------------------------------------------------------- */
    @Test
    public void testKeySetContainsAndRemove() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("First", 1);
        map.put("Second", 2);
        Set<String> ks = map.keySet();

        assertTrue(ks.contains("first"));
        assertTrue(ks.contains("Second"));
        assertFalse(ks.contains("third"));

        // remove via keySet
        ks.remove("FIRST");
        assertFalse(map.containsKey("first"));
        assertEquals(1, map.size());
    }

    @Test
    public void testKeySetRemoveAll() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        Set<String> ks = map.keySet();
        ks.removeAll(Arrays.asList("a", "c"));
        assertFalse(map.containsKey("A"));
        assertFalse(map.containsKey("c"));
        assertTrue(map.containsKey("b"));
        assertEquals(1, map.size());
    }

    @Test
    public void testKeySetRetainAllKeepsOnlySpecifiedKeys() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        map.put("Three", 3);
        Set<String> ks = map.keySet();
        ks.retainAll(Arrays.asList("two", "four"));
        assertFalse(map.containsKey("One"));
        assertTrue(map.containsKey("Two"));
        assertFalse(map.containsKey("Three"));
        assertEquals(1, map.size());
    }

    @Test
    public void testKeySetIteratorReturnsOriginalCaseKeys() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("MixedCase", 100);
        Iterator<String> it = map.keySet().iterator();
        assertTrue(it.hasNext());
        String key = it.next();
        assertEquals("MixedCase", key);
    }

    /* ----------------------------------------------------------------------
     * entrySet behavior tests
     * ---------------------------------------------------------------------- */
    @Test
    public void testEntrySetContainsAndRemove() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 7);
        Set<Map.Entry<String, Integer>> es = map.entrySet();
        Map.Entry<String, Integer> sample = new AbstractMap.SimpleEntry<>("key", 7);
        assertTrue(es.contains(sample));

        // Remove via entrySet
        es.remove(sample);
        assertFalse(map.containsKey("key"));
        assertEquals(0, map.size());
    }

    @Test
    public void testEntrySetIteratorProvidesCaseInsensitiveEntry() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Abc", 1);
        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        assertTrue(it.hasNext());
        Map.Entry<String, Integer> entry = it.next();
        // getKey should return original case
        assertEquals("Abc", entry.getKey());
        // setValue should update underlying map
        entry.setValue(42);
        assertEquals(Integer.valueOf(42), map.get("abc"));
    }

    @Test
    public void testEntrySetRemoveAll() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("X", 10);
        map.put("Y", 20);
        map.put("Z", 30);
        Set<Map.Entry<String, Integer>> es = map.entrySet();
        List<Map.Entry<String, Integer>> toRemove = Arrays.asList(
                new AbstractMap.SimpleEntry<>("x", 10),
                new AbstractMap.SimpleEntry<>("z", 30)
        );
        es.removeAll(toRemove);
        assertTrue(map.containsKey("Y"));
        assertFalse(map.containsKey("X"));
        assertFalse(map.containsKey("Z"));
        assertEquals(1, map.size());
    }

    @Test
    public void testEntrySetRetainAll() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        Set<Map.Entry<String, Integer>> es = map.entrySet();
        List<Map.Entry<String, Integer>> toRetain = Arrays.asList(
                new AbstractMap.SimpleEntry<>("b", 2),
                new AbstractMap.SimpleEntry<>("c", 4) // different value, should be removed
        );
        es.retainAll(toRetain);
        assertTrue(map.containsKey("B"));
        assertFalse(map.containsKey("A"));
        assertFalse(map.containsKey("C"));
        assertEquals(1, map.size());
    }

    /* ----------------------------------------------------------------------
     * getWrappedMap and internal behavior verification
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetWrappedMapReturnsUnderlyingMapInstance() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Hello", 1);
        Map<String, Integer> wrapped = map.getWrappedMap();
        // The wrapped map should contain the internal CaseInsensitiveString key
        assertEquals(1, wrapped.size());
        // Direct access using the internal key type
        Object internalKey = wrapped.keySet().iterator().next();
        assertTrue(internalKey instanceof CaseInsensitiveMap.CaseInsensitiveString);
        assertEquals("Hello", internalKey.toString());
    }
}
