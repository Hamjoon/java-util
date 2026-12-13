package com.cedarsoftware.util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class SealableList_get_Test {

    private SealableList<Integer> list;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    // Simple POJO used for reference‑equality verification
    static class Person {

        final String name;

        Person(String name) {
            this.name = name;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset sealed flag and create a fresh list for each test
        sealedState = false;
        list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        list.add(10);
        list.add(20);
        list.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the pattern consistent
        list = null;
    }

    private static Stream<Arguments> basicEdgeCaseProvider() {
        return Stream.of(// index 0 → "a"
        Arguments.of("Retrieve the first element from a non‑empty list; verifies normal operation.", 0, "a"), // index 1 → "b"
        Arguments.of("Retrieve the second element from a non‑empty list; ensures correct element is returned.", 1, "b"), // negative index
        Arguments.of("Negative index should cause IndexOutOfBoundsException as per List contract.", -1, IndexOutOfBoundsException.class), // index == size (size = 2)
        Arguments.of("Index equal to list size (boundary) should throw IndexOutOfBoundsException.", 2, IndexOutOfBoundsException.class), // far beyond size
        Arguments.of("Index far beyond list size should throw IndexOutOfBoundsException.", 5, IndexOutOfBoundsException.class), // empty list
        Arguments.of("Calling get on an empty list must throw IndexOutOfBoundsException.", 0, IndexOutOfBoundsException.class), // null element
        Arguments.of("List contains a null element at index 0; get should return null without exception.", 0, null));
    }

    private static Stream<Arguments> afterModificationsProvider() {
        return Stream.of(Arguments.of("After adding elements \"a\", \"b\", \"c\" to the list, retrieve the last element (index = size‑1) to verify correct handling of the upper bound.", 2, "c"), Arguments.of("Insert element \"x\" at index 1 in a list initially containing [\"a\", \"b\", \"c\"]. Get index 1 should return the newly inserted element, confirming that get reflects structural changes.", 1, "x"), Arguments.of("Replace the element at index 0 with \"z\" using set(). The subsequent get(0) must return \"z\", proving that get sees the updated value.", 0, "z"), Arguments.of("Remove the element at index 0 from [\"a\", \"b\", \"c\"], shifting elements left. get(1) should now return \"c\", confirming correct index mapping after removal.", 1, "c"), Arguments.of("Clear the list (size becomes 0) and then attempt get(0). Expect IndexOutOfBoundsException – this case verifies that the list state after clear is respected.", 0, IndexOutOfBoundsException.class));
    }

    private static Stream<Arguments> extremeIndexProvider() {
        return Stream.of(Arguments.of(Integer.MAX_VALUE, IndexOutOfBoundsException.class), Arguments.of(Integer.MIN_VALUE, IndexOutOfBoundsException.class));
    }

    private static Stream<Arguments> largeListProvider() {
        return Stream.of(Arguments.of(999, "elem999"), Arguments.of(500, "elem500"));
    }

    @Test
    void testGetValidIndex() {
        assertEquals(10, list.get(0));
        assertEquals(20, list.get(1));
        assertEquals(30, list.get(2));
    }

    @Test
    void testGetNegativeIndexThrows() {
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1));
    }

    @Test
    void testGetIndexEqualToSizeThrows() {
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(list.size()));
    }

    @Test
    void testGetAfterAdd() {
        list.add(40);
        assertEquals(40, list.get(3));
        assertEquals(4, list.size());
    }

    @Test
    void testGetAfterRemove() {
        // list now: [10,30]
        list.remove(Integer.valueOf(20));
        assertEquals(10, list.get(0));
        assertEquals(30, list.get(1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(2));
    }

    @Test
    void testGetThroughSubListReflectsParentChanges() {
        // contains [10,20]
        List<Integer> sub = list.subList(0, 2);
        assertEquals(10, sub.get(0));
        assertEquals(20, sub.get(1));
        // modify parent list
        // parent now [10,20,30,40]
        list.add(40);
        assertEquals(30, list.get(2));
        // sublist should still reflect its original range
        assertEquals(2, sub.size());
        assertEquals(10, sub.get(0));
        assertEquals(20, sub.get(1));
    }

    @Test
    void testGetWhenSealedDoesNotThrow() {
        // list is now sealed (immutable for modifications)
        sealedState = true;
        // get should still work because it does not modify the list
        assertEquals(10, list.get(0));
        assertEquals(20, list.get(1));
        assertEquals(30, list.get(2));
    }

    @ParameterizedTest(name = "{index}: get({0}) → {2}")
    @MethodSource("basicEdgeCaseProvider")
    void testBasicAndEdgeCases(String description, Integer index, Object expected) {
        // Create a fresh String‑typed SealableList for these scenarios
        SealableList<String> stringList = new SealableList<>(new ArrayList<>(), sealedSupplier);
        // Populate according to the specific case
        switch(description) {
            case "Retrieve the first element from a non‑empty list; verifies normal operation.":
                stringList.add("a");
                stringList.add("b");
                break;
            case "Retrieve the second element from a non‑empty list; ensures correct element is returned.":
                stringList.add("a");
                stringList.add("b");
                break;
            case "Calling get on an empty list must throw IndexOutOfBoundsException.":
                // leave empty
                break;
            case "List contains a null element at index 0; get should return null without exception.":
                stringList.add(null);
                break;
            default:
                // default population for generic cases
                stringList.add("a");
                stringList.add("b");
                stringList.add("c");
        }
        if (expected instanceof Class && ((Class<?>) expected).equals(IndexOutOfBoundsException.class)) {
            assertThrows(IndexOutOfBoundsException.class, () -> stringList.get(index), description);
        } else {
            assertEquals(expected, stringList.get(index), description);
        }
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("afterModificationsProvider")
    void testAfterModifications(String description, Integer index, Object expected) {
        // Start with a list ["a","b","c"]
        SealableList<String> list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        list.add("a");
        list.add("b");
        list.add("c");
        // Apply the specific modification required for each case
        switch(description) {
            case "After adding elements \"a\", \"b\", \"c\" to the list, retrieve the last element (index = size‑1) to verify correct handling of the upper bound.":
                // No extra modification – list already has a,b,c
                break;
            case "Insert element \"x\" at index 1 in a list initially containing [\"a\", \"b\", \"c\"]. Get index 1 should return the newly inserted element, confirming that get reflects structural changes.":
                // list becomes a,x,b,c
                list.add(1, "x");
                break;
            case "Replace the element at index 0 with \"z\" using set(). The subsequent get(0) must return \"z\", proving that get sees the updated value.":
                list.set(0, "z");
                break;
            case "Remove the element at index 0 from [\"a\", \"b\", \"c\"], shifting elements left. get(1) should now return \"c\", confirming correct index mapping after removal.":
                // list becomes b,c
                list.remove(0);
                break;
            case "Clear the list (size becomes 0) and then attempt get(0). Expect IndexOutOfBoundsException – this case verifies that the list state after clear is respected.":
                list.clear();
                break;
            default:
        }
        if (expected instanceof Class && ((Class<?>) expected).equals(IndexOutOfBoundsException.class)) {
            assertThrows(IndexOutOfBoundsException.class, () -> list.get(index), description);
        } else {
            assertEquals(expected, list.get(index), description);
        }
    }

    @ParameterizedTest(name = "{index}: get({0}) → {2}")
    @MethodSource("extremeIndexProvider")
    void testExtremeIndexValues(Integer index, Class<? extends Throwable> expectedException) {
        // Use the default integer list (size = 3)
        assertThrows(expectedException, () -> list.get(index));
    }

    @ParameterizedTest(name = "{index}: get({0}) → {2}")
    @MethodSource("largeListProvider")
    void testLargeListHandling(Integer index, String expected) {
        SealableList<String> largeList = new SealableList<>(new ArrayList<>(), sealedSupplier);
        // Populate 0..999
        for (int i = 0; i < 1000; i++) {
            largeList.add("elem" + i);
        }
        assertEquals(expected, largeList.get(index));
    }

    @Test
    void testDuplicateElements() {
        SealableList<String> dupList = new SealableList<>(new ArrayList<>(), sealedSupplier);
        Collections.addAll(dupList, "dup", "dup", "dup");
        assertEquals("dup", dupList.get(2), "Third occurrence of duplicate should be returned unchanged.");
    }

    @Test
    void testCustomObjectReferenceEquality() {
        Person p = new Person("John");
        SealableList<Person> personList = new SealableList<>(new ArrayList<>(), sealedSupplier);
        personList.add(p);
        assertSame(p, personList.get(0), "The retrieved object must be the exact same instance that was inserted.");
    }

    @Test
    void testGetDoesNotChangeSize() {
        // list currently has 3 elements from @BeforeEach
        int originalSize = list.size();
        // should not modify the list
        list.get(1);
        assertEquals(originalSize, list.size(), "Calling get() must not alter the list size.");
    }
}
