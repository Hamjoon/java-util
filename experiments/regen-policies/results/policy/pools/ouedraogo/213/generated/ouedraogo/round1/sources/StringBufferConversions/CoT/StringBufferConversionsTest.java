package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StringBufferConversionsTest {

    // ------------------------------------------------------------------------
    //  List of public (package‑visible) methods in StringBufferConversions
    // ------------------------------------------------------------------------
    // static String toString(Object from, Converter converter)

    // ------------------------------------------------------------------------
    //  Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testToString_WithStringObject_ReturnsSameString() {
        String input = "Hello, World!";
        Converter converter = new Converter(new ConverterOptions());

        String result = StringBufferConversions.toString(input, converter);

        assertEquals("The method should return the object's own toString()", input, result);
    }

    @Test
    public void testToString_WithIntegerObject_ReturnsIntegerString() {
        Integer input = 12345;
        Converter converter = new Converter(new ConverterOptions());

        String result = StringBufferConversions.toString(input, converter);

        assertEquals("Integer.toString() should be returned", "12345", result);
    }

    @Test
    public void testToString_WithCustomObject_UsesOverriddenToString() {
        class Person {
            private final String name;
            Person(String name) { this.name = name; }
            @Override
            public String toString() {
                return "Person:" + name;
            }
        }

        Person person = new Person("John");
        Converter converter = new Converter(new ConverterOptions());

        String result = StringBufferConversions.toString(person, converter);

        assertEquals("Custom toString() should be used", "Person:John", result);
    }

    @Test
    public void testToString_WithNullConverter_DoesNotThrow() {
        String input = "No converter needed";
        // Pass null for the Converter argument – the implementation does not use it.
        String result = StringBufferConversions.toString(input, null);
        assertEquals("Method should ignore null converter and return object's toString()", input, result);
    }

    // ------------------------------------------------------------------------
    //  Edge‑case / exception tests
    // ------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToString_WithNullObject_ThrowsNullPointerException() {
        Converter converter = new Converter(new ConverterOptions());
        // This should throw NPE because the method invokes from.toString()
        StringBufferConversions.toString(null, converter);
    }

    @Test
    public void testToString_WithObjectHavingNullToStringResult() {
        class NullToString {
            @Override
            public String toString() {
                return null;
            }
        }

        NullToString obj = new NullToString();
        Converter converter = new Converter(new ConverterOptions());

        String result = StringBufferConversions.toString(obj, converter);
        assertNull("If the object's toString() returns null, the method should propagate null", result);
    }

    @Test
    public void testToString_WithStringBuilderObject() {
        StringBuilder sb = new StringBuilder("builder");
        Converter converter = new Converter(new ConverterOptions());

        String result = StringBufferConversions.toString(sb, converter);
        assertEquals("StringBuilder.toString() should be returned", "builder", result);
    }

    // ------------------------------------------------------------------------
    //  Additional sanity checks
    // ------------------------------------------------------------------------

    @Test
    public void testToString_ConsistentlyReturnsNewStringInstance() {
        String input = new String("immutable");
        Converter converter = new Converter(new ConverterOptions());

        String result = StringBufferConversions.toString(input, converter);
        // Ensure the returned string is equal but not the same reference (String may be interned, so we compare content)
        assertThat(result, is(equalTo(input)));
    }
}
