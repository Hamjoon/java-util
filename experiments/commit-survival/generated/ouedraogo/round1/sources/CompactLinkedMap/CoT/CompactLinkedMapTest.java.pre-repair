package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.*;

public class CompactLinkedMapTest {

    /** Utility to obtain the protected compactSize() value via reflection. */
    private static int getCompactSize(CompactLinkedMap<?, ?> map) {
        try {
            Method m = CompactMap.class.getDeclaredMethod("compactSize");
            m.setAccessible(true);
            return (int) m.invoke(map);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ----------------------------------------------------------------------
    // Constructors
    // ----------------------------------------------------------------------
    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        assertTrue("Map should be empty after default construction", map.isEmpty());
        assertEquals("Size should be 0", 0, map.size());
    }

    @Test
    public void testConstructorCopiesExistingMap() {
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>(source);
        assertEquals("Map should contain same number of entries as source", source.size(), map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullMapThrowsException() {
        new CompactLinkedMap<String, Integer>(null);
    }

    // ----------------------------------------------------------------------
    // Basic put / get / remove behaviour
    // ----------------------------------------------------------------------
    @Test
    public void testPutAndGet() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        Integer previous = map.put("a", 10);
        assertNull("Previous value for a new key should be null", previous);
        assertEquals(Integer.valueOf(10), map.get("a"));
    }

    @Test
    public void testPutNullKeyAndNullValue() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        // CompactMap (and LinkedHashMap) allow null keys and values.
        map.put(null, null);
        assertTrue("Map should contain null key", map.containsKey(null));
        assertTrue("Map should contain null value", map.containsValue(null));
        assertNull("Value retrieved for null key should be null", map.get(null));
    }

    @Test
    public void testRemoveExistingAndNonExistingKey() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("x", 5);
        Integer removed = map.remove("x");
        assertEquals(Integer.valueOf(5), removed);
        assertFalse("Key should no longer be present after removal", map.containsKey("x"));
        assertNull("Removing a non‑existing key should return null", map.remove("y"));
    }

