package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class ClassUtilities_newInstance_17_SBTest {

    // Simple POJO used for the test
    public static class Person {
        private final String name;
        private final int age;

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        public String getName() { return name; }
        public int getAge() { return age; }
    }

    @Test
    public void testNewInstance() {
        // Mock a Converter that simply returns the supplied value (no real conversion)
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Arguments that match the Person(String, int) constructor
        List<Object> args = Arrays.asList("Bob", 25);

        // Invoke the method under test
        Object result = ClassUtilities.newInstance(converter, Person.class, args);

        // Verify we got a Person instance with the expected state
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person person = (Person) result;
        assertEquals("Bob", person.getName());
        assertEquals(25, person.getAge());
    }
}
