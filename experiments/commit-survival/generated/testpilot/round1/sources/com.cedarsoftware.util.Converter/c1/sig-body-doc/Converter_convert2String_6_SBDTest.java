package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2String_6_SBDTest {

    @Test
    public void testConvert2String() {
        // Null input should return an empty string
        assertEquals("", Converter.convert2String(null));

        // Simple conversion: Integer -> String
        Integer intValue = 123;
        assertEquals("123", Converter.convert2String(intValue));

        // Object with overridden toString() should be used as the result
        class Foo {
            @Override
            public String toString() {
                return "FooString";
            }
        }
        Foo foo = new Foo();
        assertEquals("FooString", Converter.convert2String(foo));
    }
}
