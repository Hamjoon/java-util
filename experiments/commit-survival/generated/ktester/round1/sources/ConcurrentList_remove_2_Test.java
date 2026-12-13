package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_remove_2_Test {

    /**
     * The list instance used in each test.
     */
    private List<Integer> list;

    /**
     * Simple POJO used to test equality based on an {@code id} field.
     */
    private static final class Person {

        private final int id;

        Person(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Person) && ((Person) o).id == this.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return "Person{id=" + id + '}';
        }
    }

    /**
     * List implementation that always throws a RuntimeException on remove(Object).
     */
    private static class ExplodingList<E> extends AbstractList<E> {

        private final List<E> backing = new ArrayList<>();

        @Override
        public E get(int index) {
            return backing.get(index);
        }

        @Override
        public int size() {
            return backing.size();
        }

        @Override
        public boolean add(E e) {
            return backing.add(e);
        }

        @Override
        public boolean remove(Object o) {
            throw new RuntimeException("Deliberate exception from ExplodingList");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ConcurrentList for every test to guarantee isolation.
        list = new ConcurrentList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the list – not strictly required but makes the intent clear.
        list.clear();
    }

    private static Stream<Arguments> basicScenariosProvider() {
        return Stream.of(Arguments.of(List.of("apple", "banana", "cherry"), "apple", true, "List contains the element \"apple\"; remove should return true and the element should no longer be present."), Arguments.of(List.of("apple", "banana", "cherry"), "banana", true, "List contains the element \"banana\"; remove should return true."), Arguments.of(List.of("apple", "banana", "cherry"), "orange", false, "List does not contain \"orange\"; remove should return false and the list unchanged."), Arguments.of(Arrays.asList(null, "a", null), null, true, "List contains a null entry; removing null should return true and the null entry should be removed."), Arguments.of(List.of("only"), "only", true, "List has a single element \"only\"; after removal the list becomes empty and the method returns true."), Arguments.of(Collections.emptyList(), "ghost", false, "Attempt to remove from an empty list; should return false and leave the list empty."));
    }

    @Test
    void removeExistingElement_returnsTrue_andUpdatesList() {
        // given
        list.add(10);
        list.add(20);
        list.add(30);
        // when
        boolean removed = list.remove(Integer.valueOf(20));
        // then
        assertTrue(removed, "remove(Object) should return true when the element exists");
        assertEquals(2, list.size(), "Size should decrease after successful removal");
        assertFalse(list.contains(20), "List must no longer contain the removed element");
        assertTrue(list.contains(10) && list.contains(30), "Other elements must stay untouched");
    }

    @Test
    void removeNonExistingElement_returnsFalse_andLeavesListUnchanged() {
        // given
        list.add(1);
        list.add(2);
        list.add(3);
        // when
        boolean removed = list.remove(Integer.valueOf(99));
        // then
        assertFalse(removed, "remove(Object) should return false when the element is absent");
        assertEquals(3, list.size(), "Size must stay the same when nothing is removed");
        assertTrue(list.containsAll(List.of(1, 2, 3)), "Original elements must remain");
    }

//     @Test
//     void removeNullElement_whenListContainsNull_returnsTrue() {
//         // given
//         list.add(null);
//         list.add("5");
//         // when
//         boolean removed = list.remove(null);
//         // then
//         assertTrue(removed, "remove(null) should return true if a null element is present");
//         assertEquals(1, list.size(), "Size should decrease after removing null");
//         assertFalse(list.contains(null), "List must no longer contain null");
//         assertTrue(list.contains("5"), "Other elements must stay untouched");
//     }

//     @Test
//     void removeNullElement_whenListDoesNotContainNull_returnsFalse() {
//         // given
//         list.add("1");
//         list.add("2");
//         // when
//         boolean removed = list.remove(null);
//         // then
//         assertFalse(removed, "remove(null) should return false when no null element exists");
//         assertEquals(2, list.size(), "Size must stay unchanged");
//     }

    @Test
    void removeFromEmptyList_returnsFalse() {
        // given – list is already empty
        // when
        boolean removed = list.remove(Integer.valueOf(42));
        // then
        assertFalse(removed, "remove(Object) on an empty list should return false");
        assertTrue(list.isEmpty(), "List should remain empty");
    }

//     @ParameterizedTest(name = "{3}")
//     @MethodSource("basicScenariosProvider")
//     void remove_basicScenarios(List<String> initial, String elementToRemove, boolean expectedResult, String description) {
//         // given
//         list.addAll(initial);
//         // when
//         boolean result = list.remove(elementToRemove);
//         // then
//         assertEquals(expectedResult, result, description);
//         if (expectedResult) {
//             assertFalse(list.contains(elementToRemove), "Element should have been removed");
//         } else {
//             assertEquals(initial.size(), list.size(), "Size should stay unchanged when removal fails");
//         }
//     }

//     @Test
//     void remove_duplicateElements_firstRemovalDeletesFirstOccurrence() {
//         // given
//         list.addAll(List.of("x", "y", "x"));
//         // when
//         boolean removed = list.remove("x");
//         // then
//         assertTrue(removed, "First removal of \"x\" should succeed");
//         assertEquals(List.of("y", "x"), list, "List should now contain the second \"x\" only");
//     }

//     @Test
//     void remove_duplicateElements_secondRemovalDeletesRemaining() {
//         // given
//         // state after first removal
//         list.addAll(List.of("y", "x"));
//         // when
//         boolean removed = list.remove("x");
//         // then
//         assertTrue(removed, "Second removal of \"x\" should succeed");
//         assertEquals(List.of("y"), list, "Only \"y\" should remain");
//     }

//     @Test
//     void remove_duplicateElements_thirdRemovalFails() {
//         // given
//         // state after two removals
//         list.add("y");
//         // when
//         boolean removed = list.remove("x");
//         // then
//         assertFalse(removed, "Third removal of \"x\" should fail because none remain");
//         assertEquals(List.of("y"), list, "List should be unchanged");
//     }

    @Test
    void remove_customObjectEquality_matchFound() {
        // given
        ConcurrentList<Person> personList = new ConcurrentList<>();
        personList.add(new Person(1));
        personList.add(new Person(2));
        // when
        boolean removed = personList.remove(new Person(1));
        // then
        assertTrue(removed, "Removing Person(1) should succeed due to equals semantics");
        assertEquals(1, personList.size(), "Only one element should remain");
        assertEquals(new Person(2), personList.get(0), "Remaining element should be Person(2)");
    }

    @Test
    void remove_customObjectEquality_notFound() {
        // given
        ConcurrentList<Person> personList = new ConcurrentList<>();
        personList.add(new Person(2));
        // when
        boolean removed = personList.remove(new Person(3));
        // then
        assertFalse(removed, "Removing non‑existent Person(3) should return false");
        assertEquals(1, personList.size(), "List should stay unchanged");
        assertEquals(new Person(2), personList.get(0), "Element should still be Person(2)");
    }

//     @Test
//     void remove_typeMismatch_integerAgainstStringList() {
//         // given
//         list.addAll(List.of("one", "two"));
//         // when
//         // Integer vs String list – use Integer object to force remove(Object) overload
//         boolean removed = list.remove(Integer.valueOf(123));
//         // then
//         assertFalse(removed, "Removing an Integer from a String list should return false");
//         assertEquals(List.of("one", "two"), list, "List should remain unchanged");
//     }

//     @Test
//     void remove_typeMismatch_stringMatches() {
//         // given
//         list.addAll(List.of("one", "two"));
//         // when
//         boolean removed = list.remove("two");
//         // then
//         assertTrue(removed, "Removing existing String \"two\" should succeed");
//         assertEquals(List.of("one"), list, "Only \"one\" should remain");
//     }

//     @Test
//     void remove_multipleNulls_firstRemovalDeletesFirstNull() {
//         // given
//         list.addAll(Arrays.asList(null, "a", null));
//         // when
//         boolean removed = list.remove(null);
//         // then
//         assertTrue(removed, "First removal of null should succeed");
//         assertEquals(Arrays.asList("a", null), list, "List should contain one null at the end");
//     }

//     @Test
//     void remove_multipleNulls_secondRemovalDeletesSecondNull() {
//         // given
//         // state after first removal
//         list.addAll(Arrays.asList("a", null));
//         // when
//         boolean removed = list.remove(null);
//         // then
//         assertTrue(removed, "Second removal of null should succeed");
//         assertEquals(List.of("a"), list, "Only \"a\" should remain");
//     }

//     @Test
//     void remove_multipleNulls_thirdRemovalFails() {
//         // given
//         // state after two removals
//         list.add("a");
//         // when
//         boolean removed = list.remove(null);
//         // then
//         assertFalse(removed, "Third removal of null should fail");
//         assertEquals(List.of("a"), list, "List should stay unchanged");
//     }

//     @Test
//     void remove_sequentialSingleElement_firstRemovalEmptiesList() {
//         // given
//         list.add("solo");
//         // when
//         boolean first = list.remove("solo");
//         // then
//         assertTrue(first, "First removal should succeed");
//         assertTrue(list.isEmpty(), "List should be empty after removal");
//     }

    @Test
    void remove_sequentialSingleElement_secondRemovalFails() {
        // given
        // list is already empty from previous test (each test gets fresh instance)
        // when
        boolean second = list.remove("solo");
        // then
        assertFalse(second, "Second removal on empty list should fail");
        assertTrue(list.isEmpty(), "List remains empty");
    }

    @Test
    void remove_underlyingListThrowsUnsupportedOperationException() {
        // given – wrap an unmodifiable list
        List<String> unmodifiable = Collections.unmodifiableList(new ArrayList<>());
        ConcurrentList<String> cl = new ConcurrentList<>(unmodifiable);
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> cl.remove("anyValue"), "remove should propagate UnsupportedOperationException from the delegate list");
    }

    @Test
    void remove_underlyingListThrowsRuntimeException() {
        // given
        ExplodingList<String> exploding = new ExplodingList<>();
        exploding.add("trigger");
        ConcurrentList<String> cl = new ConcurrentList<>(exploding);
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> cl.remove("trigger"), "RuntimeException from the underlying list should bubble up");
        assertEquals("Deliberate exception from ExplodingList", ex.getMessage());
    }

    @Test
    void remove_internalListIsNull_throwsNullPointerException() throws Exception {
        // given – construct a normal ConcurrentList then nullify its private 'list' field via reflection
        ConcurrentList<String> cl = new ConcurrentList<>();
        Field listField = ConcurrentList.class.getDeclaredField("list");
        listField.setAccessible(true);
        // force the internal delegate to null
        listField.set(cl, null);
        // when / then
        assertThrows(NullPointerException.class, () -> cl.remove("anything"), "Calling remove when internal list is null should throw NullPointerException");
    }
}