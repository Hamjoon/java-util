package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBuilderConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class StringBuilderConversionsTest {

    /**
     * Verify that a {@link StringBuilder} is correctly converted to its string representation.
     */
    @Test
    public void testToString_WithStringBuilder_ReturnsContent() {
        StringBuilder sb = new StringBuilder();
        sb.append("Hello");
        sb.append(' ');
        sb.append("World");

        // Build a real Converter – its behaviour is irrelevant for this method.
        Converter converter = new Converter(new ConverterOptions());

        String result = StringBuilderConversions.toString(sb, converter);
        assertEquals("Hello World", result);
    }

    /**
     * Verify that an arbitrary object’s {@code toString()} result is returned unchanged.
     */
    @Test
    public void testToString_WithCustomObject_ReturnsCustomToString() {
        class Person {
            private final String name;
            private final int age;

            Person(String name, int age) {
                this.name = name;
                this.age = age;
            }

            @Override
            public String toString() {
                return name + ":" + age;
            }
        }

        Person person = new Person("Alice", 30);
        Converter converter = new Converter(new ConverterOptions());

        String result = StringBuilderConversions.toString(person, converter);
        assertEquals("Alice:30", result);
    }

    /**
     * Verify that passing {@code null} as the source object causes a {@link NullPointerException}.
     * The method directly invokes {@code from.toString()}, so a null argument cannot be tolerated.
     */
    @Test(expected = NullPointerException.class)
    public void testToString_NullFrom_ThrowsNullPointerException() {
        Converter converter = new Converter(new ConverterOptions());
        StringBuilderConversions.toString(null, converter);
    }

    /**
     * Verify that the supplied {@link Converter} instance does not influence the outcome.
     * Two different Converter instances are used; the result must be identical.
     */
    @Test
    public void testToString_IgnoresConverter() {
        StringBuilder sb = new StringBuilder("IgnoredConverter");

        Converter converterA = new Converter(new ConverterOptions());
        Converter converterB = new Converter(new ConverterOptions());

        String resultA = StringBuilderConversions.toString(sb, converterA);
        String resultB = StringBuilderConversions.toString(sb, converterB);

        assertEquals("IgnoredConverter", resultA);
        assertEquals("IgnoredConverter", resultB);
        assertEquals(resultA, resultB);
    }
}
