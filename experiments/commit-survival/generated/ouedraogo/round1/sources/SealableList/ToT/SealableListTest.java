package com.cedarsoftware.util;

import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SealableList}.
 *
 * The tests are grouped by the public API surface:
 *
 * <ul>
 *   <li>Construction (empty, from Collection, wrapping an existing List)</li>
 *   <li>Immutable queries (size, get, contains, indexOf, toArray, equals, hashCode, toString)</li>
 *   <li>Mutable operations when the list is unsealed</li>
 *   <li>Mutable operations when the list is sealed (expect {@link UnsupportedOperationException})</li>
 *   <li>Iterator / ListIterator behaviour with respect to the seal state</li>
 *   <li>Sub‑list handling – the sub‑list must honor the same {@code Supplier<Boolean>}</li>
 * </ul>
 *
 * The {@code sealedSupplier} is backed by an {@link AtomicBoolean} so the
 * seal state can be toggled during a test without recreating the list.
 */
public class SealableListTest {

    /** Controls the sealed/unsealed state for the list under test. */
    private AtomicBoolean sealed;

    /** Supplier used by the {@link SealableList} to query the current seal state. */
    private Supplier<Boolean> sealedSupplier;

    @Before
    public void setUp() {
        sealed = new AtomicBoolean(false);               // default: unsealed (mutable)
        sealedSupplier = sealed::get;
    }

    /* -------------------------------------------------------------
     *  Construction tests
     * ------------------------------------------------------------- */

    @Test
    public void testEmptyConstructorCreatesMutableEmptyList() {
        SealableList<String> list = new SealableList<>(sealedSupplier);
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
        // mutable by default – add should succeed
        list.add("hello");
        assertEquals(1, list.size());
        assertEquals("hello", list.get(0));
    }

    @Test
    public void testConstructorWithCollectionCopiesElements() {
        Collection<Integer> source = Arrays.asList(1, 2, 3);
        SealableList<Integer> list = new SealableList<>(source, sealedSupplier);
        assertEquals(3, list.size());
        assertTrue(list.containsAll(source));
        // Ensure a copy was made – mutating source does not affect the list
        ((ArrayList<Integer>) source).add(4);
        assertEquals(3, list.size());
    }

    @Test
    public void testWrappingExistingListOperatesOnSameInstanceWhenUnsealed() {
        List<String> backing = new ArrayList<>(Arrays.asList("a", "b"));
        SealableList<String> list = new SealableList<>(backing, sealedSupplier);
        // Mutate via SealableList
        list.add("c");
        assertEquals(3, backing.size());
        assertEquals("c", backing.get(2));
        // Mutate via backing list – should be reflected in SealableList
        backing.remove("a");
        assertEquals(2, list.size());
        assertFalse(list.contains("a"));
    }

    /* -------------------------------------------------------------
     *  Immutable query methods – these should work regardless of seal state
     * ------------------------------------------------------------- */

    @Test
    public void testImmutableQueriesWorkWhenSealed() {
        SealableList<Integer> list = new SealableList<>(Arrays.asList(10, 20, 30), sealedSupplier);
        sealed.set(true); // seal the list

        assertEquals(3, list.size());
        assertFalse(list.isEmpty());
        assertTrue(list.contains(20));
        assertEquals(1, list.indexOf(20));
        assertEquals(2, list.lastIndexOf(30));
        assertArrayEquals(new Object[]{10, 20, 30}, list.toArray());

        // toArray(T[]) overload
        Integer[] arr = new Integer[3];
        assertArrayEquals(new Integer[]{10, 20, 30}, list.toArray(arr));

        // equals / hashCode / toString delegated to underlying list
        List<Integer> expected = Arrays.asList(10, 20, 30);
        assertEquals(expected, list);
        assertEquals(expected.hashCode(), list.hashCode());
        assertEquals(expected.toString(), list.toString());

        // containsAll – also uses a HashSet internally, verify with a superset
        assertTrue(list.containsAll(Arrays.asList(10, 30)));
    }

    /* -------------------------------------------------------------
     *  Mutable operations when the list is unsealed
     * ------------------------------------------------------------- */

