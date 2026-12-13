package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafeTest {

    /* -------------------------------------------------------
     *  Public constructors (signatures listed for reference)
     *  - ConcurrentNavigableSetNullSafe()
     *  - ConcurrentNavigableSetNullSafe(Comparator<? super E> comparator)
     *  - ConcurrentNavigableSetNullSafe(Collection<? extends E> c)
     *  - ConcurrentNavigableSetNullSafe(Collection<? extends E> c, Comparator<? super E> comparator)
     * ------------------------------------------------------- */

    @Test
    public void testConstructorEmpty() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testConstructorWithComparator() {
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(reverse);
        assertEquals(reverse, set.comparator());
        set.add("a");
        set.add("b");
        // natural order would give a,b ; reverse should give b,a in iterator
        Iterator<String> it = set.iterator();
        assertEquals("b", it.next());
        assertEquals("a", it.next());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionThrows() {
        new ConcurrentNavigableSetNullSafe<String>((Collection<String>) null);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionAndComparatorThrows() {
        new ConcurrentNavigableSetNullSafe<String>((Collection<String>) null, null);
    }

    @Test
    public void testConstructorFromCollection() {
        List<String> list = Arrays.asList("x", "y", null);
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(list);
        assertTrue(set.contains("x"));
        assertTrue(set.contains("y"));
        assertTrue(set.contains(null));
        assertEquals(3, set.size());
    }

    @Test
    public void testAddAndContains() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add("alpha"));
        assertTrue(set.contains("alpha"));
        assertFalse(set.add("alpha")); // duplicate
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertFalse(set.add(null)); // duplicate null
        assertEquals(2, set.size());
    }

    @Test
    public void testRemove() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("one");
        set.add(null);
        assertTrue(set.remove("one"));
        assertFalse(set.contains("one"));
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testIteratorOrder_NaturalOrderingWithNull() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("b");
        set.add("a");
        set.add(null);
        set.add("c");
        List<String> iterated = new ArrayList<>();
        for (String s : set) {
            iterated.add(s);
        }
        // Expected order: a, b, c, null (null considered greatest)
        assertEquals(Arrays.asList("a", "b", "c", null), iterated);
    }

    @Test
    public void testLowerFloorCeilingHigher() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("a");
        set.add("b");
        set.add("c");
        set.add(null);

        assertEquals("a", set.lower("b"));
        assertEquals("b", set.floor("b"));
        assertEquals("b", set.ceiling("b"));
        assertEquals("c", set.higher("b"));

        // Null is the greatest element
        assertEquals("c", set.lower(null));
        assertEquals(null, set.floor(null));
        assertEquals(null, set.ceiling(null));
        assertEquals(null, set.higher(null));
    }

    @Test
    public void testPollFirstAndPollLast() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("x");
        set.add("y");
        set.add(null);

        assertEquals("x", set.pollFirst());
        assertEquals(null, set.pollLast()); // null is last
        assertEquals(1, set.size());
        assertTrue(set.contains("y"));
    }

    @Test
    public void testDescendingSetAndIterator() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("1");
        set.add("2");
        set.add("3");
        set.add(null);

        NavigableSet<String> descending = set.descendingSet();
        List<String> descList = new ArrayList<>();
        for (String s : descending) {
            descList.add(s);
        }
        // Expected reverse order: null, 3, 2, 1
        assertEquals(Arrays.asList(null, "3", "2", "1"), descList);

        Iterator<String> descIt = set.descendingIterator();
        List<String> descItList = new ArrayList<>();
        while (descIt.hasNext()) {
            descItList.add(descIt.next());
        }
        assertEquals(descList, descItList);
    }

    @Test
    public void testSubSetInclusiveExclusive() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("a");
        set.add("b");
        set.add("c");
        set.add(null);

        NavigableSet<String> sub = set.subSet("b", true, "c", false);
        assertTrue(sub.contains("b"));
        assertFalse(sub.contains("c"));
        assertEquals(1, sub.size());

        // Subset that includes null
        NavigableSet<String> subWithNull = set.subSet("c", true, null, true);
        assertTrue(subWithNull.contains("c"));
        assertTrue(subWithNull.contains(null));
        assertEquals(2, subWithNull.size());
    }

    @Test
    public void testHeadSetAndTailSet() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("a");
        set.add("b");
        set.add("c");
        set.add(null);

        // headSet up to "b" (exclusive by default)
        SortedSet<String> head = set.headSet("b");
        assertTrue(head.contains("a"));
        assertFalse(head.contains("b"));
        assertEquals(1, head.size());

        // tailSet from "b" (inclusive by default)
        SortedSet<String> tail = set.tailSet("b");
        assertTrue(tail.contains("b"));
        assertTrue(tail.contains("c"));
        assertTrue(tail.contains(null));
        assertEquals(3, tail.size());
    }

    @Test
    public void testFirstAndLast() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("alpha");
        set.add("beta");
        set.add(null);
        assertEquals("alpha", set.first());
        assertEquals(null, set.last()); // null is greatest
    }

    @Test
    public void testClear() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(2);
        set.add(null);
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testCustomComparatorWithNulls() {
        // Comparator that orders strings by length, null considered longest
        Comparator<String> lengthComp = (s1, s2) -> {
            if (s1 == null && s2 == null) return 0;
            if (s1 == null) return 1;
            if (s2 == null) return -1;
            return Integer.compare(s1.length(), s2.length());
        };

        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(lengthComp);
        set.add("aa");
        set.add("bbbb");
        set.add("c");
        set.add(null);

        // Expected order by length: "c", "aa", "bbbb", null
        List<String> ordered = new ArrayList<>();
        for (String s : set) ordered.add(s);
        assertEquals(Arrays.asList("c", "aa", "bbbb", null), ordered);

        // Verify lower/ceiling behavior with null
        assertEquals("bbbb", set.lower(null));
        assertEquals(null, set.floor(null));
        assertEquals(null, set.ceiling(null));
        assertEquals(null, set.higher(null));
    }

    @Test
    public void testContainsWithDifferentObjectTypes() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("test");
        assertTrue(set.contains("test"));
        assertFalse(set.contains(123)); // different type, should be false
    }

    @Test
    public void testRemoveNonExistingElement() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("present");
        assertFalse(set.remove("absent"));
        assertFalse(set.remove(null)); // null not present
    }

    @Test
    public void testAddAllViaConstructorWithDuplicatesAndNulls() {
        List<String> list = Arrays.asList("dup", "dup", null, null, "unique");
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(list);
        // Set should contain each distinct element only once
        assertEquals(3, set.size());
        assertTrue(set.contains("dup"));
        assertTrue(set.contains(null));
        assertTrue(set.contains("unique"));
    }

    @Test
    public void testSubSetWithSameFromAndToInclusive() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("x");
        set.add("y");
        set.add(null);

        NavigableSet<String> sub = set.subSet("y", true, "y", true);
        assertEquals(1, sub.size());
        assertTrue(sub.contains("y"));
    }

    @Test
    public void testHeadSetInclusiveFalse() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(2);
        set.add(3);
        set.add(null);

        SortedSet<Integer> head = set.headSet(2, false); // exclusive
        assertTrue(head.contains(1));
        assertFalse(head.contains(2));
        assertEquals(1, head.size());
    }

    @Test
    public void testTailSetInclusiveFalse() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(2);
        set.add(3);
        set.add(null);

        SortedSet<Integer> tail = set.tailSet(2, false); // exclusive
        assertTrue(tail.contains(3));
        assertTrue(tail.contains(null));
        assertFalse(tail.contains(2));
        assertEquals(2, tail.size());
    }
}
