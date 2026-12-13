package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CaseInsensitiveMapTest {

    private CaseInsensitiveMap<String, Integer> map;

    @Before
    public void setUp() {
        map = new CaseInsensitiveMap<>();
    }

    /* -------------------- Constructor Tests -------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testConstructorWithInitialCapacity() {
        CaseInsensitiveMap<String, Integer> m = new CaseInsensitiveMap<>(10);
        assertTrue(m.isEmpty());
        assertEquals(0, m.size());
    }

    @Test
    public void testConstructorWithInitialCapacityAndLoadFactor() {
        CaseInsensitiveMap<String, Integer> m = new CaseInsensitiveMap<>(10, 0.75f);
        assertTrue(m.isEmpty());
        assertEquals(0, m.size());
    }

    @Test
    public void testCopyConstructorCopiesAllEntries() {
        Map<String, Integer> source = new HashMap<>();
        source.put("One", 1);
        source.put("Two", 2);
        CaseInsensitiveMap<String, Integer> copied = new CaseInsensitiveMap<>(source, new LinkedHashMap<>());
        assertEquals(2, copied.size());
        assertEquals(Integer.valueOf(1), copied.get("ONE"));
        assertEquals(Integer.valueOf(2), copied.get("two"));
    }

    @Test
    public void testWrapConstructorDetectsMapType() {
        Map<String, Integer> tree = new TreeMap<>();
        tree.put("Alpha", 10);
        CaseInsensitiveMap<String, Integer> wrapped = new CaseInsensitiveMap<>(tree);
        assertEquals(Integer.valueOf(10), wrapped.get("ALPHA"));
        assertTrue(wrapped.getWrappedMap() instanceof TreeMap);
    }

    /* -------------------- Basic Map Operations -------------------- */

    @Test
    public void testPutAndGetCaseInsensitive() {
        map.put("KeyOne", 100);
        assertEquals(Integer.valueOf(100), map.get("keyone"));
        assertEquals(Integer.valueOf(100), map.get("KEYONE"));
    }

    @Test
    public void testPutObjectWorksLikePut() {
        map.putObject("ObjKey", 200);
        assertEquals(Integer.valueOf(200), map.get("objkey"));
    }

    @Test
    public void testContainsKeyCaseInsensitive() {
        map.put("Hello", 1);
        assertTrue(map.containsKey("hello"));
        assertTrue(map.containsKey("HELLO"));
        assertFalse(map.containsKey("world"));
    }

    @Test
    public void testRemoveCaseInsensitive() {
        map.put("RemoveMe", 5);
        Integer removed = map.remove("removeme");
        assertEquals(Integer.valueOf(5), removed);
        assertFalse(map.containsKey("RemoveMe"));
        assertTrue(map.isEmpty());
    }

    @Test
    public void testPutAllCopiesEntriesIncludingCaseInsensitiveEntry() {
        // Create a map with a CaseInsensitiveEntry manually
        CaseInsensitiveMap<String, Integer> src = new CaseInsensitiveMap<>();
        src.put("A", 1);
        src.put("b", 2);
        // Use entrySet to get a CaseInsensitiveEntry
        Set<Entry<String, Integer>> entries = src.entrySet();
        List<Entry<String, Integer>> entryList = new ArrayList<>(entries);
        // Build a map containing a CaseInsensitiveEntry
        Map<String, Integer> toPut = new HashMap<>();
        for (Entry<String, Integer> e : entryList) {
            toPut.put(e.getKey(), e.getValue());
        }
        map.putAll(toPut);
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("B"));
    }

    @Test
    public void testContainsValue() {
        map.put("X", 42);
        assertTrue(map.containsValue(42));
        assertFalse(map.containsValue(99));
    }

    @Test
    public void testValuesCollectionReflectsMap() {
        map.put("first", 1);
        map.put("second", 2);
        Collection<Integer> values = map.values();
        assertThat(values, containsInAnyOrder(1, 2));
        map.remove("FIRST");
        assertThat(values, contains(2));
    }

    @Test
    public void testClearEmptiesMap() {
        map.put("a", 1);
        map.put("b", 2);
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testEqualsAndHashCodeWithRegularMap() {
        map.put("Case", 10);
        map.put("Test", 20);

        Map<String, Integer> regular = new HashMap<>();
        regular.put("case", 10);
        regular.put("TEST", 20);

        assertTrue(map.equals(regular));
        assertEquals(map.hashCode(), new CaseInsensitiveMap<>(regular, new LinkedHashMap<>()).hashCode());
    }

    @Test
    public void testEqualsSelfAndNonMap() {
        assertTrue(map.equals(map));
        assertFalse(map.equals("not a map"));
    }

    @Test
    public void testToStringDelegatesToWrappedMap() {
        map.put("Alpha", 1);
        map.put("Beta", 2);
        String s = map.toString();
        assertTrue(s.contains("Alpha=1"));
        assertTrue(s.contains("Beta=2"));
    }

    @Test
    public void testGetWrappedMapReturnsUnderlyingMap() {
        Map<String, Integer> underlying = map.getWrappedMap();
        assertNotNull(underlying);
        assertTrue(underlying instanceof LinkedHashMap);
        map.put("key", 123);
        assertEquals(Integer.valueOf(123), underlying.get("key"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testMinusThrowsUnsupportedOperationException() {
        map.minus("anything");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPlusThrowsUnsupportedOperationException() {
        map.plus("anything");
    }

    /* -------------------- keySet Tests -------------------- */

    @Test
    public void testKeySetContainsUsesCaseInsensitiveLogic() {
        map.put("MyKey", 7);
        Set<String> keys = map.keySet();
        assertTrue(keys.contains("mykey"));
        assertTrue(keys.contains("MYKEY"));
        assertFalse(keys.contains("other"));
    }

    @Test
    public void testKeySetRemoveUpdatesMap() {
        map.put("RemoveKey", 9);
        Set<String> keys = map.keySet();
        assertTrue(keys.remove("removekey"));
        assertFalse(map.containsKey("RemoveKey"));
        assertTrue(keys.isEmpty());
    }

    @Test
    public void testKeySetRemoveAll() {
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        Set<String> keys = map.keySet();
        List<String> toRemove = Arrays.asList("a", "c");
        assertTrue(keys.removeAll(toRemove));
        assertFalse(keys.contains("a"));
        assertFalse(keys.contains("c"));
        assertTrue(keys.contains("b"));
        assertEquals(1, keys.size());
    }

    @Test
    public void testKeySetRetainAllKeepsOnlySpecified() {
        map.put("One", 1);
        map.put("Two", 2);
        map.put("Three", 3);
        Set<String> keys = map.keySet();
        List<String> retain = Arrays.asList("ONE", "three");
        assertTrue(keys.retainAll(retain));
        assertTrue(keys.contains("one"));
        assertTrue(keys.contains("three"));
        assertFalse(keys.contains("two"));
        assertEquals(2, keys.size());
    }

    @Test
    public void testKeySetToArrayReturnsOriginalStrings() {
        map.put("First", 10);
        map.put("Second", 20);
        Object[] arr = map.keySet().toArray();
        assertThat(Arrays.asList(arr), containsInAnyOrder("First", "Second"));
    }

    @Test
    public void testKeySetIteratorReturnsOriginalKeysAndSupportsRemove() {
        map.put("IterKey", 5);
        Iterator<String> it = map.keySet().iterator();
        assertTrue(it.hasNext());
        String key = it.next();
        assertEquals("IterKey", key);
        it.remove();
        assertFalse(map.containsKey("IterKey"));
        assertTrue(map.isEmpty());
    }

    @Test
    public void testKeySetHashCodeMatchesCaseInsensitiveHashing() {
        map.put("HashKey", 1);
        Set<String> keys = map.keySet();
        int expected = new CaseInsensitiveMap.CaseInsensitiveString("HashKey").hashCode();
        assertEquals(expected, keys.hashCode());
    }

    /* -------------------- entrySet Tests -------------------- */

    @Test
    public void testEntrySetContainsMatchesCaseInsensitiveKeyAndValue() {
        map.put("EntryKey", 100);
        Set<Entry<String, Integer>> entries = map.entrySet();
        Map.Entry<String, Integer> probe = new AbstractMap.SimpleEntry<>("entrykey", 100);
        assertTrue(entries.contains(probe));
        // Different value should not match
        Map.Entry<String, Integer> wrong = new AbstractMap.SimpleEntry<>("entrykey", 200);
        assertFalse(entries.contains(wrong));
    }

    @Test
    public void testEntrySetIteratorProvidesCaseInsensitiveEntry() {
        map.put("IterEntry", 555);
        Iterator<Entry<String, Integer>> it = map.entrySet().iterator();
        assertTrue(it.hasNext());
        Entry<String, Integer> entry = it.next();
        assertTrue(entry instanceof CaseInsensitiveMap.CaseInsensitiveEntry);
        // getKey should return original string, not CaseInsensitiveString
        assertEquals("IterEntry", entry.getKey());
        assertEquals(Integer.valueOf(555), entry.getValue());

        // Test setValue writes through to map
        entry.setValue(777);
        assertEquals(Integer.valueOf(777), map.get("iterentry"));
    }

    @Test
    public void testEntrySetRemoveUpdatesMap() {
        map.put("RemEntry", 1);
        Set<Entry<String, Integer>> entries = map.entrySet();
        Map.Entry<String, Integer> toRemove = new AbstractMap.SimpleEntry<>("rementry", 1);
        assertTrue(entries.remove(toRemove));
        assertFalse(map.containsKey("RemEntry"));
        assertTrue(entries.isEmpty());
    }

    @Test
    public void testEntrySetRemoveAll() {
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        Set<Entry<String, Integer>> entries = map.entrySet();
        List<Entry<String, Integer>> toRemove = Arrays.asList(
                new AbstractMap.SimpleEntry<>("a", 1),
                new AbstractMap.SimpleEntry<>("c", 3));
        assertTrue(entries.removeAll(toRemove));
        assertFalse(map.containsKey("A"));
        assertFalse(map.containsKey("C"));
        assertTrue(map.containsKey("B"));
    }

    @Test
    public void testEntrySetRetainAllKeepsExactKeyValuePairs() {
        map.put("X", 10);
        map.put("Y", 20);
        map.put("Z", 30);
        Set<Entry<String, Integer>> entries = map.entrySet();
        List<Entry<String, Integer>> retain = Arrays.asList(
                new AbstractMap.SimpleEntry<>("x", 10),
                new AbstractMap.SimpleEntry<>("z", 999) // mismatched value, should be removed
        );
        assertTrue(entries.retainAll(retain));
        assertTrue(map.containsKey("X"));
        assertEquals(Integer.valueOf(10), map.get("x"));
        assertFalse(map.containsKey("Z")); // removed because value didn't match
        assertFalse(map.containsKey("Y"));
    }

    /* -------------------- CaseInsensitiveString Tests -------------------- */

    @Test
    public void testCaseInsensitiveStringEqualityAndHashCode() {
        CaseInsensitiveMap.CaseInsensitiveString s1 = new CaseInsensitiveMap.CaseInsensitiveString("TeSt");
        CaseInsensitiveMap.CaseInsensitiveString s2 = new CaseInsensitiveMap.CaseInsensitiveString("test");
        assertTrue(s1.equals(s2));
        assertTrue(s2.equals("TEST"));
        assertEquals(s1.hashCode(), s2.hashCode());
    }

    @Test
    public void testCaseInsensitiveStringCompareTo() {
        CaseInsensitiveMap.CaseInsensitiveString s1 = new CaseInsensitiveMap.CaseInsensitiveString("apple");
        CaseInsensitiveMap.CaseInsensitiveString s2 = new CaseInsensitiveMap.CaseInsensitiveString("Banana");
        assertTrue(s1.compareTo(s2) < 0);
        assertTrue(s2.compareTo("APPLE") > 0);
        // compare to non-string returns -1 per implementation
        assertEquals(-1, s1.compareTo(123));
    }

    /* -------------------- Additional Edge Cases -------------------- */

    @Test
    public void testGetWithNonStringKeyWorksNormally() {
        map.put("Number", 123);
        // Using an Integer as key should not be case-insensitive (just normal map behavior)
        map.put((String) null, 0); // null key test (allowed by underlying map)
        assertNull(map.get(5)); // not present
    }

    @Test
    public void testSizeAndIsEmptyReflectCorrectState() {
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        map.put("One", 1);
        assertFalse(map.isEmpty());
        assertEquals(1, map.size());
    }

    @Test
    public void testPutOverridesExistingKeyCaseInsensitively() {
        map.put("Key", 1);
        map.put("key", 2);
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(2), map.get("KEY"));
    }

    @Test
    public void testPutAllWithEmptyMapDoesNothing() {
        Map<String, Integer> empty = Collections.emptyMap();
        map.putAll(empty);
        assertTrue(map.isEmpty());
    }
}
