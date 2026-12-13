package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactCIHashMapTest {

    /* ----------------------------------------------------------------------
     * Helper to create a map with some initial entries (case‑mixed)
     * ---------------------------------------------------------------------- */
    private CompactCIHashMap<String, String> createSampleMap() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("First", "1");
        map.put("second", "2");
        map.put("THIRD", "3");
        return map;
    }

    /* ----------------------------------------------------------------------
     * Constructor tests
     * ---------------------------------------------------------------------- */
    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        assertTrue("Map should be empty after default construction", map.isEmpty());
        assertEquals("Size should be 0", 0, map.size());
    }

    @Test
    public void testCopyConstructorCopiesAllEntriesCaseInsensitive() {
        Map<String, String> source = new HashMap<>();
        source.put("Alpha", "A");
        source.put("beta", "B");
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>(source);

        // original entries must be present (case‑insensitive)
        assertEquals("A", map.get("ALPHA"));
        assertEquals("B", map.get("BETA"));
        assertEquals(2, map.size());
    }

    /* ----------------------------------------------------------------------
     * Basic put / get / containsKey (case‑insensitivity)
     * ---------------------------------------------------------------------- */
    @Test
    public void testPutAndGetAreCaseInsensitive() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("KeyOne", "value1");

        assertEquals("value1", map.get("keyone"));
        assertEquals("value1", map.get("KEYONE"));
        assertTrue(map.containsKey("kEyOnE"));
    }

    @Test
    public void testPutOverridesExistingKeyRegardlessOfCase() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("Test", "first");
        map.put("tEsT", "second"); // same logical key, different case

        assertEquals(1, map.size());
        assertEquals("second", map.get("TEST"));
    }

    /* ----------------------------------------------------------------------
     * Remove (case‑insensitive) and size changes
     * ---------------------------------------------------------------------- */
    @Test
    public void testRemoveIsCaseInsensitive() {
        CompactCIHashMap<String, String> map = createSampleMap();

        String removed = map.remove("first"); // lower‑case
        assertEquals("1", removed);
        assertFalse(map.containsKey("FIRST"));
        assertEquals(2, map.size());
    }

    /* ----------------------------------------------------------------------
     * Null handling – the underlying CaseInsensitiveMap does not accept null keys
     * ---------------------------------------------------------------------- */
    @Test
    public void testPutNullKeyThrowsNPE() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        try {
            map.put(null, "nullValue");
            fail("Expected NullPointerException when putting null key");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }

    @Test
    public void testGetNullKeyThrowsNPE() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("notnull", "x");
        try {
            map.get(null);
            fail("Expected NullPointerException when getting null key");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }

    @Test
    public void testContainsKeyNullThrowsNPE() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("a", "b");
        try {
            map.containsKey(null);
            fail("Expected NullPointerException when checking containsKey(null)");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }

    /* ----------------------------------------------------------------------
     * putAll – should respect case‑insensitivity for all supplied entries
     * ---------------------------------------------------------------------- */
    @Test
    public void testPutAllMergesCaseInsensitive() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("One", "1");
        Map<String, String> other = new HashMap<>();
        other.put("ONE", "one"); // same logical key, different case
        other.put("Two", "2");
        map.putAll(other);

        assertEquals(2, map.size()); // "One"/"ONE" merged
        assertEquals("one", map.get("one"));
        assertEquals("2", map.get("two"));
    }

    /* ----------------------------------------------------------------------
     * clear / isEmpty
     * ---------------------------------------------------------------------- */
    @Test
    public void testClearEmptiesMap() {
        CompactCIHashMap<String, String> map = createSampleMap();
        assertFalse(map.isEmpty());
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    /* ----------------------------------------------------------------------
     * minus – returns a new map without the specified key (case‑insensitive)
     * ---------------------------------------------------------------------- */
    @Test
    public void testMinusRemovesKeyCaseInsensitive() {
        CompactCIHashMap<String, String> map = createSampleMap();
        Map<String, String> result = map.minus("SECOND"); // upper case

        // original map unchanged
        assertEquals(3, map.size());
        // result map does not contain the key
        assertFalse(result.containsKey("second"));
        assertEquals(2, result.size());
        // other keys still present
        assertTrue(result.containsKey("first"));
        assertTrue(result.containsKey("THIRD"));
    }

    /* ----------------------------------------------------------------------
     * plus – adds a map or entry to the current map and returns a new map
     * ---------------------------------------------------------------------- */
    @Test
    public void testPlusAddsEntriesAndIsCaseInsensitive() {
        CompactCIHashMap<String, String> map = createSampleMap();
        Map<String, String> extra = Collections.singletonMap("FoUrTh", "4");
        Map<String, String> result = map.plus(extra);

        // original unchanged
        assertEquals(3, map.size());
        // result contains all original + new entry
        assertEquals(4, result.size());
        assertEquals("4", result.get("fourth"));
        assertTrue(result.containsKey("FOURTH"));
    }

    /* ----------------------------------------------------------------------
     * equals / hashCode – logical equality should be case‑insensitive
     * ---------------------------------------------------------------------- */
    @Test
    public void testEqualsIsCaseInsensitive() {
        CompactCIHashMap<String, String> map1 = new CompactCIHashMap<>();
        map1.put("Key", "value");

        CompactCIHashMap<String, String> map2 = new CompactCIHashMap<>();
        map2.put("kEy", "value");

        assertTrue(map1.equals(map2));
        assertEquals(map1.hashCode(), map2.hashCode());
    }

    @Test
    public void testEqualsWithDifferentValuesIsFalse() {
        CompactCIHashMap<String, String> map1 = new CompactCIHashMap<>();
        map1.put("Key", "value1");

        CompactCIHashMap<String, String> map2 = new CompactCIHashMap<>();
        map2.put("key", "value2");

        assertFalse(map1.equals(map2));
    }

    /* ----------------------------------------------------------------------
     * toString – ensure it contains the entries (case‑insensitive key form)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToStringContainsAllEntries() {
        CompactCIHashMap<String, String> map = createSampleMap();
        String s = map.toString();

        assertTrue(s.contains("First=1"));
        assertTrue(s.contains("second=2"));
        assertTrue(s.contains("THIRD=3"));
    }

    /* ----------------------------------------------------------------------
     * keySet, values, entrySet – basic collection behavior
     * ---------------------------------------------------------------------- */
    @Test
    public void testKeySetIsCaseInsensitiveView() {
        CompactCIHashMap<String, String> map = createSampleMap();
        Set<String> keys = map.keySet();

        assertTrue(keys.contains("first"));
        assertTrue(keys.contains("SECOND"));
        assertTrue(keys.contains("third"));
        assertEquals(3, keys.size());
    }

    @Test
    public void testValuesCollection() {
        CompactCIHashMap<String, String> map = createSampleMap();
        Collection<String> values = map.values();

        assertTrue(values.containsAll(Arrays.asList("1", "2", "3")));
        assertEquals(3, values.size());
    }

    @Test
    public void testEntrySetIteratesCorrectly() {
        CompactCIHashMap<String, String> map = createSampleMap();
        Set<Map.Entry<String, String>> entries = map.entrySet();

        Map<String, String> rebuilt = new HashMap<>();
        for (Map.Entry<String, String> e : entries) {
            rebuilt.put(e.getKey(), e.getValue());
        }

        assertEquals(map.size(), rebuilt.size());
        assertEquals("1", rebuilt.get("First"));
        assertEquals("2", rebuilt.get("second"));
        assertEquals("3", rebuilt.get("THIRD"));
    }
}
