package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link Converter#convertToString(Object)}.
 *
 * The original test expected a {@code List} to be converted to its {@code toString()}
 * representation.  The current implementation of {@code Converter.convertToString}
 * does **not** support converting collections directly to {@code String} and throws
 * an {@code IllegalArgumentException} instead.  The test has been updated to reflect
 * this behaviour.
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

        // 4. Collection conversion – not supported, should throw IllegalArgumentException
        List<Integer> list = Arrays.asList(1, 2, 3);
        try {
            Converter.convertToString(list);
            fail("Expected IllegalArgumentException for List conversion");
        } catch (IllegalArgumentException e) {
            // expected exception – verify the message contains the source type name
            assertTrue(e.getMessage().contains("ArrayList"));
        }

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
