package com.cedarsoftware.util;

import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Stream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_descendingSet_Test {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the wrapped set with a few known values.
        // The constructor used here creates an internal TreeSet.
        set = new SealableNavigableSet<>(sealedSupplier);
        set.add(10);
        set.add(20);
        set.add(30);
        set.add(40);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the sealed flag so each test starts with the same state
        sealedState = false;
    }

    private static Stream<Arguments> provideSetsForDescendingOrder() {
        return Stream.of(
                Arguments.of(new TreeSet<>(List.of(1, 2, 3, 4)), List.of(4, 3, 2, 1)),
                Arguments.of(new TreeSet<>(List.of(10, 30, 20)), List.of(30, 20, 10)),
                Arguments.of(new TreeSet<>(List.of()), List.of())
        );
    }

    @Test
    void testDescendingSetProvidesReversedOrder() {
        NavigableSet<Integer> descending = set.descendingSet();
        // Collect the elements via iterator – should be in descending order
        Iterator<Integer> it = descending.iterator();
        ArrayList<Integer> actual = new ArrayList<>();
        while (it.hasNext()) {
            actual.add(it.next());
        }
        // Expected descending order based on the elements added in setUp()
        ArrayList<Integer> expected = new ArrayList<>();
        expected.add(40);
        expected.add(30);
        expected.add(20);
        expected.add(10);
        assertEquals(expected, actual, "descendingSet should iterate in reverse order");
    }

    @Test
    void testDescendingSetModificationExceptionWhenSealed() {
        NavigableSet<Integer> descending = set.descendingSet();
        // Verify that read‑only operations work before sealing
        assertDoesNotThrow(() -> {
            Iterator<Integer> it = descending.iterator();
            // should succeed
            it.next();
        });
        // Seal the underlying set
        sealedState = true;
        // Adding or clearing must now throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> descending.add(5));
        assertThrows(UnsupportedOperationException.class, descending::clear);
    }

    @Test
    void testDoubleDescendingSetReturnsOriginalOrder() {
        NavigableSet<Integer> descending = set.descendingSet();
        NavigableSet<Integer> doubleDesc = descending.descendingSet();
        // The double‑descended set should present the same order as the original set
        Iterator<Integer> originalIt = set.iterator();
        Iterator<Integer> doubleDescIt = doubleDesc.iterator();
        while (originalIt.hasNext() && doubleDescIt.hasNext()) {
            assertEquals(originalIt.next(), doubleDescIt.next(),
                    "double descending set should match original ordering");
        }
        assertFalse(originalIt.hasNext(), "original set should be exhausted");
        assertFalse(doubleDescIt.hasNext(), "double descending set should be exhausted");
    }

    @Test
    void testDescendingSetIsInstanceOfSealableNavigableSet() {
        NavigableSet<Integer> descending = set.descendingSet();
        assertTrue(descending instanceof SealableNavigableSet,
                "descendingSet() must return a SealableNavigableSet instance");
    }

    @Test
    void testAddOnDescendingSetThrowsWhenSealed() {
        // sealedSupplier that always returns true
        Supplier<Boolean> alwaysSealed = () -> true;
        SealableNavigableSet<Integer> sealedSet = new SealableNavigableSet<>(new TreeSet<>(), alwaysSealed);
        sealedSet.add(1);
        sealedSet.add(2);
        sealedSet.add(3);
        NavigableSet<Integer> descending = sealedSet.descendingSet();
        assertThrows(IllegalStateException.class, () -> descending.add(99),
                "add on a sealed descending view must throw IllegalStateException");
    }

    @Test
    void testAddOnDescendingSetSucceedsWhenUnsealed() {
        Supplier<Boolean> neverSealed = () -> false;
        SealableNavigableSet<Integer> unsealedSet = new SealableNavigableSet<>(new TreeSet<>(), neverSealed);
        unsealedSet.add(1);
        unsealedSet.add(2);
        unsealedSet.add(3);
        NavigableSet<Integer> descending = unsealedSet.descendingSet();
        assertTrue(descending.add(99), "add should succeed when not sealed");
        assertTrue(descending.contains(99), "new element must be visible in descending view");
        assertTrue(unsealedSet.contains(99), "new element must be added to the original backing set");
    }

    @Test
    void testRemoveOnDescendingSetThrowsWhenSealed() {
        Supplier<Boolean> alwaysSealed = () -> true;
        SealableNavigableSet<Integer> sealedSet = new SealableNavigableSet<>(new TreeSet<>(), alwaysSealed);
        sealedSet.addAll(List.of(1, 2, 3));
        NavigableSet<Integer> descending = sealedSet.descendingSet();
        assertThrows(IllegalStateException.class, () -> descending.remove(2),
                "remove on a sealed descending view must throw IllegalStateException");
    }

    @Test
    void testRemoveOnDescendingSetSucceedsWhenUnsealed() {
        Supplier<Boolean> neverSealed = () -> false;
        SealableNavigableSet<Integer> unsealedSet = new SealableNavigableSet<>(new TreeSet<>(), neverSealed);
        unsealedSet.addAll(List.of(1, 2, 3));
        NavigableSet<Integer> descending = unsealedSet.descendingSet();
        assertTrue(descending.remove(2), "remove should succeed when not sealed");
        assertFalse(descending.contains(2), "element must disappear from descending view");
        assertFalse(unsealedSet.contains(2), "element must disappear from original set");
    }

    @Test
    void testDescendingSetOfEmptyBackingSetIsEmpty() {
        SealableNavigableSet<Integer> empty = new SealableNavigableSet<>(new TreeSet<>(), sealedSupplier);
        NavigableSet<Integer> descending = empty.descendingSet();
        assertEquals(0, descending.size(), "descending view of empty set must be empty");
        assertFalse(descending.iterator().hasNext(),
                "iterator of empty descending view must have no elements");
    }

    @Test
    void testDescendingSetHandlesNullWhenComparatorAllowsIt() {
        // Comparator that orders null before non‑null values
        Comparator<Integer> nullFriendly = Comparator.nullsFirst(Integer::compareTo);
        TreeSet<Integer> backing = new TreeSet<>(nullFriendly);
        backing.add(null);
        backing.add(1);
        SealableNavigableSet<Integer> setWithNull = new SealableNavigableSet<>(backing, sealedSupplier);
        NavigableSet<Integer> descending = setWithNull.descendingSet();
        List<Integer> actual = new ArrayList<>();
        descending.forEach(actual::add);
        List<Integer> expected = List.of(1, null);
        assertEquals(expected, actual, "descending view must preserve null ordering");
    }

    @Test
    void testComparatorReversedForNaturalOrderBackingSet() {
        TreeSet<Integer> natural = new TreeSet<>();
        natural.addAll(List.of(1, 2, 3, 4));
        SealableNavigableSet<Integer> wrapper = new SealableNavigableSet<>(natural, sealedSupplier);
        NavigableSet<Integer> descending = wrapper.descendingSet();
        Comparator<? super Integer> comp = descending.comparator();
        assertNotNull(comp, "Comparator of descending view should be non‑null for natural ordering");
        // In reversed order, compare(1,2) must be > 0
        assertTrue(comp.compare(1, 2) > 0, "Comparator must impose reverse of natural order");
    }

    @Test
    void testComparatorBecomesNullWhenBackingUsesReverseOrder() {
        TreeSet<Integer> reverse = new TreeSet<>(Comparator.reverseOrder());
        reverse.addAll(List.of(1, 2, 3, 4));
        SealableNavigableSet<Integer> wrapper = new SealableNavigableSet<>(reverse, sealedSupplier);
        NavigableSet<Integer> descending = wrapper.descendingSet();
        // According to TreeSet semantics, a descending view of a reverse‑ordered set uses natural ordering,
        // therefore its comparator is null.
        assertNull(descending.comparator(),
                "Comparator of descending view should be null when backing set already uses reverse order");
    }

    @Test
    void testDescendingSetIsDistinctInstance() {
        NavigableSet<Integer> descending = set.descendingSet();
        assertNotSame(set, descending, "descendingSet() must return a distinct instance");
    }

    @Test
    void testRemoveOnDescendingSetPropagatesToOriginalWhenUnsealed() {
        Supplier<Boolean> neverSealed = () -> false;
        SealableNavigableSet<Integer> unsealedSet = new SealableNavigableSet<>(new TreeSet<>(), neverSealed);
        unsealedSet.addAll(List.of(1, 2, 3));
        NavigableSet<Integer> descending = unsealedSet.descendingSet();
        assertTrue(descending.remove(2), "remove should succeed on unsealed descending view");
        assertFalse(unsealedSet.contains(2), "original set must reflect removal");
    }

    @Test
    void testIteratorRemoveWorksWhenUnsealed() {
        Supplier<Boolean> neverSealed = () -> false;
        SealableNavigableSet<Integer> unsealedSet = new SealableNavigableSet<>(new TreeSet<>(), neverSealed);
        unsealedSet.addAll(List.of(1, 2, 3));
        NavigableSet<Integer> descending = unsealedSet.descendingSet();
        Iterator<Integer> it = descending.iterator();
        assertTrue(it.hasNext());
        // should be 3
        Integer next = it.next();
        assertEquals(3, next);
        // should succeed
        it.remove();
        assertFalse(descending.contains(3),
                "element removed via iterator must disappear from descending view");
        assertFalse(unsealedSet.contains(3),
                "element removed via iterator must disappear from original set");
    }

    @Test
    void testIteratorRemoveThrowsWhenSealed() {
        Supplier<Boolean> alwaysSealed = () -> true;
        SealableNavigableSet<Integer> sealedSet = new SealableNavigableSet<>(new TreeSet<>(), alwaysSealed);
        sealedSet.addAll(List.of(1, 2, 3));
        NavigableSet<Integer> descending = sealedSet.descendingSet();
        Iterator<Integer> it = descending.iterator();
        assertTrue(it.hasNext());
        // advance to first element
        it.next();
        assertThrows(IllegalStateException.class, it::remove,
                "Iterator.remove() must throw IllegalStateException when set is sealed");
    }

    @Test
    void testDescendingViewOfSubsetIsReversedSubset() {
        TreeSet<Integer> backing = new TreeSet<>(List.of(1, 2, 3, 4, 5));
        SealableNavigableSet<Integer> wrapper = new SealableNavigableSet<>(backing, sealedSupplier);
        // [2,3,4]
        NavigableSet<Integer> subset = wrapper.subSet(2, true, 5, false);
        NavigableSet<Integer> descendingSubset = subset.descendingSet();
        List<Integer> actual = new ArrayList<>();
        descendingSubset.forEach(actual::add);
        List<Integer> expected = List.of(4, 3, 2);
        assertEquals(expected, actual, "descending view of subset must reverse its elements");
    }

    @Test
    void testComparatorRestoredAfterDoubleDescending() {
        // Backing set with a reverse‑order comparator
        TreeSet<Integer> reverse = new TreeSet<>(Comparator.reverseOrder());
        reverse.addAll(List.of(1, 2, 3, 4));
        SealableNavigableSet<Integer> wrapper = new SealableNavigableSet<>(reverse, sealedSupplier);
        // now natural order (comparator null)
        NavigableSet<Integer> desc = wrapper.descendingSet();
        // should restore reverse order
        NavigableSet<Integer> doubleDesc = desc.descendingSet();
        Comparator<? super Integer> doubleDescComp = doubleDesc.comparator();
        // For a TreeSet with reverseOrder, the double‑descended view ends up using the original reverse comparator.
        // The comparator may be null (meaning natural) or the same instance depending on TreeSet implementation.
        // We assert logical equivalence by checking ordering behavior.
        assertEquals(0, doubleDescComp.compare(2, 2), "Comparator must be functional");
        assertTrue(doubleDescComp.compare(2, 1) < 0,
                "Double‑descended comparator should order as original reverse order");
    }

    @Test
    void testDescendingSetThrowsWhenBackingSetIsNull() {
        // Create instance with a null backing NavigableSet.
        SealableNavigableSet<Integer> broken = new SealableNavigableSet<>((NavigableSet<Integer>) null, sealedSupplier);
        assertThrows(NullPointerException.class, broken::descendingSet,
                "descendingSet() must throw NPE when the underlying navSet is null");
    }

    @Test
    void testMutatingOperationThrowsWhenSupplierIsNull() {
        // Valid backing set but null sealedSupplier.
        SealableNavigableSet<Integer> setWithNullSupplier = new SealableNavigableSet<>(new TreeSet<>(), null);
        NavigableSet<Integer> descending = setWithNullSupplier.descendingSet();
        // descendingSet() itself succeeds because it only delegates to navSet.
        // Any mutating operation should now hit a NPE when the implementation tries to invoke the supplier.
        assertThrows(NullPointerException.class, () -> descending.add(10),
                "Mutating operation must throw NPE when sealedSupplier is null");
    }

    // Example of a parameterized test for basic descending order with different data sets.
    @ParameterizedTest
    @MethodSource("provideSetsForDescendingOrder")
    void testParameterizedDescendingOrder(NavigableSet<Integer> source, List<Integer> expectedDesc) {
        SealableNavigableSet<Integer> wrapper = new SealableNavigableSet<>(source, sealedSupplier);
        NavigableSet<Integer> descending = wrapper.descendingSet();
        List<Integer> actual = new ArrayList<>();
        descending.forEach(actual::add);
        assertEquals(expectedDesc, actual);
    }
}