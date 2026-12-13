package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class ArrayUtilities_toArray_8_SBTest {

    @Test
    public void testToArray() {
        // ----- Integer array test -----
        List<Integer> intList = Arrays.asList(1, 2, 3);
        Integer[] intArray = ArrayUtilities.toArray(Integer.class, intList);
        assertEquals(3, intArray.length);
        assertArrayEquals(new Integer[]{1, 2, 3}, intArray);

        // ----- String array test (including a null element) -----
        List<String> strList = new ArrayList<>();
        strList.add("foo");
        strList.add(null);
        strList.add("bar");
        String[] strArray = ArrayUtilities.toArray(String.class, strList);
        assertEquals(3, strArray.length);
        assertThat(strArray, Matchers.arrayContaining("foo", null, "bar"));

        // ----- Custom class array test -----
        class Person {
            final String name;
            Person(String name) { this.name = name; }
            @Override public boolean equals(Object o) {
                return (o instanceof Person) && name.equals(((Person) o).name);
            }
            @Override public int hashCode() { return name.hashCode(); }
        }
        List<Person> personList = Arrays.asList(new Person("Alice"), new Person("Bob"));
        Person[] personArray = ArrayUtilities.toArray(Person.class, personList);
        assertEquals(2, personArray.length);
        assertArrayEquals(personList.toArray(new Person[0]), personArray);

        // ----- Incompatible type should throw ArrayStoreException -----
        List<Object> mixed = new ArrayList<>();
        mixed.add("string");
        mixed.add(10);
        try {
            ArrayUtilities.toArray(Integer.class, mixed);
            fail("Expected ArrayStoreException due to incompatible element types");
        } catch (ArrayStoreException expected) {
            // Expected exception
        }
    }
}
