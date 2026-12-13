package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_containsAll_Test {

    /**
     * The list under test – a fresh instance for each test method.
     */
    private List<Integer> list;

    /**
     * Simple POJO with equality based on {@code id} only.
     */
    private static final class Person {

        private final int id;

        private final String name;

        Person(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Person) && ((Person) o).id == this.id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }

        @Override
        public String toString() {
            return "Person{id=" + id + ", name='" + name + "'}";
        }
    }

    /**
     * Iterable whose iterator throws a RuntimeException on the first call to {@code hasNext}.
     * Implemented as a {@link Collection} so it can be passed to {@code containsAll}.
     */
    private static final class ThrowingIterable implements Collection<Object> {

        @Override
        public Iterator<Object> iterator() {
            return new Iterator<Object>() {

                @Override
                public boolean hasNext() {
                    throw new RuntimeException("boom");
                }

                @Override
                public Object next() {
                    return null;
                }
            };
        }

        // The remaining methods are never used in this test; they can throw UnsupportedOperationException.
        @Override
        public int size() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isEmpty() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean contains(Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object[] toArray() {
            throw new UnsupportedOperationException();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean add(Object e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean remove(Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean addAll(Collection<? extends Object> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Collection whose {@code iterator()} method itself throws IllegalStateException.
     */
    private static final class IteratorCreationThrowingCollection implements Collection<Object> {

        @Override
        public Iterator<Object> iterator() {
            throw new IllegalStateException("cannot create iterator");
        }

        // The remaining methods are never used in this test; they can throw UnsupportedOperationException.
        @Override
        public int size() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isEmpty() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean contains(Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object[] toArray() {
            throw new UnsupportedOperationException();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean add(Object e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean remove(Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean addAll(Collection<? extends Object> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Collection whose iterator throws {@link ConcurrentModificationException} on the second {@code hasNext}.
     */
    private static final class ConcurrentModificationThrowingCollection implements Collection<Object> {

        @Override
        public Iterator<Object> iterator() {
            return new Iterator<Object>() {

                private int calls = 0;

                @Override
                public boolean hasNext() {
                    if (calls++ == 1) {
                        throw new ConcurrentModificationException("concurrent change");
                    }
                    return false;
                }

                @Override
                public Object next() {
                    return null;
                }
            };
        }

        // Stub out the rest
        @Override
        public int size() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isEmpty() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean contains(Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object[] toArray() {
            throw new UnsupportedOperationException();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean add(Object e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean remove(Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean addAll(Collection<? extends Object> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Collection whose iterator's {@code next()} throws NoSuchElementException after the first element.
     */
    private static final class NoSuchElementThrowingCollection implements Collection<Object> {

        @Override
        public Iterator<Object> iterator() {
            return new Iterator<Object>() {

                private boolean first = true;

                @Override
                public boolean hasNext() {
                    return true;
                }

                @Override
                public Object next() {
                    if (first) {
                        first = false;
                        return "first";
                    }
                    throw new NoSuchElementException("no more elements");
                }
            };
        }

        // Stub out the rest
        @Override
        public int size() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isEmpty() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean contains(Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object[] toArray() {
            throw new UnsupportedOperationException();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean add(Object e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean remove(Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean addAll(Collection<? extends Object> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Element whose {@code hashCode()} throws a RuntimeException.
     */
    private static final class BadElement {

        @Override
        public int hashCode() {
            throw new RuntimeException("bad hashCode");
        }

        @Override
        public boolean equals(Object o) {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a new ConcurrentList and populate it with a known set of elements.
        list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3, 4, 5));
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the reference is cleared – helps the GC and isolates tests.
        list = null;
    }

    /**
     * Provides arguments for the basic true/false scenarios.
     * Each argument consists of:
     * <ul>
     *   <li>the list content (as a {@code List<Object>})</li>
     *   <li>the collection to query (as a {@code Collection<?>})</li>
     *   <li>the expected boolean result</li>
     *   <li>a description for the assertion message</li>
     * </ul>
     */
    private static Stream<Arguments> basicScenariosProvider() {
        return Stream.of(// empty list, empty collection → true
        Arguments.of(Collections.emptyList(), Collections.emptyList(), true, "empty list & empty collection should return true"), // ["a","b","c"] list, ["a","b"] collection → true
        Arguments.of(Arrays.asList("a", "b", "c"), Arrays.asList("a", "b"), true, "subset collection should return true"), // ["a","b","c"] list, ["a","d"] collection → false
        Arguments.of(Arrays.asList("a", "b", "c"), Arrays.asList("a", "d"), false, "collection with missing element should return false"), // [null, "x"] list, [null] collection → true
        Arguments.of(Arrays.asList(null, "x"), Arrays.asList((Object) null), true, "null present in list should be detected"), // [null, "x"] list, [null, "y"] collection → false
        Arguments.of(Arrays.asList(null, "x"), Arrays.asList(null, "y"), false, "missing element 'y' should cause false"), // ["a","b"] list, ["a","a","b"] collection → true (duplicates ignored)
        Arguments.of(Arrays.asList("a", "b"), Arrays.asList("a", "a", "b"), true, "duplicates in collection must not affect result"));
    }

    @Test
    void containsAll_AllElementsPresent_ReturnsTrue() {
        Collection<Integer> query = Arrays.asList(2, 4, 5);
        assertTrue(list.containsAll(query), "containsAll should return true when every element of the collection is present");
    }

    @Test
    void containsAll_SomeElementsMissing_ReturnsFalse() {
        Collection<Integer> query = Arrays.asList(2, 6, 7);
        assertFalse(list.containsAll(query), "containsAll should return false when at least one element of the collection is missing");
    }

    @Test
    void containsAll_EmptyCollection_ReturnsTrue() {
        Collection<Integer> empty = Collections.emptyList();
        assertTrue(list.containsAll(empty), "containsAll should return true for an empty collection, regardless of list contents");
    }

    @Test
    void containsAll_EmptyListAndNonEmptyCollection_ReturnsFalse() {
        List<Integer> emptyList = new ConcurrentList<>();
        Collection<Integer> query = Arrays.asList(1, 2);
        assertFalse(emptyList.containsAll(query), "containsAll should return false when the list is empty but the collection is not");
    }

    @Test
    void containsAll_EmptyListAndEmptyCollection_ReturnsTrue() {
        List<Integer> emptyList = new ConcurrentList<>();
        Collection<Integer> empty = Collections.emptyList();
        assertTrue(emptyList.containsAll(empty), "containsAll should return true when both the list and the collection are empty");
    }

    @Test
    void containsAll_NullCollection_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> list.containsAll(null), "containsAll should throw NullPointerException when the supplied collection is null");
    }

    @Test
    void containsAll_DoesNotModifyList() {
        // capture current state
        List<Integer> snapshot = new ArrayList<>(list);
        Collection<Integer> query = Arrays.asList(1, 3);
        // call the method – result is irrelevant for this test
        list.containsAll(query);
        assertEquals(snapshot, list, "containsAll must not alter the contents or order of the list");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("basicScenariosProvider")
    void containsAll_BasicScenarios(List<Object> listContent, Collection<?> query, boolean expected, String description) {
        // local ConcurrentList for the specific element type
        ConcurrentList<Object> cl = new ConcurrentList<>();
        cl.addAll(listContent);
        assertEquals(expected, cl.containsAll(query), description);
    }

    @Test
    void containsAll_EmptyList_NonEmptyCollection_ReturnsFalse() {
        ConcurrentList<String> empty = new ConcurrentList<>();
        Collection<String> coll = Collections.singletonList("alpha");
        assertFalse(empty.containsAll(coll), "empty list cannot contain any non‑empty collection");
    }

    @Test
    void containsAll_EmptyList_CollectionWithNull_ReturnsFalse() {
        ConcurrentList<String> empty = new ConcurrentList<>();
        Collection<Object> coll = Collections.singletonList(null);
        assertFalse(empty.containsAll(coll), "empty list does not contain null");
    }

    @Test
    void containsAll_ListWithDuplicates_RequestsSingleElement() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("x", "x", "y"));
        assertTrue(cl.containsAll(Collections.singletonList("x")), "list containing duplicates should still report presence of the element");
    }

    @Test
    void containsAll_ListWithDuplicates_RequestsSubset() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("x", "x", "y"));
        assertTrue(cl.containsAll(Arrays.asList("x", "y")), "subset of distinct elements should return true");
    }

    @Test
    void containsAll_ListWithDuplicates_RequestsMissingElement() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("x", "x", "y"));
        assertFalse(cl.containsAll(Arrays.asList("x", "z")), "missing element 'z' should cause false");
    }

    @Test
    void containsAll_CollectionWithExtraDuplicates() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b"));
        Collection<String> coll = Arrays.asList("a", "a", "b", "b");
        assertTrue(cl.containsAll(coll), "duplicates in collection are ignored by HashSet.containsAll");
    }

    @Test
    void containsAll_CollectionWithExtraDuplicates_MissingElement() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b"));
        Collection<String> coll = Arrays.asList("a", "a", "c");
        assertFalse(cl.containsAll(coll), "missing element 'c' leads to false even with duplicates");
    }

    @Test
    void containsAll_TypeMismatchElements_ReturnsFalse() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("1", "2"));
        Collection<Integer> coll = Arrays.asList(1, 2);
        assertFalse(cl.containsAll(coll), "different runtime types should not be considered equal");
    }

    @Test
    void containsAll_MixedTypeCollection_ReturnsFalse() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("1", "2"));
        Collection<Object> coll = Arrays.asList("1", 2);
        assertFalse(cl.containsAll(coll), "mixed‑type collection should evaluate to false");
    }

    @Test
    void containsAll_ListWithoutNull_CollectionWithNull_ReturnsFalse() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b"));
        Collection<Object> coll = Collections.singletonList(null);
        assertFalse(cl.containsAll(coll), "null not present in list → false");
    }

    @Test
    void containsAll_ListWithoutNull_CollectionWithNullAndPresentElement_ReturnsFalse() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b"));
        Collection<Object> coll = Arrays.asList(null, "a");
        assertFalse(cl.containsAll(coll), "any missing element (null) makes the result false");
    }

    @Test
    void containsAll_CollectionIsASet_ReturnsTrue() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b", "c"));
        Set<String> set = new HashSet<>(Arrays.asList("a", "b"));
        assertTrue(cl.containsAll(set), "Set behaves like any other collection");
    }

    @Test
    void containsAll_CollectionIsASet_ReturnsFalse() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b", "c"));
        Set<String> set = new HashSet<>(Arrays.asList("a", "d"));
        assertFalse(cl.containsAll(set), "Set containing a missing element should return false");
    }

    @Test
    void containsAll_CustomObjectEquality_ReturnsTrue() {
        ConcurrentList<Person> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList(new Person(1, "John"), new Person(2, "Jane")));
        Collection<Person> query = Arrays.asList(new Person(1, "John"), new Person(2, "Jane"));
        assertTrue(cl.containsAll(query), "different Person instances with same ids should be considered equal");
    }

    @Test
    void containsAll_CustomObjectEquality_ReturnsFalse() {
        ConcurrentList<Person> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList(new Person(1, "John"), new Person(2, "Jane")));
        Collection<Person> query = Arrays.asList(new Person(1, "John"), new Person(3, "Mike"));
        assertFalse(cl.containsAll(query), "missing Person (id=3) should cause false");
    }

    @Test
    void containsAll_IteratorThrowsRuntimeException() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b"));
        ThrowingIterable bad = new ThrowingIterable();
        assertThrows(RuntimeException.class, () -> cl.containsAll(bad), "RuntimeException from iterator should propagate");
    }

    @Test
    void containsAll_IteratorCreationThrowsIllegalStateException() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b"));
        IteratorCreationThrowingCollection bad = new IteratorCreationThrowingCollection();
        assertThrows(IllegalStateException.class, () -> cl.containsAll(bad), "Exception during iterator creation must propagate");
    }

    @Test
    void containsAll_IteratorThrowsConcurrentModificationException() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b"));
        ConcurrentModificationThrowingCollection bad = new ConcurrentModificationThrowingCollection();
        assertThrows(ConcurrentModificationException.class, () -> cl.containsAll(bad), "ConcurrentModificationException should bubble up");
    }

    @Test
    void containsAll_IteratorThrowsNoSuchElementException() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b"));
        NoSuchElementThrowingCollection bad = new NoSuchElementThrowingCollection();
        assertThrows(NoSuchElementException.class, () -> cl.containsAll(bad), "NoSuchElementException from iterator.next() must propagate");
    }

    @Test
    void containsAll_ElementWithFaultyHashCode_ThrowsRuntimeException() {
        ConcurrentList<BadElement> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList(new BadElement()));
        Collection<BadElement> query = Collections.singletonList(new BadElement());
        assertThrows(RuntimeException.class, () -> cl.containsAll(query), "RuntimeException from element.hashCode() must propagate");
    }
}
