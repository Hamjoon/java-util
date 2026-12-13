package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 test suite for {@link SealableNavigableMap}.
 *
 * The suite follows the required steps:
 *
 * 1. List all public methods (see {@code PUBLIC_METHODS} comment block).
 * 2. Provide a basic test for the normal (un‑sealed) behaviour of each method.
 * 3. Identify edge‑cases and exception scenarios (sealed state, empty map,
 *    boundary keys, null values, etc.).
 * 4. Add dedicated tests that verify those edge‑cases.
 * 5. Merge everything into a single test class.
 *
 * The tests use only the constructors and methods that are present in the
 * supplied source file. No mocking or external libraries are used apart from
 * JUnit‑4 and Hamcrest.
 */
public class SealableNavigableMapTest {

    /** Supplier that can be toggled to simulate sealed / mutable states. */
    private static class ToggleSupplier implements Supplier<Boolean> {
        private volatile boolean sealed;
        @Override public Boolean get() { return sealed; }
        void setSealed(boolean sealed) { this.sealed = sealed; }
    }

    private ToggleSupplier mutableSupplier;   // returns false → map is mutable
    private ToggleSupplier sealedSupplier;    // returns true  → map is sealed

    private SealableNavigableMap<Integer, String> mutableMap;
    private SealableNavigableMap<Integer, String> sealedMap;

    /** Populate a NavigableMap with a few deterministic entries. */
    private static NavigableMap<Integer, String> sampleData() {
        NavigableMap<Integer, String> m = new TreeMap<>();
        m.put(1, "one");
        m.put(2, "two");
        m.put(3, "three");
        return m;
    }

    @Before
    public void setUp() {
        mutableSupplier = new ToggleSupplier();
        mutableSupplier.setSealed(false);

        sealedSupplier = new ToggleSupplier();
        sealedSupplier.setSealed(true);

        mutableMap = new SealableNavigableMap<>(mutableSupplier);
        sealedMap  = new SealableNavigableMap<>(sealedSupplier);

        // Fill both maps with the same data (sealedMap is immutable after construction)
        mutableMap.putAll(sampleData());
        sealedMap.putAll(sampleData());
    }

    // -----------------------------------------------------------------------
    // 1. PUBLIC METHOD LIST (for reference)
    // -----------------------------------------------------------------------
    /*
    boolean equals(Object o)
    int hashCode()
    String toString()
    boolean isEmpty()
    boolean containsKey(Object key)
    boolean containsValue(Object value)
    int size()
    V get(Object key)
    Comparator<? super K> comparator()
    K firstKey()
    K lastKey()
    Set<K> keySet()
    Collection<V> values()
    Set<Entry<K,V>> entrySet()
    Map.Entry<K,V> lowerEntry(K key)
    K lowerKey(K key)
    Map.Entry<K,V> floorEntry(K key)
    K floorKey(K key)
    Map.Entry<K,V> ceilingEntry(K key)
    K ceilingKey(K key)
    Map.Entry<K,V> higherEntry(K key)
    K higherKey(K key)
    Map.Entry<K,V> firstEntry()
    Map.Entry<K,V> lastEntry()
    NavigableMap<K,V> descendingMap()
    NavigableSet<K> navigableKeySet()
    NavigableSet<K> descendingKeySet()
    SortedMap<K,V> subMap(K fromKey, K toKey)
    NavigableMap<K,V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive)
    SortedMap<K,V> headMap(K toKey)
    NavigableMap<K,V> headMap(K toKey, boolean inclusive)
    SortedMap<K,V> tailMap(K fromKey)
    NavigableMap<K,V> tailMap(K fromKey, boolean inclusive)
    Map.Entry<K,V> pollFirstEntry()
    Map.Entry<K,V> pollLastEntry()
    V put(K key, V value)
    V remove(Object key)
    void putAll(Map<? extends K, ? extends V> m)
    void clear()
    */

    // -----------------------------------------------------------------------
    // 2. BASIC FUNCTIONALITY TESTS (un‑sealed / mutable map)
    // -----------------------------------------------------------------------

    @Test
    public void testSizeAndIsEmpty() {
        assertEquals(3, mutableMap.size());
        assertFalse(mutableMap.isEmpty());
        mutableMap.clear();
        assertEquals(0, mutableMap.size());
        assertTrue(mutableMap.isEmpty());
    }

