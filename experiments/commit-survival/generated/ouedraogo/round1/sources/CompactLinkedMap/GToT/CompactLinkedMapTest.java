package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

/**
 * Comprehensive JUnit‑4 test suite for {@link CompactLinkedMap}.
 *
 * The tests cover:
 *   • All public constructors.
 *   • All public Map operations inherited from {@link CompactMap}.
 *   • Edge‑cases such as null keys/values, duplicate keys, empty map,
 *     removal of non‑existent keys, and the transition from the compact
 *     internal representation to a {@link java.util.LinkedHashMap}
 *     (triggered when the number of entries exceeds {@code compactSize()}).
 *   • Correct behaviour of {@code minus} and {@code plus} which must return
 *     new immutable‑looking maps without mutating the original.
 *   • {@code equals}, {@code hashCode} and {@code toString}.
 *
 * The test class lives in the same package as {@code CompactLinkedMap}
 * so that protected members (e.g. {@code compactSize()}) are accessible.
 */
public class CompactLinkedMapTest {

    /* --------------------------------------------------------------------- *
     *  Constructor tests
     * --------------------------------------------------------------------- */

    @Test
    public void defaultConstructorCreatesEmptyMap() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        assertTrue("Map should be empty after default construction", map.isEmpty());
        assertEquals("Size must be zero", 0, map.size());
    }

    @Test
    public void constructorWithOtherMapCopiesEntries() {
        Map<String, Integer> source = new java.util.HashMap<>();
        source.put("one", 1);
        source.put("two", 2);

        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>(source);
        assertEquals("All entries must be copied", source, map);
        assertEquals("Size must match source size", source.size(), map.size());
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullMapThrowsNPE() {
        new CompactLinkedMap<String, Integer>(null);
    }

    /* --------------------------------------------------------------------- *
     *  Basic Map operations
     * --------------------------------------------------------------------- */

    @Test
    public void putAndGetWork() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        assertNull("Getting a missing key should return null", map.get("missing"));

        String previous = map.put("key", "value1");
        assertNull("First insertion should return null", previous);
        assertEquals("Value must be retrievable", "value1", map.get("key"));

        previous = map.put("key", "value2");
        assertEquals("Replacing an existing key must return old value", "value1", previous);
        assertEquals("New value must replace old one", "value2", map.get("key"));
    }

    @Test
    public void putNullKeyAndNullValue() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put(null, "nullKey");
        assertTrue("Map must contain the null key", map.containsKey(null));
        assertEquals("nullKey", map.get(null));

        map.put("nullValue", null);
        assertTrue("Map must contain the key for null value", map.containsKey("nullValue"));
        assertNull("Value associated with key must be null", map.get("nullValue"));
    }

    @Test
    public void removeExistingAndNonExistingKey() {
        CompactLinkedMap<Integer, String> map = new CompactLinkedMap<>();
        map.put(1, "one");
        map.put(2, "two");

        String removed = map.remove(1);
        assertEquals("Removed value must be returned", "one", removed);
        assertFalse("Key 1 must no longer be present", map.containsKey(1));

        assertNull("Removing a non‑existent key must return null", map.remove(99));
    }

    @Test
    public void containsKeyAndContainsValue() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("a", 10);
        map.put("b", null);

        assertTrue(map.containsKey("a"));
        assertFalse(map.containsKey("c"));
        assertTrue(map.containsValue(10));
        assertTrue(map.containsValue(null));
        assertFalse(map.containsValue(99));
    }

    @Test
    public void sizeAndIsEmptyBehaviour() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        map.put("x", "y");
        assertFalse(map.isEmpty());
        assertEquals(1, map.size());

        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void clearEmptiesMap() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("one", 1);
        map.put("two", 2);
        assertFalse(map.isEmpty());

        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertFalse(map.containsKey("one"));
    }

    @Test
    public void putAllCopiesAllEntries() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        Map<String, Integer> other = new java.util.HashMap<>();
        other.put("a", 100);
        other.put("b", 200);

        map.putAll(other);
        assertEquals(other, map);
    }

    @Test
    public void keySetValuesAndEntrySetReflectContents() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("one", 1);
        map.put("two", 2);

        Set<String> keys = map.keySet();
        Collection<Integer> values = map.values();
        Set<Map.Entry<String, Integer>> entries = map.entrySet();

        assertThat(keys, containsInAnyOrder("one", "two"));
        assertThat(values, containsInAnyOrder(1, 2));

        // Verify that entrySet is live (modifying an entry changes the map)
        for (Map.Entry<String, Integer> entry : entries) {
            if (entry.getKey().equals("one")) {
                entry.setValue(10);
            }
        }
        assertEquals(Integer.valueOf(10), map.get("one"));
    }

    @Test
    public void equalsAndHashCodeContract() {
        CompactLinkedMap<String, String> map1 = new CompactLinkedMap<>();
        CompactLinkedMap<String, String> map2 = new CompactLinkedMap<>();

        map1.put("k1", "v1");
        map1.put("k2", "v2");

        map2.put("k1", "v1");
        map2.put("k2", "v2");

        assertTrue("Maps with same entries must be equal", map1.equals(map2));
        assertEquals("Equal maps must have same hashCode", map1.hashCode(), map2.hashCode());

        map2.put("k3", "v3");
        assertFalse("Maps with different entries must not be equal", map1.equals(map2));
    }

    @Test
    public void toStringContainsAllEntries() {
        CompactLinkedMap<Integer, String> map = new CompactLinkedMap<>();
        map.put(1, "one");
        map.put(2, "two");

        String text = map.toString();
        assertThat(text, allOf(containsString("1=one"), containsString("2=two")));
    }

    /* --------------------------------------------------------------------- *
     *  minus / plus (functional‑style) operations
     * --------------------------------------------------------------------- */

    @Test
    public void minusReturnsNewMapWithoutSpecifiedKey() {
        CompactLinkedMap<String, Integer> original = new CompactLinkedMap<>();
        original.put("a", 1);
        original.put("b", 2);
        original.put("c", 3);

        Map<String, Integer> result = original.minus("b");

        // original must stay unchanged
        assertTrue(original.containsKey("b"));
        assertEquals(Integer.valueOf(2), original.get("b"));

        // result must not contain the removed key
        assertFalse(result.containsKey("b"));
        assertEquals(2, result.size());
        assertThat(result.keySet(), containsInAnyOrder("a", "c"));
    }

    @Test
    public void plusReturnsNewMapWithAdditionalEntry() {
        CompactLinkedMap<String, Integer> original = new CompactLinkedMap<>();
        original.put("x", 10);

        Map<String, Integer> result = original.plus(java.util.Collections.singletonMap("y", 20));

        // original unchanged
        assertFalse(original.containsKey("y"));
        assertEquals(1, original.size());

        // result contains both entries
        assertEquals(2, result.size());
        assertEquals(Integer.valueOf(10), result.get("x"));
        assertEquals(Integer.valueOf(20), result.get("y"));
    }

    /* --------------------------------------------------------------------- *
     *  Edge case: transition to LinkedHashMap (order preservation)
     * --------------------------------------------------------------------- */

    @Test
    public void insertionOrderPreservedAfterTransitionToLinkedHashMap() {
        CompactLinkedMap<Integer, String> map = new CompactLinkedMap<>();

        // Access protected compactSize() (test class is in same package)
        int threshold = map.compactSize();

        // Insert threshold + 1 entries to force use of LinkedHashMap internally
        for (int i = 0; i <= threshold; i++) {
            map.put(i, "val" + i);
        }

        // Verify that iteration order matches insertion order
        int expected = 0;
        for (Map.Entry<Integer, String> e : map.entrySet()) {
            assertEquals(Integer.valueOf(expected), e.getKey());
            assertEquals("val" + expected, e.getValue());
            expected++;
        }
        assertEquals("All entries must have been visited", threshold + 1, expected);
    }
}
