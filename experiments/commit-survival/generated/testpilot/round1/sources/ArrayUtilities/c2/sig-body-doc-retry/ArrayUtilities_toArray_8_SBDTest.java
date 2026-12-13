package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ArrayUtilities#toArray(Class, java.util.Collection)}.
 */
public class ArrayUtilities_toArray_8_SBDTest {

    /** Simple POJO used for testing array conversion of custom types. */
    public static class Person {
        private final String name;
        private final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // getters (optional)
        public String getName() { return name; }
        public int getAge() { return age; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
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

    @Test
    public void testToArray() {
        // ---- Test conversion of a List<String> ----
        List<String> stringList = Arrays.asList("alpha", "beta", "gamma");
        String[] stringArray = ArrayUtilities.toArray(String.class, stringList);
        assertEquals("Array length should match collection size", 3, stringArray.length);
        assertArrayEquals("Array contents must match the original list",
                new String[]{"alpha", "beta", "gamma"}, stringArray);
        assertEquals("Component type must be String", String.class,
                stringArray.getClass().getComponentType());

        // ---- Test conversion of a List<Person> (custom type) ----
        List<Person> personList = new ArrayList<>();
        personList.add(new Person("Alice", 30));
        personList.add(new Person("Bob", 25));
        Person[] personArray = ArrayUtilities.toArray(Person.class, personList);
        assertEquals("Array length should match collection size", 2, personArray.length);
        // Use Hamcrest matcher to compare each element's properties
        assertThat("Array elements must equal the original Person objects",
                personArray,
                Matchers.arrayContaining(
                        Matchers.samePropertyValuesAs(new Person("Alice", 30)),
                        Matchers.samePropertyValuesAs(new Person("Bob", 25))
                ));
        assertEquals("Component type must be Person", Person.class,
                personArray.getClass().getComponentType());

        // ---- Test conversion of an empty collection ----
        List<Integer> emptyList = Collections.emptyList();
        Integer[] emptyArray = ArrayUtilities.toArray(Integer.class, emptyList);
        assertEquals("Empty collection should produce an empty array", 0, emptyArray.length);
        assertEquals("Component type must be Integer", Integer.class,
                emptyArray.getClass().getComponentType());
    }
}