    @Test
    public void testContainsKeyAndValue() {
        assertTrue(mutableMap.containsKey(2));
        assertFalse(mutableMap.containsKey(99));
        assertTrue(mutableMap.containsValue("three"));
        assertFalse(mutableMap.containsValue("nine"));
    }

    @Test
    public void testGetAndPut() {
        assertEquals("two", mutableMap.get(2));
        mutableMap.put(4, "four");
        assertEquals("four", mutableMap.get(4));
        assertEquals(4, mutableMap.size());
    }

    @Test
    public void testComparator() {
        Comparator<Integer> comp = mutableMap.comparator();
        // TreeMap with natural ordering returns null comparator
        assertNull(comp);
    }

    @Test
    public void testFirstAndLastKey() {
        assertEquals(Integer.valueOf(1), mutableMap.firstKey());
        assertEquals(Integer.valueOf(3), mutableMap.lastKey());
    }

    @Test
    public void testKeySetAndValues() {
        Set<Integer> keys = mutableMap.keySet();
        assertThat(keys, containsInAnyOrder(1,2,3));

        Collection<String> values = mutableMap.values();
        assertThat(values, containsInAnyOrder("one","two","three"));
    }

    @Test
    public void testEntrySet() {
        Set<Map.Entry<Integer,String>> entries = mutableMap.entrySet();
        Map<Integer,String> copy = new HashMap<>();
        for (Map.Entry<Integer,String> e : entries) {
            copy.put(e.getKey(), e.getValue());
        }
        assertEquals(sampleData(), copy);
    }

    @Test
    public void testNavigableMethods() {
        assertEquals(Integer.valueOf(1), mutableMap.lowerKey(2));
        assertEquals(Integer.valueOf(2), mutableMap.floorKey(2));
        assertEquals(Integer.valueOf(2), mutableMap.ceilingKey(2));
        assertEquals(Integer.valueOf(3), mutableMap.higherKey(2));

        assertEquals(Integer.valueOf(1), mutableMap.lowerEntry(2).getKey());
        assertEquals(Integer.valueOf(2), mutableMap.floorEntry(2).getKey());
        assertEquals(Integer.valueOf(2), mutableMap.ceilingEntry(2).getKey());
        assertEquals(Integer.valueOf(3), mutableMap.higherEntry(2).getKey());

        assertEquals(Integer.valueOf(1), mutableMap.firstEntry().getKey());
        assertEquals(Integer.valueOf(3), mutableMap.lastEntry().getKey());
    }

    @Test
    public void testDescendingMapAndKeySet() {
        NavigableMap<Integer,String> desc = mutableMap.descendingMap();
        Iterator<Integer> it = desc.keySet().iterator();
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
    }

