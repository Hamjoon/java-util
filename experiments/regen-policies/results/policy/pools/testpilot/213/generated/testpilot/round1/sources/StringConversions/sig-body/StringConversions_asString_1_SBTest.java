package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_asString_1_SBTest {

    // A simple custom class with an overridden toString()
    private static class Person {
        private final String name;
        private final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public String toString() {
            return "Person{name='" + name + "', age=" + age + '}';
        }
    }

    @Test
    public void testAsString() {
        // null input should return null
        assertNull("asString(null) should return null", StringConversions.asString(null));

        // String input should return the same string
        String original = "Hello, World!";
        assertSame("asString(String) should return the same instance", original,
                StringConversions.asString(original));

        // Integer input should return its string representation
        Integer intObj = 42;
        assertEquals("asString(Integer) should return its toString()", "42",
                StringConversions.asString(intObj));

        // Boolean input should return its string representation
        Boolean boolObj = Boolean.TRUE;
        assertEquals("asString(Boolean) should return its toString()", "true",
                StringConversions.asString(boolObj));

        // Custom object with overridden toString()
        Person person = new Person("Alice", 30);
        String expectedPersonString = "Person{name='Alice', age=30}";
        assertEquals("asString(custom object) should use overridden toString()", expectedPersonString,
                StringConversions.asString(person));

        // Array input – default toString() of an array is its identity hash code string
        int[] intArray = {1, 2, 3};
        String arrayString = StringConversions.asString(intArray);
        assertNotNull("asString(array) should not be null", arrayString);
        // The exact format is implementation‑dependent, but it must contain the class name and '@'
        assertTrue("asString(array) should look like an array's default toString()", 
                arrayString.matches("\\[I@\\p{XDigit}+"));
    }
}
