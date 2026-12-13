package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

/**
 * Tests for {@link Converter#convertToString(Object)}.
 */
public class Converter_convertToString_7_SBTest {

    // Simple POJO used to verify that the converter falls back to the object's toString()
    private static class Person {
        private final int id;
        private final String name;

        Person(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return "Person{id=" + id + ", name=" + name + '}';
        }
    }

    @Test
    public void testConvertToString() {
        // null should stay null
        assertNull("convertToString(null) should return null", Converter.convertToString(null));

        // String should be returned unchanged
        String original = "hello world";
        assertSame("convertToString(String) should return the same instance", original,
                Converter.convertToString(original));

        // Primitive wrapper types should be converted using their standard toString()
        assertEquals("Integer conversion failed", "123", Converter.convertToString(123));
        assertEquals("Long conversion failed", "4567890123", Converter.convertToString(4567890123L));
        assertEquals("Boolean conversion failed", "true", Converter.convertToString(Boolean.TRUE));
        assertEquals("Double conversion failed", "3.14", Converter.convertToString(3.14));

        // Arrays of objects should be converted to the same representation as java.util.Arrays.toString()
        Integer[] intArray = {1, 2, 3};
        assertEquals("Integer[] conversion failed", Arrays.toString(intArray),
                Converter.convertToString(intArray));

        String[] strArray = {"a", "b", "c"};
        assertEquals("String[] conversion failed", Arrays.toString(strArray),
                Converter.convertToString(strArray));

        // A custom object should fall back to its toString() implementation
        Person p = new Person(42, "Bob");
        assertEquals("Custom object conversion failed", p.toString(),
                Converter.convertToString(p));
    }
}
