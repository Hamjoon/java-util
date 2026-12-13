package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

public class CompactLinkedMapTest {

    /** Helper to access the protected {@code useCopyIterator()} method via reflection. */
    private static boolean invokeUseCopyIterator(CompactLinkedMap<?,?> map) throws Exception {
        Method m = CompactMap.class.getDeclaredMethod("useCopyIterator");
        m.setAccessible(true);
        return (Boolean) m.invoke(map);
    }

    /** Helper to access the internal delegate map field (named "delegate" in CompactMap). */
    @SuppressWarnings("unchecked")
    private static Map<?,?> getInternalDelegate(CompactLinkedMap<?,?> map) throws Exception {
        Field f = CompactMap.class.getDeclaredField("delegate");
        f.setAccessible(true);
        return (Map<?,?>) f.get(map);
    }

    @Test
    public void testEmptyMapBehavior() {
        CompactLinkedMap<Integer, String> map = new CompactLinkedMap<>();
        assertTrue("Map should be empty", map.isEmpty());
        assertEquals("Size should be 0", 0, map.size());
        assertTrue("keySet should be empty", map.keySet().isEmpty());
        assertTrue("values should be empty", map.values().isEmpty());
        assertTrue("entrySet should be empty", map.entrySet().isEmpty());
    }

