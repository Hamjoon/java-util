package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_addAll_2_Test {

    /**
     * The list under test – created fresh for each test method.
     */
    private ConcurrentList<Integer> list;

    /**
     * Tests that the method propagates the expected exceptions for illegal indexes,
     * null collections, and underlying list failures.
     */
    @Nested
    @DisplayName("Exception handling")
    class ExceptionTests {

        @Test
        @DisplayName("Negative index throws IndexOutOfBoundsException")
        void testNegativeIndexException() {
            List<Integer> coll = Collections.singletonList(1);
            assertThrows(IndexOutOfBoundsException.class, () -> list.addAll(-5, coll), "Negative index should throw IndexOutOfBoundsException");
        }

        @Test
        @DisplayName("Index greater than size throws IndexOutOfBoundsException")
        void testIndexGreaterThanSizeException() {
            list.addAll(Arrays.asList(1, 2));
            List<Integer> coll = Collections.singletonList(3);
            assertThrows(IndexOutOfBoundsException.class, () -> list.addAll(10, coll), "Index greater than size should throw IndexOutOfBoundsException");
        }

        @Test
        @DisplayName("Null collection throws NullPointerException")
        void testNullCollectionException() {
            assertThrows(NullPointerException.class, () -> list.addAll(0, null), "Passing null collection should throw NullPointerException");
        }

        @Test
        @DisplayName("Underlying list throws UnsupportedOperationException")
        void testUnmodifiableUnderlyingList() throws Exception {
            // Create a ConcurrentList that wraps an unmodifiable list.
            List<Integer> backing = Collections.unmodifiableList(new ArrayList<>(Arrays.asList(1, 2, 3)));
            ConcurrentList<Integer> unmod = new ConcurrentList<>();
            // Use reflection to replace the private 'list' field.
            Field f = ConcurrentList.class.getDeclaredField("list");
            f.setAccessible(true);
            f.set(unmod, backing);
            assertThrows(UnsupportedOperationException.class, () -> unmod.addAll(1, Collections.singletonList(99)), "Adding to an unmodifiable underlying list should propagate UnsupportedOperationException");
        }

        @Test
        @DisplayName("Collection iterator throws RuntimeException")
        void testThrowingCollection() {
            // Custom collection whose iterator throws on next()
            Collection<Integer> throwing = new ThrowingCollection<>();
            assertThrows(RuntimeException.class, () -> list.addAll(0, throwing), "Exception from collection iterator should propagate");
        }
    }

    /**
     * A custom collection used to simulate a runtime exception during iteration.
     */
    private static class ThrowingCollection<E> implements Collection<E> {

        @Override
        public int size() {
            return 1;
        }

        @Override
        public boolean isEmpty() {
            return false;
        }

        @Override
        public boolean contains(Object o) {
            return false;
        }

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                private boolean first = true;

                @Override
                public boolean hasNext() {
                    return true;
                }

                @Override
                public E next() {
                    if (first) {
                        first = false;
                        throw new RuntimeException("Intentional iterator failure");
                    }
                    return null;
                }
            };
        }

        @Override
        public Object[] toArray() {
            return new Object[0];
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return a;
        }

        @Override
        public boolean add(E e) {
            return false;
        }

        @Override
        public boolean remove(Object o) {
            return false;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return false;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return false;
        }

        @Override
        public void clear() {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor – it creates an internal ArrayList.
        list = new ConcurrentList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no stray references survive between tests.
        list = null;
    }

    /**
     * Supplies successful insertion scenarios extracted from the JSON matrix.
     */
    private static Stream<Arguments> provideSuccessfulAddAll() {
        return Stream.of(// Normal operation – add to middle of list
        Arguments.of(1, Arrays.asList(2, 3), "Adds a non‑empty collection at a valid middle index"), // Normal operation – add to start of list
        Arguments.of(0, Collections.singletonList(9), "Adds a single element collection at index 0"), // Normal operation – add to end of list (append)
        Arguments.of(4, Collections.singletonList(5), "Adds at index equal to current size (append)"), // Edge case – collection containing null elements
        Arguments.of(1, Arrays.asList(null, 7), "Collection containing null elements is allowed"), // Normal operation – add large collection (100 elements)
        Arguments.of(0, generateLargeIntegerList(100), "Adds a large collection (100 elements) at index 0"), // Normal operation – addAll with self as collection
        Arguments.of(0, Collections.emptyList(), "Placeholder – will be replaced inside test"));
    }

    /**
     * Helper that creates a list of integers from 0 to {@code size-1}.
     */
    private static List<Integer> generateLargeIntegerList(int size) {
        List<Integer> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(i);
        }
        return list;
    }

    private static Stream<Arguments> provideUnsuccessfulAddAll() {
        return Stream.of(// Edge case – empty collection at middle index
        Arguments.of(1, Collections.emptyList(), "Empty collection at middle index"), // Edge case – empty collection at start index 0 (non‑empty list)
        Arguments.of(0, Collections.emptyList(), "Empty collection at start index 0"), // Edge case – empty collection on empty list
        Arguments.of(0, Collections.emptyList(), "Empty collection on empty list"));
    }

    @Test
    @DisplayName("addAll(int, Collection) – insert at start, middle and end")
    void testAddAllAtVariousPositions() {
        // initial list: [1, 5]
        list.addAll(Arrays.asList(1, 5));
        // insert at start
        list.addAll(0, Arrays.asList(-1, 0));
        assertEquals(Arrays.asList(-1, 0, 1, 5), list, "Insert at index 0 failed");
        // insert at middle (index 2 in the current list)
        list.addAll(2, Arrays.asList(2, 3, 4));
        assertEquals(Arrays.asList(-1, 0, 2, 3, 4, 1, 5), list, "Insert at middle index failed");
        // insert at end (current size is 7, we insert at index 7)
        list.addAll(7, Arrays.asList(6, 7));
        assertEquals(Arrays.asList(-1, 0, 2, 3, 4, 1, 5, 6, 7), list, "Insert at end index failed");
    }

    @Test
    @DisplayName("addAll(int, Collection) – inserting into an empty list")
    void testAddAllIntoEmptyList() {
        List<Integer> toAdd = Arrays.asList(10, 20, 30);
        list.addAll(0, toAdd);
        assertEquals(toAdd, list, "Adding collection to empty list at index 0 should succeed");
    }

    @Test
    @DisplayName("addAll(int, Collection) – index equal to size is allowed")
    void testAddAllAtSizeBoundary() {
        list.addAll(Arrays.asList(1, 2, 3));
        // size is 3, inserting at index 3 should behave like addAll(Collection)
        List<Integer> extra = Arrays.asList(4, 5);
        list.addAll(3, extra);
        assertEquals(Arrays.asList(1, 2, 3, 4, 5), list, "Inserting at index == size should append the collection");
    }

    @Test
    @DisplayName("addAll(int, Collection) – negative index throws IndexOutOfBoundsException")
    void testAddAllNegativeIndex() {
        List<Integer> toAdd = Collections.singletonList(99);
        assertThrows(IndexOutOfBoundsException.class, () -> list.addAll(-1, toAdd), "Negative index should result in IndexOutOfBoundsException");
    }

    @Test
    @DisplayName("addAll(int, Collection) – index greater than size throws IndexOutOfBoundsException")
    void testAddAllIndexGreaterThanSize() {
        list.addAll(Arrays.asList(1, 2));
        List<Integer> toAdd = Collections.singletonList(3);
        assertThrows(IndexOutOfBoundsException.class, () -> list.addAll(5, toAdd), "Index greater than size should result in IndexOutOfBoundsException");
    }

    @Test
    @DisplayName("addAll(int, Collection) – null collection throws NullPointerException")
    void testAddAllNullCollection() {
        assertThrows(NullPointerException.class, () -> list.addAll(0, null), "Passing null as the collection should throw NullPointerException");
    }

    @Test
    @DisplayName("addAll(int, Collection) – collection containing null elements is allowed")
    void testAddAllCollectionWithNullElements() {
        List<Integer> withNulls = Arrays.asList(1, null, 3);
        list.addAll(0, withNulls);
        assertEquals(withNulls, list, "Collection containing null elements should be added as‑is");
    }

    @Test
    @DisplayName("addAll(int, Collection) – concurrent modifications do not break insertion")
    void testAddAllConcurrentModification() throws InterruptedException {
        // Populate list with initial values
        list.addAll(Arrays.asList(0, 1, 2, 3, 4));
        // While one thread adds a collection at index 2, another thread adds a single element at the end.
        Thread inserter = new Thread(() -> list.addAll(2, Arrays.asList(100, 101)));
        Thread appender = new Thread(() -> list.add(999));
        inserter.start();
        appender.start();
        inserter.join();
        appender.join();
        // The final size should be original size (5) + 2 (from inserter) + 1 (from appender) = 8
        assertEquals(8, list.size(), "List size after concurrent modifications should be 8");
        // Verify that all expected elements are present (order of the two concurrent ops is not guaranteed)
        assertTrue(list.containsAll(Arrays.asList(0, 1, 2, 3, 4, 100, 101, 999)), "List should contain all elements added concurrently");
    }

    /**
     * Parameterized test for successful addAll calls where the underlying
     * {@link List#addAll(int, Collection)} returns {@code true}.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideSuccessfulAddAll")
    @DisplayName("addAll – successful insertions returning true")
    void testAddAllSuccessful(int index, Collection<Integer> toAdd, String description) {
        // arrange – start with a baseline list that matches the JSON expectations
        // size = 4
        list.addAll(Arrays.asList(0, 1, 2, 3));
        boolean result = list.addAll(index, toAdd);
        assertTrue(result, "addAll should return true for: " + description);
        // Verify that the elements are present at the expected position
        List<Integer> expected = new ArrayList<>(Arrays.asList(0, 1, 2, 3));
        expected.addAll(index, toAdd);
        assertEquals(expected, list, "List content mismatch for: " + description);
    }

    /**
     * Special test for the “self as collection” scenario because the collection
     * argument must be the same instance as the list under test.
     */
    @Test
    @DisplayName("addAll – using the same ConcurrentList instance as the collection")
    void testAddAllSelfCollection() {
        // Populate the list with some elements.
        list.addAll(Arrays.asList(1, 2, 3));
        // The collection argument is the list itself.
        boolean result = list.addAll(0, list);
        assertTrue(result, "addAll should return true when adding the list to itself");
        // Expected result: original elements duplicated in order.
        List<Integer> expected = Arrays.asList(1, 2, 3, 1, 2, 3);
        assertEquals(expected, list, "List content after self‑addAll is incorrect");
        assertEquals(6, list.size(), "Size should double after self‑addAll");
    }

    /**
     * Parameterized test for addAll calls that should return {@code false}
     * because the supplied collection is empty.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideUnsuccessfulAddAll")
    @DisplayName("addAll – empty collection returns false")
    void testAddAllEmptyCollection(int index, Collection<Integer> toAdd, String description) {
        // arrange – start with a non‑empty list to match the JSON expectations
        list.addAll(Arrays.asList(10, 20, 30));
        boolean result = list.addAll(index, toAdd);
        assertFalse(result, "addAll should return false for empty collection: " + description);
        // Ensure the list is unchanged.
        assertEquals(Arrays.asList(10, 20, 30), list, "List should remain unchanged when adding empty collection");
    }
}
