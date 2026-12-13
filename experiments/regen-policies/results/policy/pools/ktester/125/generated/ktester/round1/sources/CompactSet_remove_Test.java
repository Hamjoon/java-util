package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.Set;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CompactSet_remove_Test {

    // ----------------------------------------------------------------------
    @Mock
    CompactMap<String, Object> // dependency of CompactSet
    mockMap;

    // instance created with the mocked map
    CompactSet<String> setWithMock;

    // ----------------------------------------------------------------------
    private static final class Person {

        private final String name;

        private final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person person = (Person) o;
            return age == person.age && name.equals(person.name);
        }

        @Override
        public int hashCode() {
            return 31 * name.hashCode() + age;
        }

        @Override
        public String toString() {
            return "Person{name='" + name + "', age=" + age + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Stub the mock *before* the CompactSet constructor runs.
        // The constructor validates that the underlying CompactMap reports a compactSize >= 2.
        when(mockMap.compactSize()).thenReturn(2);
        // The protected constructor allows us to inject the mocked map.
        // We create an anonymous subclass just to be able to call it.
        setWithMock = new CompactSet<String>(mockMap) {
        };
    }

    private static Stream<Arguments> provideRemoveBehaviorAndBranchCases() {
        // case 1: element exists ("alpha")
        Set<String> setWithAlpha = // ensure the set is usable
        CompactSet.<String>builder().// ensure the set is usable
        compactSize(2).build();
        setWithAlpha.add("alpha");
        // case 2: element does NOT exist ("beta")
        Set<String> emptySet = CompactSet.<String>builder().compactSize(2).build();
        // case 3: null element present
        Set<String> setWithNull = CompactSet.<String>builder().compactSize(2).build();
        setWithNull.add(null);
        // case 4: null element NOT present
        Set<String> setWithoutNull = CompactSet.<String>builder().compactSize(2).build();
        setWithoutNull.add("x");
        return Stream.of(Arguments.of("Removing an existing element should return true", setWithAlpha, "alpha", true, 0), Arguments.of("Removing a non‑existent element should return false", emptySet, "beta", false, 0), Arguments.of("Removing a present null element should return true", setWithNull, null, true, 0), Arguments.of("Removing a null element when none is present should return false", setWithoutNull, null, false, 1));
    }

    @Test
    void removeReturnsTrueWhenMapRemovalIsNonNull() {
        // GIVEN
        String element = "alpha";
        // Simulate a successful removal by returning a dummy object.
        when(mockMap.remove(element)).thenReturn(new Object());
        // WHEN
        boolean result = setWithMock.remove(element);
        // THEN
        assertTrue(result, "remove should return true when map.remove returns non‑null");
        verify(mockMap, times(1)).remove(element);
    }

    @Test
    void removeReturnsFalseWhenMapRemovalIsNull() {
        // GIVEN
        String element = "beta";
        // Simulate a failed removal (element not present) by returning null.
        when(mockMap.remove(element)).thenReturn(null);
        // WHEN
        boolean result = setWithMock.remove(element);
        // THEN
        assertFalse(result, "remove should return false when map.remove returns null");
        verify(mockMap, times(1)).remove(element);
    }

    // ----------------------------------------------------------------------
    @Test
    void removeWorksCorrectlyOnARealCompactSet() {
        // GIVEN
        Set<String> set = CompactSet.<String>builder().compactSize(2).build();
        assertTrue(set.isEmpty(), "Set should start empty");
        assertEquals(0, set.size(), "Initial size must be 0");
        // Add a few elements
        assertTrue(set.add("one"));
        assertTrue(set.add("two"));
        assertTrue(set.add("three"));
        assertEquals(3, set.size(), "Size after adds");
        // WHEN – remove an element that exists
        boolean removed = set.remove("two");
        // THEN
        assertTrue(removed, "remove should return true for an existing element");
        assertFalse(set.contains("two"), "Element should no longer be present");
        assertEquals(2, set.size(), "Size should decrement after removal");
        // WHEN – attempt to remove a non‑existent element
        boolean notRemoved = set.remove("non‑existent");
        // THEN
        assertFalse(notRemoved, "remove should return false when element is absent");
        assertEquals(2, set.size(), "Size must stay unchanged after failed removal");
        // WHEN – remove remaining elements
        assertTrue(set.remove("one"));
        assertTrue(set.remove("three"));
        // THEN
        assertTrue(set.isEmpty(), "Set should be empty after removing all elements");
        assertEquals(0, set.size(), "Final size must be 0");
    }

    @Test
    void removeNullElementIsHandledGracefully() {
        // GIVEN
        Set<String> set = CompactSet.<String>builder().compactSize(2).build();
        set.add("a");
        // CompactSet permits null (behaviour mirrors underlying CompactMap)
        set.add(null);
        // WHEN
        boolean removedNull = set.remove(null);
        // THEN
        assertTrue(removedNull, "remove should return true when null element is present");
        assertFalse(set.contains(null), "Set should no longer contain null");
        assertEquals(1, set.size(), "Size should reflect removal of null");
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideRemoveBehaviorAndBranchCases")
    void removeBehaviorAndBranches(String description, Set<String> prepopulatedSet, Object elementToRemove, boolean expectedResult, int expectedSizeAfter) {
        // WHEN
        boolean result = prepopulatedSet.remove(elementToRemove);
        // THEN
        assertEquals(expectedResult, result, description);
        assertEquals(expectedSizeAfter, prepopulatedSet.size(), "Size after removal should match expectation");
    }

    // ----------------------------------------------------------------------
    @Test
    void removeEqualButDistinctInstance() {
        // GIVEN
        Set<String> set = CompactSet.<String>builder().compactSize(2).build();
        // original instance
        set.add("alpha");
        // WHEN
        // distinct instance with same content
        boolean removed = set.remove(new String("alpha"));
        // THEN
        assertTrue(removed, "Removal should succeed for an equal but distinct String instance");
        assertFalse(set.contains("alpha"));
        assertEquals(0, set.size());
    }

    @Test
    void removalAfterPreviousSuccessfulRemoval() {
        // GIVEN
        Set<String> set = CompactSet.<String>builder().compactSize(2).build();
        set.add("gamma");
        // first removal – should succeed
        assertTrue(set.remove("gamma"), "First removal of existing element must return true");
        assertFalse(set.contains("gamma"));
        assertEquals(0, set.size());
        // second removal – element no longer present
        assertFalse(set.remove("gamma"), "Second removal of the same element must return false");
        assertEquals(0, set.size());
    }

    @Test
    void removeFromEmptySetReturnsFalse() {
        // GIVEN
        Set<String> emptySet = CompactSet.<String>builder().compactSize(2).build();
        // WHEN / THEN
        assertFalse(emptySet.remove("zeta"), "Removing from an empty set must return false");
        assertEquals(0, emptySet.size());
    }

    @Test
    void removeDifferentTypeKeyReturnsFalseWithoutException() {
        // GIVEN
        Set<String> set = CompactSet.<String>builder().compactSize(2).build();
        set.add("one");
        set.add("two");
        // WHEN
        // Integer, not a String
        boolean result = set.remove(123);
        // THEN
        assertFalse(result, "Removing an element of a different type should return false");
        assertEquals(2, set.size(), "Set size must remain unchanged");
    }

    @Test
    void removeAfterClearReturnsFalse() {
        // GIVEN
        Set<String> set = CompactSet.<String>builder().compactSize(2).build();
        set.add("delta");
        set.clear();
        assertTrue(set.isEmpty(), "Set should be empty after clear()");
        // WHEN
        boolean result = set.remove("delta");
        // THEN
        assertFalse(result, "Removal after clear() must return false");
        assertEquals(0, set.size());
    }

    @Test
    void removeCustomObjectEquality() {
        // GIVEN
        Set<Person> set = CompactSet.<Person>builder().compactSize(2).build();
        Person p1 = new Person("John", 30);
        set.add(p1);
        // WHEN
        // distinct instance but equal
        boolean removed = set.remove(new Person("John", 30));
        // THEN
        assertTrue(removed, "Removal should succeed for equal custom objects");
        assertFalse(set.contains(p1));
        assertEquals(0, set.size());
    }
}
