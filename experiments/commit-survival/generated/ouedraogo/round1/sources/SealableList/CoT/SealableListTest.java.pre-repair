package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 test suite for {@link SealableList}.
 *
 * The tests are organised as follows:
 * <ul>
 *   <li>Listing of all public methods (including constructors).</li>
 *   <li>Basic functional tests for each method.</li>
 *   <li>Edge‑case / exception tests (sealed state, iterator mutations, sub‑list behaviour, etc.).</li>
 * </ul>
 *
 * The {@code sealedFlag} together with a {@code Supplier<Boolean>} is used to toggle the
 * sealed state during the tests.
 */
public class SealableListTest
{
    /* --------------------------------------------------------------------- *
     *  Helper to create a SealableList whose sealed state can be changed
     * --------------------------------------------------------------------- */
    private static class ToggleableSeal {
        final AtomicBoolean sealed = new AtomicBoolean(false);
        Supplier<Boolean> supplier() { return sealed::get; }
    }

    private SealableList<String> newUnsealedList(ToggleableSeal toggle) {
        return new SealableList<>(new ArrayList<>(), toggle.supplier());
    }

    /* --------------------------------------------------------------------- *
     *  1. Public API – signatures (for reference)
     * --------------------------------------------------------------------- *
     *
     * Constructors
     *   SealableList(Supplier<Boolean> sealedSupplier)
     *   SealableList(Collection<T> col, Supplier<Boolean> sealedSupplier)
     *   SealableList(List<T> list, Supplier<Boolean> sealedSupplier)
     *
     * Immutable / query methods
     *   boolean equals(Object other)
     *   int hashCode()
     *   String toString()
     *   int size()
     *   boolean isEmpty()
     *   boolean contains(Object o)
     *   boolean containsAll(Collection<?> col)
     *   int indexOf(Object o)
     *   int lastIndexOf(Object o)
     *   T get(int index)
     *   Object[] toArray()
     *   <T1> T1[] toArray(T1[] a)
     *   Iterator<T> iterator()
     *   ListIterator<T> listIterator()
     *   ListIterator<T> listIterator(int index)
     *   List<T> subList(int fromIndex, int toIndex)
     *
     * Mutable methods (throw UnsupportedOperationException when sealed)
     *   boolean add(T t)
     *   boolean remove(Object o)
     *   boolean addAll(Collection<? extends T> col)
     *   boolean addAll(int index, Collection<? extends T> col)
     *   boolean removeAll(Collection<?> col)
     *   boolean retainAll(Collection<?> col)
     *   void clear()
     *   T set(int index, T element)
     *   void add(int index, T element)
     *   T remove(int index)
     *
     * --------------------------------------------------------------------- */

    /* --------------------------------------------------------------------- *
     *  2. Basic functional tests (unsealed state)
     * --------------------------------------------------------------------- */

    @Test
    public void testAddAndSizeWhenUnsealed() {
        ToggleableSeal toggle = new ToggleableSeal();
        SealableList<String> list = newUnsealedList(toggle);
        assertTrue(list.isEmpty());

        assertTrue(list.add("A"));
        assertEquals(1, list.size());
        assertEquals("A", list.get(0));

        assertTrue(list.add("B"));
        assertEquals(2, list.size());
        assertEquals("B", list.get(1));
    }

    @Test
    public void testRemoveObjectWhenUnsealed() {
        ToggleableSeal toggle = new ToggleableSeal();
        SealableList<String> list = newUnsealedList(toggle);
        list.addAll(Arrays.asList("X", "Y", "Z"));
        assertTrue(list.remove("Y"));
        assertEquals(2, list.size());
        assertFalse(list.contains("Y"));
    }

    @Test
    public void testAddAllAtEndAndAtIndexWhenUnsealed() {
        ToggleableSeal toggle = new ToggleableSeal();
        SealableList<String> list = newUnsealedList(toggle);
        list.addAll(Arrays.asList("1", "2"));
        assertEquals(2, list.size());

        // addAll at end
        assertTrue(list.addAll(Arrays.asList("3", "4")));
        assertEquals(4, list.size());
        assertEquals(Arrays.asList("1","2","3","4"), toArrayList(list));

        // addAll at index
        assertTrue(list.addAll(2, Arrays.asList("A","B")));
        assertEquals(6, list.size());
        assertEquals(Arrays.asList("1","2","A","B","3","4"), toArrayList(list));
    }

