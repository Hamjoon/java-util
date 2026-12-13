package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveEntry;
import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveString;
import com.cedarsoftware.util.LRUCache;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiFunction;
import java.util.function.Function;

import static org.junit.Assert.*;

public class CaseInsensitiveMapTest {

    @Test
    public void testPutAndGetCaseInsensitivity() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "Value1");
        assertEquals("Value1", map.get("keyone"));
        assertEquals("Value1", map.get("KEYONE"));
        // original key is preserved in keySet
        assertTrue(map.keySet().contains("KeyOne"));
        assertFalse(map.keySet().contains("keyone"));
    }

    @Test
    public void testNonStringKeyBehaviour() {
        CaseInsensitiveMap<Integer, String> map = new CaseInsensitiveMap<>();
        map.put(42, "Answer");
        assertEquals("Answer", map.get(42));
        assertFalse(map.containsKey(43));
        map.remove(42);
        assertNull(map.get(42));
    }

    @Test
    public void testContainsKeyAndRemoveWithString() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("AbC", 10);
        assertTrue(map.containsKey("abc"));
        assertTrue(map.containsKey("ABC"));
        assertEquals(Integer.valueOf(10), map.remove("aBc"));
        assertFalse(map.containsKey("abc"));
    }

    @Test
    public void testKeySetIteratorAndToArray() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("First", "1");
        map.put("Second", "2");
        List<String> iterated = new ArrayList<>();
        for (String k : map.keySet()) {
            iterated.add(k);
        }
        assertEquals(2, iterated.size());
        assertTrue(iterated.contains("First"));
        assertTrue(iterated.contains("Second"));

        String[] array = map.keySet().toArray(new String[0]);
        assertEquals(2, array.length);
        assertTrue(array[0].equals("First") || array[0].equals("Second"));
    }

    @Test
    public void testKeySetRetainAll() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        List<String> keep = new ArrayList<>();
        keep.add("a"); // different case, should be retained
        keep.add("c");
        assertTrue(map.keySet().retainAll(keep));
        assertEquals(2, map.size());
        assertTrue(map.containsKey("A"));
        assertTrue(map.containsKey("C"));
        assertFalse(map.containsKey("B"));
    }

    @Test
    public void testEntrySetOperations() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("One", "1");
        map.put("Two", "2");

        // contains
        Map.Entry<String, String> entry = new AbstractMap.SimpleEntry<>("one", "1");
        assertTrue(map.entrySet().contains(entry));

        // iterator returns CaseInsensitiveEntry with original key
        boolean foundOriginal = false;
        for (Map.Entry<String, String> e : map.entrySet()) {
            if (e.getKey().equals("One") && e.getValue().equals("1")) {
                foundOriginal = true;
            }
        }
        assertTrue(foundOriginal);

        // remove via entrySet
        assertTrue(map.entrySet().remove(entry));
        assertFalse(map.containsKey("One"));
        assertEquals(1, map.size());

        // retainAll
        map.put("Three", "3");
        map.put("Four", "4");
        List<Map.Entry<String, String>> retain = new ArrayList<>();
        retain.add(new AbstractMap.SimpleEntry<>("four", "4"));
        retain.add(new AbstractMap.SimpleEntry<>("three", "3"));
        assertTrue(map.entrySet().retainAll(retain));
        assertEquals(2, map.size());
        assertTrue(map.containsKey("Four"));
        assertTrue(map.containsKey("Three"));
    }

    @Test
    public void testEqualsAndHashCodeBehaviour() {
        CaseInsensitiveMap<String, Integer> map1 = new CaseInsensitiveMap<>();
        map1.put("Alpha", 1);
        map1.put("Beta", 2);

        CaseInsensitiveMap<String, Integer> map2 = new CaseInsensitiveMap<>();
        map2.put("alpha", 1);
        map2.put("BETA", 2);

        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));
        assertEquals(map1.hashCode(), map2.hashCode());

        map2.put("Gamma", 3);
        assertFalse(map1.equals(map2));
    }

    @Test
    public void testComputeIfAbsentAndKeyTransparency() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        final List<String> capturedKey = new ArrayList<>();
        Function<String, String> mapping = k -> {
            capturedKey.add(k);
            return "computed";
        };
        String result = map.computeIfAbsent("TeStKey", mapping);
        assertEquals("computed", result);
        assertEquals("TeStKey", capturedKey.get(0)); // original case passed
        assertEquals("computed", map.get("testkey"));
    }

    @Test
    public void testComputeIfPresentAndKeyTransparency() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Hello", "World");
        final List<String> capturedKey = new ArrayList<>();
        BiFunction<String, String, String> remap = (k, v) -> {
            capturedKey.add(k);
            return k + "_" + v;
        };
        String result = map.computeIfPresent("heLLo", remap);
        assertEquals("heLLo_World", result);
        assertEquals("heLLo", capturedKey.get(0));
        assertEquals("heLLo_World", map.get("HELLO"));
    }

    @Test
    public void testComputeAndKeyTransparency() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("X", "1");
        BiFunction<String, String, String> func = (k, v) -> k + ":" + v;
        String result = map.compute("x", func);
        assertEquals("X:1", result);
        assertEquals("X:1", map.get("X"));
    }

    @Test
    public void testMergeBehaviour() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "A");
        map.merge("kEy", "B", (oldV, newV) -> oldV + newV);
        assertEquals("AB", map.get("KEY"));
        // merge when absent
        map.merge("NewKey", "C", (oldV, newV) -> oldV + newV);
        assertEquals("C", map.get("newkey"));
    }

    @Test
    public void testPutIfAbsentAndReplaceOperations() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        assertEquals("First", map.putIfAbsent("Key", "First"));
        assertNull(map.putIfAbsent("key", "Second"));
        assertEquals("First", map.get("KEY"));

        // replace(K, old, new)
        assertTrue(map.replace("KEY", "First", "Updated"));
        assertEquals("Updated", map.get("key"));
        assertFalse(map.replace("key", "First", "NoChange"));

        // replace(K, value)
        assertEquals("Updated", map.replace("key", "Again"));
        assertEquals("Again", map.get("KEY"));
    }

    @Test
    public void testReplaceAllAndForEachKeyTransparency() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        final List<String> keysSeen = new ArrayList<>();
        map.forEach((k, v) -> keysSeen.add(k));
        assertTrue(keysSeen.contains("One"));
        assertTrue(keysSeen.contains("Two"));

        map.replaceAll((k, v) -> v * 10);
        assertEquals(Integer.valueOf(10), map.get("ONE"));
        assertEquals(Integer.valueOf(20), map.get("two"));
    }

    @Test
    public void testRemoveObjectAndValue() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Alpha", "A");
        assertTrue(map.remove("ALPHA", "A"));
        assertFalse(map.remove("Alpha", "A")); // already removed
        assertFalse(map.remove("Beta", "B"));
    }

    @Test
    public void testWrappedMapTypePreservation() {
        TreeMap<String, Integer> source = new TreeMap<>();
        source.put("One", 1);
        source.put("Two", 2);
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>(source);
        assertTrue(map.getWrappedMap() instanceof TreeMap);
    }

    @Test
    public void testCacheReplacementDoesNotBreakFunctionality() {
        LRUCache<String, CaseInsensitiveString> newCache = new LRUCache<>(10);
        CaseInsensitiveMap.replaceCache(newCache);
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("CacheKey", "value");
        assertEquals("value", map.get("cachekey"));
        // Ensure the cache is being used (size should be 1 after insertion)
        assertEquals(1, newCache.size());
    }

    @Test
    public void testSetMaxCacheLengthStringBehaviour() {
        // set a low cache length so a long string will bypass cache
        CaseInsensitiveMap.setMaxCacheLengthString(5);
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        String longKey = "ABCDEFGHIJ"; // length 10 > 5
        map.put(longKey, "long");
        assertEquals("long", map.get("abcdefghij"));
        // Reset to default for other tests
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    @Test(expected = NullPointerException.class)
    public void testNullStringKeyThrowsExceptionOnPut() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put(null, "value"); // should throw NPE because newCIString requires non‑null
    }

    @Test
    public void testReplaceRegistryInvalidDuplicate() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> badRegistry = new ArrayList<>();
        badRegistry.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>(size)));
        badRegistry.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>(size)));
        try {
            CaseInsensitiveMap.replaceRegistry(badRegistry);
            fail("Expected IllegalArgumentException due to duplicate registry entry");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testEntrySetToArrayPreservesOriginalKey() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("OrigKey", "val");
        Object[] array = map.entrySet().toArray();
        assertEquals(1, array.length);
        CaseInsensitiveEntry entry = (CaseInsensitiveEntry) array[0];
        assertEquals("OrigKey", entry.getKey());
        assertEquals("val", entry.getValue());
    }

    @Test
    public void testKeySetRemoveReflectsMapChange() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("RemoveMe", "x");
        boolean removed = map.keySet().remove("removeme");
        assertTrue(removed);
        assertFalse(map.containsKey("RemoveMe"));
    }
}
