package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;
import static org.junit.Assert.*;

public class SealableListTest {

    /** Helper that creates a mutable/immutable supplier that can be toggled at runtime. */
    private static Supplier<Boolean> supplierFrom(AtomicBoolean flag) {
        return flag::get;
    }

    /* ---------- Constructors ---------- */

    @Test
    public void testConstructorEmptySupplier() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<String> sl = new SealableList<>(supplierFrom(sealed));
        assertTrue(sl.isEmpty());
        sl.add("a");
        assertEquals(1, sl.size());
        assertEquals("a", sl.get(0));
    }

    @Test
    public void testConstructorWithCollection() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        List<String> src = Arrays.asList("x", "y", "z");
        SealableList<String> sl = new SealableList<>(src, supplierFrom(sealed));
        assertEquals(3, sl.size());
        assertEquals("y", sl.get(1));
    }

    @Test
    public void testConstructorWrappingList() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        List<Integer> backing = new ArrayList<>(Arrays.asList(1, 2, 3));
        SealableList<Integer> sl = new SealableList<>(backing, supplierFrom(sealed));
        assertEquals(3, sl.size());
        sl.add(4);
        assertEquals(Integer.valueOf(4), backing.get(3));
    }

    /* ---------- Immutable API ---------- */

    @Test
    public void testEqualsAndHashCode() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        List<String> a = new ArrayList<>(Arrays.asList("a", "b"));
        List<String> b = new ArrayList<>(Arrays.asList("a", "b"));
        SealableList<String> sl = new SealableList<>(a, supplierFrom(sealed));
        assertEquals(a, sl);
        assertEquals(sl, a);
        assertEquals(a.hashCode(), sl.hashCode());
        assertNotEquals(b, sl); // b is a different instance with same content – still equal, test false case
    }

    @Test
    public void testToString() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<Integer> sl = new SealableList<>(Arrays.asList(5, 6, 7), supplierFrom(sealed));
        assertEquals("[5, 6, 7]", sl.toString());
    }

    @Test
    public void testSizeIsEmptyAndContains() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<String> sl = new SealableList<>(Arrays.asList("one", "two"), supplierFrom(sealed));
        assertEquals(2, sl.size());
        assertFalse(sl.isEmpty());
        assertTrue(sl.contains("one"));
        assertFalse(sl.contains("three"));
    }

    @Test
    public void testContainsAll() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<Integer> sl = new SealableList<>(Arrays.asList(1, 2, 3, 4), supplierFrom(sealed));
        assertTrue(sl.containsAll(Arrays.asList(2, 3)));
        assertFalse(sl.containsAll(Arrays.asList(2, 5)));
    }

    @Test
    public void testIndexOfAndLastIndexOf() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<String> sl = new SealableList<>(Arrays.asList("a", "b", "a", "c"), supplierFrom(sealed));
        assertEquals(0, sl.indexOf("a"));
        assertEquals(2, sl.lastIndexOf("a"));
        assertEquals(-1, sl.indexOf("z"));
    }

    @Test
    public void testGetAndToArray() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<String> sl = new SealableList<>(Arrays.asList("x", "y", "z"), supplierFrom(sealed));
        assertEquals("y", sl.get(1));

        Object[] arr = sl.toArray();
        assertArrayEquals(new Object[]{"x", "y", "z"}, arr);

        String[] strArr = sl.toArray(new String[0]);
        assertArrayEquals(new String[]{"x", "y", "z"}, strArr);
    }

    @Test
    public void testIteratorAndRemoveWhenMutable() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<Integer> sl = new SealableList<>(Arrays.asList(10, 20, 30), supplierFrom(sealed));
        Iterator<Integer> it = sl.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(10), it.next());
        it.remove(); // should remove 10
        assertEquals(Arrays.asList(20, 30), new ArrayList<>(sl));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testIteratorRemoveWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableList<Integer> sl = new SealableList<>(Arrays.asList(1, 2, 3), supplierFrom(sealed));
        Iterator<Integer> it = sl.iterator();
        it.next(); // advance
        it.remove(); // must throw
    }

    @Test
    public void testListIteratorForwardAndBackward() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<String> sl = new SealableList<>(Arrays.asList("a", "b", "c"), supplierFrom(sealed));
        ListIterator<String> li = sl.listIterator();
        assertTrue(li.hasNext());
        assertEquals("a", li.next());
        assertEquals("b", li.next());
        assertTrue(li.hasPrevious());
        assertEquals("b", li.previous());
    }

    @Test
    public void testListIteratorSetAddRemoveWhenMutable() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<String> sl = new SealableList<>(Arrays.asList("x", "y"), supplierFrom(sealed));
        ListIterator<String> li = sl.listIterator();
        li.next(); // points at "x"
        li.set("z"); // replace "x" with "z"
        li.add("w"); // insert after "z"
        li.previous(); // move back to "w"
        li.remove(); // remove "w"
        assertEquals(Arrays.asList("z", "y"), new ArrayList<>(sl));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorSetWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableList<String> sl = new SealableList<>(Arrays.asList("a", "b"), supplierFrom(sealed));
        ListIterator<String> li = sl.listIterator();
        li.next();
        li.set("c"); // should throw
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorAddWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableList<String> sl = new SealableList<>(Arrays.asList("a"), supplierFrom(sealed));
        ListIterator<String> li = sl.listIterator();
        li.add("b"); // should throw
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorRemoveWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableList<String> sl = new SealableList<>(Arrays.asList("a", "b"), supplierFrom(sealed));
        ListIterator<String> li = sl.listIterator();
        li.next();
        li.remove(); // should throw
    }

    @Test
    public void testSubListBehavior() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<Integer> sl = new SealableList<>(Arrays.asList(0,1,2,3,4), supplierFrom(sealed));
        List<Integer> sub = sl.subList(1,4); // should be [1,2,3]
        assertEquals(Arrays.asList(1,2,3), sub);
        sub.remove(Integer.valueOf(2)); // remove element 2 from sub‑list
        assertEquals(Arrays.asList(0,1,3,4), new ArrayList<>(sl));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testSubListMutationsWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableList<Integer> sl = new SealableList<>(Arrays.asList(10,20,30,40), supplierFrom(sealed));
        List<Integer> sub = sl.subList(1,3); // [20,30]
        sub.add(99); // must throw because underlying list is sealed
    }

    /* ---------- Mutable API ---------- */

    @Test
    public void testAddAndAddAtIndex() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<String> sl = new SealableList<>(supplierFrom(sealed));
        sl.add("first");
        sl.add(0, "zero");
        assertEquals(Arrays.asList("zero", "first"), new ArrayList<>(sl));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableList<String> sl = new SealableList<>(supplierFrom(sealed));
        sl.add("nope");
    }

    @Test
    public void testRemoveObjectAndRemoveAtIndex() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<Integer> sl = new SealableList<>(Arrays.asList(5,6,7), supplierFrom(sealed));
        assertTrue(sl.remove(Integer.valueOf(6)));
        assertEquals(Integer.valueOf(7), sl.remove(1)); // remove element at index 1 (which is 7)
        assertEquals(Collections.singletonList(5), new ArrayList<>(sl));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableList<Integer> sl = new SealableList<>(Arrays.asList(1,2,3), supplierFrom(sealed));
        sl.remove(Integer.valueOf(2));
    }

    @Test
    public void testAddAllAndAddAllAtIndex() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<String> sl = new SealableList<>(Arrays.asList("a"), supplierFrom(sealed));
        sl.addAll(Arrays.asList("b", "c"));
        sl.addAll(1, Arrays.asList("x", "y"));
        assertEquals(Arrays.asList("a","x","y","b","c"), new ArrayList<>(sl));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableList<String> sl = new SealableList<>(supplierFrom(sealed));
        sl.addAll(Arrays.asList("a"));
    }

    @Test
    public void testRemoveAllAndRetainAll() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<Integer> sl = new SealableList<>(Arrays.asList(1,2,3,4,5), supplierFrom(sealed));
        sl.removeAll(Arrays.asList(2,4));
        assertEquals(Arrays.asList(1,3,5), new ArrayList<>(sl));
        sl.retainAll(Arrays.asList(1,5));
        assertEquals(Arrays.asList(1,5), new ArrayList<>(sl));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableList<Integer> sl = new SealableList<>(Arrays.asList(1,2,3), supplierFrom(sealed));
        sl.removeAll(Arrays.asList(2));
    }

    @Test
    public void testClear() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<String> sl = new SealableList<>(Arrays.asList("a","b"), supplierFrom(sealed));
        sl.clear();
        assertTrue(sl.isEmpty());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableList<String> sl = new SealableList<>(Arrays.asList("x"), supplierFrom(sealed));
        sl.clear();
    }

    @Test
    public void testSet() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<String> sl = new SealableList<>(Arrays.asList("old"), supplierFrom(sealed));
        sl.set(0, "new");
        assertEquals("new", sl.get(0));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testSetWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableList<String> sl = new SealableList<>(Arrays.asList("a"), supplierFrom(sealed));
        sl.set(0, "b");
    }

    /* ---------- Edge‑case tests ---------- */

    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddAtInvalidIndex() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<Integer> sl = new SealableList<>(supplierFrom(sealed));
        sl.add(5, 10); // list is empty, index 5 is illegal
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetInvalidIndex() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<String> sl = new SealableList<>(supplierFrom(sealed));
        sl.get(0);
    }

    @Test
    public void testAddNullElement() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<String> sl = new SealableList<>(supplierFrom(sealed));
        sl.add(null);
        assertNull(sl.get(0));
    }

    @Test
    public void testAddAllEmptyCollectionReturnsFalse() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<String> sl = new SealableList<>(Arrays.asList("a"), supplierFrom(sealed));
        boolean changed = sl.addAll(Collections.emptyList());
        assertFalse(changed);
        assertEquals(Collections.singletonList("a"), new ArrayList<>(sl));
    }

    @Test
    public void testRemoveNonExistingObjectReturnsFalse() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<Integer> sl = new SealableList<>(Arrays.asList(1,2,3), supplierFrom(sealed));
        boolean removed = sl.remove(Integer.valueOf(99));
        assertFalse(removed);
        assertEquals(3, sl.size());
    }

    @Test
    public void testIteratorIllegalStateRemove() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<Integer> sl = new SealableList<>(Arrays.asList(1,2), supplierFrom(sealed));
        Iterator<Integer> it = sl.iterator();
        try {
            it.remove();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) {
            // expected – underlying iterator throws this
        }
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSubListInvalidBounds() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<Integer> sl = new SealableList<>(Arrays.asList(0,1,2), supplierFrom(sealed));
        sl.subList(2, 1); // fromIndex > toIndex
    }

    @Test
    public void testEqualsWithNullAndDifferentType() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<String> sl = new SealableList<>(Arrays.asList("a"), supplierFrom(sealed));
        assertFalse(sl.equals(null));
        assertFalse(sl.equals("not a list"));
    }

    @Test
    public void testHashCodeConsistencyAfterMutation() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<Integer> sl = new SealableList<>(Arrays.asList(1,2,3), supplierFrom(sealed));
        int hc1 = sl.hashCode();
        sl.add(4);
        int hc2 = sl.hashCode();
        assertNotEquals(hc1, hc2);
    }

    @Test
    public void testDynamicSealToggle() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<String> sl = new SealableList<>(supplierFrom(sealed));
        sl.add("first");
        sealed.set(true); // now sealed
        try {
            sl.add("second");
            fail("Expected UnsupportedOperationException after sealing");
        } catch (UnsupportedOperationException ignored) {}
        sealed.set(false); // unseal again
        sl.add("second");
        assertEquals(Arrays.asList("first","second"), new ArrayList<>(sl));
    }
}