    @Test
    public void testRemoveAllAndRetainAllWhenUnsealed() {
        ToggleableSeal toggle = new ToggleableSeal();
        SealableList<Integer> list = new SealableList<>(new ArrayList<>(), toggle.supplier());

        list.addAll(Arrays.asList(1,2,3,4,5));
        assertTrue(list.removeAll(Arrays.asList(2,4)));
        assertEquals(Arrays.asList(1,3,5), toArrayList(list));

        assertTrue(list.retainAll(Arrays.asList(1,5)));
        assertEquals(Arrays.asList(1,5), toArrayList(list));
    }

    @Test
    public void testClearAndSetWhenUnsealed() {
        ToggleableSeal toggle = new ToggleableSeal();
        SealableList<String> list = newUnsealedList(toggle);
        list.addAll(Arrays.asList("a","b","c"));
        list.set(1, "B");
        assertEquals("B", list.get(1));

        list.clear();
        assertTrue(list.isEmpty());
    }

    @Test
    public void testIteratorAndListIteratorRemoveWhenUnsealed() {
        ToggleableSeal toggle = new ToggleableSeal();
        SealableList<String> list = newUnsealedList(toggle);
        list.addAll(Arrays.asList("first","second","third"));

        Iterator<String> it = list.iterator();
        assertTrue(it.hasNext());
        assertEquals("first", it.next());
        it.remove();                     // remove "first"
        assertEquals(2, list.size());
        assertEquals(Arrays.asList("second","third"), toArrayList(list));

        ListIterator<String> lit = list.listIterator();
        assertTrue(lit.hasNext());
        assertEquals("second", lit.next());
        lit.set("SECOND");
        lit.add("NEW");
        assertEquals(Arrays.asList("SECOND","NEW","third"), toArrayList(list));

        // remove via list iterator
        lit.previous(); // points to "NEW"
        lit.remove();   // remove "NEW"
        assertEquals(Arrays.asList("SECOND","third"), toArrayList(list));
    }

    @Test
    public void testSubListBehaviourWhenUnsealed() {
        ToggleableSeal toggle = new ToggleableSeal();
        SealableList<Integer> parent = new SealableList<>(new ArrayList<>(), toggle.supplier());
        parent.addAll(Arrays.asList(10,20,30,40));

        List<Integer> sub = parent.subList(1,3); // should contain 20,30
        assertEquals(Arrays.asList(20,30), sub);

        // Mutate sub‑list
        sub.add(25);
        assertEquals(Arrays.asList(10,20,30,25,40), toArrayList(parent));

        sub.remove(Integer.valueOf(20));
        assertEquals(Arrays.asList(10,30,25,40), toArrayList(parent));
    }

    @Test
    public void testEqualsHashCodeAndToString() {
        ToggleableSeal toggle = new ToggleableSeal();
        SealableList<String> list1 = newUnsealedList(toggle);
        SealableList<String> list2 = newUnsealedList(toggle);

        list1.addAll(Arrays.asList("x","y"));
        list2.addAll(Arrays.asList("x","y"));

        assertTrue(list1.equals(list2));
        assertEquals(list1.hashCode(), list2.hashCode());
        assertEquals("[x, y]", list1.toString());
    }

    @Test
    public void testContainsAndContainsAll() {
        ToggleableSeal toggle = new ToggleableSeal();
        SealableList<String> list = newUnsealedList(toggle);
        list.addAll(Arrays.asList("alpha","beta","gamma"));

        assertTrue(list.contains("beta"));
        assertFalse(list.contains("delta"));

        assertTrue(list.containsAll(Arrays.asList("alpha","gamma")));
        assertFalse(list.containsAll(Arrays.asList("alpha","delta")));
    }

    @Test
    public void testIndexOfAndLastIndexOf() {
        ToggleableSeal toggle = new ToggleableSeal();
        SealableList<String> list = newUnsealedList(toggle);
        list.addAll(Arrays.asList("a","b","c","b","d"));

        assertEquals(1, list.indexOf("b"));
        assertEquals(3, list.lastIndexOf("b"));
        assertEquals(-1, list.indexOf("z"));
    }

    @Test
    public void testToArrayVariants() {
        ToggleableSeal toggle = new ToggleableSeal();
        SealableList<Integer> list = new SealableList<>(new ArrayList<>(), toggle.supplier());
        list.addAll(Arrays.asList(7,8,9));

        Object[] objArr = list.toArray();
        assertArrayEquals(new Object[]{7,8,9}, objArr);

        Integer[] intArr = list.toArray(new Integer[0]);
        assertArrayEquals(new Integer[]{7,8,9}, intArr);
    }

