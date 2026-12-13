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
 * The tests cover:
 * <ul>
 *   <li>All immutable APIs – they must work irrespective of the sealed state.</li>
 *   <li>All mutable APIs – they must succeed when the list is unsealed and throw
 *       {@link UnsupportedOperationException} when sealed.</li>
 *   <li>Iterators and ListIterators that honor the sealed supplier (remove,
 *       set, add).</li>
 *   <li>Sub‑list views that share the same sealed supplier with the parent.</li>
 *   <li>Object contract methods (equals, hashCode, toString).</li>
 * </ul>
 *
 * The test uses a real {@link java.util.ArrayList} as the backing list so that the
 * behaviour of {@link SealableList} can be observed directly without any mocking.
 */
public class SealableListTest {

    /** Helper to create a SealableList that delegates to the supplied backing list. */
    private <T> SealableList<T> createSealableList(List<T> backing, AtomicBoolean sealedFlag) {
        Supplier<Boolean> supplier = sealedFlag::get;
        return new SealableList<>(backing, supplier);
    }

    /** Utility to toggle the sealed flag during a test. */
    private void setSealed(AtomicBoolean flag, boolean sealed) {
        flag.set(sealed);
    }

    @Test
    public void testImmutableOperationsAreAlwaysAvailable() {
        List<String> backing = new ArrayList<>(Arrays.asList("a", "b", "c"));
        AtomicBoolean sealed = new AtomicBoolean(true); // start sealed
        SealableList<String> list = createSealableList(backing, sealed);

        // size, isEmpty, contains, indexOf, lastIndexOf, get, toString, hashCode, equals
        assertEquals(3, list.size());
        assertFalse(list.isEmpty());
        assertTrue(list.contains("b"));
        assertFalse(list.contains("z"));
        assertEquals(1, list.indexOf("b"));
        assertEquals(2, list.lastIndexOf("c"));
        assertEquals("b", list.get(1));

        // toArray
        Object[] arr = list.toArray();
        assertArrayEquals(new Object[]{"a", "b", "c"}, arr);

        // toArray(T[])
        String[] strArr = list.toArray(new String[0]);
        assertArrayEquals(new String[]{"a", "b", "c"}, strArr);

        // containsAll
        assertTrue(list.containsAll(Arrays.asList("a", "c")));
        assertFalse(list.containsAll(Arrays.asList("a", "z")));

        // equals & hashCode delegate to backing list
        assertTrue(list.equals(backing));
        assertEquals(backing.hashCode(), list.hashCode());

        // toString
        assertEquals(backing.toString(), list.toString());

        // iterator (no modification)
        Iterator<String> it = list.iterator();
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) collected.add(it.next());
        assertEquals(backing, collected);
    }

    @Test
    public void testAddWhenUnsealedSucceeds() {
        List<Integer> backing = new ArrayList<>(Arrays.asList(1, 2));
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<Integer> list = createSealableList(backing, sealed);

        assertTrue(list.add(3));
        assertEquals(Arrays.asList(1, 2, 3), backing);
        assertEquals(3, list.size());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddWhenSealedThrows() {
        List<Integer> backing = new ArrayList<>(Arrays.asList(1, 2));
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableList<Integer> list = createSealableList(backing, sealed);
        list.add(3); // should throw
    }

    @Test
    public void testRemoveAndClearWhenUnsealed() {
        List<String> backing = new ArrayList<>(Arrays.asList("x", "y", "z"));
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<String> list = createSealableList(backing, sealed);

        assertTrue(list.remove("y"));
        assertEquals(Arrays.asList("x", "z"), backing);

        list.clear();
        assertTrue(backing.isEmpty());
        assertTrue(list.isEmpty());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveWhenSealedThrows() {
        List<String> backing = new ArrayList<>(Arrays.asList("x", "y"));
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableList<String> list = createSealableList(backing, sealed);
        list.remove("x");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearWhenSealedThrows() {
        List<String> backing = new ArrayList<>(Arrays.asList("a"));
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableList<String> list = createSealableList(backing, sealed);
        list.clear();
    }

    @Test
    public void testSetAndAddAtIndexWhenUnsealed() {
        List<String> backing = new ArrayList<>(Arrays.asList("first", "second"));
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<String> list = createSealableList(backing, sealed);

        list.set(1, "modified");
        assertEquals(Arrays.asList("first", "modified"), backing);

        list.add(0, "zero");
        assertEquals(Arrays.asList("zero", "first", "modified"), backing);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testSetWhenSealedThrows() {
        List<String> backing = new ArrayList<>(Arrays.asList("a", "b"));
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableList<String> list = createSealableList(backing, sealed);
        list.set(0, "z");
    }

    @Test
    public void testIteratorRemoveHonorsSealState() {
        List<Integer> backing = new ArrayList<>(Arrays.asList(10, 20, 30));
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<Integer> list = createSealableList(backing, sealed);

        Iterator<Integer> it = list.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(10), it.next());
        it.remove(); // allowed
        assertEquals(Arrays.asList(20, 30), backing);

        // Seal the list now and attempt another remove
        setSealed(sealed, true);
        it = list.iterator(); // new iterator reflecting same supplier
        assertTrue(it.hasNext());
        it.next(); // advance to 20
        try {
            it.remove();
            fail("Expected UnsupportedOperationException when removing via iterator on a sealed list");
        } catch (UnsupportedOperationException e) {
            // expected
        }
        assertEquals(Arrays.asList(20, 30), backing);
    }

    @Test
    public void testListIteratorSetAddRemoveHonorsSealState() {
        List<String> backing = new ArrayList<>(Arrays.asList("a", "b", "c"));
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<String> list = createSealableList(backing, sealed);

        ListIterator<String> li = list.listIterator();
        assertTrue(li.hasNext());
        assertEquals("a", li.next());

        // set
        li.set("alpha");
        assertEquals(Arrays.asList("alpha", "b", "c"), backing);

        // add
        li.add("inserted");
        assertEquals(Arrays.asList("alpha", "inserted", "b", "c"), backing);

        // remove (removes the element returned by previous())
        li.previous(); // points to "inserted"
        li.previous(); // points to "alpha"
        li.remove(); // remove "alpha"
        assertEquals(Arrays.asList("inserted", "b", "c"), backing);

        // Now seal and verify that set/add/remove all throw
        setSealed(sealed, true);
        li = list.listIterator();
        li.next(); // move to "inserted"
        try {
            li.set("X");
            fail("Expected UnsupportedOperationException on set when sealed");
        } catch (UnsupportedOperationException ignored) {}

        try {
            li.add("Y");
            fail("Expected UnsupportedOperationException on add when sealed");
        } catch (UnsupportedOperationException ignored) {}

        try {
            li.remove();
            fail("Expected UnsupportedOperationException on remove when sealed");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testSubListSharesSameSealSupplier() {
        List<Integer> backing = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<Integer> list = createSealableList(backing, sealed);

        List<Integer> sub = list.subList(1, 4); // should contain 2,3,4
        assertEquals(Arrays.asList(2, 3, 4), sub);

        // Mutate via sub‑list while unsealed
        sub.remove(Integer.valueOf(3));
        assertEquals(Arrays.asList(1, 2, 4, 5), backing);
        sub.add(6);
        assertEquals(Arrays.asList(1, 2, 4, 6, 5), backing);

        // Seal and verify that sub‑list mutations are blocked
        setSealed(sealed, true);
        try {
            sub.add(7);
            fail("Expected UnsupportedOperationException on subList.add when sealed");
        } catch (UnsupportedOperationException ignored) {}

        try {
            sub.remove(Integer.valueOf(2));
            fail("Expected UnsupportedOperationException on subList.remove when sealed");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testAddAllAndRemoveAllAndRetainAllWhenUnsealed() {
        List<String> backing = new ArrayList<>(Arrays.asList("a", "b"));
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<String> list = createSealableList(backing, sealed);

        // addAll
        assertTrue(list.addAll(Arrays.asList("c", "d")));
        assertEquals(Arrays.asList("a", "b", "c", "d"), backing);

        // addAll at index
        assertTrue(list.addAll(1, Arrays.asList("x", "y")));
        assertEquals(Arrays.asList("a", "x", "y", "b", "c", "d"), backing);

        // removeAll
        assertTrue(list.removeAll(Arrays.asList("x", "d")));
        assertEquals(Arrays.asList("a", "y", "b", "c"), backing);

        // retainAll
        assertTrue(list.retainAll(Arrays.asList("a", "c")));
        assertEquals(Arrays.asList("a", "c"), backing);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllWhenSealedThrows() {
        List<String> backing = new ArrayList<>(Arrays.asList("a"));
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableList<String> list = createSealableList(backing, sealed);
        list.addAll(Arrays.asList("b"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllWhenSealedThrows() {
        List<String> backing = new ArrayList<>(Arrays.asList("a", "b"));
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableList<String> list = createSealableList(backing, sealed);
        list.removeAll(Arrays.asList("a"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllWhenSealedThrows() {
        List<String> backing = new ArrayList<>(Arrays.asList("a", "b"));
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableList<String> list = createSealableList(backing, sealed);
        list.retainAll(Arrays.asList("a"));
    }

    @Test
    public void testContainsAllUsesHashSetImplementation() {
        // The implementation copies the backing list into a HashSet before
        // calling containsAll – we verify that changes to the original list
        // after the call do not affect the result.
        List<String> backing = new ArrayList<>(Arrays.asList("one", "two"));
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<String> list = createSealableList(backing, sealed);

        Collection<String> query = new ArrayList<>(Arrays.asList("one", "two"));
        assertTrue(list.containsAll(query));

        // mutate backing list after the call; result of earlier call must stay true
        backing.add("three");
        assertTrue(list.containsAll(query));
    }

    @Test
    public void testEqualsWithDifferentListImplementations() {
        List<Integer> arrayList = new ArrayList<>(Arrays.asList(5, 6, 7));
        List<Integer> linkedList = new LinkedList<>(Arrays.asList(5, 6, 7));
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<Integer> sealable = createSealableList(arrayList, sealed);

        // equals should be true against any List with same elements in order
        assertTrue(sealable.equals(linkedList));
        assertEquals(sealable.hashCode(), linkedList.hashCode());
    }

    @Test
    public void testToStringReflectsCurrentContents() {
        List<String> backing = new ArrayList<>(Arrays.asList("alpha", "beta"));
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableList<String> list = createSealableList(backing, sealed);
        assertEquals("[alpha, beta]", list.toString());

        list.add("gamma");
        assertEquals("[alpha, beta, gamma]", list.toString());
    }
}
