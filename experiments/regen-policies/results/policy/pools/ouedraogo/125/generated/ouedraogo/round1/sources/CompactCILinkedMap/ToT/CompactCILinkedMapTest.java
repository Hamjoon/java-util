package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactCILinkedMapTest {

    /** Helper to create a map with given entries (preserves insertion order). */
    private CompactCILinkedMap<String, String> createMap(Object[][] data) {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        for (Object[] pair : data) {
            @SuppressWarnings("unchecked")
            String k = (String) pair[0];
            @SuppressWarnings("unchecked")
            String v = (String) pair[1];
            map.put(k, v);
        }
        return map;
    }

    @Test
    public void testPutAndGetCaseInsensitive() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("KeyOne", "value1");
        assertEquals("value1", map.get("keyone")); // lower‑case lookup
        assertEquals("value1", map.get("KEYONE")); // upper‑case lookup
    }

    @Test
    public void testOverwriteSameKeyDifferentCase() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("Key", "first");
        map.put("kEy", "second");
        // Only one entry should exist because keys are considered equal ignoring case
        assertEquals(1, map.size());
        assertEquals("second", map.get("KEY"));
    }

    @Test
    public void testRemoveCaseInsensitive() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("ToRemove", "gone");
        assertTrue(map.containsKey("toremove"));
        map.remove("TOREMOVE");
        assertFalse(map.containsKey("toremove"));
        assertTrue(map.isEmpty());
    }

    @Test
    public void testContainsKeyCaseInsensitive() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("Exists", "yes");
        assertTrue(map.containsKey("exists"));
        assertTrue(map.containsKey("EXISTS"));
        assertFalse(map.containsKey("missing"));
    }

    @Test
    public void testKeySetPreservesInsertionOrder() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("first", "1");
        map.put("second", "2");
        map.put("third", "3");

        List<String> expected = Arrays.asList("first", "second", "third");
        List<String> actual = new ArrayList<>(map.keySet());

        assertEquals(expected, actual);
    }

    @Test
    public void testMinusCreatesNewMapWithoutKey() {
        CompactCILinkedMap<String, String> original = new CompactCILinkedMap<>();
        original.put("A", "a");
        original.put("B", "b");
        original.put("C", "c");

        Map<String, String> minus = original.minus("b"); // case‑insensitive removal

        // original must stay unchanged
        assertEquals(3, original.size());
        assertTrue(original.containsKey("B"));

        // result must not contain the removed key
        assertEquals(2, minus.size());
        assertFalse(minus.containsKey("B"));
        assertTrue(minus.containsKey("A"));
        assertTrue(minus.containsKey("C"));
    }

    @Test
    public void testPlusCreatesNewMapWithAdditionalKey() {
        CompactCILinkedMap<String, String> base = new CompactCILinkedMap<>();
        base.put("X", "x");
        base.put("Y", "y");

        Map<String, String> plus = base.plus("Z"); // adds key Z with null value

        // base unchanged
        assertEquals(2, base.size());
        assertFalse(base.containsKey("Z"));

        // plus map contains all original entries plus the new one
        assertEquals(3, plus.size());
        assertTrue(plus.containsKey("Z"));
        assertNull(plus.get("Z"));
        assertEquals("x", plus.get("X"));
        assertEquals("y", plus.get("Y"));
    }

    @Test
    public void testEqualsAndHashCodeAreCaseInsensitive() {
        CompactCILinkedMap<String, String> map1 = new CompactCILinkedMap<>();
        map1.put("Alpha", "1");
        map1.put("Beta", "2");

        CompactCILinkedMap<String, String> map2 = new CompactCILinkedMap<>();
        map2.put("alpha", "1");
        map2.put("BETA", "2");

        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));
        assertEquals(map1.hashCode(), map2.hashCode());
    }

    @Test
    public void testClearEmptiesMap() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("One", "1");
        map.put("Two", "2");
        assertFalse(map.isEmpty());
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testPutAllCopiesEntriesCaseInsensitive() {
        Map<String, String> source = new LinkedHashMap<>();
        source.put("First", "1");
        source.put("SECOND", "2");
        source.put("third", "3");

        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.putAll(source);

        // All keys must be accessible regardless of case
        assertEquals("1", map.get("first"));
        assertEquals("2", map.get("second"));
        assertEquals("3", map.get("THIRD"));
        assertEquals(3, map.size());
    }

    @Test
    public void testToStringContainsAllEntries() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("A", "alpha");
        map.put("B", "beta");

        String str = map.toString();
        // Basic sanity check – the string should contain both key/value pairs
        assertThat(str, both(containsString("A=alpha")).and(containsString("B=beta")));
    }

    @Test(expected = NullPointerException.class)
    public void testPutNullKeyThrowsException() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put(null, "nullKey"); // should throw NPE because keys are case‑insensitive
    }

    @Test
    public void testValuesCollectionReflectsCurrentState() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("One", "1");
        map.put("Two", "2");

        Collection<String> values = map.values();
        assertThat(values, containsInAnyOrder("1", "2"));

        // Removing a key must remove the corresponding value from the collection view
        map.remove("ONE");
        assertThat(values, contains("2"));
    }

    @Test
    public void testEntrySetIterationOrderMatchesInsertionOrder() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("first", "1");
        map.put("second", "2");
        map.put("third", "3");

        List<Map.Entry<String, String>> entries = new ArrayList<>();
        for (Map.Entry<String, String> e : map.entrySet()) {
            entries.add(e);
        }

        List<String> keys = new ArrayList<>();
        for (Map.Entry<String, String> e : entries) {
            keys.add(e.getKey());
        }

        assertEquals(Arrays.asList("first", "second", "third"), keys);
    }
}
