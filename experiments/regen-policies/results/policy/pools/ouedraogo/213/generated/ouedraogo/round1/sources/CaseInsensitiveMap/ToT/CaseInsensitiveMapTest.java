package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveEntry;
import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveString;
import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.LRUCache.StrategyType;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveMapTest {

    /*** Basic put/get with case‑insensitive String keys ***/
    @Test
    public void testPutAndGetCaseInsensitiveStringKeys() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "Value1");
        map.put("KeyTwo", "Value2");

        // Different cases should retrieve the same values
        assertEquals("Value1", map.get("keyone"));
        assertEquals("Value1", map.get("KEYONE"));
        assertEquals("Value2", map.get("keytwo"));
        assertEquals("Value2", map.get("KEYTWO"));

        // Underlying map should contain CaseInsensitiveString instances
        for (Object key : map.getWrappedMap().keySet()) {
            assertTrue("Underlying key must be CaseInsensitiveString", key instanceof CaseInsensitiveString);
        }
    }

    /*** keySet must return the original case of the keys ***/
    @Test
    public void testKeySetOriginalCasePreserved() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("AbC", 1);
        map.put("dEf", 2);

        Set<String> keys = map.keySet();
        assertTrue(keys.contains("AbC"));
        assertTrue(keys.contains("dEf"));
        // The set should not contain a different case representation
        assertFalse(keys.contains("abc"));
        assertFalse(keys.contains("DEF"));
    }

    /*** entrySet entries must expose original key strings ***/
    @Test
    public void testEntrySetOriginalKey() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("FooBar", "baz");

        Set<Map.Entry<String, String>> entries = map.entrySet();
        assertEquals(1, entries.size());

        Map.Entry<String, String> entry = entries.iterator().next();
        assertEquals("FooBar", entry.getKey());
        assertEquals("baz", entry.getValue());

        // Verify that the entry is a CaseInsensitiveEntry and its original key is a CaseInsensitiveString
        assertTrue(entry instanceof CaseInsensitiveEntry);
        CaseInsensitiveEntry cie = (CaseInsensitiveEntry) entry;
        assertTrue(cie.getOriginalKey() instanceof CaseInsensitiveString);
    }

    /*** Non‑String keys must behave like a normal map ***/
    @Test
    public void testNonStringKeyBehaviour() {
        CaseInsensitiveMap<Integer, String> map = new CaseInsensitiveMap<>();
        map.put(42, "Answer");
        assertEquals("Answer", map.get(42));
        assertTrue(map.containsKey(42));
        assertFalse(map.containsKey("42")); // different type, should be false
    }

    /*** containsKey must be case‑insensitive for String keys ***/
    @Test
    public void testContainsKeyCaseInsensitive() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("MiXeD", "value");
        assertTrue(map.containsKey("mixed"));
        assertTrue(map.containsKey("MIXED"));
        assertTrue(map.containsKey("MiXeD"));
    }

    /*** remove must be case‑insensitive for String keys ***/
    @Test
    public void testRemoveCaseInsensitive() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("ToRemove", "x");
        assertEquals("x", map.remove("toremove"));
        assertNull(map.get("TOREMOVE"));
        assertTrue(map.isEmpty());
    }

    /*** computeIfAbsent must receive the original key string ***/
    @Test
    public void testComputeIfAbsentKeyUnwrapped() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        final List<String> seenKeys = new ArrayList<>();

        map.computeIfAbsent("TeSt", k -> {
            seenKeys.add(k); // k should be the original case "TeSt"
            return 123;
        });

        assertEquals(Collections.singletonList("TeSt"), seenKeys);
        assertEquals(Integer.valueOf(123), map.get("test"));
    }

    /*** computeIfPresent must receive the original key string ***/
    @Test
    public void testComputeIfPresentKeyUnwrapped() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 10);
        final List<String> seenKeys = new ArrayList<>();

        map.computeIfPresent("kEy", (k, v) -> {
            seenKeys.add(k); // should be "Key" (original case stored)
            return v + 5;
        });

        assertEquals(Collections.singletonList("Key"), seenKeys);
        assertEquals(Integer.valueOf(15), map.get("KEY"));
    }

    /*** merge must combine values correctly ***/
    @Test
    public void testMergeValues() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("alpha", "A");
        map.merge("ALPHA", "B", (oldV, newV) -> oldV + newV);
        assertEquals("AB", map.get("Alpha"));
    }

    /*** putIfAbsent respects case‑insensitivity ***/
    @Test
    public void testPutIfAbsentCaseInsensitive() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Hello", "World");
        String previous = map.putIfAbsent("hello", "NewWorld");
        assertEquals("World", previous);
        assertEquals("World", map.get("HELLO"));
    }

    /*** replaceAll must receive original keys ***/
    @Test
    public void testReplaceAllKeyUnwrapped() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        final List<String> keysSeen = new ArrayList<>();

        map.replaceAll((k, v) -> {
            keysSeen.add(k);
            return v * 10;
        });

        assertThat(keysSeen, containsInAnyOrder("One", "Two"));
        assertEquals(Integer.valueOf(10), map.get("one"));
        assertEquals(Integer.valueOf(20), map.get("TWO"));
    }

    /*** forEach must expose original keys ***/
    @Test
    public void testForEachKeyUnwrapped() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("A", "a");
        map.put("B", "b");
        final List<String> keys = new ArrayList<>();
        final List<String> values = new ArrayList<>();

        map.forEach((k, v) -> {
            keys.add(k);
            values.add(v);
        });

        assertThat(keys, containsInAnyOrder("A", "B"));
        assertThat(values, containsInAnyOrder("a", "b"));
    }

    /*** toArray on keySet returns original case keys ***/
    @Test
    public void testKeySetToArrayPreservesOriginalCase() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("First", 1);
        map.put("Second", 2);
        String[] array = map.keySet().toArray(new String[0]);
        assertThat(array, arrayContainingInAnyOrder("First", "Second"));
    }

    /*** Creating a map from IdentityHashMap must throw IllegalArgumentException ***/
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsIdentityHashMap() {
        Map<String, String> source = new IdentityHashMap<>();
        source.put("a", "b");
        new CaseInsensitiveMap<>(source);
    }

    /*** replaceRegistry must reject duplicate classes ***/
    @Test(expected = IllegalArgumentException.class)
    public void testReplaceRegistryDuplicateClass() {
        List<Map.Entry<Class<?>, java.util.function.Function<Integer, ? extends Map<?, ?>>>> badList = new ArrayList<>();
        badList.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>()));
        // Duplicate entry for HashMap
        badList.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>()));
        CaseInsensitiveMap.replaceRegistry(badList);
    }

    /*** replaceRegistry must reject incorrect ordering (supertype before subtype) ***/
    @Test(expected = IllegalStateException.class)
    public void testReplaceRegistryIncorrectOrder() {
        List<Map.Entry<Class<?>, java.util.function.Function<Integer, ? extends Map<?, ?>>>> badList = new ArrayList<>();
        // Wrong order: Map (very general) before HashMap (more specific)
        badList.add(new AbstractMap.SimpleEntry<>(Map.class, size -> new LinkedHashMap<>()));
        badList.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>()));
        CaseInsensitiveMap.replaceRegistry(badList);
    }

    /*** setMaxCacheLengthString must reject values less than 10 ***/
    @Test(expected = IllegalArgumentException.class)
    public void testSetMaxCacheLengthStringTooSmall() {
        CaseInsensitiveMap.setMaxCacheLengthString(5);
    }

    /*** replaceCache must reject null argument ***/
    @Test(expected = NullPointerException.class)
    public void testReplaceCacheNull() {
        CaseInsensitiveMap.replaceCache(null);
    }

    /*** verify that replaceCache swaps the static cache without breaking existing keys ***/
    @Test
    public void testReplaceCacheWorks() {
        // Populate with a known cached value
        CaseInsensitiveString cis1 = CaseInsensitiveString.of("cached");
        // Replace the cache with a fresh one
        LRUCache<String, CaseInsensitiveString> newCache = new LRUCache<>(10, StrategyType.THREADED);
        CaseInsensitiveMap.replaceCache(newCache);
        // New cache should now return a different instance for the same string
        CaseInsensitiveString cis2 = CaseInsensitiveString.of("cached");
        assertNotSame(cis1, cis2);
        // Existing instance (cis1) remains functional
        assertTrue(cis1.equals("CACHED"));
    }

    /*** verify that keySet.remove works case‑insensitively ***/
    @Test
    public void testKeySetRemoveCaseInsensitive() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("RemoveMe", "x");
        assertTrue(map.keySet().remove("removeme"));
        assertFalse(map.containsKey("RemoveMe"));
    }

    /*** verify retainAll on keySet removes only specified keys ***/
    @Test
    public void testKeySetRetainAll() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        List<String> toKeep = new ArrayList<>();
        toKeep.add("b"); // different case
        map.keySet().retainAll(toKeep);
        assertEquals(1, map.size());
        assertTrue(map.containsKey("B"));
        assertFalse(map.containsKey("A"));
        assertFalse(map.containsKey("C"));
    }

    /*** verify entrySet.remove removes the correct entry ***/
    @Test
    public void testEntrySetRemove() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "value");
        Map.Entry<String, String> dummy = new AbstractMap.SimpleEntry<>("key", "value");
        assertTrue(map.entrySet().remove(dummy));
        assertTrue(map.isEmpty());
    }

    /*** verify entrySet.retainAll keeps only matching entries ***/
    @Test
    public void testEntrySetRetainAll() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        map.put("Three", 3);
        List<Map.Entry<String, Integer>> keep = new ArrayList<>();
        keep.add(new AbstractMap.SimpleEntry<>("two", 2));
        keep.add(new AbstractMap.SimpleEntry<>("THREE", 3));
        map.entrySet().retainAll(keep);
        assertEquals(2, map.size());
        assertTrue(map.containsKey("Two"));
        assertTrue(map.containsKey("Three"));
        assertFalse(map.containsKey("One"));
    }

    /*** verify that equals works case‑insensitively for String keys ***/
    @Test
    public void testEqualsCaseInsensitive() {
        CaseInsensitiveMap<String, String> map1 = new CaseInsensitiveMap<>();
        map1.put("Key", "Val");
        CaseInsensitiveMap<String, String> map2 = new CaseInsensitiveMap<>();
        map2.put("key", "Val");
        assertTrue(map1.equals(map2));
        // Different value should break equality
        map2.put("KEY", "Other");
        assertFalse(map1.equals(map2));
    }

    /*** verify that hashCode of keySet matches sum of underlying key hashCodes ***/
    @Test
    public void testKeySetHashCode() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Alpha", 1);
        map.put("Beta", 2);
        int expected = 0;
        for (Object key : map.getWrappedMap().keySet()) {
            expected += key.hashCode(); // underlying keys are CaseInsensitiveString
        }
        assertEquals(expected, map.keySet().hashCode());
    }
}
