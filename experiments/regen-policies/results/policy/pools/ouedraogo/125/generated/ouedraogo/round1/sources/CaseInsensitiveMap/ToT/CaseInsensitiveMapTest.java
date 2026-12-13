package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveEntry;
import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveString;
import com.cedarsoftware.util.CaseInsensitiveMap;
import com.cedarsoftware.util.LRUCache;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.Assert.*;

public class CaseInsensitiveMapTest {

    /*** Basic put/get with case‑insensitive String keys ***/
    @Test
    public void testPutAndGetCaseInsensitive() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        assertEquals(Integer.valueOf(1), map.get("keyone"));
        assertEquals(Integer.valueOf(1), map.get("KEYONE"));
        assertTrue(map.containsKey("kEyOnE"));
        assertEquals(1, map.size());
    }

    /*** Non‑String keys should behave like a normal map ***/
    @Test
    public void testNonStringKey() {
        CaseInsensitiveMap<Integer, String> map = new CaseInsensitiveMap<>();
        map.put(42, "Answer");
        assertEquals("Answer", map.get(42));
        assertTrue(map.containsKey(42));
        assertNull(map.get(43));
    }

    /*** Removal works case‑insensitively for String keys ***/
    @Test
    public void testRemoveCaseInsensitive() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("RemoveMe", "value");
        assertEquals("value", map.remove("removeme"));
        assertFalse(map.containsKey("REMOVEME"));
        assertTrue(map.isEmpty());
    }

    /*** keySet iterator returns original String case ***/
    @Test
    public void testKeySetOriginalString() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("OriginalCase", "v");
        map.put("another", "v2");

        List<String> keys = new ArrayList<>();
        for (String k : map.keySet()) {
            keys.add(k);
        }

        assertTrue(keys.contains("OriginalCase"));
        assertTrue(keys.contains("another"));
        // ensure the stored key is not the lower‑cased version
        assertFalse(keys.contains("originalcase"));
    }

    /*** entrySet entries expose original String keys ***/
    @Test
    public void testEntrySetOriginalKey() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("FooBar", 10);
        map.put("Baz", 20);

        for (Map.Entry<String, Integer> e : map.entrySet()) {
            if (e.getKey().equals("FooBar")) {
                assertEquals(Integer.valueOf(10), e.getValue());
                // verify that the underlying key is a CaseInsensitiveString
                assertTrue(e instanceof CaseInsensitiveEntry);
                CaseInsensitiveEntry cie = (CaseInsensitiveEntry) e;
                assertTrue(cie.getOriginalKey() instanceof CaseInsensitiveString);
            }
        }
    }

    /*** equals should be case‑insensitive for String keys ***/
    @Test
    public void testEqualsCaseInsensitive() {
        Map<String, String> source = new HashMap<>();
        source.put("One", "1");
        source.put("Two", "2");

        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>(source);
        Map<String, String> regular = new HashMap<>();
        regular.put("one", "1");
        regular.put("TWO", "2");

        assertTrue(ciMap.equals(regular));
        assertTrue(regular.equals(ciMap));
    }

    /*** computeIfAbsent works with case‑insensitive String keys ***/
    @Test
    public void testComputeIfAbsent() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.computeIfAbsent("Abc", k -> 5);
        assertEquals(Integer.valueOf(5), map.get("aBc"));

        // second call should not invoke the function
        map.computeIfAbsent("ABC", k -> { fail("Function should not be called"); return 10; });
        assertEquals(Integer.valueOf(5), map.get("abc"));
    }

    /*** merge respects case‑insensitivity ***/
    @Test
    public void testMerge() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "first");
        map.merge("kEy", "second", (oldV, newV) -> oldV + "+" + newV);
        assertEquals("first+second", map.get("KEY"));
    }

    /*** replaceAll receives original keys ***/
    @Test
    public void testReplaceAll() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        map.replaceAll((k, v) -> k.length() + v);
        assertEquals(Integer.valueOf(4), map.get("ONE")); // "One".length()=3 +1 =4
        assertEquals(Integer.valueOf(5), map.get("two")); // "Two".length()=3 +2 =5
    }

    /*** putIfAbsent is case‑insensitive ***/
    @Test
    public void testPutIfAbsent() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.putIfAbsent("Key", "first");
        map.putIfAbsent("kEy", "second");
        assertEquals("first", map.get("KEY"));
    }

    /*** remove(key,value) works case‑insensitively ***/
    @Test
    public void testRemoveKeyValue() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Test", "value");
        assertTrue(map.remove("tEsT", "value"));
        assertFalse(map.remove("test", "value"));
    }

    /*** replace(key,old,new) works case‑insensitively ***/
    @Test
    public void testReplaceKeyOldNew() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Alpha", "A");
        assertTrue(map.replace("ALPHA", "A", "B"));
        assertEquals("B", map.get("alpha"));
        assertFalse(map.replace("Alpha", "A", "C"));
    }

    /*** forEach provides original String keys ***/
    @Test
    public void testForEachOriginalKey() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "1");
        map.put("KeyTwo", "2");

        final List<String> observedKeys = new ArrayList<>();
        map.forEach((k, v) -> observedKeys.add(k));

        assertTrue(observedKeys.contains("KeyOne"));
        assertTrue(observedKeys.contains("KeyTwo"));
        assertFalse(observedKeys.contains("keyone"));
    }

    /*** replaceCache with null throws NPE ***/
    @Test(expected = NullPointerException.class)
    public void testReplaceCacheNull() {
        CaseInsensitiveMap.replaceCache(null);
    }

    /*** setMaxCacheLengthString rejects values < 10 ***/
    @Test(expected = IllegalArgumentException.class)
    public void testSetMaxCacheLengthStringTooSmall() {
        CaseInsensitiveMap.setMaxCacheLengthString(5);
    }

    /*** replaceRegistry rejects duplicate classes ***/
    @Test(expected = IllegalArgumentException.class)
    public void testReplaceRegistryDuplicateClass() {
        List<Map.Entry<Class<?>, java.util.function.Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        list.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>()));
        // duplicate HashMap entry
        list.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>(size)));
        CaseInsensitiveMap.replaceRegistry(list);
    }

    /*** replaceRegistry rejects incorrect ordering (supertype before subtype) ***/
    @Test(expected = IllegalStateException.class)
    public void testReplaceRegistryWrongOrder() {
        List<Map.Entry<Class<?>, java.util.function.Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        // Supertype (Map) before sub‑type (HashMap) – should trigger order validation
        list.add(new AbstractMap.SimpleEntry<>(Map.class, size -> new HashMap<>()));
        list.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>(size)));
        CaseInsensitiveMap.replaceRegistry(list);
    }

    /*** replaceRegistry rejects IdentityHashMap (unsupported) ***/
    @Test(expected = IllegalStateException.class)
    public void testReplaceRegistryUnsupportedIdentityHashMap() {
        List<Map.Entry<Class<?>, java.util.function.Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        list.add(new AbstractMap.SimpleEntry<>(IdentityHashMap.class, size -> new IdentityHashMap<>()));
        // add a valid entry after to ensure validation runs through the list
        list.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>()));
        CaseInsensitiveMap.replaceRegistry(list);
    }

    /*** constructor that copies from source map selects correct backing type ***/
    @Test
    public void testDetermineBackingMapSelection() {
        // Source is a TreeMap – expect backing map also to be a TreeMap
        TreeMap<String, Integer> source = new TreeMap<>();
        source.put("a", 1);
        source.put("B", 2);
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>(source);
        assertTrue(ciMap.getWrappedMap() instanceof TreeMap);
        // verify case‑insensitivity
        assertEquals(Integer.valueOf(1), ciMap.get("A"));
        assertEquals(Integer.valueOf(2), ciMap.get("b"));
    }

    /*** default constructor uses LinkedHashMap ***/
    @Test
    public void testDefaultConstructorBackingMap() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        assertTrue(map.getWrappedMap() instanceof LinkedHashMap);
    }

    /*** copy constructor throws when destination map is not empty ***/
    @Test(expected = IllegalArgumentException.class)
    public void testCopyConstructorDestinationNotEmpty() {
        Map<String, String> source = new HashMap<>();
        source.put("x", "1");
        Map<String, String> dest = new HashMap<>();
        dest.put("y", "2"); // make dest non‑empty
        new CaseInsensitiveMap<>(source, dest);
    }

    /*** computeIfPresent respects case‑insensitivity ***/
    @Test
    public void testComputeIfPresent() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Num", 10);
        map.computeIfPresent("nUm", (k, v) -> v + 5);
        assertEquals(Integer.valueOf(15), map.get("NUM"));
    }

    /*** test that long strings bypass cache (no exception, just new instance) ***/
    @Test
    public void testLongStringBypassesCache() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 150; i++) sb.append('a');
        String longStr = sb.toString();

        map.put(longStr, "value");
        // retrieval should work regardless of cache handling
        assertEquals("value", map.get(longStr.toUpperCase()));
    }

    /*** verify that replaceCache swaps the underlying cache without breaking map functionality ***/
    @Test
    public void testReplaceCacheSwapsSuccessfully() {
        // original cache
        LRUCache<String, CaseInsensitiveString> newCache = new LRUCache<>(10);
        CaseInsensitiveMap.replaceCache(newCache);

        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("CacheTest", 123);
        assertEquals(Integer.valueOf(123), map.get("cachetest"));
        // after replacement, map should still work
        LRUCache<String, CaseInsensitiveString> anotherCache = new LRUCache<>(5);
        CaseInsensitiveMap.replaceCache(anotherCache);
        assertEquals(Integer.valueOf(123), map.get("CACHETEST"));
    }

    /*** test that retainAll on keySet works case‑insensitively ***/
    @Test
    public void testKeySetRetainAll() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        map.put("Three", 3);

        List<String> keep = new ArrayList<>();
        keep.add("two");
        keep.add("THREE");

        assertTrue(map.keySet().retainAll(keep));
        assertEquals(2, map.size());
        assertTrue(map.containsKey("Two"));
        assertTrue(map.containsKey("Three"));
        assertFalse(map.containsKey("One"));
    }

    /*** test entrySet removeAll removes correct entries ***/
    @Test
    public void testEntrySetRemoveAll() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("A", "a");
        map.put("B", "b");
        map.put("C", "c");

        List<Map.Entry<String, String>> toRemove = new ArrayList<>();
        toRemove.add(new AbstractMap.SimpleEntry<>("a", "a")); // case‑different key
        toRemove.add(new AbstractMap.SimpleEntry<>("B", "b"));

        assertTrue(map.entrySet().removeAll(toRemove));
        assertEquals(1, map.size());
        assertTrue(map.containsKey("C"));
        assertFalse(map.containsKey("A"));
        assertFalse(map.containsKey("B"));
    }
}
