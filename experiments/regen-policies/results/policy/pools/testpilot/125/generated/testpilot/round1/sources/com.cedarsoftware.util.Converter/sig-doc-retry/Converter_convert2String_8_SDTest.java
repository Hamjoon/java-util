package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2String_8_SDTest {

    // Simple POJO used to verify the behaviour of Converter.convert2String when no
    // specific converter is registered for the type.
    private static class MyPojo {
        @Override
        public String toString() {
            return "MyPojoString";
        }
    }

    @Test
    public void testConvert2String() {
        // When the source value is null the method returns null (not an empty string).
        assertNull("null should become null", Converter.convert2String(null));

        // Primitive wrapper types are converted to their textual representation.
        assertEquals("Integer conversion failed", "123", Converter.convert2String(123));
        assertEquals("Long conversion failed", "456", Converter.convert2String(456L));
        assertEquals("Boolean conversion failed", "true", Converter.convert2String(Boolean.TRUE));
        assertEquals("Double conversion failed", "3.14", Converter.convert2String(3.14));

        // A String should be returned unchanged (same instance).
        String original = "hello world";
        assertSame("String instance should be returned unchanged", original, Converter.convert2String(original));

        // An object without a registered converter should cause an IllegalArgumentException.
        MyPojo pojo = new MyPojo();
        assertThrows("Custom object conversion should fail with IllegalArgumentException",
                IllegalArgumentException.class,
                () -> Converter.convert2String(pojo));
    }
}
