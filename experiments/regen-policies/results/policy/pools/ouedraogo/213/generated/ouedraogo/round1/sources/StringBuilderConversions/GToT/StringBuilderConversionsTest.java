package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringBuilderConversionsTest {

    /* -------------------------------------------------
       Basic functionality tests
       ------------------------------------------------- */

    @Test
    public void testToStringWithString() {
        String input = "hello";
        Converter converter = new Converter(new ConverterOptions());
        String result = StringBuilderConversions.toString(input, converter);
        assertEquals("hello", result);
    }

    @Test
    public void testToStringWithInteger() {
        Integer input = 123;
        Converter converter = new Converter(new ConverterOptions());
        String result = StringBuilderConversions.toString(input, converter);
        assertEquals("123", result);
    }

    /* -------------------------------------------------
       Edge‑case tests
       ------------------------------------------------- */

    @Test
    public void testToStringWithCustomObject() {
        Object obj = new Object() {
            @Override
            public String toString() {
                return "custom";
            }
        };
        Converter converter = new Converter(new ConverterOptions());
        String result = StringBuilderConversions.toString(obj, converter);
        assertEquals("custom", result);
    }

    @Test
    public void testToStringWithToStringReturningNull() {
        Object obj = new Object() {
            @Override
            public String toString() {
                return null;
            }
        };
        Converter converter = new Converter(new ConverterOptions());
        String result = StringBuilderConversions.toString(obj, converter);
        assertNull(result);
    }

    @Test
    public void testToStringIgnoresConverterArgument() {
        String input = "test";
        // Passing null for the converter – method should ignore it.
        String result = StringBuilderConversions.toString(input, null);
        assertEquals("test", result);
    }

    /* -------------------------------------------------
       Exception handling test
       ------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToStringWithNullObjectThrowsNPE() {
        Converter converter = new Converter(new ConverterOptions());
        // This call must throw NPE because `from` is null.
        StringBuilderConversions.toString(null, converter);
    }
}
