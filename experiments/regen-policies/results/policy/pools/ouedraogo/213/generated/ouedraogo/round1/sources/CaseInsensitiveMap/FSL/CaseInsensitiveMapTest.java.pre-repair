package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveEntry;
import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveString;
import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.LRUCache.StrategyType;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.Set;
import java.util.List;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveMapTest {

    // ------------------------------------------------------------------------
    // Helper utilities
    // ------------------------------------------------------------------------
    private static Class<?> getWrappedMapClass(CaseInsensitiveMap<?, ?> cim) {
        return cim.getWrappedMap().getClass();
    }

    // ------------------------------------------------------------------------
    // Constructor tests
    // ------------------------------------------------------------------------
    @Test
    public void testDefaultConstructorCreatesLinkedHashMap() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        assertEquals(LinkedHashMap.class, getWrappedMapClass(map));
        assertTrue(map.isEmpty());
    }

    @Test
    public void testCapacityConstructorCreatesLinkedHashMapWithCapacity() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>(32);
        assertEquals(LinkedHashMap.class, getWrappedMapClass(map));
    }

    @Test
    public void testCapacityAndLoadFactorConstructorCreatesLinkedHashMap() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>(16, 0.75f);
        assertEquals(LinkedHashMap.class, getWrappedMapClass(map));
    }

    @Test
    public void testCopyConstructorSelectsBackingMapBasedOnSource() {
        Map<String, Integer> source = new TreeMap<>();
        source.put("A", 1);
        source.put("b", 2);
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>(source);
        // TreeMap source should result in a TreeMap backing map
        assertEquals(TreeMap.class, getWrappedMapClass(map));
    }

    @Test
    public void testCopyConstructorWithExplicitDestinationMap() {
        Map<String, Integer> source = new HashMap<>();
        source.put("One", 1);
        source.put("Two", 2);
        Map<String, Integer> destination = new Hashtable<>();
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>(source, destination);
        // Destination map type must be respected
        assertEquals(Hashtable.class, getWrappedMapClass(map));
        // Verify values are present
        assertEquals(Integer.valueOf(1), map.get("ONE"));
        assertEquals(Integer.valueOf(2), map.get("two"));
    }

    // ------------------------------------------------------------------------
    // Basic Map operations – case‑insensitive handling of String keys
    // ------------------------------------------------------------------------
    @Test
    public void testPutAndGetAreCaseInsensitive() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "value1");
        assertEquals("value1", map.get("keyone"));
        assertEquals("value1", map.get("KEYONE"));
        assertTrue(map.containsKey("KeYoNe"));
    }

    @Test
    public void testNonStringKeysAreUntouched() {
        CaseInsensitiveMap<Integer, String> map = new CaseInsensitiveMap<>();
        map.put(10, "ten");
        assertEquals("ten", map.get(10));
        assertFalse(map.containsKey(11));
    }

    @Test
    public void testRemoveIsCaseInsensitive() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("RemoveMe", "gone");
        assertEquals("gone", map.remove("removeme"));
        assertNull(map.get("REMOVEme"));
    }

    @Test
    public void testPutIfAbsentAndReplaceBehaveCaseInsensitively() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.putIfAbsent("Alpha", 1);
        assertEquals(Integer.valueOf(1), map.get("ALPHA"));
        // putIfAbsent should not overwrite existing value
        map.putIfAbsent("ALpha", 2);
        assertEquals(Integer.valueOf(1), map.get("alpha"));

        // replace(key, old, new) – case‑insensitive key
        boolean replaced = map.replace("ALPhA", 1, 99);
        assertTrue(replaced);
        assertEquals(Integer.valueOf(99), map.get("alpha"));
    }

    @Test
    public void testRemoveWithValueIsCaseInsensitive() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "value");
        assertTrue(map.remove("kEy", "value"));
        assertFalse(map.containsKey("KEY"));
    }

    // ------------------------------------------------------------------------
    // compute / merge family – ensure original key is passed to functions
    // ------------------------------------------------------------------------
    @Test
    public void testComputeIfAbsentProvidesOriginalKey() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.computeIfAbsent("MiXeD", k -> {
            assertEquals("MiXeD", k); // original case should be seen
            return "created";
        });
        assertEquals("created", map.get("mixed"));
    }

    @Test
    public void testComputeIfPresentProvidesOriginalKeyAndCurrentValue() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Count", 5);
        map.computeIfPresent("cOUNT", (k, v) -> {
            assertEquals("cOUNT", k);
            assertEquals(Integer.valueOf(5), v);
            return v + 1;
        });
        assertEquals(Integer.valueOf(6), map.get("COUNT"));
    }

    @Test
    public void testComputeAndMergeWorkCaseInsensitively() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Num", 10);
        map.compute("nUm", (k, v) -> {
            assertEquals("nUm", k);
            return v == null ? 0 : v + 5;
        });
        assertEquals(Integer.valueOf(15), map.get("NUM"));

        // merge should ignore key case and combine values
        map.merge("NUM", 3, Integer::sum);
        assertEquals(Integer.valueOf(18), map.get("num"));
    }

    // ------------------------------------------------------------------------
    // forEach and replaceAll – key unwrapping
    // ------------------------------------------------------------------------
    @Test
    public void testForEachReceivesOriginalKey() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("First", "1");
        map.put("SECOND", "2");
        List<String> observedKeys = new ArrayList<>();
        map.forEach((k, v) -> observedKeys.add(k));
        assertThat(observedKeys, containsInAnyOrder("First", "SECOND"));
    }

    @Test
    public void testReplaceAllSeesOriginalKey() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("a", 1);
        map.put("B", 2);
        map.replaceAll((k, v) -> {
            assertTrue(k.equalsIgnoreCase("a") || k.equalsIgnoreCase("b"));
            return v * 10;
        });
        assertEquals(Integer.valueOf(10), map.get("A"));
        assertEquals(Integer.valueOf(20), map.get("b"));
    }

    // ------------------------------------------------------------------------
    // keySet view – iteration order, contains, remove, toArray, retainAll
    // ------------------------------------------------------------------------
    @Test
    public void testKeySetIteratesOriginalCase() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("TWO", 2);
        Set<String> ks = map.keySet();
        List<String> iterated = new ArrayList<>();
        for (String k : ks) {
            iterated.add(k);
        }
        assertThat(iterated, contains("One", "TWO"));
    }

    @Test
    public void testKeySetContainsIsCaseInsensitive() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Hello", "world");
        assertTrue(map.keySet().contains("hello"));
        assertTrue(map.keySet().contains("HELLO"));
    }

    @Test
    public void testKeySetRemoveUpdatesUnderlyingMap() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("RemoveMe", "x");
        boolean removed = map.keySet().remove("removeme");
        assertTrue(removed);
        assertFalse(map.containsKey("REMOVEme"));
    }

    @Test
    public void testKeySetToArrayReturnsOriginalStrings() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Alpha", 1);
        map.put("Beta", 2);
        String[] array = map.keySet().toArray(new String[0]);
        assertThat(array, arrayContainingInAnyOrder("Alpha", "Beta"));
    }

    @Test
    public void testKeySetRetainAllKeepsOnlySpecifiedKeys() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("keep1", 1);
        map.put("keep2", 2);
        map.put("discard", 3);
        boolean changed = map.keySet().retainAll(java.util.Arrays.asList("KEEP1", "KEEP2"));
        assertTrue(changed);
        assertEquals(2, map.size());
        assertTrue(map.containsKey("keep1"));
        assertTrue(map.containsKey("keep2"));
        assertFalse(map.containsKey("discard"));
    }

    // ------------------------------------------------------------------------
    // entrySet view – contains, toArray, remove, retainAll
    // ------------------------------------------------------------------------
    @Test
    public void testEntrySetContainsUsesOriginalKeyAndValue() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "Value");
        Entry<String, String> e = new AbstractMap.SimpleEntry<>("key", "Value");
        assertTrue(map.entrySet().contains(e));
    }

    @Test
    public void testEntrySetToArrayProvidesEntriesWithOriginalKey() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("First", 1);
        map.put("Second", 2);
        Object[] array = map.entrySet().toArray();
        // Verify both entries are present with original keys
        boolean firstFound = false, secondFound = false;
        for (Object o : array) {
            @SuppressWarnings("unchecked")
            Entry<String, Integer> e = (Entry<String, Integer>) o;
            if (e.getKey().equals("First") && e.getValue() == 1) firstFound = true;
            if (e.getKey().equals("Second") && e.getValue() == 2) secondFound = true;
        }
        assertTrue(firstFound && secondFound);
    }

    @Test
    public void testEntrySetRemoveUpdatesMap() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Gone", "now");
        Entry<String, String> entry = new AbstractMap.SimpleEntry<>("gone", "now");
        boolean removed = map.entrySet().remove(entry);
        assertTrue(removed);
        assertFalse(map.containsKey("GONE"));
    }

    @Test
    public void testEntrySetRetainAllKeepsOnlyMatchingEntries() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        List<Entry<String, Integer>> keep = new ArrayList<>();
        keep.add(new AbstractMap.SimpleEntry<>("a", 1));
        keep.add(new AbstractMap.SimpleEntry<>("c", 3));
        boolean changed = map.entrySet().retainAll(keep);
        assertTrue(changed);
        assertEquals(2, map.size());
        assertTrue(map.containsKey("A"));
        assertTrue(map.containsKey("C"));
        assertFalse(map.containsKey("B"));
    }

    // ------------------------------------------------------------------------
    // equals – case‑insensitive comparison against regular maps
    // ------------------------------------------------------------------------
    @Test
    public void testEqualsConsidersCaseInsensitiveKeysEqual() {
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("Key", 100);
        Map<String, Integer> regular = new HashMap<>();
        regular.put("kEy", 100);
        assertTrue(ciMap.equals(regular));
        assertTrue(regular.equals(ciMap)); // symmetry via Map's equals implementation
    }

    @Test
    public void testEqualsFailsWhenValuesDiffer() {
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("Key", 1);
        Map<String, Integer> other = new HashMap<>();
        other.put("key", 2);
        assertFalse(ciMap.equals(other));
    }

    // ------------------------------------------------------------------------
    // Static configuration – replaceCache, setMaxCacheLengthString
    // ------------------------------------------------------------------------
    @Test
    public void testReplaceCacheChangesInstanceReturnedByCaseInsensitiveStringOf() {
        // Preserve original cache
        LRUCache<String, CaseInsensitiveString> originalCache = getCurrentCache();

        try {
            LRUCache<String, CaseInsensitiveString> tinyCache = new LRUCache<>(2, StrategyType.THREADED);
            CaseInsensitiveMap.replaceCache(tinyCache);

            CaseInsensitiveString s1 = CaseInsensitiveString.of("cached");
            CaseInsensitiveString s2 = CaseInsensitiveString.of("cached");
            // Because the cache now has capacity 2, the same instance should be reused
            assertSame(s1, s2);
        } finally {
            // Restore original cache to avoid side effects on other tests
            CaseInsensitiveMap.replaceCache(originalCache);
        }
    }

    @Test
    public void testSetMaxCacheLengthStringAffectsCachingBehaviour() {
        // Preserve original max length
        int original = getCurrentMaxCacheLength();

        try {
            CaseInsensitiveMap.setMaxCacheLengthString(5); // very small, strings longer than 5 won't be cached
            String longStr = "LongerThanFive";
            CaseInsensitiveString a = CaseInsensitiveString.of(longStr);
            CaseInsensitiveString b = CaseInsensitiveString.of(longStr);
            // Should be two distinct instances because caching is disabled for this length
            assertNotSame(a, b);
        } finally {
            // Restore original setting
            CaseInsensitiveMap.setMaxCacheLengthString(original);
        }
    }

    // ------------------------------------------------------------------------
    // Registry replacement – influencing backing map selection
    // ------------------------------------------------------------------------
    @Test
    public void testReplaceRegistryChangesBackingMapSelection() {
        // Save current registry
        List<Entry<Class<?>, java.util.function.Function<Integer, ? extends Map<?, ?>>>> original = getCurrentRegistry();

        try {
            // Build a registry that only knows Hashtable
            List<Entry<Class<?>, java.util.function.Function<Integer, ? extends Map<?, ?>>>> newReg = new ArrayList<>();
            newReg.add(new AbstractMap.SimpleEntry<>(Hashtable.class, size -> new Hashtable<>()));
            CaseInsensitiveMap.replaceRegistry(newReg);

            // Source map is a TreeMap – not matched, so fallback to Hashtable (first entry)
            Map<String, Integer> source = new TreeMap<>();
            source.put("X", 1);
            CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>(source);
            assertEquals(Hashtable.class, getWrappedMapClass(map));
        } finally {
            // Restore original registry
            CaseInsensitiveMap.replaceRegistry(original);
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testReplaceRegistryRejectsDuplicateClassEntries() {
        List<Entry<Class<?>, java.util.function.Function<Integer, ? extends Map<?, ?>>>> bad = new ArrayList<>();
        bad.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>()));
        bad.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>())); // duplicate
        CaseInsensitiveMap.replaceRegistry(bad);
    }

    @Test(expected = NullPointerException.class)
    public void testReplaceRegistryRejectsNullEntry() {
        List<Entry<Class<?>, java.util.function.Function<Integer, ? extends Map<?, ?>>>> bad = new ArrayList<>();
        bad.add(null);
        CaseInsensitiveMap.replaceRegistry(bad);
    }

    // ------------------------------------------------------------------------
    // Private helper reflection methods for static fields (allowed in test code)
    // ------------------------------------------------------------------------
    @SuppressWarnings("unchecked")
    private static LRUCache<String, CaseInsensitiveString> getCurrentCache() {
        try {
            java.lang.reflect.Field f = CaseInsensitiveMap.CaseInsensitiveString.class.getDeclaredField("COMMON_STRINGS");
            f.setAccessible(true);
            return (LRUCache<String, CaseInsensitiveString>) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static int getCurrentMaxCacheLength() {
        try {
            java.lang.reflect.Field f = CaseInsensitiveMap.CaseInsensitiveString.class.getDeclaredField("maxCacheLengthString");
            f.setAccessible(true);
            return f.getInt(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @SuppressWarnings("unchecked")
    private static List<Entry<Class<?>, java.util.function.Function<Integer, ? extends Map<?, ?>>>> getCurrentRegistry() {
        try {
            java.lang.reflect.Field f = CaseInsensitiveMap.class.getDeclaredField("mapRegistry");
            f.setAccessible(true);
            java.util.concurrent.atomic.AtomicReference<List<Entry<Class<?>, java.util.function.Function<Integer, ? extends Map<?, ?>>>>> ref =
                    (java.util.concurrent.atomic.AtomicReference<List<Entry<Class<?>, java.util.function.Function<Integer, ? extends Map<?, ?>>>>>) f.get(null);
            return ref.get();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
