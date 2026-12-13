package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveEntry;
import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveString;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveMapTest {

    /* -------------------------------------------------------------
     * Basic put/get/contains/remove semantics for String keys
     * ------------------------------------------------------------- */
    @Test
    public void testStringKeyIsCaseInsensitive() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Foo", 1);
        assertEquals(Integer.valueOf(1), map.get("foo"));
        assertEquals(Integer.valueOf(1), map.get("FOO"));
        assertTrue(map.containsKey("fOo"));
        assertTrue(map.containsKey("Foo"));
        assertEquals(1, map.size());

        // remove using a different case
        Integer removed = map.remove("fOO");
        assertEquals(Integer.valueOf(1), removed);
        assertTrue(map.isEmpty());
    }

    @Test
    public void testNonStringKeyIsUnaffected() {
        CaseInsensitiveMap<Integer, String> map = new CaseInsensitiveMap<>();
        map.put(10, "ten");
        assertEquals("ten", map.get(10));
        assertNull(map.get(11));
        assertTrue(map.containsKey(10));
        assertFalse(map.containsKey(11));
    }

    @Test
    public void testPutObjectMethod() {
        CaseInsensitiveMap<Object, Object> map = new CaseInsensitiveMap<>();
        map.putObject("Key", "value1");
        map.putObject("kEy", "value2"); // should replace previous entry (case‑insensitive)
        assertEquals("value2", map.get("KEY"));
        assertEquals(1, map.size());
    }

    /* -------------------------------------------------------------
     * keySet() behavior
     * ------------------------------------------------------------- */
    @Test
    public void testKeySetContainsAndRemove() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Alpha", "A");
        map.put("Beta", "B");

        Set<String> ks = map.keySet();
        assertTrue(ks.contains("alpha"));
        assertTrue(ks.contains("ALPHA"));
        assertTrue(ks.contains("Beta"));
        assertFalse(ks.contains("Gamma"));

        // remove via keySet using a different case
        assertTrue(ks.remove("ALPHA"));
        assertFalse(map.containsKey("alpha"));
        assertEquals(1, map.size());

        // remove a non‑existent key – should return false and not change size
        assertFalse(ks.remove("delta"));
        assertEquals(1, map.size());
    }

    @Test
    public void testKeySetToArrayPreservesOriginalCase() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        Object[] arr = map.keySet().toArray();
        // order is insertion order for LinkedHashMap backing
        assertArrayEquals(new Object[]{"One", "Two"}, arr);
    }

    @Test
    public void testKeySetRetainAll() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);

        // retain only "b" and "c" (different case)
        List<String> retain = Arrays.asList("b", "c");
        assertTrue(map.keySet().retainAll(retain));

        assertFalse(map.containsKey("A"));
        assertTrue(map.containsKey("b"));
        assertTrue(map.containsKey("C"));
        assertEquals(2, map.size());
    }

    @Test
    public void testKeySetRemoveAll() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("X", "x");
        map.put("Y", "y");
        map.put("Z", "z");

        List<String> toRemove = Arrays.asList("x", "Z"); // mixed case
        assertTrue(map.keySet().removeAll(toRemove));

        assertFalse(map.containsKey("X"));
        assertTrue(map.containsKey("Y"));
        assertFalse(map.containsKey("Z"));
        assertEquals(1, map.size());
    }

    @Test
    public void testKeySetIteratorRemove() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        map.put("Three", 3);

        Iterator<String> it = map.keySet().iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("two".equalsIgnoreCase(k)) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("Two"));
        assertEquals(2, map.size());
    }

    /* -------------------------------------------------------------
     * entrySet() behavior
     * ------------------------------------------------------------- */
    @Test
    public void testEntrySetContainsAndRemove() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "Value");

        Set<Map.Entry<String, String>> es = map.entrySet();
        Map.Entry<String, String> lookup = new AbstractMap.SimpleEntry<>("kEy", "Value");
        assertTrue(es.contains(lookup));

        // remove via entrySet using a different case key
        assertTrue(es.remove(lookup));
        assertTrue(map.isEmpty());
    }

    @Test
    public void testEntrySetRetainAll() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);

        Set<Map.Entry<String, Integer>> keep = new HashSet<>();
        keep.add(new AbstractMap.SimpleEntry<>("a", 1));
        keep.add(new AbstractMap.SimpleEntry<>("c", 4)); // mismatched value, should be removed

        assertTrue(map.entrySet().retainAll(keep));

        // only entry "A" should survive (case‑insensitive key match and equal value)
        assertEquals(1, map.size());
        assertTrue(map.containsKey("A"));
        assertEquals(Integer.valueOf(1), map.get("a"));
    }

    @Test
    public void testEntrySetRemoveAll() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("X", "x");
        map.put("Y", "y");
        map.put("Z", "z");

        Set<Map.Entry<String, String>> toRemove = new HashSet<>();
        toRemove.add(new AbstractMap.SimpleEntry<>("x", "x"));
        toRemove.add(new AbstractMap.SimpleEntry<>("Z", "z"));

        assertTrue(map.entrySet().removeAll(toRemove));

        assertFalse(map.containsKey("X"));
        assertTrue(map.containsKey("Y"));
        assertFalse(map.containsKey("Z"));
        assertEquals(1, map.size());
    }

    @Test
    public void testEntrySetIteratorRemove() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        map.put("Three", 3);

        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if (e.getKey().equalsIgnoreCase("three")) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("Three"));
        assertEquals(2, map.size());
    }

    @Test
    public void testCaseInsensitiveEntryGetKeyReturnsOriginalString() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("MixedCase", "value");
        Map.Entry<String, String> entry = map.entrySet().iterator().next(); // returns CaseInsensitiveEntry
        assertTrue(entry instanceof CaseInsensitiveEntry);
        assertEquals("MixedCase", entry.getKey()); // original case preserved
    }

    /* -------------------------------------------------------------
     * equals() and hashCode()
     * ------------------------------------------------------------- */
    @Test
    public void testMapEqualsAndHashCodeWithDifferentKeyCases() {
        CaseInsensitiveMap<String, Integer> map1 = new CaseInsensitiveMap<>();
        map1.put("KeyOne", 1);
        map1.put("KeyTwo", 2);

        CaseInsensitiveMap<String, Integer> map2 = new CaseInsensitiveMap<>();
        map2.put("keyone", 1);
        map2.put("KEYTWO", 2);

        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));
        assertEquals(map1.hashCode(), map2.hashCode());

        // change a value – equality should break
        map2.put("keyone", 99);
        assertFalse(map1.equals(map2));
    }

    @Test
    public void testEqualsWithNonMapObject() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("a", "b");
        assertFalse(map.equals("not a map"));
    }

    /* -------------------------------------------------------------
     * toString(), clear(), containsValue(), values()
     * ------------------------------------------------------------- */
    @Test
    public void testToStringAndClear() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        String s = map.toString();
        assertThat(s, containsString("One=1"));
        assertThat(s, containsString("Two=2"));

        map.clear();
        assertTrue(map.isEmpty());
        assertEquals("{}", map.toString());
    }

    @Test
    public void testContainsValueAndValuesCollection() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("A", "alpha");
        map.put("B", "beta");
        assertTrue(map.containsValue("alpha"));
        assertFalse(map.containsValue("gamma"));

        Collection<String> values = map.values();
        assertThat(values, containsInAnyOrder("alpha", "beta"));
    }

    /* -------------------------------------------------------------
     * Constructors that wrap existing maps
     * ------------------------------------------------------------- */
    @Test
    public void testWrappingExistingMapWithDifferentImplementations() {
        // TreeMap (ordered)
        TreeMap<String, Integer> tree = new TreeMap<>();
        tree.put("X", 10);
        tree.put("Y", 20);
        CaseInsensitiveMap<String, Integer> wrappedTree = new CaseInsensitiveMap<>(tree);
        assertEquals(Integer.valueOf(10), wrappedTree.get("x"));
        assertEquals(2, wrappedTree.size());

        // ConcurrentHashMap
        ConcurrentHashMap<String, String> ch = new ConcurrentHashMap<>();
        ch.put("Con", "c");
        CaseInsensitiveMap<String, String> wrappedConcurrent = new CaseInsensitiveMap<>(ch);
        assertEquals("c", wrappedConcurrent.get("CON"));
    }

    /* -------------------------------------------------------------
     * CaseInsensitiveString unit behavior
     * ------------------------------------------------------------- */
    @Test
    public void testCaseInsensitiveStringEqualityAndHashCode() {
        CaseInsensitiveString cis1 = new CaseInsensitiveString("Test");
        CaseInsensitiveString cis2 = new CaseInsensitiveString("test");
        CaseInsensitiveString cis3 = new CaseInsensitiveString("TeSt");

        assertEquals(cis1, cis2);
        assertEquals(cis2, cis3);
        assertEquals(cis1.hashCode(), cis2.hashCode());

        // compare to plain String
        assertTrue(cis1.equals("TEST"));
        assertFalse(cis1.equals("different"));
    }

    @Test
    public void testCaseInsensitiveStringCompareTo() {
        CaseInsensitiveString cis = new CaseInsensitiveString("apple");
        assertTrue(cis.compareTo("Banana") < 0);
        assertTrue(cis.compareTo("Apple") == 0);
        assertTrue(cis.compareTo("aardvark") > 0);

        // non‑String comparison – should be less than any non‑String per implementation
        assertTrue(cis.compareTo(new Object()) < 0);
    }

    /* -------------------------------------------------------------
     * putAll handling of CaseInsensitiveEntry entries
     * ------------------------------------------------------------- */
    @Test
    public void testPutAllCopiesOriginalKeyCase() {
        CaseInsensitiveMap<String, String> source = new CaseInsensitiveMap<>();
        source.put("OrigKey", "v1");

        // Build a map whose entry set contains a CaseInsensitiveEntry
        Set<Map.Entry<String, String>> entrySet = source.entrySet();
        Map<String, String> toPut = new HashMap<>();
        for (Map.Entry<String, String> e : entrySet) {
            // wrap entry in a CaseInsensitiveEntry explicitly
            CaseInsensitiveEntry cie = new CaseInsensitiveEntry(e);
            toPut.put(cie.getOriginalKey().toString(), cie.getValue());
        }

        CaseInsensitiveMap<String, String> target = new CaseInsensitiveMap<>();
        target.putAll(toPut);
        // original case should be retained in keySet()
        assertTrue(target.keySet().contains("OrigKey"));
        assertEquals("v1", target.get("origkey"));
    }
}
