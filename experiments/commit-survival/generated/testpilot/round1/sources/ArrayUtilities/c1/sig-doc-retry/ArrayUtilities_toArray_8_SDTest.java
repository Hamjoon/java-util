package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ArrayUtilities_toArray_8_SDTest {

    /** Simple POJO used for testing generic array conversion. */
    public static class Person {
        private final String name;
        Person(String name) { this.name = name; }
        public String getName() { return name; }
        @Override public boolean equals(Object o) {
            return (o instanceof Person) && Objects.equals(name, ((Person) o).name);
        }
        @Override public int hashCode() { return Objects.hash(name); }
    }

    @Test
    public void testToArray() {
        // ----- Test with a collection of Strings -----
        List<String> stringList = Arrays.asList("alpha", "beta", "gamma");
        String[] stringArray = ArrayUtilities.toArray(String.class, stringList);
        assertNotNull("Resulting array must not be null", stringArray);
        assertEquals("Array length must match collection size", stringList.size(), stringArray.length);
        assertArrayEquals("Array contents must match the original collection",
                stringList.toArray(new String[0]), stringArray);
        assertEquals("Component type must be String", String.class, stringArray.getClass().getComponentType());

        // ----- Test with a collection of Integers (wrapper type) -----
        List<Integer> intList = Arrays.asList(1, 2, 3, 4);
        Integer[] intArray = ArrayUtilities.toArray(Integer.class, intList);
        assertNotNull(intArray);
        assertEquals(intList.size(), intArray.length);
        assertArrayEquals(intList.toArray(new Integer[0]), intArray);
        assertEquals(Integer.class, intArray.getClass().getComponentType());

        // ----- Test with a collection of custom objects (Person) -----
        List<Person> people = Arrays.asList(new Person("Alice"), new Person("Bob"));
        Person[] personArray = ArrayUtilities.toArray(Person.class, people);
        assertNotNull(personArray);
        assertEquals(people.size(), personArray.length);
        assertArrayEquals(people.toArray(new Person[0]), personArray);
        assertEquals(Person.class, personArray.getClass().getComponentType());

        // ----- Test that an incompatible element causes an exception -----
        List<Object> mixed = new ArrayList<>();
        mixed.add("string");
        mixed.add(123); // Integer, not a String
        try {
            ArrayUtilities.toArray(String.class, mixed);
            fail("Expected an exception when collection contains incompatible element types");
        } catch (ArrayStoreException | ClassCastException expected) {
            // Expected path – the implementation may throw either exception type.
        }

        // ----- Test that a null collection returns an empty array of the requested type -----
        String[] empty = ArrayUtilities.toArray(String.class, null);
        assertNotNull(empty);
        assertEquals(0, empty.length);
        assertEquals(String.class, empty.getClass().getComponentType());
    }
}
