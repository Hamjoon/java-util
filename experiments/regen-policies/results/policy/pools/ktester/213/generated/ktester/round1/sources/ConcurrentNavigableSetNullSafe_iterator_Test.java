package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentSkipListSet;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_iterator_Test {

    /**
     * Set used in the majority of tests – created fresh before each test.
     */
    private ConcurrentNavigableSetNullSafe<String> set;

    /**
     * A set that uses a custom comparator – created only for the comparator‑specific test.
     */
    private ConcurrentNavigableSetNullSafe<String> comparatorSet;

    @BeforeEach
    void setupBeforeEach() {
        // Natural ordering set – will be populated in each test method as needed.
        set = new ConcurrentNavigableSetNullSafe<>();
        // Comparator set – orders elements by length, null is considered length 0.
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        comparatorSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a clean slate.
        if (set != null) {
            set.clear();
        }
        if (comparatorSet != null) {
            comparatorSet.clear();
        }
    }

    /**
     * Verify iterator order for natural ordering, including a null element.
     */
    @Test
    void iterator_NaturalOrder_WithNull() {
        // GIVEN
        set.add("apple");
        set.add("banana");
        set.add(null);
        set.add("cherry");
        // WHEN
        Iterator<String> it = set.iterator();
        // THEN – natural ordering (null is considered the greatest element because of the internal mask)
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertEquals("cherry", it.next());
        assertEquals(null, it.next());
        assertFalse(it.hasNext());
    }

    /**
     * Verify iterator order when a custom comparator is supplied.
     */
    @Test
    void iterator_WithCustomComparator() {
        // GIVEN
        // length 4
        comparatorSet.add("kiwi");
        // length 5
        comparatorSet.add("apple");
        // length 6
        comparatorSet.add("banana");
        // length 0 (treated as smallest)
        comparatorSet.add(null);
        // WHEN
        Iterator<String> it = comparatorSet.iterator();
        // THEN – ordered by length, null first
        // length 0
        assertEquals(null, it.next());
        // length 4
        assertEquals("kiwi", it.next());
        // length 5
        assertEquals("apple", it.next());
        // length 6
        assertEquals("banana", it.next());
        assertFalse(it.hasNext());
    }

    /**
     * Ensure that the iterator’s {@code remove()} method deletes the last returned element.
     */
    @Test
    void iterator_RemoveElement() {
        // GIVEN
        set.add("alpha");
        set.add("beta");
        set.add(null);
        set.add("gamma");
        Iterator<String> it = set.iterator();
        // Advance to "beta"
        assertEquals("alpha", it.next());
        assertEquals("beta", it.next());
        // WHEN – remove "beta"
        it.remove();
        // THEN – the set no longer contains "beta" but still contains the others
        assertFalse(set.contains("beta"));
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("gamma"));
        assertTrue(set.contains(null));
        // The iterator should now continue from the element after the removed one.
        assertEquals("gamma", it.next());
        assertEquals(null, it.next());
        assertFalse(it.hasNext());
    }

    /**
     * Verify that a freshly created iterator reports {@code hasNext()} correctly when the set is empty.
     */
    @Test
    void iterator_EmptySet() {
        // GIVEN – an empty set (already created in @BeforeEach)
        // WHEN
        Iterator<String> it = set.iterator();
        // THEN
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    /**
     * Verify that multiple iterators operate independently and reflect concurrent modifications.
     */
    @Test
    void iterator_MultipleIterators_ConcurrentModification() {
        // GIVEN
        set.addAll(Arrays.asList("a", "b", "c", null));
        Iterator<String> it1 = set.iterator();
        Iterator<String> it2 = set.iterator();
        // Advance first iterator a single step
        assertEquals("a", it1.next());
        // Modify the set via the second iterator
        assertEquals("a", it2.next());
        // removes "a"
        it2.remove();
        // THEN – first iterator should still see the original element because the underlying
        // ConcurrentSkipListSet permits weakly consistent iteration.
        assertEquals("b", it1.next());
        // The set now no longer contains "a"
        assertFalse(set.contains("a"));
        assertEquals(3, set.size());
    }

    /**
     * Empty Set Iteration – remove before next should throw IllegalStateException.
     */
    @Test
    void iterator_EmptySet_RemoveBeforeNext() {
        Iterator<String> it = set.iterator();
        assertThrows(IllegalStateException.class, it::remove);
    }

    /**
     * Single Element Iteration – normal flow and removal.
     */
    @Test
    void iterator_SingleElement() {
        set.add("only");
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals("only", it.next());
        assertFalse(it.hasNext());
        // remove the sole element
        it.remove();
        assertEquals(0, set.size());
        assertFalse(set.contains("only"));
    }

    /**
     * Multiple Elements Order – natural ordering of integers.
     */
    @Test
    void iterator_MultipleElements_Order_Integers() {
        ConcurrentNavigableSetNullSafe<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.add(5);
        intSet.add(1);
        intSet.add(3);
        Iterator<Integer> it = intSet.iterator();
        assertEquals(Integer.valueOf(1), it.next());
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(5), it.next());
        assertFalse(it.hasNext());
    }

    /**
     * Null Element Iteration – verify that null is correctly unmasked.
     */
    @Test
    void iterator_NullElementOnly() {
        set.add(null);
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertNull(it.next());
        assertFalse(it.hasNext());
    }

    /**
     * Iterator Remove Functionality – second remove without next throws IllegalStateException.
     */
    @Test
    void iterator_Remove_TwiceWithoutNext() {
        set.add("first");
        set.add("second");
        Iterator<String> it = set.iterator();
        assertEquals("first", it.next());
        // ok
        it.remove();
        // second remove without an intervening next should fail
        assertThrows(IllegalStateException.class, it::remove);
    }

    /**
     * Iterator Remove Before Next – IllegalStateException.
     */
    @Test
    void iterator_RemoveBeforeNext_IllegalState() {
        set.add("x");
        Iterator<String> it = set.iterator();
        assertThrows(IllegalStateException.class, it::remove);
    }

    /**
     * Concurrent Modification Visibility – newly added elements become visible.
     */
    @Test
    void iterator_ConcurrentModification_Visibility() {
        set.add("a");
        set.add("b");
        Iterator<String> it = set.iterator();
        // add a new element after iterator creation
        set.add("c");
        List<String> seen = new ArrayList<>();
        while (it.hasNext()) {
            seen.add(it.next());
        }
        // The iterator is weakly consistent; it may or may not see "c".
        // We assert that if "c" is present, it appears after the original elements.
        assertTrue(seen.containsAll(Arrays.asList("a", "b")));
        // Accept both possibilities but ensure no unexpected elements.
        assertTrue(seen.size() == 2 || (seen.size() == 3 && seen.get(2).equals("c")));
    }

    /**
     * NullInternalSetIteratorCreation – internalSet set to null via reflection should throw NPE.
     */
    @Test
    void iterator_NullInternalSet_ThrowsNPE() throws Exception {
        ConcurrentNavigableSetNullSafe<String> broken = new ConcurrentNavigableSetNullSafe<>();
        // Use reflection to null out the private internalSet field
        Field f = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        f.setAccessible(true);
        f.set(broken, null);
        assertThrows(NullPointerException.class, broken::iterator);
    }

    /**
     * TypeMismatchClassCast – internal set contains wrong type leading to ClassCastException.
     */
    @Test
    void iterator_TypeMismatch_ClassCastException() throws Exception {
        // Create a set that pretends to hold Integers but actually contains a String.
        ConcurrentNavigableSetNullSafe<Integer> mismatched = new ConcurrentNavigableSetNullSafe<>();
        NavigableSet<Object> rawSet = new ConcurrentSkipListSet<>();
        // String instead of Integer
        rawSet.add("hello");
        // Inject the malformed internal set via reflection
        Field f = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        f.setAccessible(true);
        f.set(mismatched, rawSet);
        Iterator<Integer> it = mismatched.iterator();
        // The cast inside unmaskNull should fail.
        assertThrows(ClassCastException.class, it::next);
    }

    /**
     * UnsupportedRemoveOperation – underlying iterator does not support remove.
     */
    @Test
    void iterator_UnsupportedRemoveOperation() throws Exception {
        // Underlying mutable set
        NavigableSet<String> mutable = new ConcurrentSkipListSet<>();
        mutable.add("x");
        // Wrap with unmodifiable view
        NavigableSet<String> unmodifiable = Collections.unmodifiableNavigableSet(mutable);
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>();
        // Inject the unmodifiable set
        Field f = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        f.setAccessible(true);
        f.set(wrapper, unmodifiable);
        Iterator<String> it = wrapper.iterator();
        assertEquals("x", it.next());
        // remove() should propagate UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    /**
     * ConcurrentModificationExceptionOnNonConcurrentSet – using a TreeSet leads to CME.
     */
    @Test
    void iterator_ConcurrentModificationException_NonConcurrentSet() throws Exception {
        // Use a non‑concurrent TreeSet as the backing set
        NavigableSet<String> treeSet = new TreeSet<>();
        treeSet.add("a");
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>();
        // Inject the TreeSet
        Field f = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        f.setAccessible(true);
        f.set(wrapper, treeSet);
        Iterator<String> it = wrapper.iterator();
        // Modify the underlying set directly before calling next()
        treeSet.add("b");
        // The TreeSet's iterator detects the structural change and throws CME
        assertThrows(ConcurrentModificationException.class, it::next);
    }
}
