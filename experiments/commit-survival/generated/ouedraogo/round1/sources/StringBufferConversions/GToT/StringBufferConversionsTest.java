package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringBufferConversionsTest {

    /** 
     * List of public methods in {@code StringBufferConversions}:
     * <pre>
     * static String toString(Object from, Converter converter)
     * </pre>
     */

    // ---------- Typical use cases ------------------------------------------------

    @Test
    public void testToStringWithString() {
        Converter converter = new Converter(new ConverterOptions());
        String input = "Hello, World!";
        String result = StringBufferConversions.toString(input, converter);
        assertEquals("Hello, World!", result);
    }

    @Test
    public void testToStringWithInteger() {
        Converter converter = new Converter(new ConverterOptions());
        Integer input = 42;
        String result = StringBufferConversions.toString(input, converter);
        assertEquals("42", result);
    }

    @Test
    public void testToStringWithCustomObject() {
        Converter converter = new Converter(new ConverterOptions());
        Person person = new Person("John", 30);
        String result = StringBufferConversions.toString(person, converter);
        assertEquals("Person[name=John,age=30]", result);
    }

    // ---------- Edge cases -------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToStringWithNullObjectThrowsNPE() {
        Converter converter = new Converter(new ConverterOptions());
        StringBufferConversions.toString(null, converter);
    }

    @Test
    public void testToStringWithNullConverterIsIgnored() {
        // The method does not use the converter, so passing null should not affect the outcome.
        String input = "No converter needed";
        String result = StringBufferConversions.toString(input, null);
        assertEquals("No converter needed", result);
    }

    @Test
    public void testToStringWhenObjectToStringThrowsException() {
        Converter converter = new Converter(new ConverterOptions());
        BadToString obj = new BadToString();
        try {
            StringBufferConversions.toString(obj, converter);
            fail("Expected RuntimeException to be propagated");
        } catch (RuntimeException ex) {
            assertThat(ex.getMessage(), is("toString failure"));
        }
    }

    // ---------- Helper classes ---------------------------------------------------

    /** Simple POJO with a custom toString implementation. */
    private static final class Person {
        private final String name;
        private final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public String toString() {
            return "Person[name=" + name + ",age=" + age + "]";
        }
    }

    /** Object whose toString deliberately throws an exception – used to test propagation. */
    private static final class BadToString {
        @Override
        public String toString() {
            throw new RuntimeException("toString failure");
        }
    }
}