    // ----------------------------------------------------------------------
    // containsKey / containsValue
    // ----------------------------------------------------------------------
    @Test
    public void testContainsKeyAndValue() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("k1", 100);
        map.put("k2", null);
        assertTrue(map.containsKey("k1"));
        assertTrue(map.containsValue(100));
        assertTrue(map.containsKey("k2"));
        assertTrue(map.containsValue(null));
        assertFalse(map.containsKey("missing"));
        assertFalse(map.containsValue(999));
    }

    // ----------------------------------------------------------------------
    // size / isEmpty
    // ----------------------------------------------------------------------
    @Test
    public void testSizeAndIsEmpty() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        map.put("a", 1);
        assertFalse(map.isEmpty());
        assertEquals(1, map.size());

        map.put("b", 2);
        assertEquals(2, map.size());
    }

    // ----------------------------------------------------------------------
    // clear
    // ----------------------------------------------------------------------
    @Test
    public void testClearEmptiesMap() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("x", 1);
        map.put("y", 2);
        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertEquals(0, map.size());
        assertFalse(map.containsKey("x"));
    }

    // ----------------------------------------------------------------------
    // putAll
    // ----------------------------------------------------------------------
    @Test
    public void testPutAllCopiesAllEntries() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        Map<String, Integer> other = new LinkedHashMap<>();
        other.put("one", 1);
        other.put("two", 2);
        map.putAll(other);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
    }

    @Test
    public void testPutAllWithEmptyMapDoesNotChangeState() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("a", 10);
        map.putAll(Collections.emptyMap());
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(10), map.get("a"));
    }

    // ----------------------------------------------------------------------
    // keySet, values, entrySet order (insertion order after crossing compact size)
    // ----------------------------------------------------------------------
    @Test
    public void testIterationOrderIsInsertionOrder() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        int threshold = getCompactSize(map);
        // Insert threshold+2 entries to guarantee the delegate becomes a LinkedHashMap
        for (int i = 0; i < threshold + 2; i++) {
            map.put("k" + i, i);
        }

        List<String> expectedKeys = new ArrayList<>();
        List<Integer> expectedValues = new ArrayList<>();
        for (int i = 0; i < threshold + 2; i++) {
            expectedKeys.add("k" + i);
            expectedValues.add(i);
        }

        assertEquals("Key set size should match", expectedKeys.size(), map.keySet().size());
        assertEquals("Values collection size should match", expectedValues.size(), map.values().size());

        // Verify order of keySet
        int idx = 0;
        for (String k : map.keySet()) {
            assertEquals("Key order should follow insertion order", expectedKeys.get(idx), k);
            idx++;
        }

        // Verify order of values
        idx = 0;
        for (Integer v : map.values()) {
            assertEquals("Value order should follow insertion order", expectedValues.get(idx), v);
            idx++;
        }

        // Verify order of entrySet
        idx = 0;
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            assertEquals(expectedKeys.get(idx), e.getKey());
            assertEquals(expectedValues.get(idx), e.getValue());
            idx++;
        }
    }

    // ----------------------------------------------------------------------
    // minus and plus (functional, not internal)
    // ----------------------------------------------------------------------
    @Test
    public void testMinusRemovesSpecifiedKey() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("a", 1);
        map.put("b", 2);
        Map<String, Integer> result = map.minus("a");
        assertFalse("Result should not contain removed key", result.containsKey("a"));
        assertTrue("Result should still contain other key", result.containsKey("b"));
        assertEquals(Integer.valueOf(2), result.get("b"));
        // original map must stay unchanged
        assertTrue(map.containsKey("a"));
    }

    @Test
    public void testPlusAddsEntriesFromOtherMap() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("x", 10);
        Map<String, Integer> other = new HashMap<>();
        other.put("y", 20);
        other.put("x", 30); // overlapping key, value from right map should win

        Map<String, Integer> result = map.plus(other);
        assertEquals(Integer.valueOf(30), result.get("x"));
        assertEquals(Integer.valueOf(20), result.get("y"));
        // original maps must stay unchanged
        assertEquals(Integer.valueOf(10), map.get("x"));
        assertFalse(map.containsKey("y"));
    }

    // ----------------------------------------------------------------------
    // equals and hashCode contract
    // ----------------------------------------------------------------------
    @Test
    public void testEqualsAndHashCodeConsistency() {
        CompactLinkedMap<String, Integer> map1 = new CompactLinkedMap<>();
        CompactLinkedMap<String, Integer> map2 = new CompactLinkedMap<>();

        map1.put("a", 1);
        map1.put("b", 2);

        map2.put("a", 1);
        map2.put("b", 2);

        assertTrue("Maps with same entries should be equal", map1.equals(map2));
        assertEquals("Equal maps must have same hashCode", map1.hashCode(), map2.hashCode());

        map2.put("c", 3);
        assertFalse("Maps with different entries should not be equal", map1.equals(map2));
    }

    // ----------------------------------------------------------------------
    // toString contains entries (basic sanity)
    // ----------------------------------------------------------------------
    @Test
    public void testToStringContainsAllEntries() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("alpha", 100);
        map.put("beta", 200);
        String s = map.toString();
        assertThat(s, both(containsString("alpha=100")).and(containsString("beta=200")));
    }

    // ----------------------------------------------------------------------
    // Edge case: removing from empty map, getting from empty map, etc.
    // ----------------------------------------------------------------------
    @Test
    public void testOperationsOnEmptyMap() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        assertNull("remove on empty map returns null", map.remove("nothing"));
        assertNull("get on empty map returns null", map.get("nothing"));
        assertFalse("containsKey on empty map returns false", map.containsKey("nothing"));
        assertFalse("containsValue on empty map returns false", map.containsValue(1));
        assertTrue("keySet on empty map is empty", map.keySet().isEmpty());
        assertTrue("values on empty map is empty", map.values().isEmpty());
        assertTrue("entrySet on empty map is empty", map.entrySet().isEmpty());
    }
}
