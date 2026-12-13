package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_remove_2_Test {

    /**
     * The list instance used in the tests.
     */
    private List<Integer> list;

    /**
     * A second list that wraps an existing ArrayList – used to verify wrapper‑mode behaviour.
     */
    private List<Integer> wrappedList;

    /**
     * Simple POJO used for equality‑based removal tests.
     */
    static class Person {

        final String name;

        final int age;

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
            Person p = (Person) o;
            return age == p.age && Objects.equals(name, p.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }

        @Override
        public String toString() {
            return "Person{name='" + name + "', age=" + age + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Stand‑alone ConcurrentList
        list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);
        // include a null element for the null‑removal test
        list.add(null);
        // Wrapper mode: an explicit backing list is supplied
        List<Integer> backing = new ArrayList<>();
        backing.add(10);
        backing.add(20);
        backing.add(30);
        wrappedList = new ConcurrentList<>(backing);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and guarantee a clean state for the next test.
        list = null;
        wrappedList = null;
    }

    @Test
    void removeExistingElement_returnsTrue_andUpdatesList() {
        // Act
        boolean removed = list.remove(Integer.valueOf(2));
        // Assert
        assertTrue(removed, "remove(Object) should return true when the element exists");
        assertEquals(3, list.size(), "List size should decrease by one after successful removal");
        assertFalse(list.contains(2), "List must no longer contain the removed element");
    }

    @Test
    void removeNonExistingElement_returnsFalse_andLeavesListUnchanged() {
        // Capture the original size before the operation
        int originalSize = list.size();
        // Act
        boolean removed = list.remove(Integer.valueOf(99));
        // Assert
        assertFalse(removed, "remove(Object) should return false when the element does not exist");
        assertEquals(originalSize, list.size(), "List size must stay unchanged when removal fails");
    }

    @Test
    void removeNullElement_whenPresent_returnsTrue() {
        // Pre‑condition: list contains a null element (added in setup)
        assertTrue(list.contains(null), "Pre‑condition failed: list should contain null");
        // Act
        boolean removed = list.remove(null);
        // Assert
        assertTrue(removed, "remove(null) should return true when null is present");
        assertEquals(3, list.size(), "Size should decrease after removing null");
        assertFalse(list.contains(null), "List must no longer contain null after removal");
    }

    @Test
    void removeNullElement_whenAbsent_returnsFalse() {
        // Ensure the list does not contain null
        list.remove(null);
        assertFalse(list.contains(null), "Pre‑condition failed: list should not contain null");
        // Act
        boolean removed = list.remove(null);
        // Assert
        assertFalse(removed, "remove(null) should return false when null is absent");
        assertEquals(3, list.size(), "Size must remain unchanged when null removal fails");
    }

    @Test
    void removeFromWrappedList_behavesIdentically() {
        // Act
        boolean removed = wrappedList.remove(Integer.valueOf(20));
        // Assert
        assertTrue(removed, "remove(Object) should work on a wrapped ConcurrentList");
        assertEquals(2, wrappedList.size(), "Size must reflect the removal");
        assertFalse(wrappedList.contains(20), "Removed element must no longer be present");
    }

    @Test
    void removeFromWrappedList_nonExistingElement_returnsFalse() {
        // Act
        boolean removed = wrappedList.remove(Integer.valueOf(999));
        // Assert
        assertFalse(removed, "Removing a non‑existing element should return false");
        assertEquals(3, wrappedList.size(), "Size must stay unchanged");
    }

    @Test
    void removeFromEmptyList_returnsFalse_andLeavesListEmpty() {
        List<String> empty = new ConcurrentList<>();
        assertTrue(empty.isEmpty(), "Pre‑condition: list should be empty");
        boolean removed = empty.remove("any");
        assertFalse(removed, "remove on an empty list must return false");
        assertTrue(empty.isEmpty(), "List must remain empty after failed removal");
    }

    @Test
    void removeUnderlyingListThrowsUnsupportedOperationException_propagates() {
        @SuppressWarnings("unchecked")
        List<String> mock = mock(List.class);
        when(mock.remove(any())).thenThrow(new UnsupportedOperationException("not supported"));
        ConcurrentList<String> cl = new ConcurrentList<>(mock);
        assertThrows(UnsupportedOperationException.class, () -> cl.remove("test"), "UnsupportedOperationException should be propagated");
    }

    @Test
    void removeUnderlyingListThrowsRuntimeException_propagates() {
        @SuppressWarnings("unchecked")
        List<String> mock = mock(List.class);
        when(mock.remove(any())).thenThrow(new RuntimeException("runtime error"));
        ConcurrentList<String> cl = new ConcurrentList<>(mock);
        assertThrows(RuntimeException.class, () -> cl.remove("error"), "RuntimeException should be propagated");
    }

    @Test
    void removeUnderlyingListThrowsIllegalStateException_propagates() {
        @SuppressWarnings("unchecked")
        List<String> mock = mock(List.class);
        when(mock.remove(any())).thenThrow(new IllegalStateException("illegal state"));
        ConcurrentList<String> cl = new ConcurrentList<>(mock);
        assertThrows(IllegalStateException.class, () -> cl.remove("illegalState"), "IllegalStateException should be propagated");
    }

    @Test
    void removeUnderlyingListThrowsClassCastException_propagates() {
        @SuppressWarnings("unchecked")
        List<String> mock = mock(List.class);
        when(mock.remove(any())).thenThrow(new ClassCastException("bad cast"));
        ConcurrentList<String> cl = new ConcurrentList<>(mock);
        assertThrows(ClassCastException.class, () -> cl.remove("classCast"), "ClassCastException should be propagated");
    }

    @Test
    void removeUnderlyingListThrowsNullPointerException_propagates() {
        @SuppressWarnings("unchecked")
        List<String> mock = mock(List.class);
        when(mock.remove(any())).thenThrow(new NullPointerException("null pointer"));
        ConcurrentList<String> cl = new ConcurrentList<>(mock);
        assertThrows(NullPointerException.class, () -> cl.remove("nullPointer"), "NullPointerException should be propagated");
    }

    @Test
    void removeUnderlyingListThrowsAssertionError_propagates() {
        @SuppressWarnings("unchecked")
        List<String> mock = mock(List.class);
        when(mock.remove(any())).thenThrow(new AssertionError("assertion error"));
        ConcurrentList<String> cl = new ConcurrentList<>(mock);
        assertThrows(AssertionError.class, () -> cl.remove("triggerError"), "AssertionError should be propagated");
    }

    @Test
    void removeWithNullBackingList_throwsNullPointerException() {
        // The constructor accepts a null backing list; the NPE should surface on remove().
        ConcurrentList<String> cl = new ConcurrentList<>(null);
        assertThrows(NullPointerException.class, () -> cl.remove("anyValue"), "Calling remove on a ConcurrentList with a null internal list must throw NPE");
    }

    @Test
    void removeDuplicateFirstOccurrence_onlyFirstIsRemoved() {
        ConcurrentList<String> dup = new ConcurrentList<>();
        dup.add("duplicate");
        dup.add("duplicate");
        dup.add("other");
        assertEquals(3, dup.size());
        boolean removed = dup.remove("duplicate");
        assertTrue(removed, "remove should return true for existing duplicate element");
        assertEquals(2, dup.size(), "Size should decrease by one");
        // Only one "duplicate" should remain
        assertEquals(1, Collections.frequency(dup, "duplicate"));
        // The remaining element order must stay intact
        assertEquals("duplicate", dup.get(0));
        assertEquals("other", dup.get(1));
    }

    @Test
    void removeEqualButDifferentInstance_removesMatchingElement() {
        ConcurrentList<Person> persons = new ConcurrentList<>();
        Person john = new Person("John", 30);
        persons.add(john);
        persons.add(new Person("Jane", 25));
        // New instance with same state as 'john'
        Person sameJohn = new Person("John", 30);
        boolean removed = persons.remove(sameJohn);
        assertTrue(removed, "remove should succeed when an equal (but not identical) element exists");
        assertEquals(1, persons.size(), "List size should decrease after removal");
        assertFalse(persons.contains(john), "Original instance should no longer be present");
    }

    @Test
    void removeWithIncompatibleType_returnsFalse_andLeavesListUnchanged() {
        ConcurrentList<String> strings = new ConcurrentList<>();
        strings.add("alpha");
        strings.add("beta");
        int originalSize = strings.size();
        // Attempt to remove an Integer from a List<String>
        boolean removed = strings.remove(Integer.valueOf(123));
        assertFalse(removed, "remove with incompatible type must return false");
        assertEquals(originalSize, strings.size(), "List size must stay unchanged");
    }

    @Test
    void removeMultipleNulls_removesOnlyFirstNull() {
        ConcurrentList<String> withNulls = new ConcurrentList<>();
        withNulls.add(null);
        withNulls.add("first");
        withNulls.add(null);
        withNulls.add("second");
        assertEquals(4, withNulls.size());
        boolean removed = withNulls.remove(null);
        assertTrue(removed, "remove(null) should return true when nulls are present");
        assertEquals(3, withNulls.size(), "Size should decrease by one");
        // Verify that exactly one null remains
        assertEquals(1, Collections.frequency(withNulls, null), "One null should remain after removal");
        // Ensure order of non‑null elements is preserved
        assertEquals("first", withNulls.get(0));
        assertEquals("second", withNulls.get(2));
    }

    /* --------------------------------------------------------------
     * Parameterised test for the simple string scenarios from JSON.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => element=''{0}''")
    @ValueSource(strings = { "apple", "banana" })
    void removeStringScenarios(String element) {
        // Prepare a list containing "apple" but not "banana"
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.add("apple");
        cl.add("orange");
        boolean expected = "apple".equals(element);
        boolean actual = cl.remove(element);
        assertEquals(expected, actual, () -> "remove(\"" + element + "\") should return " + expected);
        if (expected) {
            assertFalse(cl.contains(element), "Element should be absent after successful removal");
        } else {
            assertTrue(cl.contains("apple"), "List must remain unchanged when element is absent");
        }
    }
}
