package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2String_8_SDTest {

    // Simple POJO to verify that Converter.convert2String uses the object's toString() when no special conversion exists.
    private static class MyPojo {
        @Override
        public String toString() {
            return "MyPojoString";
        }
    }

    @Test
    public void testConvert2String() {
        // Null should be converted to an empty string.
        assertEquals("null should become empty string", "", Converter.convert2String(null));

        // Primitive wrapper types should be converted to their textual representation.
        assertEquals("Integer conversion failed", "123", Converter.convert2String(123));
        assertEquals("Long conversion failed", "456", Converter.convert2String(456L));
        assertEquals("Boolean conversion failed", "true", Converter.convert2String(Boolean.TRUE));
        assertEquals("Double conversion failed", "3.14", Converter.convert2String(3.14));

        // A String should be returned unchanged.
        String original = "hello world";
        assertSame("String instance should be returned unchanged", original, Converter.convert2String(original));

        // An object without a registered converter should fall back to toString().
        MyPojo pojo = new MyPojo();
        assertEquals("Custom object conversion failed", "MyPojoString", Converter.convert2String(pojo));
    }
}
