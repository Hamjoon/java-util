package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link Converter#convertToString(Object)}.
 */
public class Converter_convertToString_7_SBTest {

    @Test
    public void testConvertToString() {
        // null should be converted to null (no NPE)
        assertNull("Converting null should return null", Converter.convertToString(null));

        // Simple scalar types
        assertEquals("Integer conversion failed", "123", Converter.convertToString(123));
        assertEquals("Boolean conversion failed", "true", Converter.convertToString(Boolean.TRUE));

        // Object with custom toString()
        class Foo {
            @Override
            public String toString() {
                return "FooBar";
            }
        }
        Foo foo = new Foo();
        assertEquals("Custom toString conversion failed", "FooBar", Converter.convertToString(foo));

        // Collection conversion – should use the collection's default toString()
        List<Integer> list = Arrays.asList(1, 2, 3);
        assertEquals("List conversion failed", "[1, 2, 3]", Converter.convertToString(list));
    }
}
