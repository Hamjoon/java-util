package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.Supplier;

/**
 * JUnit 4 test suite for {@link SealableList}.
 * Covers mutable and immutable (sealed) behaviours, iterator/listIterator contracts,
 * sub‑list handling and delegating methods (equals, hashCode, toString, containsAll, etc.).
 */
public class SealableListTest {

    /** Simple mutable supplier that can be toggled between sealed / unsealed. */
    private static class MutableSealSupplier implements Supplier<Boolean> {
        private boolean sealed;
        void setSealed(boolean sealed) { this.sealed = sealed; }
        @Override public Boolean get() { return sealed; }
    }

    /** Helper to create a SealableList backed by an ArrayList (so we can inspect the backing list directly). */
    private SealableList<String> createList(List<String> backing, MutableSealSupplier supplier) {
        return new SealableList<>(backing, supplier);
    }

    /** Helper to create a fresh unsealed list with given elements. */
    private SealableList<String> freshUnsealedList(String... elements) {
        MutableSealSupplier sup = new MutableSealSupplier();
        sup.setSealed(false);
        List<String> backing = new ArrayList<>(Arrays.asList(elements));
        return createList(backing, sup);
    }

    /** ---------------------------  Mutable API tests  --------------------------- */

    @Test
    public void testAddWhenUnsealed() {
        MutableSealSupplier sup = new MutableSealSupplier();
        sup.setSealed(false);
        SealableList<Integer> list = new SealableList<>(new ArrayList<>(), sup);
        assertTrue(list.add(10));
        assertTrue(list.add(20));
        assertEquals(2, list.size());
        assertEquals(Integer.valueOf(10), list.get(0));
        assertEquals(Integer.valueOf(20), list.get(1));
    }

