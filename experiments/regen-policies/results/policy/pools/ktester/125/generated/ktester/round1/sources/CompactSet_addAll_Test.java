package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.*;
import java.util.stream.Stream;
import java.util.ConcurrentModificationException;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.anyString;

@ExtendWith(MockitoExtension.class)
class CompactSet_addAll_Test {

    /**
     * The CompactSet instance used in the tests.
     */
    private CompactSet<String> set;

    /**
     * A reusable collection that can be populated per‑test.
     */
    private List<String> source;

    /**
     * A collection whose iterator throws a {@link RuntimeException} on the
     * second call to {@code next()}.
     */
    private static class ExceptionThrowingCollection<E> implements Collection<E> {

        private final List<E> data;

        ExceptionThrowingCollection(Collection<E> source) {
            this.data = new ArrayList<>(source);
        }

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                private final Iterator<E> it = data.iterator();

                private int count = 0;

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public E next() {
                    count++;
                    if (count == 2) {
                        throw new RuntimeException("second element failure");
                    }
                    return it.next();
                }
            };
        }

        // The remaining Collection methods delegate to the backing list.
        @Override
        public int size() {
            return data.size();
        }

        @Override
        public boolean isEmpty() {
            return data.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return data.contains(o);
        }

        @Override
        public Object[] toArray() {
            return data.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return data.toArray(a);
        }

        @Override
        public boolean add(E e) {
            return data.add(e);
        }

        @Override
        public boolean remove(Object o) {
            return data.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return data.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return data.addAll(c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return data.removeAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return data.retainAll(c);
        }

        @Override
        public void clear() {
            data.clear();
        }
    }

    /**
     * A collection whose iterator's {@code hasNext()} throws a {@link RuntimeException}
     * on the second invocation.
     */
    private static class HasNextExceptionCollection<E> implements Collection<E> {

        private final List<E> data;

        HasNextExceptionCollection(Collection<E> source) {
            this.data = new ArrayList<>(source);
        }

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                private final Iterator<E> it = data.iterator();

                private int callCount = 0;

                @Override
                public boolean hasNext() {
                    callCount++;
                    if (callCount == 2) {
                        throw new RuntimeException("hasNext failure on second call");
                    }
                    return it.hasNext();
                }

                @Override
                public E next() {
                    return it.next();
                }
            };
        }

        // Delegate other methods to the backing list.
        @Override
        public int size() {
            return data.size();
        }

        @Override
        public boolean isEmpty() {
            return data.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return data.contains(o);
        }

        @Override
        public Object[] toArray() {
            return data.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return data.toArray(a);
        }

        @Override
        public boolean add(E e) {
            return data.add(e);
        }

        @Override
        public boolean remove(Object o) {
            return data.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return data.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return data.addAll(c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return data.removeAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return data.retainAll(c);
        }

        @Override
        public void clear() {
            data.clear();
        }
    }

    /**
     * A collection whose iterator's {@code next()} throws an {@link AssertionError}.
     */
    private static class ErrorThrowingCollection<E> implements Collection<E> {

        private final List<E> data;

        ErrorThrowingCollection(Collection<E> source) {
            this.data = new ArrayList<>(source);
        }

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                private final Iterator<E> it = data.iterator();

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public E next() {
                    throw new AssertionError("assertion failure in iterator");
                }
            };
        }

        // Delegate other methods to the backing list.
        @Override
        public int size() {
            return data.size();
        }

        @Override
        public boolean isEmpty() {
            return data.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return data.contains(o);
        }

        @Override
        public Object[] toArray() {
            return data.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return data.toArray(a);
        }

        @Override
        public boolean add(E e) {
            return data.add(e);
        }

        @Override
        public boolean remove(Object o) {
            return data.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return data.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return data.addAll(c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return data.removeAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return data.retainAll(c);
        }

        @Override
        public void clear() {
            data.clear();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to guarantee isolation.
        set = new CompactSet<>();
        source = new ArrayList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to help the GC and to make sure no lingering state.
        set.clear();
    }

    /**
     * Provides arguments for the basic {@code addAll} scenarios.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>description – used only for readability in the test name</li>
     *   <li>pre‑populated elements in the target set</li>
     *   <li>the collection supplied to {@code addAll}</li>
     *   <li>the expected return value (or exception class)</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> basicScenarios() {
        return // 1. empty set + three distinct elements → true
        Stream.// 1. empty set + three distinct elements → true
        of(// 2. set already contains "x", collection ["x","y","z"] → true
        org.junit.jupiter.params.provider.Arguments.of("empty set, three distinct elements", Collections.emptyList(), Arrays.asList("a", "b", "c"), true, null), // 3. set already contains "p", collection ["p","p","p"] → false
        org.junit.jupiter.params.provider.Arguments.of("duplicate first element, then new elements", Collections.singletonList("x"), Arrays.asList("x", "y", "z"), true, null), // 4. empty collection → false
        org.junit.jupiter.params.provider.Arguments.of("all duplicates", Collections.singletonList("p"), Arrays.asList("p", "p", "p"), false, null), // 5. null collection → NullPointerException
        org.junit.jupiter.params.provider.Arguments.of("empty collection", Collections.emptyList(), Collections.emptyList(), false, null), // 6. collection containing a single null element → true
        org.junit.jupiter.params.provider.Arguments.of("null collection", Collections.emptyList(), null, null, NullPointerException.class), org.junit.jupiter.params.provider.Arguments.of("collection with null element", Collections.emptyList(), Collections.singletonList(null), true, null));
    }

    @Test
    @DisplayName("addAll adds all new elements and returns true")
    void testAddAllAddsNewElementsAndReturnsTrue() {
        // given
        source.add("alpha");
        source.add("beta");
        source.add("gamma");
        // when
        boolean modified = set.addAll(source);
        // then
        assertTrue(modified, "addAll should report modification when new elements are added");
        assertEquals(3, set.size(), "Set should contain exactly three elements");
        assertTrue(set.containsAll(source), "All source elements must be present in the set");
    }

    @Test
    @DisplayName("addAll with an empty collection returns false and does not modify the set")
    void testAddAllWithEmptyCollectionReturnsFalse() {
        // given: source is empty (default)
        // when
        boolean modified = set.addAll(source);
        // then
        assertFalse(modified, "addAll should return false when the collection is empty");
        assertTrue(set.isEmpty(), "Set must remain empty");
    }

    @Test
    @DisplayName("addAll where all elements already exist returns false and does not duplicate")
    void testAddAllAllExistingElementsReturnsFalse() {
        // given
        set.add("one");
        set.add("two");
        source.add("one");
        source.add("two");
        // when
        boolean modified = set.addAll(source);
        // then
        assertFalse(modified, "addAll should return false when nothing new is added");
        assertEquals(2, set.size(), "Set size must stay unchanged");
    }

    @Test
    @DisplayName("addAll with a mixture of existing and new elements adds only the new ones")
    void testAddAllWithMixedExistingAndNewElements() {
        // given
        set.add("existing");
        // duplicate
        source.add("existing");
        source.add("new1");
        source.add("new2");
        // when
        boolean modified = set.addAll(source);
        // then
        assertTrue(modified, "addAll should return true because new elements are added");
        assertEquals(3, set.size(), "Set should contain the original plus the two new elements");
        assertTrue(set.contains("existing"));
        assertTrue(set.contains("new1"));
        assertTrue(set.contains("new2"));
    }

    @Test
    @DisplayName("addAll with a collection containing null throws NullPointerException")
    void testAddAllWithNullElementThrowsException() {
        // given
        source.add(null);
        source.add("valid");
        // when / then
        assertThrows(NullPointerException.class, () -> set.addAll(source), "addAll should propagate NullPointerException when collection contains null");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicScenarios")
    @DisplayName("addAll – basic functionality and branch coverage")
    void testAddAllBasicScenarios(String description, List<String> prePopulate, Collection<String> toAdd, Boolean expectedResult, Class<? extends Throwable> expectedException) {
        // given – pre‑populate the set if required
        prePopulate.forEach(set::add);
        // when / then
        if (expectedException != null) {
            assertThrows(expectedException, () -> set.addAll(toAdd), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
        } else {
            boolean modified = set.addAll(toAdd);
            assertEquals(expectedResult, modified, () -> "Unexpected return value for case: " + description);
        }
    }

    @Test
    @DisplayName("addAll – interleaved duplicates and new elements")
    void testAddAllInterleavedDuplicatesAndNewElements() {
        // given: set initially contains "a"
        set.add("a");
        List<String> coll = Arrays.asList("b", "a", "c", "b");
        // when
        boolean modified = set.addAll(coll);
        // then
        assertTrue(modified, "At least one new element (b,c) should cause modification");
        assertEquals(3, set.size(), "Set should contain a, b, c");
        assertTrue(set.containsAll(Arrays.asList("a", "b", "c")));
    }

    @Test
    @DisplayName("addAll – multiple nulls when null already present")
    void testAddAllMultipleNullsWhenNullAlreadyPresent() {
        // given: set already contains null
        set.add(null);
        List<String> coll = Arrays.asList(null, null);
        // when
        boolean modified = set.addAll(coll);
        // then
        assertFalse(modified, "Adding duplicate nulls must not modify the set");
        assertEquals(1, set.size(), "Only the original null should remain");
    }

    @Test
    @DisplayName("addAll – self‑add leading to ConcurrentModificationException")
    void testAddAllSelfAddThrowsCME() {
        // given: populate the set with a few elements
        set.addAll(Arrays.asList("one", "two", "three"));
        // when / then
        assertThrows(ConcurrentModificationException.class, () -> set.addAll(set), "Adding the set to itself should trigger ConcurrentModificationException");
    }

    @Test
    @DisplayName("addAll – unmodifiable collection source")
    void testAddAllWithUnmodifiableSource() {
        // given: an unmodifiable list as source
        List<String> unmodifiable = Collections.unmodifiableList(Arrays.asList("u", "v"));
        // when
        boolean modified = set.addAll(unmodifiable);
        // then
        assertTrue(modified, "addAll should succeed with an unmodifiable source collection");
        assertEquals(2, set.size());
        assertTrue(set.containsAll(unmodifiable));
    }

    @Test
    @DisplayName("addAll – iterator throws RuntimeException on second next()")
    void testAddAllIteratorThrowsRuntimeException() {
        // given: a collection whose iterator throws RuntimeException on the second next()
        Collection<String> badColl = new ExceptionThrowingCollection<>(Arrays.asList("first", "second"));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> set.addAll(badColl), "RuntimeException from iterator.next() must propagate");
        assertEquals("second element failure", ex.getMessage());
        // Ensure that only the first element was added before the exception
        assertEquals(1, set.size());
        assertTrue(set.contains("first"));
    }

    @Test
    @DisplayName("addAll – class cast exception from element type mismatch")
    void testAddAllClassCastException() {
        // given: a raw collection containing a String and an Integer
        Collection raw = Arrays.asList("validString", 123);
        // when / then
        assertThrows(ClassCastException.class, () -> set.addAll(raw), "Mismatched element type must cause ClassCastException");
    }

    @Test
    @DisplayName("addAll – unsupported add operation")
    void testAddAllUnsupportedAddOperation() {
        // given: a spy that throws UnsupportedOperationException from add()
        CompactSet<String> spySet = Mockito.spy(new CompactSet<>());
        doThrow(new UnsupportedOperationException("add not supported")).when(spySet).add(anyString());
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> spySet.addAll(Arrays.asList("x", "y")), "addAll should propagate UnsupportedOperationException from add()");
    }

    @Test
    @DisplayName("addAll – iterator.hasNext throws RuntimeException on second call")
    void testAddAllHasNextThrowsRuntimeException() {
        // given: a collection whose iterator.hasNext() throws on the second call
        Collection<String> badColl = new HasNextExceptionCollection<>(Arrays.asList("first", "second"));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> set.addAll(badColl), "RuntimeException from iterator.hasNext() must propagate");
        assertEquals("hasNext failure on second call", ex.getMessage());
        // No elements should have been added because the exception occurs before the first add()
        assertTrue(set.isEmpty());
    }

    @Test
    @DisplayName("addAll – iterator throws AssertionError")
    void testAddAllIteratorThrowsAssertionError() {
        // given: a collection whose iterator.next() throws AssertionError
        Collection<String> badColl = new ErrorThrowingCollection<>(Collections.singletonList("elem"));
        // when / then
        AssertionError err = assertThrows(AssertionError.class, () -> set.addAll(badColl), "AssertionError from iterator.next() must propagate");
        assertEquals("assertion failure in iterator", err.getMessage());
        // No elements should be added
        assertTrue(set.isEmpty());
    }
}
