package com.cedarsoftware.util;

import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class CompactLinkedMapTest {

    /**
     * Helper to invoke the protected {@code compactSize()} method.
     */
    private int getCompactSize(CompactLinkedMap<?, ?> map) throws Exception {
        Method m = CompactMap.class.getDeclaredMethod("compactSize");
        m.setAccessible(true);
        return (int) m.invoke(map);
    }

    /**
     * Helper to invoke the protected {@code getNewMap()} method.
     */
    private Map<?, ?> invokeGetNewMap(CompactLinkedMap<?, ?> map) throws Exception {
        Method m = CompactMap.class.getDeclaredMethod("getNewMap");
        m.setAccessible(true);
        return (Map<?, ?>) m.invoke(map);
    }

    /**
     * Helper to invoke the protected {@code useCopyIterator()} method.
     */
    private boolean invokeUseCopyIterator(CompactLinkedMap<?, ?> map) throws Exception {
        Method m = CompactMap.class.getDeclaredMethod("useCopyIterator");
        m.setAccessible(true);
        return (boolean) m.invoke(map);
    }

    @Test
    public void testPutGetRemoveBasicOperations() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        assertTrue("Map should start empty", map.isEmpty());

        map.put("one", 1);
        map.put("two", 2);
        assertEquals("Size after two puts", 2, map.size());

        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertNull("Getting a missing key should return null", map.get("three"));

        Integer removed = map.remove("one");
        assertEquals(Integer.valueOf(1), removed);
        assertNull(map.get("one"));
        assertEquals(1, map.size());

        // remove non‑existing key returns null
        assertNull(map.remove("nonexistent"));
    }

    @Test
    public void testClearEmptiesMap() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("a", 10);
        map.put("b", 20);
        assertFalse(map.isEmpty());

        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertEquals(0, map.size());
        assertNull(map.get("a"));
    }

    @Test
    public void testPutAllCopiesAllEntries() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        Map<String, Integer> source = new HashMap<>();
        source.put("alpha", 100);
        source.put("beta", 200);

        map.putAll(source);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(100), map.get("alpha"));
        assertEquals(Integer.valueOf(200), map.get("beta"));
    }

    @Test
    public void testConstructorFromExistingMap() {
        Map<String, Integer> source = new HashMap<>();
        source.put("key", 42);

        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>(source);
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(42), map.get("key"));
    }

    @Test
    public void testKeySetValuesEntrySetReflectContents() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("x", 1);
        map.put("y", 2);
        map.put("z", 3);

        Set<String> keys = map.keySet();
        Collection<Integer> values = map.values();
        Set<Map.Entry<String, Integer>> entries = map.entrySet();

        assertTrue(keys.contains("x"));
        assertTrue(keys.contains("y"));
        assertTrue(keys.contains("z"));
        assertEquals(3, keys.size());

        assertTrue(values.contains(1));
        assertTrue(values.contains(2));
        assertTrue(values.contains(3));
        assertEquals(3, values.size());

        assertEquals(3, entries.size());
        for (Map.Entry<String, Integer> e : entries) {
            assertEquals(map.get(e.getKey()), e.getValue());
        }
    }

    @Test
    public void testEqualsAndHashCode() {
        CompactLinkedMap<String, Integer> map1 = new CompactLinkedMap<>();
        map1.put("a", 1);
        map1.put("b", 2);

        CompactLinkedMap<String, Integer> map2 = new CompactLinkedMap<>();
        map2.put("a", 1);
        map2.put("b", 2);

        assertEquals("Maps with same entries should be equal", map1, map2);
        assertEquals("Equal maps must have same hashCode", map1.hashCode(), map2.hashCode());

        map2.put("c", 3);
        assertNotEquals("Maps with different entries should not be equal", map1, map2);
    }

    @Test
    public void testMinusCreatesNewMapWithoutKey() {
        CompactLinkedMap<String, Integer> original = new CompactLinkedMap<>();
        original.put("keep", 5);
        original.put("removeMe", 99);

        Map<String, Integer> minus = original.minus("removeMe");
        assertFalse("Result of minus should not contain the removed key", minus.containsKey("removeMe"));
        assertTrue("Other keys must remain", minus.containsKey("keep"));
        assertEquals(Integer.valueOf(5), minus.get("keep"));

        // original map must stay unchanged
        assertTrue(original.containsKey("removeMe"));
    }

    @Test
    public void testPlusMergesTwoMaps() {
        CompactLinkedMap<String, Integer> base = new CompactLinkedMap<>();
        base.put("a", 1);
        base.put("b", 2);

        Map<String, Integer> extra = new HashMap<>();
        extra.put("c", 3);
        extra.put("b", 20); // overwrite existing key

        Map<String, Integer> merged = base.plus(extra);
        assertEquals(Integer.valueOf(1), merged.get("a"));
        assertEquals(Integer.valueOf(20), merged.get("b")); // overwritten
        assertEquals(Integer.valueOf(3), merged.get("c"));

        // ensure the original maps are untouched
        assertEquals(Integer.valueOf(2), base.get("b"));
        assertFalse(base.containsKey("c"));
    }

    @Test
    public void testInsertionOrderPreservedBeyondCompactSize() throws Exception {
        CompactLinkedMap<Integer, String> map = new CompactLinkedMap<>();
        int compact = getCompactSize(map);
        int total = compact + 3; // go beyond the compact threshold

        for (int i = 0; i < total; i++) {
            map.put(i, "val" + i);
        }

        List<Integer> iteratedKeys = new ArrayList<>();
        for (Integer key : map.keySet()) {
            iteratedKeys.add(key);
        }

        assertEquals("All keys must be present", total, iteratedKeys.size());
        for (int i = 0; i < total; i++) {
            assertEquals("Insertion order must be preserved for key " + i, Integer.valueOf(i), iteratedKeys.get(i));
        }
    }

    @Test
    public void testProtectedMethodsBehaviour() throws Exception {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();

        // getNewMap should return a LinkedHashMap instance
        Map<?, ?> newMap = invokeGetNewMap(map);
        assertTrue("getNewMap() must return a LinkedHashMap", newMap instanceof LinkedHashMap);

        // useCopyIterator is overridden to false
        boolean copyIter = invokeUseCopyIterator(map);
        assertFalse("useCopyIterator() must return false", copyIter);
    }

    @Test
    public void testToStringContainsEntries() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("one", 1);
        map.put("two", 2);
        String s = map.toString();
        assertTrue("toString should contain key 'one'", s.contains("one"));
        assertTrue("toString should contain value '2'", s.contains("2"));
    }
}
