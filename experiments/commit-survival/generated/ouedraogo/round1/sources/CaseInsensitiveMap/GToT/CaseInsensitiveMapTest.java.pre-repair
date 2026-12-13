package com.cedarsoftware.util;

import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveMapTest {

    /* -----------------------------------------------------------------------
     * Helper methods
     * ----------------------------------------------------------------------- */
    private CaseInsensitiveMap<String, Integer> createMap(Object... pairs) {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            map.put((String) pairs[i], (Integer) pairs[i + 1]);
        }
        return map;
    }

    /* -----------------------------------------------------------------------
     * 1. Basic put / get / containsKey (String keys, case‑insensitive)
     * ----------------------------------------------------------------------- */
    @Test
    public void testPutGetContainsKey_StringCaseInsensitive() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("keyTwo", 2);

        // Different case should retrieve same values
        assertEquals(Integer.valueOf(1), map.get("keyone"));
        assertEquals(Integer.valueOf(2), map.get("KEYTWO"));

        // containsKey should be case‑insensitive
        assertTrue(map.containsKey("KEYONE"));
        assertTrue(map.containsKey("keYtWo"));
        assertFalse(map.containsKey("nonexistent"));
    }

    /* -----------------------------------------------------------------------
     * 2. Non‑String keys behave normally
     * ----------------------------------------------------------------------- */
    @Test
    public void testNonStringKeyBehaviour() {
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        map.put(123, "intKey");
        map.put(true, "boolKey");

        assertEquals("intKey", map.get(123));
        assertEquals("boolKey", map.get(true));
        assertTrue(map.containsKey(123));
        assertFalse(map.containsKey("123")); // String "123" is not the same key
    }

    /* -----------------------------------------------------------------------
     * 3. Null key and null value handling
     * ----------------------------------------------------------------------- */
    @Test
    public void testNullKeyAndValue() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put(null, "nullKey");
        map.put("nullValue", null);

        assertEquals("nullKey", map.get(null));
        assertNull(map.get("nullValue"));
        assertTrue(map.containsKey(null));
        assertTrue(map.containsKey("nullValue"));
    }

    /* -----------------------------------------------------------------------
     * 4. putObject – same semantics as put but accepts Object parameters
     * ----------------------------------------------------------------------- */
    @Test
    public void testPutObject() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.putObject("AbC", "value1");
        map.putObject("abc", "value2"); // should replace previous entry (case‑insensitive)

        assertEquals("value2", map.get("ABC"));
        assertEquals(1, map.size());
    }

    /* -----------------------------------------------------------------------
     * 5. putAll – including handling of CaseInsensitiveEntry entries
     * ----------------------------------------------------------------------- */
    @Test
    public void testPutAllWithCaseInsensitiveEntries() {
        // source map with normal entries
        Map<String, Integer> src = new HashMap<>();
        src.put("One", 1);
        src.put("Two", 2);

        // Create a CaseInsensitiveMap and obtain its entrySet (contains CaseInsensitiveEntry)
        CaseInsensitiveMap<String, Integer> srcCIM = new CaseInsensitiveMap<>(src);
        Set<Map.Entry<String, Integer>> entrySet = srcCIM.entrySet();

        // Build a new map containing those entries (they are CaseInsensitiveEntry objects)
        Map<String, Integer> wrapper = new HashMap<>();
        for (Map.Entry<String, Integer> e : entrySet) {
            wrapper.put(e.getKey(), e.getValue());
        }

        // Destination map
        CaseInsensitiveMap<String, Integer> dest = new CaseInsensitiveMap<>();
        dest.putAll(wrapper);

        // Verify case‑insensitivity
        assertEquals(Integer.valueOf(1), dest.get("one"));
        assertEquals(Integer.valueOf(2), dest.get("TWO"));
        assertEquals(2, dest.size());
    }

    /* -----------------------------------------------------------------------
     * 6. remove – case‑insensitive removal
     * ----------------------------------------------------------------------- */
    @Test
    public void testRemoveCaseInsensitive() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Alpha", "A");
        map.put("Beta", "B");

        assertEquals("A", map.remove("ALPHA"));
        assertFalse(map.containsKey("alpha"));
        assertEquals(1, map.size());
    }

    /* -----------------------------------------------------------------------
     * 7. size, isEmpty, clear, values, containsValue
     * ----------------------------------------------------------------------- */
    @Test
    public void testSizeIsEmptyClearValuesContainsValue() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        map.put("x", "X");
        map.put("y", "Y");
        assertFalse(map.isEmpty());
        assertEquals(2, map.size());

        Collection<String> vals = map.values();
        assertThat(vals, containsInAnyOrder("X", "Y"));
        assertTrue(map.containsValue("X"));
        assertFalse(map.containsValue("Z"));

        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    /* -----------------------------------------------------------------------
     * 8. equals and hashCode – map equality is case‑insensitive for keys
     * ----------------------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCode() {
        CaseInsensitiveMap<String, Integer> map1 = new CaseInsensitiveMap<>();
        map1.put("Key", 10);
        map1.put("Another", 20);

        CaseInsensitiveMap<String, Integer> map2 = new CaseInsensitiveMap<>();
        map2.put("key", 10);          // different case
        map2.put("another", 20);

        assertTrue(map1.equals(map2));
        assertEquals(map1.hashCode(), map2.hashCode());

        // Different values -> not equal
        map2.put("another", 30);
        assertFalse(map1.equals(map2));
    }

    /* -----------------------------------------------------------------------
     * 9. toString – delegated to underlying map
     * ----------------------------------------------------------------------- */
    @Test
    public void testToString() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("A", 1);
        map.put("B", 2);
        String s = map.toString();
        assertTrue(s.contains("A=1"));
        assertTrue(s.contains("B=2"));
    }

    /* -----------------------------------------------------------------------
     * 10. Deprecated operations – minus and plus throw UnsupportedOperationException
     * ----------------------------------------------------------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testMinusUnsupported() {
        new CaseInsensitiveMap<>().minus("any");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPlusUnsupported() {
        new CaseInsensitiveMap<>().plus("any");
    }

    /* -----------------------------------------------------------------------
     * 11. getWrappedMap – returns internal map instance
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetWrappedMap() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("test", "value");
        Map<String, String> wrapped = map.getWrappedMap();

        // The wrapped map should contain the CaseInsensitiveString key internally
        assertEquals(1, wrapped.size());
        Object internalKey = wrapped.keySet().iterator().next();
        assertTrue(internalKey instanceof CaseInsensitiveMap.CaseInsensitiveString);
        assertEquals("test", internalKey.toString());
    }

    /* -----------------------------------------------------------------------
     * 12. keySet – iteration returns original String keys, removal works case‑insensitively,
     *     retainAll / removeAll behaviours
     * ----------------------------------------------------------------------- */
    @Test
    public void testKeySetBasicOperations() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        map.put("Three", 3);

        Set<String> ks = map.keySet();

        // iterator should give original strings
        List<String> iterated = new ArrayList<>();
        for (String k : ks) {
            iterated.add(k);
        }
        assertThat(iterated, containsInAnyOrder("One", "Two", "Three"));

        // remove via keySet (case‑insensitive)
        assertTrue(ks.remove("tWo"));
        assertFalse(map.containsKey("Two"));
        assertEquals(2, map.size());

        // removeAll
        ks.removeAll(Arrays.asList("ONE", "nonexistent"));
        assertFalse(map.containsKey("One"));
        assertEquals(1, map.size());

        // retainAll – keep only "Three"
        ks.retainAll(Collections.singleton("THREE"));
        assertTrue(map.containsKey("Three"));
        assertEquals(1, map.size());
    }

    /* -----------------------------------------------------------------------
     * 13. entrySet – contains, remove, retainAll, removeAll, iterator returns
     *     CaseInsensitiveEntry with original key
     * ----------------------------------------------------------------------- */
    @Test
    public void testEntrySetOperations() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Alpha", "A");
        map.put("Beta", "B");

        Set<Map.Entry<String, String>> es = map.entrySet();

        // contains: use a normal Map.Entry
        Map.Entry<String, String> sample = new AbstractMap.SimpleEntry<>("alpha", "A");
        assertTrue(es.contains(sample));

        // iterator returns CaseInsensitiveEntry whose getKey() is original string
        Iterator<Map.Entry<String, String>> it = es.iterator();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            assertTrue(e instanceof CaseInsensitiveMap.CaseInsensitiveEntry);
            assertTrue(e.getKey() instanceof String);
            assertFalse(e.getKey() instanceof CaseInsensitiveMap.CaseInsensitiveString);
        }

        // remove via entrySet (case‑insensitive key)
        Map.Entry<String, String> toRemove = new AbstractMap.SimpleEntry<>("BETA", "B");
        assertTrue(es.remove(toRemove));
        assertFalse(map.containsKey("Beta"));
        assertEquals(1, map.size());

        // add back for further tests
        map.put("Beta", "B");

        // retainAll – keep only entry with key "Alpha"
        Set<Map.Entry<String, String>> retain = new HashSet<>();
        retain.add(new AbstractMap.SimpleEntry<>("Alpha", "A"));
        assertTrue(es.retainAll(retain));
        assertTrue(map.containsKey("Alpha"));
        assertFalse(map.containsKey("Beta"));
        assertEquals(1, map.size());

        // removeAll – clear remaining entry
        assertTrue(es.removeAll(retain));
        assertTrue(map.isEmpty());
    }

    /* -----------------------------------------------------------------------
     * 14. CaseInsensitiveString – equals, hashCode, compareTo
     * ----------------------------------------------------------------------- */
    @Test
    public void testCaseInsensitiveStringBehaviour() {
        CaseInsensitiveMap.CaseInsensitiveString cis1 = new CaseInsensitiveMap.CaseInsensitiveString("Hello");
        CaseInsensitiveMap.CaseInsensitiveString cis2 = new CaseInsensitiveMap.CaseInsensitiveString("hello");
        CaseInsensitiveMap.CaseInsensitiveString cis3 = new CaseInsensitiveMap.CaseInsensitiveString("World");

        // equals with same case and different case
        assertTrue(cis1.equals(cis2));
        assertTrue(cis2.equals("HeLLo"));
        assertFalse(cis1.equals(cis3));
        assertFalse(cis1.equals(null));

        // hashCode must be case‑insensitive
        assertEquals(cis1.hashCode(), cis2.hashCode());

        // compareTo
        assertEquals(0, cis1.compareTo(cis2));
        assertTrue(cis1.compareTo(cis3) < 0);
        assertTrue(cis3.compareTo(cis1) > 0);
        assertEquals(-1, cis1.compareTo(123)); // non‑String comparison returns -1 per implementation
    }

    /* -----------------------------------------------------------------------
     * 15. CaseInsensitiveEntry – getKey returns original String, setValue updates map
     * ----------------------------------------------------------------------- */
    @Test
    public void testCaseInsensitiveEntryKeyAndSetValue() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 10);

        // Obtain the entry via entrySet iterator
        Map.Entry<String, Integer> entry = map.entrySet().iterator().next();
        assertTrue(entry instanceof CaseInsensitiveMap.CaseInsensitiveEntry);

        // getKey should be the original String, not CaseInsensitiveString
        assertEquals("Key", entry.getKey());

        // setValue should modify the underlying map
        ((CaseInsensitiveMap.CaseInsensitiveEntry) entry).setValue(20);
        assertEquals(Integer.valueOf(20), map.get("key"));
    }
}
