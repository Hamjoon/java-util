package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class CompactSet_containsAll_Test {

    private CompactSet<String> set;

    /**
     * Collection that throws {@link ConcurrentModificationException} during iteration.
     */
    private static class ConcurrentModifyingCollection<E> implements Collection<E> {

        private final List<E> backing = new ArrayList<>(Arrays.asList());

        ConcurrentModifyingCollection(E... elements) {
            backing.addAll(Arrays.asList(elements));
        }

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                private final Iterator<E> it = backing.iterator();

                private boolean first = true;

                @Override
                public boolean hasNext() {
                    // On first call we modify the backing list to provoke CME
                    if (first) {
                        first = false;
                        // structural change
                        backing.add(null);
                    }
                    return it.hasNext();
                }

                @Override
                public E next() {
                    return it.next();
                }
            };
        }

        // ----- Boiler‑plate delegations (only the methods used by containsAll are needed) -----
        @Override
        public int size() {
            return backing.size();
        }

        @Override
        public boolean isEmpty() {
            return backing.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return backing.contains(o);
        }

        @Override
        public Object[] toArray() {
            return backing.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return backing.toArray(a);
        }

        @Override
        public boolean add(E e) {
            return backing.add(e);
        }

        @Override
        public boolean remove(Object o) {
            return backing.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return backing.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return backing.addAll(c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return backing.removeAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return backing.retainAll(c);
        }

        @Override
        public void clear() {
            backing.clear();
        }
    }

    /**
     * Collection whose iterator throws a user‑defined exception.
     */
    private static class ExceptionThrowingCollection<E> implements Collection<E> {

        private final List<E> backing = new ArrayList<>(Arrays.asList());

        ExceptionThrowingCollection(E... elements) {
            backing.addAll(Arrays.asList(elements));
        }

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    throw new IllegalStateException("iterator failure");
                }

                @Override
                public E next() {
                    throw new IllegalStateException("iterator failure");
                }
            };
        }

        // ----- Boiler‑plate delegations (not used by containsAll) -----
        @Override
        public int size() {
            return backing.size();
        }

        @Override
        public boolean isEmpty() {
            return backing.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return backing.contains(o);
        }

        @Override
        public Object[] toArray() {
            return backing.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return backing.toArray(a);
        }

        @Override
        public boolean add(E e) {
            return backing.add(e);
        }

        @Override
        public boolean remove(Object o) {
            return backing.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return backing.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return backing.addAll(c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return backing.removeAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return backing.retainAll(c);
        }

        @Override
        public void clear() {
            backing.clear();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to avoid cross‑test contamination
        set = new CompactSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the set – not strictly required but mirrors typical cleanup pattern
        set.clear();
    }

    private static Stream<Arguments> basicPositiveCases() {
        // Set contains {1,2}
        CompactSet<Integer> cs = new CompactSet<>();
        // include null for the null‑case
        cs.addAll(Arrays.asList(1, 2, null));
        return Stream.of(Arguments.of(cs, Arrays.asList(1, 2), true, "All elements present"), Arguments.of(cs, Collections.emptyList(), true, "Empty collection"), Arguments.of(cs, Collections.singletonList(null), true, "Null element present"), Arguments.of(cs, Arrays.asList(1, 1, 2), true, "Duplicates in collection"));
    }

    private static Stream<Arguments> negativeCases() {
        CompactSet<Integer> cs = new CompactSet<>();
        cs.addAll(Arrays.asList(1, 2));
        return Stream.of(Arguments.of(cs, Arrays.asList(1, 4), false, "Element 4 missing"), Arguments.of(cs, Collections.singletonList(null), false, "Null not present"), Arguments.of(new CompactSet<Integer>(), Arrays.asList(1), false, "Empty set, non‑empty collection"));
    }

    private static Stream<Arguments> edgeCases() {
        CompactSet<Integer> cs = new CompactSet<>();
        cs.addAll(Arrays.asList(1, 2));
        return Stream.of(Arguments.of(cs, null, NullPointerException.class, "Null collection should NPE"));
    }

    private static Stream<Arguments> mixedPresence() {
        CompactSet<Integer> cs = new CompactSet<>();
        cs.addAll(Arrays.asList(1, 2));
        return Stream.of(Arguments.of(cs, Arrays.asList(1, 2, 3), false, "Element 3 missing"));
    }

    private static Stream<Arguments> selfReferenceCase() {
        CompactSet<Integer> cs = new CompactSet<>();
        cs.addAll(Arrays.asList(1, 2));
        return Stream.of(Arguments.of(cs, "self", true, "Collection is the set itself"));
    }

    private static Stream<Arguments> keySetViewCase() {
        CompactSet<Integer> cs = new CompactSet<>();
        cs.addAll(Arrays.asList(10, 20, 30));
        return Stream.of(Arguments.of(cs, "keySet", true, "Collection is internal keySet view"));
    }

    private static Stream<Arguments> typeMismatchCases() {
        CompactSet<Integer> cs = new CompactSet<>();
        cs.addAll(Arrays.asList(1, 2));
        return Stream.of(Arguments.of(cs, Arrays.asList(1, 2, 3.0), false, "Double 3.0 not equal to any Integer"), Arguments.of(cs, Arrays.asList(1, 2, 2.0), false, "Double 2.0 not equal to Integer 2"));
    }

    private static Stream<Arguments> duplicateNullsCase() {
        CompactSet<Integer> cs = new CompactSet<>();
        cs.addAll(Collections.singletonList(null));
        return Stream.of(Arguments.of(cs, Arrays.asList(null, null, null), true, "Multiple nulls in collection"));
    }

    private static Stream<Arguments> unmodifiableCollectionCases() {
        CompactSet<Integer> cs = new CompactSet<>();
        cs.addAll(Arrays.asList(1, 2, 3));
        return Stream.of(Arguments.of(cs, "unmodifiable[1,2]", true, "Unmodifiable collection positive"), Arguments.of(cs, "unmodifiable[1,4]", false, "Unmodifiable collection negative"));
    }

    private static Stream<Arguments> concurrentModificationCase() {
        CompactSet<Integer> cs = new CompactSet<>();
        cs.addAll(Arrays.asList(1, 2));
        return Stream.of(Arguments.of(cs, "concurrentModifying[1,2]", ConcurrentModificationException.class, "Concurrent modification during iteration"));
    }

    private static Stream<Arguments> iteratorExceptionCase() {
        CompactSet<Integer> cs = new CompactSet<>();
        cs.addAll(Arrays.asList(1, 2));
        return Stream.of(Arguments.of(cs, "exceptionThrowing[1,2]", IllegalStateException.class, "Iterator throws IllegalStateException"));
    }

    // ---------- Utility to parse a comma‑separated list of integers ----------
    private static List<Integer> parseIntegerList(String csv) {
        if (csv.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String[] parts = csv.split("\\s*,\\s*");
        List<Integer> list = new ArrayList<>(parts.length);
        for (String p : parts) {
            list.add(Integer.valueOf(p));
        }
        return list;
    }

    @Test
    void containsAll_EmptySetAndEmptyCollection_ReturnsTrue() {
        Collection<String> empty = Collections.emptyList();
        assertTrue(set.isEmpty(), "Set should be empty before the call");
        assertTrue(set.containsAll(empty), "Empty set must containAll an empty collection");
    }

    @Test
    void containsAll_EmptySetAndNonEmptyCollection_ReturnsFalse() {
        Collection<String> coll = Arrays.asList("a", "b");
        assertTrue(set.isEmpty(), "Set should be empty before the call");
        assertFalse(set.containsAll(coll), "Empty set cannot contain elements of a non‑empty collection");
    }

    @Test
    void containsAll_SubsetCollection_ReturnsTrue() {
        set.addAll(Arrays.asList("apple", "banana", "cherry"));
        Collection<String> subset = Arrays.asList("banana", "cherry");
        assertTrue(set.containsAll(subset), "Set should contain all elements of its subset");
    }

    @Test
    void containsAll_SupersetCollection_ReturnsFalse() {
        set.addAll(Arrays.asList("apple", "banana"));
        Collection<String> superset = Arrays.asList("apple", "banana", "date");
        assertFalse(set.containsAll(superset), "Set does not contain element 'date', should return false");
    }

    @Test
    void containsAll_CollectionWithNullWhenSetHasNoNull_ReturnsFalse() {
        set.addAll(Arrays.asList("x", "y"));
        Collection<String> withNull = Arrays.asList("x", null);
        assertFalse(set.containsAll(withNull), "Set does not contain null, should return false");
    }

    @Test
    void containsAll_CollectionWithNullWhenSetHasNull_ReturnsTrue() {
        set.addAll(Arrays.asList("x", null, "y"));
        Collection<String> withNull = Arrays.asList(null, "x");
        assertTrue(set.containsAll(withNull), "Set contains null and 'x', should return true");
    }

    @Test
    void containsAll_SameInstanceCollection_ReturnsTrue() {
        set.addAll(Arrays.asList("alpha", "beta"));
        // Passing the set itself as the collection argument
        assertTrue(set.containsAll(set), "A set must containAll itself");
    }

    @Test
    void containsAll_DifferentCollectionImplementations_ReturnsCorrectResult() {
        set.addAll(Arrays.asList("one", "two", "three"));
        // Using a HashSet as the argument
        Set<String> hashSetArg = new HashSet<>(Arrays.asList("two", "three"));
        assertTrue(set.containsAll(hashSetArg));
        // Using a LinkedList as the argument, with an element not present
        List<String> listArg = new LinkedList<>(Arrays.asList("two", "four"));
        assertFalse(set.containsAll(listArg));
    }

    /**
     * Returns the internal {@code CompactMap.keySet()} view via reflection.
     *
     * @param compactSet the set whose internal map keySet we need
     * @return the keySet view
     */
    @SuppressWarnings("unchecked")
    private static Set<Object> getInternalKeySet(CompactSet<?> compactSet) {
        try {
            Field mapField = CompactSet.class.getDeclaredField("map");
            mapField.setAccessible(true);
            Object map = mapField.get(compactSet);
            // CompactMap has a public keySet() method
            return (Set<Object>) map.getClass().getMethod("keySet").invoke(map);
        } catch (Exception e) {
            throw new RuntimeException("Unable to obtain internal keySet via reflection", e);
        }
    }

    // ---------- Parameterized test that dispatches based on the special markers ----------
    @ParameterizedTest(name = "{index} ⇒ {3}")
    @MethodSource({ "basicPositiveCases", "negativeCases", "edgeCases", "mixedPresence", "selfReferenceCase", "keySetViewCase", "typeMismatchCases", "duplicateNullsCase", "unmodifiableCollectionCases", "concurrentModificationCase", "iteratorExceptionCase" })
    void containsAll_Parameterized(CompactSet<Integer> testSet, Object collectionDescriptor, Object expectedResult, String description) {
        // Build the actual collection argument based on the descriptor
        Collection<?> collectionArg;
        switch(String.valueOf(collectionDescriptor)) {
            case "self":
                // The collection is the set itself (raw type cast is safe for the test)
                collectionArg = (Collection<?>) testSet;
                break;
            case "keySet":
                collectionArg = getInternalKeySet(testSet);
                break;
            default:
                if (collectionDescriptor instanceof String && ((String) collectionDescriptor).startsWith("unmodifiable[")) {
                    // Example: "unmodifiable[1,2]"
                    String inner = ((String) collectionDescriptor).replaceAll("^unmodifiable\\[|\\]$", "");
                    List<Integer> list = parseIntegerList(inner);
                    collectionArg = Collections.unmodifiableList(list);
                } else if (collectionDescriptor instanceof String && ((String) collectionDescriptor).startsWith("concurrentModifying[")) {
                    String inner = ((String) collectionDescriptor).replaceAll("^concurrentModifying\\[|\\]$", "");
                    List<Integer> elems = parseIntegerList(inner);
                    collectionArg = new ConcurrentModifyingCollection<>(elems.toArray(new Integer[0]));
                } else if (collectionDescriptor instanceof String && ((String) collectionDescriptor).startsWith("exceptionThrowing[")) {
                    String inner = ((String) collectionDescriptor).replaceAll("^exceptionThrowing\\[|\\]$", "");
                    List<Integer> elems = parseIntegerList(inner);
                    collectionArg = new ExceptionThrowingCollection<>(elems.toArray(new Integer[0]));
                } else {
                    // Normal List/Set supplied directly (could be null)
                    collectionArg = (Collection<?>) collectionDescriptor;
                }
        }
        // Execute and verify expectation
        if (expectedResult instanceof Class) {
            // Expect an exception
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expectedResult;
            assertThrows(exClass, () -> testSet.containsAll(collectionArg), "Expected exception " + exClass.getSimpleName() + " for case: " + description);
        } else {
            boolean expected = (Boolean) expectedResult;
            boolean actual = testSet.containsAll(collectionArg);
            assertEquals(expected, actual, "Incorrect result for case: " + description);
        }
    }
}