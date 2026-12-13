package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactCIHashMapTest {

    @Test
    public void testPutAndGetCaseInsensitive() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("KeyOne", "value1");
        assertEquals("value1", map.get("keyone"));
        assertEquals("value1", map.get("KEYONE"));
        assertTrue(map.containsKey("kEyOnE"));
    }

    @Test
    public void testKeySetRetainsOriginalCase() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("FirstKey", 1);
        map.put("secondKey", 2);
        Set<String> keys = map.keySet();
        assertThat(keys, containsInAnyOrder("FirstKey", "secondKey"));
        // The retained case should be exactly as inserted
        assertTrue(keys.contains("FirstKey"));
        assertTrue(keys.contains("secondKey"));
    }

    @Test
    public void testNonStringKeyBehavior() {
        CompactCIHashMap<Object, String> map = new CompactCIHashMap<>();
        Integer intKey = 42;
        Long longKey = 42L;
        map.put(intKey, "int");
        map.put(longKey, "long");
        assertEquals("int", map.get(42));
        assertEquals("long", map.get(42L));
        assertEquals(2, map.size());
        assertTrue(map.containsKey(42));
        assertTrue(map.containsKey(42L));
    }

    @Test
    public void testPutReplacesValueForSameCaseInsensitiveKey() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("CaseKey", "first");
        assertEquals(1, map.size());
        map.put("casekey", "second");
        assertEquals(1, map.size());
        assertEquals("second", map.get("CASEKEY"));
    }

    @Test
    public void testPutAllAndSize() {
        Map<String, String> source = new HashMap<>();
        source.put("A", "1");
        source.put("B", "2");
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.putAll(source);
        assertEquals(2, map.size());
        assertEquals("1", map.get("a"));
        assertEquals("2", map.get("b"));
    }

    @Test
    public void testRemove() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("RemoveMe", "value");
        assertEquals("value", map.remove("removeme"));
        assertNull(map.get("REMOVEme"));
        assertFalse(map.containsKey("RemoveMe"));
        assertEquals(0, map.size());
    }

    @Test
    public void testClear() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        assertFalse(map.isEmpty());
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertFalse(map.containsKey("One"));
    }

    @Test
    public void testContainsKeyAndValue() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("Alpha", "A");
        map.put("Beta", "B");
        assertTrue(map.containsKey("alpha"));
        assertTrue(map.containsKey("BETA"));
        assertTrue(map.containsValue("A"));
        assertTrue(map.containsValue("B"));
        assertFalse(map.containsKey("Gamma"));
        assertFalse(map.containsValue("C"));
    }

    @Test
    public void testMinusAndPlus() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("X", "x");
        map.put("Y", "y");

        // minus should return a new map without the specified key
        Map<String, String> minusMap = map.minus("x"); // case-insensitive removal
        assertEquals(1, minusMap.size());
        assertFalse(minusMap.containsKey("X"));
        assertTrue(minusMap.containsKey("Y"));
        assertEquals("y", minusMap.get("y"));

        // plus should return a new map with the additional entry
        Map<String, String> plusMap = map.plus("Z");
        // The spec of plus(Object) in CompactMap is not explicit; assuming it adds the key with null value
        assertEquals(3, plusMap.size());
        assertTrue(plusMap.containsKey("Z"));
        assertNull(plusMap.get("Z"));
        // original entries remain
        assertEquals("x", plusMap.get("X"));
        assertEquals("y", plusMap.get("Y"));
    }

    @Test
    public void testEqualsAndHashCode() {
        CompactCIHashMap<String, Integer> map1 = new CompactCIHashMap<>();
        CompactCIHashMap<String, Integer> map2 = new CompactCIHashMap<>();

        map1.put("One", 1);
        map1.put("Two", 2);
        map2.put("ONE", 1);
        map2.put("two", 2);

        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));
        assertEquals(map1.hashCode(), map2.hashCode());

        map2.put("Three", 3);
        assertFalse(map1.equals(map2));
    }

    @Test
    public void testToStringContainsEntries() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("A", "Alpha");
        map.put("B", "Beta");
        String s = map.toString();
        assertThat(s, allOf(containsString("A=Alpha"), containsString("B=Beta")));
    }

    @Test
    public void testEntrySetIteration() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("First", 1);
        map.put("Second", 2);
        Set<Map.Entry<String, Integer>> entries = map.entrySet();
        Map<String, Integer> collected = new HashMap<>();
        for (Map.Entry<String, Integer> e : entries) {
            collected.put(e.getKey(), e.getValue());
        }
        assertEquals(2, collected.size());
        assertEquals(Integer.valueOf(1), collected.get("First"));
        assertEquals(Integer.valueOf(2), collected.get("Second"));
    }

    @Test
    public void testValuesCollection() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("K1", "V1");
        map.put("K2", "V2");
        Collection<String> values = map.values();
        assertThat(values, containsInAnyOrder("V1", "V2"));
    }

    @Test
    public void testNullKeyHandling() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put(null, "nullValue");
        assertEquals("nullValue", map.get(null));
        assertTrue(map.containsKey(null));
        assertEquals(1, map.size());

        // Ensure case-insensitive behavior does not affect null handling
        map.put(null, "newNullValue");
        assertEquals("newNullValue", map.get(null));
        assertEquals(1, map.size());
    }
}
