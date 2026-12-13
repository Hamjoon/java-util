package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveEntry;
import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveString;
import com.cedarsoftware.util.LRUCache;
import org.junit.Test;

import java.util.*;
import java.util.function.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveMapTest {

    /* ---------------------------------------------------------------------- */
    /*  Constructors and Backing‑Map selection                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorUsesLinkedHashMap() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        assertTrue("Default backing map should be a LinkedHashMap",
                map.getWrappedMap() instanceof LinkedHashMap);
    }

    @Test
    public void testConstructorWithInitialCapacity() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>(10);
        assertTrue(map.getWrappedMap() instanceof LinkedHashMap);
        assertEquals(0, map.size());
    }

    @Test
    public void testConstructorWithLoadFactor() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>(10, 0.75f);
        assertTrue(map.getWrappedMap() instanceof LinkedHashMap);
    }

    @Test
    public void testCopyConstructorFromTreeMapUsesTreeMap() {
        TreeMap<String, Integer> source = new TreeMap<>();
        source.put("A", 1);
        source.put("b", 2);
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>(source);
        assertTrue("Backing map for TreeMap source must be a TreeMap",
                map.getWrappedMap() instanceof TreeMap);
        // case‑insensitive lookup
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("B"));
    }

    @Test
    public void testCopyConstructorFromHashMapUsesLinkedHashMap() {
        HashMap<String, Integer> source = new HashMap<>();
        source.put("X", 10);
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>(source);
        assertTrue(map.getWrappedMap() instanceof LinkedHashMap);
        assertEquals(Integer.valueOf(10), map.get("x"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDetermineBackingMapRejectsIdentityHashMap() throws Exception {
        // expose protected method via an anonymous subclass
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<String, Integer>() {
            @Override
            protected Map<String, Integer> determineBackingMap(Map<String, Integer> source) {
                return super.determineBackingMap(source);
            }
        };
        map.determineBackingMap(new IdentityHashMap<>());
    }

    /* ---------------------------------------------------------------------- */
    /*  Basic put / get / contains / remove (String keys are case‑insensitive) */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStringKeyCaseInsensitivePutAndGet() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Hello", "World");
        assertEquals("World", map.get("hello"));
        assertEquals("World", map.get("HELLO"));
        assertTrue(map.containsKey("HeLLo"));
    }

    @Test
    public void testNonStringKeyBehavesNormally() {
        CaseInsensitiveMap<Integer, String> map = new CaseInsensitiveMap<>();
        map.put(42, "Answer");
        assertEquals("Answer", map.get(42));
        assertFalse(map.containsKey(43));
        assertNull(map.get(43));
    }

    @Test
    public void testRemoveWorksCaseInsensitive() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);
        assertEquals(Integer.valueOf(1), map.remove("kEy"));
        assertFalse(map.containsKey("key"));
    }

    /* ---------------------------------------------------------------------- */
    /*  keySet view – original case preservation and collection operations      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testKeySetIteratorReturnsOriginalCase() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("First", 1);
        map.put("SECOND", 2);
        Iterator<String> it = map.keySet().iterator();

        List<String> keys = new ArrayList<>();
        while (it.hasNext()) {
            keys.add(it.next());
        }
        assertThat(keys, containsInAnyOrder("First", "SECOND"));
    }

    @Test
    public void testKeySetContainsAndRemoveAreCaseInsensitive() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Alpha", 100);
        assertTrue(map.keySet().contains("ALPHA"));
        assertTrue(map.keySet().remove("aLpHa"));
        assertFalse(map.containsKey("Alpha"));
    }

    @Test
    public void testKeySetToArrayPreservesOriginalCase() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        String[] array = map.keySet().toArray(new String[0]);
        assertThat(Arrays.asList(array), containsInAnyOrder("One", "Two"));
    }

    @Test
    public void testKeySetRetainAllKeepsOnlySpecifiedKeys() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        List<String> keep = Arrays.asList("b", "c"); // different case
        assertTrue(map.keySet().retainAll(keep));
        assertEquals(2, map.size());
        assertTrue(map.containsKey("B"));
        assertTrue(map.containsKey("C"));
        assertFalse(map.containsKey("A"));
    }

    /* ---------------------------------------------------------------------- */
    /*  entrySet view – original case, contains, remove, retainAll            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEntrySetIteratorReturnsCaseInsensitiveEntryWithOriginalKey() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Foo", "Bar");
        Iterator<CaseInsensitiveEntry> it = map.entrySet().iterator();
        assertTrue(it.hasNext());
        CaseInsensitiveEntry entry = it.next();
        assertEquals("Foo", entry.getKey()); // original case
        assertEquals("Bar", entry.getValue());
        // internal key must be a CaseInsensitiveString
        assertTrue(entry.getOriginalKey() instanceof CaseInsensitiveString);
    }

    @Test
    public void testEntrySetContainsUsesOriginalKeyEquality() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        Map.Entry<String, Integer> e = new AbstractMap.SimpleEntry<>("KeyOne", 1);
        assertTrue(map.entrySet().contains(e));

        // Different case – should still be considered present because map is case‑insensitive
        Map.Entry<String, Integer> e2 = new AbstractMap.SimpleEntry<>("keyone", 1);
        assertTrue(map.entrySet().contains(e2));
    }

    @Test
    public void testEntrySetRemoveWorksCaseInsensitive() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("RemoveMe", "value");
        Map.Entry<String, String> e = new AbstractMap.SimpleEntry<>("removeme", "value");
        assertTrue(map.entrySet().remove(e));
        assertFalse(map.containsKey("RemoveMe"));
    }

    @Test
    public void testEntrySetRetainAllKeepsOnlyMatchingEntries() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("X", 1);
        map.put("Y", 2);
        map.put("Z", 3);

        Set<Map.Entry<String, Integer>> keep = new HashSet<>();
        keep.add(new AbstractMap.SimpleEntry<>("x", 1)); // different case, same value
        keep.add(new AbstractMap.SimpleEntry<>("Y", 99)); // wrong value, should be removed

        assertTrue(map.entrySet().retainAll(keep));
        assertEquals(1, map.size());
        assertTrue(map.containsKey("X"));
        assertEquals(Integer.valueOf(1), map.get("X"));
    }

    @Test
    public void testEntrySetToArrayProducesCaseInsensitiveEntryObjects() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("A", "a");
        map.put("B", "b");
        Object[] arr = map.entrySet().toArray();
        assertEquals(2, arr.length);
        for (Object o : arr) {
            assertTrue(o instanceof CaseInsensitiveEntry);
            CaseInsensitiveEntry e = (CaseInsensitiveEntry) o;
            assertTrue(e.getKey() instanceof String);
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Map equality – case‑insensitive key comparison                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsAgainstRegularMap() {
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("One", 1);
        ciMap.put("Two", 2);

        Map<String, Integer> regular = new HashMap<>();
        regular.put("ONE", 1);
        regular.put("two", 2);

        assertTrue(ciMap.equals(regular));
        assertTrue(regular.equals(ciMap)); // HashMap's equals works both ways
    }

    @Test
    public void testEqualsFailsWhenValuesDiffer() {
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("Key", 1);
        Map<String, Integer> other = new HashMap<>();
        other.put("key", 2);
        assertFalse(ciMap.equals(other));
    }

    /* ---------------------------------------------------------------------- */
    /*  computeIfAbsent / computeIfPresent / compute / merge                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testComputeIfAbsentReceivesOriginalKey() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        Function<String, String> func = key -> {
            assertEquals("Original", key); // key must be original case
            return "value";
        };
        map.computeIfAbsent("original", func);
        assertEquals("value", map.get("ORIGINAL"));
    }

    @Test
    public void testComputeIfPresentReceivesOriginalKey() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Num", 10);
        BiFunction<String, Integer, Integer> func = (k, v) -> {
            assertEquals("Num", k);
            return v + 5;
        };
        map.computeIfPresent("NUM", func);
        assertEquals(Integer.valueOf(15), map.get("num"));
    }

    @Test
    public void testComputeReplacesValueAndReceivesOriginalKey() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("A", 1);
        BiFunction<String, Integer, Integer> func = (k, v) -> {
            assertEquals("A", k);
            return v + 9;
        };
        map.compute("a", func);
        assertEquals(Integer.valueOf(10), map.get("A"));
    }

    @Test
    public void testMergeCombinesValues() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("k", "first");
        BiFunction<String, String, String> merger = (oldV, newV) -> oldV + "-" + newV;
        map.merge("K", "second", merger);
        assertEquals("first-second", map.get("k"));
    }

    /* ---------------------------------------------------------------------- */
    /*  putIfAbsent, replace, replaceAll, forEach                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testPutIfAbsentDoesNotOverwriteExisting() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);
        assertNull(map.putIfAbsent("KEY", 2));
        assertEquals(Integer.valueOf(1), map.get("key"));
    }

    @Test
    public void testReplaceWithOldValue() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("hello", "world");
        assertTrue(map.replace("HELLO", "world", "earth"));
        assertEquals("earth", map.get("hello"));
    }

    @Test
    public void testReplaceAllUnwrapsKeyBeforeCallingFunction() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("one", 1);
        map.put("TWO", 2);
        map.replaceAll((k, v) -> {
            assertTrue(k instanceof String);
            // ensure original case is passed
            if (k.equals("one")) return v + 10;
            if (k.equals("TWO")) return v + 20;
            return v;
        });
        assertEquals(Integer.valueOf(11), map.get("ONE"));
        assertEquals(Integer.valueOf(22), map.get("two"));
    }

    @Test
    public void testForEachProvidesOriginalKey() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("X", "x");
        map.put("Y", "y");

        Map<String, String> collected = new HashMap<>();
        map.forEach((k, v) -> collected.put(k, v));

        assertEquals(2, collected.size());
        assertEquals("x", collected.get("X"));
        assertEquals("y", collected.get("Y"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Cache handling – replaceCache and max cache length                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testReplaceCacheChangesUnderlyingCacheInstance() {
        // Replace with a fresh tiny cache
        LRUCache<String, CaseInsensitiveString> newCache = new LRUCache<>(2);
        CaseInsensitiveMap.replaceCache(newCache);

        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("same", 1);
        map.put("SAME", 2); // should replace the previous entry

        // The underlying key instance should be the one created by the second put
        Object internalKey = map.getWrappedMap().keySet().iterator().next();
        assertTrue(internalKey instanceof CaseInsensitiveString);
        // Since we replaced the cache, the two puts used two distinct CIString objects;
        // after replacement, only the latest object remains.
        // Verify that the cache now contains the key "same"
        assertSame(newCache.get("same"), internalKey);
    }

    @Test
    public void testSetMaxCacheLengthStringRejectsTooSmallValue() {
        try {
            CaseInsensitiveMap.setMaxCacheLengthString(5);
            fail("Expected IllegalArgumentException for length < 10");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testSetMaxCacheLengthStringAcceptsValidValue() {
        CaseInsensitiveMap.setMaxCacheLengthString(15);
        // No exception – internal static field is changed; we cannot directly read it,
        // but the method succeeded, which is enough for this test.
    }

    /* ---------------------------------------------------------------------- */
    /*  replaceRegistry – successful replace and failures for duplicates/null */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testReplaceRegistryWithValidList() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> newReg = new ArrayList<>();
        newReg.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>(size)));
        // should not throw
        CaseInsensitiveMap.replaceRegistry(newReg);
        // verify that a new map created from a HashMap source now uses a HashMap backing
        HashMap<String, Integer> src = new HashMap<>();
        src.put("a", 1);
        CaseInsensitiveMap<String, Integer> ci = new CaseInsensitiveMap<>(src);
        assertTrue(ci.getWrappedMap() instanceof HashMap);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testReplaceRegistryDetectsDuplicateClass() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> dup = new ArrayList<>();
        dup.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>(size)));
        dup.add(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>(size)));
        CaseInsensitiveMap.replaceRegistry(dup);
    }

    @Test(expected = NullPointerException.class)
    public void testReplaceRegistryRejectsNullList() {
        CaseInsensitiveMap.replaceRegistry(null);
    }

    @Test(expected = NullPointerException.class)
    public void testReplaceRegistryRejectsNullEntry() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        list.add(null);
        CaseInsensitiveMap.replaceRegistry(list);
    }

    /* ---------------------------------------------------------------------- */
    /*  Miscellaneous Map methods (remove(key, value), putIfAbsent, etc.)        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testRemoveKeyValuePair() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "Value");
        assertTrue(map.remove("kEy", "Value"));
        assertFalse(map.containsKey("key"));
    }

    @Test
    public void testPutIfAbsentReturnsExistingValueWhenPresent() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("num", 5);
        Integer existing = map.putIfAbsent("NUM", 10);
        assertEquals(Integer.valueOf(5), existing);
        assertEquals(Integer.valueOf(5), map.get("num"));
    }
}
