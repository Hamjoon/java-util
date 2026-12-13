package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class ArrayUtilities_toArray_8_SDTest {

    // Simple POJO for testing non‑String types
    static class Person {
        final String name;
        Person(String name) { this.name = name; }
    }

    @Test
    public void testToArray() {
        // 1. Convert a List<String> to a String[]
        List<String> stringList = Arrays.asList("one", "two", "three");
        String[] stringArray = ArrayUtilities.toArray(String.class, stringList);
        assertArrayEquals(new String[]{"one", "two", "three"}, stringArray);

        // 2. Convert a List<Person> to a Person[]
        Person p1 = new Person("Alice");
        Person p2 = new Person("Bob");
        List<Person> personList = Arrays.asList(p1, p2);
        Person[] personArray = ArrayUtilities.toArray(Person.class, personList);
        assertNotNull(personArray);
        assertEquals(2, personArray.length);
        // verify that the same object references are preserved
        assertSame(p1, personArray[0]);
        assertSame(p2, personArray[1]);

        // 3. Convert an empty collection – should yield a non‑null empty array
        List<Integer> emptyList = Collections.emptyList();
        Integer[] intArray = ArrayUtilities.toArray(Integer.class, emptyList);
        assertNotNull(intArray);
        assertEquals(0, intArray.length);
    }
}
