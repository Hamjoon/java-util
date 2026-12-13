package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CollectionUtilities_size_Test {

    static Stream<Arguments> emptyCollectionsProvider() {
        return Stream.of(Arguments.of(new ArrayList<>(), "new ArrayList<>()"), Arguments.of(Collections.emptySet(), "Collections.emptySet()"), Arguments.of(new LinkedHashSet<>(), "new LinkedHashSet<>()"));
    }

    static Stream<Arguments> nonEmptyCollectionsProvider() {
        return Stream.of(Arguments.of(Arrays.asList(1, 2, 3), 3, "Arrays.asList(1,2,3)"), Arguments.of(new HashSet<>(Arrays.asList("a", "b", "a")), 2, "new HashSet<>(Arrays.asList(\"a\",\"b\",\"a\"))"), Arguments.of(Collections.unmodifiableList(Arrays.asList("x", "y")), 2, "Collections.unmodifiableList(Arrays.asList(\"x\",\"y\"))"));
    }

    static Stream<Arguments> nullElementCollectionsProvider() {
        return Stream.of(Arguments.of(Arrays.asList(null, null, null), 3, "Arrays.asList(null, null, null)"), Arguments.of(new ArrayList<>(Arrays.asList(1, null, 2, null)), 4, "new ArrayList<>(Arrays.asList(1,null,2,null))"));
    }

    @Test
    @DisplayName("size(null) should return 0")
    void size_nullCollection_returnsZero() {
        // Given
        Collection<?> col = null;
        // When
        int result = CollectionUtilities.size(col);
        // Then
        assertEquals(0, result, "Expected size to be 0 for a null collection");
    }

    @Test
    @DisplayName("size(empty collection) should return 0")
    void size_emptyCollection_returnsZero() {
        // Given
        Collection<String> emptyList = Collections.emptyList();
        Collection<Integer> emptySet = Collections.emptySet();
        // When
        int listSize = CollectionUtilities.size(emptyList);
        int setSize = CollectionUtilities.size(emptySet);
        // Then
        assertAll(() -> assertEquals(0, listSize, "Empty list should have size 0"), () -> assertEquals(0, setSize, "Empty set should have size 0"));
    }

    @Test
    @DisplayName("size(non‑empty collection) should return actual element count")
    void size_nonEmptyCollection_returnsCorrectSize() {
        // Given
        Collection<String> arrayList = new ArrayList<>();
        arrayList.add("one");
        arrayList.add("two");
        arrayList.add("three");
        Collection<Integer> hashSet = new HashSet<>();
        hashSet.add(10);
        hashSet.add(20);
        // When
        int listSize = CollectionUtilities.size(arrayList);
        int setSize = CollectionUtilities.size(hashSet);
        // Then
        assertAll(() -> assertEquals(3, listSize, "ArrayList should report size 3"), () -> assertEquals(2, setSize, "HashSet should report size 2"));
    }

    @ParameterizedTest(name = "{index}: size({1}) = 0")
    @MethodSource("emptyCollectionsProvider")
    @DisplayName("size(empty collection) should return 0")
    void size_emptyCollections_returnsZero(Collection<?> col, String description) {
        // When
        int result = CollectionUtilities.size(col);
        // Then
        assertEquals(0, result, () -> "Empty collection [" + description + "] should have size 0");
    }

    @ParameterizedTest(name = "{index}: size({1}) = {2}")
    @MethodSource("nonEmptyCollectionsProvider")
    @DisplayName("size(non‑empty collection) should return actual element count")
    void size_nonEmptyCollections_returnsCorrectSize(Collection<?> col, int expected, String description) {
        // When
        int result = CollectionUtilities.size(col);
        // Then
        assertEquals(expected, result, () -> "Collection [" + description + "] should report size " + expected);
    }

    @ParameterizedTest(name = "{index}: size({1}) = {2}")
    @MethodSource("nullElementCollectionsProvider")
    @DisplayName("size(collection containing null elements) counts nulls")
    void size_collectionsWithNullElements_returnsCorrectSize(Collection<?> col, int expected, String description) {
        // When
        int result = CollectionUtilities.size(col);
        // Then
        assertEquals(expected, result, () -> "Collection [" + description + "] containing nulls should report size " + expected);
    }

    @Test
    @DisplayName("size(custom collection) should forward to its size() implementation")
    void size_customCollection_returnsCustomSize() {
        // Given – an anonymous Collection that pretends its size is 42
        Collection<Integer> custom = new Collection<Integer>() {

            @Override
            public int size() {
                return 42;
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
            public Iterator<Integer> iterator() {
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
            public boolean add(Integer e) {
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
            public boolean addAll(Collection<? extends Integer> c) {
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
        };
        // When
        int result = CollectionUtilities.size(custom);
        // Then
        assertEquals(42, result, "Custom collection should report its overridden size of 42");
    }

    @Test
    @DisplayName("size(synchronized wrapper) should return underlying collection size")
    void size_synchronizedWrapper_returnsCorrectSize() {
        // Given
        List<Integer> syncList = Collections.synchronizedList(new ArrayList<>(Arrays.asList(5, 6)));
        // When
        int result = CollectionUtilities.size(syncList);
        // Then
        assertEquals(2, result, "Synchronized list wrapper should report size 2");
    }

    @Test
    @DisplayName("size(collection whose size() throws) should propagate the exception")
    void size_collectionSizeThrows_NullPointerExceptionPropagated() {
        // Given – a collection whose size() deliberately throws NPE
        Collection<Integer> faulty = new Collection<Integer>() {

            @Override
            public int size() {
                throw new NullPointerException("size NPE");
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
            public Iterator<Integer> iterator() {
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
            public boolean add(Integer e) {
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
            public boolean addAll(Collection<? extends Integer> c) {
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
        };
        // When / Then
        assertThrows(NullPointerException.class, () -> CollectionUtilities.size(faulty), "Expected size() to propagate the NullPointerException thrown by the collection");
    }
}
