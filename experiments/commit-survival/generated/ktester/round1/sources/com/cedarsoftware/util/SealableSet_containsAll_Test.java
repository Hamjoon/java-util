package com.cedarsoftware.util;

import java.util.function.Supplier;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SealableSet_containsAll_Test {

    private SealableSet<Integer> set;

    private volatile boolean sealed = false;

    private Supplier<Boolean> sealedSupplier = () -> sealed;

    private SealableSet<Integer> intSet;

    private SealableSet<String> stringSet;

    /**
     * A minimal {@link Collection} implementation whose {@code iterator()}
     * throws a {@link RuntimeException} when invoked. Used to verify that
     * {@code SealableSet.containsAll} does not swallow iterator‑thrown exceptions.
     */
    private static class ThrowingCollection<E> implements Collection<E> {

        private final Collection<E> delegate;

        ThrowingCollection(Collection<E> delegate) {
            this.delegate = delegate;
        }

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    throw new RuntimeException("Iterator failure");
                }

                @Override
                public E next() {
                    throw new RuntimeException("Iterator failure");
                }
            };
        }

        // The remaining methods delegate to the wrapped collection – they are not used in the test.
        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return delegate.contains(o);
        }

        @Override
        public Object[] toArray() {
            return delegate.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return delegate.toArray(a);
        }

        @Override
        public boolean add(E e) {
            return delegate.add(e);
        }

        @Override
        public boolean remove(Object o) {
            return delegate.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return delegate.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return delegate.addAll(c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return delegate.removeAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return delegate.retainAll(c);
        }

        @Override
        public void clear() {
            delegate.clear();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Integer based set – used by most tests
        intSet = new SealableSet<>(sealedSupplier);
        intSet.add(10);
        intSet.add(20);
        intSet.add(null);
        // String based set – used by the “string” specific tests
        stringSet = new SealableSet<>(sealedSupplier);
        stringSet.add("a");
        stringSet.add("b");
        stringSet.add(null);
    }

    @AfterEach
    void teardownAfterEach() {
        intSet = null;
        stringSet = null;
    }

    /**
     * Provides test data for the basic {@code containsAll} contract.
     * The underlying set is {"a","b",null}.
     */
    private static Stream<Arguments> basicContainsAllProvider() {
        return Stream.of(// empty collection → true
        arguments(Collections.emptyList(), true, "empty collection should be contained"), // all present
        arguments(List.of("a", "b"), true, "all elements are present"), // missing element
        arguments(List.of("a", "c"), false, "collection contains an absent element"), // duplicate elements – still true
        arguments(List.of("a", "b", "b"), true, "duplicates must not affect the result"));
    }

    @Test
    void testContainsAll_AllElementsPresent() {
        // Set.of does not allow null, so we build the set manually
        Set<Integer> query = new HashSet<>(Arrays.asList(10, null));
        assertTrue(intSet.containsAll(query), "Set should contain all queried elements");
    }

    @Test
    void testContainsAll_SomeElementsMissing() {
        // 30 is not in the set
        Collection<Integer> query = Set.of(10, 30);
        assertFalse(intSet.containsAll(query), "Set should return false when any element is missing");
    }

    @Test
    void testContainsAll_EmptyCollection() {
        Collection<Integer> empty = Collections.emptySet();
        assertTrue(intSet.containsAll(empty), "Set must contain all elements of an empty collection");
    }

    @Test
    void testContainsAll_NullCollectionThrowsNPE() {
        assertThrows(NullPointerException.class, () -> intSet.containsAll(null), "containsAll(null) should throw NullPointerException per Set contract");
    }

    @Test
    void testContainsAll_WhenSealed() {
        // Seal the set – mutation is prohibited but read‑only operations must still work
        sealed = true;
        // Set.of does not allow null, build manually
        Set<Integer> query = new HashSet<>(Arrays.asList(20, null));
        assertTrue(intSet.containsAll(query), "containsAll must work correctly even when the set is sealed");
    }

    @Test
    void testContainsAll_CollectionWithDuplicates() {
        // Duplicates in the argument collection must not affect the result
        Collection<Integer> dupes = new HashSet<>();
        dupes.add(10);
        // duplicate
        dupes.add(10);
        dupes.add(null);
        assertTrue(intSet.containsAll(dupes), "Duplicates in the collection should be ignored");
    }

    @Test
    void testContainsAll_CollectionWithDifferentType() {
        // The collection can contain objects of a different generic type; Set.containsAll uses Object equality
        Collection<Object> mixed = new HashSet<>();
        mixed.add(10);
        mixed.add("string-not-in-set");
        mixed.add(null);
        assertFalse(intSet.containsAll(mixed), "containsAll should return false if any element (by equals) is missing");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("basicContainsAllProvider")
    void testContainsAll_BasicFunctionality(Collection<?> col, boolean expected, String description) {
        assertEquals(expected, stringSet.containsAll(col), description);
    }

    @Test
    void testContainsAll_CollectionWithNull_ElementPresent() {
        // Underlying set contains null, so result should be true
        Collection<Object> col = Collections.singletonList((Object) null);
        assertTrue(stringSet.containsAll(col), "null element should be reported as contained when set has null");
    }

    @Test
    void testContainsAll_CollectionWithNull_ElementAbsent() {
        // Create a set that does NOT contain null
        SealableSet<Object> noNullSet = new SealableSet<>(() -> false);
        noNullSet.add("a");
        noNullSet.add("b");
        Collection<Object> col = Collections.singletonList((Object) null);
        assertFalse(noNullSet.containsAll(col), "null element should cause false when set lacks null");
    }

    @Test
    void testContainsAll_TypeMismatchElements() {
        // Set holds Integers, collection holds Strings – should not match
        Collection<String> col = List.of("a", "b");
        assertFalse(intSet.containsAll(col), "different generic types should not match");
    }

    @Test
    void testContainsAll_LargerCollectionThanSet() {
        Collection<String> col = List.of("a", "b", "c", "d");
        assertFalse(stringSet.containsAll(col), "collection larger than set with extra elements must return false");
    }

    @Test
    void testContainsAll_EmptySetNonEmptyCollection() {
        SealableSet<Object> emptySet = new SealableSet<>(() -> false);
        Collection<String> col = List.of("x");
        assertFalse(emptySet.containsAll(col), "empty set cannot contain any non‑empty collection");
    }

    @Test
    void testContainsAll_DuplicateElementsDifferentIdentity() {
        // Underlying set has "a" and "b"
        Collection<String> col = List.of(new String("a"), new String("b"));
        assertTrue(stringSet.containsAll(col), "equals() should be used, not object identity");
    }

    @Test
    void testContainsAll_MixedPresentAndAbsent() {
        Collection<String> col = List.of("a", "z", "b");
        assertFalse(stringSet.containsAll(col), "any missing element must cause false");
    }

    @Test
    void testContainsAll_UnmodifiableCollection() {
        Collection<String> col = Collections.unmodifiableList(List.of("a", "b"));
        assertTrue(stringSet.containsAll(col), "unmodifiable collections must be supported");
    }

    @Test
    void testContainsAll_TreeSet_NullElementNotAllowed() throws Exception {
        // Build a SealableSet backed by a TreeSet<String>
        SealableSet<String> treeSet = new SealableSet<>(() -> false);
        setPrivateBackingSet(treeSet, new TreeSet<>(List.of("a", "b")));
        // Collection containing null – TreeSet.containsAll should throw NPE
        Collection<Object> col = Collections.singletonList((Object) null);
        assertThrows(NullPointerException.class, () -> treeSet.containsAll(col), "TreeSet does not permit null elements, should throw NPE");
    }

    @Test
    void testContainsAll_TreeSet_ClassCastException() throws Exception {
        // TreeSet<String> backing
        SealableSet<String> treeSet = new SealableSet<>(() -> false);
        setPrivateBackingSet(treeSet, new TreeSet<>(List.of("a", "b")));
        // Collection of Integers – should trigger ClassCastException inside TreeSet
        Collection<Integer> col = List.of(1, 2);
        assertThrows(ClassCastException.class, () -> treeSet.containsAll(col), "TreeSet should throw ClassCastException when comparing incompatible types");
    }

    @Test
    void testContainsAll_CollectionIteratorThrowsRuntimeException() {
        Collection<String> throwingCol = new ThrowingCollection<>(List.of("a", "b"));
        assertThrows(RuntimeException.class, () -> intSet.containsAll(throwingCol), "Exception from iterator must propagate");
    }

    /**
     * Uses reflection to replace the private {@code set} field of a {@link SealableSet}
     * with the provided backing set.
     *
     * @param sealableSet the instance whose backing set is to be replaced
     * @param backingSet  the new backing {@link Set}
     */
    @SuppressWarnings("unchecked")
    private static <T> void setPrivateBackingSet(SealableSet<T> sealableSet, Set<T> backingSet) throws Exception {
        Field field = SealableSet.class.getDeclaredField("set");
        field.setAccessible(true);
        field.set(sealableSet, backingSet);
    }
}
