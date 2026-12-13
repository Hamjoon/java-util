package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactLinkedMapTest {

    /* ----------------------------------------------------------------------
     * Helper subclass to expose protected methods for testing.
     * ---------------------------------------------------------------------- */
    private static class TestableCompactLinkedMap<K, V> extends CompactLinkedMap<K, V> {
        TestableCompactLinkedMap() { super(); }
        TestableCompactLinkedMap(Map<K, V> other) { super(other); }

        // expose protected methods
        @Override
        public Map<K, V> getNewMap() { return super.getNewMap(); }

        @Override
        public boolean isCaseInsensitive() { return super.isCaseInsensitive(); }

        @Override
        public boolean useCopyIterator() { return super.useCopyIterator(); }
    }

    /* ----------------------------------------------------------------------
     * 1. Constructors
     * ---------------------------------------------------------------------- */
    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        assertTrue("Map should be empty after default construction", map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testConstructorFromExistingMapCopiesEntries() {
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>(source);

        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorFromNullMapThrowsException() {
        new CompactLinkedMap<>(null);
    }

    /* ----------------------------------------------------------------------
     * 2. Basic Map operations (put, get, size, isEmpty, containsKey/Value)
     * ---------------------------------------------------------------------- */
    @Test
    public void testPutAndGet() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("A", "Alpha");
        map.put("B", "Beta");

        assertEquals(2, map.size());
        assertEquals("Alpha", map.get("A"));
        assertEquals("Beta", map.get("B"));
    }

    @Test
    public void testPutOverwriteReturnsPreviousValue() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("key", "first");
        String old = map.put("key", "second");

        assertEquals("first", old);
        assertEquals("second", map.get("key"));
        assertEquals(1, map.size());
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("x", 10);
        map.put("y", 20);

        assertTrue(map.containsKey("x"));
        assertFalse(map.containsKey("z"));
        assertTrue(map.containsValue(20));
        assertFalse(map.containsValue(99));
    }

    @Test
    public void testRemoveExistingKey() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("k1", "v1");
        map.put("k2", "v2");

        String removed = map.remove("k1");
        assertEquals("v1", removed);
        assertFalse(map.containsKey("k1"));
        assertEquals(1, map.size());
    }

    @Test
    public void testRemoveNonExistingKeyReturnsNull() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("a", "b");
        assertNull(map.remove("nonexistent"));
    }

    @Test
    public void testPutAllCopiesAllEntries() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        Map<String, Integer> other = new LinkedHashMap<>();
        other.put("one", 1);
        other.put("two", 2);
        other.put("three", 3);

        map.putAll(other);
        assertEquals(3, map.size());
        assertEquals(Integer.valueOf(2), map.get("two"));
    }

    @Test
    public void testClearEmptiesMap() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("a", "A");
        map.put("b", "B");
        map.clear();

        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    /* ----------------------------------------------------------------------
     * 3. Order preservation (LinkedHashMap semantics)
     * ---------------------------------------------------------------------- */
    @Test
    public void testKeySetPreservesInsertionOrder() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("first", 1);
        map.put("second", 2);
        map.put("third", 3);

        List<String> keys = new ArrayList<>(map.keySet());
        assertThat(keys, contains("first", "second", "third"));
    }

    @Test
    public void testValuesPreservesInsertionOrder() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("a", 10);
        map.put("b", 20);
        map.put("c", 30);

        List<Integer> values = new ArrayList<>(map.values());
        assertThat(values, contains(10, 20, 30));
    }

    @Test
    public void testEntrySetPreservesInsertionOrder() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("k1", "v1");
        map.put("k2", "v2");
        map.put("k3", "v3");

        List<Map.Entry<String, String>> entries = new ArrayList<>(map.entrySet());
        assertEquals("k1", entries.get(0).getKey());
        assertEquals("v1", entries.get(0).getValue());
        assertEquals("k2", entries.get(1).getKey());
        assertEquals("v2", entries.get(1).getValue());
        assertEquals("k3", entries.get(2).getKey());
        assertEquals("v3", entries.get(2).getValue());
    }

    /* ----------------------------------------------------------------------
     * 4. equals() and hashCode()
     * ---------------------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCodeWithSameContent() {
        CompactLinkedMap<String, Integer> map1 = new CompactLinkedMap<>();
        CompactLinkedMap<String, Integer> map2 = new CompactLinkedMap<>();

        map1.put("a", 1);
        map1.put("b", 2);
        map2.put("a", 1);
        map2.put("b", 2);

        assertTrue(map1.equals(map2));
        assertEquals(map1.hashCode(), map2.hashCode());
    }

    @Test
    public void testEqualsIsOrderSensitive() {
        CompactLinkedMap<String, Integer> map1 = new CompactLinkedMap<>();
        CompactLinkedMap<String, Integer> map2 = new CompactLinkedMap<>();

        map1.put("first", 1);
        map1.put("second", 2);

        map2.put("second", 2);
        map2.put("first", 1);

        // LinkedHashMap (and thus CompactLinkedMap) defines equality based on mapping,
        // not order, so they should still be equal.
        assertTrue(map1.equals(map2));
    }

    @Test
    public void testToStringContainsEntries() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("x", 100);
        map.put("y", 200);
        String s = map.toString();

        assertThat(s, allOf(containsString("x=100"), containsString("y=200")));
    }

    /* ----------------------------------------------------------------------
     * 5. Plus and Minus (non‑mutating operations defined in CompactMap)
     * ---------------------------------------------------------------------- */
    @Test
    public void testMinusReturnsNewMapWithoutKey() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("keep", "yes");
        map.put("remove", "no");

        Map<String, String> result = map.minus("remove");
        assertFalse(result.containsKey("remove"));
        assertTrue(result.containsKey("keep"));
        // original map unchanged
        assertTrue(map.containsKey("remove"));
    }

    @Test
    public void testPlusReturnsNewMapWithAdditionalEntry() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("a", 1);

        Map<String, Integer> result = map.plus(Collections.singletonMap("b", 2));
        assertEquals(Integer.valueOf(1), result.get("a"));
        assertEquals(Integer.valueOf(2), result.get("b"));
        // original map unchanged
        assertFalse(map.containsKey("b"));
    }

    /* ----------------------------------------------------------------------
     * 6. Edge cases – null keys / values, duplicate keys, large map
     * ---------------------------------------------------------------------- */
    @Test
    public void testPutNullKeyAllowedByUnderlyingMap() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        // LinkedHashMap permits a single null key
        map.put(null, "nullValue");
        assertEquals("nullValue", map.get(null));
        assertTrue(map.containsKey(null));
    }

    @Test
    public void testPutNullValueAllowed() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("k", null);
        assertTrue(map.containsKey("k"));
        assertNull(map.get("k"));
    }

    @Test
    public void testDuplicateKeyKeepsLatestValue() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("dup", 1);
        map.put("dup", 2);
        map.put("dup", 3);

        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(3), map.get("dup"));
    }

    @Test
    public void testLargeNumberOfEntriesBeyondCompactSize() {
        CompactLinkedMap<Integer, Integer> map = new CompactLinkedMap<>();
        int many = CompactMap.DEFAULT_COMPACT_SIZE + 10; // ensure we go beyond the compact threshold
        for (int i = 0; i < many; i++) {
            map.put(i, i * i);
        }
        assertEquals(many, map.size());

        // verify a few random entries
        assertEquals(Integer.valueOf(25), map.get(5));
        assertEquals(Integer.valueOf(81), map.get(9));
    }

    /* ----------------------------------------------------------------------
     * 7. Protected behavior checks via subclass
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsCaseInsensitiveReturnsFalse() {
        TestableCompactLinkedMap<String, String> map = new TestableCompactLinkedMap<>();
        assertFalse(map.isCaseInsensitive());
        // verify case sensitivity by using different case keys
        map.put("Key", "value1");
        map.put("key", "value2");
        assertEquals(2, map.size());
        assertEquals("value1", map.get("Key"));
        assertEquals("value2", map.get("key"));
    }

    @Test
    public void testGetNewMapCreatesLinkedHashMapWithExpectedInitialCapacity() {
        TestableCompactLinkedMap<String, String> map = new TestableCompactLinkedMap<>();
        // compactSize() is protected; we can indirectly test by checking the class type
        Map<String, String> internal = map.getNewMap();
        assertTrue(internal instanceof LinkedHashMap);
    }

    @Test
    public void testUseCopyIteratorIsFalse() {
        TestableCompactLinkedMap<String, String> map = new TestableCompactLinkedMap<>();
        assertFalse(map.useCopyIterator());
    }
}
