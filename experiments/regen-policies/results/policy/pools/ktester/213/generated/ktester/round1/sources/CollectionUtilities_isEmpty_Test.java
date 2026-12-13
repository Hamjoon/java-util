package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CollectionUtilities_isEmpty_Test {

    /**
     * A reusable empty {@link List}.
     */
    private List<String> emptyList;

    /**
     * A reusable non‑empty {@link List}.
     */
    private List<String> nonEmptyList;

    /**
     * A reusable empty {@link Set}.
     */
    private Set<Integer> emptySet;

    /**
     * A reusable non‑empty {@link Set}.
     */
    private Set<Integer> nonEmptySet;

    /**
     * A minimal {@link Collection} implementation that throws a predefined
     * unchecked exception when {@link #isEmpty()} is invoked.
     */
    private static final class ThrowingCollection<E> implements Collection<E> {

        private final Class<? extends RuntimeException> exceptionClass;

        ThrowingCollection(Class<? extends RuntimeException> exceptionClass) {
            this.exceptionClass = exceptionClass;
        }

        private RuntimeException createException() {
            try {
                return exceptionClass.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                // Should never happen for the test‑provided exception types.
                throw new IllegalStateException(e);
            }
        }

        @Override
        public boolean isEmpty() {
            throw createException();
        }

        // -----------------------------------------------------------------
        // The remaining methods are not used by isEmpty() and therefore
        // can be implemented as no‑ops or simple delegations.
        // -----------------------------------------------------------------
        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean contains(Object o) {
            return false;
        }

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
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
        emptyList = Collections.emptyList();
        nonEmptyList = new ArrayList<>();
        nonEmptyList.add("element");
        emptySet = Collections.emptySet();
        nonEmptySet = new LinkedHashSet<>();
        nonEmptySet.add(42);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        emptyList = null;
        nonEmptyList = null;
        emptySet = null;
        nonEmptySet = null;
    }

    /**
     * Supplies a mixture of empty and non‑empty collections together with the
     * expected boolean result of {@link CollectionUtilities#isEmpty(Collection)}.
     */
    private static Stream<Arguments> collectionProvider() {
        return Stream.of(// null reference
        Arguments.of(null, true), // Explicitly empty collections
        Arguments.of(new ArrayList<>(), true), Arguments.of(Arrays.asList(1, 2, 3), false), Arguments.of(new HashSet<>(Collections.singleton("item")), false), Arguments.of(new LinkedHashSet<>(), true), Arguments.of(Collections.emptyList(), true), Arguments.of(Collections.emptySet(), true), Arguments.of(Collections.unmodifiableCollection(new ArrayList<>()), true), Arguments.of(Collections.synchronizedCollection(new ArrayList<>()), true), Arguments.of(new ConcurrentLinkedQueue<>(), true), Arguments.of(new ConcurrentLinkedQueue<>(Collections.singleton("element")), false), Arguments.of(Collections.singletonList(null), false), Arguments.of(Arrays.asList(null, null), false), Arguments.of(Collections.singleton(new ArrayList<>()), false), Arguments.of(new HashMap<>().values(), true), Arguments.of(Map.of("k", "v").values(), false));
    }

    /**
     * Supplies the different exception types that {@code ThrowingCollection}
     * should propagate.
     */
    private static Stream<Arguments> throwingCollectionProvider() {
        return Stream.of(Arguments.of(NullPointerException.class), Arguments.of(UnsupportedOperationException.class), Arguments.of(IllegalStateException.class), Arguments.of(RuntimeException.class));
    }

    @Test
    void isEmpty_returnsTrueWhenCollectionIsNull() {
        assertTrue(CollectionUtilities.isEmpty(null), "isEmpty should return true for a null collection");
    }

    @Test
    void isEmpty_returnsTrueForEmptyList() {
        assertTrue(CollectionUtilities.isEmpty(emptyList), "isEmpty should return true for an empty List");
    }

    @Test
    void isEmpty_returnsTrueForEmptySet() {
        assertTrue(CollectionUtilities.isEmpty(emptySet), "isEmpty should return true for an empty Set");
    }

    @Test
    void isEmpty_returnsFalseForNonEmptyList() {
        assertFalse(CollectionUtilities.isEmpty(nonEmptyList), "isEmpty should return false for a List containing elements");
    }

    @Test
    void isEmpty_returnsFalseForNonEmptySet() {
        assertFalse(CollectionUtilities.isEmpty(nonEmptySet), "isEmpty should return false for a Set containing elements");
    }

    @Test
    void isEmpty_behaviourIsConsistentAcrossDifferentCollectionImplementations() {
        List<Integer> arrayList = new ArrayList<>();
        Set<String> hashSet = new LinkedHashSet<>();
        // Both are empty → true
        assertTrue(CollectionUtilities.isEmpty(arrayList));
        assertTrue(CollectionUtilities.isEmpty(hashSet));
        // Add an element to each → false
        arrayList.add(1);
        hashSet.add("a");
        assertFalse(CollectionUtilities.isEmpty(arrayList));
        assertFalse(CollectionUtilities.isEmpty(hashSet));
    }

    @ParameterizedTest(name = "[{index}] isEmpty should return {1} for collection: {0}")
    @MethodSource("collectionProvider")
    void isEmpty_variousCollections(Object collectionObj, boolean expected) {
        @SuppressWarnings("unchecked")
        Collection<?> collection = (Collection<?>) collectionObj;
        assertEquals(expected, CollectionUtilities.isEmpty(collection), () -> "Unexpected result for collection: " + collection);
    }

    @ParameterizedTest(name = "[{index}] isEmpty should propagate {0}")
    @MethodSource("throwingCollectionProvider")
    void isEmpty_propagatesExceptionFromCollection(Class<? extends RuntimeException> exClass) {
        Collection<?> throwing = new ThrowingCollection<>(exClass);
        RuntimeException thrown = assertThrows(exClass, () -> CollectionUtilities.isEmpty(throwing), "Expected isEmpty to propagate the " + exClass.getSimpleName());
        // No further assertions – the type check is sufficient.
    }
}