    /* --------------------------------------------------------------------- *
     *  3. Edge‑case / exception tests (sealed state)
     * --------------------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testAddWhenSealedThrows() {
        ToggleableSeal toggle = new ToggleableSeal();
        toggle.sealed.set(true);
        SealableList<String> list = newUnsealedList(toggle);
        list.add("shouldFail");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveWhenSealedThrows() {
        ToggleableSeal toggle = new ToggleableSeal();
        SealableList<String> list = newUnsealedList(toggle);
        list.add("x");
        toggle.sealed.set(true);
        list.remove("x");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllWhenSealedThrows() {
        ToggleableSeal toggle = new ToggleableSeal();
        SealableList<String> list = newUnsealedList(toggle);
        toggle.sealed.set(true);
        list.addAll(Arrays.asList("a","b"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearWhenSealedThrows() {
        ToggleableSeal toggle = new ToggleableSeal();
        SealableList<Integer> list = new SealableList<>(new ArrayList<>(), toggle.supplier());
        list.addAll(Arrays.asList(1,2,3));
        toggle.sealed.set(true);
        list.clear();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testSetWhenSealedThrows() {
        ToggleableSeal toggle = new ToggleableSeal();
        SealableList<String> list = newUnsealedList(toggle);
        list.add("old");
        toggle.sealed.set(true);
        list.set(0, "new");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testIteratorRemoveWhenSealedThrows() {
        ToggleableSeal toggle = new ToggleableSeal();
        SealableList<String> list = newUnsealedList(toggle);
        list.addAll(Arrays.asList("a","b"));
        Iterator<String> it = list.iterator();
        it.next(); // points to "a"
        toggle.sealed.set(true);
        it.remove(); // should throw
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorSetWhenSealedThrows() {
        ToggleableSeal toggle = new ToggleableSeal();
        SealableList<String> list = newUnsealedList(toggle);
        list.addAll(Arrays.asList("p","q"));
        ListIterator<String> lit = list.listIterator();
        lit.next(); // "p"
        toggle.sealed.set(true);
        lit.set("changed");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorAddWhenSealedThrows() {
        ToggleableSeal toggle = new ToggleableSeal();
        SealableList<String> list = newUnsealedList(toggle);
        list.add("x");
        ListIterator<String> lit = list.listIterator();
        lit.next(); // "x"
        toggle.sealed.set(true);
        lit.add("y");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testSubListAddWhenParentSealedThrows() {
        ToggleableSeal toggle = new ToggleableSeal();
        SealableList<Integer> parent = new SealableList<>(new ArrayList<>(), toggle.supplier());
        parent.addAll(Arrays.asList(1,2,3,4));
        List<Integer> sub = parent.subList(1,3); // contains 2,3
        toggle.sealed.set(true);
        sub.add(99); // should propagate sealed check and throw
    }

    @Test
    public void testSubListReflectsParentSealedStateOnReadOnlyOps() {
        // When sealed, read‑only operations must still work.
        ToggleableSeal toggle = new ToggleableSeal();
        SealableList<String> parent = newUnsealedList(toggle);
        parent.addAll(Arrays.asList("a","b","c","d"));
        List<String> sub = parent.subList(1,3); // ["b","c"]

        toggle.sealed.set(true);
        assertEquals(2, sub.size());
        assertTrue(sub.contains("b"));
        assertEquals(0, sub.indexOf("b"));
    }

    @Test
    public void testContainsAllWithNullCollection() {
        ToggleableSeal toggle = new ToggleableSeal();
        SealableList<String> list = newUnsealedList(toggle);
        list.addAll(Arrays.asList("x","y"));
        // According to List contract, passing null should throw NPE.
        try {
            list.containsAll(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}
    }

    @Test
    public void testAddAtInvalidIndexThrowsIndexOutOfBounds() {
        ToggleableSeal toggle = new ToggleableSeal();
        SealableList<String> list = newUnsealedList(toggle);
        list.add("a");
        try {
            list.add(5, "b");
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException ignored) {}
    }

    @Test
    public void testGetInvalidIndexThrowsIndexOutOfBounds() {
        ToggleableSeal toggle = new ToggleableSeal();
        SealableList<String> list = newUnsealedList(toggle);
        list.add("only");
        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException ignored) {}
    }

    /* --------------------------------------------------------------------- *
     *  Helper conversion method used in several assertions
     * --------------------------------------------------------------------- */
    private static <E> List<E> toArrayList(List<E> list) {
        return new ArrayList<>(list);
    }
}
