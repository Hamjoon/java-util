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

@ExtendWith(MockitoExtension.class)
class ConcurrentList_containsAll_Test {

    private ConcurrentList<Integer> list;

    /**
     * Simple POJO with equality based on the {@code name} field.
     */
    private static final class Person {

        private final String name;

        Person(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person person = (Person) o;
            return Objects.equals(name, person.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name);
        }

        @Override
        public String toString() {
            return "Person{" + "name='" + name + '\'' + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh list for each test to guarantee isolation
        list = new ConcurrentList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        list = null;
    }

    /**
     * Provides basic functionality test data.
     *
     * Each argument consists of:
     *   - a {@link Collection} to pass to {@code containsAll}
     *   - the expected boolean result
     *
     * The list under test is pre‑populated with {@code [1, null, 2]} for these cases.
     */
    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// Empty collection – should be true even when the list itself is empty or not
        Arguments.of(Collections.emptyList(), true), // All elements present
        Arguments.of(Arrays.asList(1, 2), true), // Missing element (3 is not in the list)
        Arguments.of(Collections.singletonList(3), false), // List contains null and collection asks for null – true
        Arguments.of(Collections.singletonList(null), true), // List contains null but not 2 – false
        Arguments.of(Arrays.asList(null, 2), false), // Duplicate elements in collection – true (HashSet removes duplicates)
        Arguments.of(Arrays.asList(1, 1, 2), true));
    }

    /**
     * Provides edge‑case test data where the expected outcome is either a boolean
     * or an exception (for {@code null} arguments).
     *
     * The list under test is empty unless otherwise populated inside the test.
     */
    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(// Empty list, collection with one element – false
        Arguments.of(Collections.emptyList(), Collections.singletonList(1), false), // Type mismatch: Integer vs String – false
        Arguments.of(Collections.emptyList(), Collections.singletonList("1"), false), // List does NOT contain null – false
        Arguments.of(Collections.emptyList(), Collections.singletonList(null), false), // List lacks null, collection has duplicate nulls and a present element – false
        Arguments.of(Collections.emptyList(), Arrays.asList(null, null, 1), false), // Custom Person equality – true
        Arguments.of(new Person("Alice"), Collections.singletonList(new Person("Alice")), true), // Set argument – true
        Arguments.of(new HashSet<>(Arrays.asList(1, 2)), new HashSet<>(Arrays.asList(1, 2)), true), // Self collection – true (will be set up in the test body)
        Arguments.of("self", null, true), // SubList view – true (will be set up in the test body)
        Arguments.of("subList", null, true));
    }

    @Test
    void containsAllReturnsTrueWhenAllElementsPresent() {
        // given
        list.addAll(Arrays.asList(1, 2, 3, 4, 5));
        Collection<Integer> toCheck = Arrays.asList(2, 4, 5);
        // when
        boolean result = list.containsAll(toCheck);
        // then
        assertTrue(result, "containsAll should return true when every element is present");
    }

    @Test
    void containsAllReturnsFalseWhenMissingElements() {
        // given
        list.addAll(Arrays.asList(10, 20, 30));
        // 40 is not in the list
        Collection<Integer> toCheck = Arrays.asList(10, 40);
        // when
        boolean result = list.containsAll(toCheck);
        // then
        assertFalse(result, "containsAll should return false when at least one element is missing");
    }

    @Test
    void containsAllWithEmptyCollectionReturnsTrue() {
        // given
        list.addAll(Arrays.asList(7, 8, 9));
        Collection<Integer> empty = Collections.emptyList();
        // when
        boolean result = list.containsAll(empty);
        // then
        assertTrue(result, "containsAll should return true for an empty collection");
    }

    @Test
    void containsAllThrowsNPEWhenArgumentIsNull() {
        // given
        list.addAll(Arrays.asList(1, 2, 3));
        // when / then
        assertThrows(NullPointerException.class, () -> list.containsAll(null), "containsAll should throw NullPointerException when the argument collection is null");
    }

    @Test
    void containsAllWorksWithWrappedListConstructor() {
        // given – a pre‑populated backing list that will be wrapped
        List<Integer> backing = new ArrayList<>(Arrays.asList(100, 200, 300));
        // The wrapped list is still a ConcurrentList<Integer> – this is fine locally.
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(backing);
        Collection<Integer> toCheck = Arrays.asList(100, 300);
        // when
        boolean result = wrapped.containsAll(toCheck);
        // then
        assertTrue(result, "containsAll should correctly evaluate when the ConcurrentList wraps an existing list");
        // also verify that the original backing list was not altered
        assertEquals(Arrays.asList(100, 200, 300), backing, "Original backing list must remain unchanged");
    }

    @Test
    void containsAllDoesNotModifyTheList() {
        // given
        List<Integer> original = Arrays.asList(1, 2, 3, 4);
        list.addAll(original);
        Collection<Integer> toCheck = Arrays.asList(2, 3);
        // when
        list.containsAll(toCheck);
        // then
        assertEquals(original, list, "containsAll must not modify the contents or order of the list");
    }

    @ParameterizedTest(name = "basic functionality – collection={0} => expected={1}")
    @MethodSource("basicFunctionalityProvider")
    void basicFunctionalityTests(Collection<?> collection, boolean expected) {
        // given – list contains 1, null, 2
        list.addAll(Arrays.asList(1, null, 2));
        // when
        boolean result = list.containsAll(collection);
        // then
        assertEquals(expected, result, () -> "containsAll with collection " + collection + " should return " + expected);
    }

