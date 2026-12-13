package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.IntStream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableSet_size_Test {

    /**
     * The SealableSet instance used in the tests.
     */
    private SealableSet<Integer> set;

    /**
     * Controls the sealed state supplied to the SealableSet.
     */
    private volatile boolean sealed = false;

    /**
     * Supplier that returns the current sealed flag.
     */
    private Supplier<Boolean> sealedSupplier = () -> sealed;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh SealableSet before each test and populate it with
        // a known collection of elements (including a null value).
        set = new SealableSet<>(sealedSupplier);
        set.add(10);
        set.add(20);
        set.add(null);
        // Ensure the sealed flag is reset to false for each test.
        sealed = false;
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference; helps the GC in long test suites.
        set = null;
    }

    @Test
    void size_initialSet_containsThreeElements() {
        // The set was initialised with 10, 20 and null → size must be 3.
        assertEquals(3, set.size(), "Initial size should be 3 (two numbers plus a null entry).");
    }

    @Test
    void size_afterAddingElement_increasesByOne() {
        assertEquals(3, set.size(), "Pre‑condition check");
        set.add(30);
        assertEquals(4, set.size(), "Size should increase after adding a new distinct element.");
    }

    @Test
    void size_afterAddingDuplicateElement_doesNotChange() {
        assertEquals(3, set.size(), "Pre‑condition check");
        // Adding an element that already exists must not affect the size.
        set.add(10);
        assertEquals(3, set.size(), "Size must stay the same when a duplicate element is added.");
    }

    @Test
    void size_afterRemovingElement_decreasesByOne() {
        assertTrue(set.remove(20), "Pre‑condition: element 20 must be removable");
        assertEquals(2, set.size(), "Size should decrease after a successful removal.");
    }

    @Test
    void size_whenSealed_stillReportsCorrectCount() {
        // switch the set to sealed (read‑only) mode
        sealed = true;
        // size must still be observable even when the set is sealed.
        assertEquals(3, set.size(), "Size should be observable irrespective of the sealed state.");
    }

    @Test
    void size_onEmptySet_isZero() {
        // Create a brand‑new empty set (no elements added).
        SealableSet<Integer> empty = new SealableSet<>(sealedSupplier);
        assertEquals(0, empty.size(), "A newly created empty SealableSet must report size 0.");
    }

    @Test
    void size_nullValueSupport_isUnchangedWhenAddingAnotherNull() {
        // The set already contains a null; adding another null must not change size.
        int before = set.size();
        set.add(null);
        assertEquals(before, set.size(), "Adding a duplicate null must not modify the size of the set.");
    }

    /**
     * Replaces the private {@code set} field of a {@link SealableSet}
     * with the supplied backing set using reflection.
     */
    @SuppressWarnings("unchecked")
    private <T> void setBackingSet(SealableSet<T> sealableSet, Set<T> backing) {
        try {
            Field f = SealableSet.class.getDeclaredField("set");
            f.setAccessible(true);
            f.set(sealableSet, backing);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("size() after clear() on a non‑empty set returns 0")
    void size_afterClear_returnsZero() {
        set.clear();
        assertEquals(0, set.size(), "Calling clear() should reset the size to 0.");
    }

    @Test
    @DisplayName("size() after addAll() with five distinct elements")
    void size_afterAddAll_fiveDistinctElements() {
        Collection<Integer> five = Arrays.asList(1, 2, 3, 4, 5);
        // start from empty
        set.clear();
        set.addAll(five);
        assertEquals(5, set.size(), "addAll() with five distinct elements should result in size 5.");
    }

    @Test
    @DisplayName("size() after retainAll() that keeps all elements")
    void size_retainAll_keepsAllElements() {
        Collection<Integer> keepAll = Arrays.asList(10, 20, null);
        boolean changed = set.retainAll(keepAll);
        assertFalse(changed, "retainAll that keeps everything should return false");
        assertEquals(3, set.size(), "Size must remain unchanged when retainAll keeps all elements.");
    }

    @Test
    @DisplayName("size() after retainAll() that removes three elements, leaving two")
    void size_retainAll_removesSomeElements() {
        set.clear();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));
        Collection<Integer> retain = Arrays.asList(1, 2);
        boolean changed = set.retainAll(retain);
        assertTrue(changed, "retainAll that removes elements should return true");
        assertEquals(2, set.size(), "Size should reflect the number of retained elements (2).");
    }

    @Test
    @DisplayName("size() after removeAll() that removes all elements")
    void size_removeAll_clearsSet() {
        set.clear();
        set.addAll(Arrays.asList(7, 8, 9));
        boolean changed = set.removeAll(Arrays.asList(7, 8, 9));
        assertTrue(changed, "removeAll that removes everything should return true");
        assertEquals(0, set.size(), "Size must be 0 after removing all elements.");
    }

    @Test
    @DisplayName("size() after adding a single null element")
    void size_singleNullElement() {
        SealableSet<Integer> nullSet = new SealableSet<>(sealedSupplier);
        nullSet.add(null);
        assertEquals(1, nullSet.size(), "A Set that permits null should report size 1 after adding null.");
    }

    @Test
    @DisplayName("size() after adding 1000 distinct integers")
    void size_largeCollection_thousandElements() {
        SealableSet<Integer> large = new SealableSet<>(sealedSupplier);
        IntStream.rangeClosed(1, 1000).forEach(large::add);
        assertEquals(1000, large.size(), "Adding 1000 distinct integers should result in size 1000.");
    }

    @Test
    @DisplayName("size() with a TreeSet backing implementation")
    void size_withTreeSetBacking() {
        Set<Integer> tree = new TreeSet<>();
        setBackingSet(set, tree);
        set.add(3);
        set.add(1);
        set.add(2);
        assertEquals(3, set.size(), "SealableSet wrapping a TreeSet should report correct size.");
    }

    @Test
    @DisplayName("size() when backing TreeSet does not permit null")
    void size_treeSetDisallowsNull() {
        Set<Integer> tree = new TreeSet<>();
        setBackingSet(set, tree);
        // Adding null to a TreeSet throws NPE
        assertThrows(NullPointerException.class, () -> set.add(null), "Adding null to a TreeSet should throw NullPointerException");
        // After the exception the set should still be empty
        assertEquals(0, set.size(), "Size must remain 0 after failed null insertion.");
        // Adding two non‑null elements works
        set.add(5);
        set.add(10);
        assertEquals(2, set.size(), "Size should be 2 after adding two distinct non‑null elements.");
    }

    @Test
    @DisplayName("size() after addAll() with duplicates")
    void size_addAllWithDuplicates() {
        SealableSet<Integer> dupSet = new SealableSet<>(sealedSupplier);
        dupSet.addAll(Arrays.asList(1, 2, 2, 3));
        assertEquals(3, dupSet.size(), "addAll() with duplicates should count only distinct elements.");
    }

    @Test
    @DisplayName("size() after addAll() with duplicate nulls")
    void size_addAllWithDuplicateNulls() {
        SealableSet<Integer> nullDup = new SealableSet<>(sealedSupplier);
        nullDup.addAll(Arrays.asList(null, null));
        assertEquals(1, nullDup.size(), "A Set stores only one null, so size should be 1.");
    }

    @Test
    @DisplayName("size() unchanged when remove() is called with a non‑existent element")
    void size_removeNonExistentElement() {
        set.clear();
        set.addAll(Arrays.asList(1, 2, 3));
        boolean removed = set.remove(4);
        assertFalse(removed, "remove(4) should return false");
        assertEquals(3, set.size(), "Size must stay 3 after attempting to remove a non‑existent element.");
    }

    @Test
    @DisplayName("size() unchanged when removeAll() is called with an empty collection")
    void size_removeAllEmptyCollection() {
        set.clear();
        set.addAll(Arrays.asList(1, 2, 3));
        boolean changed = set.removeAll(Collections.emptyList());
        assertFalse(changed, "removeAll with empty collection should return false");
        assertEquals(3, set.size(), "Size must stay 3 after removeAll with empty collection.");
    }

    @Test
    @DisplayName("size() becomes 0 after retainAll() with empty collection")
    void size_retainAllEmptyCollection() {
        set.clear();
        set.addAll(Arrays.asList(1, 2, 3));
        boolean changed = set.retainAll(Collections.emptyList());
        assertTrue(changed, "retainAll with empty collection should return true");
        assertEquals(0, set.size(), "All elements removed, size should be 0.");
    }

    @Test
    @DisplayName("size() after iterator.remove()")
    void size_afterIteratorRemove() {
        set.clear();
        set.addAll(Arrays.asList(1, 2, 3));
        Iterator<Integer> it = set.iterator();
        assertTrue(it.hasNext());
        // advance to first element
        it.next();
        // remove that element via iterator
        it.remove();
        assertEquals(2, set.size(), "Iterator.remove() should reduce size by one.");
    }

    @Test
    @DisplayName("size() when constructed with a pre‑populated collection")
    void size_prepopulatedBackingSet() {
        Set<String> prePop = new HashSet<>(Arrays.asList("a", "b"));
        SealableSet<String> stringSet = new SealableSet<>(sealedSupplier);
        // Replace backing set with the pre‑populated one
        setBackingSet(stringSet, prePop);
        assertEquals(2, stringSet.size(), "Size should reflect the pre‑populated backing collection.");
    }

    @Test
    @DisplayName("size() throws NullPointerException when backing Set is null")
    void size_backingSetIsNull_throwsNPE() throws Exception {
        // Create a normal instance then nullify its backing set via reflection.
        SealableSet<Integer> nullBacking = new SealableSet<>(sealedSupplier);
        setBackingSet(nullBacking, null);
        assertThrows(NullPointerException.class, nullBacking::size, "Calling size() on a SealableSet with null backing set should throw NPE.");
    }

    @Test
    @DisplayName("size() propagates UnsupportedOperationException from backing Set")
    void size_backingSetThrowsUnsupportedOperationException() {
        @SuppressWarnings("unchecked")
        Set<Integer> mockSet = mock(Set.class);
        when(mockSet.size()).thenThrow(new UnsupportedOperationException("size not supported"));
        SealableSet<Integer> wrapper = new SealableSet<>(sealedSupplier);
        setBackingSet(wrapper, mockSet);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, wrapper::size, "size() should propagate UnsupportedOperationException from the delegate.");
        assertEquals("size not supported", ex.getMessage());
    }
}
