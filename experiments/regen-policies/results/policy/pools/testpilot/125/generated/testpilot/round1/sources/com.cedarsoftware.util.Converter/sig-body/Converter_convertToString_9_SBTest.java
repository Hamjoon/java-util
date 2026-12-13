package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link Converter#convertToString(Object)}.
 */
public class Converter_convertToString_9_SBTest {

    @Test
    public void testConvertToString() {
        // 1. Null input should return null
        assertNull("Converting null should yield null", Converter.convertToString(null));

        // 2. Primitive wrapper types
        assertEquals("Integer conversion failed", "123", Converter.convertToString(Integer.valueOf(123)));
        assertEquals("Boolean conversion failed", "true", Converter.convertToString(Boolean.TRUE));

        // 3. Already a String – should be returned unchanged (same value)
        String original = "already a string";
        assertEquals("String conversion altered the value", original, Converter.convertToString(original));

        // 4. Collection conversion – should use the collection's toString implementation
        List<Integer> list = Arrays.asList(1, 2, 3);
        assertEquals("List conversion failed", "[1, 2, 3]", Converter.convertToString(list));

        // 5. Array conversion – should use Arrays.toString()
        int[] intArray = {4, 5, 6};
        assertEquals("Array conversion failed", "[4, 5, 6]", Converter.convertToString(intArray));

        // 6. Custom object with overridden toString()
        class Foo {
            @Override public String toString() { return "FooBar"; }
        }
        Foo foo = new Foo();
        assertEquals("Custom object conversion failed", "FooBar", Converter.convertToString(foo));
    }
}
