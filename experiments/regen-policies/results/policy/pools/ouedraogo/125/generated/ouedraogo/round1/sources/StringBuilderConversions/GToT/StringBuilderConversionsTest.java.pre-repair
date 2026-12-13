package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringBuilderConversionsTest {

    /*** Helper classes for edge‑case testing ***/
    /** A simple POJO with a normal toString implementation. */
    private static final class SimplePojo {
        private final String value;
        SimplePojo(String value) { this.value = value; }
        @Override public String toString() { return value; }
    }

    /** A POJO whose toString deliberately returns {@code null}. */
    private static final class NullToStringPojo {
        @Override public String toString() { return null; }
    }

    /*** 1. Typical usage – object with a regular toString ***/
    @Test
    public void testToString_WithSimpleObject() {
        SimplePojo pojo = new SimplePojo("expected");
        Converter converter = new Converter(new ConverterOptions()); // converter is ignored
        String result = StringBuilderConversions.toString(pojo, converter);
        assertEquals("expected", result);
    }

    /*** 2. Converter argument is ignored – passing {@code null} must not fail ***/
    @Test
    public void testToString_WithNullConverter() {
        String source = "no‑converter";
        // The method does not use the Converter, so null is acceptable.
        String result = StringBuilderConversions.toString(source, null);
        assertEquals("no‑converter", result);
    }

    /*** 3. Edge case – {@code from} is {@code null} → NullPointerException ***/
    @Test(expected = NullPointerException.class)
    public void testToString_NullFromThrowsNPE() {
        Converter converter = new Converter(new ConverterOptions());
        // This should throw NPE because the method dereferences 'from'.
        StringBuilderConversions.toString(null, converter);
    }

    /*** 4. Edge case – object's toString returns {@code null} ***/
    @Test
    public void testToString_ObjectToStringReturnsNull() {
        NullToStringPojo pojo = new NullToStringPojo();
        Converter converter = new Converter(new ConverterOptions());
        String result = StringBuilderConversions.toString(pojo, converter);
        // The method simply returns whatever toString() yields, even if it is null.
        assertNull(result);
    }

    /*** 5. Verify that a non‑String object is correctly converted via its toString ***/
    @Test
    public void testToString_WithInteger() {
        Integer number = 12345;
        Converter converter = new Converter(new ConverterOptions());
        String result = StringBuilderConversions.toString(number, converter);
        assertEquals("12345", result);
    }
}
