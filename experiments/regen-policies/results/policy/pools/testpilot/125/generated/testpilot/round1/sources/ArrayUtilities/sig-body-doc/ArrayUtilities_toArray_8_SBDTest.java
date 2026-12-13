package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ArrayUtilities_toArray_8_SBDTest {

    @Test
    public void testToArray() {
        // 1. Simple type: Integer
        List<Integer> intList = Arrays.asList(1, 2, 3);
        Integer[] intArray = ArrayUtilities.toArray(Integer.class, intList);
        assertNotNull("Resulting array should not be null", intArray);
        assertEquals("Array length should match collection size", 3, intArray.length);
        assertArrayEquals("Array contents should match the list order", new Integer[]{1, 2, 3}, intArray);
        assertTrue("Array type should be Integer[]", intArray.getClass() == Integer[].class);

        // 2. Custom type
        class Person {
            final String name;
            Person(String name) { this.name = name; }
        }
        List<Person> people = new ArrayList<>();
        people.add(new Person("Alice"));
        people.add(new Person("Bob"));
        Person[] personArray = ArrayUtilities.toArray(Person.class, people);
        assertNotNull("Person array should not be null", personArray);
        assertEquals("Person array length should be 2", 2, personArray.length);
        assertEquals("First element name should be Alice", "Alice", personArray[0].name);
        assertEquals("Second element name should be Bob", "Bob", personArray[1].name);
        assertTrue("Array type should be Person[]", personArray.getClass() == Person[].class);

        // 3. Empty collection
        List<String> emptyList = Collections.emptyList();
        String[] emptyArray = ArrayUtilities.toArray(String.class, emptyList);
        assertNotNull("Empty array should not be null", emptyArray);
        assertEquals("Empty array length should be 0", 0, emptyArray.length);
        assertTrue("Empty array type should be String[]", emptyArray.getClass() == String[].class);
    }
}
