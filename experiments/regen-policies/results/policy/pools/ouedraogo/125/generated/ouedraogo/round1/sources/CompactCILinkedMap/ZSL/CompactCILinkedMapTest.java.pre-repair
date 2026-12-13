package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactCILinkedMapTest {

    /** Helper to create a map with a few entries */
    private CompactCILinkedMap<String, Integer> createSampleMap() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        map.put("Three", 3);
        return map;
    }

    @Test
    public void testDefaultConstructor_isEmpty() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        assertTrue("New map should be empty", map.isEmpty());
        assertEquals("Size should be 0", 0, map.size());
    }

    @Test
    public void testConstructorWithExistingMap_copiesEntries() {
        Map<String, String> source = new HashMap<>();
        source.put("Alpha", "A");
        source.put("Beta", "B");

        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>(source);
        assertEquals("Map should contain copied entries", 2, map.size());
        assertEquals("Value for Alpha", "A", map.get("Alpha"));
        assertEquals("Value for Beta", "B", map.get("Beta"));
    }

    @Test
    public void testCaseInsensitiveBehavior() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("KeyOne", "value1");
        map.put("keyTwo", "value2");

        // Retrieval with different case
        assertEquals("value1", map.get("keyone"));
        assertEquals("value2", map.get("KEYTWO"));

        // containsKey is case‑insensitive
        assertTrue(map.containsKey("KEYONE"));
        assertTrue(map.containsKey("keytwo"));
        assertFalse(map.containsKey("nonexistent"));
    }

    @Test
    public void testInsertionOrderIsPreserved() {
        CompactCILinkedMap<String, Integer> map = createSampleMap();

        List<String> expectedOrder = Arrays.asList("One", "Two", "Three");
        List<String> actualOrder = new ArrayList<>();
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            actualOrder.add(e.getKey());
        }
        assertEquals("Insertion order should be preserved", expectedOrder, actualOrder);
    }

    @Test
    public void testIteratorRemoveReflectsInMap() {
        CompactCILinkedMap<String, Integer> map = createSampleMap();

        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if (e.getKey().equalsIgnoreCase("two")) {
                it.remove(); // should remove "Two"
            }
        }
        assertFalse("Map should no longer contain key 'Two'", map.containsKey("Two"));
        assertEquals("Size after removal via iterator", 2, map.size());
    }

    @Test
    public void testPutAllAndClear() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        Map<String, String> other = new HashMap<>();
        other.put("A", "a");
        other.put("B", "b");

        map.putAll(other);
        assertEquals(2, map.size());
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsKey("b"));

        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
    }

    @Test
    public void testRemoveAndContainsValue() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("X", "xvalue");
        map.put("Y", "yvalue");

        assertTrue(map.containsValue("xvalue"));
        String removed = map.remove("x");
        assertEquals("xvalue", removed);
        assertFalse(map.containsKey("X"));
        assertFalse(map.containsValue("xvalue"));
    }

    @Test
    public void testMinusCreatesNewMapWithoutOriginalModification() {
        CompactCILinkedMap<String, Integer> map = createSampleMap();
        Map<String, Integer> minus = map.minus("Two");

        // Original map unchanged
        assertTrue(map.containsKey("Two"));
        assertEquals(Integer.valueOf(2), map.get("Two"));

        // Resulting map lacks the key
        assertFalse(minus.containsKey("Two"));
        assertEquals(2, minus.size());
    }

    @Test
    public void testPlusCreatesNewMapWithAdditionalEntry() {
        CompactCILinkedMap<String, Integer> map = createSampleMap();
        Map<String, Integer> plus = map.plus("Four");

        // Original unchanged
        assertFalse(map.containsKey("Four"));
        assertEquals(3, map.size());

        // Resulting map contains new key with null value (as per CompactMap.plus contract)
        assertTrue(plus.containsKey("Four"));
        assertNull(plus.get("Four"));
        assertEquals(4, plus.size());
    }

    @Test
    public void testEqualsAndHashCode() {
        CompactCILinkedMap<String, Integer> map1 = createSampleMap();
        CompactCILinkedMap<String, Integer> map2 = createSampleMap();

        assertEquals("Maps with same entries should be equal", map1, map2);
        assertEquals("Hash codes should match for equal maps", map1.hashCode(), map2.hashCode());

        map2.put("Four", 4);
        assertNotEquals("Maps should differ after mutation", map1, map2);
    }

    @Test
    public void testToStringContainsAllEntries() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("First", "1");
        map.put("Second", "2");

        String s = map.toString();
        assertThat(s, allOf(containsString("First=1"), containsString("Second=2")));
    }

    @Test
    public void testKeySetValuesAndEntrySetReflections() {
        CompactCILinkedMap<String, Integer> map = createSampleMap();

        Set<String> keys = map.keySet();
        Collection<Integer> values = map.values();
        Set<Map.Entry<String, Integer>> entries = map.entrySet();

        assertEquals(3, keys.size());
        assertTrue(keys.containsAll(Arrays.asList("One", "Two", "Three")));

        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList(1, 2, 3)));

        assertEquals(3, entries.size());
        for (Map.Entry<String, Integer> e : entries) {
            assertEquals(e.getValue(), map.get(e.getKey()));
        }
    }

    @Test
    public void testProtectedMethodsVisibilityAndBehavior() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();

        // Protected methods are accessible within the same package
        assertTrue("isCaseInsensitive should return true", map.isCaseInsensitive());
        assertFalse("useCopyIterator should return false", map.useCopyIterator());

        // compactSize is defined in CompactMap; check that it returns a positive integer
        int compactSize = map.compactSize();
        assertTrue("compactSize should be >= 0", compactSize >= 0);
    }

    @Test
    public void testNullKeyAndValueHandling() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put(null, "nullKey");
        map.put("nullValue", null);

        assertEquals("nullKey", map.get(null));
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));

        // Retrieval with different case should still work for non‑null keys
        map.put("CaseKey", "value");
        assertEquals("value", map.get("casekey"));
    }
}
