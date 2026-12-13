package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ArrayUtilities_toArray_8_SDTest {

    /** Simple POJO used for type‑specific array conversion testing. */
    public static class Person {
        private final String name;
        public Person(String name) { this.name = name; }
        public String getName() { return name; }
        @Override public boolean equals(Object o) {
            return (o instanceof Person) && Objects.equals(name, ((Person)o).name);
        }
        @Override public int hashCode() { return Objects.hash(name); }
        @Override public String toString() { return "Person[" + name + "]"; }
    }

    @Test
    public void testToArray() {
        // ----- Test conversion of a List<String> to a String[] -----
        List<String> stringList = Arrays.asList("alpha", "beta", "gamma");
        String[] stringArray = ArrayUtilities.toArray(String.class, stringList);
        assertNotNull("Resulting array must not be null", stringArray);
        assertEquals("Array length must match collection size", stringList.size(), stringArray.length);
        assertArrayEquals("Array contents must match the original collection", stringList.toArray(new String[0]), stringArray);
        assertEquals("Component type must be String", String.class, stringArray.getClass().getComponentType());

        // ----- Test conversion of a List<Person> to a Person[] -----
        List<Person> personList = new ArrayList<>();
        personList.add(new Person("John"));
        personList.add(new Person("Jane"));
        Person[] personArray = ArrayUtilities.toArray(Person.class, personList);
        assertNotNull("Person array must not be null", personArray);
        assertEquals("Person array length must match collection size", personList.size(), personArray.length);
        assertArrayEquals("Person array contents must match the original collection", personList.toArray(new Person[0]), personArray);
        assertEquals("Component type must be Person", Person.class, personArray.getClass().getComponentType());

        // ----- Test conversion of an empty collection -----
        List<Integer> emptyList = Collections.emptyList();
        Integer[] emptyArray = ArrayUtilities.toArray(Integer.class, emptyList);
        assertNotNull("Empty array must not be null", emptyArray);
        assertEquals("Empty array length must be zero", 0, emptyArray.length);
        assertEquals("Component type of empty array must be Integer", Integer.class, emptyArray.getClass().getComponentType());
    }
}
