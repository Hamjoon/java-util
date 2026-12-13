package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SealableNavigableSetTest {

    /**
     * Helper to create a mutable/immutable supplier that can be toggled during a test.
     */
    private Supplier<Boolean> mutableSupplier(AtomicBoolean sealedFlag) {
        return sealedFlag::get;
    }

    /* -------------------------------------------------------------
     *  Basic mutable operations when the set is *unsealed*
     * ------------------------------------------------------------- */
    @Test
    public void testAddRemoveWhenUnsealed() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier(sealed));

        // add elements
        assertTrue(set.add(1));
        assertTrue(set.add(2));
        assertTrue(set.add(3));
        assertEquals(3, set.size());

        // contains checks
        assertTrue(set.contains(2));
        assertFalse(set.contains(4));

        // remove element
        assertTrue(set.remove(2));
        assertFalse(set.contains(2));
        assertEquals(2, set.size());

        // clear
        set.clear();
        assertTrue(set.isEmpty());
    }

    /* -------------------------------------------------------------
     *  Mutating methods must throw when the set is sealed
     * ------------------------------------------------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testAddWhenSealedThrows() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(mutableSupplier(sealed));

        // This should throw because the supplier reports "sealed"
        set.add("illegal");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveWhenSealedThrows() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(mutableSupplier(sealed));
        set.add("keep");
        sealed.set(true);               // seal after having added an element
        set.remove("keep");             // should throw
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearWhenSealedThrows() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier(sealed));
        set.addAll(Arrays.asList(1, 2, 3));
        sealed.set(true);
        set.clear();                    // must throw
    }

    /* -------------------------------------------------------------
     *  Iterator#remove must respect sealing
     * ------------------------------------------------------------- */
    @Test
    public void testIteratorRemoveRespectsSeal() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier(sealed));
        set.addAll(Arrays.asList(10, 20, 30));

        // Unsealed – iterator remove works
        Iterator<Integer> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(10), it.next());
        it.remove();                    // should succeed
        assertFalse(set.contains(10));

        // Seal the set now
        sealed.set(true);
        it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(20), it.next());

        try {
            it.remove();
            fail("Expected UnsupportedOperationException when removing via iterator on a sealed set");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }

    /* -------------------------------------------------------------
     *  Sub‑set, head‑set and tail‑set must propagate the sealed flag
     * ------------------------------------------------------------- */
    @Test
    public void testSubSetHonorsSealing() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier(sealed));
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));

        NavigableSet<Integer> sub = set.subSet(2, true, 4, true);
        assertEquals(3, sub.size());
        assertTrue(sub.containsAll(Arrays.asList(2, 3, 4)));

        // Mutate through sub‑set while unsealed
        assertTrue(sub.remove(3));
        assertFalse(set.contains(3));

        // Seal the original set and attempt a mutation via the sub‑set
        sealed.set(true);
        try {
            sub.add(3);
            fail("Expected UnsupportedOperationException when adding via subSet on a sealed set");
        } catch (UnsupportedOperationException ignored) {
        }
        try {
            sub.remove(2);
            fail("Expected UnsupportedOperationException when removing via subSet on a sealed set");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testHeadSetAndTailSetPropagation() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier(sealed));
        set.addAll(Arrays.asList(10, 20, 30, 40, 50));

        NavigableSet<Integer> head = set.headSet(30, false); // {10,20}
        NavigableSet<Integer> tail = set.tailSet(30, true); // {30,40,50}

        assertEquals(2, head.size());
        assertTrue(head.containsAll(Arrays.asList(10, 20)));
        assertEquals(3, tail.size());
        assertTrue(tail.containsAll(Arrays.asList(30, 40, 50)));

        // Seal and verify mutations are blocked on both views
        sealed.set(true);
        try {
            head.add(15);
            fail("Expected exception on headSet mutation when sealed");
        } catch (UnsupportedOperationException ignored) { }

        try {
            tail.remove(40);
            fail("Expected exception on tailSet mutation when sealed");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* -------------------------------------------------------------
     *  descendingSet and its iterator must also respect sealing
     * ------------------------------------------------------------- */
    @Test
    public void testDescendingSetAndIterator() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(mutableSupplier(sealed));
        set.addAll(Arrays.asList("a", "b", "c"));

        NavigableSet<String> descending = set.descendingSet();
        List<String> expected = Arrays.asList("c", "b", "a");
        assertEquals(expected, new ArrayList<>(descending));

        // Unsealed – iterator remove works
        Iterator<String> it = descending.iterator();
        assertTrue(it.hasNext());
        assertEquals("c", it.next());
        it.remove();                     // remove "c"
        assertFalse(set.contains("c"));
        assertEquals(2, set.size());

        // Seal and verify iterator.remove is blocked
        sealed.set(true);
        it = descending.iterator();
        assertTrue(it.hasNext());
        assertEquals("b", it.next());
        try {
            it.remove();
            fail("Expected exception when removing via descending iterator on sealed set");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* -------------------------------------------------------------
     *  Equality, hashCode and toString should delegate to the backing set
     * ------------------------------------------------------------- */
    @Test
    public void testEqualsHashCodeToString() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set1 = new SealableNavigableSet<>(mutableSupplier(sealed));
        SealableNavigableSet<Integer> set2 = new SealableNavigableSet<>(mutableSupplier(sealed));

        set1.addAll(Arrays.asList(5, 1, 9));
        set2.addAll(Arrays.asList(5, 1, 9));

        assertEquals(set1, set2);
        assertEquals(set1.hashCode(), set2.hashCode());
        assertEquals(set1.toString(), set2.toString());

        // Different content -> not equal
        set2.add(100);
        assertNotEquals(set1, set2);
    }

    /* -------------------------------------------------------------
     *  Iterator must wrap Map.Entry elements with SealAwareEntry
     * ------------------------------------------------------------- */
    @Test
    public void testIteratorWrapsMapEntryWithSealAwareEntry() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Map.Entry<Integer, String>> set =
                new SealableNavigableSet<>(mutableSupplier(sealed));

        // Populate with simple map entries
        set.add(new AbstractMap.SimpleEntry<>(1, "one"));
        set.add(new AbstractMap.SimpleEntry<>(2, "two"));

        Iterator<Map.Entry<Integer, String>> it = set.iterator();
        assertTrue(it.hasNext());
        Map.Entry<Integer, String> entry = it.next();

        // Verify that the entry is a SealAwareEntry (inner class of SealableSet)
        assertThat(entry.getClass().getName(),
                containsString("SealableSet$SealAwareEntry"));

        // The entry should behave like a normal map entry
        assertEquals(Integer.valueOf(1), entry.getKey());
        assertEquals("one", entry.getValue());

        // Changing the value is allowed while unsealed
        entry.setValue("uno");
        assertEquals("uno", entry.getValue());

        // Seal the set and verify that further mutation attempts throw
        sealed.set(true);
        it = set.iterator();
        Map.Entry<Integer, String> sealedEntry = it.next(); // first entry again
        try {
            sealedEntry.setValue("changed");
            fail("Expected UnsupportedOperationException when mutating a sealed entry");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* -------------------------------------------------------------
     *  pollFirst / pollLast behave like mutable APIs and respect sealing
     * ------------------------------------------------------------- */
    @Test
    public void testPollFirstAndLastRespectsSeal() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier(sealed));
        set.addAll(Arrays.asList(3, 1, 4, 2));

        // Unsealed – poll works
        assertEquals(Integer.valueOf(1), set.pollFirst());
        assertEquals(Integer.valueOf(4), set.pollLast());
        assertEquals(2, set.size());

        // Seal and verify poll throws
        sealed.set(true);
        try {
            set.pollFirst();
            fail("Expected exception on pollFirst when sealed");
        } catch (UnsupportedOperationException ignored) { }

        try {
            set.pollLast();
            fail("Expected exception on pollLast when sealed");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* -------------------------------------------------------------
     *  Verify lower / floor / ceiling / higher delegate correctly
     * ------------------------------------------------------------- */
    @Test
    public void testNavigationalQueries() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier(sealed));
        set.addAll(Arrays.asList(10, 20, 30, 40));

        assertEquals(Integer.valueOf(20), set.lower(30));
        assertEquals(Integer.valueOf(30), set.floor(30));
        assertEquals(Integer.valueOf(30), set.ceiling(30));
        assertEquals(Integer.valueOf(40), set.higher(30));
    }

    /* -------------------------------------------------------------
     *  Verify that the comparator, first and last work as expected
     * ------------------------------------------------------------- */
    @Test
    public void testComparatorFirstLast() {
        Comparator<String> reverse = Comparator.reverseOrder();
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(reverse, mutableSupplier(sealed));

        set.addAll(Arrays.asList("a", "b", "c"));
        assertEquals(reverse, set.comparator());

        // With reverse order, first() should be the greatest element
        assertEquals("c", set.first());
        assertEquals("a", set.last());
    }
}
