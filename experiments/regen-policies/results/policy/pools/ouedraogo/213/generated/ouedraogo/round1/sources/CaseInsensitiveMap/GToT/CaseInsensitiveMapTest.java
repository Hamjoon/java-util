package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveEntry;
import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveString;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.util.function.Function;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveMapTest {

    /* ----------------------------------------------------------------------
     *  Helper methods
     * ---------------------------------------------------------------------- */
    private static <K, V> Map.Entry<K, V> entry(K k, V v) {
        return new AbstractMap.SimpleEntry<>(k, v);
    }

    /* ----------------------------------------------------------------------
     *  Constructor Tests
     * ---------------------------------------------------------------------- */
    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testConstructorWithInitialCapacity() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(10);
        assertTrue(map.isEmpty());
        map.put("a", "1");
        assertEquals("1", map.get("A"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorWithNegativeInitialCapacity() {
        new CaseInsensitiveMap<String, String>(-5);
    }

    @Test
    public void testConstructorWithInitialCapacityAndLoadFactor() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(10, 0.75f);
        map.put("Key", "Value");
        assertEquals("Value", map.get("key"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorWithNegativeLoadFactor() {
        new CaseInsensitiveMap<String, String>(10, -0.5f);
    }

    @Test
    public void testCopyConstructorCopiesEntriesAndPreservesCase() {
        Map<String, String> source = new LinkedHashMap<>();
        source.put("First", "1");
        source.put("SECOND", "2");
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(source);
        assertEquals("1", map.get("first"));
        assertEquals("2", map.get("second"));
        // original case should be visible via keySet iterator
        List<String> keys = new ArrayList<>(map.keySet());
        assertThat(keys, containsInAnyOrder("First", "SECOND"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCopyConstructorRejectsIdentityHashMap() {
        Map<String, String> source = new IdentityHashMap<>();
        source.put("a", "1");
        new CaseInsensitiveMap<>(source);
    }

    @Test
    public void testConstructorWithSourceAndInstanceCopiesCorrectly() {
        Map<String, String> source = new HashMap<>();
        source.put("X", "10");
        Map<String, String> backing = new LinkedHashMap<>();
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(source, backing);
        assertEquals("10", map.get("x"));
        assertSame(backing, map.getWrappedMap());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullSourceThrowsNPE() {
        new CaseInsensitiveMap<String, String>((Map<String, String>) null);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullMapsThrowsNPE() {
        new CaseInsensitiveMap<String, String>((Map<String, String>) null, new HashMap<>());
    }

    /* ----------------------------------------------------------------------
     *  Basic Map Operations – case‑insensitive String keys
     * ---------------------------------------------------------------------- */
    @Test
    public void testPutGetContainsRemoveWithStringKeys() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("TeSt", 42);
        assertTrue(map.containsKey("test"));
        assertTrue(map.containsKey("TEST"));
        assertEquals(Integer.valueOf(42), map.get("tEsT"));
        assertEquals(Integer.valueOf(42), map.remove("TEST"));
        assertFalse(map.containsKey("test"));
    }

    @Test
    public void testPutGetWithNonStringKey() {
        CaseInsensitiveMap<Integer, String> map = new CaseInsensitiveMap<>();
        map.put(1, "One");
        assertEquals("One", map.get(1));
        assertTrue(map.containsKey(1));
        map.remove(1);
        assertFalse(map.containsKey(1));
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

    /* ----------------------------------------------------------------------
     *  compute / merge family – ensure original key is passed to functions
     * ---------------------------------------------------------------------- */
    @Test
    public void testComputeIfAbsentCreatesValue() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        Function<String, String> mapper = k -> k.toUpperCase();
        String result = map.computeIfAbsent("key", mapper);
        assertEquals("KEY", result);
        assertEquals("KEY", map.get("KEY"));
    }

    @Test
    public void testComputeIfAbsentDoesNotOverwriteExisting() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "First");
        Function<String, String> mapper = k -> "Second";
        String result = map.computeIfAbsent("kEy", mapper);
        assertEquals("First", result);
    }

    @Test(expected = NullPointerException.class)
    public void testComputeIfAbsentNullFunctionThrowsNPE() {
        new CaseInsensitiveMap<String, String>().computeIfAbsent("a", null);
    }

    @Test
    public void testComputeIfPresentUpdatesValue() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("num", 1);
        BiFunction<String, Integer, Integer> remapper = (k, v) -> v + 10;
        Integer newVal = map.computeIfPresent("NUM", remapper);
        assertEquals(Integer.valueOf(11), newVal);
        assertEquals(Integer.valueOf(11), map.get("num"));
    }

    @Test
    public void testComputeIfPresentNoActionWhenAbsent() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        BiFunction<String, Integer, Integer> remapper = (k, v) -> 999;
        assertNull(map.computeIfPresent("missing", remapper));
    }

    @Test
    public void testComputeReplacesValue() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("abc", "old");
        BiFunction<String, String, String> f = (k, v) -> k + ":" + v;
        String newVal = map.compute("ABC", f);
        assertEquals("abc:old", newVal);
        assertEquals("abc:old", map.get("abc"));
    }

    @Test
    public void testMergeWithExistingKey() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("cnt", 5);
        BiFunction<Integer, Integer, Integer> merger = Integer::sum;
        Integer result = map.merge("CNT", 3, merger);
        assertEquals(Integer.valueOf(8), result);
        assertEquals(Integer.valueOf(8), map.get("cnt"));
    }

    @Test
    public void testMergeWithAbsentKey() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        BiFunction<String, String, String> merger = (a, b) -> a + b;
        String result = map.merge("newKey", "value", merger);
        assertEquals("value", result);
        assertEquals("value", map.get("NEWKEY"));
    }

    /* ----------------------------------------------------------------------
     *  putIfAbsent / remove(key,value) / replace family
     * ---------------------------------------------------------------------- */
    @Test
    public void testPutIfAbsentDoesNotOverwrite() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("k", "v1");
        assertEquals("v1", map.putIfAbsent("K", "v2"));
        assertEquals("v1", map.get("k"));
    }

    @Test
    public void testRemoveKeyValuePair() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("x", 10);
        assertTrue(map.remove("X", 10));
        assertFalse(map.containsKey("x"));
        assertFalse(map.remove("x", 10)); // already removed
    }

    @Test
    public void testReplaceKeyOldValueNewValue() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("p", "old");
        assertTrue(map.replace("P", "old", "new"));
        assertEquals("new", map.get("p"));
        assertFalse(map.replace("p", "old", "another"));
    }

    @Test
    public void testReplaceKeyOnly() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("z", "first");
        assertEquals("first", map.replace("Z", "second"));
        assertEquals("second", map.get("z"));
        assertNull(map.replace("missing", "value"));
    }

    /* ----------------------------------------------------------------------
     *  forEach / replaceAll – ensure original keys are exposed
     * ---------------------------------------------------------------------- */
    @Test
    public void testForEachReceivesOriginalKey() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Alpha", 1);
        map.put("BETA", 2);
        List<String> visited = new ArrayList<>();
        map.forEach((k, v) -> visited.add(k + "=" + v));
        assertThat(visited, containsInAnyOrder("Alpha=1", "BETA=2"));
    }

    @Test
    public void testReplaceAllUpdatesValues() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("one", 1);
        map.put("TWO", 2);
        map.replaceAll((k, v) -> v * 10);
        assertEquals(Integer.valueOf(10), map.get("ONE"));
        assertEquals(Integer.valueOf(20), map.get("two"));
    }

    @Test(expected = NullPointerException.class)
    public void testReplaceAllWithNullFunctionThrowsNPE() {
        new CaseInsensitiveMap<String, String>().replaceAll(null);
    }

    /* ----------------------------------------------------------------------
     *  keySet view – iterator, toArray, retainAll, remove
     * ---------------------------------------------------------------------- */
    @Test
    public void testKeySetIteratorReturnsOriginalCase() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("FooBar", "x");
        Iterator<String> it = map.keySet().iterator();
        assertTrue(it.hasNext());
        assertEquals("FooBar", it.next());
    }

    @Test
    public void testKeySetToArrayPreservesOriginalCase() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("A", 1);
        map.put("b", 2);
        String[] arr = map.keySet().toArray(new String[0]);
        assertThat(Arrays.asList(arr), containsInAnyOrder("A", "b"));
    }

    @Test
    public void testKeySetRetainAllKeepsOnlySpecifiedKeys() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("One", "1");
        map.put("Two", "2");
        map.put("Three", "3");
        boolean changed = map.keySet().retainAll(Arrays.asList("one", "THREE"));
        assertTrue(changed);
        assertThat(map.keySet(), containsInAnyOrder("One", "Three"));
    }

    @Test
    public void testKeySetRemoveReflectsInMap() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Del", "value");
        assertTrue(map.keySet().remove("del"));
        assertFalse(map.containsKey("DEL"));
    }

    /* ----------------------------------------------------------------------
     *  entrySet view – contains, toArray, remove, retainAll
     * ---------------------------------------------------------------------- */
    @Test
    public void testEntrySetContainsEntryWithOriginalKey() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyX", "val");
        assertTrue(map.entrySet().contains(entry("keyx", "val")));
    }

    @Test
    public void testEntrySetToArrayReturnsCaseInsensitiveEntry() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("A", 1);
        Object[] arr = map.entrySet().toArray();
        assertEquals(1, arr.length);
        assertTrue(arr[0] instanceof CaseInsensitiveEntry);
        CaseInsensitiveEntry e = (CaseInsensitiveEntry) arr[0];
        assertEquals("A", e.getKey());
        assertEquals(Integer.valueOf(1), e.getValue());
    }

    @Test
    public void testEntrySetRemoveByEntry() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("k", "v");
        boolean removed = map.entrySet().remove(entry("K", "v"));
        assertTrue(removed);
        assertFalse(map.containsKey("k"));
    }

    @Test
    public void testEntrySetRetainAllKeepsOnlySpecifiedEntries() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        Collection<Map.Entry<String, Integer>> keep = Arrays.asList(entry("a", 1), entry("c", 3));
        boolean changed = map.entrySet().retainAll(keep);
        assertTrue(changed);
        assertThat(map.keySet(), containsInAnyOrder("A", "C"));
    }

    /* ----------------------------------------------------------------------
     *  equals() – map equality with case‑insensitivity
     * ---------------------------------------------------------------------- */
    @Test
    public void testEqualsIgnoresKeyCase() {
        CaseInsensitiveMap<String, String> map1 = new CaseInsensitiveMap<>();
        map1.put("Key", "value");
        Map<String, String> map2 = new HashMap<>();
        map2.put("key", "value");
        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));
    }

    @Test
    public void testEqualsDifferentValues() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("k", "v1");
        Map<String, String> other = new HashMap<>();
        other.put("K", "v2");
        assertFalse(map.equals(other));
    }

    @Test
    public void testEqualsWithNonMapObject() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        assertFalse(map.equals("not a map"));
    }

    /* ----------------------------------------------------------------------
     *  Static configuration – replaceRegistry, replaceCache, setMaxCacheLengthString
     * ---------------------------------------------------------------------- */
    @Test
    public void testReplaceCacheRejectsNull() {
        try {
            CaseInsensitiveMap.replaceCache(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testReplaceRegistryRejectsNullList() {
        try {
            CaseInsensitiveMap.replaceRegistry(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testReplaceRegistryRejectsNullEntry() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        list.add(null);
        try {
            CaseInsensitiveMap.replaceRegistry(list);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testReplaceRegistryRejectsDuplicateClass() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        list.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>()));
        list.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>()));
        try {
            CaseInsensitiveMap.replaceRegistry(list);
            fail("Expected IllegalArgumentException for duplicate");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test(expected = IllegalStateException.class)
    public void testReplaceRegistryRejectsIdentityHashMapInList() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        list.add(new AbstractMap.SimpleEntry<>(IdentityHashMap.class, size -> new IdentityHashMap<>()));
        // add a minimal valid entry after it to pass the null checks
        list.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>()));
        CaseInsensitiveMap.replaceRegistry(list);
    }

    @Test
    public void testSetMaxCacheLengthStringValidAndInvalid() {
        // valid
        CaseInsensitiveMap.setMaxCacheLengthString(15);
        // invalid (less than 10)
        try {
            CaseInsensitiveMap.setMaxCacheLengthString(5);
            fail("Expected IllegalArgumentException for length < 10");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testLongStringNotCachedCreatesDistinctObjects() {
        // set cache length low to guarantee non‑caching
        CaseInsensitiveMap.setMaxCacheLengthString(10);
        String longStr = "ABCDEFGHIJKLMNO"; // length 15
        CaseInsensitiveString cis1 = CaseInsensitiveString.of(longStr);
        CaseInsensitiveString cis2 = CaseInsensitiveString.of(longStr);
        assertNotSame(cis1, cis2);
        assertEquals(cis1, cis2);
        // reset to default for other tests
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    /* ----------------------------------------------------------------------
     *  Additional edge cases for compute / merge with null arguments
     * ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testComputeNullFunctionThrowsNPE() {
        new CaseInsensitiveMap<String, String>().compute("a", null);
    }

    @Test(expected = NullPointerException.class)
    public void testMergeNullRemappingFunctionThrowsNPE() {
        new CaseInsensitiveMap<String, Integer>().merge("k", 1, null);
    }

    @Test(expected = NullPointerException.class)
    public void testReplaceAllNullBiFunctionThrowsNPE() {
        new CaseInsensitiveMap<String, String>().replaceAll(null);
    }
}
