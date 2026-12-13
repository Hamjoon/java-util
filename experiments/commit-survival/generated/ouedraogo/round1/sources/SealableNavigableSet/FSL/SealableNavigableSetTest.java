package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 test suite for {@link SealableNavigableSet}.
 *
 * The tests cover:
 * <ul>
 *   <li>Mutable operations when the set is unsealed.</li>
 *   <li>Immutable behaviour when the set is sealed (exception throwing).</li>
 *   <li>Iterator removal respecting the sealed flag.</li>
 *   <li>View methods (subSet, headSet, tailSet, descendingSet) honour the seal.</li>
 *   <li>Delegation of read‑only API methods to the underlying {@link NavigableSet}.</li>
 *   <li>Special handling of {@link Map.Entry} elements inside the iterator.</li>
 * </ul>
 */
public class SealableNavigableSetTest {

    /** Helper to create a mutable/immutable supplier that can be toggled during a test. */
    private static Supplier<Boolean> sealableSupplier(AtomicBoolean flag) {
        return flag::get;
    }

    /** Simple comparator for reverse order – used to test comparator delegation. */
    private static final Comparator<Integer> REVERSE_INT_COMPARATOR = Comparator.<Integer>reverseOrder();

    /** --------------------------------------------------------------------- */
    /**  READ‑ONLY API DELEGATION                                            */
    /** --------------------------------------------------------------------- */

    @Test
    public void testEqualsHashCodeAndToStringDelegate() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        NavigableSet<String> backing = new TreeSet<>(Arrays.asList("a", "b", "c"));
        SealableNavigableSet<String> set = new SealableNavigableSet<>(backing, sealableSupplier(sealed));

        // equals
        assertTrue(set.equals(backing));
        assertTrue(set.equals(set));

        // hashCode
        assertEquals(backing.hashCode(), set.hashCode());

