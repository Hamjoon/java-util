package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveEntry;
import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveString;
import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.LRUCache.StrategyType;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveMapTest {

    /* -------------------------------------------------------------
     *  Basic put / get / remove / containsKey behaviour for String keys
     * ------------------------------------------------------------- */
    @Test
    public void testStringKeyCaseInsensitiveOperations() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "value1");
        map.put("KEYTWO", "value2");

        // retrieval with different cases
        assertEquals("value1", map.get("keyone"));
        assertEquals("value2", map.get("keytwo"));
        assertTrue(map.containsKey("kEyOnE"));
        assertTrue(map.containsKey("keytwo"));

        // removal with different case
        assertEquals("value1", map.remove("KEYONE"));
        assertFalse(map.containsKey("keyone"));
        assertNull(map.get("keyone"));
        assertEquals(1, map.size());
    }

    /* -------------------------------------------------------------
     *  Non‑String keys are treated normally
     * ------------------------------------------------------------- */
    @Test
    public void testNonStringKeyBehaviour() {
        CaseInsensitiveMap<Integer, String> map = new CaseInsensitiveMap<>();
        map.put(1, "one");
        map.put(2, "two");

        assertEquals("one", map.get(1));
        assertTrue(map.containsKey(2));
        assertEquals("two", map.remove(2));
        assertFalse(map.containsKey(2));
        assertEquals(1, map.size());
    }

    /* -------------------------------------------------------------
     *  keySet – iterator returns original case, contains / remove work
     * ------------------------------------------------------------- */
    @Test
    public void testKeySetIterationAndMutations() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("AbC", 1);
        map.put("def", 2);
        map.put("GHI", 3);

        // iterator must return original case strings
        List<String> iterated = new ArrayList<>();
        for (String k : map.keySet()) {
            iterated.add(k);
        }
        assertThat(iterated, containsInAnyOrder("AbC", "def", "GHI"));

        // contains should be case‑insensitive
        assertTrue(map.keySet().contains("abc"));
        assertTrue(map.keySet().contains("DEF"));
        assertFalse(map.keySet().contains("xyz"));

        // remove via keySet
        assertTrue(map.keySet().remove("aBc"));
        assertFalse(map.containsKey("AbC"));
        assertEquals(2, map.size());
    }

    @Test
    public void testKeySetToArrayAndRetainAll() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("One", "1");
        map.put("Two", "2");
        map.put("Three", "3");

        // toArray(T[])
        String[] array = map.keySet().toArray(new String[0]);
        assertThat(array, arrayContainingInAnyOrder("One", "Two", "Three"));

        // retainAll – keep only "two" (different case)
        List<String> toKeep = new ArrayList<>();
        toKeep.add("tWo");
        assertTrue(map.keySet().retainAll(toKeep));
        assertEquals(1, map.size());
        assertTrue(map.containsKey("Two"));
        assertFalse(map.containsKey("One"));
    }

    /* -------------------------------------------------------------
     *  entrySet – iterator returns entries with original keys,
     *            contains / remove / retainAll work correctly
     * ------------------------------------------------------------- */
    @Test
    public void testEntrySetIterationAndMutations() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Alpha", 10);
        map.put("Beta", 20);
        map.put("Gamma", 30);

        // iterator returns CaseInsensitiveEntry with original key
        List<String> keys = new ArrayList<>();
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            keys.add(e.getKey());
        }
        assertThat(keys, containsInAnyOrder("Alpha", "Beta", "Gamma"));

        // contains – must match original key/value pair
        Map.Entry<String, Integer> entry = new AbstractMap.SimpleEntry<>("alpha", 10);
        assertTrue(map.entrySet().contains(entry));

        // remove via entrySet
        assertTrue(map.entrySet().remove(entry));
        assertFalse(map.containsKey("Alpha"));
        assertEquals(2, map.size());

        // retainAll – keep only "gamma"
        List<Map.Entry<String, Integer>> keep = new ArrayList<>();
        keep.add(new AbstractMap.SimpleEntry<>("GAMMA", 30));
        assertTrue(map.entrySet().retainAll(keep));
        assertEquals(1, map.size());
        assertTrue(map.containsKey("Gamma"));
    }

    @Test
    public void testEntrySetToArray() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("A", "a");
        map.put("B", "b");

        Object[] arr = map.entrySet().toArray();
        assertEquals(2, arr.length);
        // each element should be a CaseInsensitiveEntry
        for (Object o : arr) {
            assertTrue(o instanceof CaseInsensitiveEntry);
            CaseInsensitiveEntry e = (CaseInsensitiveEntry) o;
            assertTrue(e.getKey().equals("A") || e.getKey().equals("B"));
        }

        // generic toArray(T[])
        CaseInsensitiveEntry[] typed = map.entrySet().toArray(new CaseInsensitiveEntry[0]);
        assertEquals(2, typed.length);
    }

    /* -------------------------------------------------------------
     *  equals – case‑insensitive comparison with other maps
     * ------------------------------------------------------------- */
    @Test
    public void testEqualsWithDifferentMapImplementations() {
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("Key", 100);
        ciMap.put("Another", 200);

        // Regular HashMap with same entries but different key cases
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("key", 100);
        hashMap.put("another", 200);
        assertTrue(ciMap.equals(hashMap));
        assertTrue(hashMap.equals(ciMap));

        // Different size – should be false
        hashMap.put("extra", 1);
        assertFalse(ciMap.equals(hashMap));
    }

    /* -------------------------------------------------------------
     *  computeIfAbsent / computeIfPresent / compute / merge
     * ------------------------------------------------------------- */
    @Test
    public void testComputeAndMergeOperations() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);

        // computeIfAbsent – case insensitive key
        Integer v = map.computeIfAbsent("ONE", k -> 10);
        assertEquals(Integer.valueOf(1), v); // existing value retained

        // computeIfAbsent for missing key
        Integer newV = map.computeIfAbsent("Two", k -> 20);
        assertEquals(Integer.valueOf(20), newV);
        assertTrue(map.containsKey("two"));

        // computeIfPresent – modify existing
        Integer updated = map.computeIfPresent("ONE", (k, val) -> val + 5);
        assertEquals(Integer.valueOf(6), updated);
        assertEquals(Integer.valueOf(6), map.get("one"));

        // compute – replace with new value
        Integer computed = map.compute("one", (k, val) -> val * 2);
        assertEquals(Integer.valueOf(12), computed);
        assertEquals(Integer.valueOf(12), map.get("ONE"));

        // merge – existing key
        Integer merged = map.merge("ONE", 3, Integer::sum);
        assertEquals(Integer.valueOf(15), merged);
        // merge – new key
        Integer mergedNew = map.merge("Three", 7, Integer::sum);
        assertEquals(Integer.valueOf(7), mergedNew);
        assertTrue(map.containsKey("three"));
    }

    @Test
    public void testPutIfAbsentAndRemoveKeyValue() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.putIfAbsent("Key", "first");
        assertEquals("first", map.get("key"));

        // second putIfAbsent does not overwrite
        map.putIfAbsent("KEY", "second");
        assertEquals("first", map.get("key"));

        // remove(key, value) – correct value
        assertTrue(map.remove("kEy", "first"));
        assertFalse(map.containsKey("key"));

        // put again and try wrong value
        map.put("Key", "again");
        assertFalse(map.remove("key", "wrong"));
        assertTrue(map.containsKey("key"));
    }

    @Test
    public void testReplaceAndReplaceAllAndForEach() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);

        // replace(key, oldValue, newValue)
        assertTrue(map.replace("a", 1, 10));
        assertEquals(Integer.valueOf(10), map.get("A"));
        assertFalse(map.replace("b", 99, 20)); // old value mismatch

        // replace(key, value)
        map.replace("B", 20);
        assertEquals(Integer.valueOf(20), map.get("b"));

        // replaceAll – double each value
        map.replaceAll((k, v) -> v * 2);
        assertEquals(Integer.valueOf(20), map.get("a"));
        assertEquals(Integer.valueOf(40), map.get("b"));
        assertEquals(Integer.valueOf(6), map.get("c"));

        // forEach – collect into a new map to verify original keys are passed
        Map<String, Integer> collected = new HashMap<>();
        map.forEach((k, v) -> collected.put(k, v));
        assertEquals(map, collected);
    }

    /* -------------------------------------------------------------
     *  Constructors with source map – verify backing map type selection
     * ------------------------------------------------------------- */
    @Test
    public void testConstructorFromTreeMapAndHashtable() {
        TreeMap<String, String> tree = new TreeMap<>();
        tree.put("X", "x");
        tree.put("Y", "y");
        CaseInsensitiveMap<String, String> ciFromTree = new CaseInsensitiveMap<>(tree);
        assertTrue(ciFromTree.getWrappedMap() instanceof TreeMap);
        assertEquals("x", ciFromTree.get("x"));
        assertEquals("y", ciFromTree.get("y"));

        Hashtable<String, String> hashtable = new Hashtable<>();
        hashtable.put("A", "a");
        CaseInsensitiveMap<String, String> ciFromHash = new CaseInsensitiveMap<>(hashtable);
        assertTrue(ciFromHash.getWrappedMap() instanceof Hashtable);
        assertEquals("a", ciFromHash.get("A"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDetermineBackingMapRejectsIdentityHashMap() {
        IdentityHashMap<String, String> identity = new IdentityHashMap<>();
        identity.put("test", "value");
        new CaseInsensitiveMap<>(identity);
    }

    /* -------------------------------------------------------------
     *  replaceRegistry – valid replacement and error cases
     * ------------------------------------------------------------- */
    @Test
    public void testReplaceRegistryAndRestoreOriginal() throws Exception {
        // Save original registry via reflection
        Field regField = CaseInsensitiveMap.class.getDeclaredField("mapRegistry");
        regField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.concurrent.atomic.AtomicReference<List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>>> ref =
                (java.util.concurrent.atomic.AtomicReference<List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>>>) regField.get(null);
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> original = ref.get();

        // Create a new simple registry that uses HashMap only
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> newReg = new ArrayList<>();
        newReg.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>(size)));
        CaseInsensitiveMap.replaceRegistry(newReg);

        // Verify that a new map uses HashMap as backing
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new HashMap<>());
        assertTrue(map.getWrappedMap() instanceof HashMap);

        // Restore original registry
        CaseInsensitiveMap.replaceRegistry(original);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testReplaceRegistryDuplicateClassThrows() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> bad = new ArrayList<>();
        bad.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>(size)));
        bad.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>(size)));
        CaseInsensitiveMap.replaceRegistry(bad);
    }

    @Test(expected = IllegalStateException.class)
    public void testReplaceRegistryWrongOrderThrows() {
        // Map (more general) before HashMap (more specific) should trigger order validation
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> bad = new ArrayList<>();
        bad.add(new AbstractMap.SimpleEntry<>(Map.class, size -> new LinkedHashMap<>(size)));
        bad.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>(size)));
        CaseInsensitiveMap.replaceRegistry(bad);
    }

    @Test(expected = NullPointerException.class)
    public void testReplaceRegistryNullEntryThrows() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> bad = new ArrayList<>();
        bad.add(null);
        CaseInsensitiveMap.replaceRegistry(bad);
    }

    /* -------------------------------------------------------------
     *  replaceCache – ensure no exception and that cache can be swapped
     * ------------------------------------------------------------- */
    @Test
    public void testReplaceCache() {
        LRUCache<String, CaseInsensitiveString> newCache = new LRUCache<>(10, StrategyType.THREADED);
        CaseInsensitiveMap.replaceCache(newCache);
        // after replacement, creating a new CIS should use the new cache internally (no direct observable effect)
        CaseInsensitiveString cis1 = CaseInsensitiveString.of("testCache");
        CaseInsensitiveString cis2 = CaseInsensitiveString.of("testCache");
        // they should be the same instance because the new cache is used
        assertSame(cis1, cis2);
    }

    /* -------------------------------------------------------------
     *  setMaxCacheLengthString – validation of argument
     * ------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testSetMaxCacheLengthStringTooSmall() {
        CaseInsensitiveMap.setMaxCacheLengthString(5);
    }

    @Test
    public void testSetMaxCacheLengthStringValid() {
        // set to a larger value and ensure long strings are not cached
        CaseInsensitiveMap.setMaxCacheLengthString(200);
        String longStr = "L".repeat(150);
        CaseInsensitiveString cis1 = CaseInsensitiveString.of(longStr);
        CaseInsensitiveString cis2 = CaseInsensitiveString.of(longStr);
        // Because length > default maxCacheLengthString (now increased), caching is bypassed -> different instances
        assertNotSame(cis1, cis2);
    }

    /* -------------------------------------------------------------
     *  verify wrapFunctionForKey / wrapBiFunctionForKey indirectly via
     *  computeIfAbsent / computeIfPresent / compute
     * ------------------------------------------------------------- */
    @Test
    public void testWrapFunctionsReceiveOriginalKey() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Original", "value");

        // computeIfPresent should receive original key "Original"
        map.computeIfPresent("original", (k, v) -> {
            assertEquals("Original", k);
            return v + "-changed";
        });
        assertEquals("value-changed", map.get("ORIGINAL"));
    }

    /* -------------------------------------------------------------
     *  verify that keySet.retainAll works with mixed case collections
     * ------------------------------------------------------------- */
    @Test
    public void testKeySetRetainAllCaseInsensitive() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        map.put("Three", 3);

        List<String> keep = new ArrayList<>();
        keep.add("tWo");
        keep.add("THREE");
        assertTrue(map.keySet().retainAll(keep));
        assertEquals(2, map.size());
        assertTrue(map.containsKey("two"));
        assertTrue(map.containsKey("three"));
        assertFalse(map.containsKey("one"));
    }
}
