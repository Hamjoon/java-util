package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactCILinkedMapTest {

    /**
     * Helper subclass that exposes the protected {@code compactSize()} method
     * so we can verify behavior when the map grows beyond the compact threshold.
     */
    private static class ExposedCompactCILinkedMap<K, V> extends CompactCILinkedMap<K, V> {
        public ExposedCompactCILinkedMap() { super(); }
        public ExposedCompactCILinkedMap(Map<K, V> other) { super(other); }
        public int getCompactSize() {
            // use reflection to call the protected method from the superclass
            try {
                java.lang.reflect.Method m = CompactMap.class.getDeclaredMethod("compactSize");
                m.setAccessible(true);
                return (int) m.invoke(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testPutAndGetCaseInsensitive() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("KeyOne", 1);
        // Different case should retrieve the same value
        assertEquals(Integer.valueOf(1), map.get("keyone"));
        assertEquals(Integer.valueOf(1), map.get("KEYONE"));
        // Overwrite using different case, value should be updated
        map.put("kEyOnE", 42);
        assertEquals(Integer.valueOf(42), map.get("KEYONE"));
        // Original key retained in keySet
        assertTrue(map.keySet().contains("KeyOne"));
        // The keySet should still contain only one entry for the logical key
        assertEquals(1, map.size());
    }

    @Test
    public void testKeyRetentionAndOrder() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("First", "1");
        map.put("second", "2");
        map.put("THIRD", "3");
        // The keySet should retain the original case and insertion order
        List<String> expected = Arrays.asList("First", "second", "THIRD");
        assertEquals(expected, new ArrayList<>(map.keySet()));
        // Updating a key with different case should not change order
        map.put("first", "ONE");
        assertEquals(expected, new ArrayList<>(map.keySet()));
        assertEquals("ONE", map.get("FIRST"));
    }

    @Test
    public void testNonStringKeyBehavior() {
        CompactCILinkedMap<Integer, String> map = new CompactCILinkedMap<>();
        map.put(10, "ten");
        map.put(20, "twenty");
        // Non‑string keys are case‑sensitive (i.e., normal equality)
        assertEquals("ten", map.get(10));
        assertNull(map.get(30));
        // Ensure that a different Integer with same value is considered equal
        Integer key = new Integer(10);
        assertEquals("ten", map.get(key));
        assertTrue(map.containsKey(key));
    }

    @Test
    public void testSizeIsEmptyAndClear() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        map.put("A", "a");
        map.put("B", "b");
        assertFalse(map.isEmpty());
        assertEquals(2, map.size());

        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertTrue(map.keySet().isEmpty());
        assertTrue(map.values().isEmpty());
        assertTrue(map.entrySet().isEmpty());
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("Hello", "World");
        assertTrue(map.containsKey("hello"));
        assertTrue(map.containsKey("HELLO"));
        assertFalse(map.containsKey("Hi"));
        assertTrue(map.containsValue("World"));
        assertFalse(map.containsValue("world"));
    }

    @Test
    public void testRemove() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        // Remove using different case
        Integer removed = map.remove("one");
        assertEquals(Integer.valueOf(1), removed);
        assertFalse(map.containsKey("ONE"));
        assertEquals(1, map.size());

        // Removing non‑existent key returns null
        assertNull(map.remove("three"));
    }

    @Test
    public void testPutAllAndEntrySet() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        Map<String, String> other = new HashMap<>();
        other.put("Alpha", "A");
        other.put("Beta", "B");
        other.put("gamma", "C");

        map.putAll(other);
        assertEquals(3, map.size());
        assertEquals("A", map.get("ALPHA"));
        assertEquals("B", map.get("beta"));
        assertEquals("C", map.get("GAMMA"));

        // Verify entrySet reflects the correct values and original key cases
        Set<Map.Entry<String, String>> entries = map.entrySet();
        Set<String> keyCases = new HashSet<>();
        for (Map.Entry<String, String> e : entries) {
            keyCases.add(e.getKey());
        }
        assertThat(keyCases, containsInAnyOrder("Alpha", "Beta", "gamma"));
    }

    @Test
    public void testMinusAndPlus() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("X", 10);
        map.put("Y", 20);

        // minus should return a new map without the specified key (case‑insensitive)
        Map<String, Integer> minusMap = map.minus("x");
        assertEquals(1, minusMap.size());
        assertFalse(minusMap.containsKey("X"));
        assertTrue(minusMap.containsKey("Y"));
        assertEquals(Integer.valueOf(20), minusMap.get("y"));

        // plus should return a new map with the added entry, without mutating the original
        Map<String, Integer> plusMap = map.plus("Z");
        assertEquals(3, plusMap.size());
        assertTrue(plusMap.containsKey("Z"));
        // original map unchanged
        assertEquals(2, map.size());
        assertTrue(map.containsKey("X"));
        assertTrue(map.containsKey("Y"));
    }

    @Test
    public void testEqualsAndHashCode() {
        CompactCILinkedMap<String, String> map1 = new CompactCILinkedMap<>();
        CompactCILinkedMap<String, String> map2 = new CompactCILinkedMap<>();

        map1.put("One", "1");
        map1.put("Two", "2");
        map2.put("ONE", "1");
        map2.put("two", "2");

        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));
        assertEquals(map1.hashCode(), map2.hashCode());

        // Different content => not equal
        map2.put("Three", "3");
        assertFalse(map1.equals(map2));
    }

    @Test
    public void testToStringContainsEntries() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("A", 1);
        map.put("b", 2);
        String s = map.toString();
        // Basic sanity checks – the string should contain the key/value pairs
        assertThat(s, allOf(containsString("A=1"), containsString("b=2")));
        // Should be wrapped in braces as per Map.toString()
        assertTrue(s.startsWith("{") && s.endsWith("}"));
    }

    @Test
    public void testValuesCollection() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("k1", "v1");
        map.put("k2", "v2");
        map.put("K1", "v3"); // replaces previous entry (case‑insensitive)
        Collection<String> values = map.values();
        assertEquals(2, values.size());
        assertThat(values, containsInAnyOrder("v3", "v2"));
    }

    @Test
    public void testInsertionOrderPreservedAfterCompactThreshold() {
        // Use the exposed subclass to learn the compact threshold
        ExposedCompactCILinkedMap<String, Integer> map = new ExposedCompactCILinkedMap<>();
        int threshold = map.getCompactSize();

        // Insert threshold + 2 entries to force transition to LinkedHashMap
        for (int i = 0; i < threshold + 2; i++) {
            map.put("key" + i, i);
        }

        // The keySet should reflect insertion order
        List<String> expected = new ArrayList<>();
        for (int i = 0; i < threshold + 2; i++) {
            expected.add("key" + i);
        }
        assertEquals(expected, new ArrayList<>(map.keySet()));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullMapThrows() {
        new CompactCILinkedMap<>(null);
    }

    @Test
    public void testNullKeyBehavior() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        // According to Map contract, null keys are allowed unless implementation forbids them.
        // The underlying CaseInsensitiveMap (from Cedar library) does not accept null keys,
        // so we expect a NullPointerException when trying to put a null key.
        try {
            map.put(null, "nullValue");
            fail("Expected NullPointerException when inserting null key");
        } catch (NullPointerException expected) {
            // expected path
        }

        // Retrieval with null should also throw NPE
        try {
            map.get(null);
            fail("Expected NullPointerException when retrieving null key");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
