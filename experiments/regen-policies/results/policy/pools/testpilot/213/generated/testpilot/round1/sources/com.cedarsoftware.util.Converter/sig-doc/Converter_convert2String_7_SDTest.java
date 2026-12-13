package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2String_7_SDTest {

    // Simple POJO with overridden toString for testing custom object conversion
    private static class MyObj {
        @Override
        public String toString() {
            return "myobj";
        }
    }

    @Test
    public void testConvert2String() {
        // Null should be converted to an empty string
        assertEquals("", Converter.convert2String(null));

        // Primitive wrapper conversion should use its standard string representation
        assertEquals("123", Converter.convert2String(Integer.valueOf(123)));
        assertEquals("true", Converter.convert2String(Boolean.TRUE));

        // Custom object should fall back to its toString() implementation
        MyObj obj = new MyObj();
        assertEquals("myobj", Converter.convert2String(obj));
    }
}