        // toString
        assertEquals(backing.toString(), set.toString());
    }

    @Test
    public void testSizeIsEmptyContainsAndContainsAll() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        Set<Integer> data = new HashSet<>(Arrays.asList(1, 2, 3));
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(data, sealableSupplier(sealed));

        assertEquals(3, set.size());
        assertFalse(set.isEmpty());

        assertTrue(set.contains(2));
        assertFalse(set.contains(99));

        assertTrue(set.containsAll(Arrays.asList(1, 3)));
        assertFalse(set.containsAll(Arrays.asList(1, 4)));
    }

    @Test
    public void testComparatorFirstLastAndNavigationalMethods() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(REVERSE_INT_COMPARATOR, sealableSupplier(sealed));
        set.addAll(Arrays.asList(5, 1, 3));

        // comparator
        assertEquals(REVERSE_INT_COMPARATOR, set.comparator());

        // ordering is reverse (largest element first)
        assertEquals(Integer.valueOf(5), set.first());
        assertEquals(Integer.valueOf(1), set.last());

        // navigational helpers
        assertEquals(Integer.valueOf(3), set.lower(5));   // element just below 5
        assertEquals(Integer.valueOf(5), set.higher(3));  // element just above 3
        assertEquals(Integer.valueOf(3), set.floor(3));
        assertEquals(Integer.valueOf(3), set.ceiling(3));
    }

    /** --------------------------------------------------------------------- */
    /**  MUTABLE OPERATIONS WHEN UNSEALED                                      */
    /** --------------------------------------------------------------------- */

    @Test
    public void testAddRemoveClearWhenUnsealed() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier(sealed));

        // add
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertFalse(set.add("alpha")); // duplicate, set unchanged

        assertEquals(2, set.size());
        assertTrue(set.contains("beta"));

        // remove
        assertTrue(set.remove("alpha"));
        assertFalse(set.remove("gamma"));
        assertEquals(1, set.size());

        // clear
        set.clear();
        assertTrue(set.isEmpty());
    }

    @Test
    public void testAddAllAndRemoveAllAndRetainAll() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(sealedSupplier(sealed));

        assertTrue(set.addAll(Arrays.asList(1, 2, 3, 4)));
        assertEquals(4, set.size());

        // removeAll
        assertTrue(set.removeAll(Arrays.asList(2, 3)));
        assertFalse(set.contains(2));
        assertFalse(set.contains(3));
        assertEquals(2, set.size());

        // retainAll
        assertTrue(set.retainAll(Collections.singleton(4)));
        assertTrue(set.contains(4));
        assertEquals(1, set.size());
    }

    @Test
    public void testPollFirstAndPollLastWhenUnsealed() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier(sealed));
        set.addAll(Arrays.asList("a", "b", "c"));

        assertEquals("a", set.pollFirst());
        assertEquals("c", set.pollLast());
        assertEquals(1, set.size());
        assertEquals("b", set.first());
    }

    /** --------------------------------------------------------------------- */
    /**  IMMUTABLE BEHAVIOUR WHEN SEALED                                      */
    /** --------------------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testAddThrowsWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier(sealed));
        set.add("x"); // should throw
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveThrowsWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(sealedSupplier(sealed));
        set.add(42); // allowed because we added before sealing
        set.remove(42); // should throw
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearThrowsWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier(sealed));
        set.add("one");
        set.clear(); // throws
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPollFirstThrowsWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier(sealed));
        set.add("a");
        set.pollFirst(); // throws
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testIteratorRemoveThrowsWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(sealedSupplier(sealed));
        set.addAll(Arrays.asList(10, 20, 30));

        // First iteration while mutable – removal works
        Iterator<Integer> it = set.iterator();
        assertTrue(it.hasNext());
        it.next();
        it.remove(); // ok
        assertEquals(2, set.size());

        // Seal the set and try again
        sealed.set(true);
        Iterator<Integer> it2 = set.iterator();
        assertTrue(it2.hasNext());
        it2.next();
        it2.remove(); // must throw UnsupportedOperationException
    }

    /** --------------------------------------------------------------------- */
    /**  VIEW METHODS – SUBSET, HEADSET, TAILSET, DESCENDINGSET               */
    /** --------------------------------------------------------------------- */

    @Test
    public void testSubSetViewHonorsSeal() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(sealedSupplier(sealed));
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));

        NavigableSet<Integer> sub = set.subSet(2, true, 4, false); // [2,4)
        assertTrue(sub.containsAll(Arrays.asList(2, 3)));
        assertFalse(sub.contains(4));

        // modify through sub‑set while unsealed
        assertTrue(sub.add(2)); // already present – returns false, but no exception
        assertTrue(sub.remove(3));
        assertFalse(set.contains(3));

        // seal and verify that mutations via the view throw
        sealed.set(true);
        try {
            sub.add(2);
            fail("Expected UnsupportedOperationException on subSet.add when sealed");
        } catch (UnsupportedOperationException ignored) {}

        try {
            sub.remove(2);
            fail("Expected UnsupportedOperationException on subSet.remove when sealed");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testHeadSetAndTailSetViews() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(sealedSupplier(sealed));
        set.addAll(Arrays.asList(10, 20, 30, 40, 50));

        // headSet (exclusive)
        NavigableSet<Integer> head = set.headSet(30, false);
        assertTrue(head.containsAll(Arrays.asList(10, 20)));
        assertFalse(head.contains(30));

        // tailSet (inclusive)
        NavigableSet<Integer> tail = set.tailSet(30, true);
        assertTrue(tail.containsAll(Arrays.asList(30, 40, 50)));
        assertFalse(tail.contains(20));

        // Mutate via views while unsealed
        head.add(5);
        assertTrue(set.contains(5));

        tail.remove(40);
        assertFalse(set.contains(40));

        // Seal and verify view mutability is blocked
        sealed.set(true);
        try {
            head.add(1);
            fail("Expected exception on headSet.add when sealed");
        } catch (UnsupportedOperationException ignored) {}

        try {
            tail.remove(50);
            fail("Expected exception on tailSet.remove when sealed");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testDescendingSetAndIterators() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier(sealed));
        set.addAll(Arrays.asList("a", "b", "c"));

        NavigableSet<String> desc = set.descendingSet();
        Iterator<String> it = desc.iterator();

        List<String> descendingOrder = new ArrayList<>();
        while (it.hasNext()) {
            descendingOrder.add(it.next());
        }
        assertEquals(Arrays.asList("c", "b", "a"), descendingOrder);

        // The descendingSet should be a SealableNavigableSet – mutability follows the same seal
        desc.add("d");
        assertTrue(set.contains("d"));

        sealed.set(true);
        try {
            desc.add("e");
            fail("Expected exception on descendingSet.add when sealed");
        } catch (UnsupportedOperationException ignored) {}
    }

    /** --------------------------------------------------------------------- */
    /**  ITERATOR WRAP FOR MAP.ENTRY ELEMENTS                                   */
    /** --------------------------------------------------------------------- */

    @Test
    public void testIteratorWrapsMapEntryElements() throws Exception {
        AtomicBoolean sealed = new AtomicBoolean(false);
        // Use a NavigableSet of SimpleEntry objects
        NavigableSet<Map.Entry<Integer, String>> backing = new TreeSet<>(Comparator.comparing(Map.Entry::getKey));
        backing.add(new AbstractMap.SimpleEntry<>(1, "one"));
        backing.add(new AbstractMap.SimpleEntry<>(2, "two"));

        SealableNavigableSet<Map.Entry<Integer, String>> set =
                new SealableNavigableSet<>(backing, sealableSupplier(sealed));

        Iterator<Map.Entry<Integer, String>> it = set.iterator();
        assertTrue(it.hasNext());

        Map.Entry<Integer, String> wrapped = it.next();

        // The returned element must be an instance of SealableSet.SealAwareEntry
        // (the inner class is package‑private, so we use reflection to check the name)
        Class<?> clazz = wrapped.getClass();
        assertTrue("Iterator should wrap entries with SealAwareEntry",
                clazz.getName().endsWith("SealableSet$SealAwareEntry"));

        // The entry still behaves like a normal Map.Entry
        assertEquals(Integer.valueOf(1), wrapped.getKey());
        assertEquals("one", wrapped.getValue());

        // Changing the seal must affect the behavior of the entry's setValue()
        sealed.set(true);
        try {
            wrapped.setValue("uno");
            fail("Expected UnsupportedOperationException from sealed entry");
        } catch (UnsupportedOperationException ignored) {}
    }

    /** --------------------------------------------------------------------- */
    /**  CONSTRUCTORS THAT COPY COLLECTIONS / SORTED SETS                      */
    /** --------------------------------------------------------------------- */

    @Test
    public void testConstructorFromCollectionCopiesElements() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        List<String> src = Arrays.asList("x", "y", "z");
        SealableNavigableSet<String> set = new SealableNavigableSet<>(src, sealableSupplier(sealed));

        // Changing the original list must not affect the set
        src.set(0, "changed");
        assertFalse(set.contains("changed"));
        assertTrue(set.containsAll(Arrays.asList("x", "y", "z")));
    }

    @Test
    public void testConstructorFromSortedSetCopiesElements() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SortedSet<Integer> src = new TreeSet<>(Arrays.asList(7, 8, 9));
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(src, sealableSupplier(sealed));

        // Mutate source after construction
        src.remove(8);
        assertTrue(set.contains(8)); // still present in the SealableNavigableSet
    }

    @Test
    public void testWrappingExistingNavigableSet() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        NavigableSet<String> original = new TreeSet<>();
        original.addAll(Arrays.asList("alpha", "beta"));
        SealableNavigableSet<String> wrapper = new SealableNavigableSet<>(original, sealableSupplier(sealed));

        // Operations affect the original set directly when unsealed
        wrapper.add("gamma");
        assertTrue(original.contains("gamma"));

        sealed.set(true);
        try {
            wrapper.add("delta");
            fail("Expected exception when adding to wrapped set while sealed");
        } catch (UnsupportedOperationException ignored) {}
    }

    /** --------------------------------------------------------------------- */
    /**  TO-ARRAY VARIANTS                                                    */
    /** --------------------------------------------------------------------- */

    @Test
    public void testToArrayVariants() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(sealedSupplier(sealed));
        set.addAll(Arrays.asList(3, 1, 2));

        Object[] objArray = set.toArray();
        assertArrayEquals(new Object[]{1, 2, 3}, objArray);

        Integer[] intArray = set.toArray(new Integer[0]);
        assertArrayEquals(new Integer[]{1, 2, 3}, intArray);
    }
}
