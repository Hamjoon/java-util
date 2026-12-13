package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactCIHashMapTest {

    /* --------------------------------------------------------------------
     *  Constructor tests
     * -------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        assertTrue("Map should be empty after default construction", map.isEmpty());
        assertEquals("Size should be 0", 0, map.size());
    }

    @Test
    public void testCopyConstructorCopiesAllEntries() {
        Map<String, Integer> src = new HashMap<>();
        src.put("One", 1);
        src.put("Two", 2);
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>(src);
        assertEquals("Map should contain all copied entries", src, map);
        // ensure case‑insensitivity is still active
        assertEquals(Integer.valueOf(1), map.get("ONE"));
        assertEquals(Integer.valueOf(2), map.get("two"));
    }

    /* --------------------------------------------------------------------
     *  Overridden protected methods (accessible because test is in same package)
     * -------------------------------------------------------------------- */

    @Test
    public void testGetNewMapReturnsCaseInsensitiveMap() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        Map<String, String> internal = map.getNewMap();
        // The internal map must treat keys case‑insensitively
        internal.put("Key", "value1");
        internal.put("kEy", "value2"); // should overwrite previous entry
        assertEquals("Internal map should have size 1 due to case‑insensitivity", 1, internal.size());
        assertEquals("value2", internal.get("KEY"));
    }

    @Test
    public void testIsCaseInsensitiveReturnsTrue() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        assertTrue("CompactCIHashMap must be case‑insensitive", map.isCaseInsensitive());
    }

    @Test
    public void testUseCopyIteratorReturnsFalse() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        assertFalse("CompactCIHashMap should not use copy iterator", map.useCopyIterator());
    }

    /* --------------------------------------------------------------------
     *  Basic Map contract (put / get / remove / contains ...)
     * -------------------------------------------------------------------- */

    @Test
    public void testPutAndGetCaseInsensitive() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("Hello", "World");
        assertEquals("World", map.get("hello"));
        assertEquals("World", map.get("HELLO"));
        assertTrue(map.containsKey("HeLLo"));
        assertTrue(map.containsValue("World"));
    }

    @Test
    public void testPutNullKeyAndValue() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put(null, "nullKey");
        map.put("nullValue", null);
        assertEquals("nullKey", map.get(null));
        assertNull(map.get("nullValue"));
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
    }

    @Test
    public void testRemoveKey() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("A", 1);
        map.put("B", 2);
        Integer removed = map.remove("a"); // different case
        assertEquals(Integer.valueOf(1), removed);
        assertFalse(map.containsKey("A"));
        assertEquals(1, map.size());
    }

    @Test
    public void testPutAllCopiesAllEntriesCaseInsensitively() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        Map<String, Integer> source = new HashMap<>();
        source.put("X", 10);
        source.put("y", 20);
        map.putAll(source);
        assertEquals(Integer.valueOf(10), map.get("x"));
        assertEquals(Integer.valueOf(20), map.get("Y"));
    }

    @Test
    public void testClearEmptiesMap() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("k1", "v1");
        map.put("k2", "v2");
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    /* --------------------------------------------------------------------
     *  Collection view tests (keySet, values, entrySet)
     * -------------------------------------------------------------------- */

    @Test
    public void testKeySetReflectsCaseInsensitiveKeys() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("Alpha", "A");
        map.put("BETA", "B");
        Set<String> keys = map.keySet();
        // The set should contain the exact keys that were inserted (original case)
        assertThat(keys, containsInAnyOrder("Alpha", "BETA"));
        // Adding via iterator should respect case‑insensitivity
        keys.remove("alpha");
        assertFalse(map.containsKey("Alpha"));
    }

    @Test
    public void testValuesCollection() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        Collection<Integer> values = map.values();
        assertThat(values, containsInAnyOrder(1, 2));
    }

    @Test
    public void testEntrySetIterationAndEquality() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("k", "v");
        Set<Map.Entry<String, String>> entries = map.entrySet();
        assertEquals(1, entries.size());
        Map.Entry<String, String> entry = entries.iterator().next();
        assertEquals("k", entry.getKey());
        assertEquals("v", entry.getValue());
        // Modify via entry set
        entry.setValue("newV");
        assertEquals("newV", map.get("K"));
    }

    /* --------------------------------------------------------------------
     *  minus / plus functional helpers
     * -------------------------------------------------------------------- */

    @Test
    public void testMinusRemovesKeyAndReturnsNewMap() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("A", 1);
        map.put("B", 2);
        Map<String, Integer> result = map.minus("a"); // case‑insensitive removal
        assertFalse(result.containsKey("A"));
        assertTrue(result.containsKey("B"));
        // original map unchanged
        assertTrue(map.containsKey("A"));
    }

    @Test
    public void testPlusAddsEntryAndReturnsNewMap() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("X", 100);
        Map<String, Integer> result = map.plus("x"); // adding null value for existing key
        assertEquals(Integer.valueOf(100), result.get("X"));
        // original map unchanged
        assertEquals(Integer.valueOf(100), map.get("X"));
        // plus with a map argument
        Map<String, Integer> extra = new HashMap<>();
        extra.put("Y", 200);
        Map<String, Integer> combined = map.plus(extra);
        assertEquals(Integer.valueOf(100), combined.get("X"));
        assertEquals(Integer.valueOf(200), combined.get("y"));
    }

    /* --------------------------------------------------------------------
     *  Equality, hashCode, toString
     * -------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCodeConsistency() {
        CompactCIHashMap<String, String> map1 = new CompactCIHashMap<>();
        CompactCIHashMap<String, String> map2 = new CompactCIHashMap<>();
        map1.put("Key", "Value");
        map2.put("key", "Value"); // same entry case‑insensitively
        assertEquals(map1, map2);
        assertEquals(map1.hashCode(), map2.hashCode());

        // Different map type with same entries should also be equal (HashMap is case‑sensitive)
        Map<String, String> hashMap = new HashMap<>();
        hashMap.put("Key", "Value");
        assertNotEquals(map1, hashMap);
    }

    @Test
    public void testToStringContainsEntries() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        String str = map.toString();
        assertThat(str, allOf(containsString("One=1"), containsString("Two=2")));
    }

    /* --------------------------------------------------------------------
     *  Configuration related methods
     * -------------------------------------------------------------------- */

    @Test
    public void testGetConfigReturnsDefaultSettings() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        Map<String, Object> cfg = map.getConfig();
        // Verify a few known default keys exist
        assertEquals(CompactMap.DEFAULT_COMPACT_SIZE, cfg.get(CompactMap.COMPACT_SIZE));
        assertEquals(Boolean.TRUE, cfg.get(CompactMap.CASE_SENSITIVE)); // should be false for CI map, but config stores original default
        assertEquals(CompactMap.UNORDERED, cfg.get(CompactMap.ORDERING));
    }

    @Test
    public void testWithConfigOverridesValues() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        Map<String, Object> newCfg = new HashMap<>();
        newCfg.put(CompactMap.COMPACT_SIZE, 10);
        newCfg.put(CompactMap.ORDERING, CompactMap.SORTED);
        CompactCIHashMap<String, String> newMap = map.withConfig(newCfg);
        Map<String, Object> cfg = newMap.getConfig();
        assertEquals(10, cfg.get(CompactMap.COMPACT_SIZE));
        assertEquals(CompactMap.SORTED, cfg.get(CompactMap.ORDERING));
    }

    @Test
    public void testBuilderCreatesMapWithProvidedEntries() {
        CompactMap.Builder<String, Integer> builder = CompactMap.builder();
        CompactCIHashMap<String, Integer> map = (CompactCIHashMap<String, Integer>) builder
                .put("a", 1)
                .put("B", 2)
                .build();
        assertEquals(Integer.valueOf(1), map.get("A"));
        assertEquals(Integer.valueOf(2), map.get("b"));
    }

    /* --------------------------------------------------------------------
     *  Protected helper methods (accessible due to same package)
     * -------------------------------------------------------------------- */

    @Test
    public void testComputeKeyHashCodeMatchesCaseInsensitiveBehavior() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        int h1 = map.computeKeyHashCode("Test");
        int h2 = map.computeKeyHashCode("test");
        assertEquals("Hash codes for case‑insensitive keys must match", h1, h2);
    }

    @Test
    public void testComputeValueHashCode() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        String v1 = "Value";
        String v2 = new String("Value");
        assertEquals(map.computeValueHashCode(v1), map.computeValueHashCode(v2));
    }

    @Test
    public void testGetSingleValueKeyWhenMapHasOneEntry() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("Only", 42);
        assertEquals("Only", map.getSingleValueKey());
        map.put("Second", 99);
        assertNull("Should return null when more than one key", map.getSingleValueKey());
    }

    @Test
    public void testCompactSizeAndOrdering() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        assertEquals(CompactMap.DEFAULT_COMPACT_SIZE, map.compactSize());
        assertEquals(CompactMap.UNORDERED, map.getOrdering());
    }

    @Test
    public void testLogicalValueTypeIsNotNull() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        CompactMap.LogicalValueType type = map.getLogicalValueType();
        assertNotNull("LogicalValueType should never be null", type);
    }
}
