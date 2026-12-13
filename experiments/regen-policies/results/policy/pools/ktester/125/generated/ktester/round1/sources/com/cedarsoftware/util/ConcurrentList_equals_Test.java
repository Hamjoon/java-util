package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_equals_Test {

    /**
     * List used in most tests – created fresh before each test.
     */
    private ConcurrentList<Integer> concurrentList;

    /**
     * A plain {@link ArrayList} used for comparison in wrapper‑mode tests.
     */
    private List<Integer> backingList;

    /**
     * List that always returns false from {@code equals(Object)}.
     */
    private static class AlwaysFalseEqualsList<E> extends ArrayList<E> {

        AlwaysFalseEqualsList(Collection<? extends E> c) {
            super(c);
        }

        @Override
        public boolean equals(Object o) {
            return false;
        }
    }

    /**
     * List whose iterator throws a {@link RuntimeException} on first access.
     */
    private static class ThrowingList<E> extends AbstractList<E> {

        @Override
        public E get(int index) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int size() {
            return 3;
        }

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    return true;
                }

                @Override
                public E next() {
                    throw new RuntimeException("Intentional failure");
                }
            };
        }
    }

    /**
     * List that throws {@link ConcurrentModificationException} during iteration.
     */
    private static class CmeThrowingList<E> extends AbstractList<E> {

        private final List<E> delegate;

        CmeThrowingList(Collection<E> c) {
            this.delegate = new ArrayList<>(c);
        }

        @Override
        public E get(int index) {
            return delegate.get(index);
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                private int cursor = 0;

                @Override
                public boolean hasNext() {
                    return cursor < size();
                }

                @Override
                public E next() {
                    if (cursor == 0) {
                        // Simulate concurrent modification on first call.
                        delegate.remove(0);
                        throw new ConcurrentModificationException("Simulated CME");
                    }
                    return delegate.get(cursor++);
                }
            };
        }
    }

    /**
     * List that throws {@link IndexOutOfBoundsException} when its elements are accessed.
     */
    private static class IobThrowingList<E> extends AbstractList<E> {

        private final List<E> delegate;

        IobThrowingList(Collection<E> c) {
            this.delegate = new ArrayList<>(c);
        }

        @Override
        public E get(int index) {
            throw new IndexOutOfBoundsException("Simulated IOB");
        }

        @Override
        public int size() {
            return delegate.size();
        }
    }

    /**
     * List whose {@code equals} method throws {@link IllegalArgumentException}.
     */
    private static class IllegalArgumentEqualsList<E> extends ArrayList<E> {

        IllegalArgumentEqualsList(Collection<? extends E> c) {
            super(c);
        }

        @Override
        public boolean equals(Object o) {
            throw new IllegalArgumentException("equals is illegal");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a list with a known content order.
        concurrentList = new ConcurrentList<>();
        concurrentList.addAll(Arrays.asList(1, 2, 3, 4, 5));
        // Backing list for wrapper‑mode tests.
        backingList = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the template tidy.
        concurrentList = null;
        backingList = null;
    }

    private static Stream<Arguments> sameElementsDifferentListProviders() {
        List<String> arrayList = Arrays.asList("a", "b", "c");
        List<String> linkedList = new LinkedList<>(arrayList);
        List<String> syncList = Collections.synchronizedList(new ArrayList<>(arrayList));
        List<String> unmodList = Collections.unmodifiableList(new ArrayList<>(arrayList));
        return Stream.of(Arguments.of(arrayList), Arguments.of(linkedList), Arguments.of(syncList), Arguments.of(unmodList));
    }

    @Test
    void equalsSelf_returnsTrue() {
        assertTrue(concurrentList.equals(concurrentList), "A list must be equal to itself");
    }

    @Test
    void equalsAnotherConcurrentListWithSameElements_returnsTrue() {
        ConcurrentList<Integer> other = new ConcurrentList<>();
        other.addAll(Arrays.asList(1, 2, 3, 4, 5));
        assertTrue(concurrentList.equals(other), "Two ConcurrentList instances containing the same ordered elements should be equal");
    }

    @Test
    void equalsAnotherConcurrentListWithDifferentElements_returnsFalse() {
        ConcurrentList<Integer> other = new ConcurrentList<>();
        // different order
        other.addAll(Arrays.asList(5, 4, 3, 2, 1));
        assertFalse(concurrentList.equals(other), "Lists with the same elements but different order must not be equal");
    }

    @Test
    void equalsAnotherConcurrentListWithDifferentSize_returnsFalse() {
        ConcurrentList<Integer> other = new ConcurrentList<>();
        // fewer elements
        other.addAll(Arrays.asList(1, 2, 3));
        assertFalse(concurrentList.equals(other), "Lists of different sizes must not be equal");
    }

    @Test
    void equalsPlainArrayListWithSameElements_returnsTrue() {
        List<Integer> plain = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));
        assertTrue(concurrentList.equals(plain), "ConcurrentList should be equal to a plain List with the same ordered elements");
    }

    @Test
    void equalsPlainArrayListWithDifferentOrder_returnsFalse() {
        List<Integer> plain = new ArrayList<>(Arrays.asList(5, 4, 3, 2, 1));
        assertFalse(concurrentList.equals(plain), "Order matters – lists with same elements in different order must not be equal");
    }

    @Test
    void equalsPlainArrayListWithDifferentSize_returnsFalse() {
        List<Integer> plain = new ArrayList<>(Arrays.asList(1, 2, 3));
        assertFalse(concurrentList.equals(plain), "Different sized lists must not be equal");
    }

    @Test
    void wrapperModeEqualsBackingList_returnsTrue() {
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(backingList);
        assertTrue(wrapped.equals(backingList), "A ConcurrentList wrapping a list should be equal to that backing list when contents match");
    }

    @Test
    void wrapperModeEqualsDifferentList_returnsFalse() {
        // mutate backing list after wrapper creation
        backingList.add(99);
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(backingList);
        List<Integer> other = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));
        assertFalse(wrapped.equals(other), "After the backing list is mutated, the wrapper should no longer be equal to a list with the original contents");
    }

    @Test
    void equalsNull_returnsFalse() {
        assertFalse(concurrentList.equals(null), "A list must not be equal to null");
    }

    @Test
    void equalsDifferentType_returnsFalse() {
        String notAList = "I am not a list";
        assertFalse(concurrentList.equals(notAList), "A list must not be equal to an object of a different type");
    }

    @Test
    void emptyListsAreEqual() {
        ConcurrentList<String> empty1 = new ConcurrentList<>();
        ConcurrentList<String> empty2 = new ConcurrentList<>();
        assertTrue(empty1.equals(empty2), "Two empty ConcurrentLists must be equal");
        List<String> emptyArrayList = new ArrayList<>();
        assertTrue(empty1.equals(emptyArrayList), "Empty ConcurrentList must be equal to empty standard List");
    }

    @Test
    void equalityWithLinkedList() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b", "c"));
        List<String> linked = new LinkedList<>(Arrays.asList("a", "b", "c"));
        assertTrue(cl.equals(linked), "ConcurrentList should equal a LinkedList with same ordered elements");
    }

    @Test
    void equalityWithUnmodifiableList() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b", "c"));
        List<String> unmod = Collections.unmodifiableList(Arrays.asList("a", "b", "c"));
        assertTrue(cl.equals(unmod), "ConcurrentList should equal an unmodifiable List with same elements");
    }

    @Test
    void equalityWithNullElementsBothContainNulls() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList(null, "b", null));
        List<String> other = Arrays.asList(null, "b", null);
        assertTrue(cl.equals(other), "Lists containing nulls at same positions must be equal");
    }

    @Test
    void equalityWithNullElementsMismatch() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b", "c"));
        List<String> other = Arrays.asList(null, "b", "c");
        assertFalse(cl.equals(other), "A list without nulls must not equal a list that has nulls");
    }

    @Test
    void equalityWithSubListView() {
        List<String> source = new ArrayList<>(Arrays.asList("a", "b", "c", "d"));
        // ["b","c"]
        List<String> sub = source.subList(1, 3);
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("b", "c"));
        assertTrue(cl.equals(sub), "A subList view should be equal when contents match");
    }

    @Test
    void equalityWithSynchronizedList() {
        List<String> sync = Collections.synchronizedList(Arrays.asList("a", "b", "c"));
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b", "c"));
        assertTrue(cl.equals(sync), "Equality should be agnostic to synchronized wrappers");
    }

    @Test
    void duplicateElementsDifferentOrder_returnsFalse() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "a", "b"));
        List<String> other = Arrays.asList("a", "b", "a");
        assertFalse(cl.equals(other), "Lists with same multiset but different order must not be equal");
    }

    @Test
    void customListOverridesEqualsToAlwaysFalse() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b", "c"));
        List<String> custom = new AlwaysFalseEqualsList<>(Arrays.asList("a", "b", "c"));
        assertFalse(cl.equals(custom), "If the other List's equals always returns false, ConcurrentList.equals should also be false");
    }

    @Test
    void customListThrowsRuntimeExceptionDuringIteration() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("x", "y", "z"));
        List<String> throwing = new ThrowingList<>();
        assertThrows(RuntimeException.class, () -> cl.equals(throwing), "RuntimeException from the other List should propagate");
    }

    @Test
    void customListThrowsConcurrentModificationExceptionDuringIteration() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("x", "y", "z"));
        List<String> cmeList = new CmeThrowingList<>(Arrays.asList("x", "y", "z"));
        assertThrows(ConcurrentModificationException.class, () -> cl.equals(cmeList), "ConcurrentModificationException should propagate");
    }

    @Test
    void customListThrowsIndexOutOfBoundsExceptionDuringIteration() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b", "c"));
        List<String> iobList = new IobThrowingList<>(Arrays.asList("a", "b", "c"));
        assertThrows(IndexOutOfBoundsException.class, () -> cl.equals(iobList), "IndexOutOfBoundsException should propagate");
    }

    @Test
    void internalListIsNull_causesNullPointerException() throws Exception {
        // Create a ConcurrentList via reflection and set its private 'list' field to null.
        ConcurrentList<String> broken = new ConcurrentList<>();
        Field listField = ConcurrentList.class.getDeclaredField("list");
        listField.setAccessible(true);
        listField.set(broken, null);
        assertThrows(NullPointerException.class, () -> broken.equals(new Object()), "Calling equals when internal list is null should throw NPE");
    }

    @Test
    void otherListEqualsThrowsIllegalArgumentException() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b", "c"));
        List<String> illegal = new IllegalArgumentEqualsList<>(Arrays.asList("a", "b", "c"));
        assertThrows(IllegalArgumentException.class, () -> cl.equals(illegal), "IllegalArgumentException from the other List's equals should propagate");
    }

    @Test
    void mutationAfterEqualsCallDoesNotAffectResult() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b", "c"));
        ConcurrentList<String> other = new ConcurrentList<>();
        other.addAll(Arrays.asList("a", "b", "c"));
        // Capture result before mutation.
        boolean result = cl.equals(other);
        // Mutate 'other' after the equality check.
        other.add("d");
        assertTrue(result, "Result of equals must reflect the state at call time, not later mutations");
    }

    @ParameterizedTest(name = "ConcurrentList equals plain {0} with same elements")
    @MethodSource("sameElementsDifferentListProviders")
    void equalsVariousPlainListsWithSameElements_returnsTrue(List<String> other) {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b", "c"));
        assertTrue(cl.equals(other), "ConcurrentList should be equal to any List with same ordered elements");
    }
}