package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveEntry;
import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveString;
import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.LRUCache.StrategyType;
import org.junit.Test;

import java.util.*;
import java.util.function.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveMapTest {

    /* -------------------------------------------------
     *  Public static methods of CaseInsensitiveMap
     * ------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testReplaceRegistry_NullList() {
        CaseInsensitiveMap.replaceRegistry(null);
    }

    @Test(expected = NullPointerException.class)
    public void testReplaceRegistry_NullEntryInList() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        list.add(null);
        CaseInsensitiveMap.replaceRegistry(list);
    }

    @Test(expected = NullPointerException.class)
    public void testReplaceRegistry_NullKeyInEntry() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        list.add(new AbstractMap.SimpleEntry<>(null, size -> new HashMap<>()));
        CaseInsensitiveMap.replaceRegistry(list);
    }

    @Test(expected = NullPointerException.class)
    public void testReplaceRegistry_NullValueInEntry() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        list.add(new AbstractMap.SimpleEntry<>(HashMap.class, null));
        CaseInsensitiveMap.replaceRegistry(list);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testReplaceRegistry_DuplicateClass() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        list.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>()));
        list.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>()));
        CaseInsensitiveMap.replaceRegistry(list);
    }

    @Test(expected = IllegalStateException.class)
    public void testReplaceRegistry_IdentityHashMapNotAllowed() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        list.add(new AbstractMap.SimpleEntry<>(IdentityHashMap.class, size -> new IdentityHashMap<>()));
        // add a valid entry after it to trigger ordering validation
        list.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>()));
        CaseInsensitiveMap.replaceRegistry(list);
    }

    @Test(expected = NullPointerException.class)
    public void testReplaceCache_Null() {
        CaseInsensitiveMap.replaceCache(null);
    }

    @Test
    public void testReplaceCache_ValidCache() {
        LRUCache<String, CaseInsensitiveString> cache = new LRUCache<>(10, StrategyType.THREADED);
        CaseInsensitiveMap.replaceCache(cache);
        // No public accessor to verify, just ensure no exception is thrown
    }

    @Test
    public void testSetMaxCacheLengthString_Valid() {
        CaseInsensitiveMap.setMaxCacheLengthString(20);
        // No direct getter – just ensure no exception
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetMaxCacheLengthString_Invalid() {
        CaseInsensitiveMap.setMaxCacheLengthString(5);
    }

    /* -------------------------------------------------
     *  Constructors and basic map behaviour
     * ------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testConstructor_NegativeInitialCapacity() {
        new CaseInsensitiveMap<>(-1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructor_NegativeLoadFactor() {
        new CaseInsensitiveMap<>(10, -0.5f);
    }

    @Test
    public void testPutGetCaseInsensitive() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "Value1");
        assertEquals("Value1", map.get("keyone"));
        assertEquals("Value1", map.get("KEYONE"));
        assertTrue(map.containsKey("KeYOnE"));
    }

    @Test
    public void testRemoveCaseInsensitive() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("RemoveMe", "X");
        assertEquals("X", map.remove("removeme"));
        assertNull(map.get("REMOVEme"));
    }

    @Test
    public void testKeySetIteratesOriginalCase() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("AbC", 1);
        map.put("dEf", 2);
        Set<String> keys = map.keySet();
        List<String> keyList = new ArrayList<>(keys);
        assertThat(keyList, containsInAnyOrder("AbC", "dEf"));
    }

    @Test
    public void testEntrySetProvidesOriginalKey() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("FooBar", 42);
        Set<Map.Entry<String, Integer>> entries = map.entrySet();
        assertEquals(1, entries.size());
        Map.Entry<String, Integer> e = entries.iterator().next();
        assertEquals("FooBar", e.getKey());
        assertEquals(Integer.valueOf(42), e.getValue());
    }

    @Test
    public void testEqualsCaseInsensitive() {
        CaseInsensitiveMap<String, String> m1 = new CaseInsensitiveMap<>();
        CaseInsensitiveMap<String, String> m2 = new CaseInsensitiveMap<>();
        m1.put("Key", "Val");
        m2.put("key", "Val");
        assertTrue(m1.equals(m2));
        assertTrue(m2.equals(m1));
    }

    @Test
    public void testCopyFromCaseInsensitiveMapDoesNotDoubleWrap() {
        CaseInsensitiveMap<String, String> source = new CaseInsensitiveMap<>();
        source.put("Original", "V");
        CaseInsensitiveMap<String, String> copy = new CaseInsensitiveMap<>(source);
        // The internal map should contain a CaseInsensitiveString, not a raw String
        Object internalKey = copy.getWrappedMap().keySet().iterator().next();
        assertTrue(internalKey instanceof CaseInsensitiveString);
        // Getting via normal API should still return the original key string
        assertTrue(copy.keySet().contains("Original"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructor_SourceIdentityHashMapNotAllowed() {
        Map<String, String> identityMap = new IdentityHashMap<>();
        identityMap.put("a", "b");
        new CaseInsensitiveMap<>(identityMap);
    }

    /* -------------------------------------------------
     *  Map mutation methods with key‑unwrapping checks
     * ------------------------------------------------- */

    @Test
    public void testComputeIfAbsent_UnwrapsKey() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.computeIfAbsent("TeSt", k -> {
            assertEquals("TeSt", k); // key passed to function is original case
            return "computed";
        });
        assertEquals("computed", map.get("test"));
    }

    @Test
    public void testComputeIfPresent_UnwrapsKey() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Num", 10);
        map.computeIfPresent("nUm", (k, v) -> {
            assertEquals("nUm", k);
            return v + 5;
        });
        assertEquals(Integer.valueOf(15), map.get("NUM"));
    }

    @Test
    public void testCompute_UnwrapsKey() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "A");
        map.compute("kEy", (k, v) -> {
            assertEquals("kEy", k);
            return v + "B";
        });
        assertEquals("AB", map.get("KEY"));
    }

    @Test
    public void testMerge_ValuesCombined() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("cnt", 1);
        map.merge("CNT", 2, Integer::sum);
        assertEquals(Integer.valueOf(3), map.get("cnt"));
    }

    @Test
    public void testPutIfAbsent() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.putIfAbsent("Alpha", "first");
        assertEquals("first", map.get("ALPHA"));
        map.putIfAbsent("ALPHA", "second");
        assertEquals("first", map.get("alpha")); // unchanged
    }

    @Test
    public void testRemoveKeyValue() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("k", "v");
        assertTrue(map.remove("K", "v"));
        assertFalse(map.containsKey("k"));
        map.put("x", "y");
        assertFalse(map.remove("X", "wrong"));
    }

    @Test
    public void testReplaceThreeArg() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("r", "old");
        assertTrue(map.replace("R", "old", "new"));
        assertEquals("new", map.get("r"));
        assertFalse(map.replace("r", "old", "new2"));
    }

    @Test
    public void testReplaceOneArg() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("p", "first");
        assertEquals("first", map.replace("P", "second"));
        assertEquals("second", map.get("p"));
    }

    @Test
    public void testForEach_UnwrapsKey() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        List<String> seenKeys = new ArrayList<>();
        map.forEach((k, v) -> {
            seenKeys.add(k);
            assertTrue(k instanceof String);
        });
        assertThat(seenKeys, containsInAnyOrder("One", "Two"));
    }

    @Test
    public void testReplaceAll_UnwrapsKey() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("a", 1);
        map.put("B", 2);
        map.replaceAll((k, v) -> {
            assertTrue(k instanceof String);
            return v * 10;
        });
        assertEquals(Integer.valueOf(10), map.get("A"));
        assertEquals(Integer.valueOf(20), map.get("b"));
    }

    /* -------------------------------------------------
     *  CaseInsensitiveEntry behaviour
     * ------------------------------------------------- */

    @Test
    public void testCaseInsensitiveEntryKeyOriginal() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyX", "val");
        Map.Entry<String, String> raw = map.entrySet().iterator().next();
        assertTrue(raw instanceof CaseInsensitiveEntry);
        CaseInsensitiveEntry entry = (CaseInsensitiveEntry) raw;
        assertEquals("KeyX", entry.getKey()); // original case
        assertEquals("KeyX", entry.getOriginalKey().toString());
    }

    @Test
    public void testCaseInsensitiveEntrySetValue() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("k", "v1");
        CaseInsensitiveEntry entry = (CaseInsensitiveEntry) map.entrySet().iterator().next();
        entry.setValue("v2");
        assertEquals("v2", map.get("K"));
    }

    @Test
    public void testCaseInsensitiveEntryEquality() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("same", "val");
        CaseInsensitiveEntry e1 = (CaseInsensitiveEntry) map.entrySet().iterator().next();
        CaseInsensitiveEntry e2 = new CaseInsensitiveEntry(new AbstractMap.SimpleEntry<>("same", "val"));
        assertTrue(e1.equals(e2));
        assertEquals(e1.hashCode(), e2.hashCode());
    }

    /* -------------------------------------------------
     *  CaseInsensitiveString edge cases
     * ------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testCaseInsensitiveStringOf_Null() {
        CaseInsensitiveString.of(null);
    }

    @Test
    public void testCaseInsensitiveStringLongStringNotCached() {
        // Set cache length very small to force non‑caching
        CaseInsensitiveMap.setMaxCacheLengthString(10);
        String longStr = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"; // length > 10
        CaseInsensitiveString cis = CaseInsensitiveString.of(longStr);
        assertEquals(longStr, cis.toString());
        // Equality should still work case‑insensitively
        assertTrue(cis.equals("abcdefghijklmnopqrstuvwxyz"));
    }

    @Test
    public void testCaseInsensitiveStringCharSequenceMethods() {
        CaseInsensitiveString cis = CaseInsensitiveString.of("Hello");
        assertEquals(5, cis.length());
        assertEquals('e', cis.charAt(1));
        assertEquals("ell", cis.subSequence(1, 4).toString());
        assertTrue(cis.contains("EL"));
    }
}
