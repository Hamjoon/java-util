package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_size_Test {

    /**
     * The set under test
     */
    private SealableNavigableSet<Integer> set;

    /**
     * Controls the sealed state supplied to the SealableNavigableSet
     */
    private volatile boolean sealedState = false;

    /**
     * Supplier that forwards the current value of {@code sealedState}
     */
    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Reset the sealed flag and create a fresh, empty set before each test.
        sealedState = false;
        set = new SealableNavigableSet<>(sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the test tidy.
        set = null;
    }

    @Test
    void sizeOnEmptySet() {
        // GIVEN an empty SealableNavigableSet (created in @BeforeEach)
        // WHEN size() is called
        int size = set.size();
        // THEN the size is 0
        assertEquals(0, size, "Size of a newly created set should be 0");
    }

    @Test
    void sizeAfterAddingElements() {
        // GIVEN a set with three distinct elements
        assertTrue(set.add(10));
        assertTrue(set.add(20));
        assertTrue(set.add(30));
        // WHEN size() is queried
        int size = set.size();
        // THEN the size reflects the number of added elements
        assertEquals(3, size);
    }

    @Test
    void sizeAfterRemovingElements() {
        // GIVEN a set with three elements
        set.add(1);
        set.add(2);
        set.add(3);
        assertEquals(3, set.size());
        // WHEN one element is removed
        assertTrue(set.remove(2));
        // THEN size decreases accordingly
        assertEquals(2, set.size());
    }

    @Test
    void sizeWhenSealedDoesNotChange() {
        // GIVEN a set with two elements
        set.add(100);
        set.add(200);
        assertEquals(2, set.size());
        // AND the set is sealed
        sealedState = true;
        // WHEN size() is called while sealed
        int sizeWhileSealed = set.size();
        // THEN size is still the same (seal only affects mutability)
        assertEquals(2, sizeWhileSealed);
    }

    @Test
    void sizeUsingCollectionConstructor() {
        // GIVEN a collection with four elements (including a duplicate)
        List<Integer> list = Arrays.asList(5, 10, 15, 10);
        SealableNavigableSet<Integer> collSet = new SealableNavigableSet<>(list, sealedSupplier);
        // WHEN size() is called
        // THEN the size reflects the number of distinct elements added by addAll
        // (the underlying set is a NavigableSet, which does not allow duplicates)
        assertEquals(3, collSet.size());
    }

    @Test
    void sizeUsingSortedSetConstructor() {
        // GIVEN a SortedSet (TreeSet) with three ordered elements
        SortedSet<Integer> sorted = new TreeSet<>(Arrays.asList(30, 20, 10));
        SealableNavigableSet<Integer> sortedSet = new SealableNavigableSet<>(sorted, sealedSupplier);
        // WHEN size() is queried
        int size = sortedSet.size();
        // THEN the size matches the source SortedSet size
        assertEquals(3, size);
    }

    @Test
    void sizeUsingNavigableSetConstructor() {
        // GIVEN an existing NavigableSet with five elements
        NavigableSet<Integer> nav = new TreeSet<>(Arrays.asList(1, 2, 3, 4, 5));
        SealableNavigableSet<Integer> navSet = new SealableNavigableSet<>(nav, sealedSupplier);
        // WHEN size() is called
        int size = navSet.size();
        // THEN it reflects the size of the supplied NavigableSet
        assertEquals(5, size);
    }

    @Test
    void sizeWithComparatorConstructor() {
        // GIVEN a comparator that orders integers in reverse
        Comparator<Integer> reverse = Comparator.reverseOrder();
        // AND a SealableNavigableSet created with that comparator
        SealableNavigableSet<Integer> compSet = new SealableNavigableSet<>(reverse, sealedSupplier);
        compSet.add(1);
        compSet.add(3);
        compSet.add(2);
        // WHEN size() is queried
        int size = compSet.size();
        // THEN size reflects the number of inserted elements irrespective of ordering
        assertEquals(3, size);
    }

    @Test
    void sizeWithThreeElements() {
        // GIVEN a set containing three distinct elements
        set.add(10);
        set.add(20);
        set.add(30);
        // WHEN size() is queried
        int size = set.size();
        // THEN the size reflects the three elements
        assertEquals(3, size);
    }

    @Test
    void sizeAfterAddingTwoMoreElements() {
        // GIVEN a set that already contains three elements
        set.add(1);
        set.add(2);
        set.add(3);
        assertEquals(3, set.size());
        // WHEN two additional distinct elements are added
        set.add(4);
        set.add(5);
        // THEN size reflects the new total (5)
        assertEquals(5, set.size());
    }

    @Test
    void sizeAfterRemovingOneElement() {
        // GIVEN a set with three elements
        set.add(100);
        set.add(200);
        set.add(300);
        assertEquals(3, set.size());
        // WHEN one element is removed
        assertTrue(set.remove(200));
        // THEN size decreases to 2
        assertEquals(2, set.size());
    }

    @Test
    void sizeAfterClear() {
        // GIVEN a populated set
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));
        assertEquals(5, set.size());
        // WHEN clear() is invoked
        set.clear();
        // THEN size is 0
        assertEquals(0, set.size(), "Size after clear() should be 0");
    }

    @Test
    void sizeAfterAddingDuplicateElement() {
        // GIVEN a set with a single element
        assertTrue(set.add(42));
        assertEquals(1, set.size());
        // WHEN the same element is added again
        // add should return false for duplicate
        assertFalse(set.add(42));
        // THEN size remains unchanged
        assertEquals(1, set.size(), "Size should stay 1 after adding a duplicate");
    }

    @Test
    void sizeAfterPollFirstAndPollLast() {
        // GIVEN a set with three ordered elements
        set.addAll(Arrays.asList(10, 20, 30));
        assertEquals(3, set.size());
        // WHEN pollFirst() removes the smallest element
        Integer first = set.pollFirst();
        assertEquals(10, first);
        // AND pollLast() removes the largest element
        Integer last = set.pollLast();
        assertEquals(30, last);
        // THEN only one element remains
        assertEquals(1, set.size(), "Size should be 1 after pollFirst and pollLast");
    }

    @Test
    void sizeAfterAddAllWithDuplicates() {
        // GIVEN a collection containing duplicates
        Collection<Integer> coll = Arrays.asList(1, 2, 2, 3);
        // WHEN addAll is invoked
        set.addAll(coll);
        // THEN size reflects distinct elements only
        assertEquals(3, set.size(), "Duplicates should be ignored by addAll");
    }

    @Test
    void sizeAfterRemoveAllNonExistent() {
        // GIVEN a set with three elements
        set.addAll(Arrays.asList(1, 2, 3));
        assertEquals(3, set.size());
        // WHEN removeAll is called with a collection that has no overlap
        boolean changed = set.removeAll(Arrays.asList(4, 5, 6));
        assertFalse(changed, "removeAll should return false when nothing is removed");
        // THEN size stays the same
        assertEquals(3, set.size(), "Size should remain unchanged when removing non‑existent elements");
    }

    @Test
    void sizeAfterRetainAllReducesSet() {
        // GIVEN a set with four elements
        set.addAll(Arrays.asList(1, 2, 3, 4));
        assertEquals(4, set.size());
        // WHEN retainAll keeps only two of them
        boolean changed = set.retainAll(Arrays.asList(2, 3));
        assertTrue(changed, "retainAll should report a change when elements are dropped");
        // THEN size reflects the retained count
        assertEquals(2, set.size(), "Size should be 2 after retainAll");
    }

    @Test
    void sizeReflectsExternalModificationOfWrappedSet() throws Exception {
        // GIVEN a real TreeSet that we wrap
        TreeSet<Integer> backing = new TreeSet<>(Arrays.asList(1, 2, 3));
        SealableNavigableSet<Integer> wrapper = new SealableNavigableSet<>(backing, sealedSupplier);
        // Sanity check
        assertEquals(3, wrapper.size());
        // WHEN we modify the backing set directly
        backing.add(4);
        // THEN the wrapper sees the updated size
        assertEquals(4, wrapper.size(), "Size should reflect external changes to the underlying set");
    }

    @Test
    void sizeWithNullUnderlyingSetThrowsNPE() throws Exception {
        // GIVEN a SealableNavigableSet constructed with a non‑null set
        SealableNavigableSet<Integer> tmp = new SealableNavigableSet<>(sealedSupplier);
        // Use reflection to force the private navSet field to null
        Field navSetField = SealableNavigableSet.class.getDeclaredField("navSet");
        navSetField.setAccessible(true);
        navSetField.set(tmp, null);
        // WHEN size() is invoked, THEN a NullPointerException is thrown
        assertThrows(NullPointerException.class, tmp::size, "Calling size() on a SealableNavigableSet with a null underlying set should throw NPE");
    }
}
