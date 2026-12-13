package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.*;

public class CaseInsensitiveMapTest {

    /*----------------------------------------------------------------------
     *  Helper methods
     *----------------------------------------------------------------------*/

    /** Create a map pre‑populated with a few string keys that differ only by case. */
    private CaseInsensitiveMap<String, Integer> createSampleMap() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("tWo", 2);
        map.put("THREE", 3);
        return map;
    }

    /** Returns a map that uses a different backing implementation (e.g., TreeMap). */
    private CaseInsensitiveMap<String, Integer> createTreeBackedMap() {
        Map<String, Integer> source = new TreeMap<>();
        source.put("Alpha", 10);
        source.put("beta", 20);
        return new CaseInsensitiveMap<>(source);
    }

    /*----------------------------------------------------------------------
     *  Constructor tests
     *----------------------------------------------------------------------*/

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
        // capacity is not observable; just ensure no exception is thrown
        map.put("a", "b");
        assertEquals("b", map.get("A")); // case‑insensitive get works
    }

    @Test
    public void testConstructorWithCapacityAndLoadFactor() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(5, 0.75f);
        map.put("Key", "value");
        assertEquals("value", map.get("key"));
    }

    @Test
    public void testCopyConstructorWithSourceAndDestination() {
        Map<String, Integer> source = new HashMap<>();
        source.put("X", 100);
        source.put("y", 200);
        Map<String, Integer> dest = new LinkedHashMap<>();
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>(source, dest);
        // original map (dest) should now contain case‑insensitive keys
        assertEquals(Integer.valueOf(100), map.get("x"));
        assertEquals(Integer.valueOf(200), map.get("Y"));
        // verify that the underlying map holds CaseInsensitiveString instances
        for (Object key : dest.keySet()) {
            assertTrue(key instanceof CaseInsensitiveMap.CaseInsensitiveString);
        }
    }

    @Test
    public void testConstructorWrappingVariousBackingMaps() {
        // TreeMap
        CaseInsensitiveMap<String, Integer> treeMap = createTreeBackedMap();
        assertEquals(Integer.valueOf(10), treeMap.get("ALPHA"));
        assertEquals(Integer.valueOf(20), treeMap.get("BETA"));

        // ConcurrentHashMap
        Map<String, Integer> concurrent = new ConcurrentHashMap<>();
        concurrent.put("cOne", 1);
        concurrent.put("cTwo", 2);
        CaseInsensitiveMap<String, Integer> chi = new CaseInsensitiveMap<>(concurrent);
        assertEquals(Integer.valueOf(1), chi.get("CONE"));
        assertEquals(Integer.valueOf(2), chi.get("Ctwo"));
    }

    /*----------------------------------------------------------------------
     *  Basic map operations (get, put, remove, containsKey, containsValue)
     *----------------------------------------------------------------------*/

    @Test
    public void testPutAndGetWithStringKeys() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Hello", "World");
        assertEquals("World", map.get("hello"));
        assertEquals("World", map.get("HELLO"));
    }

    @Test
    public void testPutAndGetWithNonStringKey() {
        CaseInsensitiveMap<Integer, String> map = new CaseInsensitiveMap<>();
        map.put(42, "Answer");
        assertEquals("Answer", map.get(42));
        assertNull(map.get(41));
    }

    @Test
    public void testPutObjectMethod() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.putObject("Foo", "Bar");
        assertEquals("Bar", map.get("foo"));
    }

    @Test
    public void testContainsKeyCaseInsensitive() {
        CaseInsensitiveMap<String, Integer> map = createSampleMap();
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsKey("TWO"));
        assertTrue(map.containsKey("three"));
        assertFalse(map.containsKey("four"));
    }

    @Test
    public void testRemoveCaseInsensitive() {
        CaseInsensitiveMap<String, Integer> map = createSampleMap();
        Integer removed = map.remove("TWO");
        assertEquals(Integer.valueOf(2), removed);
        assertFalse(map.containsKey("two"));
        assertEquals(2, map.size());
    }

    @Test
    public void testNullKeyHandling() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put(null, "nullValue");
        assertEquals("nullValue", map.get(null));
        assertTrue(map.containsKey(null));
        map.remove(null);
        assertFalse(map.containsKey(null));
    }

    @Test
    public void testContainsValue() {
        CaseInsensitiveMap<String, Integer> map = createSampleMap();
        assertTrue(map.containsValue(1));
        assertFalse(map.containsValue(99));
    }

    /*----------------------------------------------------------------------
     *  putAll and collection views (keySet, entrySet, values)
     *----------------------------------------------------------------------*/

    @Test
    public void testPutAllCopiesEntriesCaseInsensitively() {
        Map<String, Integer> source = new HashMap<>();
        source.put("Alpha", 1);
        source.put("BETA", 2);
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.putAll(source);
        assertEquals(Integer.valueOf(1), map.get("alpha"));
        assertEquals(Integer.valueOf(2), map.get("beta"));
    }

    @Test
    public void testKeySetContainsAndRemove() {
        CaseInsensitiveMap<String, Integer> map = createSampleMap();
        Set<String> keys = map.keySet();

        assertTrue(keys.contains("ONE"));
        assertTrue(keys.contains("Two"));
        assertFalse(keys.contains("four"));

        // remove via keySet
        boolean removed = keys.remove("tWo");
        assertTrue(removed);
        assertFalse(map.containsKey("two"));
        assertEquals(2, map.size());
    }

    @Test
    public void testKeySetRemoveAll() {
        CaseInsensitiveMap<String, Integer> map = createSampleMap();
        Set<String> keys = map.keySet();
        List<String> toRemove = Arrays.asList("ONE", "three");
        boolean changed = keys.removeAll(toRemove);
        assertTrue(changed);
        assertEquals(1, map.size());
        assertTrue(map.containsKey("tWo"));
    }

    @Test
    public void testKeySetRetainAll() {
        CaseInsensitiveMap<String, Integer> map = createSampleMap();
        Set<String> keys = map.keySet();
        List<String> toRetain = Collections.singletonList("tWo");
        boolean changed = keys.retainAll(toRetain);
        assertTrue(changed);
        assertEquals(1, map.size());
        assertTrue(map.containsKey("two"));
    }

    @Test
    public void testKeySetToArrayPreservesOriginalStrings() {
        CaseInsensitiveMap<String, Integer> map = createSampleMap();
        Object[] array = map.keySet().toArray();
        List<String> expected = Arrays.asList("One", "tWo", "THREE");
        assertThat(Arrays.asList(array), containsInAnyOrder(expected.toArray()));
        // ensure no CaseInsensitiveString objects leak out
        for (Object o : array) {
            assertTrue(o instanceof String);
        }
    }

    @Test
    public void testKeySetIteratorReturnsOriginalKeys() {
        CaseInsensitiveMap<String, Integer> map = createSampleMap();
        Iterator<String> it = map.keySet().iterator();
        Set<String> seen = new HashSet<>();
        while (it.hasNext()) {
            String key = it.next();
            seen.add(key);
            // remove the entry via iterator and verify map updates
            if ("tWo".equals(key)) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("tWo"));
        assertEquals(2, map.size());
        assertThat(seen, containsInAnyOrder("One", "tWo", "THREE"));
    }

    @Test
    public void testKeySetHashCodeMatchesUnderlyingKeys() {
        CaseInsensitiveMap<String, Integer> map = createSampleMap();
        int expected = 0;
        for (Object key : map.getWrappedMap().keySet()) {
            expected += key.hashCode();
        }
        assertEquals(expected, map.keySet().hashCode());
    }

    @Test
    public void testEntrySetContainsAndRemove() {
        CaseInsensitiveMap<String, Integer> map = createSampleMap();
        Set<Map.Entry<String, Integer>> entries = map.entrySet();

        Map.Entry<String, Integer> entry = new AbstractMap.SimpleEntry<>("one", 1);
        assertTrue(entries.contains(entry));

        boolean removed = entries.remove(entry);
        assertTrue(removed);
        assertFalse(map.containsKey("ONE"));
        assertEquals(2, map.size());
    }

    @Test
    public void testEntrySetRemoveAllAndRetainAll() {
        CaseInsensitiveMap<String, Integer> map = createSampleMap();
        Set<Map.Entry<String, Integer>> entries = map.entrySet();

        List<Map.Entry<String, Integer>> toRemove = Arrays.asList(
                new AbstractMap.SimpleEntry<>("ONE", 1),
                new AbstractMap.SimpleEntry<>("three", 3)
        );
        boolean changed = entries.removeAll(toRemove);
        assertTrue(changed);
        assertEquals(1, map.size());
        assertTrue(map.containsKey("tWo"));

        // now retain only the remaining entry
        List<Map.Entry<String, Integer>> toRetain = Collections.singletonList(
                new AbstractMap.SimpleEntry<>("tWo", 2)
        );
        changed = entries.retainAll(toRetain);
        assertFalse(changed); // already only that entry
        assertEquals(1, map.size());
    }

    @Test
    public void testEntrySetIteratorWrapsKeysInCaseInsensitiveEntry() {
        CaseInsensitiveMap<String, Integer> map = createSampleMap();
        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            // key should be the original String, not a CaseInsensitiveString
            assertTrue(e.getKey() instanceof String);
            assertFalse(e.getKey() instanceof CaseInsensitiveMap.CaseInsensitiveString);
            // verify setValue writes through to underlying map
            if ("One".equals(e.getKey())) {
                e.setValue(42);
                assertEquals(Integer.valueOf(42), map.get("ONE"));
            }
        }
    }

    @Test
    public void testValuesCollectionReflectsMapChanges() {
        CaseInsensitiveMap<String, Integer> map = createSampleMap();
        Collection<Integer> values = map.values();
        assertTrue(values.contains(1));
        assertTrue(values.contains(2));
        assertTrue(values.contains(3));

        map.put("Four", 4);
        assertTrue(values.contains(4));

        map.remove("Two");
        assertFalse(values.contains(2));
    }

    /*----------------------------------------------------------------------
     *  Equality, hashCode, toString, clear
     *----------------------------------------------------------------------*/

    @Test
    public void testEqualsIsCaseInsensitiveForKeysAndValues() {
        CaseInsensitiveMap<String, Integer> a = createSampleMap();
        CaseInsensitiveMap<String, Integer> b = new CaseInsensitiveMap<>();
        b.put("ONE", 1);
        b.put("two", 2);
        b.put("three", 3);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsHandlesDifferentValues() {
        CaseInsensitiveMap<String, Integer> a = createSampleMap();
        CaseInsensitiveMap<String, Integer> b = new CaseInsensitiveMap<>();
        b.putAll(a);
        b.put("ONE", 99); // change a value
        assertFalse(a.equals(b));
    }

    @Test
    public void testHashCodeConsistentWithUnderlyingMap() {
        CaseInsensitiveMap<String, Integer> map = createSampleMap();
        int expected = 0;
        for (Map.Entry<String, Integer> e : map.getWrappedMap().entrySet()) {
            Object key = e.getKey();
            Object value = e.getValue();
            int hKey = (key == null) ? 0 : key.hashCode();
            int hVal = (value == null) ? 0 : value.hashCode();
            expected += hKey ^ hVal;
        }
        assertEquals(expected, map.hashCode());
    }

    @Test
    public void testToStringDelegatesToWrappedMap() {
        CaseInsensitiveMap<String, Integer> map = createSampleMap();
        String expected = map.getWrappedMap().toString();
        assertEquals(expected, map.toString());
    }

    @Test
    public void testClearEmptiesMap() {
        CaseInsensitiveMap<String, Integer> map = createSampleMap();
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    /*----------------------------------------------------------------------
     *  CaseInsensitiveEntry specific tests
     *----------------------------------------------------------------------*/

    @Test
    public void testCaseInsensitiveEntryGetKeyReturnsOriginalString() {
        CaseInsensitiveMap<String, Integer> map = createSampleMap();
        Map.Entry<String, Integer> raw = map.getWrappedMap().entrySet().iterator().next(); // raw entry with CaseInsensitiveString key
        CaseInsensitiveMap<String, Integer>.CaseInsensitiveEntry cie = map.new CaseInsensitiveEntry(raw);
        Object key = cie.getKey();
        assertTrue(key instanceof String);
        // ensure it equals the original string (preserving case)
        assertEquals(((CaseInsensitiveMap.CaseInsensitiveString) raw.getKey()).toString(), key);
    }

    @Test
    public void testCaseInsensitiveEntrySetValueWritesThrough() {
        CaseInsensitiveMap<String, Integer> map = createSampleMap();
        Map.Entry<String, Integer> raw = map.getWrappedMap().entrySet().iterator().next();
        CaseInsensitiveMap<String, Integer>.CaseInsensitiveEntry cie = map.new CaseInsensitiveEntry(raw);
        cie.setValue(999);
        assertEquals(Integer.valueOf(999), map.get(cie.getOriginalKey()));
    }

    /*----------------------------------------------------------------------
     *  CaseInsensitiveString specific tests
     *----------------------------------------------------------------------*/

    @Test
    public void testCaseInsensitiveStringEquality() {
        CaseInsensitiveMap.CaseInsensitiveString s1 = new CaseInsensitiveMap.CaseInsensitiveString("Hello");
        CaseInsensitiveMap.CaseInsensitiveString s2 = new CaseInsensitiveMap.CaseInsensitiveString("hello");
        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());
        assertTrue(s1.equals("HELLO"));
    }

    @Test
    public void testCaseInsensitiveStringComparison() {
        CaseInsensitiveMap.CaseInsensitiveString s1 = new CaseInsensitiveMap.CaseInsensitiveString("apple");
        CaseInsensitiveMap.CaseInsensitiveString s2 = new CaseInsensitiveMap.CaseInsensitiveString("Banana");
        assertTrue(s1.compareTo(s2) < 0);
        assertTrue(s2.compareTo("apple") > 0);
    }

    @Test
    public void testCaseInsensitiveStringHashCodeMatchesUtility() {
        // The hash is computed by StringUtilities.hashCodeIgnoreCase which we cannot call directly.
        // Instead we verify the contract: equal strings (ignoring case) have equal hash codes.
        CaseInsensitiveMap.CaseInsensitiveString s1 = new CaseInsensitiveMap.CaseInsensitiveString("CaseTest");
        CaseInsensitiveMap.CaseInsensitiveString s2 = new CaseInsensitiveMap.CaseInsensitiveString("casetest");
        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());
    }

    @Test
    public void testCaseInsensitiveStringToStringPreservesOriginal() {
        String original = "OriginalCase";
        CaseInsensitiveMap.CaseInsensitiveString cis = new CaseInsensitiveMap.CaseInsensitiveString(original);
        assertEquals(original, cis.toString());
    }

    /*----------------------------------------------------------------------
     *  Interaction between map and collection views after modifications
     *----------------------------------------------------------------------*/

    @Test
    public void testKeySetAndEntrySetReflectConcurrentModifications() {
        CaseInsensitiveMap<String, Integer> map = createSampleMap();
        Set<String> keys = map.keySet();
        Set<Map.Entry<String, Integer>> entries = map.entrySet();

        // remove via key set
        keys.remove("ONE");
        assertFalse(map.containsKey("one"));
        assertEquals(2, map.size());

        // entry set should now have size 2 as well
        assertEquals(2, entries.size());

        // add a new entry via map
        map.put("Four", 4);
        assertTrue(keys.contains("Four"));
        assertTrue(entries.contains(new AbstractMap.SimpleEntry<>("Four", 4)));
    }
}