//     @ParameterizedTest(name = "edge case – collection={0} => expected={1}")
//     @MethodSource("edgeCaseProvider")
//     void edgeCaseTests(Object collectionSpec, Object ignored, Object expectedObj) {
//         // Determine expected result type
//         if (expectedObj instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expectedObj)) {
//             // Exception expectation – not used in current data set
//             fail("Unexpected exception expectation in this provider");
//         }
//         boolean expected = (boolean) expectedObj;
//         // Setup based on the specification
//         switch(String.valueOf(collectionSpec)) {
//             case "self":
//                 // Populate list with some values and use the list itself as the collection
//                 list.addAll(Arrays.asList(1, 2, 3));
//                 assertTrue(list.containsAll(list), "List should contain all of its own elements");
//                 // test already performed
//                 return;
//             case "subList":
//                 // Populate list and use a subList view as collection
//                 list.addAll(Arrays.asList(10, 20, 30, 40));
//                 // [20,30]
//                 List<Object> sub = list.subList(1, 3);
//                 assertTrue(list.containsAll(sub), "List should contain all elements of its subList");
//                 return;
//             default:
//                 // Normal collection handling
//                 Collection<?> collection;
//                 if (collectionSpec instanceof Collection) {
//                     collection = (Collection<?>) collectionSpec;
//                 } else if (collectionSpec instanceof Person) {
//                     // For the Person case we need a list containing that Person
//                     list.add(collectionSpec);
//                     collection = Collections.singletonList(new Person("Alice"));
//                 } else if (collectionSpec instanceof Set) {
//                     // For the Set case we need the list to contain the same elements
//                     list.addAll((Set<?>) collectionSpec);
//                     collection = (Collection<?>) collectionSpec;
//                 } else {
//                     // Fallback – treat as empty collection
//                     collection = Collections.emptyList();
//                 }
//                 // when
//                 boolean result = list.containsAll(collection);
//                 // then
//                 assertEquals(expected, result, () -> "containsAll with collection " + collection + " should return " + expected);
//         }
//     }

    /**
     * Additional explicit test for a {@code null} collection argument,
     * confirming that a {@link NullPointerException} is thrown.
     */
    @Test
    void containsAllThrowsNPEForNullCollection() {
        // given
        list.addAll(Arrays.asList(1, 2, 3));
        // when / then
        assertThrows(NullPointerException.class, () -> list.containsAll(null), "containsAll should throw NullPointerException when passed a null collection");
    }
}