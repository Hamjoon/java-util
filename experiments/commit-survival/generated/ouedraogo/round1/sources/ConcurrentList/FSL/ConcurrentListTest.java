package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentListTest {

    /* ---------- Constructor tests ---------- */

    @Test
    public void testDefaultConstructorCreatesEmptyList() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        assertTrue(cl.isEmpty());
        assertEquals(0, cl.size());
    }

    @Test
    public void testWrappingConstructorUsesProvidedList() {
        List<Integer> backing = new ArrayList<>(Arrays.asList(1, 2, 3));
        ConcurrentList<Integer> cl = new ConcurrentList<>(backing);
        assertEquals(3, cl.size());
        assertEquals(Integer.valueOf(2), cl.get(1));
        // mutate backing list directly and verify view reflects change
        backing.add(4);
        assertEquals(4, cl.size());
        assertEquals(Integer.valueOf(4), cl.get(3));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testWrappingConstructorRejectsNull() {
        new ConcurrentList<>(null);
    }

    /* ---------- Immutable API tests ---------- */

    @Test
    public void testEqualsAndHashCode() {
        ConcurrentList<String> cl1 = new ConcurrentList<>(new ArrayList<>(Arrays.asList("a", "b")));
        ConcurrentList<String> cl2 = new ConcurrentList<>(new ArrayList<>(Arrays.asList("a", "b")));
        assertTrue(cl1.equals(cl2));
        assertEquals(cl1.hashCode(), cl2.hashCode());

        // compare with a plain List
        List<String> plain = Arrays.asList("a", "b");
        assertTrue(cl1.equals(plain));
        assertEquals(cl1.hashCode(), plain.hashCode());
    }

    @Test
    public void testToString() {
        ConcurrentList<String> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList("x", "y")));
        assertEquals("[x, y]", cl.toString());
    }

    @Test
    public void testSizeAndIsEmpty() {
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        assertTrue(cl.isEmpty());
        assertEquals(0, cl.size());
        cl.add(10);
        assertFalse(cl.isEmpty());
        assertEquals(1, cl.size());
    }

    @Test
    public void testContainsAndContainsAll() {
        ConcurrentList<String> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList("one", "two", "three")));
        assertTrue(cl.contains("two"));
        assertFalse(cl.contains("four"));

        Collection<String> subset = Arrays.asList("one", "three");
        assertTrue(cl.containsAll(subset));

        Collection<String> superset = Arrays.asList("one", "two", "three", "four");
        assertFalse(cl.containsAll(superset));
    }

    @Test
    public void testGetIndexOfLastIndexOf() {
        ConcurrentList<String> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList("a", "b", "a", "c")));
        assertEquals(0, cl.indexOf("a"));
        assertEquals(2, cl.lastIndexOf("a"));
        assertEquals(-1, cl.indexOf("z"));
    }

    @Test
    public void testIteratorIsSnapshotAndReadOnly() {
        List<String> backing = new ArrayList<>(Arrays.asList("x", "y"));
        ConcurrentList<String> cl = new ConcurrentList<>(backing);
        Iterator<String> it = cl.iterator();

        // modify backing list after iterator creation
        backing.add("z");

        // iterator should not see the new element
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertEquals(Arrays.asList("x", "y"), iterated);

        // iterator's remove should affect the snapshot only, not the underlying list
        it = cl.iterator();
        it.next(); // "x"
        it.remove(); // removes from snapshot copy
        // underlying list unchanged
        assertEquals(3, backing.size());
        assertEquals("x", backing.get(0));
    }

    @Test
    public void testToArrayAndToArrayGeneric() {
        ConcurrentList<Integer> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList(5, 6, 7)));
        Object[] objArray = cl.toArray();
        assertArrayEquals(new Object[]{5, 6, 7}, objArray);

        Integer[] intArray = cl.toArray(new Integer[0]);
        assertArrayEquals(new Integer[]{5, 6, 7}, intArray);
    }

    @Test
    public void testListIteratorSnapshot() {
        List<String> backing = new ArrayList<>(Arrays.asList("a", "b", "c"));
        ConcurrentList<String> cl = new ConcurrentList<>(backing);
        ListIterator<String> it = cl.listIterator();

        // modify backing after iterator creation
        backing.set(1, "changed");

        // iterator should see original values
        List<String> snapshot = new ArrayList<>();
        while (it.hasNext()) {
            snapshot.add(it.next());
        }
        assertEquals(Arrays.asList("a", "b", "c"), snapshot);

        // modifying via iterator should not affect backing list
        it = cl.listIterator();
        it.next(); // "a"
        it.set("alpha");
        assertEquals("b", backing.get(1)); // still "changed"
    }

    /* ---------- Mutable API tests ---------- */

    @Test
    public void testAddAndAddAll() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        assertTrue(cl.add("first"));
        assertEquals(1, cl.size());
        assertEquals("first", cl.get(0));

        Collection<String> more = Arrays.asList("second", "third");
        assertTrue(cl.addAll(more));
        assertEquals(3, cl.size());
        assertEquals("second", cl.get(1));
        assertEquals("third", cl.get(2));
    }

    @Test
    public void testAddAllAtIndex() {
        ConcurrentList<Integer> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList(1, 4)));
        Collection<Integer> toAdd = Arrays.asList(2, 3);
        assertTrue(cl.addAll(1, toAdd));
        assertEquals(Arrays.asList(1, 2, 3, 4), cl);
    }

    @Test
    public void testAddAtIndex() {
        ConcurrentList<String> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList("a", "c")));
        cl.add(1, "b");
        assertEquals(Arrays.asList("a", "b", "c"), cl);
    }

    @Test
    public void testSet() {
        ConcurrentList<String> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList("old", "keep")));
        String previous = cl.set(0, "new");
        assertEquals("old", previous);
        assertEquals("new", cl.get(0));
        assertEquals("keep", cl.get(1));
    }

    @Test
    public void testRemoveByIndexAndObject() {
        ConcurrentList<String> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList("x", "y", "z")));
        String removed = cl.remove(1);
        assertEquals("y", removed);
        assertEquals(2, cl.size());
        assertEquals(Arrays.asList("x", "z"), cl);

        assertTrue(cl.remove("z"));
        assertFalse(cl.remove("nonexistent"));
        assertEquals(Collections.singletonList("x"), cl);
    }

    @Test
    public void testRemoveAllAndRetainAll() {
        ConcurrentList<Integer> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5)));
        assertTrue(cl.removeAll(Arrays.asList(2, 4, 6)));
        assertEquals(Arrays.asList(1, 3, 5), cl);

        assertTrue(cl.retainAll(Arrays.asList(1, 5, 9)));
        assertEquals(Arrays.asList(1, 5), cl);
    }

    @Test
    public void testClear() {
        ConcurrentList<String> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList("a", "b")));
        cl.clear();
        assertTrue(cl.isEmpty());
        assertEquals(0, cl.size());
    }

    /* ---------- Unsupported operations ---------- */

    @Test
    public void testListIteratorWithIndexUnsupported() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        try {
            cl.listIterator(0);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            assertEquals("listIterator(index) not implemented for ConcurrentList", e.getMessage());
        }
    }

    @Test
    public void testSubListUnsupported() {
        ConcurrentList<Integer> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList(1, 2, 3)));
        try {
            cl.subList(0, 2);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            assertEquals("subList not implemented for ConcurrentList", e.getMessage());
        }
    }

    /* ---------- Additional edge cases ---------- */

    @Test
    public void testAddNullElement() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        assertTrue(cl.add(null));
        assertEquals(1, cl.size());
        assertNull(cl.get(0));
        assertTrue(cl.contains(null));
    }

    @Test
    public void testContainsAllWithDuplicatesInArgument() {
        ConcurrentList<String> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList("a", "b")));
        Collection<String> dup = Arrays.asList("a", "a", "b");
        assertTrue(cl.containsAll(dup));
    }

    @Test
    public void testIteratorRemoveDoesNotAffectOriginal() {
        ConcurrentList<String> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList("one", "two", "three")));
        Iterator<String> it = cl.iterator();
        while (it.hasNext()) {
            String v = it.next();
            if ("two".equals(v)) {
                it.remove(); // removes from snapshot copy
            }
        }
        // original list unchanged
        assertEquals(3, cl.size());
        assertEquals("two", cl.get(1));
    }
}
