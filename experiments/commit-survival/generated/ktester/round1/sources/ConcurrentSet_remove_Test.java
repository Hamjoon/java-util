package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Constructor;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_remove_Test {

    /* --------------------------------------------------------------------- *
     *  Helper class used in test 9
     * --------------------------------------------------------------------- */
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
            return age == person.age && Objects.equals(name, person.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }

        @Override
        public String toString() {
            return "Person{name='" + name + '\'' + ", age=" + age + '}';
        }
    }

    static Stream<Arguments> existingElementProvider() {
        return Stream.of(Arguments.of(42), // distinct instance with same value
        Arguments.of(new Integer(42)));
    }

    static Stream<Arguments> nonExistingElementProvider() {
        return Stream.of(Arguments.of(99), Arguments.of("z"));
    }

    @Test
    void shouldRemoveExistingElementAndReturnTrue() {
        // given
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(42);
        assertTrue(set.contains(42), "Pre‑condition: element must be present");
        // when
        boolean result = set.remove(42);
        // then
        assertTrue(result, "remove() should return true for an existing element");
        assertFalse(set.contains(42), "Element must no longer be present after removal");
        assertEquals(0, set.size(), "Set size must be updated after removal");
    }

    @Test
    void shouldReturnFalseWhenRemovingNonExistingElement() {
        // given
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        assertFalse(set.contains("z"), "Pre‑condition: element must not be present");
        // when
        boolean result = set.remove("z");
        // then
        assertFalse(result, "remove() should return false when element is absent");
        assertEquals(3, set.size(), "Set size must stay unchanged");
        assertTrue(set.containsAll(Arrays.asList("a", "b", "c")), "Existing elements must remain untouched");
    }

    @Test
    void shouldHandleNullElementCorrectly() {
        // given
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add(null);
        assertTrue(set.contains(null), "Pre‑condition: null must be stored");
        // when
        boolean result = set.remove(null);
        // then
        assertTrue(result, "remove(null) should return true when null is present");
        assertFalse(set.contains(null), "Null must no longer be present after removal");
        assertTrue(set.isEmpty(), "Set should be empty after removing the only element");
    }

    @Test
    void removeShouldDelegateToRemoveAllWhenUsedByRemoveAllImplementation() {
        // given
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList(1, 2, 3, 4));
        Collection<Integer> toRemove = Arrays.asList(2, 4);
        // sanity check
        assertTrue(set.containsAll(toRemove), "Pre‑condition: elements to be removed must exist");
        // when
        boolean modified = set.removeAll(toRemove);
        // then
        assertTrue(modified, "removeAll should report modification");
        assertFalse(set.contains(2), "Element 2 must be removed");
        assertFalse(set.contains(4), "Element 4 must be removed");
        assertTrue(set.containsAll(Arrays.asList(1, 3)), "Only the non‑removed elements should remain");
        assertEquals(2, set.size(), "Set size must reflect remaining elements");
    }

    @Test
    void shouldThrowClassCastExceptionWhenRemovingObjectOfIncompatibleType() {
        // given
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(10);
        // when / then
        assertThrows(ClassCastException.class, () -> set.remove("not-an-integer"), "remove() should propagate ClassCastException for incompatible types");
    }

    /**
     * 1. remove existing element **
     */
    @ParameterizedTest(name = "[{index}] remove existing {0}")
    @MethodSource("existingElementProvider")
    void shouldRemoveExistingElement(Object element) {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        set.add(element);
        assertTrue(set.contains(element), "Pre‑condition: element must be present");
        boolean removed = set.remove(element);
        assertTrue(removed, "remove() must return true for an existing element");
        assertFalse(set.contains(element), "Element should no longer be present");
    }

    /**
     * 2. remove non‑existing element **
     */
    @ParameterizedTest(name = "[{index}] remove non‑existing {0}")
    @MethodSource("nonExistingElementProvider")
    void shouldReturnFalseWhenRemovingNonExisting(Object element) {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        assertFalse(set.contains(element), "Pre‑condition: element must be absent");
        boolean removed = set.remove(element);
        assertFalse(removed, "remove() must return false for a missing element");
        assertEquals(3, set.size(), "Set size must stay unchanged");
    }

    /**
     * 3. remove null element – present **
     */
    @Test
    void shouldRemoveNullWhenPresent() {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        set.add(null);
        assertTrue(set.contains(null), "Pre‑condition: null must be present");
        boolean removed = set.remove(null);
        assertTrue(removed, "remove(null) must return true when null is present");
        assertFalse(set.contains(null), "Null must be removed");
        assertTrue(set.isEmpty(), "Set should be empty after removing the only element");
    }

    /**
     * 4. remove null element – absent **
     */
    @Test
    void shouldReturnFalseWhenRemovingNullAbsent() {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        assertFalse(set.contains(null), "Pre‑condition: set must not contain null");
        boolean removed = set.remove(null);
        assertFalse(removed, "remove(null) must return false when null is absent");
        assertTrue(set.isEmpty(), "Set should still be empty");
    }

    /**
     * 5. remove from empty set **
     */
    @Test
    void shouldReturnFalseWhenRemovingFromEmptySet() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        assertTrue(set.isEmpty(), "Pre‑condition: set is empty");
        boolean removed = set.remove(42);
        assertFalse(removed, "remove() on empty set must return false");
        assertTrue(set.isEmpty(), "Set must remain empty");
    }

    /**
     * 6. remove same element twice **
     */
    @Test
    void shouldReturnTrueThenFalseWhenRemovingSameElementTwice() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(42);
        assertTrue(set.contains(42), "Pre‑condition: element present");
        // first removal
        boolean first = set.remove(42);
        assertTrue(first, "First removal should return true");
        assertFalse(set.contains(42), "Element must be gone after first removal");
        // second removal
        boolean second = set.remove(42);
        assertFalse(second, "Second removal should return false");
    }

    /**
     * 7. remove element of compatible superclass type **
     */
    @Test
    void shouldReturnFalseWhenRemovingDifferentSubclassInstance() {
        // Set is declared as Set<Number> and contains an Integer
        ConcurrentSet<Number> set = new ConcurrentSet<>();
        // autoboxed Integer
        set.add(10);
        assertTrue(set.contains(10), "Pre‑condition: Integer 10 present");
        // Attempt to remove a Long with the same numeric value
        boolean removed = set.remove(10L);
        assertFalse(removed, "Removing a Long from a Set<Number> that holds an Integer must return false");
        assertTrue(set.contains(10), "Original Integer must still be present");
    }

    /**
     * 8. remove after clear **
     */
    @Test
    void shouldReturnFalseWhenRemovingAfterClear() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(42);
        set.clear();
        assertTrue(set.isEmpty(), "Pre‑condition: set cleared");
        boolean removed = set.remove(42);
        assertFalse(removed, "remove() after clear must return false");
    }

    /**
     * 9. remove custom object with overridden equals **
     */
    @Test
    void shouldRemoveCustomObjectWithEqualState() {
        ConcurrentSet<Person> set = new ConcurrentSet<>();
        Person alice = new Person("Alice", 30);
        set.add(alice);
        assertTrue(set.contains(alice), "Pre‑condition: Person Alice present");
        // New instance with same state
        Person equalAlice = new Person("Alice", 30);
        boolean removed = set.remove(equalAlice);
        assertTrue(removed, "remove() should succeed for equal (but distinct) Person");
        assertFalse(set.contains(alice), "Original instance must be removed");
        assertTrue(set.isEmpty(), "Set should be empty after removal");
    }

    /**
     * 10. remove with incompatible type (ClassCastException) **
     */
    @Test
    void shouldThrowClassCastExceptionForIncompatibleRemoval() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(1);
        assertTrue(set.contains(1), "Pre‑condition: Integer present");
        assertThrows(ClassCastException.class, () -> set.remove("string"), "Removing a String from a ConcurrentSet<Integer> must throw ClassCastException");
    }
}
