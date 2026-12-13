package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringBufferConversionsTest {

    /*** 1. Extracted public (package‑private) methods ***/
    // static String toString(Object from, Converter converter)

    /*** 2. Basic functionality tests ***/

    @Test
    public void testToString_WithStringObject_ReturnsSameString() {
        String input = "hello world";
        String result = StringBufferConversions.toString(input, null);
        assertEquals("The returned string should be identical to the input's toString()", input, result);
    }

    @Test
    public void testToString_WithNonNullConverter_IgnoresConverter() {
        // The method does not use the Converter argument, so any instance (or null) is acceptable.
        Converter dummyConverter = new Converter(new ConverterOptions());
        Integer input = 42;
        String result = StringBufferConversions.toString(input, dummyConverter);
        assertEquals("42", result);
    }

    @Test
    public void testToString_WithCustomObject_ReturnsCustomToString() {
        class Person {
            private final String name;
            Person(String name) { this.name = name; }
            @Override
            public String toString() {
                return "Person:" + name;
            }
        }
        Person p = new Person("John");
        String result = StringBufferConversions.toString(p, null);
        assertEquals("Person:John", result);
    }

    /*** 3. Edge‑case and exception handling tests ***/

    @Test(expected = NullPointerException.class)
    public void testToString_NullSourceObject_ThrowsNullPointerException() {
        // from is null – the implementation calls from.toString() which will NPE.
        StringBufferConversions.toString(null, null);
    }

    @Test
    public void testToString_ObjectToStringReturnsNull_ReturnsNull() {
        class NullToString {
            @Override
            public String toString() {
                return null;
            }
        }
        NullToString obj = new NullToString();
        String result = StringBufferConversions.toString(obj, null);
        assertNull("When the object's toString() returns null, the method should return null", result);
    }

    @Test
    public void testToString_ObjectToStringThrowsRuntimeException_PropagatesException() {
        class BadToString {
            @Override
            public String toString() {
                throw new IllegalStateException("bad toString");
            }
        }
        BadToString obj = new BadToString();
        try {
            StringBufferConversions.toString(obj, null);
            fail("Expected IllegalStateException to be propagated");
        } catch (IllegalStateException ex) {
            assertEquals("bad toString", ex.getMessage());
        }
    }

    @Test
    public void testToString_WithNonNullConverter_DoesNotAffectResult() {
        // Verify that providing a real Converter instance does not change the outcome.
        Converter realConverter = new Converter(new ConverterOptions());
        StringBuilder sb = new StringBuilder("builder");
        String result = StringBufferConversions.toString(sb, realConverter);
        assertEquals("builder", result);
    }
}
