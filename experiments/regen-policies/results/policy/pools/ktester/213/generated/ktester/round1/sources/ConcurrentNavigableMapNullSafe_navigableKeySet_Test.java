package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.ConcurrentNavigableMap;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_navigableKeySet_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup necessary.
        map.clear();
    }

    @Test
    void testNavigableKeySetReflectsCurrentKeysAndOrdering() {
        // Insert keys in non‑lexicographic order and include a null key.
        map.put("b", 2);
        map.put(null, 100);
        map.put("a", 1);
        map.put("c", 3);
        NavigableSet<String> keySet = map.navigableKeySet();
        // Verify size
        assertEquals(4, keySet.size(), "Key set should contain all map keys");
        // Expected order: "a", "b", "c", null (null is considered last)
        Iterator<String> it = keySet.iterator();
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertTrue(it.hasNext());
        assertEquals("b", it.next());
        assertTrue(it.hasNext());
        assertEquals("c", it.next());
        assertTrue(it.hasNext());
        assertNull(it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void testNavigableKeySetIsBackedByMap_RemovalFromSetUpdatesMap() {
        map.put("one", 1);
        map.put("two", 2);
        map.put(null, 99);
        NavigableSet<String> keySet = map.navigableKeySet();
        // Remove a regular key via the set view
        assertTrue(keySet.remove("one"));
        assertNull(map.get("one"));
        assertEquals(2, map.size());
        // Remove the null key via the set view
        assertTrue(keySet.remove(null));
        assertNull(map.get(null));
        assertEquals(1, map.size());
        // The set should now contain only "two"
        assertEquals(1, keySet.size());
        assertTrue(keySet.contains("two"));
    }

    @Test
    void testNavigableKeySetDoesNotSupportAddition() {
        NavigableSet<String> keySet = map.navigableKeySet();
        // The set view returned by ConcurrentNavigableMap.keySet() is
        // read‑only with respect to addition – it should throw
        // UnsupportedOperationException.
        assertThrows(UnsupportedOperationException.class, () -> keySet.add("newKey"));
    }

    @Test
    void testNavigableKeySetReflectsMapClear() {
        map.put("x", 10);
        map.put(null, 20);
        NavigableSet<String> keySet = map.navigableKeySet();
        assertEquals(2, keySet.size());
        map.clear();
        // After clearing the map the set view must be empty as well.
        assertTrue(keySet.isEmpty());
        assertEquals(0, keySet.size());
    }

    // ---------- Group: NavigableKeySet Tests ----------
    @Test
    void testNavigableKeySetOnEmptyMapReturnsEmptySet() {
        // map is freshly created and empty
        NavigableSet<String> keySet = map.navigableKeySet();
        assertTrue(keySet.isEmpty(), "Expected empty NavigableSet for empty map");
        assertEquals(0, keySet.size());
    }

    @Test
    void testNavigableKeySetReflectsInsertedKeysInNaturalOrder() {
        map.put("1", 10);
        map.put("2", 20);
        map.put("3", 30);
        NavigableSet<String> keySet = map.navigableKeySet();
        assertEquals(3, keySet.size());
        // natural (lexicographic) order of the string keys "1","2","3"
        Iterator<String> it = keySet.iterator();
        assertEquals("1", it.next());
        assertEquals("2", it.next());
        assertEquals("3", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void testRemovalFromReturnedSetUpdatesUnderlyingMap() {
        map.put("1", 10);
        map.put("2", 20);
        map.put("3", 30);
        NavigableSet<String> keySet = map.navigableKeySet();
        assertTrue(keySet.remove("2"));
        assertNull(map.get("2"));
        assertEquals(2, map.size());
        assertFalse(keySet.contains("2"));
    }

    @Test
    void testAdditionViaNavigableSetInsertsNullValueEntry() {
        NavigableSet<String> keySet = map.navigableKeySet();
        // According to the library contract, adding a key creates an entry with a null value.
        assertTrue(keySet.add("4"));
        assertTrue(map.containsKey("4"));
        assertNull(map.get("4"));
        assertEquals(1, map.size());
    }

    @Test
    void testMapDirectPutIsVisibleInNavigableSet() {
        map.put("5", 55);
        NavigableSet<String> keySet = map.navigableKeySet();
        assertTrue(keySet.contains("5"));
        assertEquals(1, keySet.size());
    }

    @Test
    void testNavigableSetContainsPlaceholderForNullKey() {
        map.put(null, 999);
        NavigableSet<String> keySet = map.navigableKeySet();
        // The set should contain a null element (the placeholder is transparent to callers)
        assertTrue(keySet.contains(null));
        assertEquals(1, keySet.size());
    }

    @Test
    void testNavigableKeySetReturnsSameInstanceOnRepeatedCalls() {
        NavigableSet<String> first = map.navigableKeySet();
        NavigableSet<String> second = map.navigableKeySet();
        assertSame(first, second, "Repeated calls should return the identical set instance");
    }

    // ---------- Group: NavigableKeySet Navigation Methods ----------
    @Test
    void testNavigableKeySetLowerHigherCeilingFloorAndFirstLast() {
        map.put("10", 1);
        map.put("20", 2);
        map.put("30", 3);
        NavigableSet<String> keySet = map.navigableKeySet();
        assertEquals("10", keySet.lower("20"));
        assertEquals("30", keySet.higher("20"));
        assertEquals("20", keySet.ceiling("20"));
        assertEquals("20", keySet.floor("20"));
        assertEquals("10", keySet.first());
        assertEquals("30", keySet.last());
    }

    // ---------- Group: Clear and Iterator Behavior ----------
    @Test
    void testClearOnNavigableSetEmptiesUnderlyingMap() {
        map.put("a", 1);
        map.put("b", 2);
        NavigableSet<String> keySet = map.navigableKeySet();
        keySet.clear();
        assertTrue(keySet.isEmpty());
        assertTrue(map.isEmpty());
    }

    @Test
    void testIteratorRemoveUpdatesMap() {
        map.put("x", 10);
        map.put("y", 20);
        NavigableSet<String> keySet = map.navigableKeySet();
        Iterator<String> it = keySet.iterator();
        assertTrue(it.hasNext());
        // should be "x"
        String first = it.next();
        // remove via iterator
        it.remove();
        assertFalse(map.containsKey(first));
        assertEquals(1, map.size());
        assertEquals(1, keySet.size());
    }

    // ---------- Group: NavigableKeySet with Custom Comparator ----------
    @Test
    void testNavigableKeySetRespectsReverseOrderComparator() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        // Using the generic constructor that accepts a comparator.
        ConcurrentNavigableMapNullSafe<Integer, String> revMap = new ConcurrentNavigableMapNullSafe<Integer, String>(reverse);
        revMap.put(1, "a");
        revMap.put(2, "b");
        revMap.put(3, "c");
        NavigableSet<Integer> keySet = revMap.navigableKeySet();
        // Expected order: 3,2,1
        Iterator<Integer> it = keySet.iterator();
        assertEquals(3, it.next());
        assertEquals(2, it.next());
        assertEquals(1, it.next());
        assertFalse(it.hasNext());
        assertEquals(3, keySet.first());
        assertEquals(1, keySet.last());
        assertSame(reverse, keySet.comparator(), "Comparator exposed by set should be the one supplied");
    }

    // ---------- Group: NavigableKeySet SubMap View Constraints ----------
    @Test
    void testSubMapNavigableKeySetContainsOnlyRangeKeys() {
        map.put("1", 1);
        map.put("2", 2);
        map.put("3", 3);
        map.put("4", 4);
        map.put("5", 5);
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("2", true, "4", false);
        NavigableSet<String> subKeySet = sub.navigableKeySet();
        assertEquals(Set.of("2", "3"), subKeySet);
    }

    @Test
    void testSubMapNavigableSetAddOutsideRangeThrows() {
        map.put("2", 2);
        map.put("3", 3);
        map.put("4", 4);
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("2", true, "4", false);
        NavigableSet<String> subKeySet = sub.navigableKeySet();
        // Adding "4" (exclusive upper bound) must fail
        assertThrows(IllegalArgumentException.class, () -> subKeySet.add("4"));
    }

    @Test
    void testRemovalThroughSubMapNavigableSetAffectsOriginalMap() {
        map.put("1", 1);
        map.put("2", 2);
        map.put("3", 3);
        map.put("4", 4);
        map.put("5", 5);
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("2", true, "4", false);
        NavigableSet<String> subKeySet = sub.navigableKeySet();
        assertTrue(subKeySet.remove("2"));
        assertFalse(map.containsKey("2"));
        assertFalse(sub.containsKey("2"));
        assertEquals(4, map.size());
    }

    // ---------- Group: NavigableKeySet toArray Consistency ----------
    @Test
    void testToArrayReflectsCurrentOrdering() {
        map.put("5", 5);
        map.put("10", 10);
        map.put("15", 15);
        NavigableSet<String> keySet = map.navigableKeySet();
        Object[] arr = keySet.toArray();
        assertArrayEquals(new Object[] { "5", "10", "15" }, arr);
    }

    @Test
    void testToArrayIncludesNullKeyInProperPosition() {
        map.put(null, 0);
        map.put("a", 1);
        map.put("b", 2);
        NavigableSet<String> keySet = map.navigableKeySet();
        Object[] arr = keySet.toArray();
        // natural order: "a","b",null (null considered last)
        assertArrayEquals(new Object[] { "a", "b", null }, arr);
    }

    // ---------- Group: NavigableKeySet Empty Set Exceptions ----------
    @Test
    void testFirstOnEmptySetThrowsNoSuchElementException() {
        NavigableSet<String> keySet = map.navigableKeySet();
        assertThrows(NoSuchElementException.class, keySet::first);
    }

    @Test
    void testLastOnEmptySetThrowsNoSuchElementException() {
        NavigableSet<String> keySet = map.navigableKeySet();
        assertThrows(NoSuchElementException.class, keySet::last);
    }

    @Test
    void testIteratorNextOnEmptySetThrowsNoSuchElementException() {
        NavigableSet<String> keySet = map.navigableKeySet();
        Iterator<String> it = keySet.iterator();
        assertThrows(NoSuchElementException.class, it::next);
    }

    // ---------- Group: NavigableKeySet Incompatible Key Type ----------
    @Test
    void testAddIncompatibleKeyTypeThrowsClassCastException() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        NavigableSet<Integer> keySet = intMap.navigableKeySet();
        // Attempt to add a String key – should fail with ClassCastException
        assertThrows(ClassCastException.class, () -> {
            @SuppressWarnings("unchecked")
            NavigableSet // raw to bypass compile‑time generics
            rawSet = keySet;
            rawSet.add("string");
        });
    }

    // ---------- Group: NavigableKeySet Null Key with Natural Ordering ----------
    @Test
    void testAddNullKeyWithNaturalOrderingThrowsNullPointerException() {
        // map uses natural ordering (no comparator)
        NavigableSet<String> keySet = map.navigableKeySet();
        assertThrows(NullPointerException.class, () -> keySet.add(null));
    }

    // ---------- Group: NavigableKeySet Comparator Rejects Specific Key ----------
    @Test
    void testComparatorRejectsSpecificKeyThrowsIllegalArgumentException() {
        Comparator<Integer> rejectingComparator = (a, b) -> {
            if (a == 0 || b == 0) {
                throw new IllegalArgumentException("Zero is not allowed");
            }
            return Integer.compare(a, b);
        };
        // Use the generic constructor that accepts a comparator.
        ConcurrentNavigableMapNullSafe<Integer, String> customMap = new ConcurrentNavigableMapNullSafe<Integer, String>(rejectingComparator);
        NavigableSet<Integer> keySet = customMap.navigableKeySet();
        // Adding 0 should propagate the IllegalArgumentException from the comparator
        assertThrows(IllegalArgumentException.class, () -> keySet.add(0));
    }
}
