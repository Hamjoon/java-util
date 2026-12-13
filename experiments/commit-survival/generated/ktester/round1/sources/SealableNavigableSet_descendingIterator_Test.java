package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import java.lang.reflect.Field;
import java.util.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_descendingIterator_Test {

    /**
     * The set under test.
     */
    private SealableNavigableSet<Integer> set;

    /**
     * Mutable flag used by the supplier to indicate the sealed state.
     */
    private volatile boolean sealedState = false;

    /**
     * Supplier that returns the current sealed state.
     */
    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * The set under test – created fresh for each test.
     */
    private SealableNavigableSet<Integer> intSet;

    /**
     * Minimal constructor used only for the purpose of these tests.
     * The real library provides a constructor that accepts a {@link Supplier<Boolean>}
     * and creates an internal {@link TreeSet}.  If the production code differs,
     * adjust the reflection logic accordingly.
     */
    private static class SealableNavigableSet<E> extends com.cedarsoftware.util.SealableNavigableSet<E> {

        SealableNavigableSet(Supplier<Boolean> sealedSupplier) {
            super(sealedSupplier);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh set for each test.
        set = new SealableNavigableSet<>(sealedSupplier);
        // Populate with a deterministic collection (no nulls – easier to assert order).
        set.add(10);
        set.add(20);
        set.add(30);
        set.add(40);
        // By default we create a normal, unsealed set backed by a TreeSet.
        intSet = new SealableNavigableSet<>(sealedSupplier);
        intSet.add(10);
        intSet.add(20);
        intSet.add(30);
        intSet.add(40);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset state – helps the JVM GC and guarantees isolation between tests.
        set = null;
        sealedState = false;
        intSet = null;
        sealedState = false;
    }

    /**
     * Helper that locates the internal {@link NavigableSet} field inside the
     * {@link com.cedarsoftware.util.SealableNavigableSet} implementation.
     * The original source code names this field {@code navSet}, but some
     * library versions rename it (e.g., {@code set} or {@code delegate}).
     * This method walks the class hierarchy and returns the first field whose
     * type is assignable from {@link NavigableSet}.
     */
    private static Field findInternalNavSetField() {
        Class<?> cls = SealableNavigableSet.class;
        while (cls != null) {
            for (Field f : cls.getDeclaredFields()) {
                if (NavigableSet.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    return f;
                }
            }
            cls = cls.getSuperclass();
        }
        throw new IllegalStateException("No NavigableSet field found in SealableNavigableSet hierarchy");
    }

    @Test
    void descendingIteratorProvidesElementsInReverseOrder() {
        Iterator<Integer> it = set.descendingIterator();
        List<Integer> actual = new ArrayList<>();
        while (it.hasNext()) {
            actual.add(it.next());
        }
        // Expected reverse order of the elements added above.
        List<Integer> expected = List.of(40, 30, 20, 10);
        assertEquals(expected, actual, "descendingIterator should traverse elements in reverse order");
    }

    @Test
    void descendingIteratorHonorsSealStateOnRemoval() {
        Iterator<Integer> it = intSet.descendingIterator();
        // First element can be read regardless of seal state.
        assertDoesNotThrow(it::next);
        // Seal the set now.
        sealedState = true;
        // The iterator must still be able to read the next element.
        assertDoesNotThrow(it::next);
        // Removal must be prohibited while sealed.
        assertThrows(UnsupportedOperationException.class, it::remove, "Removal on a sealed iterator must throw UnsupportedOperationException");
    }

    @Test
    void descendingIteratorAllowsRemovalWhenUnsealed() {
        Iterator<Integer> it = intSet.descendingIterator();
        // Consume the first element (40).
        assertDoesNotThrow(it::next);
        // Unsealed – removal should succeed.
        assertDoesNotThrow(it::remove);
        // Verify that the element was removed from the underlying set.
        assertEquals(3, intSet.size(), "Set size should decrease after successful removal");
        assertFalse(intSet.contains(40), "The removed element (40) should no longer be present");
    }

    @Test
    void descendingIteratorOnEmptySetHasNoElements() {
        // Create an empty set – do not add any elements.
        SealableNavigableSet<Integer> empty = new SealableNavigableSet<>(sealedSupplier);
        Iterator<Integer> it = empty.descendingIterator();
        assertFalse(it.hasNext(), "Iterator on an empty set must report hasNext() == false");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator should throw NoSuchElementException");
    }

    @Test
    void descendingIteratorRemoveBeforeNextThrowsIllegalStateException() {
        Iterator<Integer> it = intSet.descendingIterator();
        // According to Iterator contract, remove() before next() must fail.
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() should throw IllegalStateException");
    }

    @Test
    void descendingIteratorRespectsCustomComparator() {
        // Comparator that orders strings by length (ascending).
        Comparator<String> lengthComparator = Comparator.comparingInt(String::length);
        // seal state irrelevant for this test.
        Supplier<Boolean> dummySupplier = () -> false;
        // Initialise the set with the custom comparator.
        SealableNavigableSet<String> stringSet = new SealableNavigableSet<>(dummySupplier);
        // Replace the backing NavigableSet with a TreeSet that uses our comparator.
        try {
            Field navSetField = findInternalNavSetField();
            NavigableSet<String> backing = new TreeSet<>(lengthComparator);
            navSetField.set(stringSet, backing);
        } catch (Exception e) {
            fail("Failed to inject custom comparator backing set: " + e);
        }
        // Populate the set.
        stringSet.add("a");
        stringSet.add("bb");
        stringSet.add("ccc");
        // Expected descending order = reverse of length‑ascending order.
        List<String> expected = List.of("ccc", "bb", "a");
        List<String> actual = new ArrayList<>();
        Iterator<String> it = stringSet.descendingIterator();
        while (it.hasNext()) {
            actual.add(it.next());
        }
        assertEquals(expected, actual, "descendingIterator must respect the set's comparator (reverse order)");
    }

    @Test
    void descendingIteratorThrowsNullPointerExceptionWhenNavSetIsNull() throws Exception {
        // Create a normal set then null‑out its internal NavigableSet field via reflection.
        SealableNavigableSet<Integer> broken = new SealableNavigableSet<>(sealedSupplier);
        Field navSetField = findInternalNavSetField();
        navSetField.set(broken, null);
        // The call should result in NPE when the method tries to delegate.
        assertThrows(NullPointerException.class, broken::descendingIterator, "If the internal navSet is null, descendingIterator() must throw NullPointerException");
    }

    @Test
    void descendingIteratorPropagatesUnsupportedOperationExceptionFromUnderlyingSet() throws Exception {
        // Mock a NavigableSet whose descendingIterator() throws UOE.
        @SuppressWarnings("unchecked")
        NavigableSet<Integer> mockNav = mock(NavigableSet.class);
        when(mockNav.descendingIterator()).thenThrow(new UnsupportedOperationException("mock"));
        // Build a SealableNavigableSet and inject the mock via reflection.
        SealableNavigableSet<Integer> wrapper = new SealableNavigableSet<>(sealedSupplier);
        Field navSetField = findInternalNavSetField();
        navSetField.set(wrapper, mockNav);
        // The exception should be propagated unchanged.
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, wrapper::descendingIterator, "UnsupportedOperationException from underlying set must be propagated");
        assertEquals("mock", ex.getMessage());
    }
}
