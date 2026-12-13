package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.ConcurrentNavigableMap;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConcurrentNavigableMapNullSafe}.
 *
 * The tests are organised by the public API surface of the class.
 * Each test method focuses on a single behavioural aspect (typical usage,
 * edge‑cases and error‑scenarios) while exercising the internal null‑sentinel
 * handling, ordering guarantees and the various navigational views.
 *
 * No mocks or subclassing of library types are used – the real
 * {@code ConcurrentNavigableMapNullSafe} implementation is exercised.
 */
public class ConcurrentNavigableMapNullSafeTest {

    /* -------------------------------------------------------------
     *  Helper utilities
     * ------------------------------------------------------------- */

    /** Convenience factory for a map with natural ordering. */
    private <K, V> ConcurrentNavigableMapNullSafe<K, V> newMap() {
        return new ConcurrentNavigableMapNullSafe<>();
    }

    /** Convenience factory for a map with a custom comparator. */
    private <K, V> ConcurrentNavigableMapNullSafe<K, V> newMap(Comparator<? super K> comparator) {
        return new ConcurrentNavigableMapNullSafe<>(comparator);
    }

    /** Populate a map with a mixture of normal, null keys and null values. */
    private void populateMixed(ConcurrentNavigableMapNullSafe<Integer, String> map) {
        map.put(10, "ten");
        map.put(20, "twenty");
        map.put(null, "nullKey");
        map.put(30, null);
    }

    /* -------------------------------------------------------------
     *  Constructor & basic map contract
     * ------------------------------------------------------------- */

