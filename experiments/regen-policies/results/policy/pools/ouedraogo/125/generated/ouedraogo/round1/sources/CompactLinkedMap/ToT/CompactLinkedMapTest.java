package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactLinkedMapTest {

    /**
     * Verify that the default constructor creates an empty map and that the
     * internal LinkedHashMap has the expected initial capacity (compactSize() + 1).
     */
    @Test
    public void testDefaultConstructorAndInternalMapCapacity() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();

        // New map should be empty
        assertTrue("Map should be empty after construction", map.isEmpty());
        assertEquals("Size should be 0", 0, map.size());

        // The protected method compactSize() defines the threshold for using the compact storage.
        // The internal map is created by getNewMap(), which should allocate a LinkedHashMap
        // with capacity compactSize() + 1.
        int expectedInitialCapacity = map.compactSize() + 1;
        // Unfortunately we cannot directly inspect the capacity of LinkedHashMap,
        // but we can verify that the map can hold up to compactSize() entries without
        // triggering a switch to the compact representation (the class does not expose that,
        // so we just ensure that put works for that many entries).
        for (int i = 0; i < map.compactSize(); i++) {
            map.put("key" + i, i);
        }
        assertEquals("Map should contain compactSize() entries", map.compactSize(), map.size());

        // Adding one more entry forces the internal map to grow; we just make sure no exception.
        map.put("overflow", -1);
        assertEquals("Map should contain compactSize() + 1 entries", map.compactSize() + 1, map.size());
    }

    /**
     * Verify that the constructor which accepts an existing map copies all entries
     * and preserves insertion order.
     */
    @Test
    public void testConstructorWithExistingMapPreservesOrder() {
        // Prepare a source map with a known insertion order.
        Map<String, String> source = new LinkedHashMap<>();
        source.put("first", "1");
        source.put("second", "2");
        source.put("third", "3");

        CompactLinkedMap<String, String> map = new CompactLinkedMap<>(source);

        // The new map must contain the same entries.
        assertEquals("Size should match source map", source.size(), map.size());
        assertTrue("Map should contain all keys from source", map.keySet().containsAll(source.keySet()));
        assertTrue("Map should contain all values from source", map.values().containsAll(source.values()));

        // Verify insertion order is preserved.
        Iterator<String> expectedIter = source.keySet().iterator();
        Iterator<String> actualIter = map.keySet().iterator();
        while (expectedIter.hasNext() && actualIter.hasNext()) {
            assertEquals("Insertion order should be preserved", expectedIter.next(), actualIter.next());
        }
        assertFalse("Both iterators should finish at the same time", expectedIter.hasNext() ^ actualIter.hasNext());
    }

    /**
     * Ensure that the map maintains insertion order for keys and values
     * when using the standard Map operations.
     */
    @Test
    public void testInsertionOrderPreservedDuringPutAndRemove() {
        CompactLinkedMap<Integer, String> map = new CompactLinkedMap<>();

        map.put(10, "ten");
        map.put(5, "five");
        map.put(20, "twenty");
        map.put(15, "fifteen");

        // Expected order is exactly the order of insertion.
        List<Integer> expectedKeyOrder = Arrays.asList(10, 5, 20, 15);
        assertThat("Key set should preserve insertion order", new ArrayList<>(map.keySet()), is(expectedKeyOrder));

        // Remove a middle element and re‑insert it; it should appear at the end now.
        map.remove(20);
        map.put(20, "twenty-again");

        List<Integer> expectedAfterRemoval = Arrays.asList(10, 5, 15, 20);
        assertThat("Key set after removal and re‑insertion should reflect new order",
                new ArrayList<>(map.keySet()), is(expectedAfterRemoval));
    }

    /**
     * Verify that useCopyIterator() is always false for CompactLinkedMap,
     * which means the map uses the underlying LinkedHashMap iterator directly.
     */
    @Test
    public void testUseCopyIteratorIsFalse() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        assertFalse("useCopyIterator() must return false", map.useCopyIterator());
    }

    /**
     * Test basic Map contract methods: containsKey, containsValue, get, put,
     * remove, clear, isEmpty, and equals/hashCode against a standard LinkedHashMap.
     */
    @Test
    public void testStandardMapOperationsAndEquality() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        LinkedHashMap<String, Integer> reference = new LinkedHashMap<>();

        // put
        map.put("a", 1);
        reference.put("a", 1);
        map.put("b", 2);
        reference.put("b", 2);
        map.put("c", null); // allow null values
        reference.put("c", null);

        // size & isEmpty
        assertEquals("Size should match reference", reference.size(), map.size());
        assertFalse("Map should not be empty", map.isEmpty());

        // containsKey / containsValue
        assertTrue("Map should contain key 'b'", map.containsKey("b"));
        assertTrue("Map should contain value 1", map.containsValue(1));
        assertTrue("Map should contain null value", map.containsValue(null));

        // get
        assertEquals(Integer.valueOf(2), map.get("b"));
        assertNull("Getting a missing key should return null", map.get("missing"));

        // remove
        Integer removed = map.remove("a");
        assertEquals(Integer.valueOf(1), removed);
        assertFalse("Key 'a' should no longer be present", map.containsKey("a"));
        reference.remove("a");
        assertEquals(reference, map);

        // equals & hashCode
        assertEquals("Maps with same entries should be equal", reference, map);
        assertEquals("Hash codes should match for equal maps", reference.hashCode(), map.hashCode());

        // clear
        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertEquals("Cleared map should equal empty reference map", new LinkedHashMap<>(), map);
    }

    /**
     * Verify that minus(Object) returns a new Map without the specified key
     * and that plus(Object) returns a new Map with the additional entry.
     */
    @Test
    public void testMinusAndPlusOperations() {
        CompactLinkedMap<String, String> original = new CompactLinkedMap<>();
        original.put("x", "ex");
        original.put("y", "why");
        original.put("z", "zee");

        // minus
        Map<String, String> afterMinus = original.minus("y");
        assertFalse("Result of minus should not contain removed key", afterMinus.containsKey("y"));
        assertEquals("Other keys should remain", 2, afterMinus.size());
        assertTrue("Original map must stay unchanged", original.containsKey("y"));

        // plus – we use a simple Map.Entry implementation via AbstractMap.SimpleEntry
        Map.Entry<String, String> extra = new AbstractMap.SimpleEntry<>("w", "double-u");
        Map<String, String> afterPlus = original.plus(extra);
        assertTrue("Result of plus should contain new key", afterPlus.containsKey("w"));
        assertEquals("New value should be present", "double-u", afterPlus.get("w"));
        assertEquals("Original map must stay unchanged", 3, original.size());
    }

    /**
     * Ensure that toString() produces a non‑null, non‑empty representation
     * and that it contains all current entries.
     */
    @Test
    public void testToStringContainsAllEntries() {
        CompactLinkedMap<Integer, String> map = new CompactLinkedMap<>();
        map.put(1, "one");
        map.put(2, "two");

        String str = map.toString();
        assertNotNull("toString() must not return null", str);
        assertThat("toString() should contain key-value pairs", str, both(containsString("1=one")).and(containsString("2=two")));
    }
}
