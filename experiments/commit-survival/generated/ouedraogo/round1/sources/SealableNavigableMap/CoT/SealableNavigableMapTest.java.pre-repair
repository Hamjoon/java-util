package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 test suite for {@link SealableNavigableMap}.
 * <p>
 * The tests are grouped into three logical sections:
 * <ul>
 *   <li>Basic functionality when the map is mutable (un‑sealed).</li>
 *   <li>Behaviour of the immutable (sealed) view – all mutating operations must throw
 *       {@link UnsupportedOperationException}.</li>
 *   <li>Edge‑case and view‑specific tests (null keys, range boundaries, descending order,
 *       sub‑map/ head‑map / tail‑map views, and the effect of the supplier changing state).</li>
 * </ul>
 * The suite uses only the public API of {@code SealableNavigableMap} and standard JDK
 * classes, as required.
 */
public class SealableNavigableMapTest {

    /** Helper that creates a Supplier backed by an {@link AtomicBoolean}. */
    private static Supplier<Boolean> supplierFrom(AtomicBoolean flag) {
        return flag::get;
    }

    /** Populates a map with a simple integer‑to‑string mapping. */
    private static SealableNavigableMap<Integer, String> createMutableMap() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(supplierFrom(sealed));
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        return map;
    }

    /* ----------------------------------------------------------------------
     *  PUBLIC METHOD LIST (extracted from the source)
     * ---------------------------------------------------------------------- */
    // Constructors
    //   SealableNavigableMap(Supplier<Boolean> sealedSupplier)
    //   SealableNavigableMap(SortedMap<K,V> map, Supplier<Boolean> sealedSupplier)
    //   SealableNavigableMap(NavigableMap<K,V> map, Supplier<Boolean> sealedSupplier)

    // Immutable APIs
    //   boolean equals(Object o)
    //   int hashCode()
    //   String toString()
    //   boolean isEmpty()
    //   boolean containsKey(Object key)
    //   boolean containsValue(Object value)
    //   int size()
    //   V get(Object key)
    //   Comparator<? super K> comparator()
    //   K firstKey()
    //   K lastKey()
    //   Set<K> keySet()
    //   Collection<V> values()
    //   Set<Entry<K,V>> entrySet()
    //   Map.Entry<K,V> lowerEntry(K key)
    //   K lowerKey(K key)
    //   Map.Entry<K,V> floorEntry(K key)
    //   K floorKey(K key)
    //   Map.Entry<K,V> ceilingEntry(K key)
    //   K ceilingKey(K key)
    //   Map.Entry<K,V> higherEntry(K key)
    //   K higherKey(K key)
    //   Map.Entry<K,V> firstEntry()
    //   Map.Entry<K,V> lastEntry()
    //   NavigableMap<K,V> descendingMap()
    //   NavigableSet<K> navigableKeySet()
    //   NavigableSet<K> descendingKeySet()
    //   SortedMap<K,V> subMap(K fromKey, K toKey)
    //   NavigableMap<K,V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive)
    //   SortedMap<K,V> headMap(K toKey)
    //   NavigableMap<K,V> headMap(K toKey, boolean inclusive)
    //   SortedMap<K,V> tailMap(K fromKey)
    //   NavigableMap<K,V> tailMap(K fromKey, boolean inclusive)

    // Mutable APIs
    //   Map.Entry<K,V> pollFirstEntry()
    //   Map.Entry<K,V> pollLastEntry()
    //   V put(K key, V value)
    //   V remove(Object key)
    //   void putAll(Map<? extends K, ? extends V> m)
    //   void clear()

    /* ----------------------------------------------------------------------
     *  BASIC MUTABLE FUNCTIONALITY TESTS
     * ---------------------------------------------------------------------- */

    @Test
    public void testPutGetAndSizeWhenMutable() {
        SealableNavigableMap<Integer, String> map = createMutableMap();
        assertEquals(3, map.size());
        assertEquals("two", map.get(2));
        map.put(4, "four");
        assertEquals(4, map.size());
        assertTrue(map.containsKey(4));
        assertTrue(map.containsValue("four"));
    }

    @Test
    public void testRemoveAndClearWhenMutable() {
        SealableNavigableMap<Integer, String> map = createMutableMap();
        String removed = map.remove(2);
        assertEquals("two", removed);
        assertFalse(map.containsKey(2));
        assertEquals(2, map.size());

        map.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testNavigationMethods() {
        SealableNavigableMap<Integer, String> map = createMutableMap(); // 1,2,3
        assertEquals(Integer.valueOf(1), map.firstKey());
        assertEquals(Integer.valueOf(3), map.lastKey());

        assertEquals(Integer.valueOf(2), map.lowerKey(3));
        assertEquals(Integer.valueOf(1), map.floorKey(1));
        assertEquals(Integer.valueOf(2), map.ceilingKey(2));
        assertEquals(Integer.valueOf(3), map.higherKey(2));

        assertEquals("one", map.lowerEntry(2).getValue());
        assertEquals("two", map.floorEntry(2).getValue());
        assertEquals("two", map.ceilingEntry(2).getValue());
        assertEquals("three", map.higherEntry(2).getValue());

        assertEquals("one", map.firstEntry().getValue());
        assertEquals("three", map.lastEntry().getValue());
    }

    @Test
    public void testSubMapInclusiveExclusive() {
        SealableNavigableMap<Integer, String> map = createMutableMap(); // 1,2,3
        NavigableMap<Integer, String> sub = map.subMap(1, true, 3, false);
        assertEquals(2, sub.size()); // should contain 1 and 2
        assertTrue(sub.containsKey(1));
        assertTrue(sub.containsKey(2));
        assertFalse(sub.containsKey(3));
    }

    @Test
    public void testHeadMapAndTailMap() {
        SealableNavigableMap<Integer, String> map = createMutableMap(); // 1,2,3
        SortedMap<Integer, String> head = map.headMap(2);
        assertEquals(1, head.size());
        assertTrue(head.containsKey(1));

        SortedMap<Integer, String> tail = map.tailMap(2);
        assertEquals(2, tail.size());
        assertTrue(tail.containsKey(2));
        assertTrue(tail.containsKey(3));
    }

    @Test
    public void testDescendingMapOrder() {
        SealableNavigableMap<Integer, String> map = createMutableMap(); // 1,2,3
        NavigableMap<Integer, String> desc = map.descendingMap();
        Iterator<Integer> it = desc.keySet().iterator();
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
    }

    @Test
    public void testKeySetValuesEntrySetAreWrapped() {
        SealableNavigableMap<Integer, String> map = createMutableMap();
        Set<Integer> keys = map.keySet();
        Collection<String> values = map.values();
        Set<Map.Entry<Integer, String>> entries = map.entrySet();

        assertThat(keys, containsInAnyOrder(1, 2, 3));
        assertThat(values, containsInAnyOrder("one", "two", "three"));
        assertEquals(3, entries.size());
    }

    /* ----------------------------------------------------------------------
     *  SEALING BEHAVIOUR – MUTATING OPERATIONS MUST THROW
     * ---------------------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testPutWhenSealedThrows() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(supplierFrom(sealed));
        map.put(1, "one"); // should throw
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveWhenSealedThrows() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(supplierFrom(sealed));
        map.remove(1);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearWhenSealedThrows() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(supplierFrom(sealed));
        map.clear();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPutAllWhenSealedThrows() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(supplierFrom(sealed));
        Map<Integer, String> other = new HashMap<>();
        other.put(5, "five");
        map.putAll(other);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPollFirstEntryWhenSealedThrows() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(supplierFrom(sealed));
        map.pollFirstEntry();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPollLastEntryWhenSealedThrows() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(supplierFrom(sealed));
        map.pollLastEntry();
    }

    @Test
    public void testSealedStateCanToggleAtRuntime() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(supplierFrom(sealed));

        // mutable phase
        map.put(10, "ten");
        assertEquals("ten", map.get(10));

        // seal it
        sealed.set(true);
        try {
            map.put(11, "eleven");
            fail("Expected UnsupportedOperationException after sealing");
        } catch (UnsupportedOperationException ignored) {
        }

        // unseal again
        sealed.set(false);
        map.put(11, "eleven");
        assertEquals("eleven", map.get(11));
    }

    /* ----------------------------------------------------------------------
     *  EDGE CASES & VIEW‑LEVEL SEALING
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testPutNullKeyThrowsNPE() {
        SealableNavigableMap<Integer, String> map = createMutableMap();
        map.put(null, "nullKey"); // ConcurrentSkipListMap does not allow null keys
    }

    @Test
    public void testSubMapViewRespectsSealing() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableMap<Integer, String> base = new SealableNavigableMap<>(supplierFrom(sealed));
        base.put(1, "one");
        base.put(2, "two");
        base.put(3, "three");

        NavigableMap<Integer, String> sub = base.subMap(1, true, 3, false); // contains 1,2
        sub.put(4, "four");
        assertEquals("four", base.get(4));

        sealed.set(true);
        try {
            sub.remove(1);
            fail("Expected UnsupportedOperationException on sub‑map mutation when sealed");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testHeadMapViewRespectsSealing() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableMap<Integer, String> base = new SealableNavigableMap<>(supplierFrom(sealed));
        base.putAll(Map.of(1, "one", 2, "two", 3, "three"));

        SortedMap<Integer, String> head = base.headMap(2, true); // 1,2
        head.put(0, "zero");
        assertTrue(base.containsKey(0));

        sealed.set(true);
        try {
            head.clear();
            fail("Expected UnsupportedOperationException on head‑map clear when sealed");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testTailMapViewRespectsSealing() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableMap<Integer, String> base = new SealableNavigableMap<>(supplierFrom(sealed));
        base.putAll(Map.of(1, "one", 2, "two", 3, "three"));

        SortedMap<Integer, String> tail = base.tailMap(2, false); // 3 only
        assertEquals(1, tail.size());
        assertTrue(tail.containsKey(3));

        sealed.set(true);
        try {
            tail.put(4, "four");
            fail("Expected UnsupportedOperationException on tail‑map put when sealed");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testDescendingKeySetOrderAndSealing() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(supplierFrom(sealed));
        map.putAll(Map.of(1, "one", 2, "two", 3, "three"));

        NavigableSet<Integer> descSet = map.descendingKeySet();
        Iterator<Integer> it = descSet.iterator();
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());

        sealed.set(true);
        try {
            descSet.pollFirst(); // mutating operation
            fail("Expected UnsupportedOperationException on descendingKeySet mutation when sealed");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testEqualsHashCodeAndToStringDelegateToUnderlyingMap() {
        SealableNavigableMap<Integer, String> map1 = createMutableMap();
        SealableNavigableMap<Integer, String> map2 = createMutableMap();

        assertTrue(map1.equals(map2));
        assertEquals(map1.hashCode(), map2.hashCode());
        assertThat(map1.toString(), containsString("one"));
        assertThat(map1.toString(), containsString("two"));
        assertThat(map1.toString(), containsString("three"));
    }

    @Test
    public void testComparatorIsNullForNaturalOrdering() {
        SealableNavigableMap<Integer, String> map = createMutableMap();
        assertNull(map.comparator()); // ConcurrentNavigableMapNullSafe uses natural ordering
    }

    @Test
    public void testConstructionFromSortedMapCopiesElements() {
        SortedMap<Integer, String> sorted = new TreeMap<>();
        sorted.put(5, "five");
        sorted.put(10, "ten");

        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(sorted, supplierFrom(sealed));

        assertEquals(2, map.size());
        assertEquals("five", map.get(5));
        assertEquals("ten", map.get(10));
    }

    @Test
    public void testConstructionFromNavigableMapWrapsDirectly() {
        NavigableMap<Integer, String> backing = new TreeMap<>();
        backing.put(7, "seven");
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(backing, supplierFrom(sealed));

        // Mutate through the original map and see it reflected
        backing.put(8, "eight");
        assertEquals("eight", map.get(8));
    }
}