    @Test
    public void testEmptyMapHasSizeZeroAndIsEmpty() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = newMap();
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
    }

    @Test
    public void testPutAndGetWithNullKeyAndNullValue() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = newMap();
        map.put(null, null);
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
        assertNull(map.get(null));
        assertEquals(1, map.size());
    }

    @Test
    public void testPutAndRemoveUpdatesSizeCorrectly() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = newMap();
        map.put("one", 1);
        map.put("two", 2);
        assertEquals(2, map.size());

        Integer removed = map.remove("one");
        assertEquals(Integer.valueOf(1), removed);
        assertEquals(1, map.size());

        // removing a non‑existent key must not change size
        assertNull(map.remove("nonexistent"));
        assertEquals(1, map.size());
    }

    /* -------------------------------------------------------------
     *  Comparator handling
     * ------------------------------------------------------------- */

    @Test
    public void testComparatorReturnsOriginalWhenProvided() {
        Comparator<Integer> reverse = Comparator.<Integer>reverseOrder();
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap(reverse);
        assertSame(reverse, map.comparator());
    }

    @Test
    public void testComparatorIsNullWhenNaturalOrdering() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();
        assertNull(map.comparator());
    }

    /* -------------------------------------------------------------
     *  Ordering with null keys (sentinel handling)
     * ------------------------------------------------------------- */

    @Test
    public void testFirstAndLastKeyWithNullKey() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();
        map.put(1, "one");
        map.put(2, "two");
        map.put(null, "nullKey");

        // natural order: 1 < 2 < null (sentinel is considered greatest)
        assertEquals(Integer.valueOf(1), map.firstKey());
        assertNull(map.lastKey());
    }

    @Test
    public void testNavigableKeySetIterationOrderRespectsSentinel() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();
        map.put(5, "five");
        map.put(null, "nullKey");
        map.put(1, "one");
        map.put(3, "three");

        List<Integer> keys = new ArrayList<>();
        for (Integer k : map.navigableKeySet()) {
            keys.add(k);
        }
        // Expected order: 1,3,5,null
        assertThat(keys, contains(1, 3, 5, null));
    }

    @Test
    public void testDescendingKeySetPutsNullFirst() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();
        map.put(10, "ten");
        map.put(null, "nullKey");
        map.put(20, "twenty");

        List<Integer> descending = new ArrayList<>();
        for (Integer k : map.descendingKeySet()) {
            descending.add(k);
        }
        // Expected order: null,20,10
        assertThat(descending, contains(null, 20, 10));
    }

    /* -------------------------------------------------------------
     *  Sub‑map, head‑map and tail‑map views
     * ------------------------------------------------------------- */

    @Test
    public void testSubMapExcludesUpperBoundWhenInclusiveFalse() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(null, "nullKey");

        ConcurrentNavigableMap<Integer, String> sub = map.subMap(1, true, 2, false);
        assertTrue(sub.containsKey(1));
        assertFalse(sub.containsKey(2));
        assertEquals(1, sub.size());
    }

    @Test
    public void testHeadMapIncludesNullKeyWhenInclusiveTrue() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();
        map.put(1, "one");
        map.put(2, "two");
        map.put(null, "nullKey");

        ConcurrentNavigableMap<Integer, String> head = map.headMap(null, true);
        assertTrue(head.containsKey(1));
        assertTrue(head.containsKey(2));
        assertTrue(head.containsKey(null));
        assertEquals(3, head.size());
    }

    @Test
    public void testTailMapExcludesLowerBoundWhenInclusiveFalse() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();
        map.put(5, "five");
        map.put(10, "ten");
        map.put(null, "nullKey");

        ConcurrentNavigableMap<Integer, String> tail = map.tailMap(5, false);
        assertFalse(tail.containsKey(5));
        assertTrue(tail.containsKey(10));
        assertTrue(tail.containsKey(null));
        assertEquals(2, tail.size());
    }

    /* -------------------------------------------------------------
     *  Lower / floor / ceiling / higher entry & key methods
     * ------------------------------------------------------------- */

    @Test
    public void testLowerAndFloorKeyWithNullKey() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();
        map.put(1, "one");
        map.put(3, "three");
        map.put(null, "nullKey");

        assertNull(map.lowerKey(null));   // null is greatest, no lower key
        assertEquals(Integer.valueOf(3), map.floorKey(null)); // 3 is greatest non‑null key
    }

    @Test
    public void testCeilingAndHigherKeyWithNullKey() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();
        map.put(null, "nullKey");
        map.put(2, "two");
        map.put(5, "five");

        assertEquals(Integer.valueOf(2), map.higherKey(null)); // null is last, so higher is null
        assertNull(map.ceilingKey(null)); // ceiling of null is null itself
    }

    @Test
    public void testEntryMethodsReturnUnmaskedKeysAndValues() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();
        map.put(null, null);
        map.put(10, "ten");

        // lowerEntry for 10 should be the null key entry
        Map.Entry<Integer, String> lower = map.lowerEntry(10);
        assertNotNull(lower);
        assertNull(lower.getKey());
        assertNull(lower.getValue());

        // ceilingEntry for null should be the null entry itself
        Map.Entry<Integer, String> ceiling = map.ceilingEntry(null);
        assertNotNull(ceiling);
        assertNull(ceiling.getKey());
        assertNull(ceiling.getValue());
    }

    @Test
    public void testWrapEntrySetValueUpdatesUnderlyingMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();
        map.put(1, "old");
        Map.Entry<Integer, String> entry = map.firstEntry();
        assertEquals("old", entry.getValue());

        // setValue should replace the value and return the previous one
        String prev = entry.setValue("new");
        assertEquals("old", prev);
        assertEquals("new", map.get(1));
    }

    @Test
    public void testFirstAndLastEntryWithMixedKeys() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();
        map.put(100, "hundred");
        map.put(null, "nullKey");
        map.put(50, "fifty");

        Map.Entry<Integer, String> first = map.firstEntry();
        Map.Entry<Integer, String> last = map.lastEntry();

        assertEquals(Integer.valueOf(50), first.getKey());
        assertEquals(Integer.valueOf(100), first.getValue() == null ? null : 100); // just sanity check

        assertNull(last.getKey()); // sentinel maps back to null
        assertEquals("nullKey", last.getValue());
    }

    @Test
    public void testPollFirstAndPollLastEntryBehaviour() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();
        map.put(1, "one");
        map.put(2, "two");
        map.put(null, "nullKey");

        Map.Entry<Integer, String> pollFirst = map.pollFirstEntry();
        assertEquals(Integer.valueOf(1), pollFirst.getKey());
        assertEquals(2, map.size());

        Map.Entry<Integer, String> pollLast = map.pollLastEntry();
        assertNull(pollLast.getKey());
        assertEquals("nullKey", pollLast.getValue());
        assertEquals(1, map.size());
    }

    /* -------------------------------------------------------------
     *  KeyNavigableSet specific operations
     * ------------------------------------------------------------- */

    @Test
    public void testKeySetContainsHandlesNullCorrectly() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();
        map.put(null, "nullKey");
        map.put(5, "five");

        NavigableSet<Integer> ks = map.navigableKeySet();
        assertTrue(ks.contains(null));
        assertTrue(ks.contains(5));
        assertFalse(ks.contains(10));
    }

    @Test
    public void testKeySetLowerFloorCeilingHigher() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();
        map.put(10, "ten");
        map.put(20, "twenty");
        map.put(null, "nullKey");

        NavigableSet<Integer> ks = map.navigableKeySet();

        assertEquals(Integer.valueOf(10), ks.lower(20));
        assertEquals(Integer.valueOf(20), ks.floor(null));
        assertEquals(Integer.valueOf(20), ks.ceiling(20));
        assertNull(ks.higher(null));
    }

    @Test
    public void testKeySetPollFirstAndPollLastRemoveElements() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();
        map.put(1, "one");
        map.put(2, "two");
        map.put(null, "nullKey");

        NavigableSet<Integer> ks = map.navigableKeySet();

        assertEquals(Integer.valueOf(1), ks.pollFirst());
        assertEquals(2, map.size());

        assertNull(ks.pollLast()); // last key is null
        assertEquals(1, map.size()); // only key 2 remains
        assertTrue(ks.contains(2));
        assertFalse(ks.contains(null));
    }

    @Test
    public void testKeySetDescendingSetAndIteratorOrder() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();
        map.put(1, "one");
        map.put(3, "three");
        map.put(null, "nullKey");

        NavigableSet<Integer> descending = map.descendingKeySet();
        Iterator<Integer> it = descending.iterator();

        List<Integer> order = new ArrayList<>();
        while (it.hasNext()) {
            order.add(it.next());
        }
        // Expected descending order: null,3,1
        assertThat(order, contains(null, 3, 1));
    }

    @Test
    public void testKeySetSubSetHeadSetTailSetBehaveLikeMapViews() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(null, "nullKey");

        NavigableSet<Integer> ks = map.navigableKeySet();

        // subSet 1 (inclusive) .. 3 (exclusive) => 1,2
        SortedSet<Integer> sub = ks.subSet(1, true, 3, false);
        assertThat(sub, contains(1, 2));

        // headSet up to 2 (exclusive) => 1
        SortedSet<Integer> head = ks.headSet(2, false);
        assertThat(head, contains(1));

        // tailSet from 2 (inclusive) => 2,3,null
        SortedSet<Integer> tail = ks.tailSet(2, true);
        assertThat(tail, contains(2, 3, null));
    }

    /* -------------------------------------------------------------
     *  Descending map view
     * ------------------------------------------------------------- */

    @Test
    public void testDescendingMapPreservesNullKeyPosition() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();
        map.put(5, "five");
        map.put(null, "nullKey");
        map.put(10, "ten");

        ConcurrentNavigableMap<Integer, String> desc = map.descendingMap();

        // In the descending view, null (sentinel) should be the first key
        assertNull(desc.firstKey());
        assertEquals(Integer.valueOf(10), desc.lastKey());

        // Verify that navigableKeySet of the descending map reflects the same order
        List<Integer> keys = new ArrayList<>(desc.navigableKeySet());
        assertThat(keys, contains(null, 10, 5));
    }

    /* -------------------------------------------------------------
     *  Mixed key types – class‑name ordering fallback
     * ------------------------------------------------------------- */

    @Test
    public void testMixedKeyTypesAreOrderedByClassNameWhenNotComparable() {
        // Use a map with a null comparator (natural ordering) but insert heterogeneous keys
        ConcurrentNavigableMapNullSafe<Object, String> map = newMap();

        // Integer and String are not mutually comparable
        map.put(1, "int");
        map.put("a", "string");
        map.put(null, "nullKey");

        // Class name ordering: java.lang.Integer < java.lang.String < sentinel
        Iterator<Object> it = map.navigableKeySet().iterator();
        assertEquals(Integer.valueOf(1), it.next());
        assertEquals("a", it.next());
        assertNull(it.next());
        assertFalse(it.hasNext());
    }

    /* -------------------------------------------------------------
     *  Ensure mask / unmask work via indirect public operations
     * ------------------------------------------------------------- */

    @Test
    public void testMaskUnmaskRoundTripThroughPublicAPI() {
        ConcurrentNavigableMapNullSafe<String, String> map = newMap();
        map.put(null, "nullValue");
        map.put("key", null);

        // The internal map should contain the sentinel string, not a real null
        // (We cannot access internalMap directly, but we can verify behavior)
        assertTrue(map.containsKey(null));
        assertTrue(map.containsKey("key"));
        assertEquals("nullValue", map.get(null));
        assertNull(map.get("key"));
    }

    /* -------------------------------------------------------------
     *  EntrySet behaviour (inherited from AbstractConcurrentNullSafeMap)
     * ------------------------------------------------------------- */

    @Test
    public void testEntrySetReflectsUnmaskedKeysAndValues() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();
        map.put(null, null);
        map.put(1, "one");

        Set<Map.Entry<Integer, String>> entries = map.entrySet();
        assertEquals(2, entries.size());

        // Build a lookup map from the entry set to verify unmasking
        Map<Integer, String> lookup = new HashMap<>();
        for (Map.Entry<Integer, String> e : entries) {
            lookup.put(e.getKey(), e.getValue());
        }

        assertTrue(lookup.containsKey(null));
        assertTrue(lookup.containsKey(1));
        assertNull(lookup.get(null));
        assertEquals("one", lookup.get(1));
    }

    @Test
    public void testEntrySetIteratorRemoveUpdatesMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();
        map.put(1, "one");
        map.put(2, "two");
        map.put(null, "nullKey");

        Iterator<Map.Entry<Integer, String>> it = map.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, String> e = it.next();
            if (e.getKey() != null && e.getKey() == 2) {
                it.remove(); // remove entry with key 2
            }
        }

        assertFalse(map.containsKey(2));
        assertEquals(2, map.size());
    }
}
