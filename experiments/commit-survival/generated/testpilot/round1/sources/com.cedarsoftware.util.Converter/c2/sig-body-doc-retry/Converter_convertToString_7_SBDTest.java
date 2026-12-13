package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToString_7_SBDTest {

    @Test
    public void testConvertToString() {
        // null should be returned as null
        assertNull(Converter.convertToString(null));

        // primitive wrapper types are converted to their textual representation
        assertEquals("123", Converter.convertToString(123));
        assertEquals("-45", Converter.convertToString(-45));
        assertEquals("true", Converter.convertToString(Boolean.TRUE));
        assertEquals("false", Converter.convertToString(Boolean.FALSE));

        // a custom object that overrides toString is NOT supported by the default Converter;
        // the expected behaviour is that an IllegalArgumentException is thrown.
        class Foo {
            @Override
            public String toString() {
                return "FooBar";
            }
        }
        Foo foo = new Foo();
        try {
            Converter.convertToString(foo);
            fail("Expected IllegalArgumentException for unsupported conversion of Foo to String");
        } catch (IllegalArgumentException ignored) {
            // expected exception – test passes
        }
    }
}
