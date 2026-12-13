package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactLinkedMapTest {

    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testConstructorWithExistingMapCopiesEntriesInInsertionOrder() {
        LinkedHashMap<String, Integer> source = new LinkedHashMap<>();
        source.put("first", 1);
        source.put("second", 2);
        source.put("third", 3);

        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>(source);

        assertEquals(3, map.size());
        assertEquals(Integer.valueOf(1), map.get("first"));
        assertEquals(Integer.valueOf(2), map.get("second"));
        assertEquals(Integer.valueOf(3), map.get("third"));

        // Verify insertion order is preserved
        List<String> keys = new ArrayList<>(map.keySet());
        assertEquals(Arrays.asList("first", "second", "third"), keys);
    }

    @Test
    public void testPutAndGetBasicOperations() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        assertNull(map.put("a", "alpha"));
        assertNull(map.put("b", "beta"));
        assertEquals("alpha", map.get("a"));
        assertEquals("beta", map.get("b"));
        assertEquals(2, map.size());

        // Overwrite existing key
        assertEquals("alpha", map.put("a", "ALPHA"));
        assertEquals("ALPHA", map.get("a"));
        assertEquals(2, map.size());
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        CompactLinkedMap<Integer, String> map = new CompactLinkedMap<>();
        map.put(1, "one");
        map.put(2, "two");

        assertTrue(map.containsKey(1));
        assertTrue(map.containsKey(2));
        assertFalse(map.containsKey(3));

        assertTrue(map.containsValue("one"));
        assertTrue(map.containsValue("two"));
        assertFalse(map.containsValue("three"));
    }

    @Test
    public void testRemoveAndClear() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("x", 10);
        map.put("y", 20);
        map.put("z", 30);

        assertEquals(Integer.valueOf(20), map.remove("y"));
        assertFalse(map.containsKey("y"));
        assertEquals(2, map.size());

        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testPutAllCopiesAllEntriesInOrder() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        LinkedHashMap<String, String> other = new LinkedHashMap<>();
        other.put("one", "1");
        other.put("two", "2");
        other.put("three", "3");

        map.putAll(other);
        assertEquals(3, map.size());

        List<String> keys = new ArrayList<>(map.keySet());
        assertEquals(Arrays.asList("one", "two", "three"), keys);
    }

    @Test
    public void testIterationOrderIsInsertionOrder() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // keySet order
        List<String> keyOrder = new ArrayList<>();
        for (String k : map.keySet()) {
            keyOrder.add(k);
        }
        assertEquals(Arrays.asList("a", "b", "c"), keyOrder);

        // values order
        List<Integer> valueOrder = new ArrayList<>(map.values());
        assertEquals(Arrays.asList(1, 2, 3), valueOrder);

        // entrySet order
        List<String> entryKeyOrder = new ArrayList<>();
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            entryKeyOrder.add(e.getKey());
        }
        assertEquals(Arrays.asList("a", "b", "c"), entryKeyOrder);
    }

    @Test
    public void testMinusReturnsNewMapWithoutSpecifiedKey() {
        CompactLinkedMap<String, String> original = new CompactLinkedMap<>();
        original.put("keep", "yes");
        original.put("removeMe", "no");
        original.put("alsoKeep", "maybe");

        Map<String, String> minus = original.minus("removeMe");

        // original unchanged
        assertEquals(3, original.size());
        assertTrue(original.containsKey("removeMe"));

        // minus map does not contain the removed key
        assertEquals(2, minus.size());
        assertFalse(minus.containsKey("removeMe"));
        assertTrue(minus.containsKey("keep"));
        assertTrue(minus.containsKey("alsoKeep"));

        // Verify order is still insertion order (minus should preserve order of remaining entries)
        List<String> keys = new ArrayList<>(minus.keySet());
        assertEquals(Arrays.asList("keep", "alsoKeep"), keys);
    }

    @Test
    public void testPlusReturnsNewMapWithAdditionalEntry() {
        CompactLinkedMap<String, Integer> original = new CompactLinkedMap<>();
        original.put("one", 1);
        original.put("two", 2);

        Map<String, Integer> plus = original.plus("three");

        // original unchanged
        assertEquals(2, original.size());
        assertFalse(original.containsKey("three"));

        // plus map contains the new key with null value (since plus(Object) just adds the key, value is null)
        assertEquals(3, plus.size());
        assertTrue(plus.containsKey("three"));
        assertNull(plus.get("three"));

        // order: original entries first, then the new key at the end
        List<String> keys = new ArrayList<>(plus.keySet());
        assertEquals(Arrays.asList("one", "two", "three"), keys);
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        CompactLinkedMap<String, String> map1 = new CompactLinkedMap<>();
        map1.put("a", "A");
        map1.put("b", "B");

        CompactLinkedMap<String, String> map2 = new CompactLinkedMap<>();
        map2.put("a", "A");
        map2.put("b", "B");

        CompactLinkedMap<String, String> map3 = new CompactLinkedMap<>();
        map3.put("b", "B");
        map3.put("a", "A"); // different insertion order

        assertTrue(map1.equals(map2));
        assertEquals(map1.hashCode(), map2.hashCode());

        // Different insertion order should make the maps NOT equal (order matters for LinkedHashMap)
        assertFalse(map1.equals(map3));
    }

    @Test
    public void testToStringContainsAllEntriesInOrder() {
        CompactLinkedMap<Integer, String> map = new CompactLinkedMap<>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");

        String s = map.toString();
        // Basic sanity checks – the string should contain the entries in insertion order
        assertThat(s, containsString("1=one"));
        assertThat(s, containsString("2=two"));
        assertThat(s, containsString("3=three"));
        // Ensure ordering by checking index positions
        int idx1 = s.indexOf("1=one");
        int idx2 = s.indexOf("2=two");
        int idx3 = s.indexOf("3=three");
        assertTrue(idx1 < idx2 && idx2 < idx3);
    }

    @Test
    public void testNullKeyAndValueHandling() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put(null, "nullKey");
        map.put("nullValue", null);

        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
        assertEquals("nullKey", map.get(null));
        assertNull(map.get("nullValue"));
        assertEquals(2, map.size());

        // Verify order with null key/value
        List<String> keys = new ArrayList<>(map.keySet());
        assertEquals(Arrays.asList(null, "nullValue"), keys);
    }
}
