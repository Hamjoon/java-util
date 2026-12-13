package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.function.*;

public class CaseInsensitiveMapTest {

    /* --------------------------------------------------------------
     *  Helper methods
     * ------------------------------------------------------------*/

    /** Returns the underlying wrapped map of a CaseInsensitiveMap. */
    private <K, V> Map<K, V> wrapped(CaseInsensitiveMap<K, V> map) {
        return map.getWrappedMap();
    }

    /* --------------------------------------------------------------
     *  Public static API tests
     * ------------------------------------------------------------*/

    @Test
    public void testReplaceCache_NullArgumentThrowsNPE() {
        try {
            CaseInsensitiveMap.replaceCache(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testSetMaxCacheLengthString_ValidAndInvalid() {
        // valid (>=10)
        CaseInsensitiveMap.setMaxCacheLengthString(20);
        // invalid (<10)
        try {
            CaseInsensitiveMap.setMaxCacheLengthString(5);
            fail("Expected IllegalArgumentException for length < 10");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testReplaceRegistry_NullListThrowsNPE() {
        try {
            CaseInsensitiveMap.replaceRegistry(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testReplaceRegistry_DuplicateClassThrowsException() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        // add HashMap twice
        Function<Integer, Map<Object, Object>> supplier = size -> new HashMap<>(size);
        list.add(new AbstractMap.SimpleEntry<>(HashMap.class, supplier));
        list.add(new AbstractMap.SimpleEntry<>(HashMap.class, supplier));
        try {
            CaseInsensitiveMap.replaceRegistry(list);
            fail("Expected IllegalArgumentException for duplicate class entries");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testReplaceRegistry_ValidCustomRegistry() {
        // Custom registry containing only LinkedHashMap
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        Function<Integer, Map<Object, Object>> linked = size -> new LinkedHashMap<>(size);
        list.add(new AbstractMap.SimpleEntry<>(LinkedHashMap.class, linked));

        CaseInsensitiveMap.replaceRegistry(list);

        // Source map is a TreeMap – not in our registry, so default to LinkedHashMap
        Map<String, String> source = new TreeMap<>();
        source.put("One", "1");
        source.put("Two", "2");
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>(source);
        assertTrue(ciMap.getWrappedMap() instanceof LinkedHashMap);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDetermineBackingMap_IdentityHashMapThrows() {
        // Directly invoke the protected method via subclassing (allowed for testing)
        class TestMap extends CaseInsensitiveMap<String, String> {
            TestMap(Map<String, String> src) { super(src); }
            @Override
            protected Map<String, String> determineBackingMap(Map<String, String> source) {
                return super.determineBackingMap(source);
            }
        }
        Map<String, String> identity = new IdentityHashMap<>();
        identity.put("A", "a");
        new TestMap(identity);
    }

    /* --------------------------------------------------------------
     *  Constructor tests
     * ------------------------------------------------------------*/

    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testConstructorWithInitialCapacity() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>(10);
        assertTrue(map.isEmpty());
    }

    @Test
    public void testConstructorWithCapacityAndLoadFactor() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>(10, 0.75f);
        assertTrue(map.isEmpty());
    }

    @Test
    public void testCopyConstructorCopiesEntriesAndPreservesCase() {
        Map<String, String> src = new LinkedHashMap<>();
        src.put("First", "1");
        src.put("SECOND", "2");
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>(src);
        assertEquals("1", ciMap.get("first"));
        assertEquals("2", ciMap.get("second"));
        // Original case should be visible in keySet()
        Set<String> keys = ciMap.keySet();
        assertThat(keys, containsInAnyOrder("First", "SECOND"));
    }

    @Test(expected = NullPointerException.class)
    public void testCopyConstructorNullSourceThrowsNPE() {
        new CaseInsensitiveMap<String, String>(null);
    }

    @Test
    public void testMapAndInstanceConstructorCopiesEntries() {
        Map<String, String> src = new HashMap<>();
        src.put("Alpha", "A");
        Map<String, String> dest = new LinkedHashMap<>();
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>(src, dest);
        assertEquals("A", ciMap.get("alpha"));
        assertSame(dest, ciMap.getWrappedMap());
    }

    /* --------------------------------------------------------------
     *  Basic map operations – case‑insensitive behavior
     * ------------------------------------------------------------*/

    @Test
    public void testPutAndGet_CaseInsensitiveStringKey() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "value1");
        assertEquals("value1", map.get("keyone"));
        assertEquals("value1", map.get("KEYONE"));
    }

    @Test
    public void testContainsKey_CaseInsensitive() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("AbC", 123);
        assertTrue(map.containsKey("abc"));
        assertTrue(map.containsKey("ABC"));
    }

    @Test
    public void testRemove_CaseInsensitive() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("RemoveMe", "x");
        assertEquals("x", map.remove("removeme"));
        assertNull(map.get("REMOVEme"));
    }

    @Test
    public void testNonStringKeyBehavesNormally() {
        CaseInsensitiveMap<Integer, String> map = new CaseInsensitiveMap<>();
        map.put(42, "answer");
        assertEquals("answer", map.get(42));
        assertFalse(map.containsKey(43));
    }

    @Test
    public void testNullKeyHandling() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put(null, "nullValue");
        assertEquals("nullValue", map.get(null));
        assertTrue(map.containsKey(null));
        assertEquals("nullValue", map.remove(null));
    }

    /* --------------------------------------------------------------
     *  Equality and hashCode
     * ------------------------------------------------------------*/

    @Test
    public void testEquals_DifferentCaseKeysConsideredEqual() {
        CaseInsensitiveMap<String, String> m1 = new CaseInsensitiveMap<>();
        m1.put("One", "1");
        m1.put("Two", "2");

        CaseInsensitiveMap<String, String> m2 = new CaseInsensitiveMap<>();
        m2.put("one", "1");
        m2.put("TWO", "2");

        assertEquals(m1, m2);
        assertEquals(m1.hashCode(), m2.hashCode());
    }

    @Test
    public void testEquals_WithNonStringKeys() {
        CaseInsensitiveMap<Object, Integer> m1 = new CaseInsensitiveMap<>();
        m1.put(1, 10);
        m1.put("Key", 20);

        CaseInsensitiveMap<Object, Integer> m2 = new CaseInsensitiveMap<>();
        m2.put(1, 10);
        m2.put("key", 20);

        assertEquals(m1, m2);
    }

    /* --------------------------------------------------------------
     *  keySet view – original case preservation and collection ops
     * ------------------------------------------------------------*/

    @Test
    public void testKeySet_IteratorReturnsOriginalCase() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("MixedCase", "v");
        Iterator<String> it = map.keySet().iterator();
        assertTrue(it.hasNext());
        assertEquals("MixedCase", it.next());
    }

    @Test
    public void testKeySet_ToArrayPreservesOriginalCase() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("A", 1);
        map.put("b", 2);
        String[] array = map.keySet().toArray(new String[0]);
        assertThat(Arrays.asList(array), containsInAnyOrder("A", "b"));
    }

    @Test
    public void testKeySet_RetainAllCaseInsensitive() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("One", "1");
        map.put("Two", "2");
        map.put("Three", "3");
        Collection<String> retain = Arrays.asList("one", "THREE");
        boolean changed = map.keySet().retainAll(retain);
        assertTrue(changed);
        assertThat(map.keySet(), containsInAnyOrder("One", "Three"));
    }

