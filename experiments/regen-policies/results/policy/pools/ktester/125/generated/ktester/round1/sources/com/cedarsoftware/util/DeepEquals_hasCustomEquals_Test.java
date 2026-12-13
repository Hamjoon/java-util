package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.DayOfWeek;

@ExtendWith(MockitoExtension.class)
class DeepEquals_hasCustomEquals_Test {

    /**
     * A class that overrides {@code equals(Object)}.
     */
    private static final class CustomEqualsClass {

        private final int id;

        CustomEqualsClass(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomEqualsClass))
                return false;
            return id == ((CustomEqualsClass) o).id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }
    }

    /**
     * A class that does NOT override {@code equals(Object)} – it inherits the implementation from {@code Object}.
     */
    @SuppressWarnings("unused")
    private static final class NoEqualsClass {

        private final String name;

        NoEqualsClass(String name) {
            this.name = name;
        }
    }

    /**
     * Person overrides {@code equals(Object)} – used for the JSON‑driven tests.
     */
    static class Person {

        int id;

        Person(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            return id == ((Person) o).id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }
    }

    /**
     * Empty does not override {@code equals}.
     */
    static class Empty {

        String name;
    }

    /**
     * Employee extends Person and therefore inherits the custom {@code equals}.
     */
    static class Employee extends Person {

        Employee(int id) {
            super(id);
        }
    }

    /**
     * Interface that explicitly declares an {@code equals(Object)} method.
     */
    interface MyEqualsInterface {

        boolean equals(Object o);
    }

    /**
     * Abstract class that overrides {@code equals}.
     */
    abstract static class AbstractPerson {

        @Override
        public boolean equals(Object o) {
            // dummy implementation
            return true;
        }
    }

    /**
     * Class that overloads {@code equals} with a different signature but does NOT override {@code Object.equals(Object)}.
     */
    static class OverloadedEqualsOnly {

        public boolean equals(OverloadedEqualsOnly o) {
            return true;
        }
    }

    /**
     * Subclass of {@link Empty} that does not introduce its own {@code equals}.
     */
    static class SubEmpty extends Empty {
    }

    /**
     * Final class that overrides {@code equals}.
     */
    static final class CustomFinal {

        @Override
        public boolean equals(Object o) {
            return true;
        }
    }

    private static Stream<Arguments> provideClassesWithExpectedResult() {
        return Stream.of(// Custom Equals Detection group
        Arguments.of(Person.class, true), Arguments.of(Empty.class, false), Arguments.of(Employee.class, true), Arguments.of(Runnable.class, false), Arguments.of(Integer.class, true), Arguments.of(int[].class, false), // replaced Day.class with DayOfWeek.class
        Arguments.of(DayOfWeek.class, true), // Additional Custom Equals Detection group
        Arguments.of(String.class, true), Arguments.of(ArrayList.class, true), Arguments.of(HashMap.class, true), Arguments.of(MyEqualsInterface.class, true), Arguments.of(AbstractPerson.class, true), Arguments.of(OverloadedEqualsOnly.class, false), Arguments.of(SubEmpty.class, false), Arguments.of(CustomFinal.class, true), Arguments.of(Boolean.class, true), Arguments.of(LocalDate.class, true));
    }

    private static Stream<Arguments> provideClassesExpectingException() {
        return Stream.of(// Exception Scenarios group
        Arguments.of(int.class, NullPointerException.class), Arguments.of(void.class, NullPointerException.class));
    }

    @Test
    @DisplayName("hasCustomEquals returns true for a class that overrides equals")
    void testHasCustomEqualsWhenOverridden() {
        assertTrue(DeepEquals.hasCustomEquals(CustomEqualsClass.class), "CustomEqualsClass overrides equals, so hasCustomEquals should return true");
    }

    @Test
    @DisplayName("hasCustomEquals returns false for a class that does not override equals")
    void testHasCustomEqualsWhenNotOverridden() {
        assertFalse(DeepEquals.hasCustomEquals(NoEqualsClass.class), "NoEqualsClass does not override equals, so hasCustomEquals should return false");
    }

    @Test
    @DisplayName("hasCustomEquals returns true for standard JDK classes that override equals (e.g., String)")
    void testHasCustomEqualsWithStandardJdkClass() {
        assertTrue(DeepEquals.hasCustomEquals(String.class), "String overrides equals, so hasCustomEquals should return true");
    }

    @Test
    @DisplayName("hasCustomEquals returns false for java.lang.Object")
    void testHasCustomEqualsWithObjectClass() {
        assertFalse(DeepEquals.hasCustomEquals(Object.class), "Object does not override its own equals, so hasCustomEquals should return false");
    }

    @Test
    @DisplayName("hasCustomEquals throws NullPointerException when given null")
    void testHasCustomEqualsWithNull() {
        assertThrows(NullPointerException.class, () -> DeepEquals.hasCustomEquals(null), "Passing null should result in a NullPointerException");
    }

    /**
     * Parameterized test for all cases that expect a boolean result.
     */
    @ParameterizedTest(name = "[{index}] hasCustomEquals({0}) → {1}")
    @MethodSource("provideClassesWithExpectedResult")
    void testHasCustomEqualsBooleanResult(Class<?> clazz, boolean expected) {
        assertEquals(expected, DeepEquals.hasCustomEquals(clazz), () -> "Unexpected result for class " + clazz.getName());
    }

    /**
     * Parameterized test for cases that are expected to throw an exception
     * (e.g., primitive types or {@code void}).
     */
    @ParameterizedTest(name = "[{index}] hasCustomEquals({0}) throws {1}")
    @MethodSource("provideClassesExpectingException")
    void testHasCustomEqualsException(Class<?> clazz, Class<? extends Throwable> exception) {
        assertThrows(exception, () -> DeepEquals.hasCustomEquals(clazz), () -> "Expected " + exception.getSimpleName() + " for class " + clazz.getName());
    }
}
