package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CompactSet_add_Test {

    /**
     * The CompactSet instance used in the tests.
     */
    private CompactSet<String> set;

    /**
     * Simple POJO used to test custom equals/hashCode handling.
     */
    static final class Person {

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
            Person p = (Person) o;
            return age == p.age && name.equals(p.name);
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
        // A fresh, default CompactSet for every test method.
        set = new CompactSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the set to help the GC and to guarantee no
        // accidental state leakage between tests.
        if (set != null) {
            set.clear();
        }
    }

    @Test
    @DisplayName("add(E) returns true for a brand‑new element")
    void testAddReturnsTrueForNewElement() {
        // given
        String element = "alpha";
        // when
        boolean added = set.add(element);
        // then
        assertTrue(added, "add should return true when the element is not already present");
        assertTrue(set.contains(element), "set must contain the newly added element");
        assertEquals(1, set.size(), "size should be 1 after adding a single element");
    }

    @Test
    @DisplayName("add(E) returns false for a duplicate element")
    void testAddReturnsFalseForDuplicateElement() {
        // given
        String element = "beta";
        assertTrue(set.add(element), "first insertion must succeed");
        // when
        boolean addedAgain = set.add(element);
        // then
        assertFalse(addedAgain, "add should return false when the element is already present");
        assertEquals(1, set.size(), "size must remain unchanged after attempting to add a duplicate");
    }

    @Test
    @DisplayName("add(E) correctly updates size for multiple distinct elements")
    void testAddMultipleDistinctElements() {
        // given
        String[] elements = { "one", "two", "three", "four" };
        // when
        for (String e : elements) {
            assertTrue(set.add(e), "each distinct element must be added successfully");
        }
        // then
        assertEquals(elements.length, set.size(), "size must equal the number of distinct elements added");
        for (String e : elements) {
            assertTrue(set.contains(e), "set must contain element '" + e + "'");
        }
    }

    @Test
    @DisplayName("add(E) handles null values according to Set contract")
    void testAddNullElement() {
        // The Set interface permits a single null element. CompactSet delegates to
        // CompactMap which also supports null keys, so we expect the same behaviour.
        // If the implementation ever changes, this test will surface the regression.
        // when
        boolean firstAdd = set.add(null);
        boolean secondAdd = set.add(null);
        // then
        assertTrue(firstAdd, "first addition of null should return true");
        assertFalse(secondAdd, "second addition of null should return false (duplicate)");
        assertTrue(set.contains(null), "set must report containing null after it is added");
        assertEquals(1, set.size(), "size must be 1 after adding null once");
    }

    @Test
    @DisplayName("add(E) does not affect other elements when adding a duplicate")
    void testAddDuplicateDoesNotAffectOtherElements() {
        // given
        set.add("x");
        set.add("y");
        int sizeBefore = set.size();
        // when
        // duplicate
        boolean added = set.add("x");
        // then
        assertFalse(added, "adding a duplicate must return false");
        assertEquals(sizeBefore, set.size(), "size must stay the same after a duplicate add");
        assertTrue(set.contains("x"));
        assertTrue(set.contains("y"));
    }

    @Test
    @DisplayName("add(E) after removal – element can be added again")
    void testAddAfterRemoval() {
        String element = "banana";
        assertTrue(set.add(element), "initial add must succeed");
        assertTrue(set.remove(element), "removal must succeed");
        assertFalse(set.contains(element), "set should no longer contain the element after removal");
        boolean addedAgain = set.add(element);
        assertTrue(addedAgain, "adding after removal should return true");
        assertTrue(set.contains(element), "element must be present after re‑add");
        assertEquals(1, set.size(), "size should be 1 after re‑adding the element");
    }

    @Test
    @DisplayName("add(E) after clear – set behaves like a fresh instance")
    void testAddAfterClear() {
        Integer element = 123;
        // Use a CompactSet<Integer> to verify generic handling
        CompactSet<Integer> intSet = new CompactSet<>();
        assertTrue(intSet.add(element), "first add on empty set must return true");
        intSet.clear();
        assertEquals(0, intSet.size(), "size must be 0 after clear");
        boolean addedAfterClear = intSet.add(element);
        assertTrue(addedAfterClear, "add after clear should return true");
        assertEquals(1, intSet.size(), "size must be 1 after adding post‑clear");
    }

    @Test
    @DisplayName("add(E) with equal but distinct String objects")
    void testAddEqualButDistinctStringObject() {
        String literal = "pear";
        // distinct instance, same content
        String distinct = new String("pear");
        assertTrue(set.add(literal), "first insertion of literal must return true");
        boolean addedDistinct = set.add(distinct);
        assertFalse(addedDistinct, "adding a distinct String with same content must return false");
        assertEquals(1, set.size(), "size must remain 1");
    }

    @ParameterizedTest(name = "add(Integer) – first add: {0} => true, second add => false")
    @CsvSource({ "42, true, false" })
    @DisplayName("add(E) with Integer generic type")
    void testAddIntegerGeneric(int value, boolean firstExpected, boolean secondExpected) {
        CompactSet<Integer> intSet = new CompactSet<>();
        assertEquals(firstExpected, intSet.add(value), "first insertion should match expectation");
        assertEquals(secondExpected, intSet.add(value), "second insertion should match expectation");
        assertEquals(1, intSet.size(), "size must be 1 after duplicate attempts");
    }

    @Test
    @DisplayName("add(E) with custom objects that override equals/hashCode")
    void testAddCustomObjectWithEqualsAndHashCode() {
        CompactSet<Person> personSet = new CompactSet<>();
        Person alice1 = new Person("Alice", 30);
        // equal to alice1
        Person alice2 = new Person("Alice", 30);
        Person bob = new Person("Bob", 25);
        // first Alice
        assertTrue(personSet.add(alice1), "first insertion of Alice should return true");
        // duplicate Alice (different instance but equal)
        assertFalse(personSet.add(alice2), "second insertion of equal Alice should return false");
        // distinct Bob
        assertTrue(personSet.add(bob), "insertion of different Person (Bob) should return true");
        assertEquals(2, personSet.size(), "set should contain exactly two distinct Person objects");
        assertTrue(personSet.contains(alice1), "set must contain Alice");
        assertTrue(personSet.contains(bob), "set must contain Bob");
    }

    @Test
    @DisplayName("bulk distinct additions and duplicate detection")
    void testBulkDistinctAdditions() {
        String[] distinct = { "elem0", "elem1", "elem2" };
        for (String e : distinct) {
            assertTrue(set.add(e), "adding distinct element '" + e + "' must return true");
        }
        // duplicate of the first element
        assertFalse(set.add("elem0"), "re‑adding an existing element must return false");
        assertEquals(distinct.length, set.size(), "size must equal number of distinct elements");
        for (String e : distinct) {
            assertTrue(set.contains(e), "set must still contain '" + e + "'");
        }
    }
}