    @Test
    public void testAddRemoveSetWhenUnsealed() {
        SealableList<String> list = new SealableList<>(sealedSupplier);
        assertTrue(list.add("x"));
        assertTrue(list.add("y"));
        assertEquals(2, list.size());

        // set
        String old = list.set(0, "z");
        assertEquals("x", old);
        assertEquals("z", list.get(0));

        // remove by object
        assertTrue(list.remove("y"));
        assertEquals(1, list.size());

        // add at index
        list.add(0, "first");
        assertEquals("first", list.get(0));
        assertEquals("z", list.get(1));

        // remove by index
        String removed = list.remove(1);
        assertEquals("z", removed);
        assertEquals(1, list.size());

        // clear
        list.clear();
        assertTrue(list.isEmpty());
    }

    @Test
    public void testBulkOperationsWhenUnsealed() {
        SealableList<Integer> list = new SealableList<>(sealedSupplier);
        list.addAll(Arrays.asList(1, 2, 3));
        assertEquals(3, list.size());

        // addAll at index
        list.addAll(1, Arrays.asList(4, 5));
        assertEquals(Arrays.asList(1, 4, 5, 2, 3), list);

        // removeAll
        assertTrue(list.removeAll(Arrays.asList(4, 5, 9)));
        assertEquals(Arrays.asList(1, 2, 3), list);

        // retainAll
        assertTrue(list.retainAll(Arrays.asList(2, 3, 4)));
        assertEquals(Arrays.asList(2, 3), list);
    }

    /* -------------------------------------------------------------
     *  Mutable operations when the list is sealed – must throw
     * ------------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testAddThrowsWhenSealed() {
        SealableList<String> list = new SealableList<>(sealedSupplier);
        sealed.set(true);
        list.add("illegal");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveThrowsWhenSealed() {
        SealableList<String> list = new SealableList<>(Collections.singletonList("a"), sealedSupplier);
        sealed.set(true);
        list.remove("a");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllThrowsWhenSealed() {
        SealableList<Integer> list = new SealableList<>(sealedSupplier);
        sealed.set(true);
        list.addAll(Arrays.asList(1, 2));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllAtIndexThrowsWhenSealed() {
        SealableList<Integer> list = new SealableList<>(Arrays.asList(10, 20), sealedSupplier);
        sealed.set(true);
        list.addAll(1, Arrays.asList(30));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllThrowsWhenSealed() {
        SealableList<Integer> list = new SealableList<>(Arrays.asList(1, 2, 3), sealedSupplier);
        sealed.set(true);
        list.removeAll(Arrays.asList(2));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllThrowsWhenSealed() {
        SealableList<Integer> list = new SealableList<>(Arrays.asList(1, 2, 3), sealedSupplier);
        sealed.set(true);
        list.retainAll(Arrays.asList(1));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearThrowsWhenSealed() {
        SealableList<String> list = new SealableList<>(Arrays.asList("a", "b"), sealedSupplier);
        sealed.set(true);
        list.clear();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testSetThrowsWhenSealed() {
        SealableList<String> list = new SealableList<>(Arrays.asList("old"), sealedSupplier);
        sealed.set(true);
        list.set(0, "new");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAtIndexThrowsWhenSealed() {
        SealableList<String> list = new SealableList<>(sealedSupplier);
        sealed.set(true);
        list.add(0, "illegal");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAtIndexThrowsWhenSealed() {
        SealableList<String> list = new SealableList<>(Arrays.asList("a"), sealedSupplier);
        sealed.set(true);
        list.remove(0);
    }

    /* -------------------------------------------------------------
     *  Iterator behaviour – remove should respect seal state
     * ------------------------------------------------------------- */

