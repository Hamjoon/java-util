package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SealableList_addAll_Test {

    private SealableList<Integer> list;

    private volatile boolean sealedState;

    private Supplier<Boolean> sealedSupplier;

    static class Animal {

        final String name;

        Animal(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Animal) && Objects.equals(name, ((Animal) o).name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name);
        }

        @Override
        public String toString() {
            return "Animal:" + name;
        }
    }

    static class Dog extends Animal {

        Dog(String name) {
            super(name);
        }

        @Override
        public String toString() {
            return "Dog:" + name;
        }
    }

    /**
     * Simple List implementation that throws UnsupportedOperationException on null elements
     */
    static class NoNullArrayList<E> extends ArrayList<E> {

        @Override
        public boolean add(E e) {
            if (e == null) {
                throw new UnsupportedOperationException("null not allowed");
            }
            return super.add(e);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            for (E e : c) {
                if (e == null) {
                    throw new UnsupportedOperationException("null not allowed");
                }
            }
            return super.addAll(c);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // start each test with an un‑sealed list containing three elements
        sealedState = false;
        sealedSupplier = () -> sealedState;
        list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        list.add(1);
        list.add(2);
        list.add(3);
    }

    @AfterEach
    void teardownAfterEach() {
        // clear references – not strictly required but keeps the test tidy
        list = null;
        sealedSupplier = null;
    }

    private static Stream<Arguments> normalOperationProvider() {
        return Stream.of(// empty collection → false, list unchanged
        Arguments.of(Collections.emptyList(), false, Arrays.asList(1, 2, 3)), // non‑empty collection → true, elements appended
        Arguments.of(Arrays.asList(4, 5, 6), true, Arrays.asList(1, 2, 3, 4, 5, 6)), // collection with a null element → true, null stored
        Arguments.of(Arrays.asList(7, null, 9), true, Arrays.asList(1, 2, 3, 7, null, 9)));
    }

    @Test
    void testAddAllAddsElementsWhenUnsealed() {
        // given
        Collection<Integer> toAdd = Arrays.asList(4, 5, 6);
        // when
        boolean result = list.addAll(toAdd);
        // then
        assertTrue(result, "addAll should return true when elements are added");
        assertEquals(6, list.size(), "List size should reflect added elements");
        assertTrue(list.containsAll(toAdd), "List should contain all newly added elements");
        // verify order is preserved
        assertEquals(Integer.valueOf(4), list.get(3));
        assertEquals(Integer.valueOf(5), list.get(4));
        assertEquals(Integer.valueOf(6), list.get(5));
    }

    @Test
    void testAddAllReturnsFalseWhenCollectionIsEmpty() {
        // given
        Collection<Integer> empty = Collections.emptyList();
        // when
        boolean result = list.addAll(empty);
        // then
        assertFalse(result, "addAll should return false when the supplied collection is empty");
        assertEquals(3, list.size(), "List size must remain unchanged");
    }

    @Test
    void testAddAllWhenSealedThrowsException() {
        // given
        sealedState = true;
        Collection<Integer> toAdd = Arrays.asList(7, 8);
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> list.addAll(toAdd), "addAll must throw when the list is sealed");
    }

    @Test
    void testAddAllWithUnderlyingListConstructor() {
        // given – create a SealableList using the List‑based constructor
        List<Integer> backing = new LinkedList<>(Arrays.asList(10, 20));
        SealableList<Integer> other = new SealableList<>(backing, sealedSupplier);
        Collection<Integer> toAdd = Arrays.asList(30, 40);
        // when
        boolean changed = other.addAll(toAdd);
        // then
        assertTrue(changed);
        assertEquals(4, other.size());
        assertEquals(Integer.valueOf(10), other.get(0));
        assertEquals(Integer.valueOf(20), other.get(1));
        assertEquals(Integer.valueOf(30), other.get(2));
        assertEquals(Integer.valueOf(40), other.get(3));
    }

    @Test
    void testAddAllWhenCollectionContainsNullElements() {
        // given
        Collection<Integer> withNull = new ArrayList<>(Arrays.asList(9, null, 11));
        // when
        boolean changed = list.addAll(withNull);
        // then
        assertTrue(changed);
        assertEquals(6, list.size());
        assertEquals(Integer.valueOf(9), list.get(3));
        assertNull(list.get(4), "Null element should be stored in the list");
        assertEquals(Integer.valueOf(11), list.get(5));
    }

    /**
     * Parameterized test for the normal‑operation group:
     *  - empty collection (already covered above, but kept for completeness)
     *  - non‑empty collection
     *  - collection containing a single null element
     */
    @ParameterizedTest(name = "{index}: addAll({0}) → expected={1}")
    @MethodSource("normalOperationProvider")
    void testAddAllNormalOperation(Collection<Integer> col, boolean expectedResult, List<Integer> expectedList) {
        boolean result = list.addAll(col);
        assertEquals(expectedResult, result, "Unexpected return value from addAll");
        assertEquals(expectedList, list, "List contents after addAll do not match expectation");
    }

    @Test
    void testAddAllNullCollectionArgument() {
        // given
        Collection<Integer> nullCol = null;
        // when / then
        assertThrows(NullPointerException.class, () -> list.addAll(nullCol), "Passing a null collection must throw NullPointerException");
    }

    @Test
    void testAddAllWithDuplicateElements() {
        // given
        Collection<Integer> dup = Arrays.asList(4, 4, 5);
        // when
        boolean changed = list.addAll(dup);
        // then
        assertTrue(changed);
        assertEquals(6, list.size());
        // duplicates must be present in order
        assertEquals(Integer.valueOf(4), list.get(3));
        assertEquals(Integer.valueOf(4), list.get(4));
        assertEquals(Integer.valueOf(5), list.get(5));
    }

    @Test
    void testAddAllGenericVariance() {
        // SealableList declared as List<Animal>
        SealableList<Animal> animalList = new SealableList<>(new ArrayList<>(), sealedSupplier);
        animalList.add(new Animal("Cat"));
        Collection<Dog> dogs = Arrays.asList(new Dog("Rex"), new Dog("Buddy"));
        boolean changed = animalList.addAll(dogs);
        assertTrue(changed);
        assertEquals(3, animalList.size());
        assertEquals(new Animal("Cat"), animalList.get(0));
        assertEquals(new Dog("Rex"), animalList.get(1));
        assertEquals(new Dog("Buddy"), animalList.get(2));
    }

    @Test
    void testAddAllWithUnmodifiableCollection() {
        Collection<String> unmod = Collections.unmodifiableList(Arrays.asList("u1", "u2"));
        // Use a SealableList of Strings for this test
        SealableList<String> stringList = new SealableList<>(new ArrayList<>(), sealedSupplier);
        stringList.add("start");
        boolean changed = stringList.addAll(unmod);
        assertTrue(changed);
        assertEquals(3, stringList.size());
        assertEquals("start", stringList.get(0));
        assertEquals("u1", stringList.get(1));
        assertEquals("u2", stringList.get(2));
    }

    @Test
    void testAddAllLargeCollection() {
        // 10,000 string elements
        List<String> big = IntStream.range(0, 10_000).mapToObj(i -> "elem-" + i).collect(Collectors.toList());
        SealableList<String> bigList = new SealableList<>(new ArrayList<>(), sealedSupplier);
        bigList.add("seed");
        boolean changed = bigList.addAll(big);
        assertTrue(changed);
        assertEquals(10_001, bigList.size());
        // spot‑check first and last added elements
        assertEquals("seed", bigList.get(0));
        assertEquals("elem-0", bigList.get(1));
        assertEquals("elem-9999", bigList.get(10_000));
    }

    @Test
    void testAddAllCollectionContainingDisallowedElement() {
        // underlying list forbids nulls
        SealableList<Integer> strictList = new SealableList<>(new NoNullArrayList<>(), sealedSupplier);
        strictList.add(1);
        strictList.add(2);
        Collection<Integer> withNull = Arrays.asList(3, null, 4);
        assertThrows(UnsupportedOperationException.class, () -> strictList.addAll(withNull), "addAll must propagate the exception from the delegate list when a null is rejected");
    }

    @Test
    void testAddAllSelfSubList() {
        // list currently: [1,2,3]
        // [1,2]
        List<Integer> sub = list.subList(0, 2);
        boolean changed = list.addAll(sub);
        assertTrue(changed);
        // Expected: original three elements + duplicated first two
        assertEquals(5, list.size());
        assertEquals(Arrays.asList(1, 2, 3, 1, 2), list);
    }

    @Test
    void testAddAllWhenUnderlyingListIsUnmodifiable() {
        // Wrap an unmodifiable list as the backing collection
        List<String> unmod = Collections.unmodifiableList(new ArrayList<>(Arrays.asList("a")));
        SealableList<String> unmodSealable = new SealableList<>(unmod, sealedSupplier);
        Collection<String> toAdd = Collections.singletonList("b");
        assertThrows(UnsupportedOperationException.class, () -> unmodSealable.addAll(toAdd), "addAll must propagate UnsupportedOperationException from an unmodifiable underlying list");
    }
}