    @Test
    public void testAddWhenSealedThrows() {
        MutableSealSupplier sup = new MutableSealSupplier();
        sup.setSealed(true);
        SealableList<Integer> list = new SealableList<>(new ArrayList<>(), sup);
        try {
            list.add(1);
            fail("Expected UnsupportedOperationException when adding to a sealed list");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void testRemoveAndClearWhenUnsealed() {
        MutableSealSupplier sup = new MutableSealSupplier();
        sup.setSealed(false);
        SealableList<String> list = freshUnsealedList("a", "b", "c");
        assertTrue(list.remove("b"));
        assertEquals(2, list.size());
        assertEquals("a", list.get(0));
        assertEquals("c", list.get(1));

        list.clear();
        assertTrue(list.isEmpty());
    }

    @Test
    public void testRemoveWhenSealedThrows() {
        MutableSealSupplier sup = new MutableSealSupplier();
        sup.setSealed(false);
        SealableList<String> list = freshUnsealedList("x", "y");
        sup.setSealed(true); // seal after creation
        try {
            list.remove("x");
            fail("Expected UnsupportedOperationException when removing from a sealed list");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void testAddAllAndAddAllAtIndex() {
        MutableSealSupplier sup = new MutableSealSupplier();
        sup.setSealed(false);
        SealableList<String> list = freshUnsealedList("1", "2");
        Collection<String> extra = Arrays.asList("3", "4");
        assertTrue(list.addAll(extra));
        assertEquals(Arrays.asList("1", "2", "3", "4"), list);

        List<String> more = Arrays.asList("0");
        list.addAll(0, more);
        assertEquals(Arrays.asList("0", "1", "2", "3", "4"), list);
    }

    @Test
    public void testRemoveAllAndRetainAll() {
        MutableSealSupplier sup = new MutableSealSupplier();
        sup.setSealed(false);
        SealableList<String> list = freshUnsealedList("a", "b", "c", "b");
        Collection<String> toRemove = Arrays.asList("b", "x");
        assertTrue(list.removeAll(toRemove));
        assertEquals(Arrays.asList("a", "c"), list);

        list.addAll(Arrays.asList("d", "e"));
        Collection<String> toRetain = Arrays.asList("a", "e");
        assertTrue(list.retainAll(toRetain));
        assertEquals(Arrays.asList("a", "e"), list);
    }

    @Test
    public void testSetAndAddAtIndexAndRemoveAtIndex() {
        MutableSealSupplier sup = new MutableSealSupplier();
        sup.setSealed(false);
        SealableList<String> list = freshUnsealedList("first", "second", "third");
        assertEquals("second", list.set(1, "newSecond"));
        assertEquals(Arrays.asList("first", "newSecond", "third"), list);

        list.add(1, "inserted");
        assertEquals(Arrays.asList("first", "inserted", "newSecond", "third"), list);

        String removed = list.remove(2);
        assertEquals("newSecond", removed);
        assertEquals(Arrays.asList("first", "inserted", "third"), list);
    }

    /** ---------------------------  Iterator behaviour  --------------------------- */

    @Test
    public void testIteratorRemoveHonorsSeal() {
        MutableSealSupplier sup = new MutableSealSupplier();
        sup.setSealed(false);
        SealableList<Integer> list = freshUnsealedList("1", "2", "3").stream()
                .map(Integer::parseInt).collect(java.util.stream.Collectors.toCollection(() -> new SealableList<>(new ArrayList<>(), sup)));
        // Actually easier: use Integer list directly
        SealableList<Integer> intList = new SealableList<>(new ArrayList<>(), sup);
        intList.add(1);
        intList.add(2);
        intList.add(3);

        Iterator<Integer> it = intList.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(1), it.next());
        it.remove(); // should succeed while unsealed
        assertEquals(Arrays.asList(2,3), intList);

        // seal now and attempt remove via iterator
        sup.setSealed(true);
        it = intList.iterator();
        it.next(); // points to 2
        try {
            it.remove();
            fail("Expected UnsupportedOperationException from iterator.remove() when sealed");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }

    /** ---------------------------  ListIterator behaviour  --------------------------- */

    @Test
    public void testListIteratorSetAddRemoveHonorsSeal() {
        MutableSealSupplier sup = new MutableSealSupplier();
        sup.setSealed(false);
        SealableList<String> list = freshUnsealedList("a", "b", "c");
        ListIterator<String> lit = list.listIterator();

        // move to first element
        assertTrue(lit.hasNext());
        assertEquals("a", lit.next());

        // set while unsealed
        lit.set("A");
        assertEquals("A", list.get(0));

        // add while unsealed
        lit.add("X");
        assertEquals(Arrays.asList("A", "X", "b", "c"), list);

        // remove while unsealed (removes element returned by previous())
        lit.previous(); // points to X
        lit.remove();
        assertEquals(Arrays.asList("A", "b", "c"), list);

        // seal and verify that subsequent mutating calls throw
        sup.setSealed(true);
        lit = list.listIterator();
        lit.next(); // "A"
        try {
            lit.set("Z");
            fail("Expected UnsupportedOperationException from listIterator.set() when sealed");
        } catch (UnsupportedOperationException e) { /* expected */ }

        try {
            lit.add("Y");
            fail("Expected UnsupportedOperationException from listIterator.add() when sealed");
        } catch (UnsupportedOperationException e) { /* expected */ }

        try {
            lit.remove();
            fail("Expected UnsupportedOperationException from listIterator.remove() when sealed");
        } catch (UnsupportedOperationException e) { /* expected */ }
    }

    /** ---------------------------  SubList behaviour  --------------------------- */

    @Test
    public void testSubListReflectsSealState() {
        MutableSealSupplier sup = new MutableSealSupplier();
        sup.setSealed(false);
        SealableList<Integer> list = new SealableList<>(new ArrayList<>(), sup);
        list.addAll(Arrays.asList(10, 20, 30, 40, 50));

        List<Integer> sub = list.subList(1, 4); // should contain 20,30,40
        assertEquals(Arrays.asList(20,30,40), sub);

        // modify via sublist while unsealed
        sub.remove(Integer.valueOf(30));
        assertEquals(Arrays.asList(20,40), sub);
        assertEquals(Arrays.asList(10,20,40,50), list);

        // seal and verify that mutating sublist throws
        sup.setSealed(true);
        try {
            sub.add(99);
            fail("Expected UnsupportedOperationException from subList.add() when sealed");
        } catch (UnsupportedOperationException e) { /* expected */ }

        try {
            sub.remove(0);
            fail("Expected UnsupportedOperationException from subList.remove() when sealed");
        } catch (UnsupportedOperationException e) { /* expected */ }
    }

    /** ---------------------------  Delegating methods  --------------------------- */

    @Test
    public void testEqualsHashCodeAndToStringDelegate() {
        MutableSealSupplier sup = new MutableSealSupplier();
        sup.setSealed(false);
        List<String> backing = new ArrayList<>(Arrays.asList("x", "y"));
        SealableList<String> list = createList(backing, sup);

        // equals with another list having same contents
        assertTrue(list.equals(Arrays.asList("x", "y")));
        // equals with different content
        assertFalse(list.equals(Arrays.asList("x")));

        // hashCode should match backing list's hashCode
        assertEquals(backing.hashCode(), list.hashCode());

        // toString should match backing list's toString
        assertEquals(backing.toString(), list.toString());
    }

    @Test
    public void testContainsAllUsesHashSetLogic() {
        MutableSealSupplier sup = new MutableSealSupplier();
        sup.setSealed(false);
        SealableList<String> list = freshUnsealedList("a", "b", "c", "a");
        // containsAll should succeed even if collection has duplicate elements
        Collection<String> col = Arrays.asList("a", "a", "b");
        assertTrue(list.containsAll(col));

        // fails when any element missing
        Collection<String> missing = Arrays.asList("a", "d");
        assertFalse(list.containsAll(missing));
    }

    @Test
    public void testIndexOfAndLastIndexOf() {
        MutableSealSupplier sup = new MutableSealSupplier();
        sup.setSealed(false);
        SealableList<String> list = freshUnsealedList("first", "middle", "last", "middle");
        assertEquals(0, list.indexOf("first"));
        assertEquals(1, list.indexOf("middle"));
        assertEquals(3, list.lastIndexOf("middle"));
        assertEquals(-1, list.indexOf("absent"));
    }

    @Test
    public void testToArrayVariants() {
        MutableSealSupplier sup = new MutableSealSupplier();
        sup.setSealed(false);
        SealableList<Integer> list = freshUnsealedList("1","2","3").stream()
                .map(Integer::parseInt).collect(java.util.stream.Collectors.toCollection(() -> new SealableList<>(new ArrayList<>(), sup)));
        Object[] arr = list.toArray();
        assertArrayEquals(new Object[]{1,2,3}, arr);

        Integer[] target = new Integer[5];
        Integer[] result = list.toArray(target);
        assertSame(target, result);
        assertArrayEquals(new Integer[]{1,2,3,null,null}, result);
    }

    /** ---------------------------  Null handling  --------------------------- */

    @Test
    public void testNullElementsAndNullSupplierBehaviour() {
        // Supplier that always returns false (unsealed)
        MutableSealSupplier sup = new MutableSealSupplier();
        sup.setSealed(false);
        SealableList<String> list = new SealableList<>(new ArrayList<>(), sup);
        assertTrue(list.add(null));
        assertTrue(list.contains(null));
        assertEquals(0, list.indexOf(null));
        assertEquals(0, list.lastIndexOf(null));
        assertTrue(list.remove(null));
        assertFalse(list.contains(null));
    }
}
