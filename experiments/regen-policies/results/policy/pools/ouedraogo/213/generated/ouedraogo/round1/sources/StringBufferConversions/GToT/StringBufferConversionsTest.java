package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringBufferConversionsTest {

    /**
     * Basic functionality test – the method should simply return the result of {@code from.toString()}.
     */
    @Test
    public void testToStringWithString() {
        Converter converter = new Converter(new ConverterOptions());
        String result = StringBufferConversions.toString("hello world", converter);
        assertEquals("hello world", result);
    }

    /**
     * Verify that the {@code Converter} argument is **not** used by the method.
     * Passing {@code null} should have no effect.
     */
    @Test
    public void testToStringIgnoresConverterArgument() {
        Integer value = 42;
        String result = StringBufferConversions.toString(value, null);
        assertEquals("42", result);
    }

    /**
     * Edge case – an object whose {@code toString()} returns {@code null}.
     * The method must forward that {@code null} result unchanged.
     */
    @Test
    public void testToStringWhenObjectToStringReturnsNull() {
        class NullToString {
            @Override
            public String toString() {
                return null;
            }
        }

        Converter converter = new Converter(new ConverterOptions());
        String result = StringBufferConversions.toString(new NullToString(), converter);
        assertNull("Expected null when object's toString returns null", result);
    }

    /**
     * Edge case – passing {@code null} as the source object should trigger a
     * {@link NullPointerException} because the implementation calls {@code from.toString()}.
     */
    @Test(expected = NullPointerException.class)
    public void testToStringWithNullSourceThrowsNPE() {
        Converter converter = new Converter(new ConverterOptions());
        StringBufferConversions.toString(null, converter);
    }

    /**
     * Additional typical use case – passing a mutable {@code StringBuilder}.
     * The conversion should return the same character sequence as {@code StringBuilder.toString()}.
     */
    @Test
    public void testToStringWithStringBuilder() {
        StringBuilder sb = new StringBuilder("builder");
        Converter converter = new Converter(new ConverterOptions());
        String result = StringBufferConversions.toString(sb, converter);
        assertEquals("builder", result);
    }

    /**
     * Verify that the method works with an array object.
     * The default {@code toString()} for arrays includes the type and hash code,
     * which we simply assert is not {@code null} and contains the expected class name.
     */
    @Test
    public void testToStringWithArray() {
        int[] array = {1, 2, 3};
        Converter converter = new Converter(new ConverterOptions());
        String result = StringBufferConversions.toString(array, converter);
        assertNotNull(result);
        assertThat(result, containsString("int[]"));
    }
}
