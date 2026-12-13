package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_contains_Test {

    /**
     * Set used by the majority of tests – created in {@link #setupBeforeEach()}
     */
    private NavigableSet<String> set;

    /**
     * Comparator that orders strings by length, treating {@code null} as the smallest value
     */
    private static final Comparator<String> LENGTH_COMPARATOR = Comparator.comparingInt(s -> s == null ? 0 : s.length());

    /**
     * Helper class used to test equality based on a comparator (or natural
     * ordering) rather than {@code equals}. Two {@code Person} instances with
     * the same {@code id} are considered equal by the {@code compareTo}
     * implementation.
     */
    private static final class Person implements Comparable<Person> {

        private final int id;

        private final String name;

        Person(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public int compareTo(Person o) {
            return Integer.compare(this.id, o.id);
        }

        @Override
        public String toString() {
            return "Person{id=" + id + ", name='" + name + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural ordering) constructor for the majority of tests.
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared so that a fresh instance is used for the next test.
        if (set != null) {
            set.clear();
        }
    }

    private static Stream<Arguments> emptySetValuesProvider() {
        return Stream.of(Arguments.of("anyString"), Arguments.of(null));
    }

    @Test
    void containsShouldReturnTrueForElementsThatWereAdded() {
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add("cherry"));
        assertTrue(set.contains("apple"));
        assertTrue(set.contains("banana"));
        assertTrue(set.contains("cherry"));
        assertFalse(set.contains("date"));
    }

    @Test
    void containsShouldHandleNullElement() {
        assertTrue(set.add(null));
        assertTrue(set.add("orange"));
        assertTrue(set.contains(null), "Set must report that it contains the masked null element");
        assertTrue(set.contains("orange"));
        assertFalse(set.contains("pear"));
    }

    @Test
    void containsAfterRemovalShouldReflectCurrentState() {
        set.add("alpha");
        set.add("beta");
        set.add(null);
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains(null));
        // Remove a regular element
        assertTrue(set.remove("alpha"));
        assertFalse(set.contains("alpha"));
        // Remove the null element
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
    }

    @Test
    void containsWorksWhenSetIsCreatedFromACollection() {
        Collection<String> initial = Arrays.asList("x", "y", null, "z");
        NavigableSet<String> fromCollection = new ConcurrentNavigableSetNullSafe<>(initial);
        assertEquals(4, fromCollection.size());
        assertTrue(fromCollection.containsAll(initial));
        assertTrue(fromCollection.contains(null));
        assertTrue(fromCollection.contains("y"));
        assertFalse(fromCollection.contains("non‑existent"));
    }

    @Test
    void containsWorksWithCustomComparator() {
        // Use the length‑based comparator – this also tests that null handling is independent of ordering.
        NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(LENGTH_COMPARATOR);
        // length 4
        assertTrue(lengthSet.add("kiwi"));
        // length 5
        assertTrue(lengthSet.add("apple"));
        // treated as length 0
        assertTrue(lengthSet.add(null));
        // length 6
        assertTrue(lengthSet.add("banana"));
        // Verify contains for each inserted element
        assertTrue(lengthSet.contains(null));
        assertTrue(lengthSet.contains("kiwi"));
        assertTrue(lengthSet.contains("apple"));
        assertTrue(lengthSet.contains("banana"));
        // Verify a value that was never added is not reported as present
        assertFalse(lengthSet.contains("pear"));
    }

    @Test
    void containsShouldReturnFalseForNullWhenNullWasNeverAdded() {
        set.add("one");
        set.add("two");
        assertFalse(set.contains(null), "Null was never added, so contains(null) must be false");
    }

    @Test
    void containsIsConsistentAfterMultipleAddsAndRemoves() {
        // Add a mixture of values including null
        for (int i = 0; i < 10; i++) {
            set.add("val" + i);
        }
        set.add(null);
        // Remove a few values
        set.remove("val3");
        set.remove("val7");
        set.remove(null);
        // Verify the current state
        for (int i = 0; i < 10; i++) {
            if (i == 3 || i == 7) {
                assertFalse(set.contains("val" + i));
            } else {
                assertTrue(set.contains("val" + i));
            }
        }
        assertFalse(set.contains(null));
    }

    /**
     * Parameterized test for an empty set. Verifies that {@code contains}
     * returns {@code false} for any element (including {@code null}) when the
     * set has never had elements added.
     */
    @ParameterizedTest(name = "empty set contains({0}) → false")
    @MethodSource("emptySetValuesProvider")
    void containsOnEmptySetShouldReturnFalse(Object candidate) {
        // The set is freshly created by @BeforeEach and therefore empty.
        assertFalse(set.contains(candidate));
    }

    /**
     * Verifies that a {@code ClassCastException} is thrown when the set is
     * typed to {@code String} but {@code contains} is invoked with an
     * incompatible type (e.g., {@code Integer}).
     */
    @Test
    void containsWithMismatchedTypeShouldThrowClassCastException() {
        set.add("hello");
        // The internal ConcurrentSkipListSet will attempt to cast the argument
        // to the generic type, leading to a ClassCastException.
        assertThrows(ClassCastException.class, () -> set.contains(42));
    }

    /**
     * Ensures that {@code contains} works correctly when equality is defined
     * by the set's comparator (or natural ordering). Adding a {@code Person}
     * with {@code id=1} and then checking for another {@code Person} with the
     * same {@code id} but a different {@code name} must return {@code true}.
     */
    @Test
    void containsWithElementEqualByComparatorButDifferentInstance() {
        NavigableSet<Person> personSet = new ConcurrentNavigableSetNullSafe<>();
        Person alice = new Person(1, "Alice");
        // same id, different name
        Person bob = new Person(1, "Bob");
        assertTrue(personSet.add(alice), "Adding the first Person should succeed");
        // Even though 'bob' is a different object, the natural ordering (by id) deems them equal.
        assertTrue(personSet.contains(bob), "Set should contain an element equal by comparator");
    }

    /**
     * Explicit test for the scenario where a null element has been added
     * and {@code contains(null)} must return {@code true}.
     */
    @Test
    void containsReturnsTrueWhenNullElementHasBeenAdded() {
        assertTrue(set.add(null), "Adding null should succeed");
        assertTrue(set.contains(null), "contains(null) must be true after null has been added");
    }

    /**
     * Explicit test for the scenario where null has never been added.
     * The set contains only non‑null elements, therefore {@code contains(null)}
     * must return {@code false}.
     */
    @Test
    void containsReturnsFalseWhenNullNeverAdded() {
        set.add("alpha");
        set.add("beta");
        assertFalse(set.contains(null), "contains(null) must be false when null was never added");
    }
}
