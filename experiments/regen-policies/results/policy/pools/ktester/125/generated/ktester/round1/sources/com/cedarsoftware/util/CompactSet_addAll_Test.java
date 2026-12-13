package com.cedarsoftware.util;

import java.util.*;
// import java.util.concurrent.ConcurrentModificationException;
import java.util.stream.Stream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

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
        @Override public int size() { return data.size(); }
        @Override public boolean isEmpty() { return data.isEmpty(); }
        @Override public boolean contains(Object o) { return data.contains(o); }
        @Override public Object[] toArray() { return data.toArray(); }
        @Override public <T> T[] toArray(T[] a) { return data.toArray(a); }
        @Override public boolean add(E e) { return data.add(e); }
        @Override public boolean remove(Object o) { return data.remove(o); }
        @Override public boolean containsAll(Collection<?> c) { return data.containsAll(c); }
        @Override public boolean addAll(Collection<? extends E> c) { return data.addAll(c); }
        @Override public boolean removeAll(Collection<?> c) { return data.removeAll(c); }
        @Override public boolean retainAll(Collection<?> c) { return data.retainAll(c); }
        @Override public void clear() { data.clear(); }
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
        @Override public int size() { return data.size(); }
        @Override public boolean isEmpty() { return data.isEmpty(); }
        @Override public boolean contains(Object o) { return data.contains(o); }
        @Override public Object[] toArray() { return data.toArray(); }
        @Override public <T> T[] toArray(T[] a) { return data.toArray(a); }
        @Override public boolean add(E e) { return data.add(e); }
        @Override public boolean remove(Object o) { return data.remove(o); }
        @Override public boolean containsAll(Collection<?> c) { return data.containsAll(c); }
        @Override public boolean addAll(Collection<? extends E> c) { return data.addAll(c); }
        @Override public boolean removeAll(Collection<?> c) { return data.removeAll(c); }
        @Override public boolean retainAll(Collection<?> c) { return data.retainAll(c); }
        @Override public void clear() { data.clear(); }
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
        @Override public int size() { return data.size(); }
        @Override public boolean isEmpty() { return data.isEmpty(); }
        @Override public boolean contains(Object o) { return data.contains(o); }
        @Override public Object[] toArray() { return data.toArray(); }
        @Override public <T> T[] toArray(T[] a) { return data.toArray(a); }
        @Override public boolean add(E e) { return data.add(e); }
        @Override public boolean remove(Object o) { return data.remove(o); }
        @Override public boolean containsAll(Collection<?> c) { return data.containsAll(c); }
        @Override public boolean addAll(Collection<? extends E> c) { return data.addAll(c); }
        @Override public boolean removeAll(Collection<?> c) { return data.removeAll(c); }
        @Override public boolean retainAll(Collection<?> c) { return data.retainAll(c); }
        @Override public void clear() { data.clear(); }
    }

    /**
     * Minimal builder that mirrors the original API but simply creates a plain CompactSet.
     */
    public static class Builder<E> {

        public Builder<E> caseSensitive(boolean ignored) { return this; }
        public Builder<E> sortedOrder() { return this; }
        public Builder<E> insertionOrder() { return this; }
        public Builder<E> compactSize(int ignored) { return this; }

        public CompactSet<E> build() {
            return new CompactSet<>();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        set = new CompactSet<>();
        source = new ArrayList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        set.clear();
    }

    /**
     * Provides arguments for the basic {@code addAll} scenarios.
     */
    private static Stream<Arguments> basicScenarios() {
        return Stream.of(
                Arguments.of("empty set, three distinct elements",
                        Collections.emptyList(),
                        Arrays.asList("a", "b", "c"),
                        true,
                        null),

                Arguments.of("duplicate first element, then new elements",
                        Collections.singletonList("x"),
                        Arrays.asList("x", "y", "z"),
                        true,
                        null),

                Arguments.of("all duplicates",
                        Collections.singletonList("p"),
                        Arrays.asList("p", "p", "p"),
                        false,
                        null),

                Arguments.of("empty collection",
                        Collections.emptyList(),
                        Collections.emptyList(),
                        false,
                        null),

                Arguments.of("null collection",
                        Collections.emptyList(),
                        null,
                        null,
                        NullPointerException.class),

                Arguments.of("collection with null element",
                        Collections.emptyList(),
                        Collections.singletonList(null),
                        true,
                        null)
        );
    }

    /**
     * Returns a new builder instance.
     */
    public static <E> Builder<E> builder() {
        return new Builder<>();
    }

    @Test
    @DisplayName("addAll adds all new elements and returns true")
    void testAddAllAddsNewElementsAndReturnsTrue() {
        source.addAll(Arrays.asList("alpha", "beta", "gamma"));
        boolean modified = set.addAll(source);
        Assertions.assertTrue(modified, "addAll should report modification when new elements are added");
        Assertions.assertEquals(3, set.size(), "Set should contain exactly three elements");
        Assertions.assertTrue(set.containsAll(source), "All source elements must be present in the set");
    }

    @Test
    @DisplayName("addAll with an empty collection returns false and does not modify the set")
    void testAddAllWithEmptyCollectionReturnsFalse() {
        boolean modified = set.addAll(source);
        Assertions.assertFalse(modified, "addAll should return false when the collection is empty");
        Assertions.assertTrue(set.isEmpty(), "Set must remain empty");
    }

    @Test
    @DisplayName("addAll where all elements already exist returns false and does not duplicate")
    void testAddAllAllExistingElementsReturnsFalse() {
        set.addAll(Arrays.asList("one", "two"));
        source.addAll(Arrays.asList("one", "two"));
        boolean modified = set.addAll(source);
        Assertions.assertFalse(modified, "addAll should return false when nothing new is added");
        Assertions.assertEquals(2, set.size(), "Set size must stay unchanged");
    }

    @Test
    @DisplayName("addAll with a mixture of existing and new elements adds only the new ones")
    void testAddAllWithMixedExistingAndNewElements() {
        set.add("existing");
        source.addAll(Arrays.asList("existing", "new1", "new2"));
        boolean modified = set.addAll(source);
        Assertions.assertTrue(modified, "addAll should return true because new elements are added");
        Assertions.assertEquals(3, set.size(), "Set should contain the original plus the two new elements");
        Assertions.assertTrue(set.containsAll(Arrays.asList("existing", "new1", "new2")));
    }

    @Test
    @DisplayName("addAll with a collection containing null throws NullPointerException")
    void testAddAllWithNullElementThrowsException() {
        source.addAll(Arrays.asList(null, "valid"));
        Assertions.assertThrows(NullPointerException.class,
                () -> set.addAll(source),
                "addAll should propagate NullPointerException when collection contains null");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicScenarios")
    @DisplayName("addAll – basic functionality and branch coverage")
    void testAddAllBasicScenarios(String description,
                                  List<String> prePopulate,
                                  Collection<String> toAdd,
                                  Boolean expectedResult,
                                  Class<? extends Throwable> expectedException) {
        prePopulate.forEach(set::add);
        if (expectedException != null) {
            Assertions.assertThrows(expectedException,
                    () -> set.addAll(toAdd),
                    () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
        } else {
            boolean modified = set.addAll(toAdd);
            Assertions.assertEquals(expectedResult, modified,
                    () -> "Unexpected return value for case: " + description);
        }
    }

    @Test
    @DisplayName("addAll – interleaved duplicates and new elements")
    void testAddAllInterleavedDuplicatesAndNewElements() {
        set.add("a");
        List<String> coll = Arrays.asList("b", "a", "c", "b");
        boolean modified = set.addAll(coll);
        Assertions.assertTrue(modified, "At least one new element (b,c) should cause modification");
        Assertions.assertEquals(3, set.size(), "Set should contain a, b, c");
        Assertions.assertTrue(set.containsAll(Arrays.asList("a", "b", "c")));
    }

    @Test
    @DisplayName("addAll – multiple nulls when null already present")
    void testAddAllMultipleNullsWhenNullAlreadyPresent() {
        set.add(null);
        List<String> coll = Arrays.asList(null, null);
        boolean modified = set.addAll(coll);
        Assertions.assertFalse(modified, "Adding duplicate nulls must not modify the set");
        Assertions.assertEquals(1, set.size(), "Only the original null should remain");
    }

    @Test
    @DisplayName("addAll – self‑add leading to ConcurrentModificationException")
    void testAddAllSelfAddThrowsCME() {
        set.addAll(Arrays.asList("one", "two", "three"));
        Assertions.assertThrows(ConcurrentModificationException.class,
                () -> set.addAll(set),
                "Adding the set to itself should trigger ConcurrentModificationException");
    }

    @Test
    @DisplayName("addAll – unmodifiable collection source")
    void testAddAllWithUnmodifiableSource() {
        List<String> unmodifiable = Collections.unmodifiableList(Arrays.asList("u", "v"));
        boolean modified = set.addAll(unmodifiable);
        Assertions.assertTrue(modified, "addAll should succeed with an unmodifiable source collection");
        Assertions.assertEquals(2, set.size());
        Assertions.assertTrue(set.containsAll(unmodifiable));
    }

    @Test
    @DisplayName("addAll – iterator throws RuntimeException on second next()")
    void testAddAllIteratorThrowsRuntimeException() {
        Collection<String> badColl = new ExceptionThrowingCollection<>(Arrays.asList("first", "second"));
        RuntimeException ex = Assertions.assertThrows(RuntimeException.class,
                () -> set.addAll(badColl),
                "RuntimeException from iterator.next() must propagate");
        Assertions.assertEquals("second element failure", ex.getMessage());
        Assertions.assertEquals(1, set.size());
        Assertions.assertTrue(set.contains("first"));
    }

    @Test
    @DisplayName("addAll – class cast exception from element type mismatch")
    void testAddAllClassCastException() {
        Collection raw = Arrays.asList("validString", 123);
        Assertions.assertThrows(ClassCastException.class,
                () -> set.addAll(raw),
                "Mismatched element type must cause ClassCastException");
    }

//     @Test
//     @DisplayName("addAll – unsupported add operation")
//     void testAddAllUnsupportedAddOperation() {
//         CompactSet<String> spySet = Mockito.spy(new CompactSet<>());
//         doThrow(new UnsupportedOperationException("add not supported"))
//                 .when(spySet).add(anyString());
//         Assertions.assertThrows(UnsupportedOperationException.class,
//                 () -> spySet.addAll(Arrays.asList("x", "y")),
//                 "addAll should propagate UnsupportedOperationException from add()");
//     }

    @Test
    @DisplayName("addAll – iterator.hasNext throws RuntimeException on second call")
    void testAddAllHasNextThrowsRuntimeException() {
        Collection<String> badColl = new HasNextExceptionCollection<>(Arrays.asList("first", "second"));
        RuntimeException ex = Assertions.assertThrows(RuntimeException.class,
                () -> set.addAll(badColl),
                "RuntimeException from iterator.hasNext() must propagate");
        Assertions.assertEquals("hasNext failure on second call", ex.getMessage());
        Assertions.assertTrue(set.isEmpty());
    }

    @Test
    @DisplayName("addAll – iterator throws AssertionError")
    void testAddAllIteratorThrowsAssertionError() {
        Collection<String> badColl = new ErrorThrowingCollection<>(Collections.singletonList("elem"));
        AssertionError err = Assertions.assertThrows(AssertionError.class,
                () -> set.addAll(badColl),
                "AssertionError from iterator.next() must propagate");
        Assertions.assertEquals("assertion failure in iterator", err.getMessage());
        Assertions.assertTrue(set.isEmpty());
    }
}