    @Test
    public void testPutAndGetSingleEntry() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        Integer previous = map.put("one", 1);
        assertNull("Previous value for new key should be null", previous);
        assertEquals("Size should be 1 after one put", 1, map.size());
        assertTrue("Map should contain the key", map.containsKey("one"));
        assertTrue("Map should contain the value", map.containsValue(1));
        assertEquals("Get should return the stored value", Integer.valueOf(1), map.get("one"));
    }

    @Test
    public void testPutMultiplePreservesInsertionOrder() {
        CompactLinkedMap<Integer, String> map = new CompactLinkedMap<>();
        map.put(10, "ten");
        map.put(20, "twenty");
        map.put(30, "thirty");

        List<Integer> expectedKeys = Arrays.asList(10, 20, 30);
        List<String> expectedValues = Arrays.asList("ten", "twenty", "thirty");

        List<Integer> actualKeys = new ArrayList<>();
        List<String> actualValues = new ArrayList<>();

        for (Map.Entry<Integer, String> e : map.entrySet()) {
            actualKeys.add(e.getKey());
            actualValues.add(e.getValue());
        }

        assertEquals("Keys should preserve insertion order", expectedKeys, actualKeys);
        assertEquals("Values should preserve insertion order", expectedValues, actualValues);
    }

    @Test
    public void testRemoveEntry() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("a", "alpha");
        map.put("b", "beta");
        assertEquals("Size before remove", 2, map.size());

        String removed = map.remove("a");
        assertEquals("Removed value should be returned", "alpha", removed);
        assertFalse("Map should no longer contain removed key", map.containsKey("a"));
        assertEquals("Size after remove", 1, map.size());
        assertNull("Get on removed key should return null", map.get("a"));
    }

    @Test
    public void testClearEmptiesMap() {
        CompactLinkedMap<Integer, Integer> map = new CompactLinkedMap<>();
        for (int i = 0; i < 5; i++) {
            map.put(i, i * i);
        }
        assertFalse("Map should not be empty before clear", map.isEmpty());
        map.clear();
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertEquals("Size after clear should be 0", 0, map.size());
    }

    @Test
    public void testEqualsAndHashCode() {
        CompactLinkedMap<String, String> map1 = new CompactLinkedMap<>();
        CompactLinkedMap<String, String> map2 = new CompactLinkedMap<>();

        map1.put("x", "1");
        map1.put("y", "2");

        map2.put("x", "1");
        map2.put("y", "2");

        assertEquals("Maps with same entries should be equal", map1, map2);
        assertEquals("Hash codes should be equal for equal maps", map1.hashCode(), map2.hashCode());

        map2.put("z", "3");
        assertNotEquals("Maps should not be equal after differing entries", map1, map2);
    }

    @Test
    public void testMinusReturnsNewMapWithoutKey() {
        CompactLinkedMap<String, Integer> original = new CompactLinkedMap<>();
        original.put("one", 1);
        original.put("two", 2);
        original.put("three", 3);

        Map<String, Integer> minus = original.minus("two");

        // Original must stay unchanged
        assertTrue("Original should still contain 'two'", original.containsKey("two"));
        assertEquals("Original size unchanged", 3, original.size());

        // Resulting map should not contain the removed key
        assertFalse("Minus map should not contain removed key", minus.containsKey("two"));
        assertEquals("Minus map size should be original size minus one", 2, minus.size());
        assertTrue("Minus map should contain remaining keys", minus.keySet().containsAll(Arrays.asList("one","three")));
    }

    @Test
    public void testPlusAddsEntryAndReturnsNewMap() {
        CompactLinkedMap<String, String> base = new CompactLinkedMap<>();
        base.put("a", "A");
        base.put("b", "B");

        // plus expects an Object; we pass a Map.Entry via AbstractMap.SimpleEntry
        Map.Entry<String, String> entry = new AbstractMap.SimpleEntry<>("c", "C");
        Map<String, String> plus = base.plus(entry);

        // Base map unchanged
        assertEquals("Base map unchanged size", 2, base.size());
        assertFalse("Base map should not contain new key", base.containsKey("c"));

        // Resulting map contains the new entry
        assertEquals("Plus map size should be base size + 1", 3, plus.size());
        assertTrue("Plus map should contain new key", plus.containsKey("c"));
        assertEquals("Value for new key should match", "C", plus.get("c"));
    }

    @Test
    public void testConstructorFromExistingMap() {
        Map<String, Integer> source = new HashMap<>();
        source.put("alpha", 10);
        source.put("beta", 20);

        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>(source);
        assertEquals("Map constructed from existing map should have same size", source.size(), map.size());
        assertTrue("Map should contain all keys from source", map.keySet().containsAll(source.keySet()));
        for (String k : source.keySet()) {
            assertEquals("Values should match source map", source.get(k), map.get(k));
        }
    }

    @Test
    public void testInternalDelegateBecomesLinkedHashMapAfterManyPuts() throws Exception {
        CompactLinkedMap<Integer, String> map = new CompactLinkedMap<>();

        // Insert a number of entries larger than typical compact threshold (assume > 8)
        for (int i = 0; i < 20; i++) {
            map.put(i, "v" + i);
        }

        Map<?, ?> internal = getInternalDelegate(map);
        assertNotNull("Internal delegate should not be null", internal);
        assertThat("Internal delegate should be a LinkedHashMap after many entries",
                internal, instanceOf(LinkedHashMap.class));
    }

    @Test
    public void testUseCopyIteratorIsFalse() throws Exception {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("k1", "v1");
        map.put("k2", "v2");

        boolean result = invokeUseCopyIterator(map);
        assertFalse("useCopyIterator() should return false for CompactLinkedMap", result);
    }

    @Test
    public void testToStringContainsAllEntries() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("one", 1);
        map.put("two", 2);
        String str = map.toString();

        assertNotNull("toString should not return null", str);
        assertThat(str, allOf(containsString("one=1"), containsString("two=2")));
        // The string representation of a Map typically starts with '{' and ends with '}'
        assertTrue("toString should look like a map literal", str.startsWith("{") && str.endsWith("}"));
    }

    @Test
    public void testKeySetAndValuesAreLiveViews() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("a", 1);
        map.put("b", 2);

        Set<String> keys = map.keySet();
        Collection<Integer> values = map.values();

        // Modify the map after obtaining the views
        map.put("c", 3);
        map.remove("a");

        assertTrue("keySet view should reflect added key", keys.contains("c"));
        assertFalse("keySet view should reflect removed key", keys.contains("a"));
        assertEquals("keySet size should be consistent with map size", map.size(), keys.size());

        assertTrue("values view should reflect added value", values.contains(3));
        assertFalse("values view should reflect removed value", values.contains(1));
        assertEquals("values size should be consistent with map size", map.size(), values.size());
    }
}
