package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StringBuilderConversionsTest {

    // -----------------------------------------------------------------------
    // Public method signatures extracted from StringBuilderConversions
    // -----------------------------------------------------------------------
    // static String toString(Object from, Converter converter)

    /**
     * Basic test: verify that toString returns the same value as the object's
     * own toString() implementation for a regular object (Integer).
     */
    @Test
    public void testToString_WithInteger() {
        Integer value = 12345;
        Converter converter = new Converter(new ConverterOptions()); // converter is not used
        String result = StringBuilderConversions.toString(value, converter);
        assertEquals("12345", result);
    }

    /**
     * Basic test: verify that toString works with a custom POJO that overrides
     * toString().
     */
    @Test
    public void testToString_WithCustomObject() {
        class Person {
            final String name;
            final int age;
            Person(String name, int age) { this.name = name; this.age = age; }
            @Override
            public String toString() {
                return name + ":" + age;
            }
        }

        Person p = new Person("Alice", 30);
        Converter converter = new Converter(new ConverterOptions());
        String result = StringBuilderConversions.toString(p, converter);
        assertEquals("Alice:30", result);
    }

    /**
     * Edge‑case test: the method should ignore the {@code Converter} argument.
     * Passing {@code null} must not cause a failure because the method never
     * dereferences it.
     */
    @Test
    public void testToString_IgnoresConverter_NullConverter() {
        String text = "Hello World";
        String result = StringBuilderConversions.toString(text, null);
        assertEquals(text, result);
    }

    /**
     * Edge‑case test: passing {@code null} as the source object must throw a
     * {@link NullPointerException} because the implementation invokes
     * {@code from.toString()} without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testToString_NullSourceThrowsNPE() {
        Converter converter = new Converter(new ConverterOptions());
        StringBuilderConversions.toString(null, converter);
    }

    /**
     * Edge‑case test: if the object's {@code toString()} implementation throws
     * an exception, the same exception should propagate to the caller.
     */
    @Test
    public void testToString_ObjectToStringThrowsException() {
        class BadToString {
            @Override
            public String toString() {
                throw new IllegalStateException("toString failed");
            }
        }

        BadToString bad = new BadToString();
        Converter converter = new Converter(new ConverterOptions());

        try {
            StringBuilderConversions.toString(bad, converter);
            fail("Expected IllegalStateException to be thrown");
        } catch (IllegalStateException ex) {
            assertThat(ex.getMessage(), equalTo("toString failed"));
        }
    }

    /**
     * Additional sanity check: using a {@link StringBuilder} instance (which
     * inherits {@code toString()} from {@link Object}) should return its
     * character sequence.
     */
    @Test
    public void testToString_WithStringBuilder() {
        StringBuilder sb = new StringBuilder();
        sb.append("builder");
        Converter converter = new Converter(new ConverterOptions());

        String result = StringBuilderConversions.toString(sb, converter);
        assertEquals("builder", result);
    }
}
