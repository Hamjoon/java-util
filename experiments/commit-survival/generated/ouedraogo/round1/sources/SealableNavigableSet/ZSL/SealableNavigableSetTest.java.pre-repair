package com.cedarsoftware.util;

import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SealableNavigableSetTest {

    private Supplier<Boolean> sealedSupplier;
    private AtomicBoolean sealedFlag;
    private SealableNavigableSet<Integer> set;

    @Before
    public void setUp() {
        sealedFlag = new AtomicBoolean(false);
        sealedSupplier = sealedFlag::get;
        set = new SealableNavigableSet<>(sealedSupplier);
    }

    /** Helper to fill the set with a known range of integers. */
    private void populateSet(int... values) {
        for (int v : values) {
            set.add(v);
        }
    }

    @Test
    public void testMutableOperationsWhenUnsealed() {
        // add
        assertTrue(set.add(5));
        assertTrue(set.contains(5));

        // addAll
        List<Integer> more = Arrays.asList(1, 2, 3);
        assertTrue(set.addAll(more));
        assertTrue(set.containsAll(more));

        // remove
        assertTrue(set.remove(2));
        assertFalse(set.contains(2));

        // removeAll
        assertTrue(set.removeAll(Arrays.asList(1, 3)));
        assertFalse(set.contains(1));
        assertFalse(set.contains(3));

        // retainAll
        set.addAll(Arrays.asList(10, 20, 30));
        assertTrue(set.retainAll(Arrays.asList(5, 10)));
        assertTrue(set.contains(5));
        assertTrue(set.contains(10));
        assertFalse(set.contains(20));
        assertFalse(set.contains(30));

        // pollFirst / pollLast
        set.clear();
        populateSet(4, 2, 8);
        assertEquals(Integer.valueOf(2), set.pollFirst());
        assertEquals(Integer.valueOf(8), set.pollLast());
        assertEquals(1, set.size());
        assertEquals(Integer.valueOf(4), set.first());

        // clear
        set.clear();
        assertTrue(set.isEmpty());
    }

    @Test
    public void testMutableOperationsWhenSealed() {
        set.addAll(Arrays.asList(1, 2, 3));
        sealedFlag.set(true); // now sealed

        // each mutable operation should throw UnsupportedOperationException
        try {
            set.add(4);
            fail("add should have thrown");
        } catch (UnsupportedOperationException ignored) {}

        try {
            set.addAll(Arrays.asList(5, 6));
            fail("addAll should have thrown");
        } catch (UnsupportedOperationException ignored) {}

        try {
            set.remove(1);
            fail("remove should have thrown");
        } catch (UnsupportedOperationException ignored) {}

        try {
            set.removeAll(Arrays.asList(1, 2));
            fail("removeAll should have thrown");
        } catch (UnsupportedOperationException ignored) {}

        try {
            set.retainAll(Arrays.asList(2));
            fail("retainAll should have thrown");
        } catch (UnsupportedOperationException ignored) {}

        try {
            set.clear();
            fail("clear should have thrown");
        } catch (UnsupportedOperationException ignored) {}

        try {
            set.pollFirst();
            fail("pollFirst should have thrown");
        } catch (UnsupportedOperationException ignored) {}

        try {
            set.pollLast();
            fail("pollLast should have thrown");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testIteratorAndRemoveRespectSeal() {
        populateSet(10, 20, 30);
        Iterator<Integer> it = set.iterator();

        // iterator should return the elements in order
        List<Integer> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertEquals(Arrays.asList(10, 20, 30), iterated);

        // remove via iterator when unsealed
        it = set.iterator();
        while (it.hasNext()) {
            Integer v = it.next();
            if (v.equals(20)) {
                it.remove();
            }
        }
        assertFalse(set.contains(20));
        assertEquals(2, set.size());

        // remove via iterator when sealed
        sealedFlag.set(true);
        it = set.iterator();
        while (it.hasNext()) {
            it.next(); // just advance
        }
        it = set.iterator();
        it.next(); // move to first element
        try {
            it.remove();
            fail("Iterator.remove should have thrown when sealed");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testNavigationalMethods() {
        populateSet(5, 15, 25, 35);
        assertEquals(Integer.valueOf(5), set.first());
        assertEquals(Integer.valueOf(35), set.last());

        assertEquals(Integer.valueOf(15), set.lower(20));
        assertEquals(Integer.valueOf(15), set.floor(15));
        assertEquals(Integer.valueOf(25), set.ceiling(20));
        assertEquals(Integer.valueOf(25), set.higher(20));
    }

    @Test
    public void testViewMethodsHonorSealState() {
        populateSet(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

        // SubSet view
        NavigableSet<Integer> sub = set.subSet(3, true, 7, false);
        assertTrue(sub.containsAll(Arrays.asList(3,4,5,6)));
        assertFalse(sub.contains(7));

        // HeadSet view
        NavigableSet<Integer> head = set.headSet(5, true);
        assertTrue(head.containsAll(Arrays.asList(1,2,3,4,5)));
        assertFalse(head.contains(6));

        // TailSet view
        NavigableSet<Integer> tail = set.tailSet(8, false);
        assertTrue(tail.containsAll(Arrays.asList(9,10)));
        assertFalse(tail.contains(8));

        // DescendingSet view
        NavigableSet<Integer> desc = set.descendingSet();
        Iterator<Integer> descIt = desc.iterator();
        List<Integer> descList = new ArrayList<>();
        while (descIt.hasNext()) descList.add(descIt.next());
        List<Integer> expectedDesc = new ArrayList<>(Arrays.asList(10,9,8,7,6,5,4,3,2,1));
        assertEquals(expectedDesc, descList);

        // Mutate via view when unsealed
        assertTrue(sub.add(6)); // duplicate ignored, returns false
        assertTrue(sub.remove(3));
        assertFalse(set.contains(3));
        assertEquals(9, set.size());

        // Seal and verify mutations via view throw
        sealedFlag.set(true);
        try {
            head.add(0);
            fail("headSet.add should have thrown when sealed");
        } catch (UnsupportedOperationException ignored) {}

        try {
            tail.remove(9);
            fail("tailSet.remove should have thrown when sealed");
        } catch (UnsupportedOperationException ignored) {}

        try {
            desc.clear();
            fail("descendingSet.clear should have thrown when sealed");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testEqualsHashCodeToStringDelegation() {
        populateSet(2, 4, 6);
        Set<Integer> other = new TreeSet<>(Arrays.asList(2,4,6));
        assertTrue(set.equals(other));
        assertEquals(other.hashCode(), set.hashCode());
        assertEquals(other.toString(), set.toString());

        // Ensure equals is true when comparing to itself
        assertTrue(set.equals(set));
    }

    @Test
    public void testConstructorWithComparatorAndCollection() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        List<Integer> list = Arrays.asList(1, 2, 3);
        SealableNavigableSet<Integer> reverseSet = new SealableNavigableSet<>(reverse, sealedSupplier);
        reverseSet.addAll(list);
        // With reverse order, first element should be the highest number
        assertEquals(Integer.valueOf(3), reverseSet.first());
        assertEquals(Integer.valueOf(1), reverseSet.last());
    }

    @Test
    public void testConstructorWrappingExistingNavigableSet() {
        NavigableSet<Integer> backing = new TreeSet<>(Arrays.asList(10, 20, 30));
        SealableNavigableSet<Integer> wrapper = new SealableNavigableSet<>(backing, sealedSupplier);
        assertEquals(3, wrapper.size());
        assertTrue(wrapper.contains(20));

        // Mutate via wrapper when unsealed
        wrapper.add(40);
        assertTrue(backing.contains(40));

        // Seal and verify backing cannot be mutated through wrapper
        sealedFlag.set(true);
        try {
            wrapper.remove(10);
            fail("remove should have thrown when sealed");
        } catch (UnsupportedOperationException ignored) {}

        // Backing set itself is still mutable directly (outside the wrapper)
        backing.remove(20);
        assertFalse(wrapper.contains(20));
    }
}
