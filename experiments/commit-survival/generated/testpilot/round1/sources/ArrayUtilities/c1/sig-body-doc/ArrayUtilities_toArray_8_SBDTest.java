package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class ArrayUtilities_toArray_8_SBDTest {

    @Test
    public void testToArray() {
        // 1. Simple String array conversion
        List<String> strings = Arrays.asList("alpha", "beta", "gamma");
        String[] stringArray = ArrayUtilities.toArray(String.class, strings);
        assertArrayEquals(new String[]{"alpha", "beta", "gamma"}, stringArray);
        assertEquals(String.class, stringArray.getClass().getComponentType());

        // 2. Integer array conversion
        List<Integer> ints = Arrays.asList(10, 20, 30);
        Integer[] intArray = ArrayUtilities.toArray(Integer.class, ints);
        assertArrayEquals(new Integer[]{10, 20, 30}, intArray);
        assertEquals(Integer.class, intArray.getClass().getComponentType());

        // 3. Empty collection conversion
        List<Double> empty = Collections.emptyList();
        Double[] emptyArray = ArrayUtilities.toArray(Double.class, empty);
        assertEquals(0, emptyArray.length);
        assertEquals(Double.class, emptyArray.getClass().getComponentType());

        // 4. Custom class conversion
        class Person {
            final String name;
            Person(String name) { this.name = name; }
            @Override public boolean equals(Object o) {
                return o instanceof Person && ((Person) o).name.equals(this.name);
            }
            @Override public int hashCode() { return name.hashCode(); }
        }
        List<Person> people = Arrays.asList(new Person("Bob"), new Person("Alice"));
        Person[] personArray = ArrayUtilities.toArray(Person.class, people);
        assertThat(personArray, Matchers.arrayContaining(new Person("Bob"), new Person("Alice")));
        assertEquals(Person.class, personArray.getClass().getComponentType());
    }
}
