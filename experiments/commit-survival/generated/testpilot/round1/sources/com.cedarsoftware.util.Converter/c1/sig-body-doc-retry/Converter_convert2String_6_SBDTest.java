package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_convert2String_6_SBDTest {

    @Test
    public void testConvert2String_NullInput() {
        // Null input should return null (as defined by Converter.convert2String)
        assertNull(Converter.convert2String(null));
    }

    @Test
    public void testConvert2String_Integer() {
        // Simple conversion: Integer -> String
        Integer intValue = 123;
        assertEquals("123", Converter.convert2String(intValue));
    }

    @Test
    public void testConvert2String_UnsupportedObject() {
        // Objects that are not explicitly supported should cause an IllegalArgumentException
        class Foo {
            @Override
            public String toString() {
                return "FooString";
            }
        }
        Foo foo = new Foo();

        try {
            Converter.convert2String(foo);
            fail("Expected IllegalArgumentException for unsupported type Foo");
        } catch (IllegalArgumentException e) {
            // expected exception – optionally verify the message contains the class name
            assertTrue(e.getMessage().contains("Foo"));
        }
    }
}