    @Test
    public void testKeySet_RemoveReturnsTrueIfRemoved() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Del", "x");
        boolean removed = map.keySet().remove("del");
        assertTrue(removed);
        assertFalse(map.containsKey("DEL"));
    }

    /* --------------------------------------------------------------
     *  entrySet view – CaseInsensitiveEntry behavior
     * ------------------------------------------------------------*/

    @Test
    public void testEntrySet_ContainsAndRemove() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Num", 5);
        Set<Map.Entry<String, Integer>> entries = map.entrySet();

        // Build an entry with original case
        Map.Entry<String, Integer> sample = new CaseInsensitiveMap.CaseInsensitiveEntry<>(new AbstractMap.SimpleEntry<>("Num", 5));
        assertTrue(entries.contains(sample));

        // Remove via entrySet
        assertTrue(entries.remove(sample));
        assertFalse(map.containsKey("NUM"));
    }

    @Test
    public void testEntrySet_ToArrayProducesCaseInsensitiveEntry() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "Val");
        Object[] arr = map.entrySet().toArray();
        assertEquals(1, arr.length);
        assertTrue(arr[0] instanceof CaseInsensitiveMap.CaseInsensitiveEntry);
        @SuppressWarnings("unchecked")
        CaseInsensitiveMap.CaseInsensitiveEntry<String, String> entry = (CaseInsensitiveMap.CaseInsensitiveEntry<String, String>) arr[0];
        assertEquals("Key", entry.getKey());
        assertEquals("Val", entry.getValue());
    }

    @Test
    public void testEntrySet_RetainAll() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("A", "a");
        map.put("B", "b");
        map.put("C", "c");
        List<Map.Entry<String, String>> keep = Collections.singletonList(
                new CaseInsensitiveMap.CaseInsensitiveEntry<>(new AbstractMap.SimpleEntry<>("b", "b"))
        );
        boolean changed = map.entrySet().retainAll(keep);
        assertTrue(changed);
        assertEquals(1, map.size());
        assertTrue(map.containsKey("B"));
    }

    /* --------------------------------------------------------------
     *  Java 8 Map default methods – case‑insensitive handling
     * ------------------------------------------------------------*/

    @Test
    public void testComputeIfAbsent_CaseInsensitive() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.computeIfAbsent("Key", k -> 42);
        assertEquals(Integer.valueOf(42), map.get("key"));
    }

    @Test
    public void testComputeIfPresent_ExistingKey() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("X", 10);
        map.computeIfPresent("x", (k, v) -> v + 5);
        assertEquals(Integer.valueOf(15), map.get("X"));
    }

    @Test
    public void testComputeIfPresent_NonExistingKeyReturnsNull() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        assertNull(map.computeIfPresent("nope", (k, v) -> 1));
    }

    @Test
    public void testCompute_CaseInsensitive() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Comp", 1);
        map.compute("comp", (k, v) -> v == null ? 0 : v + 1);
        assertEquals(Integer.valueOf(2), map.get("COMP"));
    }

    @Test
    public void testMerge_CaseInsensitive() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Merge", "first");
        map.merge("merge", "second", (oldV, newV) -> oldV + "+" + newV);
        assertEquals("first+second", map.get("MERGE"));
    }

    @Test
    public void testPutIfAbsent_CaseInsensitive() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.putIfAbsent("key", "v1");
        map.putIfAbsent("KEY", "v2"); // should not replace
        assertEquals("v1", map.get("key"));
    }

    @Test
    public void testRemoveKeyValue_CaseInsensitive() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("del", "value");
        assertTrue(map.remove("DEL", "value"));
        assertFalse(map.containsKey("del"));
    }

    @Test
    public void testReplace_CaseInsensitive() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("rep", "old");
        assertTrue(map.replace("REP", "old", "new"));
        assertEquals("new", map.get("rep"));
    }

    @Test
    public void testReplaceValue_CaseInsensitive() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("num", 1);
        Integer prev = map.replace("NUM", 2);
        assertEquals(Integer.valueOf(1), prev);
        assertEquals(Integer.valueOf(2), map.get("num"));
    }

    @Test
    public void testForEach_ProvidesOriginalStringKey() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Alpha", "A");
        final List<String> captured = new ArrayList<>();
        map.forEach((k, v) -> captured.add(k + "=" + v));
        assertThat(captured, contains("Alpha=A"));
    }

    @Test
    public void testReplaceAll_UpdatesValuesUsingOriginalKey() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Num", 1);
        map.replaceAll((k, v) -> v + 10);
        assertEquals(Integer.valueOf(11), map.get("num"));
    }

    /* --------------------------------------------------------------
     *  Edge cases for caching and long strings
     * ------------------------------------------------------------*/

    @Test
    public void testLongString_NotCachedButWorks() {
        // Reduce cache length to force non‑caching of a 15‑char string
        CaseInsensitiveMap.setMaxCacheLengthString(10);
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        String longKey = "ABCDEFGHIJKLMNO"; // 15 chars
        map.put(longKey, "value");
        assertEquals("value", map.get(longKey.toLowerCase()));
    }

    /* --------------------------------------------------------------
     *  Miscellaneous – internal key normalization
     * ------------------------------------------------------------*/

    @Test
    public void testUnderlyingMapContainsCaseInsensitiveStringInstances() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("TestKey", "v");
        // The wrapped map should hold a CaseInsensitiveString as the key
        Map<?, ?> wrapped = wrapped(map);
        assertEquals(1, wrapped.size());
        Object internalKey = wrapped.keySet().iterator().next();
        assertTrue(internalKey instanceof CaseInsensitiveMap.CaseInsensitiveString);
        assertEquals("TestKey", internalKey.toString());
    }
}