    @Test
    public void testIteratorRemoveWhenUnsealedWorks() {
        SealableList<String> list = new SealableList<>(Arrays.asList("a", "b", "c"), sealedSupplier);
        Iterator<String> it = list.iterator();
        while (it.hasNext()) {
            String val = it.next();
            if ("b".equals(val)) {
                it.remove(); // should succeed
            }
        }
        assertEquals(Arrays.asList("a", "c"), list);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testIteratorRemoveWhenSealedThrows() {
        SealableList<String> list = new SealableList<>(Arrays.asList("x", "y"), sealedSupplier);
        sealed.set(true);
        Iterator<String> it = list.iterator();
        it.next(); // advance to first element
        it.remove(); // must throw
    }

    /* -------------------------------------------------------------
     *  ListIterator behaviour – set, add, remove must respect seal state
     * ------------------------------------------------------------- */

    @Test
    public void testListIteratorMutationsWhenUnsealed() {
        SealableList<Integer> list = new SealableList<>(Arrays.asList(1, 2, 3), sealedSupplier);
        ListIterator<Integer> li = list.listIterator();

        // advance to element 2
        li.next(); // 1
        li.next(); // 2

        // set current element
        li.set(20);
        assertEquals(Integer.valueOf(20), list.get(1));

        // add after current position
        li.add(30);
        assertEquals(Arrays.asList(1, 20, 30, 3), list);

        // remove the element just returned by previous()
        li.previous(); // points to 30
        li.remove();   // remove 30
        assertEquals(Arrays.asList(1, 20, 3), list);
    }

    @Test
    public void testListIteratorMutationsWhenSealedThrow() {
        SealableList<String> list = new SealableList<>(Arrays.asList("a", "b", "c"), sealedSupplier);
        sealed.set(true);
        ListIterator<String> li = list.listIterator();

        li.next(); // "a"
        // set
        try {
            li.set("x");
            fail("Expected UnsupportedOperationException on set when sealed");
        } catch (UnsupportedOperationException ignored) {}

        // add
        try {
            li.add("y");
            fail("Expected UnsupportedOperationException on add when sealed");
        } catch (UnsupportedOperationException ignored) {}

        // remove
        try {
            li.remove();
            fail("Expected UnsupportedOperationException on remove when sealed");
        } catch (UnsupportedOperationException ignored) {}
    }

    /* -------------------------------------------------------------
     *  SubList – must propagate seal behaviour
     * ------------------------------------------------------------- */

    @Test
    public void testSubListHonorsSealState() {
        SealableList<String> list = new SealableList<>(Arrays.asList("a", "b", "c", "d"), sealedSupplier);
        List<String> sub = list.subList(1, 3); // ["b","c"]

        // Mutate sub‑list while unsealed
        assertTrue(sub.add("e"));
        assertEquals(Arrays.asList("b", "c", "e"), sub);
        assertEquals(Arrays.asList("a", "b", "c", "e", "d"), list);

        // Seal the parent list – sub‑list must now be immutable
        sealed.set(true);
        try {
            sub.remove("b");
            fail("Expected UnsupportedOperationException on subList.remove when sealed");
        } catch (UnsupportedOperationException ignored) {}

        try {
            sub.add("f");
            fail("Expected UnsupportedOperationException on subList.add when sealed");
        } catch (UnsupportedOperationException ignored) {}
    }

    /* -------------------------------------------------------------
     *  Edge cases – index bounds and null handling
     * ------------------------------------------------------------- */

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetWithInvalidIndexThrows() {
        SealableList<Integer> list = new SealableList<>(sealedSupplier);
        list.get(0); // empty list – should throw
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddAtInvalidIndexThrows() {
        SealableList<String> list = new SealableList<>(sealedSupplier);
        list.add(5, "oops");
    }

    @Test
    public void testAllowsNullElementsWhenUnsealed() {
        SealableList<String> list = new SealableList<>(sealedSupplier);
        assertTrue(list.add(null));
        assertTrue(list.contains(null));
        list.set(0, "now not null");
        assertFalse(list.contains(null));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testIteratorRemoveAfterSealingMidIterationThrows() {
        SealableList<Integer> list = new SealableList<>(Arrays.asList(1, 2, 3), sealedSupplier);
        Iterator<Integer> it = list.iterator();
        it.next(); // 1
        sealed.set(true); // seal while iterator is still alive
        it.remove(); // should now throw
    }
}
