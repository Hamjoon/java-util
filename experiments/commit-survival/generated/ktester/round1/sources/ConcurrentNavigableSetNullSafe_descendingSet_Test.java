package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentSkipListSet;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_descendingSet_Test {

    /**
     * The set used as the source for {@code descendingSet()} tests.
     */
    private ConcurrentNavigableSetNullSafe<String> sourceSet;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a set with a mixture of normal values and a null.
        sourceSet = new ConcurrentNavigableSetNullSafe<>();
        sourceSet.add("apple");
        sourceSet.add("banana");
        sourceSet.add("cherry");
        // null is allowed by the implementation
        sourceSet.add(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared between tests to avoid cross‑test contamination.
        sourceSet.clear();
    }

    @Test
    void testDescendingSetOrder() {
        // Obtain the descending view.
        NavigableSet<String> descending = sourceSet.descendingSet();
        // The descending iterator should return elements in reverse natural order,
        // with null being the greatest element (as per the sentinel handling).
        Iterator<String> it = descending.iterator();
        // Expected order: null, "cherry", "banana", "apple"
        assertEquals(null, it.next(), "First element should be null (greatest)");
        assertEquals("cherry", it.next(), "Second element should be 'cherry'");
        assertEquals("banana", it.next(), "Third element should be 'banana'");
        assertEquals("apple", it.next(), "Fourth element should be 'apple'");
        assertFalse(it.hasNext(), "No more elements expected");
    }

    @Test
    void testDescendingSetIsIndependent() {
        NavigableSet<String> descending = sourceSet.descendingSet();
        // Modifying the descending set should affect the original set because it is a view.
        // Remove an element via the descending set.
        assertTrue(descending.remove("banana"));
        assertFalse(sourceSet.contains("banana"));
        assertEquals(3, sourceSet.size());
        // Add a new element via the descending set.
        assertTrue(descending.add("date"));
        assertTrue(sourceSet.contains("date"));
        assertEquals(4, sourceSet.size());
        // Verify ordering after modifications.
        Iterator<String> it = descending.iterator();
        // Expected order now: null, "date", "cherry", "apple"
        assertEquals(null, it.next());
        assertEquals("date", it.next());
        assertEquals("cherry", it.next());
        assertEquals("apple", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void testDescendingSetWithCustomComparator() {
        // Comparator that orders strings by length (null is considered length 0).
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        ConcurrentNavigableSetNullSafe<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        lengthSet.add("kiwi");
        lengthSet.add("apple");
        lengthSet.add("banana");
        lengthSet.add(null);
        // Descending view should reverse the length ordering.
        NavigableSet<String> descending = lengthSet.descendingSet();
        // Expected order: "banana" (6), "apple" (5), "kiwi" (4), null (0)
        Iterator<String> it = descending.iterator();
        assertEquals("banana", it.next());
        assertEquals("apple", it.next());
        assertEquals("kiwi", it.next());
        assertEquals(null, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void testDescendingSetNullBoundsBehaviour() {
        // The source set already contains null; verify subSet on the descending view.
        NavigableSet<String> descending = sourceSet.descendingSet();
        // Subset from null (inclusive) down to "banana" (inclusive) in descending order.
        // In descending view, the range is interpreted as [null, "banana"] where null is the highest.
        NavigableSet<String> sub = descending.subSet(null, true, "banana", true);
        // Expected elements: null, "cherry", "banana"
        assertEquals(3, sub.size());
        assertTrue(sub.contains(null));
        assertTrue(sub.contains("cherry"));
        assertTrue(sub.contains("banana"));
        assertFalse(sub.contains("apple"));
    }

    /**
     * Helper to instantiate the package‑private constructor via reflection.
     */
    @SuppressWarnings("unchecked")
    private <E> ConcurrentNavigableSetNullSafe<E> createWithInternalSet(NavigableSet<Object> internal, Comparator<? super E> comparator) throws Exception {
        Constructor<ConcurrentNavigableSetNullSafe> ctor = (Constructor<ConcurrentNavigableSetNullSafe>) ConcurrentNavigableSetNullSafe.class.getDeclaredConstructor(NavigableSet.class, Comparator.class);
        ctor.setAccessible(true);
        return ctor.newInstance(internal, comparator);
    }

    @Test
    void descendingSetOnEmptySet() throws Exception {
        // Empty source set
        ConcurrentNavigableSetNullSafe<Integer> empty = new ConcurrentNavigableSetNullSafe<>();
        NavigableSet<Integer> descending = empty.descendingSet();
        assertTrue(descending.isEmpty(), "Descending view of empty set should be empty");
        assertEquals(0, descending.size(), "Size must be 0");
        assertFalse(descending.iterator().hasNext(), "Iterator must have no elements");
        assertNull(descending.comparator(), "Comparator should be null (natural ordering)");
    }

    @Test
    void descendingSetOnSetWithNaturalOrdering() throws Exception {
        ConcurrentNavigableSetNullSafe<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        for (int i = 1; i <= 5; i++) {
            intSet.add(i);
        }
        NavigableSet<Integer> descending = intSet.descendingSet();
        // Verify reversed iteration order
        List<Integer> expected = Arrays.asList(5, 4, 3, 2, 1);
        List<Integer> actual = new ArrayList<>();
        descending.forEach(actual::add);
        assertEquals(expected, actual, "Iterator should yield elements in reverse natural order");
        // Verify size and comparator
        assertEquals(5, descending.size());
        assertNull(descending.comparator(), "Comparator should remain null for natural ordering");
        // Verify first() and last()
        assertEquals(5, descending.first(), "first() should return the highest element of original set");
        assertEquals(1, descending.last(), "last() should return the lowest element of original set");
    }

    @Test
    void descendingSetWithCustomComparatorPreservesInstance() throws Exception {
        Comparator<Integer> absComparator = Comparator.comparingInt(Math::abs);
        ConcurrentNavigableSetNullSafe<Integer> custom = new ConcurrentNavigableSetNullSafe<>(absComparator);
        custom.add(-10);
        custom.add(5);
        custom.add(-3);
        // sentinel handling
        custom.add(null);
        NavigableSet<Integer> descending = custom.descendingSet();
        // The comparator instance must be the same (not reversed)
        assertSame(absComparator, descending.comparator(), "Comparator instance should be preserved in descending view");
        // Iterator should follow reverse of comparator order (i.e., descending by absolute value)
        List<Integer> expected = Arrays.asList(-10, 5, -3, null);
        List<Integer> actual = new ArrayList<>();
        descending.forEach(actual::add);
        assertEquals(expected, actual);
    }

    @Test
    void descendingSetMutabilityAddAndRemove() throws Exception {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));
        NavigableSet<Integer> descending = set.descendingSet();
        // Add via descending view
        assertTrue(descending.add(6));
        assertTrue(set.contains(6));
        assertEquals(6, set.size());
        // Remove via descending view
        assertTrue(descending.remove(2));
        assertFalse(set.contains(2));
        assertEquals(5, set.size());
        // Verify ordering reflects the modifications
        List<Integer> expected = Arrays.asList(6, 5, 4, 3, 1);
        List<Integer> actual = new ArrayList<>(descending);
        assertEquals(expected, actual);
    }

    @Test
    void doubleDescendingReturnsOriginalOrdering() throws Exception {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));
        NavigableSet<Integer> descending = set.descendingSet();
        NavigableSet<Integer> doubleDesc = descending.descendingSet();
        // The double‑descending view should behave like the original set
        assertEquals(set.size(), doubleDesc.size());
        assertEquals(set.first(), doubleDesc.first());
        assertEquals(set.last(), doubleDesc.last());
        // Iterator order should be natural (1..5)
        List<Integer> expected = Arrays.asList(1, 2, 3, 4, 5);
        List<Integer> actual = new ArrayList<>(doubleDesc);
        assertEquals(expected, actual);
    }

    @Test
    void descendingSetReflectsAdditionsToOriginal() throws Exception {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3));
        NavigableSet<Integer> descending = set.descendingSet();
        // Add to original after descending view obtained
        set.add(10);
        // Descending view should now contain the new element as the first one
        assertEquals(10, descending.first());
        assertEquals(4, descending.size());
        List<Integer> expected = Arrays.asList(10, 3, 2, 1);
        assertEquals(expected, new ArrayList<>(descending));
    }

    @Test
    void descendingSetReflectsRemovalsFromOriginal() throws Exception {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3, 4));
        NavigableSet<Integer> descending = set.descendingSet();
        // Remove from original
        set.remove(3);
        // Descending view must no longer contain 3
        assertFalse(descending.contains(3));
        assertEquals(3, descending.size());
        List<Integer> expected = Arrays.asList(4, 2, 1);
        assertEquals(expected, new ArrayList<>(descending));
    }

    @Test
    void descendingSetAfterClearOnOriginal() throws Exception {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3));
        NavigableSet<Integer> descending = set.descendingSet();
        // Clear original set
        set.clear();
        assertTrue(set.isEmpty());
        assertTrue(descending.isEmpty());
        assertFalse(descending.iterator().hasNext());
    }

    @Test
    void comparatorPreservationInDescendingView() throws Exception {
        // any custom comparator
        Comparator<String> comp = Comparator.<String>naturalOrder().reversed();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(comp);
        set.addAll(Arrays.asList("a", "bb", "c"));
        NavigableSet<String> descending = set.descendingSet();
        // The comparator reference must be exactly the same instance
        assertSame(comp, descending.comparator(), "descendingSet().comparator() should return the original comparator instance");
    }

    @Test
    void classCastExceptionOnNonComparableElements() throws Exception {
        // No comparator supplied, but we add heterogeneous non‑Comparable objects.
        ConcurrentNavigableSetNullSafe<Object> mixed = new ConcurrentNavigableSetNullSafe<>();
        mixed.add(1);
        mixed.add("string");
        // The internal ConcurrentSkipListSet will attempt to compare during iteration.
        NavigableSet<Object> descending = mixed.descendingSet();
        assertThrows(ClassCastException.class, () -> descending.iterator().next(), "Iterating over a set with non‑Comparable heterogeneous elements should throw ClassCastException");
    }

    @Test
    void iteratorRemoveOnDescendingView() throws Exception {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3, 4));
        NavigableSet<Integer> descending = set.descendingSet();
        Iterator<Integer> it = descending.iterator();
        // Move to first element (which is 4)
        assertEquals(4, it.next());
        // remove 4 via iterator
        it.remove();
        // Verify removal reflected in both sets
        assertFalse(set.contains(4));
        assertFalse(descending.contains(4));
        assertEquals(3, set.size());
        assertEquals(3, descending.size());
        // Remaining order should be 3,2,1
        List<Integer> expected = Arrays.asList(3, 2, 1);
        assertEquals(expected, new ArrayList<>(descending));
    }

    @Test
    void largeDatasetConsistency() throws Exception {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        for (int i = 1; i <= 1000; i++) {
            set.add(i);
        }
        NavigableSet<Integer> descending = set.descendingSet();
        assertEquals(1000, descending.size());
        assertEquals(1000, descending.first());
        assertEquals(1, descending.last());
        // Verify first 5 elements of iterator to avoid iterating whole set in test output
        Iterator<Integer> it = descending.iterator();
        for (int expected = 1000; expected >= 996; expected--) {
            assertEquals(expected, it.next());
        }
    }

    @Test
    void descendingSetWithNullInternalSetThrowsNPE() throws Exception {
        // Construct an instance with a null internalSet via reflection.
        ConcurrentNavigableSetNullSafe<String> broken = createWithInternalSet(null, null);
        assertThrows(NullPointerException.class, broken::descendingSet, "Calling descendingSet() when internalSet is null should throw NullPointerException");
    }

    @Test
    void descendingSetWhenInternalSetDoesNotSupportDescending(@Mock NavigableSet<Object> mockSet) throws Exception {
        // Mock to throw UnsupportedOperationException on descendingSet()
        when(mockSet.descendingSet()).thenThrow(new UnsupportedOperationException("descending not supported"));
        ConcurrentNavigableSetNullSafe<String> wrapper = createWithInternalSet(mockSet, null);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, wrapper::descendingSet, "descendingSet() should propagate UnsupportedOperationException from internal set");
        assertEquals("descending not supported", ex.getMessage());
    }

    @Test
    void descendingSetWhenInternalSetReturnsNull(@Mock NavigableSet<Object> mockSet) throws Exception {
        // Mock to return null from descendingSet()
        when(mockSet.descendingSet()).thenReturn(null);
        ConcurrentNavigableSetNullSafe<String> wrapper = createWithInternalSet(mockSet, null);
        // The constructor of ConcurrentNavigableSetNullSafe will receive null and should throw NPE.
        assertThrows(NullPointerException.class, wrapper::descendingSet, "If internalSet.descendingSet() returns null, a NullPointerException should be thrown");
    }
}
