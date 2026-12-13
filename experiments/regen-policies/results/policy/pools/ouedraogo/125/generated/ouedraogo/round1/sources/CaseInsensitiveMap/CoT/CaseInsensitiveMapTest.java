package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveEntry;
import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveString;
import org.junit.Test;

import java.util.*;
import java.util.function.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveMapTest {

    /* ----------------------------------------------------------------------
     *  Public method signatures extracted from CaseInsensitiveMap
     * ---------------------------------------------------------------------- */
    // static void replaceRegistry(List<Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> newRegistry)
    // static void replaceCache(LRUCache lruCache)
    // static void setMaxCacheLengthString(int length)
    // CaseInsensitiveMap()
    // CaseInsensitiveMap(int initialCapacity)
    // CaseInsensitiveMap(int initialCapacity, float loadFactor)
    // CaseInsensitiveMap(Map<K,V> source, Map<K,V> mapInstance)
    // CaseInsensitiveMap(Map<K,V> source)
    // Map<K,V> getWrappedMap()
    // V get(Object key)
    // boolean containsKey(Object key)
    // V put(K key, V value)
    // V remove(Object key)
    // boolean equals(Object other)
    // Set<K> keySet()
    // Set<Entry<K,V>> entrySet()
    // V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction)
    // V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction)
    // V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction)
    // V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction)
    // V putIfAbsent(K key, V value)
    // boolean remove(Object key, Object value)
    // boolean replace(K key, V oldValue, V newValue)
    // V replace(K key, V value)
    // void forEach(BiConsumer<? super K, ? super V> action)
    // void replaceAll(BiFunction<? super K, ? super V, ? extends V> function)

    /* ----------------------------------------------------------------------
     *  Helper for exception assertions (JUnit 4)
     * ---------------------------------------------------------------------- */
    private void expectException(Class<? extends Throwable> type, Runnable block) {
        try {
            block.run();
            fail("Expected exception of type " + type.getName());
        } catch (Throwable e) {
            if (!type.isInstance(e)) {
                String msg = String.format("Expected %s but got %s", type.getName(), e.getClass().getName());
                fail(msg);
            }
            // expected – do nothing
        }
    }

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testPutAndGetCaseInsensitiveStringKey() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "value1");
        assertEquals("value1", map.get("keyone"));
        assertEquals("value1", map.get("KEYONE"));
        assertTrue(map.containsKey("KeYoNe"));
    }

    @Test
    public void testNonStringKeyBehaviour() {
        CaseInsensitiveMap<Integer, String> map = new CaseInsensitiveMap<>();
        map.put(42, "answer");
        assertEquals("answer", map.get(42));
        assertFalse(map.containsKey(43));
        map.remove(42);
        assertTrue(map.isEmpty());
    }

    @Test
    public void testNullKeyHandling() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put(null, "nullValue");
        assertEquals("nullValue", map.get(null));
        assertTrue(map.containsKey(null));
        map.remove(null);
        assertFalse(map.containsKey(null));
    }

    @Test
    public void testKeySetReturnsOriginalCase() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("AbC", 1);
        map.put("def", 2);

        Set<String> keys = map.keySet();
        assertThat(keys, containsInAnyOrder("AbC", "def"));
        // iterator should also give original case
        List<String> iterated = new ArrayList<>();
        for (String k : keys) iterated.add(k);
        assertThat(iterated, containsInAnyOrder("AbC", "def"));
    }

    @Test
    public void testEntrySetKeyOriginalCase() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("MiXeD", "value");

        Set<Entry<String, String>> entries = map.entrySet();
        assertEquals(1, entries.size());
        Entry<String, String> e = entries.iterator().next();
        assertEquals("MiXeD", e.getKey()); // original case
        assertEquals("value", e.getValue());
    }

    @Test
    public void testComputeIfAbsent() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.computeIfAbsent("TeSt", k -> 10);
        assertEquals(Integer.valueOf(10), map.get("test"));
        // second call should not recompute
        map.computeIfAbsent("TEST", k -> { fail("Should not be called"); return 20; });
        assertEquals(Integer.valueOf(10), map.get("test"));
    }

    @Test
    public void testComputeIfPresent() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Alpha", 5);
        map.computeIfPresent("ALPHA", (k, v) -> v + 1);
        assertEquals(Integer.valueOf(6), map.get("alpha"));
        // key not present – function not called
        map.computeIfPresent("beta", (k, v) -> { fail("Should not be called"); return 0; });
        assertNull(map.get("beta"));
    }

    @Test
    public void testCompute() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.compute("gamma", (k, v) -> (v == null) ? 1 : v + 1);
        assertEquals(Integer.valueOf(1), map.get("GAMMA"));
        map.compute("GAMMA", (k, v) -> v + 9);
        assertEquals(Integer.valueOf(10), map.get("gamma"));
    }

    @Test
    public void testMerge() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.merge("Key", "first", (oldV, newV) -> oldV + "+" + newV);
        assertEquals("first", map.get("key"));
        map.merge("KEY", "second", (oldV, newV) -> oldV + "+" + newV);
        assertEquals("first+second", map.get("KeY"));
    }

    @Test
    public void testPutIfAbsent() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.putIfAbsent("X", "first");
        assertEquals("first", map.get("x"));
        map.putIfAbsent("x", "second");
        assertEquals("first", map.get("X"));
    }

    @Test
    public void testReplaceMethods() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("z", "old");
        assertTrue(map.replace("Z", "old", "new"));
        assertEquals("new", map.get("z"));
        assertFalse(map.replace("z", "old", "newer")); // old value not matching
        // replace(key, value)
        map.replace("Z", "final");
        assertEquals("final", map.get("z"));
    }

    @Test
    public void testRemoveWithValue() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("num", 100);
        assertTrue(map.remove("NUM", 100));
        assertFalse(map.containsKey("num"));
        map.put("num", 200);
        assertFalse(map.remove("NUM", 100)); // wrong value
        assertTrue(map.containsKey("num"));
    }

    @Test
    public void testForEachAndReplaceAll() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("a", 1);
        map.put("B", 2);
        List<String> visited = new ArrayList<>();
        map.forEach((k, v) -> visited.add(k + ":" + v));
        assertThat(visited, containsInAnyOrder("a:1", "B:2"));

        map.replaceAll((k, v) -> v * 10);
        assertEquals(Integer.valueOf(10), map.get("A"));
        assertEquals(Integer.valueOf(20), map.get("b"));
    }

    @Test
    public void testKeySetToArrayBehaviour() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("One", "1");
        map.put("Two", "2");

        String[] a = new String[5];
        String[] result = map.keySet().toArray(a);
        assertSame(a, result);
        assertEquals("One", result[0]);
        assertEquals("Two", result[1]);
        assertNull(result[2]); // extra slot should be null
    }

    @Test
    public void testEntrySetToArrayBehaviour() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "V");
        Object[] arr = map.entrySet().toArray();
        assertEquals(1, arr.length);
        assertTrue(arr[0] instanceof CaseInsensitiveEntry);
        CaseInsensitiveEntry entry = (CaseInsensitiveEntry) arr[0];
        assertEquals("Key", entry.getKey());
        assertEquals("V", entry.getValue());
    }

    /* ----------------------------------------------------------------------
     *  Edge case / exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testReplaceRegistryNullArgument() {
        expectException(NullPointerException.class, () -> CaseInsensitiveMap.replaceRegistry(null));
    }

    @Test
    public void testReplaceRegistryNullElements() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        list.add(null);
        expectException(NullPointerException.class, () -> CaseInsensitiveMap.replaceRegistry(list));
    }

    @Test
    public void testReplaceRegistryDuplicateClass() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        list.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>(size)));
        list.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>(size))); // duplicate
        expectException(IllegalArgumentException.class, () -> CaseInsensitiveMap.replaceRegistry(list));
    }

    @Test
    public void testReplaceRegistryInvalidOrder() {
        // Object.class is assignable from HashMap.class, but appears before it – should trigger IllegalStateException
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        list.add(new AbstractMap.SimpleEntry<>(Object.class, size -> new HashMap<>(size)));
        list.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>(size)));
        expectException(IllegalStateException.class, () -> CaseInsensitiveMap.replaceRegistry(list));
    }

    @Test
    public void testReplaceRegistryContainsIdentityHashMap() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        list.add(new AbstractMap.SimpleEntry<>(IdentityHashMap.class, size -> new IdentityHashMap<>()));
        expectException(IllegalStateException.class, () -> {
            // The static initializer already validates the default registry, but we are calling replaceRegistry
            // which again validates the supplied list.
            CaseInsensitiveMap.replaceRegistry(list);
        });
    }

    @Test
    public void testReplaceCacheNullArgument() {
        expectException(NullPointerException.class, () -> CaseInsensitiveMap.replaceCache(null));
    }

    @Test
    public void testSetMaxCacheLengthStringInvalid() {
        expectException(IllegalArgumentException.class, () -> CaseInsensitiveMap.setMaxCacheLengthString(5));
    }

    @Test
    public void testConstructorFromIdentityHashMapThrows() {
        IdentityHashMap<String, String> source = new IdentityHashMap<>();
        source.put("a", "1");
        expectException(IllegalArgumentException.class, () -> new CaseInsensitiveMap<>(source));
    }

    @Test
    public void testNewCIStringCacheBehavior() {
        // Reduce cache length to force non‑caching for long strings
        CaseInsensitiveMap.setMaxCacheLengthString(3);
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        String longKey = "abcd"; // length > 3, will not be cached
        map.put(longKey, "val");
        // The internal key should be a fresh CaseInsensitiveString each time
        // We cannot directly access it, but we can verify that two lookups create distinct objects
        // by checking that the cache does not contain the long key
        // (ciStringCache is private, so we verify behavior indirectly)
        assertEquals("val", map.get("ABCD"));
    }

    @Test
    public void testEqualsMethodWithCaseInsensitiveKeys() {
        CaseInsensitiveMap<String, Integer> map1 = new CaseInsensitiveMap<>();
        CaseInsensitiveMap<String, Integer> map2 = new CaseInsensitiveMap<>();

        map1.put("Foo", 1);
        map2.put("foo", 1);

        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));
    }

    @Test
    public void testEqualsWithDifferentValues() {
        CaseInsensitiveMap<String, Integer> map1 = new CaseInsensitiveMap<>();
        CaseInsensitiveMap<String, Integer> map2 = new CaseInsensitiveMap<>();

        map1.put("Bar", 1);
        map2.put("bar", 2);

        assertFalse(map1.equals(map2));
    }

    @Test
    public void testEntrySetRemoveAndRetainAll() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("A", "1");
        map.put("B", "2");
        map.put("C", "3");

        // Remove via entrySet.remove
        Set<Entry<String, String>> entries = map.entrySet();
        Entry<String, String> toRemove = null;
        for (Entry<String, String> e : entries) {
            if (e.getKey().equals("b")) { // case-insensitive match
                toRemove = e;
                break;
            }
        }
        assertNotNull(toRemove);
        assertTrue(entries.remove(toRemove));
        assertFalse(map.containsKey("B"));

        // retainAll with a collection that keeps only "A"
        List<Entry<String, String>> keep = new ArrayList<>();
        keep.add(new AbstractMap.SimpleEntry<>("a", "1"));
        keep.add(new AbstractMap.SimpleEntry<>("x", "99")); // not present
        assertTrue(entries.retainAll(keep));
        assertEquals(1, map.size());
        assertTrue(map.containsKey("A"));
    }

    @Test
    public void testKeySetRetainAll() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        map.put("Three", 3);

        Collection<String> retain = Arrays.asList("one", "three");
        assertTrue(map.keySet().retainAll(retain));
        assertEquals(2, map.size());
        assertTrue(map.containsKey("ONE"));
        assertTrue(map.containsKey("THREE"));
        assertFalse(map.containsKey("TWO"));
    }
}