    @Test
    public void testSubMapInclusiveExclusive() {
        NavigableMap<Integer,String> sub = mutableMap.subMap(1, true, 3, false);
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey(1));
        assertTrue(sub.containsKey(2));
        assertFalse(sub.containsKey(3));
    }

    @Test
    public void testHeadMap() {
        NavigableMap<Integer,String> head = mutableMap.headMap(2, true);
        assertEquals(2, head.size());
        assertTrue(head.containsKey(1));
        assertTrue(head.containsKey(2));
    }

    @Test
    public void testTailMap() {
        NavigableMap<Integer,String> tail = mutableMap.tailMap(2, false);
        assertEquals(1, tail.size());
        assertTrue(tail.containsKey(3));
    }

    @Test
    public void testPollFirstAndLastEntry() {
        Map.Entry<Integer,String> first = mutableMap.pollFirstEntry();
        assertEquals(Integer.valueOf(1), first.getKey());
        assertEquals(2, mutableMap.size());

        Map.Entry<Integer,String> last = mutableMap.pollLastEntry();
        assertEquals(Integer.valueOf(3), last.getKey());
        assertEquals(1, mutableMap.size());
    }

    @Test
    public void testRemoveAndClear() {
        mutableMap.remove(2);
        assertFalse(mutableMap.containsKey(2));
        assertEquals(2, mutableMap.size());

        mutableMap.clear();
        assertTrue(mutableMap.isEmpty());
    }

    @Test
    public void testEqualsHashCodeToString() {
        SealableNavigableMap<Integer,String> other = new SealableNavigableMap<>(mutableSupplier);
        other.putAll(sampleData());

        assertTrue(mutableMap.equals(other));
        assertEquals(mutableMap.hashCode(), other.hashCode());
        assertEquals("{1=one, 2=two, 3=three}", mutableMap.toString());
    }

    // -----------------------------------------------------------------------
    // 3. EDGE CASES & EXCEPTION SCENARIOS (sealed map)
    // -----------------------------------------------------------------------

    @Test(expected = UnsupportedOperationException.class)
    public void testPutWhenSealed() {
        sealedMap.put(5, "five");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveWhenSealed() {
        sealedMap.remove(1);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearWhenSealed() {
        sealedMap.clear();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPollFirstEntryWhenSealed() {
        sealedMap.pollFirstEntry();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPollLastEntryWhenSealed() {
        sealedMap.pollLastEntry();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPutAllWhenSealed() {
        Map<Integer,String> extra = new HashMap<>();
        extra.put(6, "six");
        sealedMap.putAll(extra);
    }

    @Test
    public void testImmutableMethodsStillWorkWhenSealed() {
        assertEquals(3, sealedMap.size());
        assertTrue(sealedMap.containsKey(2));
        assertEquals("three", sealedMap.get(3));
        assertEquals(Integer.valueOf(1), sealedMap.firstKey());
        assertEquals(Integer.valueOf(3), sealedMap.lastKey());

        // keySet removal should also be prohibited because it delegates to SealableSet
        Set<Integer> ks = sealedMap.keySet();
        try {
            ks.remove(1);
            fail("Expected UnsupportedOperationException from sealed keySet");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testSubMapOnEmptyRange() {
        NavigableMap<Integer,String> empty = mutableMap.subMap(4, true, 5, true);
        assertTrue(empty.isEmpty());
    }

    @Test
    public void testHeadMapExclusiveBoundary() {
        NavigableMap<Integer,String> head = mutableMap.headMap(2, false);
        assertEquals(1, head.size());
        assertTrue(head.containsKey(1));
        assertFalse(head.containsKey(2));
    }

    @Test
    public void testTailMapInclusiveBoundary() {
        NavigableMap<Integer,String> tail = mutableMap.tailMap(2, true);
        assertEquals(2, tail.size());
        assertTrue(tail.containsKey(2));
        assertTrue(tail.containsKey(3));
    }

    @Test
    public void testDescendingKeySetOrder() {
        NavigableSet<Integer> descendingKeys = mutableMap.descendingKeySet();
        Iterator<Integer> it = descendingKeys.iterator();
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
    }

    @Test
    public void testNavigableKeySetIsSealable() {
        NavigableSet<Integer> navSet = mutableMap.navigableKeySet();
        assertTrue(navSet.remove(2));
        assertFalse(mutableMap.containsKey(2));
    }

    @Test
    public void testValuesListIsSealable() {
        Collection<String> vals = mutableMap.values();
        assertTrue(vals.remove("one"));
        assertFalse(mutableMap.containsValue("one"));
    }

    // -----------------------------------------------------------------------
    // 4. COMPLEX SCENARIOS (mixing sealed / mutable transitions)
    // -----------------------------------------------------------------------

    @Test
    public void testToggleSealedStateDuringOperations() {
        // start mutable
        mutableMap.put(10, "ten");
        assertTrue(mutableMap.containsKey(10));

        // seal it
        mutableSupplier.setSealed(true);
        try {
            mutableMap.put(11, "eleven");
            fail("Should have thrown when sealed");
        } catch (UnsupportedOperationException ignored) {}

        // unseal again
        mutableSupplier.setSealed(false);
        mutableMap.put(11, "eleven");
        assertTrue(mutableMap.containsKey(11));
    }

    @Test
    public void testViewReflectsUnderlyingChanges() {
        // Obtain a sub‑map view while mutable
        NavigableMap<Integer,String> sub = mutableMap.subMap(1, true, 3, true);
        sub.remove(2);
        assertFalse(mutableMap.containsKey(2));
        assertEquals(2, mutableMap.size());

        // Seal the underlying map and ensure view also becomes immutable
        mutableSupplier.setSealed(true);
        try {
            sub.put(4, "four");
            fail("Expected exception from sealed view");
        } catch (UnsupportedOperationException ignored) {}
    }

    // -----------------------------------------------------------------------
    // Helper: sample data used throughout the tests
    // -----------------------------------------------------------------------
    private static final NavigableMap<Integer,String> SAMPLE_DATA = sampleData();
}
